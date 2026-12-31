package mx.musicalesdoris.soniq.library

import mx.musicalesdoris.soniq.library.queries.searchTitleKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LibrarySearchTest {
    @Test fun comparesPartialTitlesAcrossDiacriticsFormsAndCase() {
        val needle = requireNotNull(searchTitleKey("eXTRAÑO"))
        assertTrue(requireNotNull(searchTitleKey("Un extran\u0303o título")).contains(needle))
        assertEquals(searchTitleKey("CAFÉ"), searchTitleKey("cafe\u0301"))
    }

    @Test fun joinsCommonSeparatorsAndUnicodeSpaceForMultiwordQueries() {
        val needle = requireNotNull(searchTitleKey(" luz azul "))
        for (title in listOf("Luz—Azul", "LUZ_AZUL", "Luz\u00A0Azul", "Luz\u2003Azul", "Luz  Azul")) {
            assertEquals(needle, searchTitleKey(title))
        }
        assertNull(searchTitleKey(" \u2003 "))
    }

    @Test fun handlesCompatibilityFormsAndGreekSigmaInPartialQueries() {
        assertEquals(searchTitleKey("ＡＬＢＵＭ"), searchTitleKey("album"))
        assertEquals(searchTitleKey("ﾄｳｷｮｳ"), searchTitleKey("トウキョウ"))
        assertTrue(requireNotNull(searchTitleKey("ΟΣΑ")).contains(requireNotNull(searchTitleKey("ΟΣ"))))
    }
}
