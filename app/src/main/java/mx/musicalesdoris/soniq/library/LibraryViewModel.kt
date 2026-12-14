package mx.musicalesdoris.soniq.library

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LibraryViewModel(private val library: SongLibrary) : ViewModel() {
    enum class ImportNotice { DUPLICATE, FAILED }

    val songs = library.songs.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    private val mutableImporting = MutableStateFlow(false)
    val importing = mutableImporting.asStateFlow()
    private val mutableNotice = MutableStateFlow<ImportNotice?>(null)
    val notice = mutableNotice.asStateFlow()

    fun importSongs(uris: List<Uri>, onImported: (Song) -> Unit) {
        if (uris.isEmpty() || mutableImporting.value) return
        mutableImporting.value = true
        mutableNotice.value = null
        viewModelScope.launch {
            try {
                val result = library.importSongs(uris)
                result.added.firstOrNull()?.let(onImported)
                mutableNotice.value = when {
                    result.failed > 0 -> ImportNotice.FAILED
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

    fun dismissNotice() {
        mutableNotice.value = null
    }
}
