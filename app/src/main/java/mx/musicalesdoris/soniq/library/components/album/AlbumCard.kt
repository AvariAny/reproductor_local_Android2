package mx.musicalesdoris.soniq.library.components.album

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import mx.musicalesdoris.soniq.library.AlbumSummary
import mx.musicalesdoris.soniq.themes.LibraryComponent
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.themes.OperationalVariant


@Composable
internal fun AlbumCard(album: AlbumSummary, theme: PlayerTheme, modifier: Modifier = Modifier, onOpen: () -> Unit) {
    theme.OperationalVariant(LibraryComponent.album, soniq = { SoniqAlbumCard(album, theme, modifier, onOpen) })
}
