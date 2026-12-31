package mx.musicalesdoris.soniq.library.components.playlist

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.library.models.DurationText
import mx.musicalesdoris.soniq.library.models.PlaylistSummary
import mx.musicalesdoris.soniq.platform.ui.*
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun SoniqPlaylistRow(summary: PlaylistSummary, theme: PlayerTheme, modifier: Modifier = Modifier) {
    Row(modifier.heightIn(min = 70.dp).padding(start = 8.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        SoniqPlaylistArtwork(summary.playlist, Modifier.size(58.dp))
        LibraryRowLabels(summary.playlist.title, collectionInfo(summary.songs) { DurationText.minutes(it) }, theme, Modifier.weight(1f))
    }
}
