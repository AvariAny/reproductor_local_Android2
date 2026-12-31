package mx.musicalesdoris.soniq.player.audio

import mx.musicalesdoris.soniq.player.queue.RepeatMode

data class PlaybackState(
    val selectedSongID: String? = null,
    val loading: Boolean = false,
    val isPlaying: Boolean = false,
    val playWhenReady: Boolean = false,
    val clock: PlaybackProgress = PlaybackProgress(),
    val canAdvance: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val shufflesSongs: Boolean = false,
    val queueIDs: List<String> = emptyList(),
    val contextTitle: String? = null,
    val commandFailed: Boolean = false,
    val failed: Boolean = false,
    val disconnected: Boolean = false
) {
    val currentTime get() = clock.positionMs
    val duration get() = clock.durationMs
    val progress get() = clock.fraction
}
