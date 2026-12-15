package mx.musicalesdoris.soniq.library.sections.albums

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.platform.ui.*
import mx.musicalesdoris.soniq.themes.PlayerTheme

import mx.musicalesdoris.soniq.library.components.album.SoniqAlbumArtwork
import mx.musicalesdoris.soniq.library.sections.*
import mx.musicalesdoris.soniq.library.sections.favorites.SoniqFavoritesActions

@Composable
internal fun SoniqAlbumDetailView(album: AlbumSummary, songs: List<Song>, catalog: CatalogSnapshot, theme: PlayerTheme, actions: LibrarySongActions) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = libraryPadding, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        item {
            CollectionHero(album.title, listOfNotNull(album.artist, collectionInfo(songs)).joinToString(" · "), theme) {
                SoniqAlbumArtwork(album, Modifier.size(174.dp).shadow(12.dp, RoundedCornerShape(6.dp)))
            }
        }
        item {
            SoniqFavoritesActions(songs.any(Song::isAvailable), theme,
                { actions.play(songs, null, false, album.title) }, { actions.play(songs, null, true, album.title) })
        }
        item { CollectionHeading("Canciones del álbum", theme) }
        collectionSongs(songs, album.title, catalog, theme, actions)
    }
}
