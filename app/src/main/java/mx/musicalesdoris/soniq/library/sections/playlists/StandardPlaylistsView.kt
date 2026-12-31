package mx.musicalesdoris.soniq.library.sections.playlists

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.library.components.playlist.PlaylistRow
import mx.musicalesdoris.soniq.library.models.Playlist
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.library.sections.*
import mx.musicalesdoris.soniq.platform.ui.LibraryEmpty
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun StandardPlaylistsView(
    catalog: LibraryQueries, theme: PlayerTheme, onOpen: (Playlist) -> Unit, onCreate: () -> Unit,
    onEdit: (Playlist) -> Unit, onDelete: (Playlist) -> Unit
) {
    var newestFirst by rememberSaveable { mutableStateOf(true) }
    val lists = remember(catalog.playlists, newestFirst) {
        catalog.playlists.sortedBy { if (newestFirst) -it.playlist.updatedAt else it.playlist.updatedAt }
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = standardLibraryPadding,
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { StandardLibraryHeading("Tus listas", theme) { TextButton(onClick = onCreate) { Text("Nueva lista") } } }
        item { StandardSort(newestFirst) { newestFirst = !newestFirst } }
        if (lists.isEmpty()) item { LibraryEmpty("Aún no hay listas", SoniqSymbol.Wave, theme) }
        items(lists, key = { it.playlist.id }) { summary ->
            val playlist = summary.playlist
            PlaylistRow(summary, theme, { onOpen(playlist) }, { onEdit(playlist) }, { onDelete(playlist) })
        }
    }
}
