package mx.musicalesdoris.soniq.platform.media

import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionResult
import androidx.media3.session.SessionToken
import java.util.concurrent.Executor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import mx.musicalesdoris.soniq.player.AudioPlayerService
import mx.musicalesdoris.soniq.player.NowPlayingController

class MediaSessionConnection(context: Context) : AutoCloseable {
    data class Playback(
        val selectedSongID: String? = null,
        val isPlaying: Boolean = false,
        val playWhenReady: Boolean = false,
        val currentTime: Long = 0,
        val duration: Long? = null,
        val canAdvance: Boolean = false,
        val failed: Boolean = false,
        val disconnected: Boolean = false
    )

    private val executor: Executor = context.mainExecutorCompat()
    private val mutablePlayback = MutableStateFlow(Playback())
    val playback = mutablePlayback.asStateFlow()
    private var controller: MediaController? = null
    private var closed = false
    private var pendingSelection: String? = null
    private val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) = updatePlayback()
    }
    private val future = MediaController.Builder(
        context,
        SessionToken(context, ComponentName(context, AudioPlayerService::class.java))
    ).setListener(object : MediaController.Listener {
        override fun onDisconnected(controller: MediaController) {
            if (!closed) mutablePlayback.value = Playback(disconnected = true)
            this@MediaSessionConnection.controller = null
        }
    }).buildAsync()

    init {
        future.addListener({
            if (!closed) {
                val connected = runCatching { future.get() }.getOrNull()
                controller = connected
                connected?.addListener(listener)
                if (connected == null) mutablePlayback.value = Playback(disconnected = true)
                else {
                    updatePlayback()
                    pendingSelection?.let { songID ->
                        pendingSelection = null
                        select(songID)
                    }
                }
            }
        }, executor)
    }

    fun select(songID: String) {
        val connected = controller
        if (connected == null) {
            if (!mutablePlayback.value.disconnected) pendingSelection = songID
            return
        }
        val extras = Bundle().apply { putString(NowPlayingController.SONG_ID, songID) }
        val result = connected.sendCustomCommand(NowPlayingController.selectCommand, extras)
        result.addListener({
            if (!closed && controller === connected) {
                val code = runCatching { result.get().resultCode }.getOrDefault(SessionResult.RESULT_ERROR_UNKNOWN)
                if (code < 0) mutablePlayback.value = mutablePlayback.value.copy(failed = true)
            }
        }, executor)
    }

    fun togglePlayback() {
        val current = controller ?: return
        if (current.currentMediaItem == null) return
        if (current.playWhenReady && current.playbackState != Player.STATE_ENDED && current.playerError == null) {
            current.pause()
        } else {
            current.play()
        }
    }

    fun nextSong() {
        controller?.let { if (it.hasNextMediaItem()) it.seekToNextMediaItem() }
    }

    fun updatePlayback() {
        val current = controller ?: return
        mutablePlayback.value = Playback(
            selectedSongID = current.currentMediaItem?.mediaId,
            isPlaying = current.isPlaying,
            playWhenReady = current.playWhenReady && current.playbackState != Player.STATE_ENDED &&
                current.playerError == null,
            currentTime = current.currentPosition,
            duration = current.duration.takeIf { it != C.TIME_UNSET && it > 0 },
            canAdvance = current.hasNextMediaItem(),
            failed = current.playerError != null
        )
    }

    override fun close() {
        closed = true
        controller?.removeListener(listener)
        controller = null
        MediaController.releaseFuture(future)
    }
}

private fun Context.mainExecutorCompat(): Executor =
    androidx.core.content.ContextCompat.getMainExecutor(this)
