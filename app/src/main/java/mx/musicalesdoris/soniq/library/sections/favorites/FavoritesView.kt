package mx.musicalesdoris.soniq.library.sections.favorites

import androidx.compose.runtime.Composable
import mx.musicalesdoris.soniq.library.CatalogSnapshot
import mx.musicalesdoris.soniq.library.sections.LibrarySongActions
import mx.musicalesdoris.soniq.themes.LibraryComponent
import mx.musicalesdoris.soniq.themes.ComponentVariantID
import mx.musicalesdoris.soniq.themes.PlayerTheme


@Composable
internal fun FavoritesView(catalog: CatalogSnapshot, theme: PlayerTheme, actions: LibrarySongActions) {
    if (theme.variant(LibraryComponent.favoritesView) == ComponentVariantID.soniq) {
        SoniqFavoritesView(catalog, theme, actions)
    } else {
        StandardFavoritesView(catalog, theme, actions)
    }
}
