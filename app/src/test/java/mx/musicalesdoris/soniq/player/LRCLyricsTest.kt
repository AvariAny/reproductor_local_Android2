package mx.musicalesdoris.soniq.player

import mx.musicalesdoris.soniq.player.lyrics.LRCParser
import mx.musicalesdoris.soniq.player.lyrics.LyricLine
import mx.musicalesdoris.soniq.player.lyrics.LyricWord
import mx.musicalesdoris.soniq.player.lyrics.LyricsModel
import mx.musicalesdoris.soniq.player.lyrics.LyricsTiming
import org.junit.Assert.*
import org.junit.Test

class LRCLyricsTest {
    private fun parse(value: String) = requireNotNull(LRCParser.parse(value.toByteArray()))

    @Test fun sortsMultipleMarksAndAppliesFileOffsetBeforePlaybackCompensation() {
        val lyrics = parse("[ar:Prueba]\r\n[OFFSET:+250]\r\n[00:02.0][00:01.25]Café\r\n[0:00.010]\n[00:01.250]Eco")
        assertEquals("Prueba", lyrics.metadata["ar"])
        assertEquals(listOf(0L, 1_000L, 1_000L, 1_750L), lyrics.lines.map(LyricLine::timeMs))
        assertEquals(listOf("", "Café", "Eco", "Café"), lyrics.lines.map(LyricLine::text))
        assertEquals(-1, lyrics.activeIndex(-1))
        assertEquals(2, lyrics.activeIndex(1_000))
        assertEquals(3, lyrics.activeIndex(1_750))
    }

    @Test fun enhancedWordsKeepUtf16RangesAndHighlightBetweenMarks() {
        val lyrics = parse("[00:05.00]<00:05.20>Á🙂 <00:06.10>canta\n[00:08.00]끝")
        val line = lyrics.lines.first()
        assertEquals("Á🙂 canta", line.text)
        assertEquals(listOf(LyricWord(5_200, 0, 4), LyricWord(6_100, 4, 9)), line.words)
        assertEquals(0f, lyrics.highlightedLength(0, 5_000, 9_000), 0.001f)
        assertEquals(2f, lyrics.highlightedLength(0, 5_650, 9_000), 0.001f)
        assertEquals(4f, lyrics.highlightedLength(0, 6_100, 9_000), 0.001f)
        assertEquals(9f, lyrics.highlightedLength(0, 8_000, 9_000), 0.001f)
    }

    @Test fun supportsUtf8BomUtf16BomAndUnambiguousUtf16WithoutBom() {
        val phrase = "[00:00.50]Árbol 雪 👋"
        val variants = listOf(
            byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()) + phrase.toByteArray(),
            phrase.toByteArray(Charsets.UTF_16), phrase.toByteArray(Charsets.UTF_16LE),
            phrase.toByteArray(Charsets.UTF_16BE)
        )
        variants.forEach { assertEquals("Árbol 雪 👋", LRCParser.parse(it)?.lines?.single()?.text) }
    }

    @Test fun ignoresInvalidEntriesButRejectsUnusableFilesAndOverLimitInput() {
        assertEquals(listOf("Válida"), parse("[00:99.01]incompatible\n[ti:Título]\n[01:02.003]Válida").lines.map(LyricLine::text))
        assertNull(LRCParser.parse("Línea sin tiempo\n[ar:autor]".toByteArray()))
        assertNull(LRCParser.parse("[00:01] \n[00:02]<00:02.50>".toByteArray()))
        assertNull(LRCParser.parse("[00:01]".toByteArray() + 0xC0.toByte()))
        val sample = "[00:00]Verso\n".toByteArray()
        val limit = ByteArray(LRCParser.MAX_BYTES) { ' '.code.toByte() }
        sample.copyInto(limit)
        assertNotNull(LRCParser.parse(limit))
        assertNull(LRCParser.parse(limit + ' '.code.toByte()))
    }

    @Test fun binaryLookupAndSeekSupportPauseRepeatAndForwardOrBackwardJumps() {
        val lyrics = parse("[00:01]Uno\n[00:02]Dos\n[00:03]Tres")
        assertEquals(listOf(0, 1, 1, 2, 0, -1), listOf(1_500L, 2_000L, 2_000L, 3_400L, 1_100L, 0L).map(lyrics::activeIndex))
        val timing = LyricsTiming(250, -100)
        assertEquals(1_850L, timing.lyricTime(2_000))
        assertEquals(2_150L, timing.seekTarget(2_000, 6_000))
        assertEquals(2_000L, timing.lyricTime(timing.seekTarget(2_000, 6_000)))
        assertEquals(0L, LyricsTiming(-5_000).seekTarget(200, 9_000))
        assertEquals(6_000L, timing.seekTarget(5_990, 6_000))
        assertEquals(5_000, LyricsTiming.adjusted(4_990, LyricsTiming.STEP_MS))
        assertEquals(-5_000, LyricsTiming.adjusted(-4_990, -LyricsTiming.STEP_MS))
        assertEquals(0, LyricsTiming.adjusted(4_990, null))
    }

    @Test fun loadedRevisionCanOnlyBelongToItsOwnSong() {
        val late = LyricsModel.LoadedLyrics("first", 3, parse("[00:01]Primera"))
        assertTrue(late.matches("first", 3))
        assertFalse(late.matches("second", 3))
        assertFalse(late.matches("first", 4))
    }
}
