package mx.musicalesdoris.soniq.library

import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import mx.musicalesdoris.soniq.library.services.FLACMetadataReader
import org.junit.Assert.assertEquals
import org.junit.Test

class FLACMetadataReaderTest {
    @Test
    fun redundantInvalidStreamInfoDoesNotEraseAKnownDuration() {
        val streamInfo = ByteBuffer.allocate(34).apply {
            position(10)
            putLong((48_000L shl 44) or 96_000L)
        }.array()
        val file = ByteArrayOutputStream().apply {
            write("fLaC".encodeToByteArray())
            write(byteArrayOf(0, 0, 0, 34))
            write(streamInfo)
            write(byteArrayOf(0x80.toByte(), 0, 0, 34))
            write(ByteArray(34))
        }

        val metadata = requireNotNull(FLACMetadataReader.read(file.toByteArray().inputStream()))
        assertEquals(2_000L, metadata.duration)
    }
}
