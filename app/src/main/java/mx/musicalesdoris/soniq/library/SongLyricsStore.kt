package mx.musicalesdoris.soniq.library

import android.database.sqlite.SQLiteException
import android.net.Uri
import androidx.room.withTransaction
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.withContext
import mx.musicalesdoris.soniq.platform.documents.AudioDocumentAccess
import mx.musicalesdoris.soniq.platform.storage.SongLyricChunk
import mx.musicalesdoris.soniq.platform.storage.SongLyricsEntity
import mx.musicalesdoris.soniq.platform.storage.SoniqDatabase
import mx.musicalesdoris.soniq.player.LRCParser
import mx.musicalesdoris.soniq.player.LRCLyrics
import mx.musicalesdoris.soniq.player.LyricsTiming

internal enum class LyricsOrigin(val code: Int) {
    NONE(0), MANUAL(1), AUTOMATIC(2), SUPPRESSED(3);

    val allowsAutomatic get() = this == NONE || this == AUTOMATIC

    companion object {
        fun from(code: Int?) = entries.firstOrNull { it.code == code } ?: NONE
    }
}

internal enum class LyricsImportResult { SAVED, UNCHANGED, INVALID, TOO_LARGE, UNAVAILABLE, SONG_REMOVED }

internal data class LyricsSidecar(
    val root: Uri, val uri: Uri, val name: String, val modifiedAt: Long?, val size: Long?
)

