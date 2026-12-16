package mx.musicalesdoris.soniq.library

import android.database.sqlite.SQLiteException
import android.net.Uri
import androidx.room.withTransaction
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import mx.musicalesdoris.soniq.platform.documents.AudioDocumentAccess
import mx.musicalesdoris.soniq.platform.documents.SafGrants
import mx.musicalesdoris.soniq.platform.media.AudioMetadataAccess
import mx.musicalesdoris.soniq.platform.storage.ArtworkFiles
import mx.musicalesdoris.soniq.platform.storage.SafTreeEntry
import mx.musicalesdoris.soniq.platform.storage.SongEntity
import mx.musicalesdoris.soniq.platform.storage.SoniqDatabase

/** Document ingestion used by SongLibrary and the SAF tree adapter. */
internal class SongDocumentImporter(
    private val database: SoniqDatabase,
    private val documents: AudioDocumentAccess,
    private val metadata: AudioMetadataAccess,
    private val artwork: ArtworkFiles,
    private val grants: SafGrants
) {
    private val catalog = database.catalogDao()
    private val trees = database.safTreeDao()

    private sealed interface Result {
        val id: String
        data class Added(val song: Song) : Result { override val id get() = song.id }
        data class Existing(override val id: String, val recovered: Boolean = false) : Result
    }
    enum class TreeResult { ADDED, EXISTING, REJECTED, EXCLUDED }

    suspend fun importSongs(uris: List<Uri>, recoveryID: String?): SongLibrary.ImportResult = withContext(Dispatchers.IO) {
        grants.mutations.withLock {
            val added = mutableListOf<Song>()
            var duplicates = 0
            var recovered = 0
            var failed = 0
            for (uri in uris.distinct()) {
                currentCoroutineContext().ensureActive()
                when (val result = attemptDocument { importDocument(uri, recoveryID) }) {
                    is Result.Added -> added += result.song
                    is Result.Existing -> if (result.recovered) recovered++ else duplicates++
                    null -> failed++
                }
            }
            SongLibrary.ImportResult(added, duplicates, recovered, failed)
        }
    }

    suspend fun refreshCatalog(forceMetadata: Boolean): Int = withContext(Dispatchers.IO) {
        grants.mutations.withLock {
            var failures = 0
            for (current in catalog.snapshot()) {
                currentCoroutineContext().ensureActive()
                val uri = Uri.parse(current.documentUri)
                val available = documents.canOpen(uri)
                catalog.updateAvailability(current.id, available)
                if (!available || current.metadataScanned && !forceMetadata) continue
                if (attemptDocument {
                        val info = documents.describe(uri) ?: throw IOException("Missing display name")
                        refreshSong(current, uri, info)
                        true
                    } == null) failures++
            }
            failures
        }
    }

    suspend fun importFromTree(
        root: Uri, uri: Uri, info: AudioDocumentAccess.Document, modifiedAt: Long?
    ): TreeResult = grants.mutations.withLock {
        if (trees.currentRoot()?.uri != root.toString()) throw CancellationException("The selected root changed")
        val key = documents.key(uri)
        val recorded = trees.findEntry(key)
        if (recorded?.excluded == true) return@withLock TreeResult.EXCLUDED
        val existing = catalog.findDocument(key)
        val result = attemptDocument {
            if (existing != null && documents.canOpen(Uri.parse(existing.documentUri))) {
                val unchanged = modifiedAt != null && recorded != null && recorded.modifiedAt == modifiedAt &&
                    recorded.fileName == info.fileName && recorded.sizeBytes == info.sizeBytes &&
                    recorded.songID == existing.id && existing.metadataScanned
                if (!unchanged) refreshSong(existing, Uri.parse(existing.documentUri), info)
                else catalog.updateAvailability(existing.id, true)
                Result.Existing(existing.id)
            } else importDocument(uri, recoveryID = null, knownInfo = info)
        } ?: return@withLock TreeResult.REJECTED
        // If cancellation falls between commits, the next pass finds the same catalog UUID.
        trees.saveEntry(SafTreeEntry(key, result.id, info.fileName, modifiedAt, info.sizeBytes))
        if (result is Result.Added) TreeResult.ADDED else TreeResult.EXISTING
    }

    private suspend fun refreshSong(previous: SongEntity, uri: Uri, info: AudioDocumentAccess.Document) {
        val source = previous.sourceFolderKey?.let { key ->
            previous.sourceFolderLabel?.let { FolderSource(key, it) }
        }
        val entry = readSong(previous, uri, previous.documentKey, info.copy(folder = info.folder ?: source),
            documents.fingerprint(uri) ?: throw IOException("Empty or unreadable document"))
        update(previous, entry)
    }

    private suspend fun importDocument(
        uri: Uri, recoveryID: String?, knownInfo: AudioDocumentAccess.Document? = null
    ): Result {
        val key = documents.key(uri)
        val byDocument = catalog.findDocument(key)
        val existing = if (recoveryID == null) byDocument else {
            if (byDocument != null && byDocument.id != recoveryID) {
                throw IOException("Document already belongs to another record")
            }
            catalog.findByID(recoveryID) ?: throw IOException("Missing recovery target")
        }
        if (recoveryID == null && existing != null && documents.canOpen(Uri.parse(existing.documentUri))) {
            catalog.updateAvailability(existing.id, true)
            return Result.Existing(existing.id)
        }

        val grant = documents.grantUri(uri).toString()
        val hadGrant = documents.hasReadAccess(uri)
        // Descendants borrow the already-persisted tree grant. Never acquire a grant per child.
        if (knownInfo != null && !hadGrant) throw SecurityException("Missing tree grant")
        if (!hadGrant) documents.persistReadAccess(uri)
        var saved = false
        try {
            val info = knownInfo ?: documents.describe(uri) ?: throw IOException("Missing display name")
            if (existing == null) knownAlias(uri, info)?.let { return Result.Existing(it.id) }
            val fingerprint = documents.fingerprint(uri) ?: throw IOException("Empty or unreadable document")
            if (existing != null && existing.documentKey != key) {
                val priorUri = Uri.parse(existing.documentUri)
                val knownChecksum = existing.contentSha256 ?: if (documents.hasReadAccess(priorUri)) {
                    documents.fingerprint(priorUri)?.sha256
                } else null
                if (fingerprint.sha256 != knownChecksum) throw IOException("Document content could not be verified")
            }

            val entry = readSong(existing, uri, key, info, fingerprint)
            return withContext(NonCancellable) {
                if (existing != null) {
                    update(existing, entry)
                    saved = true
                    if (existing.effectiveGrant != grant) grants.releaseOrphan(existing.effectiveGrant)
                    Result.Existing(entry.id, recovered = true)
                } else {
                    try {
                        database.withTransaction {
                            if (catalog.insert(entry) == -1L) throw IOException("Document already inserted")
                            // An explicit file selection removes the exclusion for this identity.
                            if (knownInfo == null && trees.findEntry(key)?.excluded == true) {
                                trees.saveEntry(SafTreeEntry(key, songID = entry.id))
                            }
                        }
                        saved = true
                        Result.Added(entry.toSong())
                    } finally {
                        if (!saved) artwork.discard(entry.artworkFileName)
                    }
                }
            }
        } finally {
            if (!saved && !hadGrant) withContext(NonCancellable) { grants.releaseOrphan(grant) }
        }
    }

    private fun readSong(
        existing: SongEntity?,
        uri: Uri,
        key: String,
        document: AudioDocumentAccess.Document,
        fingerprint: AudioDocumentAccess.Fingerprint
    ): SongEntity {
        val flac = documents.openStream(uri)?.buffered()?.use(FLACMetadataReader::read)
        val common = metadata.read(uri, readArtwork = flac?.pictures.isNullOrEmpty())
            ?: throw IOException("Document has no audio")
        val commonNames = SongNameParser.parse(document.fileName.substringBeforeLast('.'), common.title, common.artist)
        val names = SongNameParser.parse(
            document.fileName.substringBeforeLast('.'), flac?.title, flac?.artist
        )
        val hasFlacTitle = names.titleSource == MetadataSource.EMBEDDED
        val hasFlacArtist = names.artistSource == MetadataSource.EMBEDDED
        val id = existing?.id ?: UUID.randomUUID().toString()
        val flacArtwork = flac?.pictures?.firstNotNullOfOrNull { artwork.store(id, it) }
        val commonArtwork = common.artwork ?: if (flacArtwork == null && !flac?.pictures.isNullOrEmpty()) {
            metadata.read(uri)?.artwork
        } else null
        return SongEntity(
            id = id,
            documentKey = key,
            documentUri = uri.toString(),
            fileName = document.fileName,
            title = if (hasFlacTitle) names.title else commonNames.title,
            titleSource = if (hasFlacTitle) MetadataSource.FLAC.name else commonNames.titleSource.name,
            artistName = if (hasFlacArtist) names.artist else commonNames.artist,
            artistSource = if (hasFlacArtist) MetadataSource.FLAC.name else commonNames.artistSource?.name,
            duration = common.duration ?: flac?.duration,
            sizeBytes = fingerprint.sizeBytes,
            importedAt = existing?.importedAt ?: System.currentTimeMillis(),
            albumTitle = flac?.album ?: common.album.cleanTag(),
            genreName = flac?.genre ?: common.genre.cleanTag(),
            trackNumber = flac?.trackNumber ?: common.trackNumber,
            sourceFolderKey = document.folder?.key,
            sourceFolderLabel = document.folder?.label,
            artworkFileName = flacArtwork ?: commonArtwork?.let { artwork.store(id, it) },
            metadataScanned = true,
            contentSha256 = fingerprint.sha256,
            readGrantUri = documents.grantUri(uri).toString(),
            favoritedAt = existing?.favoritedAt
        )
    }

    private suspend fun update(previous: SongEntity, entry: SongEntity) = withContext(NonCancellable) {
        if (previous == entry) return@withContext
        val artworkChanged = previous.artworkFileName != entry.artworkFileName
        try {
            check(catalog.update(entry) == 1) { "Catalog row disappeared" }
        } catch (error: Exception) {
            if (artworkChanged) artwork.discard(entry.artworkFileName)
            throw error
        }
        if (artworkChanged) artwork.discard(previous.artworkFileName)
    }


    private suspend fun knownAlias(uri: Uri, document: AudioDocumentAccess.Document): SongEntity? {
        val candidates = catalog.findAliasCandidates(document.fileName)
        if (candidates.isEmpty()) return null
        val identity = documents.fileIdentity(uri) ?: return null
        return candidates.firstOrNull { candidate ->
            val candidateUri = Uri.parse(candidate.documentUri)
            documents.hasReadAccess(candidateUri) && documents.fileIdentity(candidateUri) == identity
        }
    }

    private fun String?.cleanTag(): String? = this?.trim()?.takeIf(String::isNotEmpty)
}

internal inline fun <T> attemptDocument(block: () -> T): T? = try {
    block()
} catch (error: CancellationException) {
    throw error
} catch (_: IOException) {
    null
} catch (_: SecurityException) {
    null
} catch (_: IllegalArgumentException) {
    null
} catch (_: SQLiteException) {
    null
} catch (_: IllegalStateException) {
    null
}
