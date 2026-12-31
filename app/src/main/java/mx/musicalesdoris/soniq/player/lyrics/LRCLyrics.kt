package mx.musicalesdoris.soniq.player.lyrics

import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.Charset
import java.nio.charset.CodingErrorAction
import java.util.Locale
import kotlin.math.roundToLong

internal data class LyricWord(val timeMs: Long, val start: Int, val end: Int)

internal data class LyricLine(val id: Int, val timeMs: Long, val text: String, val words: List<LyricWord>)

internal data class LRCLyrics(
    val lines: List<LyricLine>, val metadata: Map<String, String>,
    val plainText: String? = null, val plainBlocks: List<String> = emptyList()
) {
    fun activeIndex(timeMs: Long): Int = lastAtOrBefore(lines, timeMs, LyricLine::timeMs)

    fun highlightedLength(index: Int, timeMs: Long, durationMs: Long?): Float {
        val line = lines[index]
        val end = lines.getOrNull(index + 1)?.timeMs ?: maxOf(durationMs ?: 0L, line.timeMs + 4_000)
        if (line.words.isEmpty()) {
            return line.text.length.coerceAtLeast(1) * fraction(timeMs, line.timeMs, end)
        }
        val wordIndex = lastAtOrBefore(line.words, timeMs, LyricWord::timeMs)
        if (wordIndex < 0) return 0f
        val word = line.words[wordIndex]
        val wordEnd = line.words.getOrNull(wordIndex + 1)?.timeMs ?: end
        return word.start + (word.end - word.start) * fraction(timeMs, word.timeMs, wordEnd)
    }

    private fun fraction(now: Long, from: Long, until: Long): Float =
        if (until <= from) 1f else ((now - from).toDouble() / (until - from)).coerceIn(0.0, 1.0).toFloat()

    private fun <T> lastAtOrBefore(items: List<T>, timeMs: Long, timeOf: (T) -> Long): Int {
        var low = 0
        var high = items.size
        while (low < high) {
            val middle = (low + high) ushr 1
            if (timeOf(items[middle]) <= timeMs) low = middle + 1 else high = middle
        }
        return low - 1
    }
}

internal data class LyricsTiming(val songOffsetMs: Int = 0, val outputOffsetMs: Int = 0) {
    private val totalMs get() = songOffsetMs.toLong() + outputOffsetMs
    fun lyricTime(mediaTimeMs: Long): Long = mediaTimeMs - totalMs
    fun seekTarget(lineTimeMs: Long, durationMs: Long?): Long =
        (lineTimeMs + totalMs).coerceIn(0L, durationMs?.coerceAtLeast(0) ?: Long.MAX_VALUE)

    companion object {
        const val STEP_MS = 25
        const val LIMIT_MS = 5_000
        fun adjusted(currentMs: Int, deltaMs: Int?): Int =
            if (deltaMs == null) 0 else (currentMs + deltaMs).coerceIn(-LIMIT_MS, LIMIT_MS)
    }
}

internal object LRCParser {
    const val MAX_BYTES = 2_000_000
    private const val MAX_TIMED_LINES = 24_000
    private const val MAX_WORDS = 120_000
    private val lineTag = Regex("""\[(\d{1,3}):([0-5]\d)(?:\.(\d{1,3}))?]""")
    private val wordTag = Regex("""<(\d{1,3}):([0-5]\d)(?:\.(\d{1,3}))?>""")
    private val metadataTag = Regex("""^\[([A-Za-z][A-Za-z0-9_-]*):([^]]*)]\s*$""")

    fun parse(bytes: ByteArray): LRCLyrics? {
        if (bytes.isEmpty() || bytes.size > MAX_BYTES) return null
        val text = decode(bytes) ?: return null
        return parse(text.removePrefix("\uFEFF"))
    }

    fun parseEmbedded(bytes: ByteArray): LRCLyrics? {
        if (bytes.size !in 1..MAX_BYTES) return null
        val text = decode(bytes)?.removePrefix("\uFEFF")?.trim()?.takeIf { body ->
            body.any { !it.isWhitespace() } && body.none { it.isISOControl() && it !in "\r\n\t" }
        } ?: return null
        if (text.lineSequence().any { lineTag.matchAt(it.trimStart(), 0) != null }) return parse(text)
        val blocks = buildList {
            var start = 0
            while (start < text.length) {
                var end = minOf(start + 2_048, text.length)
                if (end < text.length) {
                    val lineBreak = text.lastIndexOf('\n', end - 1)
                    if (lineBreak > start + 1024) end = lineBreak + 1
                    if (text[end - 1].isHighSurrogate()) end--
                }
                add(text.substring(start, end))
                start = end
            }
        }
        return LRCLyrics(emptyList(), emptyMap(), plainText = text, plainBlocks = blocks)
    }

