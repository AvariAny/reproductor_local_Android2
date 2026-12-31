package mx.musicalesdoris.soniq.library.sections.favorites

import androidx.compose.runtime.Composable
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.library.sections.LibrarySongActions
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.themes.PlayerThemeID

@Composable
internal fun FavoritesView(catalog: LibraryQueries, theme: PlayerTheme, actions: LibrarySongActions) {
    if (theme.id == PlayerThemeID.soniq) {
        SoniqFavoritesView(catalog, theme, actions)
    } else {
        StandardFavoritesView(catalog, theme, actions)
    }
}
