package mx.musicalesdoris.soniq.library.sections.artists

import androidx.compose.runtime.Composable
import mx.musicalesdoris.soniq.library.CatalogSnapshot
import mx.musicalesdoris.soniq.library.sections.LibraryDestinationLayout
import mx.musicalesdoris.soniq.library.sections.LibrarySongActions
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.library.AlbumSummary

@Composable
internal fun ArtistsView(
    artistID: String?, catalog: CatalogSnapshot, theme: PlayerTheme, actions: LibrarySongActions,
    onOpenArtist: (String) -> Unit, onOpenAlbum: (AlbumSummary) -> Unit, layout: LibraryDestinationLayout
) {
    if (artistID == null) {
        layout(null) {
            SoniqArtistsView(catalog, theme) { artist -> onOpenArtist(artist.id) }
        }
    } else {
        ArtistDetailView(artistID, catalog, theme, actions, onOpenAlbum, layout)
    }
}
