package mx.musicalesdoris.soniq.library

import android.database.sqlite.SQLiteException
import android.net.Uri
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import mx.musicalesdoris.soniq.platform.documents.AudioDocumentAccess
import mx.musicalesdoris.soniq.platform.media.AudioMetadataAccess
import mx.musicalesdoris.soniq.platform.storage.ArtworkFiles
import mx.musicalesdoris.soniq.platform.storage.CatalogDao
import mx.musicalesdoris.soniq.platform.storage.SongEntity

class SongLibrary internal constructor(
    private val catalog: CatalogDao,
    private val documents: AudioDocumentAccess,
    private val metadata: AudioMetadataAccess,
    private val artwork: ArtworkFiles
) {
    data class ImportResult(val added: List<Song>, val duplicates: Int, val recovered: Int, val failed: Int)

    private sealed interface Import {
        data class Added(val song: Song) : Import
        data object Duplicate : Import
        data object Recovered : Import
    }

    private val catalogLock = Mutex()
    val songs = catalog.observeSongs().map { entries -> entries.map(SongEntity::toSong) }

    suspend fun snapshot(): List<Song> = catalog.snapshot().filter { it.isAvailable }.map(SongEntity::toSong)

    suspend fun importSongs(uris: List<Uri>, recoverySongID: String? = null): ImportResult = withContext(Dispatchers.IO) {
        catalogLock.withLock {
            val added = mutableListOf<Song>()
            var duplicates = 0
            var recovered = 0
            var failed = 0
            for (uri in uris.distinct()) {
                currentCoroutineContext().ensureActive()
                val result = attempt { importSong(uri, recoverySongID) }
                when (result) {
                    is Import.Added -> added += result.song
                    Import.Duplicate -> duplicates++
                    Import.Recovered -> recovered++
                    null -> failed++
                }
            }
            ImportResult(added, duplicates, recovered, failed)
        }
    }

    suspend fun refreshCatalog(forceMetadata: Boolean): Int = withContext(Dispatchers.IO) {
        catalogLock.withLock {
            var failures = 0
            for (current in catalog.snapshot()) {
                currentCoroutineContext().ensureActive()
                val uri = Uri.parse(current.documentUri)
                val available = documents.canOpen(uri)
                catalog.updateAvailability(current.id, available)
                if (!available || current.metadataScanned && !forceMetadata) continue
                if (attempt {
                        val document = documents.describe(uri) ?: throw IOException("Missing display name")
                        val fingerprint = attempt { documents.contentSha256(uri, document.sizeBytes) }
                        update(current.copy(isAvailable = true), readSong(current, uri, current.documentKey, document, fingerprint))
                        true
                    } == null) failures++
            }
            failures
        }
    }

    private suspend fun importSong(uri: Uri, recoverySongID: String?): Import {
        val key = documents.key(uri)
        val byDocument = catalog.findDocument(key)
        val existing = if (recoverySongID == null) byDocument else {
            if (byDocument != null && byDocument.id != recoverySongID) {
                throw IOException("Document already belongs to another record")
            }
            catalog.findByID(recoverySongID) ?: throw IOException("Missing recovery target")
        }
        if (recoverySongID == null && existing != null && existing.isAvailable && documents.canOpen(Uri.parse(existing.documentUri))) {
            return Import.Duplicate
        }

        val hadGrant = documents.hasReadAccess(uri)
        documents.persistReadAccess(uri)
        var saved = false
        try {
            val document = documents.describe(uri) ?: throw IOException("Missing display name")
            if (existing == null && referencesKnownFile(uri, document)) return Import.Duplicate
            val fingerprint = attempt { documents.contentSha256(uri, document.sizeBytes) }
            if (existing != null && existing.documentKey != key &&
                (fingerprint == null || fingerprint != existing.contentSha256)
            ) throw IOException("Document content could not be verified")
            val entry = readSong(existing, uri, key, document, fingerprint)
            return withContext(NonCancellable) {
                if (existing != null) {
                    update(existing, entry)
                    saved = true
                    Import.Recovered
                } else {
                    try {
                        saved = catalog.insert(entry) != -1L
                        if (saved) Import.Added(entry.toSong()) else Import.Duplicate
                    } finally {
                        if (!saved) artwork.discard(entry.artworkFileName)
                    }
                }
            }
        } finally {
            if (!saved && !hadGrant) attempt { documents.releaseReadAccess(uri) }
        }
    }

    private fun readSong(
        existing: SongEntity?,
        uri: Uri,
        key: String,
        document: AudioDocumentAccess.Document,
        fingerprint: String?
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
            sizeBytes = document.sizeBytes,
            importedAt = existing?.importedAt ?: System.currentTimeMillis(),
            albumTitle = flac?.album ?: common.album.cleanTag(),
            genreName = flac?.genre ?: common.genre.cleanTag(),
            trackNumber = flac?.trackNumber ?: common.trackNumber,
            sourceFolderKey = document.folder?.key,
            sourceFolderLabel = document.folder?.label,
            artworkFileName = flacArtwork ?: commonArtwork?.let { artwork.store(id, it) },
            metadataScanned = true,
            contentSha256 = fingerprint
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

    private suspend fun referencesKnownFile(uri: Uri, document: AudioDocumentAccess.Document): Boolean {
        val candidates = catalog.findAliasCandidates(document.fileName, document.sizeBytes)
        if (candidates.isEmpty()) return false
        val identity = documents.fileIdentity(uri) ?: return false
        return candidates.any { candidate ->
            val candidateUri = Uri.parse(candidate.documentUri)
            documents.hasReadAccess(candidateUri) && documents.fileIdentity(candidateUri) == identity
        }
    }

    private fun String?.cleanTag(): String? = this?.trim()?.takeIf(String::isNotEmpty)

    private inline fun <T> attempt(block: () -> T): T? = try {
        block()
    } catch (_: IOException) {
        null
    } catch (_: SecurityException) {
        null
    } catch (_: IllegalArgumentException) {
        null
    } catch (_: SQLiteException) {
        null
    } catch (error: CancellationException) {
        throw error
    } catch (_: IllegalStateException) {
        null
    }
}
