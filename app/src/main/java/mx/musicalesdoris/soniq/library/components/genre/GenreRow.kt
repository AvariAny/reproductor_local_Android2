package mx.musicalesdoris.soniq.library.components.genre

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
internal fun GenreRow(entry: GenreSummary, theme: PlayerTheme, onOpen: () -> Unit, onPlay: () -> Unit, onShuffle: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        val row = Modifier.weight(1f).soniqClickable(role = Role.Button, focusColor = theme.accent, onClick = onOpen)
        when (theme.variant(LibraryComponent.genre)) {
            ComponentVariantID.neon -> NeonGenreRow(entry, theme, row)
            ComponentVariantID.aurora -> AuroraGenreRow(entry, theme, row)
            else -> SoniqGenreRow(entry, theme, row)
        }
        if (entry.songs.any(Song::isAvailable)) {
            LibraryOptions("Opciones de " + entry.name, theme, listOf("Reproducir" to onPlay, "Aleatorio" to onShuffle))
        }
    }
}
