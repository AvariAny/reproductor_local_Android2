package mx.musicalesdoris.soniq.library.components.album

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import mx.musicalesdoris.soniq.library.models.AlbumSummary
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.themes.PlayerThemeID

@Composable
internal fun AlbumCard(album: AlbumSummary, theme: PlayerTheme, modifier: Modifier = Modifier, onOpen: () -> Unit) {
    when (theme.id) {
        PlayerThemeID.neon -> NeonAlbumCard(album, theme, modifier, onOpen)
        PlayerThemeID.aurora -> AuroraAlbumCard(album, theme, modifier, onOpen)
        else -> SoniqAlbumCard(album, theme, modifier, onOpen)
    }
}
