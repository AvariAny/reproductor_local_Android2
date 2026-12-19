package mx.musicalesdoris.soniq.platform.media

import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import androidx.annotation.OptIn
import androidx.core.content.ContextCompat
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import androidx.media3.session.SessionToken
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import mx.musicalesdoris.soniq.player.AudioPlayerService
import mx.musicalesdoris.soniq.player.NowPlayingController

@OptIn(UnstableApi::class)
class MediaSessionConnection(context: Context) : AutoCloseable {
    data class Playback(
        val selectedSongID: String? = null,
        val isPlaying: Boolean = false,
        val playWhenReady: Boolean = false,
        val currentTime: Long = 0,
        val duration: Long? = null,
        val canAdvance: Boolean = false,
        val repeatsSong: Boolean = false,
        val shufflesSongs: Boolean = false,
        val queueIDs: List<String> = emptyList(),
        val contextTitle: String? = null,
        val failed: Boolean = false,
        val disconnected: Boolean = false
    ) {
        val progress: Float get() = duration?.let { (currentTime.toFloat() / it).coerceIn(0f, 1f) } ?: 0f
    }

    private val executor = ContextCompat.getMainExecutor(context)
    private val mutablePlayback = MutableStateFlow(Playback())
    val playback = mutablePlayback.asStateFlow()
    private var controller: MediaController? = null
    private var closed = false
    private var pendingSelection: Bundle? = null
    private val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) = updatePlayback()
    }
    private val future = MediaController.Builder(
        context, SessionToken(context, ComponentName(context, AudioPlayerService::class.java))
    ).setListener(object : MediaController.Listener {
        override fun onDisconnected(controller: MediaController) {
            if (!closed) mutablePlayback.value = Playback(disconnected = true)
            this@MediaSessionConnection.controller = null
        }

        override fun onExtrasChanged(controller: MediaController, extras: Bundle) {
            updatePlayback()
        }
    }).buildAsync()

    init {
        future.addListener({
            if (!closed) {
                val connected = runCatching { future.get() }.getOrNull()
                controller = connected
                if (connected == null) mutablePlayback.value = Playback(disconnected = true)
                else {
                    connected.addListener(listener)
                    updatePlayback()
                    pendingSelection?.let { send(NowPlayingController.selectCommand, it) }
                    pendingSelection = null
                }
            }
        }, executor)
    }

    fun select(songID: String, preservingQueue: Boolean = false, contextTitle: String? = null) {
        val extras = Bundle().apply {
            putString(NowPlayingController.SONG_ID, songID)
            putBoolean(NowPlayingController.KEEP_QUEUE, preservingQueue)
            putString(NowPlayingController.CONTEXT, contextTitle)
        }
        sendSelection(extras)
    }

    fun playCollection(ids: List<String>, startingID: String?, shuffled: Boolean, contextTitle: String) {
        sendSelection(Bundle().apply {
            putString(NowPlayingController.SONG_ID, startingID)
            putStringArrayList(NowPlayingController.COLLECTION_IDS, ArrayList(ids))
            putBoolean(NowPlayingController.COLLECTION_SHUFFLE, shuffled)
            putString(NowPlayingController.CONTEXT, contextTitle)
        })
    }

    private fun sendSelection(extras: Bundle) {
        if (controller == null && !mutablePlayback.value.disconnected) pendingSelection = extras
        else send(NowPlayingController.selectCommand, extras)
    }

    fun togglePlayback() {
        val current = controller ?: return
        if (current.currentMediaItem == null) return
        if (playback.value.playWhenReady) current.pause() else current.play()
    }

    fun seek(positionMs: Long) { controller?.seekTo(positionMs) }
    internal fun precisePosition(songID: String): Long? = controller?.takeIf {
        it.isCommandAvailable(Player.COMMAND_GET_CURRENT_MEDIA_ITEM) && it.currentMediaItem?.mediaId == songID
    }?.currentPosition

    internal fun seekLyrics(songID: String, targetMs: Long) {
        if (precisePosition(songID) != null) seek(targetMs)
    }

    fun nextSong() { controller?.seekToNext() }
    fun previousSong() { controller?.seekToPrevious() }
    fun toggleShuffle() { controller?.let { it.shuffleModeEnabled = !it.shuffleModeEnabled } }
    fun toggleRepeat() {
        controller?.let { it.repeatMode = if (it.repeatMode == Player.REPEAT_MODE_ONE) Player.REPEAT_MODE_OFF else Player.REPEAT_MODE_ONE }
    }

    fun moveUpcoming(songID: String, targetID: String, after: Boolean, onResult: (Boolean) -> Unit) {
        send(NowPlayingController.moveCommand, Bundle().apply {
            putString(NowPlayingController.SONG_ID, songID)
            putString(NowPlayingController.TARGET_ID, targetID)
            putBoolean(NowPlayingController.AFTER, after)
        }, onResult)
    }

    fun clearUpcomingQueue() = send(NowPlayingController.clearCommand, Bundle.EMPTY)

    private fun send(command: SessionCommand, extras: Bundle, onResult: (Boolean) -> Unit = {}) {
        val connected = controller
        if (connected == null) {
            onResult(false)
            return
        }
        val result = connected.sendCustomCommand(command, extras)
        result.addListener({
            val isCurrent = !closed && controller === connected
            val success = if (isCurrent) {
                val code = runCatching { result.get().resultCode }.getOrDefault(SessionResult.RESULT_ERROR_UNKNOWN)
                if (code < 0) mutablePlayback.value = mutablePlayback.value.copy(failed = true)
                code == SessionResult.RESULT_SUCCESS
            } else false
            onResult(success)
        }, executor)
    }

    fun updatePlayback() {
        val current = controller ?: return
        val extras = current.sessionExtras
        mutablePlayback.value = Playback(
            selectedSongID = current.currentMediaItem?.mediaId,
            isPlaying = current.isPlaying,
            playWhenReady = current.playWhenReady && current.playbackState != Player.STATE_ENDED && current.playerError == null,
            currentTime = current.currentPosition,
            duration = current.duration.takeIf { it != C.TIME_UNSET && it > 0 },
            canAdvance = current.isCommandAvailable(Player.COMMAND_SEEK_TO_NEXT),
            repeatsSong = current.repeatMode == Player.REPEAT_MODE_ONE,
            shufflesSongs = current.shuffleModeEnabled,
            queueIDs = extras.getStringArrayList(NowPlayingController.QUEUE_IDS).orEmpty(),
            contextTitle = extras.getString(NowPlayingController.CONTEXT),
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
