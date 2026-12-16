package mx.musicalesdoris.soniq.player

import android.app.ActivityManager
import android.content.ComponentName
import android.content.Intent
import android.graphics.Rect
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Bundle
import android.os.SystemClock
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import mx.musicalesdoris.soniq.MainActivity
import mx.musicalesdoris.soniq.library.Song
import mx.musicalesdoris.soniq.platform.AppContainer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Run on the isolated device after importing the three long stage-1 songs and the M4A fixture. */
@RunWith(AndroidJUnit4::class)
@OptIn(UnstableApi::class)
class PlaybackSessionTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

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
                    sessionExtras.getString(NowPlayingController.CONTEXT) == title &&
                        sessionExtras.getStringArrayList(NowPlayingController.QUEUE_IDS) == order.map(Song::id) &&
                        if (index == titles.lastIndex) currentMediaItem?.mediaId in order.map(Song::id)
                        else currentMediaItem?.mediaId == order[1].id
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
        val all = catalog.map(Song::id)

        select(controller, flac)
        awaitPlayer(controller, "FLAC reproduciéndose") { currentMediaItem?.mediaId == flac.id && isPlaying }
        onPlayer(controller) { pause(); seekTo(2_900) }
        awaitPosition(controller, 2_900)
        onPlayer(controller) { seekToPrevious() }
        awaitPlayer(controller, "anterior por debajo del umbral") { currentMediaItem?.mediaId == mp3.id && isPlaying }

        select(controller, flac)
        awaitPlayer(controller, "FLAC listo") { currentMediaItem?.mediaId == flac.id && playbackState == Player.STATE_READY }
        onPlayer(controller) { pause(); seekTo(3_000) }
        awaitPosition(controller, 3_000)
        onPlayer(controller) { seekToPrevious() }
        awaitPlayer(controller, "en el umbral aún retrocede") { currentMediaItem?.mediaId == mp3.id && isPlaying }

        select(controller, flac)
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
        onPlayer(controller) { seekToNext() }
        awaitPlayer(controller, "avance aleatorio explícito") { currentMediaItem?.mediaId != short.id && isPlaying }
        onPlayer(controller) { repeatMode = Player.REPEAT_MODE_OFF; shuffleModeEnabled = false }
        select(controller, short, keepingQueue = true)
        awaitPlayer(controller, "fin sin avance circular") {
            currentMediaItem?.mediaId == short.id && playbackState == Player.STATE_ENDED && !playWhenReady
        }
        assertFalse(onPlayer(controller) { isCommandAvailable(Player.COMMAND_SEEK_TO_NEXT) })

        select(controller, mp3)
        awaitPlayer(controller, "MP3 listo") { currentMediaItem?.mediaId == mp3.id && isPlaying }
        onPlayer(controller) { seekTo(duration - 300) }
        awaitPlayer(controller, "transición automática secuencial a FLAC") { currentMediaItem?.mediaId == flac.id && isPlaying }
        assertEquals(all, onPlayer(controller) { sessionExtras.getStringArrayList(NowPlayingController.QUEUE_IDS) })
        onPlayer(controller) { pause() }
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
        val position = ActivityScenario.launch(MainActivity::class.java).use {
            select(controller, flac)
            awaitPlayer(controller, "FLAC activo con Activity") { currentMediaItem?.mediaId == flac.id && isPlaying }
            onPlayer(controller) { currentPosition }
        }
        awaitPlayer(controller, "FLAC avanza con Activity destruida") {
            currentMediaItem?.mediaId == flac.id && isPlaying && currentPosition > position + 500
        }
        ActivityScenario.launch(MainActivity::class.java).use {
            awaitPlayer(controller, "Activity nueva conserva sesión") {
                currentMediaItem?.mediaId == flac.id && isPlaying && currentPosition > position + 500
            }
            onPlayer(controller) { pause() }
        }
    }

    @Test fun aShortDragOnTheHandleReordersTheLiveQueue() = withSession { controller, catalog ->
        val flac = catalog.single { it.title == "Tono FLAC SONIQ" }
        val ids = catalog.map(Song::id)
        val selection = ids.indexOf(flac.id)
        val first = catalog[selection + 1]
        val second = catalog[selection + 2]
        val changed = ids.toMutableList().apply { removeAt(selection + 2); add(selection + 1, second.id) }
        val (openPlayer, openQueue) = with(context.resources) {
            getString(mx.musicalesdoris.soniq.R.string.open_player) to getString(mx.musicalesdoris.soniq.R.string.playback_queue)
        }

        ActivityScenario.launch(MainActivity::class.java).use {
            select(controller, flac)
            awaitPlayer(controller, "pista actual activa") { currentMediaItem?.mediaId == flac.id && isPlaying }
            tap(bounds(openPlayer))
            tap(bounds(openQueue))

            onPlayer(controller) { repeatMode = Player.REPEAT_MODE_ONE; shuffleModeEnabled = true }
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
                shuffleModeEnabled = false
                repeatMode = Player.REPEAT_MODE_OFF
                seekToNext()
            }
            awaitPlayer(controller, "el avance usa el nuevo orden") { currentMediaItem?.mediaId == second.id && isPlaying }
            command(controller, NowPlayingController.clearCommand)
            awaitPlayer(controller, "limpieza de la cola reordenada") {
                sessionExtras.getStringArrayList(NowPlayingController.QUEUE_IDS) == changed.take(selection + 2)
            }
            onPlayer(controller) { pause() }
        }
    }

    @Test fun restoresPositionAfterRemovingTask() = withSession { controller, catalog ->
        val song = catalog.single { it.title == "Tono FLAC SONIQ" }
        val position = 12_347L
        val title = "Contexto de prueba"

        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            select(controller, song, contextTitle = title)
            awaitPlayer(controller, "FLAC antes de retirar la tarea") {
                currentMediaItem?.mediaId == song.id && isPlaying
            }
            onPlayer(controller) { pause(); seekTo(position) }
            awaitPosition(controller, position)
            scenario.onActivity { it.finishAndRemoveTask() }
            awaitPlayer(controller, "sesión cerrada al retirar la tarea") { !isConnected }
        }

        ActivityScenario.launch(MainActivity::class.java).use {
            withController { restored ->
                awaitPlayer(restored, "misma pista, posición exacta y contexto en pausa") {
                    currentMediaItem?.mediaId == song.id && playbackState == Player.STATE_READY &&
                        !playWhenReady && !isPlaying && currentPosition == position &&
                        sessionExtras.getString(NowPlayingController.CONTEXT) == title
                }
                bounds("0:12")
                tap(bounds(context.getString(mx.musicalesdoris.soniq.R.string.open_player)))
                bounds("0:12")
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
        val activePosition = ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            select(controller, mp3)
            awaitPlayer(controller, "MP3 listo") { currentMediaItem?.mediaId == mp3.id && isPlaying }
            onPlayer(controller) { seekTo(16_234) }
            awaitPlayer(controller, "MP3 avanza desde el salto") { isPlaying && currentPosition >= 16_234 }
            val before = onPlayer(controller) { currentPosition }
            removeTask(scenario, controller)
            // The controller projects a position while playing. The service saves the engine's position.
            val saved = withContext(Dispatchers.Main) { AppContainer.from(context).preferences.restorePlaybackSelection() }
            assertEquals(mp3.id, saved.songID)
            assertTrue(
                "posición de cierre: " + before + " ms en el cliente, " + saved.positionMs + " ms guardados",
                saved.positionMs in (before - 500)..(before + 1_500)
            )
            saved.positionMs
        }

        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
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
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                withController { restored -> awaitRestoredPosition(restored, m4a, nearEnd) }
                scenario.onActivity { it.finishAndRemoveTask() }
                awaitServiceStopped()
            }
        }

        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            withController { current ->
                awaitRestoredPosition(current, m4a, nearEnd)
                select(current, mp3)
                scenario.onActivity { it.finishAndRemoveTask() }
            }
            awaitServiceStopped()
        }

        ActivityScenario.launch(MainActivity::class.java).use {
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
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            select(controller, short)
            command(controller, NowPlayingController.clearCommand)
            awaitPlayer(controller, "fin natural de la última pista") {
                currentMediaItem?.mediaId == short.id && playbackState == Player.STATE_ENDED && !playWhenReady
            }
            removeTask(scenario, controller)
        }
        ActivityScenario.launch(MainActivity::class.java).use {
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
        val saved = withContext(Dispatchers.Main) { preferences.restorePlaybackSelection() }
        assertEquals(song.id, saved.songID)
        assertTrue("posición persistida periódicamente", saved.positionMs >= 24_000)
        onPlayer(controller) { pause() }
    }

    @Test fun restoresAfterAndroidRestart() = withSession { controller, catalog ->
        val phase = InstrumentationRegistry.getArguments().getString("soniqRebootPhase")
        assumeTrue("Requires a reboot of the isolated emulator between phases", phase == "write" || phase == "verify")
        val song = catalog.single { it.title == "Tono M4A SONIQ" }
        val position = 21_543L

        if (phase == "write") {
            select(controller, song)
            awaitPlayer(controller, "M4A antes del reinicio") { currentMediaItem?.mediaId == song.id && isPlaying }
            onPlayer(controller) { pause(); seekTo(position) }
            awaitPosition(controller, position)
            val preferences = AppContainer.from(context).preferences
            val saved = withContext(Dispatchers.Main) { preferences.restorePlaybackSelection() }
            assertEquals(song.id, saved.songID)
            assertEquals(position, saved.positionMs)
        } else {
            awaitRestoredPosition(controller, song, position)
        }
    }

    @Test fun unavailableTrackDoesNotDonateItsPosition() = withSession { controller, catalog ->
        val mode = InstrumentationRegistry.getArguments().getString("soniqPositionSaf")
        assumeTrue("Requires the isolated SAF fixture", mode == "revoke")
        val song = catalog.single { it.title == "Horizonte FLAC" }
        val position = minOf(18_321L, requireNotNull(song.duration) / 2)
        assertTrue(position > 0)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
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
        ActivityScenario.launch(MainActivity::class.java).use {
            withController { restored ->
                awaitPlayer(restored, "el reemplazo disponible se prepara desde cero") {
                    currentMediaItem?.mediaId?.let { it != song.id } == true &&
                        playbackState == Player.STATE_READY && !playWhenReady && currentPosition == 0L
                }
                val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
                val search = kotlinx.coroutines.withTimeoutOrNull(5_000) {
                    var editable: AccessibilityNodeInfo? = null
                    while (editable == null) {
                        editable = automation.rootInActiveWindow?.let(::findEditable)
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

    private suspend fun bounds(label: String): Rect {
        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        return kotlinx.coroutines.withTimeoutOrNull(5_000) {
            var found: Rect? = null
            while (found == null) {
                found = automation.rootInActiveWindow?.let { findBounds(it, label) }
                if (found == null) delay(50)
            }
            found
        } ?: error("Elemento ausente en reproducción: $label")
    }

    private fun findEditable(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        val setText = AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_TEXT
        if (node.isVisibleToUser && setText in node.actionList) return node
        return (0 until node.childCount).firstNotNullOfOrNull { index ->
            node.getChild(index)?.let(::findEditable)
        }
    }

    private fun findBounds(node: AccessibilityNodeInfo, label: String): Rect? {
        if (label == node.contentDescription?.toString() || label == node.text?.toString()) {
            // The same lazy item keeps its accessibility ID after moving. Query fresh screen bounds.
            if (!node.refresh() || !node.isVisibleToUser) return null
            return Rect().also(node::getBoundsInScreen)
        }
        return (0 until node.childCount).firstNotNullOfOrNull { index ->
            node.getChild(index)?.let { findBounds(it, label) }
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
        assertEquals(SessionResult.RESULT_SUCCESS, result.get(10, TimeUnit.SECONDS).resultCode)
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
