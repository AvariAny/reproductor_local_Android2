package mx.musicalesdoris.soniq.library.components.folder

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.library.models.FolderSummary
import mx.musicalesdoris.soniq.platform.ui.*
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun SoniqFolderRow(entry: FolderSummary, theme: PlayerTheme, modifier: Modifier = Modifier) {
    Box(modifier.heightIn(min = 80.dp).padding(start = 4.dp), contentAlignment = Alignment.CenterStart) {
        LibraryRowLabels(entry.source.label, countLabel(entry.songs.size), theme)
    }
}
