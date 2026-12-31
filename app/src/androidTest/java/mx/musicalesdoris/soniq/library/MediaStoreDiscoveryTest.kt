package mx.musicalesdoris.soniq.library

import android.content.ContentValues
import android.os.Build
import android.os.CancellationSignal
import android.provider.MediaStore
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.library.persistence.ArtworkStore
import mx.musicalesdoris.soniq.library.services.FileAccessService
import mx.musicalesdoris.soniq.library.services.MetadataReader
import mx.musicalesdoris.soniq.platform.media.MediaStoreAudioAccess
import mx.musicalesdoris.soniq.platform.storage.SafTreeEntry
import mx.musicalesdoris.soniq.platform.storage.SoniqDatabase
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MediaStoreDiscoveryTest {
    @Test fun sharedCatalogKeepsIdentityAcrossMovesExclusionsAndMissingSource() = runBlocking(Dispatchers.IO) {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        assumeTrue(InstrumentationRegistry.getArguments().getString("soniqMediaStore") == "true")
        assumeTrue(Build.VERSION.SDK_INT >= 29)
        val context = instrumentation.targetContext
        val storage = MediaStoreAudioAccess(context)
        assumeTrue("Run with the Android audio permission granted", storage.hasPermission())
        val collection = MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val resolver = context.contentResolver
        val fixture = "SONIQ-511-" + UUID.randomUUID().toString().take(8)
        fun name(a: String, mediaName: String) = ContentValues().apply {
            put(MediaStore.Audio.Media.DISPLAY_NAME, mediaName)
            put(MediaStore.Audio.Media.MIME_TYPE, "audio/mpeg")
            put(MediaStore.Audio.Media.RELATIVE_PATH, "Music/$fixture/$a/")
        }
        fun list() = storage.list(storage.state(MediaStore.VOLUME_EXTERNAL_PRIMARY), CancellationSignal())
            .filter { it.document.folder?.key?.contains(fixture) == true }
        val a = requireNotNull(resolver.insert(collection, name("A", "Igual.mp3")))
        val b = requireNotNull(resolver.insert(collection, name("B", "Igual.mp3")))
        try {
            for ((uri, asset) in listOf(a to "tagged.mp3", b to "album-no-cover.mp3")) {
                instrumentation.context.assets.open("metadata/$asset").use { from ->
                    requireNotNull(resolver.openOutputStream(uri)).use(from::copyTo)
                }
            }
            Room.inMemoryDatabaseBuilder(context, SoniqDatabase::class.java).build().useDatabase { db ->
                val documents = FileAccessService(context)
                val artwork = ArtworkStore(context)
                val library = SongLibrary(db, documents, MetadataReader(context), artwork)
                val reconciler = MediaCatalogReconciler(db, documents, artwork, library)
                if (Build.VERSION.SDK_INT >= 30) {
                    val priorDownload = storage.list(storage.state(MediaStore.VOLUME_EXTERNAL_PRIMARY), CancellationSignal())
                        .firstOrNull { it.document.fileName == "SONIQ-01.mp3" }
                    if (priorDownload != null) {
                        val legacy = priorDownload.documentKeys.single { it.startsWith("com.android.providers.downloads.documents/msf:") }
                        db.safTreeDao().saveEntry(SafTreeEntry(legacy, excluded = true))
                        assertTrue(reconciler.accept(priorDownload) { storage.documentAlias(priorDownload.uri) })
                        assertTrue(library.snapshot().isEmpty())
                        assertTrue(requireNotNull(db.mediaCatalogDao().find(priorDownload.uri.toString())).excluded)
                        println("MS-511: exclusión histórica de Descargas conservada")
                    }
                }
                for (item in list()) assertTrue(reconciler.accept(item) { storage.documentAlias(item.uri) })
                val initial = library.songs.first()
                assertEquals(2, initial.size)
                assertEquals(2, initial.map(Song::title).distinct().size)
                val original = initial.single { it.sourceFolder?.label == "A" }
                val independent = initial.single { it.sourceFolder?.label == "B" }
                assertTrue(library.toggleFavorite(original.id))
                val playlist = requireNotNull(library.createPlaylist("Lista 5.1.1", "", null))
                assertTrue(library.addSongs(playlist, listOf(original.id)))

                assertEquals(1, resolver.update(a, ContentValues().apply {
                    put(MediaStore.Audio.Media.DISPLAY_NAME, "Renombrada.mp3")
                    put(MediaStore.Audio.Media.RELATIVE_PATH, "Music/$fixture/C/")
                }, null, null))
                for (item in list()) assertTrue(reconciler.accept(item) { storage.documentAlias(item.uri) })
                val renamed = library.songs.first().single { it.fileName == "Renombrada.mp3" }
                assertEquals(original.id, renamed.id)
                assertEquals("C", renamed.sourceFolder?.label)
                assertTrue(renamed.isFavorite)
                assertEquals(listOf(original.id), library.playlists.first().single().songIDs)
                assertEquals(2, library.songs.first().size)

                assertTrue(library.delete(independent))
                for (item in list()) assertTrue(reconciler.accept(item) { storage.documentAlias(item.uri) })
                assertEquals(listOf(original.id), library.songs.first().map(Song::id))
                assertNotNull(resolver.openFileDescriptor(b, "r")?.use { it.statSize })

                val indexed = requireNotNull(db.mediaCatalogDao().find(a.toString()))
                reconciler.markMissing(indexed)
                assertFalse(library.songs.first().single().isAvailable)
                assertEquals(listOf(original.id), library.playlists.first().single().songIDs)
                assertTrue(library.songs.first().single().isFavorite)
                val visible = list().single { it.uri == a }
                reconciler.accept(visible) { storage.documentAlias(visible.uri) }
                assertEquals(original.id, library.snapshot().single().id)
                assertTrue(library.delete(original))
                assertTrue(library.deletePlaylist(playlist))
                println("MS-511: MediaStore real · dos homónimos · traslado y renombrado · UUID e historial conservados · exclusión y ausencia")
            }
        } finally {
            resolver.delete(a, null, null)
            resolver.delete(b, null, null)
        }
        Unit
    }
}
