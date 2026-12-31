package mx.musicalesdoris.soniq.library.persistence

import android.net.Uri
import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import mx.musicalesdoris.soniq.library.models.LibraryAvailability
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.library.services.FileAccessService
import mx.musicalesdoris.soniq.platform.documents.SafGrants
import mx.musicalesdoris.soniq.platform.storage.MediaCatalogEntry
import mx.musicalesdoris.soniq.platform.storage.SafTreeEntry
import mx.musicalesdoris.soniq.platform.storage.SongEntity
import mx.musicalesdoris.soniq.platform.storage.SoniqDatabase

internal class CatalogRepository(
    private val database: SoniqDatabase,
    private val documents: FileAccessService,
    private val artwork: ArtworkStore,
    private val grants: SafGrants
) {
    private val catalog = database.catalogDao()
    private val catalogLock = grants.mutations
    private val collections = database.playlistDao()
    val songs = catalog.observeSongs().map { entries -> entries.map(SongEntity::toSong) }
    suspend fun toggleFavorite(id: String): Boolean = catalogLock.withLock {
        catalog.toggleFavorite(id, System.currentTimeMillis()) == 1
    }

    suspend fun delete(song: Song): Boolean = changeFiles {
        val previous = catalog.findByID(song.id) ?: return@changeFiles false
        val fileIdentity = documents.fileIdentity(Uri.parse(previous.documentUri))
        val removed = database.withTransaction {
            if (!collections.deleteSong(song.id, System.currentTimeMillis())) return@withTransaction false
            val trees = database.safTreeDao()
            trees.excludeAliasesOf(song.id)
            trees.saveEntry(SafTreeEntry(previous.documentKey, excluded = true))
            val media = database.mediaCatalogDao()
            media.excludeSong(song.id)
            if (fileIdentity != null && previous.contentSha256 != null) {
                media.store(MediaCatalogEntry("excluded:${previous.documentKey}", "", "", "", null,
                    fileIdentity.device, fileIdentity.inode, previous.contentSha256, present = false, excluded = true))
            }
            true
        }
        if (!removed) return@changeFiles false
        artwork.discard(previous.artworkFileName)
        grants.releaseOrphan(previous.effectiveGrant)
        true
    }

    private suspend fun <T> changeFiles(block: suspend () -> T): T = withContext(Dispatchers.IO) {
        catalogLock.withLock { withContext(NonCancellable) { block() } }
    }

    suspend fun snapshot(): List<Song> = LibraryAvailability.playable(catalog.snapshot())
}
