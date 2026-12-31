package mx.musicalesdoris.soniq.library

import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.ByteArrayOutputStream
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import mx.musicalesdoris.soniq.library.models.FolderSource
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.library.persistence.ArtworkStore
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.library.services.FileAccessService
import mx.musicalesdoris.soniq.library.services.MetadataReader
import mx.musicalesdoris.soniq.platform.storage.SongEntity
import mx.musicalesdoris.soniq.platform.storage.SoniqDatabase
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CatalogCollectionsTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val artwork = ArtworkStore(context)
    private fun library(db: SoniqDatabase) = SongLibrary(
        db, FileAccessService(context), MetadataReader(context), artwork
    )
    private fun open(name: String) = Room.databaseBuilder(context, SoniqDatabase::class.java, name).build()

    @Test fun favoriteKeepsUUIDAndPersistsAcrossDatabaseReopening() = runBlocking {
        val name = "s4-test-${UUID.randomUUID()}.db"
        try {
            open(name).useDatabase { db ->
                db.catalogDao().insert(song("one"))
                db.catalogDao().insert(song("two"))
                val library = library(db)
                assertTrue(library.toggleFavorite("two"))
                assertTrue(library.toggleFavorite("one"))
                assertTrue(library.toggleFavorite("two"))
            }
            open(name).useDatabase { db ->
                val entries = library(db).songs.first()
                assertEquals(listOf("one", "two"), entries.map(Song::id))
                assertEquals(listOf("one"), LibraryQueries(entries).favorites.map(Song::id))
                assertEquals("content://audio/one", entries.first().uri.toString())
            }
        } finally {
            context.deleteDatabase(name)
        }
    }

    @Test fun playlistKeepsOrderPreventsDuplicatesAndManagesPrivateCovers() = runBlocking {
        val name = "s4-test-${UUID.randomUUID()}.db"
        var firstCover: String? = null
        var secondCover: String? = null
        val image = java.io.File.createTempFile("soniq-cover-", ".png", context.cacheDir)
        try {
            val id = open(name).useDatabase { db ->
                val dao = db.catalogDao()
                val library = library(db)
                dao.insert(song("one"))
                dao.insert(song("two"))
                dao.insert(song("three"))
                assertNull(library.createPlaylist("   ", "", null))
                image.writeBytes(picture(Color.BLUE))
                val prepared = library.preparePlaylistCover(Uri.fromFile(image))
                val id = requireNotNull(library.createPlaylist("  En vivo  ", "", prepared))
                assertTrue(library.playlists.first().single().songIDs.isEmpty())
                assertNull(library.playlists.first().single().description)
                assertTrue(library.addSongs(id, listOf("two", "one", "two", "missing")))
                assertFalse(library.addSongs(id, listOf("one", "two")))
                assertTrue(library.removeSong("two", id))
                assertTrue(library.addSongs(id, listOf("three", "two")))
                val existing = library.playlists.first().single()
                firstCover = existing.coverFileName
                assertNotNull(artwork.thumbnail(requireNotNull(firstCover), 90))
                assertEquals("En vivo", existing.title)
                assertEquals(listOf("one", "three", "two"), existing.songIDs)
                assertTrue(library.updatePlaylist(id, "Ensayo", "  Grabaciones  ", picture(Color.RED), false))
                secondCover = library.playlists.first().single().coverFileName
                assertNotEquals(firstCover, secondCover)
                assertNull(artwork.thumbnail(requireNotNull(firstCover), 90))
                id
            }
            open(name).useDatabase { db ->
                val library = library(db)
                val persisted = library.playlists.first().single()
                assertEquals(id, persisted.id)
                assertEquals("Ensayo", persisted.title)
                assertEquals("Grabaciones", persisted.description)
                assertEquals(listOf("one", "three", "two"), persisted.songIDs)
                assertNotNull(artwork.thumbnail(requireNotNull(secondCover), 90))
                assertTrue(library.updatePlaylist(id, "Ensayo", "", null, true))
                assertNull(library.playlists.first().single().coverFileName)
                assertNull(artwork.thumbnail(requireNotNull(secondCover), 90))
                assertTrue(library.delete(library.songs.first().single { it.id == "three" }))
                assertEquals(listOf("one", "two"), library.playlists.first().single().songIDs)
                assertTrue(library.deletePlaylist(id))
                assertTrue(library.playlists.first().isEmpty())
                assertEquals(listOf("one", "two"), db.catalogDao().snapshot().map(SongEntity::id))
                db.openHelper.readableDatabase.query("PRAGMA foreign_key_check").use { assertFalse(it.moveToFirst()) }
            }
        } finally {
            artwork.discard(firstCover)
            artwork.discard(secondCover)
            image.delete()
            context.deleteDatabase(name)
        }
    }

    @Test fun groupingUsesAlbumArtistAndVerifiableFolderWhilePreservingMetadata() {
        val a = song("a", artist = "María & Pedro", album = "En Vivo", genre = "  Fusión ", track = 2).toSong()
        val b = song("b", artist = "MARIA & PEDRO", album = "En VIVO", genre = "Fusion", track = 1).toSong()
        val c = song("c", artist = "Otro", album = "En Vivo", genre = "", track = null).toSong()
        val d = song("d", artist = "Otro", album = null, genre = null).toSong()
        val source = FolderSource("provider/primary:Music/albums", "álbumes")
        val catalog = LibraryQueries(listOf(a.copy(sourceFolder = source), b, c, d))
        assertEquals(2, catalog.albums.size)
        assertEquals(listOf("b", "a"), catalog.albums.single { it.artist == a.artistName }.songs.map(Song::id))
        assertEquals(2, catalog.artists.size)
        assertEquals(listOf("a", "b"), catalog.artists.single { it.name == a.artistName }.songs.map(Song::id))
        assertEquals(1, catalog.artists.single { it.name == a.artistName }.albums.size)
        assertEquals(listOf("a", "b"), catalog.genres.single().songs.map(Song::id))
        assertEquals(source, catalog.folders.single().source)
        assertEquals(listOf("a"), catalog.folders.single().songs.map(Song::id))
    }

    private fun song(
        id: String, artist: String? = null, album: String? = null, genre: String? = null, track: Int? = null
    ) = SongEntity(id, "audio/$id", "content://audio/$id", "$id.mp3", id, "EMBEDDED", artist,
        if (artist == null) null else "EMBEDDED", 5_000, 10, 42, album, genre, track)

    private fun picture(color: Int): ByteArray {
        val bitmap = Bitmap.createBitmap(24, 24, Bitmap.Config.ARGB_8888)
        return try {
            bitmap.eraseColor(color)
            ByteArrayOutputStream().apply { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, this)) }.toByteArray()
        } finally {
            bitmap.recycle()
        }
    }
}
