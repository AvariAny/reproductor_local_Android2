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
import mx.musicalesdoris.soniq.platform.storage.SoniqPreferences

class LibraryViewModel internal constructor(
    private val library: SongLibrary,
    private val folders: FolderImportCoordinator,
    private val deviceMusic: DeviceMusicDiscovery,
    private val preferences: SoniqPreferences
) : ViewModel() {
    internal val deviceMusicPrompted = preferences.deviceMusicPromptSeen
        .stateIn<Boolean?>(viewModelScope, SharingStarted.Eagerly, null)
    private val mutableDeviceScanning = MutableStateFlow(false)
    internal val deviceScanning = mutableDeviceScanning.asStateFlow()
    private var discoveryJob: Job? = null

    internal fun deviceMusicPromptSeen() {
        viewModelScope.launch { attemptDocument { preferences.markDeviceMusicPromptSeen() } }
    }

    internal fun watchDeviceMusic() {
        discoveryJob?.cancel()
        discoveryJob = viewModelScope.launch {
            try {
                attemptDocument { deviceMusic.watch { mutableDeviceScanning.value = it } }
            } finally {
                mutableDeviceScanning.value = false
            }
        }
    }

    internal fun stopDeviceMusicWatch() {
        discoveryJob?.cancel()
    }

    internal val folderRoot = folders.root.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    private val mutableFolderScan = MutableStateFlow<FolderImportState?>(null)
    internal val folderScan = mutableFolderScan.asStateFlow()
    private var folderJob: Job? = null

    internal fun scanFolder(selection: Uri? = null) {
        if (folderJob?.isActive == true || mutableImporting.value) return
        val initial = FolderImportState(running = true)
        mutableFolderScan.value = initial
        folderJob = viewModelScope.launch {
            try {
                val result = if (selection == null || folders.choose(selection)) {
                    folders.scan { mutableFolderScan.value = initial.copy(progress = it) }
                } else FolderScanProgress(rootUnavailable = true)
                mutableFolderScan.value = FolderImportState(progress = result)
            } catch (error: kotlinx.coroutines.CancellationException) {
                mutableFolderScan.value = FolderImportState(
                    progress = mutableFolderScan.value?.progress ?: FolderScanProgress(), cancelled = true
                )
                throw error
            } catch (_: SQLiteException) {
                mutableFolderScan.value = FolderImportState(failed = true)
            }
        }
    }

    internal fun cancelFolderScan() { folderJob?.cancel() }
    internal fun dismissFolderScan() { mutableFolderScan.value = null }

    internal fun detachFolder() {
        if (folderJob?.isActive == true) return
        folderJob = viewModelScope.launch {
            if (folders.detach()) dismissFolderScan()
            else mutableFolderScan.value = FolderImportState(failed = true)
        }
    }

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
        if (uris.isEmpty() || mutableImporting.value || folderJob?.isActive == true) return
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
        if (refreshJob?.isActive == true || folderJob?.isActive == true) return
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

internal data class FolderImportState(
    val running: Boolean = false,
    val progress: FolderScanProgress = FolderScanProgress(),
    val cancelled: Boolean = false,
    val failed: Boolean = false
)
