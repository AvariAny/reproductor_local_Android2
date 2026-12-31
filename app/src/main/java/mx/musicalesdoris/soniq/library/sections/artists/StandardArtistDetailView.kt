package mx.musicalesdoris.soniq.library.sections.artists

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.library.components.album.AlbumCard
import mx.musicalesdoris.soniq.library.components.artist.ArtistAvatar
import mx.musicalesdoris.soniq.library.models.AlbumSummary
import mx.musicalesdoris.soniq.library.models.ArtistSummary
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.library.sections.*
import mx.musicalesdoris.soniq.platform.ui.countLabel
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun StandardArtistDetailView(
    artist: ArtistSummary, catalog: LibraryQueries, theme: PlayerTheme, actions: LibrarySongActions,
    onAlbum: (AlbumSummary) -> Unit
) {
    var newestFirst by rememberSaveable { mutableStateOf(true) }
    val albums = remember(artist.albums, newestFirst) {
        artist.albums.sortedBy { it.songs.maxOf(Song::importedAt).let { time -> if (newestFirst) -time else time } }
    }
    val songs = artist.songs
    LazyColumn(Modifier.fillMaxSize(), contentPadding = standardLibraryPadding,
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            val albumCount = countLabel(albums.size, "álbum", "álbumes")
            StandardCollectionHeading(artist.name, albumCount + " · " + countLabel(songs.size), theme) {
                ArtistAvatar(artist, theme, Modifier.size(86.dp))
            }
        }
        item { StandardPlayActions(songs, artist.name, actions) }
        if (albums.isNotEmpty()) item {
            StandardLibraryHeading("Álbumes del artista", theme) { StandardSort(newestFirst) { newestFirst = !newestFirst } }
        }
        items(albums.chunked(2), key = { "album:" + it.first().id }) { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                pair.forEach { album -> Box(Modifier.weight(1f)) { AlbumCard(album, theme) { onAlbum(album) } } }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        item { StandardLibraryHeading("Canciones", theme) }
        collectionSongs(songs, artist.name, catalog, theme, actions)
    }
}
