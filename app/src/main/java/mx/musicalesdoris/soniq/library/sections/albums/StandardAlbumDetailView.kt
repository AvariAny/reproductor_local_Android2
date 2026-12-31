package mx.musicalesdoris.soniq.library.sections.albums

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.library.components.album.SoniqAlbumArtwork
import mx.musicalesdoris.soniq.library.models.AlbumSummary
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.library.sections.*
import mx.musicalesdoris.soniq.platform.ui.collectionInfo
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun StandardAlbumDetailView(
    album: AlbumSummary, songs: List<Song>, catalog: LibraryQueries, theme: PlayerTheme, actions: LibrarySongActions
) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = standardLibraryPadding,
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            StandardCollectionHeading(album.title, listOfNotNull(album.artist, collectionInfo(songs)).joinToString(" · "), theme) {
                SoniqAlbumArtwork(album, Modifier.size(96.dp))
            }
        }
        item { StandardPlayActions(songs, album.title, actions) }
        item { StandardLibraryHeading("Canciones del álbum", theme) }
        collectionSongs(songs, album.title, catalog, theme, actions)
    }
}
