package mx.musicalesdoris.soniq.library.persistence

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.AtomicFile
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import mx.musicalesdoris.soniq.library.cache.ArtworkCache
import mx.musicalesdoris.soniq.library.cache.ArtworkCache.ThumbnailKey
import mx.musicalesdoris.soniq.library.models.Playlist

internal class ArtworkStore(private val context: Context) {
    private val directory = File(context.filesDir, "album_artwork")
    @OptIn(ExperimentalCoroutinesApi::class)
    private val decoding = Dispatchers.IO.limitedParallelism(2)
    internal val memory = ArtworkCache()
    private val cache = memory.cache
    private val externalCache = memory.externalCache

    data class SessionArtwork(val bytes: ByteArray, val bitmap: Bitmap)

    sealed interface Artwork {
        data object Loading : Artwork
        data class Available(val bitmap: Bitmap) : Artwork
        data object Missing : Artwork
        data object ReadError : Artwork
    }

    fun cachedArtwork(candidates: List<String>, edge: Int): Artwork? {
        val name = candidates.firstOrNull() ?: return Artwork.Missing
        return cache.get(ThumbnailKey(name, edge))?.let(Artwork::Available)
    }

    suspend fun loadArtwork(candidates: List<String>, edge: Int): Artwork {
        cachedArtwork(candidates, edge)?.let { return it }
        return withContext(decoding) {
            val bitmap = candidates.firstNotNullOfOrNull { name ->
                ensureActive()
                cachedOrDecode(name, edge)
            }
            bitmap?.let(Artwork::Available) ?: Artwork.ReadError
        }
    }

    // Use the same private artwork and bitmap cache as the player, with a separate IPC byte budget.
    suspend fun externalArtwork(candidates: List<String>): SessionArtwork? {
        if (candidates.isEmpty()) return null
        return withContext(decoding) {
            candidates.firstNotNullOfOrNull { name ->
                ensureActive()
                val bitmap = cachedOrDecode(name, externalEdges.first()) ?: return@firstNotNullOfOrNull null
                val bytes = externalCache.get(name) ?: encodeForSession(bitmap)?.also { encoded ->
                    synchronized(cache) {
                        if (file(name)?.isFile == true) externalCache.put(name, encoded)
                    }
                }
                bytes?.let { SessionArtwork(it, bitmap) }
            }
        }
    }

    private fun cachedOrDecode(name: String, edge: Int): Bitmap? {
        val key = ThumbnailKey(name, edge)
        return cache.get(key) ?: thumbnail(name, edge)?.also { decoded ->
            synchronized(cache) {
                if (file(name)?.isFile == true) cache.put(key, decoded)
            }
        }
    }

    private fun encodeForSession(source: Bitmap): ByteArray? {
        val output = ByteArrayOutputStream()
        for (edge in externalEdges) {
            val bitmap = source.fitWithin(edge)
            try {
                output.reset()
                if (bitmap.compress(Bitmap.CompressFormat.JPEG, 90, output) && output.size() <= externalByteLimit) {
                    return output.toByteArray()
                }
            } finally {
                if (bitmap !== source) bitmap.recycle()
            }
        }
        return null
    }

