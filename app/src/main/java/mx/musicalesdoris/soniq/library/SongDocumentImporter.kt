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
import mx.musicalesdoris.soniq.platform.storage.MediaCatalogEntry
import mx.musicalesdoris.soniq.platform.storage.SongEntity
import mx.musicalesdoris.soniq.platform.storage.SoniqDatabase

/** Document ingestion used by SongLibrary and the SAF tree adapter. */
internal class SongDocumentImporter(
    private val database: SoniqDatabase,
    private val documents: AudioDocumentAccess,
    private val metadata: AudioMetadataAccess,
    private val artwork: ArtworkFiles,
    private val grants: SafGrants,
    private val lyrics: SongLyricsStore
) {
    private val catalog = database.catalogDao()
    private val trees = database.safTreeDao()
    private val media = database.mediaCatalogDao()

    private sealed interface Result {
        val id: String
        data class Added(val song: Song) : Result { override val id get() = song.id }
        data class Existing(override val id: String, val recovered: Boolean = false) : Result
    }
    enum class TreeResult { ADDED, EXISTING, REJECTED, EXCLUDED }
    data class TreeImport(val result: TreeResult, val songID: String? = null)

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
        var failures = 0
        val pendingLyrics = lyrics.pendingEmbeddedIds()
        for (row in catalog.snapshot()) {
            currentCoroutineContext().ensureActive()
            if (!forceMetadata && Uri.parse(row.documentUri).authority == "media" && row.id !in pendingLyrics) continue
            grants.mutations.withLock {
                val current = catalog.findByID(row.id) ?: return@withLock
                val uri = Uri.parse(current.documentUri)
                if (!forceMetadata && uri.authority == "media") {
                    if (current.isAvailable && current.id in pendingLyrics) lyrics.scanEmbedded(current)
                    return@withLock
                }
                val available = documents.canOpen(uri)
                val fallback = if (available) null else media.bySong(current.id).firstOrNull {
                    documents.canOpen(Uri.parse(it.uri))
                }
                if (fallback != null) {
                    val restored = current.copy(documentUri = fallback.uri, isAvailable = true)
                    catalog.update(restored)
                    if (restored.id in pendingLyrics) lyrics.scanEmbedded(restored)
                    return@withLock
                }
                catalog.updateAvailability(current.id, available)
                if (!available) return@withLock
                if (current.metadataScanned && !forceMetadata) {
                    if (current.id in pendingLyrics) lyrics.scanEmbedded(current)
                    return@withLock
                }
                if (attemptDocument {
                        val info = documents.describe(uri) ?: throw IOException("Missing display name")
                        refreshSong(current, uri, info)
                        true
                    } == null) failures++
            }
        }
        failures
    }

    suspend fun importFromTree(
        root: Uri, uri: Uri, info: AudioDocumentAccess.Document, modifiedAt: Long?
    ): TreeImport = grants.mutations.withLock {
        if (trees.currentRoot()?.uri != root.toString()) throw CancellationException("The selected root changed")
        val key = documents.key(uri)
        val recorded = trees.findEntry(key)
        if (recorded?.excluded == true) return@withLock TreeImport(TreeResult.EXCLUDED)
        val existing = catalog.findDocument(key)
        if (existing == null && attemptDocument { excludedMediaAliases(uri).isNotEmpty() } == true) {
            return@withLock TreeImport(TreeResult.EXCLUDED)
        }
        val result = attemptDocument {
            if (existing != null && Uri.parse(existing.documentUri).authority != "media" && documents.canOpen(Uri.parse(existing.documentUri))) {
                val unchanged = modifiedAt != null && recorded != null && recorded.modifiedAt == modifiedAt &&
                    recorded.fileName == info.fileName && recorded.sizeBytes == info.sizeBytes &&
                    recorded.songID == existing.id && existing.metadataScanned
                if (!unchanged) refreshSong(existing, Uri.parse(existing.documentUri), info)
                else {
                    catalog.updateAvailability(existing.id, true)
                    lyrics.scanEmbedded(existing)
                }
                Result.Existing(existing.id)
            } else importDocument(uri, recoveryID = null, knownInfo = info)
        } ?: return@withLock TreeImport(TreeResult.REJECTED)
        // If cancellation falls between commits, the next pass finds the same catalog UUID.
        trees.saveEntry(SafTreeEntry(key, result.id, info.fileName, modifiedAt, info.sizeBytes))
        TreeImport(if (result is Result.Added) TreeResult.ADDED else TreeResult.EXISTING, result.id)
    }

    private suspend fun refreshSong(previous: SongEntity, uri: Uri, info: AudioDocumentAccess.Document) {
        val source = previous.sourceFolderKey?.let { key ->
            previous.sourceFolderLabel?.let { FolderSource(key, it) }
        }
        val read = readSong(previous, uri, previous.documentKey, info.copy(folder = info.folder ?: source),
            documents.fingerprint(uri) ?: throw IOException("Empty or unreadable document"))
        update(previous, read.entry)
        scanEmbedded(read.entry, uri, read.flac)
    }

    private suspend fun importDocument(
        uri: Uri, recoveryID: String?, knownInfo: AudioDocumentAccess.Document? = null
    ): Result {
        val key = documents.key(uri)
        val byDocument = catalog.findDocument(key)
        val target = if (recoveryID == null) byDocument else {
            if (byDocument != null && byDocument.id != recoveryID) {
                throw IOException("Document already belongs to another record")
            }
            catalog.findByID(recoveryID) ?: throw IOException("Missing recovery target")
        }
        if (recoveryID == null && target != null && Uri.parse(target.documentUri).authority != "media" &&
            documents.canOpen(Uri.parse(target.documentUri))
        ) {
            catalog.updateAvailability(target.id, true)
            lyrics.scanEmbedded(target)
            return Result.Existing(target.id)
        }

        val grant = documents.grantUri(uri).toString()
        val hadGrant = documents.hasReadAccess(uri)
        // Descendants borrow the already-persisted tree grant. Never acquire a grant per child.
        if (knownInfo != null && !hadGrant) throw SecurityException("Missing tree grant")
        if (!hadGrant) documents.persistReadAccess(uri)
        var saved = false
        try {
            val info = knownInfo ?: documents.describe(uri) ?: throw IOException("Missing display name")
            val existing = target ?: knownAlias(uri, info)
            val linkedByFile = target == null && existing != null
            if (linkedByFile && Uri.parse(requireNotNull(existing).documentUri).authority != "media") {
                lyrics.scanEmbedded(existing)
                return Result.Existing(existing.id)
            }
            val fingerprint = documents.fingerprint(uri) ?: throw IOException("Empty or unreadable document")
            if (existing != null && existing.documentKey != key && !linkedByFile) {
                val priorUri = Uri.parse(existing.documentUri)
                val knownChecksum = existing.contentSha256 ?: if (documents.hasReadAccess(priorUri)) {
                    documents.fingerprint(priorUri)?.sha256
                } else null
                if (fingerprint.sha256 != knownChecksum) throw IOException("Document content could not be verified")
            }

            val read = readSong(existing, uri, key, info, fingerprint)
            val entry = read.entry.copy(
                readGrantUri = grant.takeIf { documents.hasPersistedAccess(uri) }
            )
            val explicitExclusions = if (knownInfo == null) excludedMediaAliases(uri, fingerprint) else emptyList()
            val result = withContext(NonCancellable) {
                if (existing != null) {
                    update(existing, entry, explicitExclusions)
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
                            for (alias in explicitExclusions) media.store(alias.copy(songID = entry.id, excluded = false))
                        }
                        saved = true
                        Result.Added(entry.toSong())
                    } finally {
                        if (!saved) artwork.discard(entry.artworkFileName)
                    }
                }
            }
            scanEmbedded(entry, uri, read.flac)
            return result
        } finally {
            if (!saved && !hadGrant) withContext(NonCancellable) { grants.releaseOrphan(grant) }
        }
    }

    internal suspend fun excludedMediaAliases(
        uri: Uri, verified: AudioDocumentAccess.Fingerprint? = null
    ): List<MediaCatalogEntry> {
        val identity = documents.fileIdentity(uri) ?: return emptyList()
        val excluded = media.byFile(identity.device, identity.inode).filter { it.excluded && it.digest != null }
        if (excluded.isEmpty()) return emptyList()
        val hash = (verified ?: documents.fingerprint(uri))?.sha256 ?: return emptyList()
        return excluded.filter { it.digest == hash }
    }

    internal data class SongRead(val entry: SongEntity, val flac: FLACMetadataReader.Metadata?)

    internal suspend fun scanEmbedded(song: SongEntity, uri: Uri, flac: FLACMetadataReader.Metadata?) {
        lyrics.scanEmbedded(song, uri, flac)
    }

    internal suspend fun readSong(
        existing: SongEntity?,
        uri: Uri,
        key: String,
        document: AudioDocumentAccess.Document,
        fingerprint: AudioDocumentAccess.Fingerprint
    ): SongRead {
        val context = currentCoroutineContext()
        val flac = documents.openStream(uri)?.buffered()?.use { FLACMetadataReader.read(it) { context.ensureActive() } }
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
        val entry = SongEntity(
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
            readGrantUri = if (uri.authority == "media") existing?.readGrantUri else documents.grantUri(uri).toString(),
            favoritedAt = existing?.favoritedAt
        )
        return SongRead(entry, flac)
    }

    private suspend fun update(
        previous: SongEntity, entry: SongEntity, aliases: List<MediaCatalogEntry> = emptyList()
    ) = withContext(NonCancellable) {
        if (previous == entry && aliases.isEmpty()) return@withContext
        val artworkChanged = previous.artworkFileName != entry.artworkFileName
        try {
            database.withTransaction {
                check(catalog.update(entry) == 1) { "Catalog row disappeared" }
                for (alias in aliases) media.store(alias.copy(songID = entry.id, excluded = false))
            }
        } catch (error: Exception) {
            if (artworkChanged) artwork.discard(entry.artworkFileName)
            throw error
        }
        if (artworkChanged) artwork.discard(previous.artworkFileName)
    }


    internal suspend fun knownAlias(uri: Uri, document: AudioDocumentAccess.Document): SongEntity? {
        val sameName = catalog.findAliasCandidates(document.fileName)
        val identity = documents.fileIdentity(uri) ?: return null
        val indexed = media.byFile(identity.device, identity.inode).mapNotNull { alias ->
            alias.songID?.let { catalog.findByID(it) }
        }
        return (sameName + indexed).distinctBy(SongEntity::id).firstOrNull { candidate ->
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
