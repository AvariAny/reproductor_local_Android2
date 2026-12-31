package mx.musicalesdoris.soniq.library.services

import java.io.BufferedInputStream
import java.io.EOFException
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.Charset
import java.util.Locale
import mx.musicalesdoris.soniq.player.lyrics.LRCParser

/** Bounded reader for lyric tags. It never decodes audio. */
internal object EmbeddedLyricsReader {
    private const val MAX_ID3 = 16 * 1024 * 1024
    private const val MAX_ENTRIES = 4096
    private const val LYRICS_ATOM = "\u00A9lyr"
    private val textTags = setOf("LYRICS", "UNSYNCEDLYRICS", "SYNCEDLYRICS", "LRC", "ENHANCEDLRC")

    data class Candidate(val bytes: ByteArray, val timed: Boolean, val enhanced: Boolean) {
        fun prefer(other: Candidate?): Candidate =
            if (other != null && ((!timed && other.timed) || (timed == other.timed && !enhanced && other.enhanced))) other else this
    }

    fun isLyricsTag(name: String) = name.trim().uppercase(Locale.ROOT) in textTags

    fun text(value: String?): Candidate? {
        val clean = value?.trim()?.trim('\u0000', '\uFEFF') ?: return null
        if (clean.length > LRCParser.MAX_BYTES) return null
        val bytes = clean.toByteArray(Charsets.UTF_8)
        val parsed = LRCParser.parseEmbedded(bytes) ?: return null
        return Candidate(bytes, parsed.lines.isNotEmpty(), parsed.lines.any { it.words.isNotEmpty() })
    }

    fun read(input: InputStream, size: Long?, checkActive: () -> Unit = {}): Candidate? {
        val source = if (input is BufferedInputStream) input else input.buffered()
        source.mark(12)
        val header = source.bytes(12) ?: return null
        source.reset()
        return when {
            header.label(0, 3) == "ID3" -> readId3(source, checkActive)
            header.label(0, 4) == "fLaC" -> FLACMetadataReader.read(source, readArtwork = false, checkActive)?.embeddedLyrics
            header.label(4, 4) in setOf("ftyp", "moov", "wide", "free", "mdat", "skip") ->
                readMp4(source, size?.takeIf { it >= 8 } ?: Long.MAX_VALUE, checkActive)
            else -> null
        }
    }

    private fun readId3(input: BufferedInputStream, checkActive: () -> Unit): Candidate? {
        val head = input.bytes(10) ?: return null
        val version = head[3].unsigned
        if (version !in 3..4) return null
        val sizeOfTag = head.syncSafe(6)?.takeIf { it <= MAX_ID3 } ?: return null
        val raw = input.bytes(sizeOfTag) ?: return null
        val globalUnsync = head[5].unsigned and 0x80 != 0
        val tag = if (version == 3 && globalUnsync) raw.deunsync() else raw
        var offset = if (head[5].unsigned and 0x40 == 0) 0 else {
            if (tag.size < 4) return null
            val extended = if (version == 3) tag.number(0).takeIf { it <= tag.size - 4 }?.toInt()?.plus(4)
                else tag.syncSafe(0)
            extended?.takeIf { it in 6..tag.size } ?: return null
        }
        var best: Candidate? = null
        repeat(MAX_ENTRIES) {
            checkActive()
            if (tag.size - offset < 10 || tag[offset].unsigned == 0) return best
            val id = tag.label(offset, 4)
            val length = if (version == 4) tag.syncSafe(offset + 4)?.toLong() else tag.number(offset + 4)
            val start = offset + 10
            val size = length?.takeIf { it in 1..(tag.size - start).toLong() }?.toInt() ?: return best
            val flags = tag[offset + 9].unsigned
            offset = start + size
            if (id !in setOf("USLT", "SYLT", "TXXX") || size > LRCParser.MAX_BYTES) return@repeat
            // Skip grouped, compressed and encrypted frames instead of interpreting their payload as text.
            if (flags and (if (version == 3) 0xE0 else 0x4C) != 0) return@repeat
            val prefix = if (version == 4 && flags and 1 != 0) 4 else 0
            if (size <= prefix) return@repeat
            val data = tag.copyOfRange(start + prefix, offset).let {
                if (version == 4 && (globalUnsync || flags and 2 != 0)) it.deunsync() else it
            }
            val encoding = data[0].unsigned
            val candidate = when (id) {
                "USLT" -> data.terminated(4, encoding)?.let { text(data.decode(it.next, data.size, encoding)) }
                "SYLT" -> readSylt(data, encoding) {
                    input.mark(14)
                    val audioStart = if (version == 4 && head[5].unsigned and 0x10 != 0) 10 else 0
                    val audio = input.bytes(audioStart + 4)
                    input.reset()
                    audio?.let { mpegFrameTime(it, audioStart) }
                }
                else -> data.terminated(1, encoding)?.takeIf { isLyricsTag(it.value) }
                    ?.let { text(data.decode(it.next, data.size, encoding)) }
            }
            best = best?.prefer(candidate) ?: candidate
        }
        return best
    }

