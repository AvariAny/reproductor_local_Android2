package mx.musicalesdoris.soniq.player

import mx.musicalesdoris.soniq.platform.ui.completesPlayerDrag
import mx.musicalesdoris.soniq.player.views.playbackSliderGeometry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackPresentationTest {
    @Test fun indicatorSharesTrackAxisAtFivePositionsAndDifferentPixelSizes() {
        for ((width, height) in listOf(303f to 5f, 496f to 7f, 825f to 14f, 1200f to 15f)) {
            for (fraction in listOf(0f, .25f, .5f, .75f, 1f)) {
                val ltr = playbackSliderGeometry(width, height, fraction, rtl = false)
                val rtl = playbackSliderGeometry(width, height, fraction, rtl = true)
                assertEquals(height / 2, ltr.thumbCenter.y, 0f)
                assertEquals(height / 2, rtl.thumbCenter.y, 0f)
                assertEquals(ltr.playedWidth, ltr.thumbCenter.x, 0f)
                assertEquals(rtl.playedStart, rtl.thumbCenter.x, 0f)
                assertEquals(width * fraction, ltr.playedWidth, 0f)
                assertEquals(width, ltr.thumbCenter.x + rtl.thumbCenter.x, 0f)
            }
        }
    }

    @Test fun playerDragCompletesOnlyAtDistanceOrWithEnoughTravelAndForwardVelocity() {
        assertFalse(completesPlayerDrag(10f, 2000f))
        assertFalse(completesPlayerDrag(32f, 300f))
        assertFalse(completesPlayerDrag(60f, -1400f))
        assertTrue(completesPlayerDrag(96f, 0f))
        assertTrue(completesPlayerDrag(32f, 720f))
    }
}
