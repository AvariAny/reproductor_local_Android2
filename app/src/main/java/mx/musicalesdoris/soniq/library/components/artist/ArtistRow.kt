package mx.musicalesdoris.soniq.library.components.artist

import androidx.compose.runtime.Composable
import mx.musicalesdoris.soniq.library.ArtistSummary
import mx.musicalesdoris.soniq.themes.LibraryComponent
import mx.musicalesdoris.soniq.themes.ComponentVariantID
import mx.musicalesdoris.soniq.themes.PlayerTheme


@Composable
internal fun ArtistRow(artist: ArtistSummary, theme: PlayerTheme, onOpen: () -> Unit) {
    when (theme.variant(LibraryComponent.artist)) {
        ComponentVariantID.neon -> NeonArtistRow(artist, theme, onOpen)
        ComponentVariantID.aurora -> AuroraArtistRow(artist, theme, onOpen)
        else -> SoniqArtistRow(artist, theme, onOpen)
    }
}
