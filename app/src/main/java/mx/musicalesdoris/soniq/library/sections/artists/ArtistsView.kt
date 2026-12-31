package mx.musicalesdoris.soniq.library.sections.artists

import androidx.compose.runtime.Composable
import mx.musicalesdoris.soniq.library.models.AlbumSummary
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.library.sections.LibraryDestinationLayout
import mx.musicalesdoris.soniq.library.sections.LibrarySongActions
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.themes.PlayerThemeID

@Composable
internal fun ArtistsView(
    artistID: String?, catalog: LibraryQueries, theme: PlayerTheme, actions: LibrarySongActions,
    onOpenArtist: (String) -> Unit, onOpenAlbum: (AlbumSummary) -> Unit, layout: LibraryDestinationLayout
) {
    if (artistID == null) {
        layout(null) {
            if (theme.id == PlayerThemeID.soniq) {
                SoniqArtistsView(catalog, theme) { artist -> onOpenArtist(artist.id) }
            } else {
                StandardArtistsView(catalog, theme) { artist -> onOpenArtist(artist.id) }
            }
        }
    } else {
        ArtistDetailView(artistID, catalog, theme, actions, onOpenAlbum, layout)
    }
}
