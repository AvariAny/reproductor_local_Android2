package mx.musicalesdoris.soniq.library.sections.albums

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.library.sections.LibraryDestinationLayout
import mx.musicalesdoris.soniq.library.sections.LibrarySongActions
import mx.musicalesdoris.soniq.library.sections.MissingCollection
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.themes.PlayerThemeID

@Composable
internal fun AlbumDetailView(
    id: String, catalog: LibraryQueries, theme: PlayerTheme, actions: LibrarySongActions,
    layout: LibraryDestinationLayout
) {
    val album = catalog.albums.firstOrNull { it.id == id }
    if (album == null) {
        layout(null) { MissingCollection(theme) }
        return
    }
    var descending by rememberSaveable { mutableStateOf(false) }
    val songs = if (descending) album.songs.asReversed() else album.songs
    val sort = (if (descending) "Ordenar por pista ascendente" else "Ordenar por pista descendente") to
        { descending = !descending }
    layout(actions.collectionHeader(album.title, songs, sort)) {
        if (theme.id == PlayerThemeID.soniq) {
            SoniqAlbumDetailView(album, songs, catalog, theme, actions)
        } else {
            StandardAlbumDetailView(album, songs, catalog, theme, actions)
        }
    }
}
