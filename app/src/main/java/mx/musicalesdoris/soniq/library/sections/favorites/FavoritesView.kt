package mx.musicalesdoris.soniq.library.sections.favorites

import androidx.compose.runtime.Composable
import mx.musicalesdoris.soniq.library.CatalogSnapshot
import mx.musicalesdoris.soniq.library.sections.LibrarySongActions
import mx.musicalesdoris.soniq.themes.LibraryComponent
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.themes.OperationalVariant


@Composable
internal fun FavoritesView(catalog: CatalogSnapshot, theme: PlayerTheme, actions: LibrarySongActions) {
    theme.OperationalVariant(LibraryComponent.favoritesView, soniq = { SoniqFavoritesView(catalog, theme, actions) })
}
