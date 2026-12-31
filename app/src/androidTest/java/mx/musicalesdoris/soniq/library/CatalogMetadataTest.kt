package mx.musicalesdoris.soniq.library

import android.graphics.Color
import android.net.Uri
import android.util.Log
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.MetadataRetriever
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.util.UUID
import java.util.concurrent.TimeUnit
import mx.musicalesdoris.soniq.library.models.FolderSource
import mx.musicalesdoris.soniq.library.models.MetadataSource
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.library.persistence.ArtworkStore
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.library.services.FLACMetadataReader
import mx.musicalesdoris.soniq.library.services.MetadataReader
import mx.musicalesdoris.soniq.library.services.SongNameParser
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CatalogMetadataTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private val native = MetadataReader(context)
    private val artwork = ArtworkStore(context)

    private fun fixture(name: String): File =
        File(context.cacheDir, "stage2-$name").apply {
            instrumentation.context.assets.open("metadata/$name").use { input ->
                outputStream().use(input::copyTo)
            }
        }

    private fun flac(name: String): FLACMetadataReader.Metadata =
        requireNotNull(fixture(name).inputStream().buffered().use(FLACMetadataReader::read))

    @Test fun nativeReadsId3AndScalesLargeArt() {
        val tags = requireNotNull(native.read(Uri.fromFile(fixture("tagged.mp3"))))
        assertEquals("Órbita MP3", tags.title)
        assertEquals("Ána", tags.artist)
        assertEquals("Álbum común", tags.album)
        assertEquals("Jazz", tags.genre)
        assertEquals(3, tags.trackNumber)
        assertTrue(requireNotNull(tags.duration) in 1300..1500)
        val stored = requireNotNull(artwork.store(UUID.randomUUID().toString(), requireNotNull(tags.artwork)))
        try {
            val thumb = requireNotNull(artwork.thumbnail(stored, 144))
            assertTrue(thumb.width in 144..288)
            assertTrue(Color.red(thumb.getPixel(0, 0)) > Color.blue(thumb.getPixel(0, 0)))
            thumb.recycle()
        } finally { artwork.discard(stored) }

        val noArt = requireNotNull(native.read(Uri.fromFile(fixture("album-no-cover.mp3"))))
        assertEquals("Luz secundaria", noArt.title)
        assertNull(noArt.artwork)
        assertNull(noArt.genre)
    }

    @Test fun readsMultipleArtistsAndPrefersFrontFlac() {
        val tags = flac("multi-front.flac")
        assertEquals("Horizonte FLAC", tags.title)
        assertEquals(listOf("Ána", "Björk"), tags.artists)
        assertEquals("Ána, Björk", tags.artist)
        assertEquals("Órbita", tags.album)
        assertEquals("Electrónica", tags.genre)
        assertEquals(7, tags.trackNumber)
        assertEquals(1400L, tags.duration)
        assertEquals(2, tags.pictures.size)
        val name = requireNotNull(artwork.store(UUID.randomUUID().toString(), tags.pictures.first()))
        try {
            val thumb = requireNotNull(artwork.thumbnail(name, 80))
            assertTrue(Color.blue(thumb.getPixel(0,0)) > Color.green(thumb.getPixel(0,0)))
            thumb.recycle()
        } finally { artwork.discard(name) }
    }

    @Test fun optionalAndDamagedFlacFieldsDoNotInventInformation() {
        val solo = flac("albumartist-only.flac")
        assertEquals("Colectivo", solo.artist)
        assertTrue(solo.artists.isEmpty())
        assertNull(solo.album)
        val empty = flac("untagged.flac")
        assertNull(empty.artist)
        assertNull(empty.album)
        assertNull(empty.genre)
        assertTrue(empty.pictures.isEmpty())
        val fallback = SongNameParser.parse("Niña - Canción", empty.title, empty.artist)
        assertEquals("Canción", fallback.title)
        assertEquals("Niña", fallback.artist)

        val partial = flac("corrupt-fields.flac")
        assertEquals("Etiqueta válida", partial.title)
        assertNull(partial.trackNumber)
        assertNull(partial.artist)
        assertNull(artwork.store(UUID.randomUUID().toString(), partial.pictures.first()))
        val invalidFront = flac("invalid-front.flac")
        assertNull(artwork.store(UUID.randomUUID().toString(), invalidFront.pictures.first()))
        val usable = requireNotNull(artwork.store(UUID.randomUUID().toString(), invalidFront.pictures.last()))
        try {
            val thumb = requireNotNull(artwork.thumbnail(usable, 80))
            assertTrue(Color.green(thumb.getPixel(0,0)) > Color.blue(thumb.getPixel(0,0)))
            thumb.recycle()
        } finally { artwork.discard(usable) }
    }

    @Test fun albumFallbackArtistGroupingAndTitleSearch() {
        fun song(id: String, title: String, artist: String?, album: String?, cover: String?) =
            Song(id, Uri.parse("content://fixture/$id"), "$title.mp3", title, MetadataSource.FILE_NAME,
                artist, artist?.let { MetadataSource.EMBEDDED }, 1000, 100, 42, album, null, null,
                FolderSource("volume:Music/Session", "Session"), cover, true)
        val covered = song("one", "Órbita", "Ána", "Álbum común", "cover")
        val uncovered = song("two", "Luz secundaria", "ána", "álbum comun", null)
        val other = song("three", "Sin etiqueta", "Otro artista", null, null)
        val snapshot = LibraryQueries(listOf(covered, uncovered, other))
        assertEquals(listOf("cover"), snapshot.artworkCandidates(uncovered))
        assertTrue(snapshot.artworkCandidates(other).isEmpty())
        assertEquals(listOf(covered), snapshot.search("orbita"))
        assertTrue(snapshot.search("ana").isEmpty())
        assertEquals(1, snapshot.albums.size)
        assertEquals(2, snapshot.artists.size)
        assertEquals(3, snapshot.folders.single().songs.size)
        assertEquals(3000L, snapshot.duration)
        assertEquals(300L, snapshot.sizeBytes)
        assertNull(LibraryQueries(listOf(covered, uncovered.copy(duration = null))).duration)
    }

    @OptIn(UnstableApi::class)
    @Test fun comparesNativeAndMedia3MetadataOnRealFlac() {
        val uri = Uri.fromFile(fixture("multi-front.flac"))
        val tags = requireNotNull(native.read(uri))
        val tracks = MetadataRetriever.retrieveMetadata(context, MediaItem.fromUri(uri)).get(12, TimeUnit.SECONDS)
        val entries = (0 until tracks.length).flatMap { groupIndex ->
            val group = tracks.get(groupIndex)
            (0 until group.length).mapNotNull { group.getFormat(it).metadata }.flatMap { data ->
                (0 until data.length()).map { data.get(it).javaClass.simpleName }
            }
        }
        Log.i("SoniqMetadataProbe", "Native artist=${tags.artist}; has cover=${tags.artwork != null}; Media3 entries=$entries")
        assertTrue(entries.contains("VorbisComment"))
        assertTrue(entries.count { it == "PictureFrame" } >= 2)
        assertEquals("Ána, Björk", flac("multi-front.flac").artist)
    }
}
