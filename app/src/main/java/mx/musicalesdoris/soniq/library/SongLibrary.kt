package mx.musicalesdoris.soniq.library

import android.net.Uri
import androidx.room.withTransaction
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import mx.musicalesdoris.soniq.platform.documents.AudioDocumentAccess
import mx.musicalesdoris.soniq.platform.media.AudioMetadataAccess
import mx.musicalesdoris.soniq.platform.storage.ArtworkFiles
import mx.musicalesdoris.soniq.platform.documents.SafGrants
import mx.musicalesdoris.soniq.platform.storage.SafTreeEntry
import mx.musicalesdoris.soniq.platform.storage.MediaCatalogEntry
import mx.musicalesdoris.soniq.platform.storage.SoniqDatabase
import mx.musicalesdoris.soniq.platform.storage.PlaylistEntity
import mx.musicalesdoris.soniq.platform.storage.PlaylistRecord
import mx.musicalesdoris.soniq.platform.storage.SongEntity

class SongLibrary internal constructor(
    private val database: SoniqDatabase,
    private val documents: AudioDocumentAccess,
    metadata: AudioMetadataAccess,
    private val artwork: ArtworkFiles
) {
    data class ImportResult(val added: List<Song>, val duplicates: Int, val recovered: Int, val failed: Int)

    private val catalog = database.catalogDao()
    private val collections = database.playlistDao()
    internal val grants = SafGrants(documents, catalog, database.safTreeDao())
    private val catalogLock = grants.mutations
    private val lyrics = SongLyricsStore(database, documents)
    internal val importer = SongDocumentImporter(database, documents, metadata, artwork, grants, lyrics)
    val songs = catalog.observeSongs().map { entries -> entries.map(SongEntity::toSong) }

    val playlists = collections.observePlaylists().map { it.map(PlaylistRecord::toPlaylist) }

    suspend fun toggleFavorite(id: String): Boolean = catalogLock.withLock {
        catalog.toggleFavorite(id, System.currentTimeMillis()) == 1
    }

    suspend fun preparePlaylistCover(uri: Uri): ByteArray = artwork.preparePlaylistCover(uri)

    suspend fun createPlaylist(name: String, description: String, coverData: ByteArray?): String? {
        val title = playlistTitle(name) ?: return null
        return changeFiles {
            val id = UUID.randomUUID().toString()
            val now = System.currentTimeMillis()
            val cover = coverData?.let { storePlaylistCover(id, it) }
            try {
                collections.insertPlaylist(PlaylistEntity(id, title, normalizedDescription(description), cover, now, now))
            } catch (error: Exception) {
                artwork.discard(cover)
                throw error
            }
            id
        }
    }

    suspend fun updatePlaylist(
        id: String, name: String, description: String, coverData: ByteArray?, removeCover: Boolean
    ): Boolean {
        val title = playlistTitle(name) ?: return false
        return changeFiles {
            val previous = collections.findPlaylist(id) ?: return@changeFiles false
            val cover = coverData?.let { storePlaylistCover(id, it) }
            val replacement = cover ?: previous.coverFileName.takeUnless { removeCover }
            try {
                check(collections.updatePlaylist(previous.copy(
                    title = title, descriptionText = normalizedDescription(description),
                    coverFileName = replacement, updatedAt = System.currentTimeMillis()
                )) == 1) { "Playlist was removed while editing" }
            } catch (error: Exception) {
                if (cover != previous.coverFileName) artwork.discard(cover)
                throw error
            }
            if (replacement != previous.coverFileName) artwork.discard(previous.coverFileName)
            true
        }
    }

    suspend fun deletePlaylist(id: String): Boolean = changeFiles {
        val playlist = collections.findPlaylist(id) ?: return@changeFiles false
        if (collections.deletePlaylist(id) != 1) return@changeFiles false
        artwork.discard(playlist.coverFileName)
        true
    }

    suspend fun addSongs(playlistID: String, songIDs: List<String>): Boolean =
        collections.addSongs(playlistID, songIDs, System.currentTimeMillis())

    suspend fun removeSong(songID: String, playlistID: String): Boolean =
        collections.removeSong(playlistID, songID, System.currentTimeMillis())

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

    private fun storePlaylistCover(id: String, data: ByteArray): String =
        artwork.store(id, data, edge = 1_200) ?: throw IOException("Invalid playlist cover")

    suspend fun snapshot(): List<Song> = catalog.snapshot().filter { it.isAvailable }.map(SongEntity::toSong)

    suspend fun importSongs(uris: List<Uri>, recoverySongID: String? = null): ImportResult =
        importer.importSongs(uris, recoverySongID)

    suspend fun refreshCatalog(forceMetadata: Boolean): Int = importer.refreshCatalog(forceMetadata)

    internal fun observeLyrics(songID: String) = lyrics.observe(songID)
    internal suspend fun readLyrics(songID: String, revision: Long) = lyrics.read(songID, revision)
    internal suspend fun importLyrics(songID: String, uri: Uri) = lyrics.importManual(songID, uri)
    internal suspend fun importSidecar(songID: String, sidecar: LyricsSidecar) =
        lyrics.importAutomatic(songID, sidecar)
    internal suspend fun removeLyrics(songID: String) = lyrics.remove(songID)
    internal suspend fun adjustLyricsOffset(songID: String, deltaMs: Int?) = lyrics.adjustOffset(songID, deltaMs)
}
