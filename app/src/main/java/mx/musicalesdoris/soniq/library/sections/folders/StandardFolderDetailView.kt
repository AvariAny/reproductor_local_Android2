package mx.musicalesdoris.soniq.library.sections.folders

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.library.models.DurationText
import mx.musicalesdoris.soniq.library.models.FolderSummary
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.library.sections.*
import mx.musicalesdoris.soniq.platform.ui.collectionInfo
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun StandardFolderDetailView(
    entry: FolderSummary, songs: List<Song>, newestFirst: Boolean, catalog: LibraryQueries,
    theme: PlayerTheme, actions: LibrarySongActions, onToggleSort: () -> Unit
) {
    val title = entry.source.label
    LazyColumn(Modifier.fillMaxSize(), contentPadding = standardLibraryPadding,
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { StandardCollectionHeading(title, collectionInfo(songs) { DurationText.seconds(it, padded = true) }, theme) }
        item { StandardPlayActions(songs, title, actions) }
        item { StandardLibraryHeading("Canciones de la carpeta", theme) { StandardSort(newestFirst, onToggleSort) } }
        collectionSongs(songs, title, catalog, theme, actions)
    }
}
