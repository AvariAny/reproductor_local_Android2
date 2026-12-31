package mx.musicalesdoris.soniq.player

import androidx.media3.common.MediaMetadata
import mx.musicalesdoris.soniq.player.audio.withSessionArtwork
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SessionArtworkTest {
    @Test fun doesNotPublishTheOriginalEmbeddedPictureWhileWaitingForTheCover() {
        val source = MediaMetadata.Builder().setTitle("Pista").setArtist("Intérprete")
            .setArtworkData(byteArrayOf(1, 2, 3), MediaMetadata.PICTURE_TYPE_FRONT_COVER).build()

        val published = withSessionArtwork(source, MediaMetadata.EMPTY)
        assertNull(published.artworkData)
        assertEquals("Pista", published.title)
        assertEquals("Intérprete", published.artist)
    }

    @Test fun onlyThePreparedArtworkReachesExternalControls() {
        val source = MediaMetadata.Builder().setTitle("Pista")
            .setArtworkData(byteArrayOf(1, 2, 3), MediaMetadata.PICTURE_TYPE_FRONT_COVER).build()
        val prepared = byteArrayOf(4, 5)
        val item = MediaMetadata.Builder().setArtworkData(prepared, MediaMetadata.PICTURE_TYPE_FRONT_COVER).build()

        val published = withSessionArtwork(source, item)
        assertArrayEquals(prepared, published.artworkData)
        assertEquals(MediaMetadata.PICTURE_TYPE_FRONT_COVER, published.artworkDataType)
        assertEquals("Pista", published.title)
    }
}
