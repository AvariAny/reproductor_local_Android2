package mx.musicalesdoris.soniq.library.sections.folders

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.library.components.folder.FolderRow
import mx.musicalesdoris.soniq.library.models.FolderSummary
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.library.sections.LibrarySongActions
import mx.musicalesdoris.soniq.platform.ui.*
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun SoniqFoldersView(catalog: LibraryQueries, theme: PlayerTheme, actions: LibrarySongActions, onOpen: (FolderSummary) -> Unit) {
    var newestFirst by rememberSaveable { mutableStateOf(true) }
    val entries = remember(catalog, newestFirst) {
        catalog.folders.sortedBy { it.songs.maxOf(Song::importedAt).let { timestamp -> if (newestFirst) -timestamp else timestamp } }
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = libraryPadding) {
        item {
            LibrarySectionHeading("Tus carpetas", countLabel(entries.size, "carpeta", "carpetas") + " · En tu dispositivo",
                newestFirst, theme) { newestFirst = !newestFirst }
        }
        val unknown = catalog.songs.count { it.sourceFolder == null }
        if (unknown > 0) item {
            LibraryCaption("Ubicación sin verificar · " + countLabel(unknown), theme, Modifier.padding(start = 5.dp, bottom = 8.dp))
        }
        if (entries.isEmpty()) item { LibraryEmpty("Aún no hay carpetas", SoniqSymbol.Folder, theme) }
        items(entries, key = { it.source.key }) { entry ->
            val songs = entry.songs.sortedByDescending(Song::importedAt)
            FolderRow(entry, theme, { onOpen(entry) },
                { actions.play(songs, null, false, entry.source.label) }, { actions.play(songs, null, true, entry.source.label) })
        }
    }
}
