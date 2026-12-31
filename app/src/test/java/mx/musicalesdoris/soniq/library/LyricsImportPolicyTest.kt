package mx.musicalesdoris.soniq.library

import java.io.ByteArrayInputStream
import kotlinx.coroutines.runBlocking
import mx.musicalesdoris.soniq.library.services.LyricsOrigin
import mx.musicalesdoris.soniq.library.services.LyricsTooLargeException
import mx.musicalesdoris.soniq.library.services.matchLyricSidecars
import mx.musicalesdoris.soniq.library.services.readBoundedLyrics
import mx.musicalesdoris.soniq.player.lyrics.LRCParser
import org.junit.Assert.*
import org.junit.Test

class LyricsImportPolicyTest {
    @Test fun onlyAutomaticOrEmptyAssociationsMayBeReconciledByTheFolder() {
        assertTrue(LyricsOrigin.from(null).allowsAutomatic)
        assertTrue(LyricsOrigin.AUTOMATIC.allowsAutomatic)
        assertFalse(LyricsOrigin.MANUAL.allowsAutomatic)
        assertFalse(LyricsOrigin.SUPPRESSED.allowsAutomatic)
    }

    @Test fun matchesCanonicalNamesAndAvoidsAmbiguousCandidates() {
        val audio = listOf("a" to "CAFE\u0301.FLAC", "b" to "Dúo.mp3", "c" to "DÚO.m4a", "d" to "Solo.mp3")
        val lrc = listOf("1" to "café.LRC", "2" to "dúo.lrc", "3" to "Solo.lrc", "4" to "SOLO.LRC")
        assertEquals(mapOf("a" to "1"), matchLyricSidecars(audio, lrc))
        assertTrue(matchLyricSidecars(listOf("a" to "distinto.mp3"), listOf("b" to "Otro.lrc")).isEmpty())
    }

    @Test fun readLimitUsesActualBytesEvenWhenProviderCannotReportSize() = runBlocking<Unit> {
        val max = LRCParser.MAX_BYTES
        assertEquals(max, readBoundedLyrics(ByteArrayInputStream(ByteArray(max))).size)
        assertThrows(LyricsTooLargeException::class.java) {
            runBlocking { readBoundedLyrics(ByteArrayInputStream(ByteArray(max + 1))) }
        }
    }
}
