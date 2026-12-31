package mx.musicalesdoris.soniq.library.persistence

import android.net.Uri
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import mx.musicalesdoris.soniq.library.models.Playlist
import mx.musicalesdoris.soniq.library.services.playlistEdit
import mx.musicalesdoris.soniq.platform.documents.SafGrants
import mx.musicalesdoris.soniq.platform.storage.PlaylistEntity
import mx.musicalesdoris.soniq.platform.storage.PlaylistRecord
import mx.musicalesdoris.soniq.platform.storage.SoniqDatabase

internal class PlaylistRepository(
    database: SoniqDatabase,
    private val artwork: ArtworkStore,
    private val grants: SafGrants
) {
    private val collections = database.playlistDao()
    val playlists = collections.observePlaylists().map { it.map(PlaylistRecord::toPlaylist) }
    suspend fun preparePlaylistCover(uri: Uri): ByteArray = artwork.preparePlaylistCover(uri)

    suspend fun createPlaylist(name: String, description: String, coverData: ByteArray?): String? {
        val edit = playlistEdit(name, description) ?: return null
        return changeFiles {
            val id = UUID.randomUUID().toString()
            val now = System.currentTimeMillis()
            val cover = coverData?.let { storePlaylistCover(id, it) }
            try {
                collections.insertPlaylist(PlaylistEntity(id, edit.title, edit.description, cover, now, now))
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
        val edit = playlistEdit(name, description) ?: return false
        return changeFiles {
            val previous = collections.findPlaylist(id) ?: return@changeFiles false
            val cover = coverData?.let { storePlaylistCover(id, it) }
            val replacement = edit.replacementCover(previous.coverFileName, cover, removeCover)
            try {
                check(collections.updatePlaylist(previous.copy(
                    title = edit.title, descriptionText = edit.description,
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

    private suspend fun <T> changeFiles(block: suspend () -> T): T = withContext(Dispatchers.IO) {
        grants.mutations.withLock { withContext(NonCancellable) { block() } }
    }

    private fun storePlaylistCover(id: String, data: ByteArray): String =
        artwork.store(id, data, edge = 1_200) ?: throw IOException("Invalid playlist cover")
}
