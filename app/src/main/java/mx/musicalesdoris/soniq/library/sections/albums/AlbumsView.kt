package mx.musicalesdoris.soniq.library.sections.albums

import androidx.compose.runtime.Composable
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.library.sections.LibraryDestinationLayout
import mx.musicalesdoris.soniq.library.sections.LibrarySongActions
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.themes.PlayerThemeID

@Composable
internal fun AlbumsView(
    albumID: String?, catalog: LibraryQueries, theme: PlayerTheme, actions: LibrarySongActions,
    onOpenAlbum: (String) -> Unit, layout: LibraryDestinationLayout
) {
    if (albumID == null) {
        layout(null) {
            if (theme.id == PlayerThemeID.soniq) {
                SoniqAlbumsView(catalog, theme) { album -> onOpenAlbum(album.id) }
            } else {
                StandardAlbumsView(catalog, theme) { album -> onOpenAlbum(album.id) }
            }
        }
    } else {
        AlbumDetailView(albumID, catalog, theme, actions, layout)
    }
}
