package mx.musicalesdoris.soniq.platform.documents

import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import android.system.ErrnoException
import android.system.Os
import android.system.OsConstants
import java.io.IOException
import java.io.InputStream
import java.security.MessageDigest
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import mx.musicalesdoris.soniq.library.FolderSource

class AudioDocumentAccess(private val context: Context) {
    private val resolver = context.contentResolver

    data class Document(val fileName: String, val sizeBytes: Long?, val folder: FolderSource?)
    data class FileIdentity(val device: Long, val inode: Long)

    fun fileIdentity(uri: Uri): FileIdentity? {
        return try {
            resolver.openFileDescriptor(uri, "r")?.use { descriptor ->
                val stat = Os.fstat(descriptor.fileDescriptor)
                if (OsConstants.S_ISREG(stat.st_mode) && stat.st_ino > 0) {
                    FileIdentity(stat.st_dev, stat.st_ino)
                } else null
            }
        } catch (_: ErrnoException) {
            null
        } catch (_: IOException) {
            null
        } catch (_: SecurityException) {
            null
        }
    }

    fun key(uri: Uri): String {
        require(uri.scheme == ContentResolver.SCHEME_CONTENT)
        return if (DocumentsContract.isDocumentUri(context, uri)) {
            "${uri.authority}/${DocumentsContract.getDocumentId(uri)}"
        } else {
            uri.normalizeScheme().toString()
        }
    }

    fun hasReadAccess(uri: Uri): Boolean =
        resolver.persistedUriPermissions.any { it.uri == uri && it.isReadPermission }

    fun persistReadAccess(uri: Uri) {
        if (!hasReadAccess(uri)) {
            resolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun releaseReadAccess(uri: Uri) {
        resolver.releasePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    fun describe(uri: Uri): Document? = resolver.query(
        uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null
    )?.use { cursor ->
        if (!cursor.moveToFirst()) return@use null
        val nameColumn = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        val fileName = if (nameColumn >= 0) cursor.getString(nameColumn) else null
        if (fileName.isNullOrBlank()) return@use null
        val sizeColumn = cursor.getColumnIndex(OpenableColumns.SIZE)
        val size = if (sizeColumn >= 0 && !cursor.isNull(sizeColumn)) {
            cursor.getLong(sizeColumn).takeIf { it >= 0 }
        } else null
        Document(fileName, size, sourceFolder(uri))
    }
    fun openStream(uri: Uri): InputStream? = resolver.openInputStream(uri)

    suspend fun contentSha256(uri: Uri, sizeBytes: Long?): String? {
        val limit = 64L * 1024 * 1024
        if (sizeBytes != null && sizeBytes > limit) return null
        val stream = openStream(uri) ?: return null
        val digest = MessageDigest.getInstance("SHA-256")
        stream.use {
            val buffer = ByteArray(64 * 1024)
            var total = 0L
            while (true) {
                currentCoroutineContext().ensureActive()
                val count = stream.read(buffer)
                if (count <= 0) break
                total += count
                if (total > limit) return null
                digest.update(buffer, 0, count)
            }
            if (total == 0L || sizeBytes != null && total != sizeBytes) return null
        }
        return digest.digest().joinToString("") { "%02x".format(it.toInt() and 255) }
    }

    fun canOpen(uri: Uri): Boolean {
        if (!hasReadAccess(uri)) return false
        return try {
            resolver.openFileDescriptor(uri, "r")?.use { true } ?: false
        } catch (_: IOException) {
            false
        } catch (_: SecurityException) {
            false
        } catch (_: IllegalArgumentException) {
            false
        }
    }

    private fun sourceFolder(uri: Uri): FolderSource? {
        if (uri.authority != "com.android.externalstorage.documents") return null
        if (!DocumentsContract.isDocumentUri(context, uri)) return null
        // This provider exposes a volume and relative path in its document IDs.
        val documentId = DocumentsContract.getDocumentId(uri)
        val volume = documentId.substringBefore(':', "")
        val relative = documentId.substringAfter(':', "")
        if (volume.isBlank() || relative.isBlank() || relative.startsWith('/')) return null
        val parent = relative.substringBeforeLast('/', "")
        val label = parent.substringAfterLast('/').takeIf(String::isNotBlank) ?: return null
        return FolderSource("${uri.authority}/$volume:$parent", label)
    }
}