    private data class Terminated(val value: String, val next: Int)

    private fun ByteArray.terminated(start: Int, encoding: Int): Terminated? {
        if (start >= size || encoding !in 0..3) return null
        val step = if (encoding == 1 || encoding == 2) 2 else 1
        for (end in start..size - step step step) {
            if (this[end].unsigned == 0 && (step == 1 || this[end + 1].unsigned == 0)) {
                return decode(start, end, encoding)?.let { Terminated(it, end + step) }
            }
        }
        return null
    }

    private fun ByteArray.decode(start: Int, end: Int, encoding: Int): String? {
        if (start > end) return null
        val charset = when (encoding) {
            0 -> Charsets.ISO_8859_1
            1 -> Charsets.UTF_16
            2 -> Charsets.UTF_16BE
            3 -> Charsets.UTF_8
            else -> return null
        }
        return decode(start, end, charset)
    }

    private fun ByteArray.decode(start: Int, end: Int, charset: Charset): String? = try {
        charset.newDecoder().decode(ByteBuffer.wrap(this, start, end - start)).toString()
    } catch (_: CharacterCodingException) {
        null
    }

    private data class SyltPart(val text: String, val time: Long)

    private fun readSylt(data: ByteArray, encoding: Int, frameTime: () -> Double?): Candidate? {
        if (data.size < 7 || data[5].unsigned != 1) return null
        val factor = when (data[4].unsigned) {
            1 -> frameTime() ?: return null
            2 -> 1.0
            else -> return null
        }
        var cursor = data.terminated(6, encoding)?.next ?: return null
        val parts = mutableListOf<SyltPart>()
        while (cursor < data.size && parts.size < MAX_ENTRIES) {
            val token = data.terminated(cursor, encoding) ?: return null
            if (data.size - token.next < 4) return null
            val time = (data.number(token.next) * factor).toLong()
            if (time > 59_999_999 || (parts.lastOrNull()?.time ?: 0) > time) return null
            parts += SyltPart(token.value.replace("\r\n", "\n").replace('\r', '\n'), time)
            cursor = token.next + 4
        }
        if (cursor != data.size) return null
        val output = StringBuilder()
        if (parts.none { '\n' in it.text }) {
            for (part in parts) output.append(mark(part.time, '[', ']')).append(part.text).append('\n')
        } else {
            var lineStart = true
            for (part in parts) {
                part.text.split('\n').forEachIndexed { index, piece ->
                    if (index > 0) {
                        output.append('\n')
                        lineStart = true
                    }
                    if (piece.isNotEmpty()) {
                        if (lineStart) output.append(mark(part.time, '[', ']'))
                        output.append(mark(part.time, '<', '>')).append(piece)
                        lineStart = false
                    }
                }
            }
        }
        return text(output.toString())?.takeIf(Candidate::timed)
    }

    private fun mark(time: Long, start: Char, end: Char): String =
        String.format(Locale.ROOT, "%c%d:%02d.%03d%c", start, time / 60_000, time / 1000 % 60, time % 1000, end)

