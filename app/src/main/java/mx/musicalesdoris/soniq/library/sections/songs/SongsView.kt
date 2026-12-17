package mx.musicalesdoris.soniq.library.sections.songs

import androidx.compose.runtime.Composable
import mx.musicalesdoris.soniq.library.CatalogSnapshot
import mx.musicalesdoris.soniq.library.Song
import mx.musicalesdoris.soniq.library.sections.LibrarySongActions
import mx.musicalesdoris.soniq.themes.LibraryComponent
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.themes.OperationalVariant


@Composable
internal fun SongsView(catalog: CatalogSnapshot, actions: LibrarySongActions, theme: PlayerTheme, onSelect: (Song) -> Unit) {
    theme.OperationalVariant(LibraryComponent.songsView, soniq = { SoniqSongsView(catalog, actions, theme, onSelect) })
}
