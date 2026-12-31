package mx.musicalesdoris.soniq.library.sections.artists

import androidx.compose.runtime.Composable
import mx.musicalesdoris.soniq.library.models.AlbumSummary
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.library.sections.LibraryDestinationLayout
import mx.musicalesdoris.soniq.library.sections.LibrarySongActions
import mx.musicalesdoris.soniq.library.sections.MissingCollection
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.themes.PlayerThemeID

@Composable
internal fun ArtistDetailView(
    id: String, catalog: LibraryQueries, theme: PlayerTheme, actions: LibrarySongActions,
    onOpenAlbum: (AlbumSummary) -> Unit, layout: LibraryDestinationLayout
) {
    val artist = catalog.artists.firstOrNull { it.id == id }
    if (artist == null) {
        layout(null) { MissingCollection(theme) }
        return
    }
    layout(actions.collectionHeader(artist.name, artist.songs)) {
        if (theme.id == PlayerThemeID.soniq) {
            SoniqArtistDetailView(artist, theme, actions, onOpenAlbum)
        } else {
            StandardArtistDetailView(artist, catalog, theme, actions, onOpenAlbum)
        }
    }
}
