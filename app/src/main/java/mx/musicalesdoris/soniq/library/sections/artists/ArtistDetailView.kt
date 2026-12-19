package mx.musicalesdoris.soniq.library.sections.artists

import androidx.compose.runtime.Composable
import mx.musicalesdoris.soniq.library.CatalogSnapshot
import mx.musicalesdoris.soniq.library.sections.LibraryDestinationLayout
import mx.musicalesdoris.soniq.library.sections.LibrarySongActions
import mx.musicalesdoris.soniq.themes.ComponentVariantID
import mx.musicalesdoris.soniq.themes.LibraryComponent
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.library.AlbumSummary
import mx.musicalesdoris.soniq.library.sections.MissingCollection

@Composable
internal fun ArtistDetailView(
    id: String, catalog: CatalogSnapshot, theme: PlayerTheme, actions: LibrarySongActions,
    onOpenAlbum: (AlbumSummary) -> Unit, layout: LibraryDestinationLayout
) {
    val artist = catalog.artists.firstOrNull { it.id == id }
    if (artist == null) {
        layout(null) { MissingCollection(theme) }
        return
    }
    layout(actions.collectionHeader(artist.name, artist.songs)) {
        if (theme.variant(LibraryComponent.artistDetail) == ComponentVariantID.soniq) {
            SoniqArtistDetailView(artist, catalog, theme, actions, onOpenAlbum)
        } else {
            StandardArtistDetailView(artist, catalog, theme, actions, onOpenAlbum)
        }
    }
}
