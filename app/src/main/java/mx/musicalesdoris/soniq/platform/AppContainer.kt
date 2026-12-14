package mx.musicalesdoris.soniq.platform

import android.content.Context
import androidx.room.Room
import mx.musicalesdoris.soniq.library.SongLibrary
import mx.musicalesdoris.soniq.platform.documents.AudioDocumentAccess
import mx.musicalesdoris.soniq.platform.media.AudioMetadataAccess
import mx.musicalesdoris.soniq.platform.storage.SoniqDatabase
import mx.musicalesdoris.soniq.platform.storage.SoniqPreferences
import mx.musicalesdoris.soniq.themes.ThemeStore

class AppContainer private constructor(context: Context) {
    private val database = Room.databaseBuilder(context, SoniqDatabase::class.java, "soniq.db").build()
    val preferences = SoniqPreferences(context)
    val themes = ThemeStore(preferences)
    val library = SongLibrary(database.catalogDao(), AudioDocumentAccess(context), AudioMetadataAccess(context))

    companion object {
        @Volatile private var instance: AppContainer? = null

        fun from(context: Context): AppContainer = instance ?: synchronized(this) {
            instance ?: AppContainer(context.applicationContext).also { instance = it }
        }
    }
}
