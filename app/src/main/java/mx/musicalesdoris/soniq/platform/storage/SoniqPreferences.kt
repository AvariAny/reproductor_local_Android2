package mx.musicalesdoris.soniq.platform.storage

import android.content.Context
import android.util.Log
import androidx.annotation.MainThread
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private val Context.soniqPreferences by preferencesDataStore("soniq")

class SoniqPreferences(context: Context) {
    data class PlaybackSelection(val songID: String?, val contextTitle: String?, val positionMs: Long)

    private val dataStore = context.applicationContext.soniqPreferences
    private val selectedSongKey = stringPreferencesKey("selectedSongID")
    private val playbackContextKey = stringPreferencesKey("playbackContextTitle")
    private val playbackPositionKey = longPreferencesKey("playbackPositionMs")
    private val selectedThemeKey = stringPreferencesKey("selectedPlayerTheme")
    private val data = dataStore.data.catch { error ->
        if (error is IOException) emit(emptyPreferences()) else throw error
    }

    private val selectionScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var selectionWrite: Job? = null
    val selectedThemeID = data.map { it[selectedThemeKey] }

    @MainThread
    internal suspend fun restorePlaybackSelection(): PlaybackSelection {
        selectionWrite?.join()
        val saved = data.first()
        return PlaybackSelection(
            saved[selectedSongKey], saved[playbackContextKey], saved[playbackPositionKey]?.coerceAtLeast(0) ?: 0L
        )
    }

    @MainThread
    internal fun savePlaybackSelection(id: String?, contextTitle: String, positionMs: Long): Job {
        // DataStore orders these edits. The app owns the write so removing the service cannot cancel it.
        val write = selectionScope.launch(start = CoroutineStart.UNDISPATCHED) {
            try {
                dataStore.edit {
                    if (id == null) it.remove(selectedSongKey) else it[selectedSongKey] = id
                    it[playbackContextKey] = contextTitle
                    it[playbackPositionKey] = positionMs
                }
            } catch (error: IOException) {
                Log.w("SoniqPreferences", "No se pudo guardar la posición de reproducción", error)
            }
        }
        selectionWrite = write
        return write
    }
}
