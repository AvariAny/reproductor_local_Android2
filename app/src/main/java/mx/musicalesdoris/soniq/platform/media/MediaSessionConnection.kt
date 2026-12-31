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
import mx.musicalesdoris.soniq.player.audio.AudioPlayerService
import mx.musicalesdoris.soniq.player.audio.AudioPlaying
import mx.musicalesdoris.soniq.player.audio.NowPlayingController
import mx.musicalesdoris.soniq.player.audio.PlaybackProgress
import mx.musicalesdoris.soniq.player.audio.PlaybackState
import mx.musicalesdoris.soniq.player.audio.mediaMode
import mx.musicalesdoris.soniq.player.audio.repeatFromMedia

@OptIn(UnstableApi::class)
class MediaSessionConnection(context: Context) : AudioPlaying {


    private val executor = ContextCompat.getMainExecutor(context)
    private val mutablePlayback = MutableStateFlow(PlaybackState())
    override val playback = mutablePlayback.asStateFlow()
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
            if (!closed) mutablePlayback.value = PlaybackState(disconnected = true)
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
                if (connected == null) mutablePlayback.value = PlaybackState(disconnected = true)
                else {
                    connected.addListener(listener)
                    updatePlayback()
                    pendingSelection?.let { send(NowPlayingController.selectCommand, it) }
                    pendingSelection = null
                }
            }
        }, executor)
    }

    override fun select(songID: String, preservingQueue: Boolean, contextTitle: String?) {
        val extras = Bundle().apply {
            putString(NowPlayingController.SONG_ID, songID)
            putBoolean(NowPlayingController.KEEP_QUEUE, preservingQueue)
            putString(NowPlayingController.CONTEXT, contextTitle)
        }
        sendSelection(extras)
    }

    override fun playCollection(ids: List<String>, startingID: String?, shuffled: Boolean, contextTitle: String) {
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

    override fun togglePlayback() {
        val current = controller ?: return
        if (current.currentMediaItem == null) return
        if (playback.value.playWhenReady) current.pause() else {
            if (current.playerError != null) current.prepare()
            current.play()
        }
    }

    override fun seek(positionMs: Long) { controller?.seekTo(positionMs) }
    override fun precisePosition(songID: String): Long? = controller?.takeIf {
        it.isCommandAvailable(Player.COMMAND_GET_CURRENT_MEDIA_ITEM) && it.currentMediaItem?.mediaId == songID
    }?.currentPosition

    override fun seekLyrics(songID: String, targetMs: Long) {
        if (precisePosition(songID) != null) seek(targetMs)
    }

    override fun nextSong() { controller?.seekToNext() }
    override fun previousSong() { controller?.seekToPrevious() }
    override fun toggleShuffle() { controller?.let { it.shuffleModeEnabled = !it.shuffleModeEnabled } }
    override fun toggleRepeat() {
        controller?.let { it.repeatMode = repeatFromMedia(it.repeatMode).next().mediaMode }
    }

    override fun moveUpcoming(songID: String, targetID: String, after: Boolean, onResult: (Boolean) -> Unit) {
        send(NowPlayingController.moveCommand, Bundle().apply {
            putString(NowPlayingController.SONG_ID, songID)
            putString(NowPlayingController.TARGET_ID, targetID)
            putBoolean(NowPlayingController.AFTER, after)
        }, onResult)
    }

    override fun clearUpcomingQueue() = send(NowPlayingController.clearCommand, Bundle.EMPTY)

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
                if (code < 0) mutablePlayback.value = mutablePlayback.value.copy(commandFailed = true)
                code == SessionResult.RESULT_SUCCESS
            } else false
            onResult(success)
        }, executor)
    }

    override fun updateClock() {
        val current = controller ?: return
        val state = mutablePlayback.value
        if (current.currentMediaItem?.mediaId != state.selectedSongID) return
        val clock = PlaybackProgress(current.currentPosition, current.duration.takeIf { it > 0 })
        if (clock != state.clock) mutablePlayback.value = state.copy(clock = clock)
    }

    override fun updatePlayback() {
        val current = controller ?: return
        val extras = current.sessionExtras
        mutablePlayback.value = PlaybackState(
            selectedSongID = current.currentMediaItem?.mediaId,
            isPlaying = current.isPlaying,
            loading = current.playbackState == Player.STATE_BUFFERING,
            playWhenReady = current.playWhenReady && current.playbackState != Player.STATE_ENDED && current.playerError == null,
            clock = PlaybackProgress(current.currentPosition, current.duration.takeIf { it != C.TIME_UNSET && it > 0 }),
            canAdvance = current.isCommandAvailable(Player.COMMAND_SEEK_TO_NEXT),
            repeatMode = repeatFromMedia(current.repeatMode),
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
