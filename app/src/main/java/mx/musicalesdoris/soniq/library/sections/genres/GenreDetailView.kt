package mx.musicalesdoris.soniq.library.sections.genres

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import mx.musicalesdoris.soniq.library.CatalogSnapshot
import mx.musicalesdoris.soniq.library.sections.LibraryDestinationLayout
import mx.musicalesdoris.soniq.library.sections.LibrarySongActions
import mx.musicalesdoris.soniq.themes.ComponentVariantID
import mx.musicalesdoris.soniq.themes.LibraryComponent
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.library.sections.MissingCollection
import mx.musicalesdoris.soniq.library.sections.rememberCollectionOrder

@Composable
internal fun GenreDetailView(
    id: String, catalog: CatalogSnapshot, theme: PlayerTheme, actions: LibrarySongActions,
    layout: LibraryDestinationLayout
) {
    val genre = catalog.genres.firstOrNull { it.id == id }
    if (genre == null) {
        layout(null) { MissingCollection(theme) }
        return
    }
    var newestFirst by rememberSaveable { mutableStateOf(true) }
    val songs = rememberCollectionOrder(genre.songs, newestFirst)
    layout(actions.collectionHeader(genre.name, songs)) {
        if (theme.variant(LibraryComponent.genreDetail) == ComponentVariantID.soniq) {
            SoniqGenreDetailView(genre, songs, newestFirst, catalog, theme, actions) { newestFirst = !newestFirst }
        } else {
            StandardGenreDetailView(genre, songs, newestFirst, catalog, theme, actions) { newestFirst = !newestFirst }
        }
    }
}
