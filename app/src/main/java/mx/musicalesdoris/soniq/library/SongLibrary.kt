package mx.musicalesdoris.soniq.library

import android.net.Uri
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import mx.musicalesdoris.soniq.platform.documents.AudioDocumentAccess
import mx.musicalesdoris.soniq.platform.media.AudioMetadataAccess
import mx.musicalesdoris.soniq.platform.storage.CatalogDao
import mx.musicalesdoris.soniq.platform.storage.SongEntity

class SongLibrary(
    private val catalog: CatalogDao,
    private val documents: AudioDocumentAccess,
    private val metadata: AudioMetadataAccess
) {
    data class ImportResult(val added: List<Song>, val duplicates: Int, val failed: Int)

    private val importLock = Mutex()
    val songs = catalog.observeSongs().map { entries -> entries.map(SongEntity::toSong) }

    suspend fun snapshot(): List<Song> = catalog.snapshot().map(SongEntity::toSong)

    suspend fun importSongs(uris: List<Uri>): ImportResult = withContext(Dispatchers.IO) {
        importLock.withLock {
            val added = mutableListOf<Song>()
            var duplicates = 0
            var failed = 0
            for (uri in uris.distinct()) {
                try {
                    val song = importSong(uri)
                    if (song != null) added += song else duplicates++
                } catch (_: IOException) {
                    failed++
                } catch (_: IllegalArgumentException) {
                    failed++
                } catch (_: SecurityException) {
                    failed++
                } catch (_: android.database.sqlite.SQLiteException) {
                    failed++
                } catch (_: IllegalStateException) {
                    failed++
                }
            }
            ImportResult(added, duplicates, failed)
        }
    }

    private suspend fun importSong(uri: Uri): Song? {
        val key = documents.key(uri)
        val existing = catalog.findDocument(key)
        val hadGrant = documents.hasReadAccess(uri)
        if (existing?.documentUri == uri.toString() && hadGrant) return null
        if (existing != null && documents.hasReadAccess(Uri.parse(existing.documentUri))) return null

        documents.persistReadAccess(uri)
        var committed = false
        try {
            val document = documents.describe(uri) ?: throw IOException("Missing display name")
            if (existing == null && referencesKnownFile(uri, document)) return null
            val tags = metadata.read(uri) ?: throw IOException("Document has no audio")
            if (existing != null) {
                catalog.updateDocumentUri(existing.id, uri.toString())
                committed = true
                return null
            }
            val parsed = SongNameParser.parse(document.fileName.substringBeforeLast('.'), tags.title, tags.artist)
            val entry = SongEntity(
                id = UUID.randomUUID().toString(),
                documentKey = key,
                documentUri = uri.toString(),
                fileName = document.fileName,
                title = parsed.title,
                titleSource = parsed.titleSource.name,
                artistName = parsed.artist,
                artistSource = parsed.artistSource?.name,
                duration = tags.duration,
                sizeBytes = document.sizeBytes,
                importedAt = System.currentTimeMillis()
            )
            committed = catalog.insert(entry) != -1L
            return entry.toSong().takeIf { committed }
        } finally {
            if (!committed && !hadGrant) {
                try {
                    documents.releaseReadAccess(uri)
                } catch (_: SecurityException) {
                    // The provider may have already revoked the permission.
                }
            }
        }
    }

    private suspend fun referencesKnownFile(uri: Uri, document: AudioDocumentAccess.Document): Boolean {
        val candidates = catalog.findAliasCandidates(document.fileName, document.sizeBytes)
        if (candidates.isEmpty()) return false
        val identity = documents.fileIdentity(uri) ?: return false
        return candidates.any { candidate ->
            val candidateUri = Uri.parse(candidate.documentUri)
            documents.hasReadAccess(candidateUri) && documents.fileIdentity(candidateUri) == identity
        }
    }
}
