package mx.musicalesdoris.soniq.library.sections.favorites

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.platform.ui.*
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun SoniqFavoritesActions(canPlay: Boolean, theme: PlayerTheme, onPlay: () -> Unit, onShuffle: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        LibraryPill("Reproducir", theme, Modifier.weight(1f), primary = true, enabled = canPlay, icon = SoniqSymbol.Play, onClick = onPlay)
        LibraryPill("Aleatorio", theme, Modifier.weight(1f), enabled = canPlay, icon = SoniqSymbol.Shuffle, onClick = onShuffle)
    }
}
