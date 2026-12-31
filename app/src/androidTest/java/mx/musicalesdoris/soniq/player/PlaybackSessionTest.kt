package mx.musicalesdoris.soniq.player

import android.app.ActivityManager
import android.content.ComponentName
import android.content.ContentValues
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Rect
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.session.MediaSessionManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.provider.MediaStore
import android.view.InputDevice
import android.view.MotionEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.annotation.OptIn
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import androidx.media3.session.SessionToken
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import mx.musicalesdoris.soniq.MainActivity
import mx.musicalesdoris.soniq.SoniqUiEvidence
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.platform.AppContainer
import mx.musicalesdoris.soniq.platform.ui.SoniqUiTags
import mx.musicalesdoris.soniq.player.audio.AudioPlayerService
import mx.musicalesdoris.soniq.player.audio.NowPlayingController
import mx.musicalesdoris.soniq.prepareSoniqUiFixture
import mx.musicalesdoris.soniq.withSoniqActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Run on the isolated device after importing the three long stage-1 songs and the M4A fixture. */
@RunWith(AndroidJUnit4::class)
@OptIn(UnstableApi::class)
class PlaybackSessionTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test fun platformTransportWorksWithoutPrivateQueueExtras() = withSession { controller, songs ->
        val titleFixture = InstrumentationRegistry.getArguments().getString("soniqStage10Track") ?: "Tono MP3 SONIQ"
        val song = songs.single { it.title == titleFixture }
        val title = "Colección interna de prueba"
        select(controller, song, contextTitle = title)
        awaitPlayer(controller, "pista lista en la sesión compartida") {
            isPlaying && sessionExtras.getString(NowPlayingController.CONTEXT) == title &&
                sessionExtras.getStringArrayList(NowPlayingController.QUEUE_IDS)?.contains(song.id) == true
        }
        withController { reconnected ->
            awaitPlayer(reconnected, "un nuevo controlador interno recibe la cola") {
                sessionExtras.getString(NowPlayingController.CONTEXT) == title &&
                    sessionExtras.getStringArrayList(NowPlayingController.QUEUE_IDS)?.contains(song.id) == true
            }
        }

        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        val manager = context.getSystemService(MediaSessionManager::class.java)
        automation.adoptShellPermissionIdentity("android.permission.MEDIA_CONTENT_CONTROL")
        try {
            var platform = manager.getActiveSessions(null).firstOrNull { it.packageName == context.packageName }
            withTimeout(8_000) {
                while (platform == null) {
                    delay(40)
                    platform = manager.getActiveSessions(null).firstOrNull { it.packageName == context.packageName }
                }
            }
            val external = requireNotNull(platform)
            val extras = external.extras ?: Bundle.EMPTY
            assertFalse(extras.containsKey(NowPlayingController.QUEUE_IDS))
            assertFalse(extras.containsKey(NowPlayingController.CONTEXT))
            external.transportControls.pause()
            awaitPlayer(controller, "pausa desde el control multimedia de Android") { !isPlaying && !playWhenReady }
        } finally {
            automation.dropShellPermissionIdentity()
        }
    }

    @Test fun artworkFollowsRapidTrackChangesAcrossFormats() = withSession { controller, songs ->
        assumeTrue(InstrumentationRegistry.getArguments().getString("soniqStage10Track") != null)
        val projection = mx.musicalesdoris.soniq.library.queries.LibraryQueries(songs)
        val mp3 = songs.single { it.title == "Órbita MP3" }
        val flac = songs.single { it.title == "Tono FLAC SONIQ" }
        val m4a = songs.single { it.title == "Tono M4A SONIQ" }
        assertTrue(projection.artworkCandidates(mp3).isNotEmpty())
        assertTrue(projection.artworkCandidates(flac).isEmpty())
        assertTrue(projection.artworkCandidates(m4a).isNotEmpty())
        for (song in listOf(mp3, flac, m4a, flac, m4a, mp3)) {
            select(controller, song)
            onPlayer(controller) { pause() }
            awaitPlayer(controller, "portada de ${song.title}") {
                currentMediaItem?.mediaId == song.id &&
                    (mediaMetadata.artworkData != null) == projection.artworkCandidates(song).isNotEmpty()
            }
        }
    }

    @Test fun collectionsKeepServiceQueueWhenMembershipChanges() = withSession { controller, songs ->
        assumeTrue(songs.size >= 3)
        val library = AppContainer.from(context).library
        val members = songs.take(3)
        val listID = requireNotNull(library.createPlaylist("Prueba de cola Stage 4", "", null))
        try {
            assertTrue(library.addSongs(listID, members.map(Song::id)))
            val titles = listOf("Favoritos", "Prueba de cola Stage 4", "Álbum", "Artista", "Género", "Carpeta")
            for ((index, title) in titles.withIndex()) {
                val order = if (index % 2 == 0) members else members.asReversed()
                command(controller, NowPlayingController.selectCommand, Bundle().apply {
                    putStringArrayList(NowPlayingController.COLLECTION_IDS, ArrayList(order.map(Song::id)))
                    if (index != titles.lastIndex) putString(NowPlayingController.SONG_ID, order[1].id)
                    putBoolean(NowPlayingController.COLLECTION_SHUFFLE, index == titles.lastIndex)
                    putString(NowPlayingController.CONTEXT, title)
                })
                awaitPlayer(controller, title) {
                    val queue = sessionExtras.getStringArrayList(NowPlayingController.QUEUE_IDS)
                    val ids = order.map(Song::id)
                    sessionExtras.getString(NowPlayingController.CONTEXT) == title &&
                        if (index == titles.lastIndex) queue?.size == ids.size && queue.toSet() == ids.toSet() &&
                            currentMediaItem?.mediaId == queue.first()
                        else queue == ids && currentMediaItem?.mediaId == order[1].id
                }
                if (index == 1) {
                    assertTrue(library.removeSong(order.last().id, listID))
                    awaitPlayer(controller, "cola después de quitar miembro") {
                        sessionExtras.getStringArrayList(NowPlayingController.QUEUE_IDS) == order.map(Song::id)
                    }
                }
            }
            select(controller, songs.first(), contextTitle = "Canciones")
            awaitPlayer(controller, "regreso a la biblioteca") {
                sessionExtras.getStringArrayList(NowPlayingController.QUEUE_IDS) == songs.map(Song::id)
            }
            onPlayer(controller) { pause(); shuffleModeEnabled = false }
        } finally {
            library.deletePlaylist(listID)
        }
    }

    @Test fun transportAndQueueUseTheSameSession() = withSession { controller, catalog ->
        val mp3 = catalog.single { it.title == "Tono MP3 SONIQ" }
        val flac = catalog.single { it.title == "Tono FLAC SONIQ" }
        val short = catalog.single { it.title == "Carátula secundaria" }
        val m4a = catalog.single { it.title == "Tono M4A SONIQ" }
        val fixtureOrder = listOf(mp3.id, flac.id, short.id, m4a.id)
        val all = fixtureOrder + catalog.map(Song::id).filterNot(fixtureOrder::contains)
        suspend fun playFixtureCollection(starting: Song) = command(controller, NowPlayingController.selectCommand, Bundle().apply {
            putStringArrayList(NowPlayingController.COLLECTION_IDS, ArrayList(all))
            putString(NowPlayingController.SONG_ID, starting.id)
            putString(NowPlayingController.CONTEXT, "Transporte 5.1.1")
        })

        playFixtureCollection(flac)
        awaitPlayer(controller, "FLAC reproduciéndose") { currentMediaItem?.mediaId == flac.id && isPlaying }
        onPlayer(controller) { pause(); seekTo(2_900) }
        awaitPosition(controller, 2_900)
        onPlayer(controller) { seekToPrevious() }
        awaitPlayer(controller, "anterior por debajo del umbral") { currentMediaItem?.mediaId == mp3.id && isPlaying }

        playFixtureCollection(flac)
        awaitPlayer(controller, "FLAC listo") { currentMediaItem?.mediaId == flac.id && playbackState == Player.STATE_READY }
        onPlayer(controller) { pause(); seekTo(3_000) }
        awaitPosition(controller, 3_000)
        onPlayer(controller) { seekToPrevious() }
        awaitPlayer(controller, "en el umbral aún retrocede") { currentMediaItem?.mediaId == mp3.id && isPlaying }

        playFixtureCollection(flac)
        awaitPlayer(controller, "segunda selección FLAC") { currentMediaItem?.mediaId == flac.id && playbackState == Player.STATE_READY }
        onPlayer(controller) { pause(); seekTo(3_100) }
        awaitPosition(controller, 3_100)
        onPlayer(controller) { seekToPrevious() }
        awaitPlayer(controller, "encima del umbral reinicia en pausa") { currentMediaItem?.mediaId == flac.id && currentPosition < 250 && !isPlaying }

        val move = Bundle().apply {
            putString(NowPlayingController.SONG_ID, m4a.id)
            putString(NowPlayingController.TARGET_ID, short.id)
        }
        command(controller, NowPlayingController.moveCommand, move)
        val changed = all.toMutableList().apply { remove(m4a.id); add(indexOf(short.id), m4a.id) }
        awaitPlayer(controller, "orden reordenado") { sessionExtras.getStringArrayList(NowPlayingController.QUEUE_IDS) == changed }

        select(controller, m4a, keepingQueue = true)
        awaitPlayer(controller, "M4A reproducido desde la cola") {
            currentMediaItem?.mediaId == m4a.id && isPlaying && duration > 5_000
        }
        onPlayer(controller) { pause(); seekTo(4_000) }
        awaitPosition(controller, 4_000)
        onPlayer(controller) { play() }
        awaitPlayer(controller, "M4A reanudado") { isPlaying && currentPosition >= 4_000 }
        onPlayer(controller) { seekToNext() }
        awaitPlayer(controller, "avance manual a la pista corta") { currentMediaItem?.mediaId == short.id && isPlaying }

        onPlayer(controller) { repeatMode = Player.REPEAT_MODE_ONE; shuffleModeEnabled = true }
        awaitPlayer(controller, "repetición y aleatorio activados") {
            repeatMode == Player.REPEAT_MODE_ONE && shuffleModeEnabled
        }
        awaitPlayer(controller, "cerca del final de la pista") { currentMediaItem?.mediaId == short.id && currentPosition > 1_000 }
        awaitPlayer(controller, "repetición tiene prioridad tras el final") {
            currentMediaItem?.mediaId == short.id && isPlaying && currentPosition < 300
        }
        command(controller, NowPlayingController.clearCommand)
        val prefix = changed.take(changed.indexOf(short.id) + 1)
        awaitPlayer(controller, "limpieza conserva prefijo y selección") {
            sessionExtras.getStringArrayList(NowPlayingController.QUEUE_IDS) == prefix && currentMediaItem?.mediaId == short.id
        }
        assertFalse(onPlayer(controller) { isCommandAvailable(Player.COMMAND_SEEK_TO_NEXT) })
        onPlayer(controller) { seekToNext() }
        assertEquals(short.id, onPlayer(controller) { currentMediaItem?.mediaId })
        onPlayer(controller) { repeatMode = Player.REPEAT_MODE_OFF; shuffleModeEnabled = false }
        select(controller, short, keepingQueue = true)
        awaitPlayer(controller, "fin sin avance circular") {
            currentMediaItem?.mediaId == short.id && playbackState == Player.STATE_ENDED && !playWhenReady
        }
        assertFalse(onPlayer(controller) { isCommandAvailable(Player.COMMAND_SEEK_TO_NEXT) })

        playFixtureCollection(mp3)
        awaitPlayer(controller, "MP3 listo") { currentMediaItem?.mediaId == mp3.id && isPlaying }
        onPlayer(controller) { seekTo(duration - 300) }
        awaitPlayer(controller, "transición automática secuencial a FLAC") { currentMediaItem?.mediaId == flac.id && isPlaying }
        assertEquals(all, onPlayer(controller) { sessionExtras.getStringArrayList(NowPlayingController.QUEUE_IDS) })
        onPlayer(controller) { pause() }
    }

    @Test fun shuffledCollectionUsesOneEditableSequenceAndRestoresIt() = withSession { controller, catalog ->
        val names = listOf("Tono MP3 SONIQ", "Tono FLAC SONIQ", "Tono múltiple SONIQ", "Tono M4A SONIQ")
        val ids = names.map { name -> catalog.single { it.title == name }.id }
        val title = "Secuencia SONIQ"
        suspend fun begin() {
            command(controller, NowPlayingController.selectCommand, Bundle().apply {
                putStringArrayList(NowPlayingController.COLLECTION_IDS, ArrayList(ids))
                putBoolean(NowPlayingController.COLLECTION_SHUFFLE, true)
                putString(NowPlayingController.CONTEXT, title)
            })
        }
        val modified = withSoniqActivity { scenario ->
            begin()
            awaitPlayer(controller, "primera secuencia") {
                isPlaying && sessionExtras.getString(NowPlayingController.CONTEXT) == title &&
                    currentMediaItem?.mediaId == sessionExtras.getStringArrayList(NowPlayingController.QUEUE_IDS)?.firstOrNull()
            }
            val first = onPlayer(controller) { sessionExtras.getStringArrayList(NowPlayingController.QUEUE_IDS)!!.toList() }
            begin()
            awaitPlayer(controller, "segunda secuencia") {
                val order = sessionExtras.getStringArrayList(NowPlayingController.QUEUE_IDS)
                isPlaying && order != first && currentMediaItem?.mediaId == order?.firstOrNull()
            }
            val second = onPlayer(controller) { sessionExtras.getStringArrayList(NowPlayingController.QUEUE_IDS)!!.toList() }
            assertNotEquals(first, second)
            assertEquals(ids.toSet(), second.toSet())
            assertEquals(ids.size, second.size)
            println("SHUFFLE-511 secuencia 1 $first")
            println("SHUFFLE-511 secuencia 2 $second")
            command(controller, NowPlayingController.moveCommand, Bundle().apply {
                putString(NowPlayingController.SONG_ID, second.last())
                putString(NowPlayingController.TARGET_ID, second[1])
            })
            val ordered = listOf(second.first(), second.last(), second[1], second[2])
            awaitPlayer(controller, "orden editado") { sessionExtras.getStringArrayList(NowPlayingController.QUEUE_IDS) == ordered }
            onPlayer(controller) { seekToNext() }
            awaitPlayer(controller, "siguiente visible") { isPlaying && currentMediaItem?.mediaId == ordered[1] }
            onPlayer(controller) { pause(); seekTo(7_001) }
            awaitPosition(controller, 7_001)
            removeTask(scenario, controller)
            ordered
        }
        withSoniqActivity {
            withController { restored ->
                awaitPlayer(restored, "secuencia exacta y posición al reabrir") {
                    !playWhenReady && currentMediaItem?.mediaId == modified[1] && currentPosition == 7_001L &&
                        shuffleModeEnabled && sessionExtras.getString(NowPlayingController.CONTEXT) == title &&
                        modified == sessionExtras.getStringArrayList(NowPlayingController.QUEUE_IDS)
                }
                onPlayer(restored) { seekTo(2_000) }
                awaitPosition(restored, 2_000)
                onPlayer(restored) { seekToPrevious() }
                awaitPlayer(restored, "anterior en historial") { currentMediaItem?.mediaId == modified.first() }
                onPlayer(restored) { pause() }
            }
        }
    }

    @Test fun disabledNextDoesNotActAndCanBeEnabledAgain() = withSession { controller, catalog ->
        val members = listOf("Tono M4A SONIQ", "Tono MP3 SONIQ").map { name -> catalog.single { it.title == name }.id }
        suspend fun start(ids: List<String>) {
            command(controller, NowPlayingController.selectCommand, Bundle().apply {
                putStringArrayList(NowPlayingController.COLLECTION_IDS, ArrayList(ids))
                putString(NowPlayingController.CONTEXT, "Siguiente 5.1.1")
            })
        }
        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        val label = context.getString(mx.musicalesdoris.soniq.R.string.next_song)
        suspend fun waitForButton(tag: String, enabled: Boolean): AccessibilityNodeInfo =
            awaitUiNode("Estado habilitado=$enabled de $tag") {
                SoniqUiEvidence.hasTag(it, tag) && it.contentDescription?.toString() == label && it.isEnabled == enabled
            }

        fun capture(name: String) {
            if (InstrumentationRegistry.getArguments().getString("soniqEvidence") != "true") return
            val image = requireNotNull(automation.takeScreenshot())
            context.cacheDir.resolve(name).outputStream().use { assertTrue(image.compress(Bitmap.CompressFormat.PNG, 100, it)) }
            image.recycle()
        }

        withSoniqActivity {
            start(members.take(1))
            awaitPlayer(controller, "una pista sin Siguiente") {
                currentMediaItem?.mediaId == members.first() && isPlaying && !isCommandAvailable(Player.COMMAND_SEEK_TO_NEXT)
            }
            onPlayer(controller) { pause() }
            awaitPlayer(controller, "pausa para verificar pulsación") { !playWhenReady }
            val mini = waitForButton(SoniqUiTags.MINI_NEXT, false)
            capture("siguiente-mini-511.png")
            tap(Rect().also(mini::getBoundsInScreen))
            assertEquals(members.first(), onPlayer(controller) { currentMediaItem?.mediaId })
            assertFalse(onPlayer(controller) { playWhenReady })

            tap(openPlayerBounds())
            bounds(context.getString(mx.musicalesdoris.soniq.R.string.previous_song))
            val full = waitForButton(SoniqUiTags.PLAYER_NEXT, false)
            capture("siguiente-completo-511.png")
            tap(Rect().also(full::getBoundsInScreen))
            assertFalse(onPlayer(controller) { playWhenReady })

            start(members)
            awaitPlayer(controller, "Siguiente vuelve a estar disponible") {
                currentMediaItem?.mediaId == members.first() && isCommandAvailable(Player.COMMAND_SEEK_TO_NEXT)
            }
            waitForButton(SoniqUiTags.PLAYER_NEXT, true)
            onPlayer(controller) { pause() }
        }
    }

    @Test fun mediaObserverRefreshesWithoutInterruptingTheCurrentSession() = withSession { controller, catalog ->
        assumeTrue(InstrumentationRegistry.getArguments().getString("soniqMediaStore") == "true")
        assumeTrue(Build.VERSION.SDK_INT >= 29)
        val app = AppContainer.from(context)
        val tone = catalog.single { it.title == "Tono MP3 SONIQ" }
        val fixtures = mutableListOf<Uri>()
        val registered = mutableListOf<Song>()
        val tag = java.util.UUID.randomUUID().toString().take(8)
        suspend fun copy(name: String) = withContext(Dispatchers.IO) {
            val resolver = context.contentResolver
            val uri = requireNotNull(resolver.insert(MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY),
                ContentValues().apply {
                    put(MediaStore.Audio.Media.DISPLAY_NAME, name)
                    put(MediaStore.Audio.Media.MIME_TYPE, "audio/flac")
                    put(MediaStore.Audio.Media.RELATIVE_PATH, "Music/SONIQ-511-Observador/")
                    put(MediaStore.Audio.Media.IS_PENDING, 1)
                }))
            fixtures += uri
            InstrumentationRegistry.getInstrumentation().context.assets.open("metadata/untagged.flac").use { source ->
                requireNotNull(resolver.openOutputStream(uri)).use(source::copyTo)
            }
            resolver.update(uri, ContentValues().apply { put(MediaStore.Audio.Media.IS_PENDING, 0) }, null, null)
        }
        suspend fun observed(name: String): Song = withTimeout(25_000) {
            app.library.songs.first { tracks -> tracks.any { it.fileName == name } }.single { it.fileName == name }
                .also { registered += it }
        }
        try {
            val opened = "Abierto-$tag.flac"
            val away = "Cerrado-$tag.flac"
            coroutineScope {
                val initialScan = CompletableDeferred<Unit>()
                val watch = launch { app.deviceMusic.watch { if (!it) initialScan.complete(Unit) } }
                try {
                    withTimeout(25_000) { initialScan.await() }
                    select(controller, tone)
                    awaitPlayer(controller, "la pista larga está activa") { currentMediaItem?.mediaId == tone.id && isPlaying }
                    val before = onPlayer(controller) {
                        sessionExtras.getStringArrayList(NowPlayingController.QUEUE_IDS)!!.toList()
                    }
                    copy(opened)
                    observed(opened)
                    awaitPlayer(controller, "la incorporación conserva pista, transporte y cola") {
                        currentMediaItem?.mediaId == tone.id && isPlaying &&
                            sessionExtras.getStringArrayList(NowPlayingController.QUEUE_IDS) == before
                    }
                    println("MS-511 observador: incorporación con audio y cola activa")
                } finally {
                    watch.cancelAndJoin()
                }
                copy(away)
                assertFalse(app.library.snapshot().any { it.fileName == away })
                val resumed = launch { app.deviceMusic.watch {} }
                try {
                    observed(away)
                    println("MS-511 observador: incorporación al reactivar la observación")
                } finally {
                    resumed.cancelAndJoin()
                }
            }
        } finally {
            onPlayer(controller) { pause() }
            for (song in registered) app.library.delete(song)
            for (uri in fixtures) context.contentResolver.delete(uri, null, null)
        }
    }

    @Test fun transientAudioFocusLossPausesAndStaysPaused() = withSession { controller, catalog ->
        val flac = catalog.single { it.title == "Tono FLAC SONIQ" }
        select(controller, flac)
        awaitPlayer(controller, "FLAC antes de la interrupción") { isPlaying }
        val audio = context.getSystemService(AudioManager::class.java)
        val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
            .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).build())
            .setOnAudioFocusChangeListener {}
            .build()
        assertEquals(AudioManager.AUDIOFOCUS_REQUEST_GRANTED, audio.requestAudioFocus(request))
        try {
            awaitPlayer(controller, "pausa por pérdida de foco") { !isPlaying && !playWhenReady }
        } finally {
            audio.abandonAudioFocusRequest(request)
        }
        delay(750)
        assertFalse(onPlayer(controller) { isPlaying || playWhenReady })
        onPlayer(controller) { play() }
        awaitPlayer(controller, "reanudación manual después de la interrupción") { isPlaying }
        onPlayer(controller) { pause() }
    }

    @Test fun activityCanCloseAndReopenDuringPlayback() = withSession { controller, catalog ->
        val flac = catalog.single { it.title == "Tono FLAC SONIQ" }
        val position = withSoniqActivity {
            select(controller, flac)
            awaitPlayer(controller, "FLAC activo con Activity") { currentMediaItem?.mediaId == flac.id && isPlaying }
            onPlayer(controller) { currentPosition }
        }
        awaitPlayer(controller, "FLAC avanza con Activity destruida") {
            currentMediaItem?.mediaId == flac.id && isPlaying && currentPosition > position + 500
        }
        withSoniqActivity {
            awaitPlayer(controller, "Activity nueva conserva sesión") {
                currentMediaItem?.mediaId == flac.id && isPlaying && currentPosition > position + 500
            }
            onPlayer(controller) { pause() }
        }
    }

    @Test fun aShortDragOnTheHandleReordersTheLiveQueue() = withSession { controller, catalog ->
        val flac = catalog.single { it.title == "Tono FLAC SONIQ" }
        val openQueue = context.getString(mx.musicalesdoris.soniq.R.string.playback_queue)

        withSoniqActivity {
            select(controller, flac)
            awaitPlayer(controller, "pista actual activa") { currentMediaItem?.mediaId == flac.id && isPlaying }
            tap(openPlayerBounds())
            tap(bounds(openQueue))

            onPlayer(controller) { repeatMode = Player.REPEAT_MODE_ONE; shuffleModeEnabled = true }
            awaitPlayer(controller, "la cola aleatoria está publicada") { shuffleModeEnabled && repeatMode == Player.REPEAT_MODE_ONE }
            val ids = onPlayer(controller) { sessionExtras.getStringArrayList(NowPlayingController.QUEUE_IDS)!!.toList() }
            val selection = ids.indexOf(flac.id)
            val first = catalog.single { it.id == ids[selection + 1] }
            val second = catalog.single { it.id == ids[selection + 2] }
            val changed = ids.toMutableList().apply { removeAt(selection + 2); add(selection + 1, second.id) }
            val before = onPlayer(controller) { seekTo(4_000); currentPosition }
            val (upper, lower) = orderedHandles(first, second)
            swipe(lower, upper.centerY() - upper.height() / 4)
            awaitPlayer(controller, "arrastre ascendente en Media3") {
                sessionExtras.getStringArrayList(NowPlayingController.QUEUE_IDS) == changed &&
                    currentMediaItem?.mediaId == flac.id && isPlaying && currentPosition >= before &&
                    repeatMode == Player.REPEAT_MODE_ONE && shuffleModeEnabled
            }

            val (secondAfterMove, firstAfterMove) = orderedHandles(second, first)
            swipe(secondAfterMove, firstAfterMove.centerY() + firstAfterMove.height() / 4)
            awaitPlayer(controller, "arrastre descendente en Media3") {
                sessionExtras.getStringArrayList(NowPlayingController.QUEUE_IDS) == ids && currentMediaItem?.mediaId == flac.id
            }

            val (firstAgain, secondAgain) = orderedHandles(first, second)
            swipe(secondAgain, firstAgain.centerY() - firstAgain.height() / 4)
            awaitPlayer(controller, "orden antes del avance") {
                sessionExtras.getStringArrayList(NowPlayingController.QUEUE_IDS) == changed
            }
            onPlayer(controller) {
                repeatMode = Player.REPEAT_MODE_OFF
                seekToNext()
            }
            awaitPlayer(controller, "el avance usa el nuevo orden") { currentMediaItem?.mediaId == second.id && isPlaying }
            command(controller, NowPlayingController.clearCommand)
            awaitPlayer(controller, "limpieza de la cola reordenada") {
                sessionExtras.getStringArrayList(NowPlayingController.QUEUE_IDS) == changed.take(selection + 2)
            }
            onPlayer(controller) { pause(); shuffleModeEnabled = false }
        }
    }

    @Test fun restoresPositionAfterRemovingTask() = withSession { controller, catalog ->
        val song = catalog.single { it.title == "Tono FLAC SONIQ" }
        val position = 12_347L
        val title = "Contexto de prueba"

        withSoniqActivity { scenario ->
            select(controller, song, contextTitle = title)
            awaitPlayer(controller, "FLAC antes de retirar la tarea") {
                currentMediaItem?.mediaId == song.id && isPlaying
            }
            onPlayer(controller) { pause(); seekTo(position) }
            awaitPosition(controller, position)
            scenario.onActivity { it.finishAndRemoveTask() }
            awaitPlayer(controller, "sesión cerrada al retirar la tarea") { !isConnected }
        }

        withSoniqActivity {
            withController { restored ->
                awaitPlayer(restored, "misma pista, posición exacta y contexto en pausa") {
                    currentMediaItem?.mediaId == song.id && playbackState == Player.STATE_READY &&
                        !playWhenReady && !isPlaying && currentPosition == position &&
                        sessionExtras.getString(NowPlayingController.CONTEXT) == title
                }
                elapsedBounds(SoniqUiTags.MINI_ELAPSED, "0:12")
                tap(openPlayerBounds())
                elapsedBounds(SoniqUiTags.PLAYER_ELAPSED, "0:12")
                onPlayer(restored) { play() }
                awaitPlayer(restored, "Play continúa desde la posición restaurada") {
                    isPlaying && currentPosition >= position && currentPosition < position + 2_000
                }
                onPlayer(restored) { pause() }
            }
        }
    }

    @Test fun restoresPlayingAndImmediateSeekAcrossFormats() = withSession { controller, catalog ->
        val mp3 = catalog.single { it.title == "Tono MP3 SONIQ" }
        val m4a = catalog.single { it.title == "Tono M4A SONIQ" }
        var observedNearEnd: Long? = null
        val activePosition = withSoniqActivity { scenario ->
            select(controller, mp3)
            awaitPlayer(controller, "MP3 listo") { currentMediaItem?.mediaId == mp3.id && isPlaying }
            onPlayer(controller) { seekTo(16_234) }
            awaitPlayer(controller, "MP3 avanza desde el salto") { isPlaying && currentPosition >= 16_234 }
            val before = onPlayer(controller) { currentPosition }
            removeTask(scenario, controller)
            // The controller projects a position while playing. The service saves the engine's position.
            val saved = withContext(Dispatchers.Main) { AppContainer.from(context).preferences.sessions.restorePlaybackSelection() }
            assertEquals(mp3.id, saved.songID)
            assertTrue(
                "posición de cierre: " + before + " ms en el cliente, " + saved.positionMs + " ms guardados",
                saved.positionMs in (before - 500)..(before + 1_500)
            )
            saved.positionMs
        }

        withSoniqActivity { scenario ->
            withController { restored ->
                awaitRestoredPosition(restored, mp3, activePosition)
                select(restored, m4a)
                awaitPlayer(restored, "M4A listo") { currentMediaItem?.mediaId == m4a.id && isPlaying }
                val duration = onPlayer(restored) { duration }
                assertTrue("El fixture M4A debe permitir un salto cercano al final", duration > 8_000)
                val target = duration - minOf(7_000, duration / 8)
                observedNearEnd = target
                onPlayer(restored) { pause() }
                scenario.onActivity {
                    restored.seekTo(target)
                    it.finishAndRemoveTask()
                }
                awaitPlayer(restored, "tarea retirada inmediatamente después del salto") { !isConnected }
            }
        }

        val nearEnd = requireNotNull(observedNearEnd)
        repeat(2) {
            withSoniqActivity { scenario ->
                withController { restored -> awaitRestoredPosition(restored, m4a, nearEnd) }
                scenario.onActivity { it.finishAndRemoveTask() }
                awaitServiceStopped()
            }
        }

        withSoniqActivity { scenario ->
            withController { current ->
                awaitRestoredPosition(current, m4a, nearEnd)
                select(current, mp3)
                scenario.onActivity { it.finishAndRemoveTask() }
            }
            awaitServiceStopped()
        }

        withSoniqActivity {
            withController { restored ->
                awaitPlayer(restored, "la nueva pista no hereda el salto del M4A") {
                    currentMediaItem?.mediaId == mp3.id && playbackState == Player.STATE_READY &&
                        !playWhenReady && currentPosition in 0..1_500
                }
            }
        }
    }

    @Test fun naturalEndRestoresAtTheBeginning() = withSession { controller, catalog ->
        val short = catalog.single { it.title == "Carátula secundaria" }
        withSoniqActivity { scenario ->
            onPlayer(controller) { repeatMode = Player.REPEAT_MODE_OFF }
            select(controller, short)
            command(controller, NowPlayingController.clearCommand)
            awaitPlayer(controller, "fin natural de la última pista") {
                currentMediaItem?.mediaId == short.id && playbackState == Player.STATE_ENDED && !playWhenReady
            }
            removeTask(scenario, controller)
        }
        withSoniqActivity {
            withController { restored ->
                awaitRestoredPosition(restored, short, 0L)
                onPlayer(restored) { play() }
                awaitPlayer(restored, "la pista terminada se puede volver a reproducir") { isPlaying }
            }
        }
    }

    @Test fun playbackCheckpointsAdvanceWithoutUserInput() = withSession { controller, catalog ->
        val song = catalog.single { it.title == "Tono MP3 SONIQ" }
        select(controller, song)
        awaitPlayer(controller, "MP3 activo para comprobar el guardado periódico") {
            currentMediaItem?.mediaId == song.id && isPlaying
        }
        onPlayer(controller) { seekTo(20_000) }
        val preferences = AppContainer.from(context).preferences
        awaitPlayer(controller, "avance durante el intervalo de guardado") { isPlaying && currentPosition >= 25_500 }
        val saved = withContext(Dispatchers.Main) { preferences.sessions.restorePlaybackSelection() }
        assertEquals(song.id, saved.songID)
        assertTrue("posición persistida periódicamente", saved.positionMs >= 24_000)
        onPlayer(controller) { pause() }
    }

    @Test fun restoresAfterAndroidRestart() = withSession { controller, catalog ->
        val phase = InstrumentationRegistry.getArguments().getString("soniqRebootPhase")
        assumeTrue("Requires a reboot of the isolated emulator between phases", phase == "write" || phase == "verify")
        val song = catalog.single { it.title == "Tono M4A SONIQ" }
        val position = 21_543L
        val title = "Aleatorio después de reiniciar"
        val proof = context.filesDir.resolve("stage-511-reboot-queue")

        if (phase == "write") {
            val names = listOf("Tono MP3 SONIQ", "Tono FLAC SONIQ", "Tono M4A SONIQ")
            val ids = names.map { name -> catalog.single { it.title == name }.id }
            command(controller, NowPlayingController.selectCommand, Bundle().apply {
                putStringArrayList(NowPlayingController.COLLECTION_IDS, ArrayList(ids))
                putBoolean(NowPlayingController.COLLECTION_SHUFFLE, true)
                putString(NowPlayingController.CONTEXT, title)
            })
            awaitPlayer(controller, "colección aleatoria antes del reinicio") {
                shuffleModeEnabled && sessionExtras.getString(NowPlayingController.CONTEXT) == title &&
                    sessionExtras.getStringArrayList(NowPlayingController.QUEUE_IDS)?.toSet() == ids.toSet()
            }
            select(controller, song, keepingQueue = true)
            awaitPlayer(controller, "M4A antes del reinicio") { currentMediaItem?.mediaId == song.id && isPlaying }
            onPlayer(controller) { pause(); seekTo(position) }
            awaitPosition(controller, position)
            val preferences = AppContainer.from(context).preferences
            val saved = withContext(Dispatchers.Main) { preferences.sessions.restorePlaybackSelection() }
            assertEquals(song.id, saved.songID)
            assertEquals(position, saved.positionMs)
            val queue = requireNotNull(saved.queue)
            assertTrue(queue.shuffled)
            assertEquals(ids.toSet(), queue.ids.toSet())
            proof.writeText(queue.ids.joinToString("\n"))
            println("SHUFFLE-511 antes de reiniciar ${queue.ids} · $position ms")
        } else {
            awaitRestoredPosition(controller, song, position)
            val sequence = proof.readLines()
            awaitPlayer(controller, "misma cola y contexto tras reiniciar") {
                shuffleModeEnabled && sessionExtras.getString(NowPlayingController.CONTEXT) == title &&
                    sessionExtras.getStringArrayList(NowPlayingController.QUEUE_IDS) == sequence
            }
            println("SHUFFLE-511 después de reiniciar $sequence · $position ms")
            proof.delete()
        }
    }

    @Test fun unavailableTrackDoesNotDonateItsPosition() = withSession { controller, catalog ->
        val mode = InstrumentationRegistry.getArguments().getString("soniqPositionSaf")
        assumeTrue("Requires the isolated SAF fixture", mode == "revoke")
        val song = catalog.single { it.title == "Horizonte FLAC" }
        val position = minOf(18_321L, requireNotNull(song.duration) / 2)
        assertTrue(position > 0)
        withSoniqActivity { scenario ->
            select(controller, song)
            awaitPlayer(controller, "pista SAF antes de retirar el permiso") {
                currentMediaItem?.mediaId == song.id && isPlaying
            }
            onPlayer(controller) { pause(); seekTo(position) }
            awaitPosition(controller, position)
            removeTask(scenario, controller)
        }

        context.contentResolver.releasePersistableUriPermission(song.uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        AppContainer.from(context).library.refreshCatalog(forceMetadata = false)
        withSoniqActivity {
            withController { restored ->
                awaitPlayer(restored, "el reemplazo disponible se prepara desde cero") {
                    currentMediaItem?.mediaId?.let { it != song.id } == true &&
                        playbackState == Player.STATE_READY && !playWhenReady && currentPosition == 0L
                }
                val search = kotlinx.coroutines.withTimeoutOrNull(5_000) {
                    var editable: AccessibilityNodeInfo? = null
                    while (editable == null) {
                        editable = SoniqUiEvidence.appRoot()?.let(::findEditable)
                        if (editable == null) delay(50)
                    }
                    editable
                } ?: error("No se encontró el buscador del catálogo")
                assertTrue("La búsqueda del fixture debe aplicarse",
                    search.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, Bundle().apply {
                        putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, song.title)
                    }))
                bounds(song.title)
                bounds("Sin acceso · toca para recuperarlo")
            }
        }
    }

    private suspend fun removeTask(scenario: ActivityScenario<MainActivity>, controller: MediaController) {
        scenario.onActivity { it.finishAndRemoveTask() }
        awaitPlayer(controller, "sesión cerrada al retirar la tarea") { !isConnected }
    }

    @Suppress("DEPRECATION") // Android still exposes this app's own services.
    private suspend fun awaitServiceStopped() {
        val manager = context.getSystemService(ActivityManager::class.java)
        kotlinx.coroutines.withTimeout(8_000) {
            while (manager.getRunningServices(Int.MAX_VALUE).any { it.service.className == AudioPlayerService::class.java.name }) {
                delay(50)
            }
        }
    }

    private suspend fun awaitRestoredPosition(controller: MediaController, song: Song, positionMs: Long) =
        awaitPlayer(controller, "posición guardada de " + song.title + " en pausa") {
            currentMediaItem?.mediaId == song.id && playbackState == Player.STATE_READY &&
                !playWhenReady && !isPlaying && currentPosition == positionMs
        }

    private suspend fun handle(song: Song): Rect =
        bounds(context.getString(mx.musicalesdoris.soniq.R.string.reorder_song, song.title))

    private suspend fun orderedHandles(first: Song, second: Song): Pair<Rect, Rect> {
        val order = kotlinx.coroutines.withTimeoutOrNull(5_000) {
            var handles = handle(first) to handle(second)
            while (handles.first.centerY() >= handles.second.centerY()) {
                delay(50)
                handles = handle(first) to handle(second)
            }
            handles
        }
        return requireNotNull(order) { "Las asas de ${first.title} y ${second.title} no aparecen en ese orden" }
    }

    private suspend fun openPlayerBounds(): Rect {
        val label = context.getString(mx.musicalesdoris.soniq.R.string.open_player)
        return Rect().also(awaitUiNode(label) {
            SoniqUiEvidence.hasTag(it, SoniqUiTags.OPEN_PLAYER) && SoniqUiEvidence.hasDescription(it, label)
        }::getBoundsInScreen)
    }

    private suspend fun elapsedBounds(tag: String, expected: String): Rect =
        Rect().also(awaitUiNode("$tag muestra $expected") {
            SoniqUiEvidence.hasTag(it, tag) && it.text?.toString() == expected
        }::getBoundsInScreen)

    private suspend fun bounds(label: String): Rect =
        Rect().also(awaitUiNode(label) {
            label == it.contentDescription?.toString() || label == it.text?.toString()
        }::getBoundsInScreen)

    private suspend fun awaitUiNode(
        label: String, predicate: (AccessibilityNodeInfo) -> Boolean
    ): AccessibilityNodeInfo = kotlinx.coroutines.withTimeoutOrNull(5_000) {
        var node: AccessibilityNodeInfo? = null
        while (node == null) {
            node = SoniqUiEvidence.appRoot()?.let { root ->
                SoniqUiEvidence.find(root) { candidate ->
                    predicate(candidate) && candidate.refresh() && candidate.isVisibleToUser &&
                        !Rect().also(candidate::getBoundsInScreen).isEmpty
                }
            }
            if (node == null) delay(50)
        }
        node
    } ?: error("Elemento ausente en reproducción: $label")

    private fun findEditable(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        val setText = AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_TEXT
        if (node.isVisibleToUser && setText in node.actionList) return node
        return (0 until node.childCount).firstNotNullOfOrNull { index ->
            node.getChild(index)?.let(::findEditable)
        }
    }

    private fun tap(rect: Rect) {
        val downTime = SystemClock.uptimeMillis()
        inject(downTime, MotionEvent.ACTION_DOWN, rect.centerX(), rect.centerY())
        inject(downTime, MotionEvent.ACTION_UP, rect.centerX(), rect.centerY())
    }

    private suspend fun swipe(handle: Rect, destinationY: Int) {
        val downTime = SystemClock.uptimeMillis()
        val x = handle.centerX()
        val start = handle.centerY()
        inject(downTime, MotionEvent.ACTION_DOWN, x, start)
        // Cross the touch slop immediately, as with a finger drag without a long press.
        for (step in 1..10) {
            delay(14)
            inject(downTime, MotionEvent.ACTION_MOVE, x, start + (destinationY - start) * step / 10)
        }
        inject(downTime, MotionEvent.ACTION_UP, x, destinationY)
    }

    private fun inject(downTime: Long, action: Int, x: Int, y: Int) {
        val event = MotionEvent.obtain(downTime, SystemClock.uptimeMillis(), action, x.toFloat(), y.toFloat(), 0)
        try {
            event.source = InputDevice.SOURCE_TOUCHSCREEN
            assertTrue(InstrumentationRegistry.getInstrumentation().uiAutomation.injectInputEvent(event, true))
        } finally {
            event.recycle()
        }
    }

    private fun withSession(block: suspend (MediaController, List<Song>) -> Unit) = runBlocking {
        assumeTrue("Requires the isolated catalog", InstrumentationRegistry.getArguments().getString("soniqPlayback") == "true")
        prepareSoniqUiFixture()
        val songs = AppContainer.from(context).library.snapshot()
        withController { block(it, songs) }
    }

    private suspend fun withController(block: suspend (MediaController) -> Unit) {
        val token = SessionToken(context, ComponentName(context, AudioPlayerService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        try {
            block(future.get(15, TimeUnit.SECONDS))
        } finally {
            withContext(Dispatchers.Main) { MediaController.releaseFuture(future) }
        }
    }

    private suspend fun select(
        controller: MediaController, song: Song, keepingQueue: Boolean = false, contextTitle: String? = null
    ) {
        command(controller, NowPlayingController.selectCommand, Bundle().apply {
            putString(NowPlayingController.SONG_ID, song.id)
            putBoolean(NowPlayingController.KEEP_QUEUE, keepingQueue)
            putString(NowPlayingController.CONTEXT, contextTitle)
        })
    }

    private suspend fun command(controller: MediaController, command: SessionCommand, extras: Bundle = Bundle.EMPTY) {
        val result = onPlayer(controller) { sendCustomCommand(command, extras) }
        assertEquals(command.customAction, SessionResult.RESULT_SUCCESS, result.get(10, TimeUnit.SECONDS).resultCode)
    }

    private suspend fun awaitPosition(controller: MediaController, position: Long) =
        awaitPlayer(controller, "salto a " + position) { !isPlaying && currentPosition == position }

    private suspend fun awaitPlayer(controller: MediaController, message: String, condition: MediaController.() -> Boolean) {
        val matched = kotlinx.coroutines.withTimeoutOrNull(8_000) {
            while (!onPlayer(controller, condition)) delay(35)
            true
        }
        val diagnostic = onPlayer(controller) {
            "track=" + currentMediaItem?.mediaId + ", state=" + playbackState + ", position=" + currentPosition +
                ", playing=" + isPlaying + ", requested=" + playWhenReady + ", error=" + playerError +
                ", queue=" + sessionExtras.getStringArrayList(NowPlayingController.QUEUE_IDS) +
                ", contexto=" + sessionExtras.getString(NowPlayingController.CONTEXT)
        }
        assertTrue(message + ": " + diagnostic, matched == true)
    }

    private suspend fun <T> onPlayer(controller: MediaController, block: MediaController.() -> T): T =
        withContext(Dispatchers.Main) { controller.block() }
}
