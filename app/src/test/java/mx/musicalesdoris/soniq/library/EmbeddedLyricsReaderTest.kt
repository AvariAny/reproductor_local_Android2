package mx.musicalesdoris.soniq.library

import java.io.File
import mx.musicalesdoris.soniq.library.services.EmbeddedLyricsReader
import mx.musicalesdoris.soniq.library.services.LyricsOrigin
import mx.musicalesdoris.soniq.player.lyrics.LRCParser
import org.junit.Assert.*
import org.junit.Test

class EmbeddedLyricsReaderTest {
    private val fixtures = File("src/androidTest/assets/embedded")

    private fun read(name: String) = fixtures.resolve(name).let { file ->
        file.inputStream().use { EmbeddedLyricsReader.read(it, file.length()) }
    }

    @Test fun id3UsltIsTextAndSyltUsesTheEncodedClock() {
        val plain = requireNotNull(read("uslt.mp3"))
        assertFalse(plain.timed)
        assertEquals("Línea plana\nSegunda línea", LRCParser.parseEmbedded(plain.bytes)?.plainText)
        assertNull(LRCParser.parse(plain.bytes))

        val synced = requireNotNull(read("sylt.mp3"))
        assertTrue(synced.enhanced)
        val lines = requireNotNull(LRCParser.parse(synced.bytes)).lines
        assertEquals(listOf(480L, 1420L), lines.map { it.timeMs })
        assertEquals(listOf(480L, 950L), lines.first().words.map { it.timeMs })

        val frames = requireNotNull(read("sylt-frames.mp3"))
        assertEquals(listOf(522L, 1044L), LRCParser.parse(frames.bytes)?.lines?.map { it.timeMs })
    }

    @Test fun readsVorbisAndMp4LyricsWithRealAudioAndPrefersTimestamps() {
        val enhanced = requireNotNull(read("enhanced.flac"))
        assertTrue(enhanced.enhanced)
        assertEquals(listOf(500L, 700L), LRCParser.parse(enhanced.bytes)?.lines?.first()?.words?.map { it.timeMs })
        for (name in listOf("plain.flac", "unsynced.flac", "plain.m4a")) {
            assertNotNull(name, read(name)?.let { LRCParser.parseEmbedded(it.bytes)?.plainText })
        }
        assertTrue(requireNotNull(read("enhanced.mp4")).enhanced)
        for ((name, first) in listOf("alac.m4a" to 300L, "lrc-text-tag.mp3" to 400L)) {
            val candidate = requireNotNull(read(name))
            assertTrue(name, candidate.timed)
            assertEquals(name, first, LRCParser.parse(candidate.bytes)?.lines?.first()?.timeMs)
        }
    }

    @Test fun brokenOrMissingTextDoesNotManufactureLyrics() {
        assertNull(read("corrupt.mp3"))
        assertNull(read("no-lyrics.mp3"))
        assertNull(LRCParser.parseEmbedded(byteArrayOf(0xC0.toByte(), 0xAF.toByte())))
        assertNull(LRCParser.parseEmbedded("[00:00.10]".toByteArray()))
        val literal = "Texto con [00:01] entre palabras. " + "a".repeat(5000)
        val plain = requireNotNull(LRCParser.parseEmbedded(literal.toByteArray()))
        assertTrue(plain.lines.isEmpty())
        assertEquals(literal, plain.plainBlocks.joinToString(""))
        assertTrue(plain.plainBlocks.all { it.length <= 2_048 })
        assertFalse(LyricsOrigin.MANUAL.allowsEmbedded)
        assertFalse(LyricsOrigin.AUTOMATIC.allowsEmbedded)
        assertFalse(LyricsOrigin.SUPPRESSED.allowsEmbedded)
        assertTrue(LyricsOrigin.EMBEDDED.allowsAutomatic)
    }
}
