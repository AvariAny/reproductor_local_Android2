package mx.musicalesdoris.soniq.library

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.combine
import android.database.sqlite.SQLiteException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LibraryViewModel(private val library: SongLibrary) : ViewModel() {
    enum class ImportNotice { DUPLICATE, FAILED, RECOVERED, RECOVERY_FAILED, REFRESH_FAILED, COLLECTION_FAILED }

    val catalog = combine(library.songs, library.playlists) { songs, playlists ->
        CatalogSnapshot(songs, playlists, prepareSections = true)
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CatalogSnapshot(emptyList()))
    private val mutableRefreshing = MutableStateFlow(false)
    val refreshing = mutableRefreshing.asStateFlow()
    private var refreshJob: Job? = null
    private val mutableImporting = MutableStateFlow(false)
    val importing = mutableImporting.asStateFlow()
    private val mutableNotice = MutableStateFlow<ImportNotice?>(null)
    val notice = mutableNotice.asStateFlow()

    fun importSongs(uris: List<Uri>, onImported: (Song) -> Unit, recoverySongID: String? = null) {
        if (uris.isEmpty() || mutableImporting.value) return
        mutableImporting.value = true
        mutableNotice.value = null
        viewModelScope.launch {
            try {
                val result = library.importSongs(uris, recoverySongID)
                result.added.firstOrNull()?.let(onImported)
                mutableNotice.value = when {
                    result.failed > 0 -> if (recoverySongID == null) ImportNotice.FAILED else ImportNotice.RECOVERY_FAILED
                    result.recovered > 0 -> ImportNotice.RECOVERED
                    result.added.isEmpty() && result.duplicates > 0 -> ImportNotice.DUPLICATE
                    else -> null
                }
            } catch (_: IOException) {
                mutableNotice.value = ImportNotice.FAILED
            } finally {
                mutableImporting.value = false
            }
        }
    }

    fun refresh(forceMetadata: Boolean = false) {
        if (refreshJob?.isActive == true) return
        refreshJob = viewModelScope.launch {
            mutableRefreshing.value = true
            try {
                if (library.refreshCatalog(forceMetadata) > 0) mutableNotice.value = ImportNotice.REFRESH_FAILED
            } catch (_: android.database.sqlite.SQLiteException) {
                mutableNotice.value = ImportNotice.REFRESH_FAILED
            } finally {
                mutableRefreshing.value = false
            }
        }
    }

    fun toggleFavorite(song: Song) = mutate { library.toggleFavorite(song.id) }
    fun deleteSong(song: Song) = mutate { library.delete(song) }
    fun deletePlaylist(id: String) = mutate { library.deletePlaylist(id) }
    fun addSongs(playlistID: String, ids: List<String>) = mutate { library.addSongs(playlistID, ids) }
    fun removeSong(playlistID: String, songID: String) = mutate { library.removeSong(songID, playlistID) }

    suspend fun preparePlaylistCover(uri: Uri): ByteArray = library.preparePlaylistCover(uri)

    fun savePlaylist(
        id: String?, title: String, description: String, cover: ByteArray?, removeCover: Boolean,
        done: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            val saved = collectionChange {
                if (id == null) library.createPlaylist(title, description, cover) != null
                else library.updatePlaylist(id, title, description, cover, removeCover)
            }
            done(saved)
        }
    }

    private fun mutate(operation: suspend () -> Boolean) {
        viewModelScope.launch { collectionChange(operation) }
    }

    private suspend fun collectionChange(operation: suspend () -> Boolean): Boolean {
        val success = try {
            operation()
        } catch (_: IOException) {
            false
        } catch (_: SQLiteException) {
            false
        }
        if (!success) mutableNotice.value = ImportNotice.COLLECTION_FAILED
        return success
    }

    fun dismissNotice() {
        mutableNotice.value = null
    }
}
