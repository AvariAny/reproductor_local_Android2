package mx.musicalesdoris.soniq.player.session

import android.util.Log
import androidx.annotation.MainThread
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import mx.musicalesdoris.soniq.platform.storage.SoniqPreferences
import mx.musicalesdoris.soniq.player.queue.PlaybackQueue
import mx.musicalesdoris.soniq.player.queue.RepeatMode
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/** Application lifetime, so the final checkpoint survives service teardown. */
internal class PlaybackSessionCoordinator(
    private val dataStore: androidx.datastore.core.DataStore<androidx.datastore.preferences.core.Preferences>
) {
    private val selectedSongKey = stringPreferencesKey("selectedSongID")
    private val playbackContextKey = stringPreferencesKey("playbackContextTitle")
    private val playbackPositionKey = longPreferencesKey("playbackPositionMs")
    private val playbackQueueKey = stringPreferencesKey("playbackQueue")
    private var encodedQueue: Pair<PlaybackQueue.Snapshot, String>? = null
    val saveFailed = kotlinx.coroutines.flow.MutableStateFlow(false)

    private val selectionScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var selectionWrite: Job? = null
    @MainThread
    internal suspend fun restorePlaybackSelection(): PlaybackSession {
        selectionWrite?.join()
        val saved = dataStore.data.first()
        val queue = saved[playbackQueueKey]?.let { serialized ->
            withContext(Dispatchers.Default) { decodeQueue(serialized) }
        }
        return PlaybackSession(
            saved[selectedSongKey], saved[playbackContextKey], saved[playbackPositionKey]?.coerceAtLeast(0) ?: 0L,
            queue
        )
    }

    @MainThread
    internal fun savePlaybackSelection(
        id: String?, contextTitle: String, positionMs: Long, queue: PlaybackQueue.Snapshot? = null
    ): Job {
        // DataStore orders these edits. The app owns the write so removing the service cannot cancel it.
        val write = selectionScope.launch(start = CoroutineStart.UNDISPATCHED) {
            try {
                dataStore.edit {
                    // Order is established before the expensive encoding, even on rapid skips.
                    val serialized = queue?.let { snapshot ->
                        encodedQueue?.takeIf { it.first == snapshot }?.second ?: withContext(Dispatchers.Default) {
                            encodeQueue(snapshot)
                        }.also { encodedQueue = snapshot to it }
                    }
                    if (id == null) it.remove(selectedSongKey) else it[selectedSongKey] = id
                    it[playbackContextKey] = contextTitle
                    it[playbackPositionKey] = positionMs
                    if (serialized == null) it.remove(playbackQueueKey) else it[playbackQueueKey] = serialized
                }
            } catch (error: IOException) {
                saveFailed.value = true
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
        .put("repeatMode", snapshot.repeatMode.name.lowercase())
        .put("previous", JSONObject(snapshot.previousOrders))
        .toString()

    private fun decodeQueue(value: String): PlaybackQueue.Snapshot? = try {
        val json = JSONObject(value)
        fun ids(key: String): List<String> = json.getJSONArray(key).let { array ->
            List(array.length(), array::getString)
        }
        val previous = json.optJSONObject("previous")
        val previousOrders = previous?.keys()?.asSequence()?.associateWith(previous::getString).orEmpty()
        PlaybackQueue.Snapshot(ids("order"), ids("sequential"), json.getBoolean("shuffle"),
            RepeatMode.stored(json.optString("repeatMode"), json.optBoolean("repeat")), previousOrders)
    } catch (_: JSONException) {
        null
    }
}
