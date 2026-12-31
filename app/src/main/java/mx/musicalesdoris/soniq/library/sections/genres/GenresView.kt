package mx.musicalesdoris.soniq.library.sections.genres

import androidx.compose.runtime.Composable
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.library.sections.LibraryDestinationLayout
import mx.musicalesdoris.soniq.library.sections.LibrarySongActions
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.themes.PlayerThemeID

@Composable
internal fun GenresView(
    genreID: String?, catalog: LibraryQueries, theme: PlayerTheme, actions: LibrarySongActions,
    onOpenGenre: (String) -> Unit, layout: LibraryDestinationLayout
) {
    if (genreID == null) {
        layout(null) {
            if (theme.id == PlayerThemeID.soniq) {
                SoniqGenresView(catalog, theme, actions) { genre -> onOpenGenre(genre.id) }
            } else {
                StandardGenresView(catalog, theme, actions) { genre -> onOpenGenre(genre.id) }
            }
        }
    } else {
        GenreDetailView(genreID, catalog, theme, actions, layout)
    }
}
