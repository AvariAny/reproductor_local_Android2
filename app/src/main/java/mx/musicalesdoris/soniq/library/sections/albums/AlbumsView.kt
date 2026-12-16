package mx.musicalesdoris.soniq.library.sections.albums

import androidx.compose.runtime.Composable
import mx.musicalesdoris.soniq.library.CatalogSnapshot
import mx.musicalesdoris.soniq.library.sections.LibraryDestinationLayout
import mx.musicalesdoris.soniq.library.sections.LibrarySongActions
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun AlbumsView(
    albumID: String?, catalog: CatalogSnapshot, theme: PlayerTheme, actions: LibrarySongActions,
    onOpenAlbum: (String) -> Unit, layout: LibraryDestinationLayout
) {
    if (albumID == null) {
        layout(null) {
            SoniqAlbumsView(catalog, theme) { album -> onOpenAlbum(album.id) }
        }
    } else {
        AlbumDetailView(albumID, catalog, theme, actions, layout)
    }
}
