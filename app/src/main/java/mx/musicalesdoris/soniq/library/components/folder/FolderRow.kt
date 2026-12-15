package mx.musicalesdoris.soniq.library.components.folder

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.platform.ui.*
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun FolderRow(entry: FolderSummary, theme: PlayerTheme, onOpen: () -> Unit, onPlay: () -> Unit, onShuffle: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        SoniqFolderRow(entry, theme, Modifier.weight(1f)
            .soniqClickable(role = Role.Button, focusColor = theme.accent, onClick = onOpen))
        if (entry.songs.any(Song::isAvailable)) {
            LibraryOptions("Opciones de " + entry.source.label, theme, listOf("Reproducir" to onPlay, "Aleatorio" to onShuffle))
        }
    }
}
