package mx.musicalesdoris.soniq.platform.documents

import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import java.io.IOException
import java.util.Locale
import mx.musicalesdoris.soniq.library.models.FolderSource

internal class AudioTreeAccess(context: Context) {
    private val resolver = context.contentResolver
    private val required = arrayOf(Document.COLUMN_DOCUMENT_ID, Document.COLUMN_DISPLAY_NAME, Document.COLUMN_MIME_TYPE)
    private val audioExtensions = setOf("mp3", "flac", "m4a", "aac", "wav", "ogg", "opus", "amr", "mp4", "aif", "aiff", "caf")

    data class Child(val id: String, val name: String, val mime: String, val modifiedAt: Long?, val size: Long?) {
        val directory get() = mime == Document.MIME_TYPE_DIR
    }
    data class Listing(val children: List<Child>, val incomplete: Boolean)

    fun rootLabel(root: Uri): String {
        val uri = documentUri(root, DocumentsContract.getTreeDocumentId(root))
        return resolver.query(uri, arrayOf(Document.COLUMN_DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) cursor.optionalText(Document.COLUMN_DISPLAY_NAME) else null
            } ?: "Carpeta seleccionada"
    }

    fun list(root: Uri, parentId: String): Listing {
        val uri = DocumentsContract.buildChildDocumentsUriUsingTree(root, parentId)
        val cursor = try {
            resolver.query(uri, required + arrayOf(Document.COLUMN_LAST_MODIFIED, Document.COLUMN_SIZE), null, null, null)
        } catch (_: IllegalArgumentException) {
            resolver.query(uri, required, null, null, null)
        } ?: throw IOException("Provider did not return a directory listing")
        return cursor.use {
            val children = mutableListOf<Child>()
            var incomplete = false
            while (it.moveToNext()) {
                val id = it.optionalText(Document.COLUMN_DOCUMENT_ID)
                val name = it.optionalText(Document.COLUMN_DISPLAY_NAME)
                val mime = it.optionalText(Document.COLUMN_MIME_TYPE)
                if (id == null || name == null || mime == null) {
                    incomplete = true
                    continue
                }
                children += Child(id, name, mime, it.optionalLong(Document.COLUMN_LAST_MODIFIED)?.takeIf { stamp -> stamp > 0 },
                    it.optionalLong(Document.COLUMN_SIZE)?.takeIf { size -> size >= 0 })
            }
            val extras = it.extras
            Listing(children, incomplete || extras.getBoolean(DocumentsContract.EXTRA_LOADING) ||
                extras.getString(DocumentsContract.EXTRA_ERROR) != null)
        }
    }

    fun isLyrics(child: Child): Boolean = !child.directory && child.name.endsWith(".lrc", ignoreCase = true)

    fun isAudio(child: Child): Boolean = !isLyrics(child) && (child.mime.startsWith("audio/") ||
        child.name.substringAfterLast('.', "").lowercase(Locale.ROOT) in audioExtensions)

    fun documentUri(root: Uri, id: String): Uri = DocumentsContract.buildDocumentUriUsingTree(root, id)

    fun folderSource(root: Uri, id: String, name: String) = FolderSource("${root.authority}/$id", name)

    private fun Cursor.optionalText(column: String): String? =
        getColumnIndex(column).takeIf { it >= 0 }?.let(::getString)?.takeIf(String::isNotBlank)

    private fun Cursor.optionalLong(column: String): Long? =
        getColumnIndex(column).takeIf { it >= 0 && !isNull(it) }?.let(::getLong)
}
