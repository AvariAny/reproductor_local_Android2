package mx.musicalesdoris.soniq.library.services

import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.charset.CharacterCodingException
import java.util.Base64
import java.util.Locale

/** Reads native FLAC metadata without decoding any audio frames. */
internal object FLACMetadataReader {
    private const val MAX_IMAGE = 12_000_000
    private const val MAX_BLOCK = 16_000_000
    private const val MAX_SCAN = 48_000_000
    private const val FRONT = 3

    data class Metadata(
        var title: String? = null,
        val artists: MutableList<String> = mutableListOf(),
        var album: String? = null,
        var genre: String? = null,
        var trackNumber: Int? = null,
        var duration: Long? = null,
        internal var albumArtist: String? = null,
        internal var artwork: ByteArray? = null,
        internal var frontArtwork: ByteArray? = null,
        internal var embeddedLyrics: EmbeddedLyricsReader.Candidate? = null
    ) {
        val artist: String? get() = artists.takeIf { it.isNotEmpty() }?.joinToString(", ") ?: albumArtist
        val pictures: List<ByteArray> get() = listOfNotNull(frontArtwork, artwork)
    }

    fun read(input: InputStream, readArtwork: Boolean = true, checkActive: () -> Unit = {}): Metadata? {
        if (input.block(4)?.contentEquals("fLaC".toByteArray()) != true) return null
        val metadata = Metadata()
        var scanned = 0
        repeat(128) {
            checkActive()
            val header = input.block(4) ?: return metadata
            val kind = header[0].toInt() and 0x7F
            val length = ((header[1].toInt() and 255) shl 16) or
                ((header[2].toInt() and 255) shl 8) or (header[3].toInt() and 255)
            scanned += length
            if (scanned > MAX_SCAN) return metadata
            val useful = (kind == 0 && length == 34) || ((kind == 4 || kind == 6 && readArtwork) && length <= MAX_BLOCK)
            if (useful) {
                val bytes = input.block(length) ?: return metadata
                when (kind) {
                    0 -> if (metadata.duration == null) metadata.duration = duration(bytes)
                    4 -> comments(bytes, metadata, readArtwork)
                    6 -> picture(bytes, metadata)
                }
            } else if (!input.discard(length)) {
                return metadata
            }
            if (header[0].toInt() and 0x80 != 0) return metadata
        }
        return metadata
    }

    private fun duration(streamInfo: ByteArray): Long? {
        val packed = ByteBuffer.wrap(streamInfo).getLong(10)
        val sampleRate = packed ushr 44
        val samples = packed and 0xFFFFFFFFFL
        return if (sampleRate > 0 && samples > 0) samples * 1000 / sampleRate else null
    }

    private fun comments(data: ByteArray, result: Metadata, readArtwork: Boolean) {
        val cursor = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)
        if (!cursor.skip(cursor.count() ?: return)) return
        val count = cursor.count()?.takeIf { it <= 10_000 } ?: return
        val decoder = Charsets.UTF_8.newDecoder()
        repeat(count) {
            val entry = cursor.bytes(cursor.count() ?: return) ?: return
            val raw = try {
                decoder.decode(ByteBuffer.wrap(entry)).toString()
            } catch (_: CharacterCodingException) {
                return@repeat
            }
            val value = raw.substringAfter('=', "").trim().takeIf(String::isNotEmpty) ?: return@repeat
            when (raw.substringBefore('=').uppercase(Locale.ROOT)) {
                "TITLE" -> if (result.title == null) result.title = value
                "ARTIST" -> if (result.artists.none { it.equals(value, ignoreCase = true) }) result.artists += value
                "ALBUMARTIST", "ALBUM ARTIST" -> if (result.albumArtist == null) result.albumArtist = value
                "ALBUM" -> if (result.album == null) result.album = value
                "GENRE" -> if (result.genre == null) result.genre = value
                "TRACKNUMBER" -> value.substringBefore('/').trim().toIntOrNull()
                    ?.takeIf { it > 0 }?.let { result.trackNumber = it }
                "METADATA_BLOCK_PICTURE" -> if (readArtwork) decode(value)?.let { picture(it, result) }
                "COVERART" -> if (readArtwork && result.artwork == null) result.artwork = decode(value)?.takeIf { it.size <= MAX_IMAGE }
                else -> if (EmbeddedLyricsReader.isLyricsTag(raw.substringBefore('='))) {
                    val candidate = EmbeddedLyricsReader.text(value)
                    result.embeddedLyrics = result.embeddedLyrics?.prefer(candidate) ?: candidate
                }
            }
        }
    }

    private fun decode(value: String): ByteArray? {
        if (value.length > MAX_BLOCK) return null
        return try { Base64.getDecoder().decode(value) } catch (_: IllegalArgumentException) { null }
    }

    private fun picture(data: ByteArray, result: Metadata) {
        val cursor = ByteBuffer.wrap(data)
        val kind = cursor.count() ?: return
        if (kind == FRONT && result.frontArtwork != null || kind != FRONT && result.artwork != null) return
        if (!cursor.skip(cursor.count() ?: return) || !cursor.skip(cursor.count() ?: return) || !cursor.skip(16)) return
        val size = cursor.count()?.takeIf { it in 1..MAX_IMAGE } ?: return
        val image = cursor.bytes(size) ?: return
        if (kind == FRONT) result.frontArtwork = image else result.artwork = image
    }

    private fun ByteBuffer.count(): Int? = if (remaining() >= 4) int.takeIf { it >= 0 } else null

    private fun ByteBuffer.skip(count: Int): Boolean {
        if (count > remaining()) return false
        position(position() + count)
        return true
    }

    private fun ByteBuffer.bytes(count: Int): ByteArray? =
        if (count <= remaining()) ByteArray(count).also { get(it) } else null

    private fun InputStream.block(length: Int): ByteArray? {
        val data = ByteArray(length)
        var offset = 0
        while (offset < length) {
            val count = read(data, offset, length - offset)
            if (count <= 0) return null
            offset += count
        }
        return data
    }

    private fun InputStream.discard(length: Int): Boolean {
        var remaining = length.toLong()
        while (remaining > 0) {
            val skipped = skip(remaining)
            if (skipped == 0L) {
                if (read() < 0) return false
                remaining--
            } else remaining -= skipped
        }
        return true
    }
}
