package mx.musicalesdoris.soniq.library

import android.database.sqlite.SQLiteException
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import mx.musicalesdoris.soniq.library.models.FolderScanProgress
import mx.musicalesdoris.soniq.library.models.ImportNotice
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.library.services.MusicFolderService
import mx.musicalesdoris.soniq.library.services.attemptDocument
import mx.musicalesdoris.soniq.platform.storage.SoniqPreferences

class LibraryViewModel internal constructor(
    private val library: SongLibrary,
    private val folders: MusicFolderService,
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


    val catalog = combine(library.songs, library.playlists) { songs, playlists ->
        LibraryQueries(songs, playlists, prepareSections = true)
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LibraryQueries(emptyList()))
    private val mutableRefreshing = MutableStateFlow(false)
    val refreshing = mutableRefreshing.asStateFlow()
    private var refreshJob: Job? = null
    private val mutableImporting = MutableStateFlow(false)
    val importing = mutableImporting.asStateFlow()
    private val mutableNotice = MutableStateFlow<ImportNotice?>(null)
    val notice = mutableNotice.asStateFlow()
    private val waiting = ArrayDeque<ImportNotice>()
    internal val sessionSaveFailed = preferences.sessions.saveFailed
    internal val playbackFailures = library.playbackFailures.asStateFlow()
    internal fun acknowledgeFailure(message: String) {
        library.playbackFailures.update { if (it.firstOrNull() == message) it.drop(1) else it }
    }

    private fun enqueue(message: ImportNotice?) {
        if (message == null) return
        if (mutableNotice.value == null) mutableNotice.value = message else waiting.addLast(message)
    }

    fun importSongs(uris: List<Uri>, onImported: (Song) -> Unit, recoverySongID: String? = null) {
        if (uris.isEmpty() || mutableImporting.value || folderJob?.isActive == true) return
        mutableImporting.value = true
        viewModelScope.launch {
            try {
                val result = library.importSongs(uris, recoverySongID)
                result.added.firstOrNull()?.let(onImported)
                enqueue(when {
                    result.failed > 0 -> if (recoverySongID == null) ImportNotice.FAILED else ImportNotice.RECOVERY_FAILED
                    result.recovered > 0 -> ImportNotice.RECOVERED
                    result.added.isEmpty() && result.duplicates > 0 -> ImportNotice.DUPLICATE
                    else -> null
                })
            } catch (_: SQLiteException) {
                enqueue(ImportNotice.FAILED)
            } catch (_: IOException) {
                enqueue(ImportNotice.FAILED)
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
                if (library.refreshCatalog(forceMetadata) > 0) enqueue(ImportNotice.REFRESH_FAILED)
            } catch (_: android.database.sqlite.SQLiteException) {
                enqueue(ImportNotice.REFRESH_FAILED)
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
            val saved = collectionChange(report = false) {
                if (id == null) library.createPlaylist(title, description, cover) != null
                else library.updatePlaylist(id, title, description, cover, removeCover)
            }
            done(saved)
        }
    }

    private fun mutate(operation: suspend () -> Boolean) {
        viewModelScope.launch { collectionChange(operation = operation) }
    }

    private suspend fun collectionChange(report: Boolean = true, operation: suspend () -> Boolean): Boolean {
        val success = try {
            operation()
        } catch (_: IOException) {
            false
        } catch (_: SQLiteException) {
            false
        } catch (_: SecurityException) {
            false
        } catch (_: IllegalStateException) {
            kotlinx.coroutines.currentCoroutineContext().ensureActive()
            false
        }
        if (report && !success) enqueue(ImportNotice.COLLECTION_FAILED)
        return success
    }

    fun dismissNotice() {
        mutableNotice.value = waiting.removeFirstOrNull()
    }
}

internal data class FolderImportState(
    val running: Boolean = false,
    val progress: FolderScanProgress = FolderScanProgress(),
    val cancelled: Boolean = false,
    val failed: Boolean = false
)
