package mx.musicalesdoris.soniq.library.sections.genres

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.library.sections.*
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.platform.ui.collectionInfo

@Composable
internal fun StandardGenreDetailView(
    entry: GenreSummary, songs: List<Song>, newestFirst: Boolean, catalog: CatalogSnapshot,
    theme: PlayerTheme, actions: LibrarySongActions, onToggleSort: () -> Unit
) {
    val title = entry.name
    LazyColumn(Modifier.fillMaxSize(), contentPadding = standardLibraryPadding,
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { StandardCollectionHeading(title, collectionInfo(songs), theme) }
        item { StandardPlayActions(songs, title, actions) }
        item { StandardLibraryHeading("Canciones del género", theme) { StandardSort(newestFirst, onToggleSort) } }
        collectionSongs(songs, title, catalog, theme, actions)
    }
}
