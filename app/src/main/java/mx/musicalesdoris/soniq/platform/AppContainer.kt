package mx.musicalesdoris.soniq.platform

import android.content.Context
import androidx.room.Room
import mx.musicalesdoris.soniq.library.FolderImportCoordinator
import mx.musicalesdoris.soniq.library.SongLibrary
import mx.musicalesdoris.soniq.platform.documents.AudioDocumentAccess
import mx.musicalesdoris.soniq.platform.documents.AudioTreeAccess
import mx.musicalesdoris.soniq.platform.media.AudioMetadataAccess
import mx.musicalesdoris.soniq.platform.media.AudioOutputMonitor
import mx.musicalesdoris.soniq.platform.media.MediaStoreAudioAccess
import mx.musicalesdoris.soniq.library.DeviceMusicDiscovery
import mx.musicalesdoris.soniq.library.MediaCatalogReconciler
import mx.musicalesdoris.soniq.library.sections.profile.LocalProfileStore
import mx.musicalesdoris.soniq.platform.storage.ArtworkFiles
import mx.musicalesdoris.soniq.platform.storage.SoniqDatabase
import mx.musicalesdoris.soniq.platform.storage.SoniqPreferences
import mx.musicalesdoris.soniq.themes.ThemeStore

class AppContainer private constructor(context: Context) {
    private val database = Room.databaseBuilder(context, SoniqDatabase::class.java, "soniq.db")
        .addMigrations(SoniqDatabase.MIGRATION_1_2, SoniqDatabase.MIGRATION_2_3, SoniqDatabase.MIGRATION_3_4, SoniqDatabase.MIGRATION_4_5,
            SoniqDatabase.MIGRATION_5_6, SoniqDatabase.MIGRATION_6_7, SoniqDatabase.MIGRATION_7_8)
        .build()
    val preferences = SoniqPreferences(context)
    val themes = ThemeStore(preferences)
    internal val profile = LocalProfileStore(context, preferences)
    internal val artworkFiles = ArtworkFiles(context)
    internal val audioOutput = AudioOutputMonitor(context)
    private val documents = AudioDocumentAccess(context)
    val library = SongLibrary(database, documents, AudioMetadataAccess(context), artworkFiles)
    internal val folders = FolderImportCoordinator(database, library, documents, AudioTreeAccess(context))
    internal val deviceMusic = DeviceMusicDiscovery(MediaStoreAudioAccess(context), database.mediaCatalogDao(),
        MediaCatalogReconciler(database, documents, artworkFiles, library))

    companion object {
        @Volatile private var instance: AppContainer? = null

        fun from(context: Context): AppContainer = instance ?: synchronized(this) {
            instance ?: AppContainer(context.applicationContext).also { instance = it }
        }
    }
}
