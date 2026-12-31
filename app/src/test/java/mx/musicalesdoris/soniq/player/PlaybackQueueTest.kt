package mx.musicalesdoris.soniq.player

import kotlin.random.Random
import mx.musicalesdoris.soniq.player.queue.PlaybackQueue
import mx.musicalesdoris.soniq.player.queue.RepeatMode
import mx.musicalesdoris.soniq.player.session.PendingRestore
import mx.musicalesdoris.soniq.player.session.PlaybackSession
import org.junit.Assert.*
import org.junit.Test

class PlaybackQueueTest {
    private fun queue(selected: String = "b") = PlaybackQueue(Random(37)).apply {
        updateCatalog(listOf("a", "b", "c", "d"))
        check(select(selected, preservingQueue = false))
    }

    @Test fun previousChangesSongAtExactlyThreeSeconds() {
        val playback = queue()
        assertEquals("a", playback.previousSong(2_900))
        assertEquals("a", playback.previousSong(3_000))
        assertNull(playback.previousSong(3_100))
        assertNull(queue("a").previousSong(2_900))
    }

    @Test fun sequentialEndDoesNotWrapAndRepeatOneKeepsManualNextDisabled() {
        val playback = queue("d")
        playback.setShuffle(true)
        assertFalse(playback.canAdvance)
        assertNull(playback.nextSong())
        assertNull(playback.songAfterEnd())
        playback.repeatsSong = true
        assertEquals("d", playback.songAfterEnd())
        assertFalse(playback.canAdvance)
    }

    @Test fun movingAndClearingPreserveTheCurrentSongAndPrefix() {
        val playback = queue()
        assertFalse(playback.moveUpcoming("a", "c", after = true))
        assertFalse(playback.moveUpcoming("c", "b", after = false))
        assertTrue(playback.moveUpcoming("d", "c", after = false))
        assertEquals(listOf("a", "b", "d", "c"), playback.ids)
        assertEquals("d", playback.nextSong())

        assertTrue(playback.select("d", preservingQueue = true))
        playback.setShuffle(true)
        playback.repeatsSong = true
        playback.clearUpcomingQueue()
        assertEquals(listOf("a", "b", "d"), playback.ids)
        assertTrue(playback.upcoming.isEmpty())
        assertEquals("d", playback.songAfterEnd())
        assertNull(playback.nextSong())
        playback.setShuffle(false)
        assertNull(playback.nextSong())
        assertTrue(playback.select("c", preservingQueue = false))
        assertEquals(listOf("a", "b", "c", "d"), playback.ids)
    }

    @Test fun availabilitySkipsMissingItemsAndReconcilesWithoutAppendingNewSongs() {
        val playback = queue()
        playback.updateCatalog(listOf("a", "d", "new"))
        assertEquals("b", playback.selectedSongID)
        assertEquals(listOf("a", "b", "d"), playback.ids)
        assertEquals("d", playback.nextSong())
        assertFalse(playback.select("c", preservingQueue = false))
        assertTrue(playback.select("d", preservingQueue = true))
        assertEquals(listOf("a", "d"), playback.ids)
        playback.updateCatalog(listOf("a", "b", "c", "d", "new"))
        assertEquals(listOf("a", "b", "c", "d"), playback.ids)
        assertEquals("c", playback.previousSong(0))
    }

    @Test fun projectedQueueIsReusedUntilItsMembershipOrOrderChanges() {
        val playback = queue()
        val original = playback.ids
        assertSame(original, playback.ids)
        assertTrue(playback.select("c", preservingQueue = true))
        assertSame(original, playback.ids)
        val upcoming = playback.upcoming
        assertEquals(listOf("d"), upcoming)

        playback.updateCatalog(listOf("a", "d"))
        assertEquals(listOf("a", "c", "d"), playback.ids)
        assertTrue(playback.select("d", preservingQueue = true))
        assertEquals(listOf("a", "d"), playback.ids)
        assertEquals(listOf("d"), upcoming)
        assertEquals(listOf("a", "b", "c", "d"), original)

        playback.updateCatalog(listOf("a", "b", "c", "d"))
        assertEquals(original, playback.ids)
        assertTrue(playback.select("b", preservingQueue = true))
        assertTrue(playback.moveUpcoming("d", "c", after = false))
        assertEquals(listOf("a", "b", "d", "c"), playback.ids)
    }

    @Test fun collectionStartsAtRequestedTrackAndKeepsItsSnapshot() {
        val queue = queue()
        val members = mutableListOf("c", "missing", "b", "c", "a")
        val target = requireNotNull(queue.beginCollection(members, "b", false))
        assertEquals("b", target)
        assertTrue(queue.select(target, preservingQueue = true))
        members.remove("a")
        members.add("d")
        queue.updateCatalog(listOf("a", "b", "c", "d"))
        assertEquals(listOf("c", "b", "a"), queue.ids)
        assertEquals("a", queue.nextSong())
        assertNull(queue.beginCollection(members, "z", true))
        assertEquals(listOf("c", "b", "a"), queue.ids)
    }

