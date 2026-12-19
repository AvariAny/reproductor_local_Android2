package mx.musicalesdoris.soniq.platform.storage

import android.content.Context
import android.util.Log
import androidx.annotation.MainThread
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import mx.musicalesdoris.soniq.player.LyricsTiming
import mx.musicalesdoris.soniq.player.PlaybackQueue
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

private val Context.soniqPreferences by preferencesDataStore("soniq")

class SoniqPreferences(context: Context) {
    internal data class PlaybackSelection(
        val songID: String?, val contextTitle: String?, val positionMs: Long, val queue: PlaybackQueue.Snapshot?
    )

    private val dataStore = context.applicationContext.soniqPreferences
    private val selectedSongKey = stringPreferencesKey("selectedSongID")
    private val playbackContextKey = stringPreferencesKey("playbackContextTitle")
    private val playbackPositionKey = longPreferencesKey("playbackPositionMs")
    private val playbackQueueKey = stringPreferencesKey("playbackQueue")
    private var encodedQueue: Pair<PlaybackQueue.Snapshot, String>? = null
    private val deviceMusicPromptKey = booleanPreferencesKey("deviceMusicPromptSeen")
    private val selectedThemeKey = stringPreferencesKey("selectedPlayerTheme")
    private val profileNameKey = stringPreferencesKey("localProfileName")
    private val profileAvatarKey = stringPreferencesKey("localProfileAvatar")
    private val data = dataStore.data.catch { error ->
        if (error is IOException) emit(emptyPreferences()) else throw error
    }

    private val selectionScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var selectionWrite: Job? = null
    val selectedThemeID = data.map { it[selectedThemeKey] }
    val deviceMusicPromptSeen = data.map { it[deviceMusicPromptKey] == true }
    internal data class ProfileSelection(val name: String?, val avatar: String?)
    internal val localProfile = data.map { ProfileSelection(it[profileNameKey], it[profileAvatarKey]) }
        .distinctUntilChanged()

    internal suspend fun selectTheme(id: String) {
        dataStore.edit { it[selectedThemeKey] = id }
    }

    internal suspend fun saveLocalProfile(name: String, changeAvatar: Boolean, avatar: String?): String? {
        var previous: String? = null
        dataStore.edit { saved ->
            previous = saved[profileAvatarKey]
            saved[profileNameKey] = name
            if (changeAvatar) {
                if (avatar == null) saved.remove(profileAvatarKey) else saved[profileAvatarKey] = avatar
            }
        }
        return previous
    }

    internal fun lyricsOutputOffset(routeKey: String) =
        data.map { it[intPreferencesKey("lyricsOutputOffset.$routeKey")] ?: 0 }.distinctUntilChanged()

    internal suspend fun adjustLyricsOutputOffset(routeKey: String, deltaMs: Int?) {
        val key = intPreferencesKey("lyricsOutputOffset.$routeKey")
        dataStore.edit { saved ->
            val adjusted = LyricsTiming.adjusted(saved[key] ?: 0, deltaMs)
            if (adjusted == 0) saved.remove(key) else saved[key] = adjusted
        }
    }

    suspend fun markDeviceMusicPromptSeen() {
        dataStore.edit { it[deviceMusicPromptKey] = true }
    }

    @MainThread
    internal suspend fun restorePlaybackSelection(): PlaybackSelection {
        selectionWrite?.join()
        val saved = data.first()
        val queue = saved[playbackQueueKey]?.let { serialized ->
            withContext(Dispatchers.Default) { decodeQueue(serialized) }
        }
        return PlaybackSelection(
            saved[selectedSongKey], saved[playbackContextKey], saved[playbackPositionKey]?.coerceAtLeast(0) ?: 0L,
            queue
        )
    }

    @MainThread
    internal fun savePlaybackSelection(
        id: String?, contextTitle: String, positionMs: Long, queue: PlaybackQueue.Snapshot? = null
    ): Job {
        val serialized = queue?.let { snapshot ->
            encodedQueue?.takeIf { it.first == snapshot }?.second ?: encodeQueue(snapshot).also {
                encodedQueue = snapshot to it
            }
        }
        // DataStore orders these edits. The app owns the write so removing the service cannot cancel it.
        val write = selectionScope.launch(start = CoroutineStart.UNDISPATCHED) {
            try {
                dataStore.edit {
                    if (id == null) it.remove(selectedSongKey) else it[selectedSongKey] = id
                    it[playbackContextKey] = contextTitle
                    it[playbackPositionKey] = positionMs
                    if (serialized == null) it.remove(playbackQueueKey) else it[playbackQueueKey] = serialized
                }
            } catch (error: IOException) {
                Log.w("SoniqPreferences", "No se pudo guardar la posición de reproducción (" + error.javaClass.simpleName + ")")
            }
        }
        selectionWrite = write
        return write
    }

    private fun encodeQueue(snapshot: PlaybackQueue.Snapshot): String = JSONObject()
        .put("order", JSONArray(snapshot.ids))
        .put("sequential", JSONArray(snapshot.sequential))
        .put("shuffle", snapshot.shuffled)
        .put("repeat", snapshot.repeating)
        .put("previous", JSONObject(snapshot.previousOrders))
        .toString()

    private fun decodeQueue(value: String): PlaybackQueue.Snapshot? = try {
        val json = JSONObject(value)
        fun ids(key: String): List<String> = json.getJSONArray(key).let { array ->
            List(array.length(), array::getString)
        }
        val previous = json.optJSONObject("previous")
        val previousOrders = previous?.keys()?.asSequence()?.associateWith(previous::getString).orEmpty()
        PlaybackQueue.Snapshot(ids("order"), ids("sequential"), json.getBoolean("shuffle"), json.getBoolean("repeat"), previousOrders)
    } catch (_: JSONException) {
        null
    }
}
