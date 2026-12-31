package mx.musicalesdoris.soniq.library

import android.net.Uri
import androidx.room.withTransaction
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import mx.musicalesdoris.soniq.library.models.ImportResult
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.library.persistence.ArtworkStore
import mx.musicalesdoris.soniq.library.persistence.CatalogRepository
import mx.musicalesdoris.soniq.library.persistence.PlaylistRepository
import mx.musicalesdoris.soniq.library.persistence.SnapshotWriter
import mx.musicalesdoris.soniq.library.services.FileAccessService
import mx.musicalesdoris.soniq.library.services.LyricsService
import mx.musicalesdoris.soniq.library.services.LyricsSidecar
import mx.musicalesdoris.soniq.library.services.MetadataReader
import mx.musicalesdoris.soniq.library.services.MusicImportService
import mx.musicalesdoris.soniq.platform.documents.SafGrants
import mx.musicalesdoris.soniq.platform.storage.SoniqDatabase

class SongLibrary internal constructor(
    private val database: SoniqDatabase,
    private val documents: FileAccessService,
    metadata: MetadataReader,
    private val artwork: ArtworkStore
) {
    private val writer = SnapshotWriter()
    internal val playbackFailures = kotlinx.coroutines.flow.MutableStateFlow(emptyList<String>())
    internal fun reportPlaybackFailure(message: String) {
        playbackFailures.update { if (message in it) it else it + message }
    }
    private val catalog = database.catalogDao()
    internal val grants = SafGrants(documents, catalog, database.safTreeDao())
    private val lyrics = LyricsService(database, documents)
    internal val importer = MusicImportService(database, documents, metadata, artwork, grants, lyrics)
    private val records = CatalogRepository(database, documents, artwork, grants)
    private val lists = PlaylistRepository(database, artwork, grants)
    val songs = records.songs.distinctUntilChanged()
    val playlists = lists.playlists.distinctUntilChanged()

    suspend fun toggleFavorite(id: String) = writer.write { records.toggleFavorite(id) }
    suspend fun delete(song: Song) = writer.write { records.delete(song) }
    internal suspend fun lyricBytes() = database.lyricsDao().storedBytes()

    internal suspend fun artworkUsage(confirmed: Set<String> = emptySet()) = withContext(Dispatchers.IO) {
        grants.mutations.withLock {
            val (tracks, lists) = database.withTransaction {
                catalog.artworkNames().toSet() to database.playlistDao().coverNames().toSet()
            }
            artwork.measure(tracks, lists, confirmed)
        }
    }

    suspend fun snapshot() = records.snapshot()
    suspend fun preparePlaylistCover(uri: Uri) = lists.preparePlaylistCover(uri)
    suspend fun createPlaylist(name: String, description: String, coverData: ByteArray?) =
        writer.write { lists.createPlaylist(name, description, coverData) }
    suspend fun updatePlaylist(
        id: String, name: String, description: String, coverData: ByteArray?, removeCover: Boolean
    ) = writer.write { lists.updatePlaylist(id, name, description, coverData, removeCover) }
    suspend fun deletePlaylist(id: String) = writer.write { lists.deletePlaylist(id) }
    suspend fun addSongs(playlistID: String, songIDs: List<String>) = writer.write { lists.addSongs(playlistID, songIDs) }
    suspend fun removeSong(songID: String, playlistID: String) = writer.write { lists.removeSong(songID, playlistID) }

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
