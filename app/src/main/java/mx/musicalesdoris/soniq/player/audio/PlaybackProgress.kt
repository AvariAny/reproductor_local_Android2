package mx.musicalesdoris.soniq.player.audio

/** A sample taken from MediaController, always in milliseconds. */
data class PlaybackProgress(val positionMs: Long = 0, val durationMs: Long? = null) {
    val fraction: Float get() = durationMs?.takeIf { it > 0 }?.let {
        (positionMs.toFloat() / it).coerceIn(0f, 1f)
    } ?: 0f
}
