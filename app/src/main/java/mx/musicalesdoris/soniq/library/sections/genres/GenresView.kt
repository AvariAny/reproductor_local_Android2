package mx.musicalesdoris.soniq.library.sections.genres

import androidx.compose.runtime.Composable
import mx.musicalesdoris.soniq.library.CatalogSnapshot
import mx.musicalesdoris.soniq.library.sections.LibraryDestinationLayout
import mx.musicalesdoris.soniq.library.sections.LibrarySongActions
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun GenresView(
    genreID: String?, catalog: CatalogSnapshot, theme: PlayerTheme, actions: LibrarySongActions,
    onOpenGenre: (String) -> Unit, layout: LibraryDestinationLayout
) {
    if (genreID == null) {
        layout(null) {
            SoniqGenresView(catalog, theme, actions) { genre -> onOpenGenre(genre.id) }
        }
    } else {
        GenreDetailView(genreID, catalog, theme, actions, layout)
    }
}
