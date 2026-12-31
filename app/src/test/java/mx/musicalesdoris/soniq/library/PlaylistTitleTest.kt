package mx.musicalesdoris.soniq.library

import mx.musicalesdoris.soniq.library.services.limitPlaylistTitle
import mx.musicalesdoris.soniq.library.services.normalizedDescription
import mx.musicalesdoris.soniq.library.services.playlistTitle
import mx.musicalesdoris.soniq.library.services.playlistTitleLength
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlaylistTitleTest {
    @Test fun trimsAndRejectsWhitespaceWithoutChangingDescriptionRules() {
        assertNull(playlistTitle(" \n\t "))
        assertEquals("En vivo", playlistTitle("  En vivo  "))
        assertNull(normalizedDescription("  "))
        val details = "detalle ".repeat(100).trim()
        assertEquals(details, normalizedDescription(" $details\n"))
    }

    @Test fun truncatesByVisibleCharactersWithoutBreakingEmojiOrCombiningMarks() {
        val grapheme = "👩‍🎤"
        val input = "e\u0301" + grapheme.repeat(60)
        assertEquals("e\u0301" + grapheme.repeat(59), limitPlaylistTitle(input))
        assertEquals(60, playlistTitleLength(limitPlaylistTitle(input)))
    }
}