internal class SongLyricsStore(
    private val database: SoniqDatabase,
    private val documents: AudioDocumentAccess
) {
    private val dao = database.lyricsDao()
    private val catalog = database.catalogDao()

    fun observe(songID: String) = dao.observe(songID).distinctUntilChanged()

    suspend fun read(songID: String, revision: Long): LRCLyrics? = withContext(Dispatchers.IO) {
        val chunks = database.withTransaction {
            val current = dao.find(songID) ?: return@withTransaction emptyList()
            if (current.revision != revision || current.digest == null) emptyList() else dao.chunks(songID)
        }
        val size = chunks.sumOf(ByteArray::size)
        if (size !in 1..LRCParser.MAX_BYTES) return@withContext null
        val data = ByteArray(size)
        var offset = 0
        for (chunk in chunks) {
            chunk.copyInto(data, offset)
            offset += chunk.size
        }
        LRCParser.parse(data)
    }

    suspend fun importManual(songID: String, uri: Uri): LyricsImportResult = import(songID, uri, null)

    suspend fun importAutomatic(songID: String, sidecar: LyricsSidecar): LyricsImportResult =
        import(songID, sidecar.uri, sidecar)

    private suspend fun import(songID: String, uri: Uri, sidecar: LyricsSidecar?): LyricsImportResult =
        documentOperation {
            if (uri.scheme != "content") return@documentOperation LyricsImportResult.INVALID
            val previous = dao.find(songID)
            val sourceKey = sidecar?.let { documents.key(uri) }
            if (sidecar != null && (!LyricsOrigin.from(previous?.origin).allowsAutomatic ||
                    previous?.matches(sourceKey, sidecar) == true)) return@documentOperation LyricsImportResult.UNCHANGED

            val info = if (sidecar == null) documents.describe(uri) else null
            val name = sidecar?.name ?: info?.fileName ?: return@documentOperation LyricsImportResult.INVALID
            if (!name.endsWith(".lrc", ignoreCase = true)) return@documentOperation LyricsImportResult.INVALID
            val size = sidecar?.size ?: info?.sizeBytes
            if (size != null && size > LRCParser.MAX_BYTES) return@documentOperation LyricsImportResult.TOO_LARGE
            val data = documents.openStream(uri)?.use { readBoundedLyrics(it) }
                ?: return@documentOperation LyricsImportResult.UNAVAILABLE
            if (LRCParser.parse(data) == null) return@documentOperation LyricsImportResult.INVALID
            currentCoroutineContext().ensureActive()
            val digest = MessageDigest.getInstance("SHA-256").digest(data).joinToString("") {
                "%02x".format(it.toInt() and 255)
            }

            database.withTransaction {
                if (catalog.findByID(songID) == null) return@withTransaction LyricsImportResult.SONG_REMOVED
                if (sidecar != null && database.safTreeDao().currentRoot()?.uri != sidecar.root.toString()) {
                    return@withTransaction LyricsImportResult.UNAVAILABLE
                }
                val current = dao.find(songID) ?: SongLyricsEntity(songID)
                if (sidecar != null && !LyricsOrigin.from(current.origin).allowsAutomatic) {
                    return@withTransaction LyricsImportResult.UNCHANGED
                }
                val changed = current.digest != digest
                val next = current.copy(
                    revision = if (changed) current.revision + 1 else current.revision,
                    origin = if (sidecar == null) LyricsOrigin.MANUAL.code else LyricsOrigin.AUTOMATIC.code,
                    digest = digest, sourceKey = sourceKey, sourceName = sidecar?.name,
                    sourceModifiedAt = sidecar?.modifiedAt, sourceSize = sidecar?.size
                )
                if (next == current) return@withTransaction LyricsImportResult.UNCHANGED
                dao.save(next)
                if (changed) {
                    dao.clearChunks(songID)
                    dao.insertChunks(data.indices.step(CHUNK_SIZE).mapIndexed { index, start ->
                        SongLyricChunk(songID, index, data.copyOfRange(start, minOf(data.size, start + CHUNK_SIZE)))
                    })
                }
                LyricsImportResult.SAVED
            }
        }

    suspend fun remove(songID: String): LyricsImportResult = documentOperation {
        database.withTransaction {
            if (catalog.findByID(songID) == null) return@withTransaction LyricsImportResult.SONG_REMOVED
            val current = dao.find(songID) ?: return@withTransaction LyricsImportResult.UNCHANGED
            if (current.digest == null) return@withTransaction LyricsImportResult.UNCHANGED
            dao.clearChunks(songID)
            dao.save(SongLyricsEntity(songID, LyricsOrigin.SUPPRESSED.code, current.revision + 1, current.offsetMs))
            LyricsImportResult.SAVED
        }
    }

    suspend fun adjustOffset(songID: String, deltaMs: Int?): LyricsImportResult = documentOperation {
        database.withTransaction {
            if (catalog.findByID(songID) == null) return@withTransaction LyricsImportResult.SONG_REMOVED
            val current = dao.find(songID) ?: SongLyricsEntity(songID)
            val adjusted = LyricsTiming.adjusted(current.offsetMs, deltaMs)
            if (adjusted == current.offsetMs) return@withTransaction LyricsImportResult.UNCHANGED
            dao.save(current.copy(offsetMs = adjusted))
            LyricsImportResult.SAVED
        }
    }

    private fun SongLyricsEntity.matches(key: String?, sidecar: LyricsSidecar): Boolean =
        origin == LyricsOrigin.AUTOMATIC.code && digest != null &&
            sourceKey == key && sourceName == sidecar.name && sourceModifiedAt != null &&
            sourceModifiedAt == sidecar.modifiedAt && sourceSize != null && sourceSize == sidecar.size

    private suspend fun documentOperation(block: suspend () -> LyricsImportResult): LyricsImportResult =
        withContext(Dispatchers.IO) {
            try {
                block()
            } catch (_: LyricsTooLargeException) {
                LyricsImportResult.TOO_LARGE
            } catch (_: IOException) {
                LyricsImportResult.UNAVAILABLE
            } catch (_: SecurityException) {
                LyricsImportResult.UNAVAILABLE
            } catch (_: IllegalArgumentException) {
                LyricsImportResult.UNAVAILABLE
            } catch (_: SQLiteException) {
                LyricsImportResult.UNAVAILABLE
            }
        }

    private companion object {
        const val CHUNK_SIZE = 64 * 1024
    }
}

internal class LyricsTooLargeException : IOException()

internal suspend fun readBoundedLyrics(stream: InputStream): ByteArray {
    val context = currentCoroutineContext()
    val output = ByteArrayOutputStream()
    val buffer = ByteArray(16 * 1024)
    while (true) {
        context.ensureActive()
        val count = stream.read(buffer, 0, minOf(buffer.size, LRCParser.MAX_BYTES - output.size() + 1))
        if (count < 0) break
        if (count == 0) {
            val byte = stream.read()
            if (byte < 0) break
            if (output.size() == LRCParser.MAX_BYTES) throw LyricsTooLargeException()
            output.write(byte)
        } else {
            if (count > LRCParser.MAX_BYTES - output.size()) throw LyricsTooLargeException()
            output.write(buffer, 0, count)
        }
    }
    return output.toByteArray()
}
