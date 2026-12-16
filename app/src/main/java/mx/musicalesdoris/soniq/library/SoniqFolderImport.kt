package mx.musicalesdoris.soniq.library

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.R

@Composable
internal fun rememberFolderPicker(library: LibraryViewModel): () -> Unit {
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) library.scanFolder(uri)
    }
    return { picker.launch(null) }
}

@Composable
internal fun SoniqFolderImport(state: FolderImportState, cancel: () -> Unit, dismiss: () -> Unit) {
    val title = when {
        state.running -> R.string.folder_scan_running
        state.cancelled -> R.string.folder_scan_cancelled
        state.progress.rootUnavailable -> R.string.folder_scan_unavailable
        state.failed -> R.string.folder_scan_failed
        else -> R.string.folder_scan_complete
    }
    Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 4.dp)) {
        Text(stringResource(title), style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        if (state.running) LinearProgressIndicator(Modifier.fillMaxWidth().padding(vertical = 4.dp))
        if (!state.progress.rootUnavailable && !state.failed) {
            val progress = state.progress
            Text(stringResource(R.string.folder_scan_summary, progress.added, progress.existing,
                progress.excluded, progress.rejected, progress.directoryErrors), style = MaterialTheme.typography.bodySmall)
        }
        TextButton(onClick = if (state.running) cancel else dismiss) {
            Text(stringResource(if (state.running) R.string.folder_scan_cancel else R.string.folder_scan_close))
        }
    }
}

