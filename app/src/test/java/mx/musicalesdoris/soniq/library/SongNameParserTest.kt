package mx.musicalesdoris.soniq.library

import mx.musicalesdoris.soniq.library.models.MetadataSource
import mx.musicalesdoris.soniq.library.services.SongNameParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SongNameParserTest {
    @Test fun embeddedTagsTakePrecedenceAndKeepTheirSource() {
        val parsed = SongNameParser.parse("Otro artista - Otra canción", "Canción uno", "Artista real")
        assertEquals("Canción uno", parsed.title)
        assertEquals("Artista real", parsed.artist)
        assertEquals(MetadataSource.EMBEDDED, parsed.titleSource)
        assertEquals(MetadataSource.EMBEDDED, parsed.artistSource)
    }

    @Test fun fallbackSplitsArtistAndPreservesRestOfTitle() {
        val parsed = SongNameParser.parse("07 - Nube - Parte - Dos [Official Audio]", null, "  ")
        assertEquals("Parte - Dos", parsed.title)
        assertEquals("Nube", parsed.artist)
        assertEquals(MetadataSource.FILE_NAME, parsed.titleSource)
        assertEquals(MetadataSource.FILE_NAME, parsed.artistSource)
    }

    @Test fun missingArtistRemainsUnknown() {
        val parsed = SongNameParser.parse("  Canción local  ", null, null)
        assertEquals("Canción local", parsed.title)
        assertNull(parsed.artist)
        assertNull(parsed.artistSource)
    }
}
