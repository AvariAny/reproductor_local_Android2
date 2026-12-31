package mx.musicalesdoris.soniq.library.sections.playlists

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.library.components.playlist.SoniqPlaylistArtwork
import mx.musicalesdoris.soniq.library.models.PlaylistSummary
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.library.sections.*
import mx.musicalesdoris.soniq.platform.ui.LibraryEmpty
import mx.musicalesdoris.soniq.platform.ui.collectionInfo
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun StandardPlaylistDetailView(
    summary: PlaylistSummary, catalog: LibraryQueries, theme: PlayerTheme, actions: LibrarySongActions,
    onAddSongs: () -> Unit, onRemoveSong: (Song) -> Unit
) {
    var newestFirst by rememberSaveable { mutableStateOf(true) }
    val playlist = summary.playlist
    val songs = if (newestFirst) summary.songs.asReversed() else summary.songs
    LazyColumn(Modifier.fillMaxSize(), contentPadding = standardLibraryPadding,
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            StandardCollectionHeading(playlist.title, collectionInfo(songs), theme) {
                SoniqPlaylistArtwork(playlist, Modifier.size(86.dp))
            }
            if (!playlist.description.isNullOrBlank()) Text(playlist.description, Modifier.padding(top = 8.dp),
                color = theme.secondaryText)
        }
        item {
            StandardPlayActions(songs, playlist.title, actions)
            TextButton(onClick = onAddSongs) { Text("Agregar canciones") }
        }
        item { StandardLibraryHeading("Canciones", theme) { StandardSort(newestFirst) { newestFirst = !newestFirst } } }
        if (songs.isEmpty()) item { LibraryEmpty("Esta lista está vacía", SoniqSymbol.Wave, theme) }
        collectionSongs(songs, playlist.title, catalog, theme, actions, "Quitar de la lista", onRemoveSong)
    }
}
