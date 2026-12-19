package mx.musicalesdoris.soniq.library.components.folder

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.platform.ui.*
import mx.musicalesdoris.soniq.themes.LibraryComponent
import mx.musicalesdoris.soniq.themes.ComponentVariantID
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun FolderRow(entry: FolderSummary, theme: PlayerTheme, onOpen: () -> Unit, onPlay: () -> Unit, onShuffle: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        val row = Modifier.weight(1f).soniqClickable(role = Role.Button, focusColor = theme.accent, onClick = onOpen)
        when (theme.variant(LibraryComponent.folder)) {
            ComponentVariantID.neon -> NeonFolderRow(entry, theme, row)
            ComponentVariantID.aurora -> AuroraFolderRow(entry, theme, row)
            else -> SoniqFolderRow(entry, theme, row)
        }
        if (entry.songs.any(Song::isAvailable)) {
            LibraryOptions("Opciones de " + entry.source.label, theme, listOf("Reproducir" to onPlay, "Aleatorio" to onShuffle))
        }
    }
}
