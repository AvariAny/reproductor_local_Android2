package mx.musicalesdoris.soniq.platform

import android.content.Context
import androidx.room.Room
import mx.musicalesdoris.soniq.library.DeviceMusicDiscovery
import mx.musicalesdoris.soniq.library.MediaCatalogReconciler
import mx.musicalesdoris.soniq.library.SongLibrary
import mx.musicalesdoris.soniq.library.persistence.ArtworkStore
import mx.musicalesdoris.soniq.library.persistence.LibraryPersistence
import mx.musicalesdoris.soniq.library.sections.profile.LocalProfileStore
import mx.musicalesdoris.soniq.library.services.FileAccessService
import mx.musicalesdoris.soniq.library.services.MetadataReader
import mx.musicalesdoris.soniq.library.services.MusicFolderService
import mx.musicalesdoris.soniq.platform.documents.AudioTreeAccess
import mx.musicalesdoris.soniq.platform.media.AudioOutputMonitor
import mx.musicalesdoris.soniq.platform.media.MediaStoreAudioAccess
import mx.musicalesdoris.soniq.platform.storage.SoniqPreferences
import mx.musicalesdoris.soniq.themes.ThemeStore

class AppContainer private constructor(context: Context) {
    private val database = LibraryPersistence.open(context)
    val preferences = SoniqPreferences(context)
    val themes = ThemeStore(preferences)
    internal val profile = LocalProfileStore(context, preferences)
    internal val artworkFiles = ArtworkStore(context)
    internal val audioOutput = AudioOutputMonitor(context)
    private val documents = FileAccessService(context)
    val library = SongLibrary(database, documents, MetadataReader(context), artworkFiles)
    internal val folders = MusicFolderService(database, library, documents, AudioTreeAccess(context))
    internal val deviceMusic = DeviceMusicDiscovery(MediaStoreAudioAccess(context), database.mediaCatalogDao(),
        MediaCatalogReconciler(database, documents, artworkFiles, library))

    companion object {
        @Volatile private var instance: AppContainer? = null

        fun from(context: Context): AppContainer = instance ?: synchronized(this) {
            instance ?: AppContainer(context.applicationContext).also { instance = it }
        }
    }
}
