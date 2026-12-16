package mx.musicalesdoris.soniq.library

import mx.musicalesdoris.soniq.platform.media.MediaStoreAudioAccess
import org.junit.Assert.*
import org.junit.Test

class MediaStoreAudioEligibilityTest {
    @Test fun acceptsMusicRegardlessOfTheProviderMusicFlag() {
        assertTrue(MediaStoreAudioAccess.eligible("Piano.MP3", null, "Download", false, false))
        assertTrue(MediaStoreAudioAccess.eligible("Cuerda.FLAC", "application/flac", "Music/Ensayo", false, false))
        assertTrue(MediaStoreAudioAccess.eligible("Voz.m4a", "audio/mp4", null, false, false))
    }

    @Test fun excludesSystemTonesAndRecordingCollections() {
        assertFalse(MediaStoreAudioAccess.eligible("Piano.mp3", "audio/mpeg", "Music", true, false))
        assertFalse(MediaStoreAudioAccess.eligible("Piano.mp3", "audio/mpeg", "AlarmS/Ensayo", false, false))
        assertFalse(MediaStoreAudioAccess.eligible("Voz.m4a", "audio/mp4", "Music", false, true))
        assertFalse(MediaStoreAudioAccess.eligible("Notas.pdf", "application/pdf", "Download", false, false))
    }
}
