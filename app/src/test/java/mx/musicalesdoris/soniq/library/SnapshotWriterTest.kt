package mx.musicalesdoris.soniq.library

import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import mx.musicalesdoris.soniq.library.persistence.SnapshotWriter
import mx.musicalesdoris.soniq.library.persistence.eligibleCover
import org.junit.Assert.*
import org.junit.Test

class SnapshotWriterTest {
    @Test fun writesRemainOrderedAndRecoverAfterFailure() = runBlocking {
        val writer = SnapshotWriter()
        val gate = CompletableDeferred<Unit>()
        val durable = mutableListOf<String>()
        val first = launch(start = CoroutineStart.UNDISPATCHED) {
            writer.write { gate.await(); durable.add("favorite") }
        }
        val second = launch(start = CoroutineStart.UNDISPATCHED) {
            try {
                writer.write { throw IOException("full") }
            } catch (_: IOException) {
                assertEquals(listOf("favorite"), durable)
            }
            writer.write { durable.add("playlist") }
        }
        assertTrue(durable.isEmpty())
        gate.complete(Unit)
        first.join()
        second.join()
        assertEquals(listOf("favorite", "playlist"), durable)
    }

    @Test fun onlyPrivateOrphanNamesAreEligible() {
        val name = "5ab9af86-689f-4370-b60d-13e8b1cbb44e-" + "1".repeat(64) + ".jpg"
        val none = emptySet<String>()
        val used = setOf(name)
        assertTrue(eligibleCover(name, none, none, none))
        assertFalse(eligibleCover(name, used, none, none))
        assertFalse(eligibleCover(name, none, used, none))
        assertFalse(eligibleCover(name, none, none, used))
        for (other in listOf("../$name", "avatar.jpg", "audio.mp3", "lyrics.lrc", "$name.bak")) {
            assertFalse(eligibleCover(other, none, none, none))
        }
    }
}
