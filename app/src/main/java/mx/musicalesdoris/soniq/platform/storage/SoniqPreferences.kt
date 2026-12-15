package mx.musicalesdoris.soniq.platform.storage

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.soniqPreferences by preferencesDataStore("soniq")

class SoniqPreferences(context: Context) {
    data class PlaybackSelection(val songID: String?, val contextTitle: String?)

    private val dataStore = context.applicationContext.soniqPreferences
    private val selectedSongKey = stringPreferencesKey("selectedSongID")
    private val playbackContextKey = stringPreferencesKey("playbackContextTitle")
    private val selectedThemeKey = stringPreferencesKey("selectedPlayerTheme")
    private val data = dataStore.data.catch { error ->
        if (error is IOException) emit(emptyPreferences()) else throw error
    }

    val playbackSelection = data.map { PlaybackSelection(it[selectedSongKey], it[playbackContextKey]) }
    val selectedThemeID = data.map { it[selectedThemeKey] }

    suspend fun savePlaybackSelection(id: String, contextTitle: String) {
        dataStore.edit {
            it[selectedSongKey] = id
            it[playbackContextKey] = contextTitle
        }
    }
}
