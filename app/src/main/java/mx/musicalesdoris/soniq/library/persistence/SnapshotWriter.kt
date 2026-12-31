package mx.musicalesdoris.soniq.library.persistence

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** One gate per SongLibrary. DAO operations own their Room transactions.
 * Never cache speculative values or nest a Room transaction around file I/O. */
internal class SnapshotWriter {
    private val pending = Mutex()
    suspend fun <T> write(transaction: suspend () -> T): T =
        pending.withLock { transaction() }
}
