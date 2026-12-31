package mx.musicalesdoris.soniq.player.audio

import androidx.media3.common.Player
import mx.musicalesdoris.soniq.player.queue.RepeatMode

/** Effective transport phase projected from the Media3 player. */
enum class PlaybackPhase {
    IDLE, LOADING, BUFFERING, PLAYING, PAUSED, INTERRUPTED, ENDED, FAILED;

    companion object {
        internal fun fromMedia(
            state: Int, wantsPlayback: Boolean, isPlaying: Boolean, suppressionReason: Int, hasError: Boolean
        ): PlaybackPhase = when {
            hasError -> FAILED
            state == Player.STATE_ENDED -> ENDED
            wantsPlayback && suppressionReason != Player.PLAYBACK_SUPPRESSION_REASON_NONE -> INTERRUPTED
            isPlaying -> PLAYING
            state == Player.STATE_BUFFERING && wantsPlayback -> BUFFERING
            state == Player.STATE_BUFFERING -> LOADING
            state == Player.STATE_READY -> PAUSED
            else -> IDLE
        }
    }
}

data class PlaybackState(
    val selectedSongID: String? = null,
    val phase: PlaybackPhase = PlaybackPhase.IDLE,
    /** Media3 keeps playback requested during transient suppression. */
    val playWhenReady: Boolean = false,
    val clock: PlaybackProgress = PlaybackProgress(),
    val canAdvance: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val shufflesSongs: Boolean = false,
    val queueIDs: List<String> = emptyList(),
    val contextTitle: String? = null,
    val commandFailed: Boolean = false,
    val disconnected: Boolean = false
) {
    val failed get() = phase == PlaybackPhase.FAILED
    val isPlaying get() = phase == PlaybackPhase.PLAYING
    val loading get() = phase == PlaybackPhase.LOADING || phase == PlaybackPhase.BUFFERING
    val canPause get() = playWhenReady && phase != PlaybackPhase.FAILED && phase != PlaybackPhase.ENDED

    val currentTime get() = clock.positionMs
    val duration get() = clock.durationMs
    val progress get() = clock.fraction
}
