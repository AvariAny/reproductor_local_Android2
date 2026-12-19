package mx.musicalesdoris.soniq.library.components.album

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import mx.musicalesdoris.soniq.library.AlbumSummary
import mx.musicalesdoris.soniq.themes.LibraryComponent
import mx.musicalesdoris.soniq.themes.ComponentVariantID
import mx.musicalesdoris.soniq.themes.PlayerTheme


@Composable
internal fun AlbumCard(album: AlbumSummary, theme: PlayerTheme, modifier: Modifier = Modifier, onOpen: () -> Unit) {
    when (theme.variant(LibraryComponent.album)) {
        ComponentVariantID.neon -> NeonAlbumCard(album, theme, modifier, onOpen)
        ComponentVariantID.aurora -> AuroraAlbumCard(album, theme, modifier, onOpen)
        else -> SoniqAlbumCard(album, theme, modifier, onOpen)
    }
}