    private fun mpegFrameTime(bytes: ByteArray, start: Int): Double? {
        if (bytes[start].unsigned != 0xFF || bytes[start + 1].unsigned and 0xE0 != 0xE0) return null
        val version = (bytes[start + 1].unsigned shr 3) and 3
        val layer = (bytes[start + 1].unsigned shr 1) and 3
        val rate = (bytes[start + 2].unsigned shr 2) and 3
        if (version == 1 || layer == 0 || rate == 3) return null
        val sampleRate = listOf(44100, 48000, 32000)[rate] / when (version) { 0 -> 4; 2 -> 2; else -> 1 }
        val samples = when {
            layer == 3 -> 384
            layer == 1 && version != 3 -> 576
            else -> 1152
        }
        return samples * 1000.0 / sampleRate
    }

    private fun readMp4(input: InputStream, size: Long, checkActive: () -> Unit): Candidate? {
        var atoms = 0
        var best: Candidate? = null
        fun walk(limit: Long, parent: String, depth: Int) {
            var remaining = limit
            while (remaining >= 8 && depth < 8 && atoms++ < MAX_ENTRIES) {
                checkActive()
                val header = input.bytes(8) ?: if (parent.isEmpty()) return else throw EOFException()
                val type = header.label(4, 4)
                val short = header.number(0)
                val headerSize = if (short == 1L) 16 else 8
                if (remaining < headerSize) throw EOFException()
                val length = when (short) {
                    0L -> remaining
                    1L -> input.bytes(8)?.let { ByteBuffer.wrap(it).long } ?: throw EOFException()
                    else -> short
                }
                if (length !in headerSize.toLong()..remaining) throw EOFException()
                val payload = length - headerSize
                when {
                    type == "moov" && parent.isEmpty() -> {
                        walk(payload, type, depth + 1)
                        return
                    }
                    type == "udta" && parent == "moov" || type == "ilst" && parent == "meta" || type == LYRICS_ATOM && parent == "ilst" ->
                        walk(payload, type, depth + 1)
                    type == "meta" && parent in setOf("moov", "udta") && payload >= 4L -> {
                        input.skipRequired(4L, checkActive)
                        walk(payload - 4, type, depth + 1)
                    }
                    type == "data" && parent == LYRICS_ATOM && payload in 9..(LRCParser.MAX_BYTES + 8L) -> {
                        val data = input.bytes(payload.toInt()) ?: throw EOFException()
                        val charset = when (data.number(0) and 0xFFFFFF) {
                            1L -> Charsets.UTF_8
                            2L -> Charsets.UTF_16BE
                            else -> null
                        }
                        val candidate = charset?.let { text(data.decode(8, data.size, it)) }
                        best = best?.prefer(candidate) ?: candidate
                    }
                    short == 0L && limit == Long.MAX_VALUE -> return
                    else -> input.skipRequired(payload, checkActive)
                }
                remaining -= length
            }
            if (parent.isNotEmpty()) input.skipRequired(remaining, checkActive)
        }
        walk(size, "", 0)
        return best
    }

    private fun InputStream.bytes(size: Int): ByteArray? {
        val data = ByteArray(size)
        var offset = 0
        while (offset < size) {
            val count = read(data, offset, size - offset)
            if (count <= 0) return null
            offset += count
        }
        return data
    }

    private fun InputStream.skipRequired(size: Long, checkActive: () -> Unit) {
        var remaining = size
        while (remaining > 0) {
            checkActive()
            val count = skip(minOf(remaining, 4L * 1024 * 1024))
            if (count > 0) remaining -= count else {
                if (read() < 0) throw EOFException()
                remaining--
            }
        }
    }

    private val Byte.unsigned get() = toInt() and 255
    private fun ByteArray.label(start: Int, count: Int) = String(this, start, count, Charsets.ISO_8859_1)
    private fun ByteArray.number(start: Int): Long =
        (start until start + 4).fold(0L) { value, index -> (value shl 8) or this[index].unsigned.toLong() }

    private fun ByteArray.syncSafe(start: Int): Int? {
        var value = 0
        for (i in start until start + 4) {
            val part = this[i].unsigned
            if (part >= 128) return null
            value = (value shl 7) or part
        }
        return value
    }

    private fun ByteArray.deunsync(): ByteArray {
        val data = ByteArray(size)
        var write = 0
        var read = 0
        while (read < size) {
            val byte = this[read++]
            data[write++] = byte
            if (byte.unsigned == 255 && read < size && this[read].unsigned == 0) read++
        }
        return data.copyOf(write)
    }
}