    @Test fun everyCollectionShufflePlaysItsVisiblePermutationWithoutRepeats() {
        val queue = queue()
        assertNull(queue.beginCollection(emptyList(), null, true))
        assertEquals("a", queue.beginCollection(listOf("a", "a", "missing"), null, true))
        assertTrue(queue.select("a", true))
        assertNull(queue.nextSong())
        for (count in 2..4) {
            val members = listOf("a", "b", "c", "d").take(count)
            var previous = emptyList<String>()
            repeat(10) {
                val start = queue.beginCollection(members, null, true, "Álbum")
                val visible = queue.ids
                assertEquals(visible.first(), start)
                assertEquals(members.toSet(), visible.toSet())
                assertEquals(count, visible.size)
                assertNotEquals(previous, visible)
                for ((i, id) in visible.withIndex()) {
                    assertTrue(queue.select(id, true))
                    assertEquals(visible.getOrNull(i + 1), queue.nextSong())
                    assertEquals(visible.getOrNull(i - 1), queue.previousSong(3_000))
                }
                previous = visible
            }
        }
    }

    @Test fun shuffleTogglePreservesHistoryAndManualEditsAcrossRestoration() {
        val queue = PlaybackQueue(Random(3)).apply {
            updateCatalog(listOf("a", "b", "c", "d", "e"))
            assertTrue(select("b", false))
        }
        queue.setShuffle(true)
        assertEquals(listOf("a", "b"), queue.ids.take(2))
        assertTrue(queue.moveUpcoming("e", "c", after = false))
        val shuffled = queue.ids
        val restored = PlaybackQueue().apply {
            updateCatalog(listOf("a", "b", "c", "d", "e", "new"))
            assertTrue(restore("b", queue.snapshot()))
        }
        assertEquals(shuffled, restored.ids)
        assertTrue(restored.shufflesSongs)
        restored.setShuffle(false)
        assertEquals(listOf("a", "b", "e", "c", "d"), restored.ids)
        assertEquals("e", restored.nextSong())
    }

    @Test fun legacyRepeatAndCycleRoundTrip() {
        assertEquals(RepeatMode.OFF, RepeatMode.stored(null, false))
        assertEquals(RepeatMode.ONE, RepeatMode.stored("", true))
        assertEquals(RepeatMode.ALL, RepeatMode.stored("all", false))
        val q = queue("d")
        q.repeatMode = q.repeatMode.next()
        assertTrue(q.canAdvance)
        assertEquals("a", q.songAfterEnd())
        assertTrue(q.select("a", true))
        assertEquals("d", q.previousSong(0))
        val restored = queue()
        assertTrue(restored.restore("a", q.snapshot()))
        assertEquals(RepeatMode.ALL, restored.repeatMode)
        restored.clearUpcomingQueue()
        assertEquals(RepeatMode.OFF, restored.repeatMode)
        assertEquals(RepeatMode.OFF, RepeatMode.ALL.next().next())
    }

    @Test fun shuffledCycleAndFailuresTerminateWithoutRetryingBrokenIds() {
        val q = queue("d")
        q.setShuffle(true)
        q.repeatMode = RepeatMode.ALL
        val next = q.songAfterEnd()!!
        assertNotEquals("d", next)
        assertEquals(next, q.ids.first())
        assertTrue(q.select(next, true))
        repeat(3) {
            val failed = q.selectedSongID
            val target = q.skipFailedItem()!!
            assertTrue(q.select(target, true))
            assertFalse(failed in q.ids)
        }
        assertNull(q.skipFailedItem())
        assertEquals(q.selectedSongID, q.songAfterEnd())
        val one = queue()
        one.repeatMode = RepeatMode.ONE
        assertEquals("c", one.skipFailedItem())
    }

    @Test fun pendingUntilRoomConfirmsRecoveryOrDeletion() {
        val q = queue().apply { repeatMode = RepeatMode.ALL; setShuffle(true) }
        val saved = PlaybackSession("b", "Favoritos", 12345L, q.snapshot())
        val pending = PendingRestore(saved)
        assertEquals(PendingRestore.Decision.WAIT, pending.resolve(false, false))
        assertEquals(PendingRestore.Decision.WAIT, pending.resolve(true, false))
        assertEquals(PendingRestore.Decision.RESTORE, pending.resolve(true, true))
        assertEquals(saved, pending.saved)
        assertEquals(PendingRestore.Decision.DELETED, pending.resolve(false, false))
    }
}
