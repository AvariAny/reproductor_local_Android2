package mx.musicalesdoris.soniq.library.sections.songs

import androidx.compose.runtime.Composable
import mx.musicalesdoris.soniq.library.CatalogSnapshot
import mx.musicalesdoris.soniq.library.Song
import mx.musicalesdoris.soniq.library.sections.LibrarySongActions
import mx.musicalesdoris.soniq.themes.LibraryComponent
import mx.musicalesdoris.soniq.themes.ComponentVariantID
import mx.musicalesdoris.soniq.themes.PlayerTheme


@Composable
internal fun SongsView(catalog: CatalogSnapshot, actions: LibrarySongActions, theme: PlayerTheme, onSelect: (Song) -> Unit) {
    if (theme.variant(LibraryComponent.songsView) == ComponentVariantID.soniq) {
        SoniqSongsView(catalog, actions, theme, onSelect)
    } else {
        StandardSongsView(catalog, actions, theme, onSelect)
    }
}
