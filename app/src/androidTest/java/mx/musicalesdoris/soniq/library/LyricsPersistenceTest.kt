package mx.musicalesdoris.soniq.library

import android.content.ContentValues
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.util.UUID
import kotlinx.coroutines.runBlocking
import mx.musicalesdoris.soniq.library.models.LyricsImportResult
import mx.musicalesdoris.soniq.library.services.FileAccessService
import mx.musicalesdoris.soniq.library.services.LyricsOrigin
import mx.musicalesdoris.soniq.library.services.LyricsService
import mx.musicalesdoris.soniq.library.services.LyricsSidecar
import mx.musicalesdoris.soniq.platform.storage.PlaylistEntity
import mx.musicalesdoris.soniq.platform.storage.SafRoot
import mx.musicalesdoris.soniq.platform.storage.SongEntity
import mx.musicalesdoris.soniq.platform.storage.SoniqDatabase
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LyricsPersistenceTest {
    @Test fun preservingIdentityPriorityRevisionAndChunksAcrossReopen() = runBlocking<Unit> {
        assumeTrue(Build.VERSION.SDK_INT >= 29)
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val resolver = context.contentResolver
        val name = "lyrics-fixture-" + UUID.randomUUID() + ".db"
        val media = mutableListOf<Uri>()
        fun fixture(text: String): Uri {
            val uri = checkNotNull(resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, "letra-" + UUID.randomUUID() + ".lrc")
                put(MediaStore.MediaColumns.MIME_TYPE, "application/octet-stream")
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }))
            media += uri
            checkNotNull(resolver.openOutputStream(uri)).use { it.write(text.toByteArray()) }
            return uri
        }
        fun database() = Room.databaseBuilder(context, SoniqDatabase::class.java, name).build()
        val first = SongEntity(UUID.randomUUID().toString(), "audio/a", "content://fixture/audio/a", "Antigua.flac",
            "Prueba", "EMBEDDED", null, null, 120_000, 99, 42, artworkFileName = "original", favoritedAt = 42)
        val other = first.copy(id = UUID.randomUUID().toString(), documentKey = "audio/b", documentUri = "content://fixture/audio/b")
        val root = Uri.parse("content://fixture/tree/music")
        var revision = -1L
        try {
            database().useDatabase { db ->
                val lyrics = LyricsService(db, FileAccessService(context))
                db.catalogDao().insert(first)
                db.catalogDao().insert(other)
                db.playlistDao().insertPlaylist(PlaylistEntity("list", "Lista", "", null, 1, 1))
                assertTrue(db.playlistDao().addSongs("list", listOf(first.id), 1))
                db.safTreeDao().saveRoot(SafRoot(root.toString(), "Música"))
                val automatic = fixture("[00:01]Automática")
                val sidecar = LyricsSidecar(root, automatic, "Antigua.lrc", 1, 22)
                assertEquals(LyricsImportResult.SAVED, lyrics.importAutomatic(first.id, sidecar))
                val oldRevision = requireNotNull(db.lyricsDao().find(first.id)).revision
                assertEquals(LyricsImportResult.UNCHANGED, lyrics.importAutomatic(first.id, sidecar))
                val revised = fixture("[00:01]Acompañante revisado")
                assertEquals(LyricsImportResult.SAVED,
                    lyrics.importAutomatic(first.id, sidecar.copy(uri = revised, modifiedAt = 2)))
                assertNull(lyrics.read(first.id, oldRevision))

                val capturedSongID = first.id
                val manual = fixture("[00:02]Ésta es la original\n" +
                    ("[00:04]" + "Texto ".repeat(40) + "\n").repeat(300))
                assertEquals(LyricsImportResult.SAVED, lyrics.importManual(capturedSongID, manual))
                assertTrue(db.lyricsDao().chunks(first.id).size > 1)
                assertNull(db.lyricsDao().find(other.id))
                assertEquals(LyricsImportResult.UNCHANGED, lyrics.importAutomatic(first.id, sidecar.copy(modifiedAt = 3)))
                assertEquals(LyricsImportResult.INVALID, lyrics.importManual(first.id, fixture("Archivo incorrecto")))
                assertEquals(LyricsImportResult.TOO_LARGE, lyrics.importManual(first.id, fixture("x".repeat(2_000_001))))
                revision = requireNotNull(db.lyricsDao().find(first.id)).revision
                assertEquals(LyricsImportResult.SAVED, lyrics.adjustOffset(first.id, 25))
                db.catalogDao().update(first.copy(fileName = "Nueva.flac", documentUri = "content://fixture/new/a"))
                db.safTreeDao().detachRoot()
            }
            database().useDatabase { db ->
                val lyrics = LyricsService(db, FileAccessService(context))
                assertEquals("Ésta es la original", lyrics.read(first.id, revision)?.lines?.first()?.text)
                assertEquals(25, db.lyricsDao().find(first.id)?.offsetMs)
                assertEquals(42L, db.catalogDao().findByID(first.id)?.favoritedAt)
                assertEquals("original", db.catalogDao().findByID(first.id)?.artworkFileName)
                assertEquals("Nueva.flac", db.catalogDao().findByID(first.id)?.fileName)
                assertEquals(LyricsImportResult.SAVED, lyrics.remove(first.id))
                assertNull(lyrics.read(first.id, revision))
                assertEquals(LyricsOrigin.SUPPRESSED.code, db.lyricsDao().find(first.id)?.origin)
                assertEquals(LyricsImportResult.UNCHANGED, lyrics.importAutomatic(first.id,
                    LyricsSidecar(root, media.first(), "Nueva.lrc", null, null)))
                assertTrue(db.playlistDao().deleteSong(first.id, 2))
                assertNull(db.lyricsDao().find(first.id))
                assertTrue(db.lyricsDao().chunks(first.id).isEmpty())
                assertEquals(LyricsImportResult.SONG_REMOVED, lyrics.importManual(first.id, media.first()))
            }
        } finally {
            media.forEach { resolver.delete(it, null, null) }
            context.deleteDatabase(name)
        }
    }
}
