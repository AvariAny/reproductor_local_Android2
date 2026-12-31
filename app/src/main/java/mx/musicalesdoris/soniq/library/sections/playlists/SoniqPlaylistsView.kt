package mx.musicalesdoris.soniq.library.sections.playlists

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.library.components.playlist.PlaylistRow
import mx.musicalesdoris.soniq.library.models.Playlist
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.platform.ui.*
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun SoniqPlaylistsView(
    catalog: LibraryQueries, theme: PlayerTheme, onOpen: (Playlist) -> Unit, onCreate: () -> Unit,
    onEdit: (Playlist) -> Unit, onDelete: (Playlist) -> Unit
) {
    var newestFirst by rememberSaveable { mutableStateOf(true) }
    val lists = remember(catalog, newestFirst) {
        catalog.playlists.sortedBy { if (newestFirst) -it.playlist.updatedAt else it.playlist.updatedAt }
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = libraryPadding, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                LibraryTitle("Tus listas", theme, Modifier.weight(1f))
                LibraryPill("Nueva lista", theme, primary = true, height = 40.dp, icon = SoniqSymbol.Plus, onClick = onCreate)
            }
        }
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                LibraryCaption("${countLabel(lists.size, "lista", "listas")} · En tu dispositivo", theme, Modifier.weight(1f))
                LibrarySort("Recientes", newestFirst, theme) { newestFirst = !newestFirst }
            }
        }
        if (lists.isEmpty()) item { LibraryEmpty("Aún no hay listas", SoniqSymbol.Queue, theme) }
        items(lists, key = { it.playlist.id }) { summary ->
            val playlist = summary.playlist
            PlaylistRow(summary, theme, { onOpen(playlist) }, { onEdit(playlist) }, { onDelete(playlist) })
        }
    }
}
