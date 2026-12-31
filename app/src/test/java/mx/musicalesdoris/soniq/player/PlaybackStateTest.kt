package mx.musicalesdoris.soniq.player

import androidx.media3.common.Player
import mx.musicalesdoris.soniq.player.audio.PlaybackPhase
import mx.musicalesdoris.soniq.player.audio.PlaybackState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackStateTest {
    private fun sample(
        state: Int = Player.STATE_READY,
        playing: Boolean = false,
        wantsPlayback: Boolean = false,
        suppression: Int = Player.PLAYBACK_SUPPRESSION_REASON_NONE,
        failed: Boolean = false
    ) = PlaybackState(
        phase = PlaybackPhase.fromMedia(state, wantsPlayback, playing, suppression, failed),
        playWhenReady = wantsPlayback
    )

    @Test fun transientFocusLossPreservesTheActionToCancelResume() {
        val loss = Player.PLAYBACK_SUPPRESSION_REASON_TRANSIENT_AUDIO_FOCUS_LOSS
        val before = sample(playing = true, wantsPlayback = true)
        val interrupted = sample(wantsPlayback = true, suppression = loss)
        assertEquals(PlaybackPhase.PLAYING, before.phase)
        assertEquals(PlaybackPhase.INTERRUPTED, interrupted.phase)
        assertFalse(interrupted.isPlaying)
        assertTrue(interrupted.canPause)
        assertEquals(PlaybackPhase.PLAYING, sample(playing = true, wantsPlayback = true).phase)
    }

    @Test fun explicitPauseDuringFocusLossRemainsPausedAfterFocusReturns() {
        val paused = sample(suppression = Player.PLAYBACK_SUPPRESSION_REASON_TRANSIENT_AUDIO_FOCUS_LOSS)
        assertEquals(PlaybackPhase.PAUSED, paused.phase)
        assertFalse(paused.canPause)
        assertEquals(paused, sample())
    }

    @Test fun preparationAndRetryExposeLoadingOnlyWhileTransportBuffers() {
        assertEquals(PlaybackPhase.IDLE, sample(state = Player.STATE_IDLE).phase)
        val pausedPreparation = sample(state = Player.STATE_BUFFERING)
        assertEquals(PlaybackPhase.LOADING, pausedPreparation.phase)
        assertFalse(pausedPreparation.canPause)
        val retry = sample(state = Player.STATE_BUFFERING, wantsPlayback = true)
        assertEquals(PlaybackPhase.BUFFERING, retry.phase)
        assertTrue(retry.loading)
        assertTrue(retry.canPause)
    }

    @Test fun terminalPhasesOfferReplayOrRetryInsteadOfPause() {
        val ended = sample(state = Player.STATE_ENDED, wantsPlayback = true)
        assertEquals(PlaybackPhase.ENDED, ended.phase)
        assertFalse(ended.canPause)
        val failed = sample(state = Player.STATE_IDLE, wantsPlayback = true, failed = true)
        assertEquals(PlaybackPhase.FAILED, failed.phase)
        assertTrue(failed.failed)
        assertFalse(failed.canPause)
    }
}
