package mx.musicalesdoris.soniq.library

import android.content.ContentValues
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import mx.musicalesdoris.soniq.library.models.LyricsImportResult
import mx.musicalesdoris.soniq.library.persistence.ArtworkStore
import mx.musicalesdoris.soniq.library.services.FileAccessService
import mx.musicalesdoris.soniq.library.services.LyricsOrigin
import mx.musicalesdoris.soniq.library.services.LyricsService
import mx.musicalesdoris.soniq.library.services.LyricsSidecar
import mx.musicalesdoris.soniq.library.services.MetadataReader
import mx.musicalesdoris.soniq.platform.media.MediaStoreAudioAccess
import mx.musicalesdoris.soniq.platform.storage.SafRoot
import mx.musicalesdoris.soniq.platform.storage.SongEntity
import mx.musicalesdoris.soniq.platform.storage.SoniqDatabase
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EmbeddedLyricsIntegrationTest {
    @Test fun persistsEmbeddedLyricsThroughMediaStoreAndProtectsHigherPrioritySources() = runBlocking(Dispatchers.IO) {
        assumeTrue(Build.VERSION.SDK_INT >= 29)
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val resolver = context.contentResolver
        val fixtures = mutableListOf<Uri>()
        val prefix = "SONIQ103-" + UUID.randomUUID().toString().take(8) + "-"
        fun publish(name: String, type: String): Uri {
            val collection = if (type.startsWith("audio/")) MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
                else MediaStore.Downloads.EXTERNAL_CONTENT_URI
            val uri = checkNotNull(resolver.insert(collection, ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, prefix + name)
                put(MediaStore.MediaColumns.MIME_TYPE, type)
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }))
            fixtures.add(uri)
            instrumentation.context.assets.open("embedded/" + name).use { input ->
                checkNotNull(resolver.openOutputStream(uri)).use(input::copyTo)
            }
            return uri
        }

        try {
            Room.inMemoryDatabaseBuilder(context, SoniqDatabase::class.java).build().useDatabase { db ->
                val documents = FileAccessService(context)
                val artwork = ArtworkStore(context)
                val library = SongLibrary(db, documents, MetadataReader(context), artwork)
                val lyrics = LyricsService(db, documents)
                val media = MediaCatalogReconciler(db, documents, artwork, library)
                val sync = publish("sylt.mp3", "audio/mpeg")
                val text = publish("uslt.mp3", "audio/mpeg")
                val legacy = publish("enhanced.flac", "audio/flac")
                val invalid = publish("corrupt.mp3", "audio/mpeg")

                val audio = MediaStoreAudioAccess.Audio(sync, "external_primary", "fixture", "initial",
                    FileAccessService.Document("sylt.mp3", null, null), emptyList())
                assertTrue(media.accept(audio) { null })
                val song = db.catalogDao().snapshot().single()
                val imported = checkNotNull(db.lyricsDao().find(song.id))
                assertEquals(LyricsOrigin.EMBEDDED.code, imported.origin)
                assertTrue(requireNotNull(imported.embeddedTimed))
                assertEquals(listOf(480L, 950L), lyrics.read(song.id, imported.revision)?.lines?.first()?.words?.map { it.timeMs })
                assertEquals(LyricsImportResult.SAVED, lyrics.adjustOffset(song.id, 25))

                val replacement = song.copy(documentUri = text.toString(), fileName = "uslt.mp3",
                    contentSha256 = "test-plain", sizeBytes = null)
                db.catalogDao().update(replacement)
                assertEquals(LyricsImportResult.UNCHANGED, lyrics.scanEmbedded(replacement))
                assertEquals(imported.digest, db.lyricsDao().find(song.id)?.digest)

                val broken = replacement.copy(documentUri = invalid.toString(), contentSha256 = "test-corrupt")
                db.catalogDao().update(broken)
                assertEquals(LyricsImportResult.UNCHANGED, lyrics.scanEmbedded(broken))
                assertEquals(imported.digest, db.lyricsDao().find(song.id)?.digest)

                val legacySong = SongEntity("legacy", "music/legacy", legacy.toString(), "enhanced.flac",
                    "Pista anterior", "EMBEDDED", null, null, 3000, null, 42,
                    favoritedAt = 53, metadataScanned = true)
                db.catalogDao().insert(legacySong)
                assertTrue("legacy" in lyrics.pendingEmbeddedIds())
                assertEquals(0, library.refreshCatalog(forceMetadata = false))
                val persisted = checkNotNull(db.lyricsDao().find("legacy"))
                assertEquals("Palabra clara", lyrics.read("legacy", persisted.revision)?.lines?.first()?.text)
                assertFalse("legacy" in lyrics.pendingEmbeddedIds())
                assertEquals(53L, db.catalogDao().findByID("legacy")?.favoritedAt)
                assertEquals(LyricsImportResult.UNCHANGED, lyrics.scanEmbedded(legacySong))

                val root = Uri.parse("content://fixture/tree/music")
                db.safTreeDao().saveRoot(SafRoot(root.toString(), "Prueba"))
                val sidecar = publish("priority.lrc", "application/octet-stream")
                assertEquals(LyricsImportResult.SAVED, lyrics.importAutomatic(song.id,
                    LyricsSidecar(root, sidecar, "sylt.lrc", 1, null)))
                val external = checkNotNull(db.lyricsDao().find(song.id))
                assertEquals(LyricsOrigin.AUTOMATIC.code, external.origin)
                assertEquals("Leída desde el archivo acompañante", lyrics.read(song.id, external.revision)?.lines?.single()?.text)
                assertEquals(LyricsImportResult.UNCHANGED, lyrics.scanEmbedded(broken))

                val manual = publish("manual.lrc", "application/octet-stream")
                assertEquals(LyricsImportResult.SAVED, lyrics.importManual(song.id, manual))
                assertEquals(LyricsImportResult.UNCHANGED, lyrics.importAutomatic(song.id,
                    LyricsSidecar(root, sidecar, "sylt.lrc", 2, null)))
                assertEquals(LyricsImportResult.UNCHANGED, lyrics.scanEmbedded(broken))
                val last = checkNotNull(db.lyricsDao().find(song.id))
                assertEquals(25, last.offsetMs)
                assertEquals("Leída desde la selección manual", lyrics.read(song.id, last.revision)?.lines?.single()?.text)
                assertEquals(LyricsImportResult.SAVED, lyrics.remove(song.id))
                assertEquals(LyricsImportResult.UNCHANGED, lyrics.scanEmbedded(broken))
                assertEquals(LyricsOrigin.SUPPRESSED.code, db.lyricsDao().find(song.id)?.origin)
            }
        } finally {
            for (uri in fixtures) resolver.delete(uri, null, null)
        }
    }
}
