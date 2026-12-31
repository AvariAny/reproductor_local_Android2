package mx.musicalesdoris.soniq.library.components.artist

import androidx.compose.runtime.Composable
import mx.musicalesdoris.soniq.library.models.ArtistSummary
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.themes.PlayerThemeID

@Composable
internal fun ArtistRow(artist: ArtistSummary, theme: PlayerTheme, onOpen: () -> Unit) {
    when (theme.id) {
        PlayerThemeID.neon -> NeonArtistRow(artist, theme, onOpen)
        PlayerThemeID.aurora -> AuroraArtistRow(artist, theme, onOpen)
        else -> SoniqArtistRow(artist, theme, onOpen)
    }
}
