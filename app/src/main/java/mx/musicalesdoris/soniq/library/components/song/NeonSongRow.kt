package mx.musicalesdoris.soniq.library.components.song

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun NeonSongRow(
    song: Song, artworkCandidates: List<String>, selected: Boolean, theme: PlayerTheme,
    onSelect: () -> Unit, interactive: Boolean = true, trailing: @Composable () -> Unit
) {
    Row(Modifier.fillMaxWidth().background(theme.surface.copy(alpha = theme.surface.alpha * 0.45f),
        RoundedCornerShape(14.dp)).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ThemedSongRowContent(song, artworkCandidates, selected, theme, Modifier.weight(1f),
            RoundedCornerShape(10.dp), theme.surface, interactive, onSelect)
        trailing()
    }
}
