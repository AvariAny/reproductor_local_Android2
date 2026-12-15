package mx.musicalesdoris.soniq.platform.storage

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.AtomicFile
import java.io.File
import java.io.IOException
import java.security.MessageDigest

internal class ArtworkFiles(context: Context) {
    private val directory = File(context.filesDir, "album_artwork")

    fun store(songID: String, data: ByteArray): String? {
        if (data.isEmpty() || data.size > 12_000_000) return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(data, 0, data.size, bounds)
        if (bounds.outWidth !in 1..32_768 || bounds.outHeight !in 1..32_768) return null

        val hash = MessageDigest.getInstance("SHA-256").digest(data)
            .joinToString("") { "%02x".format(it.toInt() and 255) }
        val name = "$songID-$hash.jpg"
        val path = file(name) ?: return null
        if (path.isFile) return name

        val sample = sampleSize(bounds.outWidth, bounds.outHeight, 640)
        val bitmap = BitmapFactory.decodeByteArray(
            data, 0, data.size, BitmapFactory.Options().apply { inSampleSize = sample }
        ) ?: return null
        try {
            if (!directory.isDirectory && !directory.mkdirs()) throw IOException("Artwork directory unavailable")
            val output = AtomicFile(path)
            val stream = output.startWrite()
            try {
                if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 85, stream)) throw IOException("Artwork encode failed")
                output.finishWrite(stream)
            } catch (error: IOException) {
                output.failWrite(stream)
                throw error
            }
            return name
        } finally {
            bitmap.recycle()
        }
    }

    fun thumbnail(name: String, edge: Int): Bitmap? {
        val path = file(name)?.takeIf(File::isFile) ?: return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path.path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        return BitmapFactory.decodeFile(path.path, BitmapFactory.Options().apply {
            inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, edge)
        })
    }

    fun discard(name: String?) { name?.let(::file)?.delete() }

    private fun file(name: String): File? =
        name.takeIf { fileName.matches(it) }?.let { File(directory, it) }

    private fun sampleSize(width: Int, height: Int, edge: Int): Int {
        var sample = 1
        while (maxOf(width, height) / (sample * 2) >= edge) sample *= 2
        return sample
    }

    companion object {
        private val fileName = Regex("[0-9a-f-]{36}-[0-9a-f]{64}\\.jpg")
    }
}
