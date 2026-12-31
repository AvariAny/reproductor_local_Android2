package mx.musicalesdoris.soniq.library.sections.folders

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.library.components.folder.FolderRow
import mx.musicalesdoris.soniq.library.models.FolderSummary
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.library.sections.*
import mx.musicalesdoris.soniq.platform.ui.LibraryEmpty
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun StandardFoldersView(
    catalog: LibraryQueries, theme: PlayerTheme, actions: LibrarySongActions, onOpen: (FolderSummary) -> Unit
) {
    var newestFirst by rememberSaveable { mutableStateOf(true) }
    val entries = remember(catalog.folders, newestFirst) {
        catalog.folders.sortedBy { entry -> entry.songs.maxOf(Song::importedAt).let { if (newestFirst) -it else it } }
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = standardLibraryPadding,
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { StandardLibraryHeading("Tus carpetas", theme) { StandardSort(newestFirst) { newestFirst = !newestFirst } } }
        val unknown = catalog.songs.count { it.sourceFolder == null }
        if (unknown > 0) item { Text("Ubicación sin verificar · $unknown", color = theme.secondaryText) }
        if (entries.isEmpty()) item { LibraryEmpty("Aún no hay carpetas", SoniqSymbol.Folder, theme) }
        items(entries, key = { it.source.key }) { entry ->
            val songs = remember(entry.songs) { entry.songs.sortedByDescending(Song::importedAt) }
            FolderRow(entry, theme, { onOpen(entry) },
                { actions.play(songs, null, false, entry.source.label) },
                { actions.play(songs, null, true, entry.source.label) })
        }
    }
}
