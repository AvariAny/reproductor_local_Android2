package mx.musicalesdoris.soniq.player

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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

    @Test fun sequentialEndDoesNotWrapAndRepeatWinsOverShuffle() {
        val playback = queue("d")
        assertFalse(playback.canAdvance)
        assertNull(playback.nextSong())
        assertNull(playback.songAfterEnd())

        playback.shufflesSongs = true
        repeat(30) { assertTrue(playback.nextSong() in setOf("a", "b", "c")) }
        playback.repeatsSong = true
        assertEquals("d", playback.songAfterEnd())
        assertTrue(playback.nextSong() in setOf("a", "b", "c"))
    }

    @Test fun movingAndClearingPreserveTheCurrentSongAndPrefix() {
        val playback = queue()
        assertFalse(playback.moveUpcoming("a", "c", after = true))
        assertFalse(playback.moveUpcoming("c", "b", after = false))
        assertTrue(playback.moveUpcoming("d", "c", after = false))
        assertEquals(listOf("a", "b", "d", "c"), playback.ids)
        assertEquals("d", playback.nextSong())

        assertTrue(playback.select("d", preservingQueue = true))
        playback.shufflesSongs = true
        playback.repeatsSong = true
        playback.clearUpcomingQueue()
        assertEquals(listOf("a", "b", "d"), playback.ids)
        assertTrue(playback.upcoming.isEmpty())
        assertEquals("d", playback.songAfterEnd())
        assertTrue(playback.nextSong() in setOf("a", "b"))
        playback.shufflesSongs = false
        assertNull(playback.nextSong())

        assertTrue(playback.select("c", preservingQueue = false))
        assertEquals(listOf("a", "b", "c", "d"), playback.ids)
    }

    @Test fun availabilityChangesSkipMissingFutureButKeepLoadedSongAndOrder() {
        val playback = queue()
        playback.updateCatalog(listOf("a", "d"))
        assertEquals("b", playback.selectedSongID)
        assertEquals(listOf("a", "b", "d"), playback.ids)
        assertEquals("d", playback.nextSong())
        assertFalse(playback.select("c", preservingQueue = false))
        assertTrue(playback.select("d", preservingQueue = true))
        assertEquals(listOf("a", "d"), playback.ids)
    }
}
