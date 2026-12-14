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
    private val dataStore = context.applicationContext.soniqPreferences
    private val selectedSongKey = stringPreferencesKey("selectedSongID")
    private val selectedThemeKey = stringPreferencesKey("selectedPlayerTheme")
    private val data = dataStore.data.catch { error ->
        if (error is IOException) emit(emptyPreferences()) else throw error
    }

    val selectedSongID = data.map { it[selectedSongKey] }
    val selectedThemeID = data.map { it[selectedThemeKey] }

    suspend fun saveSelectedSong(id: String) {
        dataStore.edit { it[selectedSongKey] = id }
    }
}
