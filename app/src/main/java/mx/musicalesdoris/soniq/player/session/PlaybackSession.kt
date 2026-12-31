package mx.musicalesdoris.soniq.player.session

import mx.musicalesdoris.soniq.player.queue.PlaybackQueue

internal data class PlaybackSession(
    val songID: String?, val contextTitle: String?, val positionMs: Long, val queue: PlaybackQueue.Snapshot?
)

/** A projection that omits an ID is not evidence of deletion. Only disappearance
 * after observing its Room row (including unavailable rows) confirms removal. */
internal class PendingRestore(val saved: PlaybackSession) {
    enum class Decision { WAIT, RESTORE, DELETED, INITIAL }
    private var observed = false

    fun resolve(inDatabase: Boolean, playable: Boolean): Decision {
        if (saved.songID == null) return Decision.INITIAL
        if (inDatabase) observed = true
        return when {
            playable && inDatabase -> Decision.RESTORE
            observed && !inDatabase -> Decision.DELETED
            else -> Decision.WAIT
        }
    }
}
