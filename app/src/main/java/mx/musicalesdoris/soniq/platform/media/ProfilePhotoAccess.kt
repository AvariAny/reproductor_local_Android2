package mx.musicalesdoris.soniq.platform.media

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapRegionDecoder
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Rect
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Reads a single user-selected photo without allocating the original raster. */
internal class ProfilePhotoAccess(private val resolver: ContentResolver) {
    suspend fun square(uri: Uri): Bitmap = withContext(Dispatchers.IO) {
        val orientation = try {
            resolver.openInputStream(uri)?.use {
                ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            }
        } catch (_: IOException) {
            null
        }
        val decoded = region(uri) ?: reducedImage(uri) ?: throw IOException("No se pudo leer la imagen seleccionada")
        try {
            val center = centerSquare(decoded.width, decoded.height)
            val result = Bitmap.createBitmap(edge, edge, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(result)
            canvas.drawColor(Color.WHITE)
            canvas.translate(edge / 2f, edge / 2f)
            canvas.concat(orientationMatrix(orientation))
            val half = edge / 2
            canvas.drawBitmap(decoded, center, Rect(-half, -half, half, half), Paint(Paint.FILTER_BITMAP_FLAG))
            result
        } finally {
            decoded.recycle()
        }
    }

    @Suppress("DEPRECATION") // The InputStream overload works on API 26 and accepts document provider pipes.
    private fun region(uri: Uri): Bitmap? = try {
        resolver.openInputStream(uri)?.use { stream ->
            val decoder = BitmapRegionDecoder.newInstance(stream, false) ?: return@use null
            try {
                val center = centerSquare(decoder.width, decoder.height)
                decoder.decodeRegion(center, BitmapFactory.Options().apply {
                    inSampleSize = sampleSize(center.width(), edge)
                })
            } finally {
                decoder.recycle()
            }
        }
    } catch (_: IOException) {
        null
    }

    private fun reducedImage(uri: Uri): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        return resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply {
                inSampleSize = sampleSize(maxOf(bounds.outWidth, bounds.outHeight), edge)
            })
        }
    }

    private fun sampleSize(length: Int, target: Int): Int {
        var sample = 1
        while (length / sample >= target * 2) sample *= 2
        return sample
    }

    private fun centerSquare(width: Int, height: Int): Rect {
        val side = minOf(width, height)
        val x = (width - side) / 2
        val y = (height - side) / 2
        return Rect(x, y, x + side, y + side)
    }

    private fun orientationMatrix(orientation: Int?): Matrix = Matrix().apply {
        when (orientation) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> setScale(-1f, 1f)
            ExifInterface.ORIENTATION_ROTATE_180 -> setRotate(180f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> setScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> { setRotate(90f); postScale(-1f, 1f) }
            ExifInterface.ORIENTATION_ROTATE_90 -> setRotate(90f)
            ExifInterface.ORIENTATION_TRANSVERSE -> { setRotate(270f); postScale(-1f, 1f) }
            ExifInterface.ORIENTATION_ROTATE_270 -> setRotate(270f)
        }
    }

    companion object {
        const val edge = 512
    }
}
