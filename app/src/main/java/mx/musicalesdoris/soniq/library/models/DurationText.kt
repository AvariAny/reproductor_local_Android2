package mx.musicalesdoris.soniq.library.models

internal object DurationText {
    fun clock(milliseconds: Long?): String {
        val seconds = milliseconds?.coerceAtLeast(0)?.div(1000) ?: return "—"
        return (seconds / 60).toString() + ":" + (seconds % 60).toString().padStart(2, '0')
    }

    fun minutes(ms: Long?): String {
        val minutes = ms?.takeIf { it >= 0 }?.div(60_000) ?: return "—"
        return if (minutes >= 60) (minutes / 60).toString() + " h " + minutes % 60 + " min"
        else "$minutes min"
    }

    fun seconds(ms: Long?, padded: Boolean = false): String {
        if (ms == null || ms < 0) return "—"
        val digits = if (padded && ms < 3_600_000) 2 else 1
        return minutes(ms) + " " + (ms / 1000 % 60).toString().padStart(digits, '0') + " s"
    }

    fun total(songs: List<Song>): Long? {
        var total = 0L
        for (song in songs) {
            val ms = song.duration ?: return null
            if (ms < 0 || ms > Long.MAX_VALUE - total) return null
            total += ms
        }
        return total
    }
}

internal fun formatPlaybackTime(milliseconds: Long) = DurationText.clock(milliseconds)