    private fun decode(bytes: ByteArray): String? {
        val charset = when {
            bytes.size >= 2 && bytes[0] == 0xFE.toByte() && bytes[1] == 0xFF.toByte() -> Charsets.UTF_16
            bytes.size >= 2 && bytes[0] == 0xFF.toByte() && bytes[1] == 0xFE.toByte() -> Charsets.UTF_16
            else -> utf16WithoutBom(bytes) ?: Charsets.UTF_8
        }
        return try {
            charset.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(bytes)).toString()
                .takeUnless { '\u0000' in it }
        } catch (_: CharacterCodingException) {
            null
        }
    }

    private fun utf16WithoutBom(bytes: ByteArray): Charset? {
        if (bytes.size % 2 != 0) return null
        for (i in 0 until bytes.lastIndex step 2) {
            if (bytes[i] == '['.code.toByte() && bytes[i + 1] == 0.toByte()) return Charsets.UTF_16LE
            if (bytes[i] == 0.toByte() && bytes[i + 1] == '['.code.toByte()) return Charsets.UTF_16BE
        }
        return null
    }

    private fun parse(text: String): LRCLyrics? {
        val metadata = linkedMapOf<String, String>()
        var offset: Long? = null
        text.lineSequence().forEach { raw ->
            val tag = metadataTag.matchEntire(raw.trim()) ?: return@forEach
            val key = tag.groupValues[1].lowercase(Locale.ROOT)
            val value = tag.groupValues[2].trim()
            if (key == "offset" && offset == null) {
                offset = value.toDoubleOrNull()?.takeIf { it.isFinite() }
                    ?.coerceIn(-1_000_000_000_000.0, 1_000_000_000_000.0)?.roundToLong()
            }
            if (key in metadata || metadata.size < 128) metadata.putIfAbsent(key, value)
        }
        val offsetMs = offset ?: 0L
        val timeline = mutableListOf<LyricLine>()
        var wordCount = 0
        for (raw in text.lineSequence()) {
            val line = raw.trim()
            if (metadataTag.matches(line)) continue
            val marks = lineTag.findAll(line).take(MAX_TIMED_LINES + 1).toList()
            if (marks.isEmpty()) continue
            if (timeline.size + marks.size > MAX_TIMED_LINES) return null
            val body = lineTag.replace(line, "")
            val inline = wordTag.findAll(body).take(MAX_WORDS + 1).toList()
            if (wordCount + marks.size.toLong() * (inline.size + 1) > MAX_WORDS && inline.isNotEmpty()) {
                return null
            }
            val visibleText = wordTag.replace(body, "").trim()
            for (mark in marks) {
                val time = timestamp(mark, offsetMs)
                val words = timedWords(body, inline, time, offsetMs)
                wordCount += words.size
                timeline += LyricLine(timeline.size, time, visibleText, words)
            }
        }
        if (timeline.none { it.text.isNotBlank() }) return null
        return LRCLyrics(timeline.sortedBy(LyricLine::timeMs), metadata)
    }

    private fun timestamp(mark: MatchResult, offset: Long): Long {
        val (minutes, seconds, fraction) = mark.destructured
        return (minutes.toLong() * 60_000 + seconds.toLong() * 1_000 +
            fraction.padEnd(3, '0').toLong() - offset).coerceAtLeast(0)
    }

    private fun timedWords(body: String, markers: List<MatchResult>, lineTime: Long, offset: Long): List<LyricWord> {
        if (markers.isEmpty()) return emptyList()
        val words = mutableListOf<LyricWord>()
        val text = StringBuilder()
        var cursor = 0
        var segmentTime = lineTime
        fun segment(end: Int) {
            if (end == cursor) return
            val start = text.length
            text.append(body, cursor, end)
            words += LyricWord(segmentTime, start, text.length)
        }
        for (marker in markers) {
            segment(marker.range.first)
            cursor = marker.range.last + 1
            segmentTime = maxOf(segmentTime, timestamp(marker, offset))
        }
        segment(body.length)
        val first = text.indexOfFirst { !it.isWhitespace() }.takeIf { it >= 0 } ?: return emptyList()
        val end = text.indexOfLast { !it.isWhitespace() } + 1
        return words.mapNotNull { word ->
            val start = maxOf(word.start, first)
            val last = minOf(word.end, end)
            if (start >= last) null else word.copy(start = start - first, end = last - first)
        }
    }
}
