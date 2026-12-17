package mx.musicalesdoris.soniq.library.components.artist

import androidx.compose.runtime.Composable
import mx.musicalesdoris.soniq.library.ArtistSummary
import mx.musicalesdoris.soniq.themes.LibraryComponent
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.themes.OperationalVariant


@Composable
internal fun ArtistRow(artist: ArtistSummary, theme: PlayerTheme, onOpen: () -> Unit) {
    theme.OperationalVariant(LibraryComponent.artist, soniq = { SoniqArtistRow(artist, theme, onOpen) })
}
