package mx.musicalesdoris.soniq.player

import android.content.ComponentName
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Bundle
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

    private fun withSession(block: suspend (MediaController, List<Song>) -> Unit) = runBlocking {
        assumeTrue("Requires the isolated catalog", InstrumentationRegistry.getArguments().getString("soniqPlayback") == "true")
        val songs = AppContainer.from(context).library.snapshot()
        val token = SessionToken(context, ComponentName(context, AudioPlayerService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        try {
            block(future.get(15, TimeUnit.SECONDS), songs)
        } finally {
            withContext(Dispatchers.Main) { MediaController.releaseFuture(future) }
        }
    }

    private suspend fun select(controller: MediaController, song: Song, keepingQueue: Boolean = false) {
        command(controller, NowPlayingController.selectCommand, Bundle().apply {
            putString(NowPlayingController.SONG_ID, song.id)
            putBoolean(NowPlayingController.KEEP_QUEUE, keepingQueue)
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
                ", playing=" + isPlaying + ", requested=" + playWhenReady + ", error=" + playerError
        }
        assertTrue(message + ": " + diagnostic, matched == true)
    }

    private suspend fun <T> onPlayer(controller: MediaController, block: MediaController.() -> T): T =
        withContext(Dispatchers.Main) { controller.block() }
}
