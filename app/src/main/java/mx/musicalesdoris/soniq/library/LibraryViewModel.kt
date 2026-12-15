package mx.musicalesdoris.soniq.library

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LibraryViewModel(private val library: SongLibrary) : ViewModel() {
    enum class ImportNotice { DUPLICATE, FAILED, RECOVERED, RECOVERY_FAILED, REFRESH_FAILED }

    val catalog = library.songs.map(::CatalogSnapshot).flowOn(Dispatchers.Default)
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

    fun dismissNotice() {
        mutableNotice.value = null
    }
}
