package mx.musicalesdoris.soniq.library.cache

import android.graphics.Bitmap
import android.util.LruCache

internal class ArtworkCache {
    data class ThumbnailKey(val name: String, val edge: Int)
    val cache = object : LruCache<ThumbnailKey, Bitmap>(8 * 1024 * 1024) {
        override fun sizeOf(key: ThumbnailKey, value: Bitmap): Int = value.allocationByteCount
    }

    val externalCache = object : LruCache<String, ByteArray>(768 * 1024) {
        override fun sizeOf(key: String, value: ByteArray): Int = value.size
    }

    fun clear() {
        cache.evictAll()
        externalCache.evictAll()
    }

    val bytes: Long get() = cache.size().toLong() + externalCache.size()
}
