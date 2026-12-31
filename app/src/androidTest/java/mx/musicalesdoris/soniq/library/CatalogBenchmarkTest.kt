package mx.musicalesdoris.soniq.library

import android.content.ComponentName
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.os.Debug
import android.os.Parcel
import android.os.SystemClock
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionResult
import androidx.media3.session.SessionToken
import androidx.room.Room
import androidx.room.withTransaction
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import mx.musicalesdoris.soniq.library.models.MetadataSource
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.library.persistence.ArtworkStore
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.platform.AppContainer
import mx.musicalesdoris.soniq.platform.storage.SongEntity
import mx.musicalesdoris.soniq.platform.storage.SoniqDatabase
import mx.musicalesdoris.soniq.player.audio.AudioPlayerService
import mx.musicalesdoris.soniq.player.audio.NowPlayingController
import mx.musicalesdoris.soniq.player.queue.PlaybackQueue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CatalogBenchmarkTest {
    @Test fun measuresSyntheticCatalog() = runBlocking<Unit> {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        assumeTrue("Requiere el emulador de rendimiento", InstrumentationRegistry.getArguments().getString("soniqScaleBenchmark") == "true")
        val context = instrumentation.targetContext
        val formats = listOf("mp3", "flac", "m4a")
        for (count in listOf(500, 2_000, 10_000)) {
            val name = "soniq-qa-scale-${UUID.randomUUID()}"
            val db = Room.databaseBuilder(context, SoniqDatabase::class.java, name).build()
            try {
                val dao = db.catalogDao()
                val entities = List(count) { index ->
                    val format = formats[index % formats.size]
                    val fileName = if (index % 23 == 0) "Homónimo.$format" else "Pista-$index.$format"
                    SongEntity(
                        id = UUID.nameUUIDFromBytes("soniq-escala-$index".toByteArray()).toString(),
                        documentKey = "benchmark-$index",
                        documentUri = "content://mx.musicalesdoris.soniq.fixture/audio/$index",
                        fileName = fileName,
                        title = if (index % 7 == 0) "Álbum nocturno y concierto de nombre largo $index" else "Café $index",
                        titleSource = MetadataSource.EMBEDDED.name,
                        artistName = if (index % 13 == 0) null else "Artísta ${index % 197}",
                        artistSource = if (index % 13 == 0) null else MetadataSource.EMBEDDED.name,
                        duration = if (index % 13 == 0) null else 120_000,
                        sizeBytes = if (index % 19 == 0) null else 123_456,
                        importedAt = index.toLong(),
                        albumTitle = if (index % 17 == 0) null else "Álbum ${index % 239}",
                        genreName = "Género ${index % 25}",
                        trackNumber = if (index % 19 == 0) null else index % 15 + 1,
                        sourceFolderKey = "folder-${index % 87}",
                        sourceFolderLabel = "Carpeta ${index % 87}",
                        artworkFileName = if (index % 5 == 0) null else "sample-${index % 501}.jpg",
                        favoritedAt = if (index % 17 == 0) index.toLong() else null,
                        metadataScanned = true
                    )
                }
                sample(count, "room_fixture_write", 0) {
                    db.withTransaction { entities.forEach { assertTrue(dao.insert(it) != -1L) } }
                }
                val songs = dao.snapshot().map(SongEntity::toSong)
                assertEquals(count, songs.size)
                val queries = listOf("c", "ca", "cafe", "café ", "álbum", " no existe ")
                val albums = (count + 6) / 7
                val expected = listOf(count, count - albums, count - albums, count - albums, albums, 0)
                val snapshot = LibraryQueries(songs, prepareSections = true)
                repeat(3) { queries.forEach(snapshot::search) }
                repeat(15) { attempt ->
                    sample(count, "room_catalog_read", attempt) { assertEquals(count, dao.snapshot().size) }
                    sample(count, "catalog_projection", attempt) {
                        val fresh = LibraryQueries(songs, prepareSections = true)
                        assertEquals(count, fresh.folders.sumOf { it.songs.size })
                    }
                    sample(count, "search_sequence_6_keys", attempt) {
                        assertEquals(expected, queries.map { snapshot.search(it).size })
                    }
                }
                val artworkCatalog = LibraryQueries(songs)
                val targets = songs.filter { it.albumTitle != null }.take(15)
                val expectedArtwork = targets.map(artworkCatalog::artworkCandidates)
                for ((attempt, song) in targets.withIndex()) {
                    val rebuilt = sample(count, "session_artwork_candidates_rebuild", attempt) {
                        LibraryQueries(songs).artworkCandidates(song)
                    }
                    val reused = sample(count, "session_artwork_candidates_reuse", attempt) {
                        artworkCatalog.artworkCandidates(song)
                    }
                    assertEquals(expectedArtwork[attempt], rebuilt)
                    assertEquals(rebuilt, reused)
                }
                val ids = songs.map(Song::id)
                val parcel = Parcel.obtain()
                try {
                    parcel.writeBundle(Bundle().apply {
                        putStringArrayList(NowPlayingController.QUEUE_IDS, ArrayList(ids))
                        putString(NowPlayingController.CONTEXT, "Escala")
                    })
                    println("SONIQ_PERF_BINDER,$count,${parcel.dataSize()}")
                } finally {
                    parcel.recycle()
                }
                val queue = PlaybackQueue(Random(count))
                queue.updateCatalog(ids)
                repeat(15) { attempt ->
                    val selected = sample(count, "queue_random", attempt) {
                        requireNotNull(queue.beginCollection(ids, null, true, "Escala"))
                    }
                    check(queue.select(selected, preservingQueue = true))
                    sample(count, "queue_read_upcoming", attempt) { assertEquals(count - 1, queue.upcoming.size) }
                    val order = queue.ids
                    sample(count, "queue_reorder", attempt) {
                        assertTrue(queue.moveUpcoming(order.last(), order[1], after = false))
                    }
                }
                println("SONIQ_PERF_PSS,$count,${Debug.getPss()}")
            } finally {
                db.close()
                check(context.deleteDatabase(name))
            }
        }
    }

    @Test
    @OptIn(UnstableApi::class)
    fun measuresPlaybackStress() = runBlocking<Unit> {
        assumeTrue("Requiere las tres pistas largas del emulador de rendimiento",
            InstrumentationRegistry.getArguments().getString("soniqScaleBenchmark") == "true")
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val catalog = AppContainer.from(context).library.snapshot()
        val songs = listOf("Tono MP3 SONIQ", "Tono FLAC SONIQ", "Tono M4A SONIQ").map { title ->
            catalog.single { it.title == title }
        }
        val future = MediaController.Builder(context, SessionToken(context, ComponentName(context, AudioPlayerService::class.java)))
            .buildAsync()
        val controller = future.get(15, TimeUnit.SECONDS)
        try {
            repeat(100) { attempt ->
                val song = songs[attempt % songs.size]
                sample(songs.size, "playback_switch_ready", attempt) {
                    val response = withContext(Dispatchers.Main) {
                        controller.sendCustomCommand(NowPlayingController.selectCommand, Bundle().apply {
                            putString(NowPlayingController.SONG_ID, song.id)
                        })
                    }
                    assertEquals(SessionResult.RESULT_SUCCESS, response.get(10, TimeUnit.SECONDS).resultCode)
                    withTimeout(8_000) {
                        while (!withContext(Dispatchers.Main) { controller.currentMediaItem?.mediaId == song.id && controller.isPlaying }) delay(20)
                    }
                }
                if ((attempt + 1) % 25 == 0) println("SONIQ_STRESS_PSS,switch,${attempt + 1},${Debug.getPss()}")
            }
            repeat(100) { attempt ->
                val play = attempt % 2 != 0
                sample(songs.size, "playback_toggle_ready", attempt) {
                    withContext(Dispatchers.Main) { if (play) controller.play() else controller.pause() }
                    withTimeout(8_000) {
                        while (withContext(Dispatchers.Main) { controller.isPlaying } != play) delay(20)
                    }
                }
                if ((attempt + 1) % 25 == 0) println("SONIQ_STRESS_PSS,toggle,${attempt + 1},${Debug.getPss()}")
            }
        } finally {
            withContext(Dispatchers.Main) {
                controller.pause()
                MediaController.releaseFuture(future)
            }
        }
    }

    @Test fun measuresArtworkCache() = runBlocking<Unit> {
        assumeTrue("Requiere el emulador de rendimiento",
            InstrumentationRegistry.getArguments().getString("soniqScaleBenchmark") == "true")
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val bitmap = Bitmap.createBitmap(1280, 960, Bitmap.Config.ARGB_8888)
        val image = try {
            bitmap.eraseColor(Color.BLUE)
            ByteArrayOutputStream().use {
                check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
                it.toByteArray()
            }
        } finally {
            bitmap.recycle()
        }
        val artwork = ArtworkStore(context)
        val name = requireNotNull(artwork.store(UUID.randomUUID().toString(), image))
        try {
            repeat(15) { attempt ->
                val isolatedCache = ArtworkStore(context)
                sample(1, "artwork_cache_miss", attempt) {
                    assertTrue(isolatedCache.loadArtwork(listOf(name), 320) is ArtworkStore.Artwork.Available)
                }
                sample(1, "artwork_cache_hit", attempt) {
                    assertTrue(isolatedCache.loadArtwork(listOf(name), 320) is ArtworkStore.Artwork.Available)
                }
            }
        } finally {
            check(File(context.filesDir, "album_artwork/$name").delete())
        }
    }

    private inline fun <T> sample(size: Int, operation: String, attempt: Int, block: () -> T): T {
        val before = SystemClock.elapsedRealtimeNanos()
        val result = block()
        println("SONIQ_PERF,$size,$operation,$attempt,${SystemClock.elapsedRealtimeNanos() - before}")
        return result
    }
}