    fun store(songID: String, data: ByteArray, edge: Int = 640): String? {
        if (data.isEmpty() || data.size > 12_000_000) return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(data, 0, data.size, bounds)
        if (bounds.outWidth !in 1..32_768 || bounds.outHeight !in 1..32_768) return null

        val hash = MessageDigest.getInstance("SHA-256").digest(data)
            .joinToString("") { "%02x".format(it.toInt() and 255) }
        val name = "$songID-$hash.jpg"
        val path = file(name) ?: return null
        if (path.isFile) return name

        val sample = sampleSize(bounds.outWidth, bounds.outHeight, edge)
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

    suspend fun preparePlaylistCover(uri: Uri): ByteArray = withContext(decoding) {
        val resolver = context.contentResolver
        val results = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, results) }
        if (results.outWidth !in 1..32_768 || results.outHeight !in 1..32_768) {
            throw IOException("Invalid playlist cover")
        }
        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSize(results.outWidth, results.outHeight, 1_200)
        }
        val decoded = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
            ?: throw IOException("Playlist cover could not be opened")
        val edge = maxOf(decoded.width, decoded.height)
        val bitmap = if (edge <= 1_200) decoded else Bitmap.createScaledBitmap(
            decoded, (decoded.width * 1_200 / edge).coerceAtLeast(1),
            (decoded.height * 1_200 / edge).coerceAtLeast(1), true
        )
        try {
            val bytes = java.io.ByteArrayOutputStream()
            if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 82, bytes)) throw IOException("Playlist cover encode failed")
            bytes.toByteArray()
        } finally {
            if (bitmap !== decoded) bitmap.recycle()
            decoded.recycle()
        }
    }

    fun thumbnail(name: String, edge: Int): Bitmap? {
        val path = file(name)?.takeIf(File::isFile) ?: return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path.path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        val decoded = BitmapFactory.decodeFile(path.path, BitmapFactory.Options().apply {
            inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, edge)
        }) ?: return null
        val scaled = decoded.fitWithin(edge)
        if (scaled !== decoded) decoded.recycle()
        return scaled
    }

    private var sessionFiles = emptySet<String>()

    fun protectSession(names: List<String>) = synchronized(cache) {
        sessionFiles = names.toSet()
    }

    data class Usage(
        val tracks: Long,
        val playlists: Long,
        val unused: Long,
        val reclaimed: Long,
        val candidates: Set<String> = emptySet(),
        val deletionFailed: Boolean = false
    )

    // Caller holds the same SAF mutation gate as imports and cover replacement.
    fun measure(tracks: Set<String>, lists: Set<String>, confirmed: Set<String>): Usage {
        var songs = 0L
        var playlists = 0L
        var unused = 0L
        var reclaimed = 0L
        val candidates = mutableSetOf<String>()
        var deletionFailed = false
        if (directory.canonicalFile != directory.absoluteFile) return Usage(0, 0, 0, 0)
        for (entry in directory.listFiles().orEmpty()) {
            val name = entry.name
            if (!fileName.matches(name) || !java.nio.file.Files.isRegularFile(
                    entry.toPath(), java.nio.file.LinkOption.NOFOLLOW_LINKS)) continue
            val bytes = entry.length()
            when {
                name in tracks -> songs += bytes
                name in lists -> playlists += bytes
                else -> synchronized(cache) {
                    if (eligibleCover(name, tracks, lists, sessionFiles)) {
                        val requested = name in confirmed
                        if (requested && entry.delete()) {
                            reclaimed += bytes
                            externalCache.remove(name)
                            cache.snapshot().keys.filter { it.name == name }.forEach(cache::remove)
                        } else {
                            deletionFailed = deletionFailed || requested
                            unused += bytes
                            candidates.add(name)
                        }
                    }
                }
            }
        }
        return Usage(songs, playlists, unused, reclaimed, candidates, deletionFailed)
    }

    fun discard(name: String?) {
        synchronized(cache) {
            if (name in sessionFiles) return
            if (name != null) {
                file(name)?.delete()
                externalCache.remove(name)
            }
            cache.snapshot().keys.filter { it.name == name }.forEach(cache::remove)
        }
    }

    private fun Bitmap.fitWithin(edge: Int): Bitmap {
        val longest = maxOf(width, height)
        if (longest <= edge) return this
        return Bitmap.createScaledBitmap(this, (width * edge / longest).coerceAtLeast(1),
            (height * edge / longest).coerceAtLeast(1), true)
    }

    private fun file(name: String): File? =
        name.takeIf { fileName.matches(it) }?.let { File(directory, it) }

    private fun sampleSize(width: Int, height: Int, edge: Int): Int {
        var sample = 1
        while (maxOf(width, height) / (sample * 2) >= edge) sample *= 2
        return sample
    }

    companion object {
        private val externalEdges = intArrayOf(640, 512, 384, 256)
        private const val externalByteLimit = 192 * 1024

        private val fileName = Regex("[0-9a-f-]{36}-[0-9a-f]{64}\\.jpg")
    }
}

private val managedCover = Regex("[0-9a-f]{8}-(?:[0-9a-f]{4}-){3}[0-9a-f]{12}-[0-9a-f]{64}[.]jpg")
internal fun eligibleCover(name: String, tracks: Set<String>, lists: Set<String>, active: Set<String>) =
    managedCover.matches(name) && name !in tracks && name !in lists && name !in active
