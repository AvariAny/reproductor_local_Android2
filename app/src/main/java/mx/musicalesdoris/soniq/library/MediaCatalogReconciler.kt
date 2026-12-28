package mx.musicalesdoris.soniq.library

import android.net.Uri
import android.provider.DocumentsContract
import androidx.room.withTransaction
import java.io.IOException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import mx.musicalesdoris.soniq.platform.documents.AudioDocumentAccess
import mx.musicalesdoris.soniq.platform.media.MediaStoreAudioAccess
import mx.musicalesdoris.soniq.platform.storage.ArtworkFiles
import mx.musicalesdoris.soniq.platform.storage.MediaCatalogEntry
import mx.musicalesdoris.soniq.platform.storage.SongEntity
import mx.musicalesdoris.soniq.platform.storage.SoniqDatabase

/** Reconciles MediaStore access routes without owning a separate catalog. */
internal class MediaCatalogReconciler(
    private val database: SoniqDatabase,
    private val documents: AudioDocumentAccess,
    private val artwork: ArtworkFiles,
    private val library: SongLibrary
) {
    private val catalog = database.catalogDao()
    private val source = database.mediaCatalogDao()
    private val exclusions = database.safTreeDao()
    private val importer = library.importer

    suspend fun accept(audio: MediaStoreAudioAccess.Audio, providerAlias: () -> String?): Boolean =
        library.grants.mutations.withLock {
            val uri = audio.uri.toString()
            val prior = source.find(uri)
            val linked = prior?.songID?.let { catalog.findByID(it) }
            val sameRegistration = prior?.version == audio.version && prior.present
            if (sameRegistration && prior.stamp == audio.stamp &&
                (prior.excluded || linked?.isAvailable == true)
            ) return@withLock true

            val identity = documents.fileIdentity(audio.uri)
            val documentKeys = (audio.documentKeys + listOfNotNull(providerAlias())).distinct()
            val pathExcluded = documentKeys.any { exclusions.findEntry(it)?.excluded == true }
            val related = if (identity == null) emptyList() else source.byFile(identity.device, identity.inode)
            val fingerprint = documents.fingerprint(audio.uri) ?: throw IOException("Unreadable or empty MediaStore item")
            val matchingIdentity = related.filter { it.digest == fingerprint.sha256 }
            val excluded = pathExcluded || sameRegistration && prior?.excluded == true ||
                matchingIdentity.any(MediaCatalogEntry::excluded)
            val entry = MediaCatalogEntry(uri, audio.volume, audio.version, audio.stamp, null,
                identity?.device, identity?.inode, fingerprint.sha256, excluded = excluded)
            if (excluded) {
                source.store(entry)
                return@withLock true
            }

            // A live file descriptor proves a cross-provider alias. The canonical local document ID also
            // covers ExternalStorageProvider when its individual grant was revoked.
            val document = documentKeys.firstNotNullOfOrNull { catalog.findDocument(it) }
            val matchingSongs = matchingIdentity.mapNotNull { it.songID }.distinct()
            val existing = linked.takeIf { sameRegistration } ?: document ?:
                importer.knownAlias(audio.uri, audio.document) ?: matchingSongs.singleOrNull()?.let { catalog.findByID(it) }
            val old = existing?.takeIf { Uri.parse(it.documentUri).authority != "media" }
            val keepSaf = old != null && documents.canOpen(Uri.parse(old.documentUri))
            val key = existing?.documentKey ?: unusedKey(audio)
            val read = importer.readSong(existing, audio.uri, key, audio.document, fingerprint)
            val updated = if (keepSaf) {
                read.entry.copy(documentUri = old.documentUri, readGrantUri = old.effectiveGrant,
                    sourceFolderKey = old.sourceFolderKey ?: read.entry.sourceFolderKey,
                    sourceFolderLabel = old.sourceFolderLabel ?: read.entry.sourceFolderLabel)
            } else read.entry.copy(readGrantUri = existing?.effectiveGrant)

            withContext(NonCancellable) {
                try {
                    database.withTransaction {
                        if (linked != null && linked.id != updated.id && linked.documentUri == uri) restoreSafOrMarkUnavailable(linked)
                        if (existing == null) {
                            if (catalog.insert(updated) == -1L) throw IOException("Duplicated canonical document")
                        } else check(catalog.update(updated) == 1)
                        source.store(entry.copy(songID = updated.id))
                    }
                } catch (error: Exception) {
                    if (existing?.artworkFileName != updated.artworkFileName) artwork.discard(updated.artworkFileName)
                    throw error
                }
                if (existing != null && existing.artworkFileName != updated.artworkFileName) artwork.discard(existing.artworkFileName)
            }
            importer.scanEmbedded(updated, audio.uri, read.flac)
            true
        }

    suspend fun markMissing(entry: MediaCatalogEntry) = library.grants.mutations.withLock {
        if (!entry.present) return@withLock
        database.withTransaction {
            source.markMissing(entry.uri)
            val song = entry.songID?.let { catalog.findByID(it) } ?: return@withTransaction
            if (song.documentUri == entry.uri) restoreSafOrMarkUnavailable(song)
        }
    }

    suspend fun permissionUnavailable() = library.grants.mutations.withLock {
        for (song in catalog.mediaBacked()) restoreSafOrMarkUnavailable(song)
    }

    private suspend fun restoreSafOrMarkUnavailable(song: SongEntity) {
        val backup = song.readGrantUri?.let(Uri::parse)?.let { grant ->
            if (DocumentsContract.isTreeUri(grant)) {
                val prefix = "${grant.authority}/"
                if (!song.documentKey.startsWith(prefix)) null
                else DocumentsContract.buildDocumentUriUsingTree(grant, song.documentKey.removePrefix(prefix))
            } else grant
        }
        if (backup != null && documents.canOpen(backup)) {
            catalog.update(song.copy(documentUri = backup.toString(), isAvailable = true))
        } else catalog.updateAvailability(song.id, false)
    }

    private suspend fun unusedKey(audio: MediaStoreAudioAccess.Audio): String {
        val key = "mediastore/${audio.volume}/${audio.version}/${audio.uri.lastPathSegment}"
        return if (catalog.findDocument(key) == null) key else "$key/${java.util.UUID.randomUUID()}"
    }
}
