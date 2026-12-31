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
import mx.musicalesdoris.soniq.player.lyrics.LyricsTiming
import mx.musicalesdoris.soniq.player.session.PlaybackSessionCoordinator
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

private val Context.soniqPreferences by preferencesDataStore("soniq")

class SoniqPreferences(context: Context) {


    private val dataStore = context.applicationContext.soniqPreferences
    internal val sessions = PlaybackSessionCoordinator(dataStore)
    private val deviceMusicPromptKey = booleanPreferencesKey("deviceMusicPromptSeen")
    private val selectedThemeKey = stringPreferencesKey("selectedPlayerTheme")
    private val profileNameKey = stringPreferencesKey("localProfileName")
    private val profileAvatarKey = stringPreferencesKey("localProfileAvatar")
    private val data = dataStore.data.catch { error ->
        if (error is IOException) emit(emptyPreferences()) else throw error
    }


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

}
