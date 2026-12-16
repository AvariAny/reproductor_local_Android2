package mx.musicalesdoris.soniq.library

import java.io.InputStream
import java.security.MessageDigest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import mx.musicalesdoris.soniq.platform.documents.fullFingerprint
import org.junit.Assert.*
import org.junit.Test

class FullFingerprintTest {
    @Test fun coversUnknownLengthAndDistinguishesChangedTailAfter64MiB() = runBlocking {
        val size = 65 * 1024 * 1024 + 7
        val original = requireNotNull(fullFingerprint(generated(size, 1)))
        val changed = requireNotNull(fullFingerprint(generated(size, 2)))
        val expected = MessageDigest.getInstance("SHA-256")
        val chunk = ByteArray(64 * 1024)
        repeat(size / chunk.size) { expected.update(chunk) }
        expected.update(ByteArray(size % chunk.size - 1))
        expected.update(1)
        assertEquals(size.toLong(), original.sizeBytes)
        assertEquals(size.toLong(), changed.sizeBytes)
        assertArrayEquals(expected.digest(), original.sha256.chunked(2).map { it.toInt(16).toByte() }.toByteArray())
        assertNotEquals(original.sha256, changed.sha256)
    }

    @Test fun observesCancellationBetweenChunks() = runBlocking {
        val job = Job()
        var reads = 0
        val stream = object : InputStream() {
            override fun read(): Int = error("Unexpected single-byte read")
            override fun read(buffer: ByteArray): Int {
                reads++
                if (reads == 2) job.cancel()
                return buffer.size
            }
        }
        try {
            withContext(job) { fullFingerprint(stream) }
            fail("A cancelled stream cannot publish a digest")
        } catch (_: CancellationException) {
            assertEquals(2, reads)
        }
    }

    private fun generated(size: Int, lastByte: Byte): InputStream = object : InputStream() {
        private var used = 0
        override fun read(): Int = when {
            used >= size -> -1
            ++used == size -> lastByte.toInt()
            else -> 0
        }

        override fun read(buffer: ByteArray): Int {
            if (used >= size) return -1
            val count = minOf(buffer.size, size - used)
            buffer.fill(0, 0, count)
            used += count
            if (used == size) buffer[count - 1] = lastByte
            return count
        }
    }
}

