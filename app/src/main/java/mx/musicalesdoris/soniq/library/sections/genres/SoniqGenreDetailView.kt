package mx.musicalesdoris.soniq.library.sections.genres

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.platform.ui.*
import mx.musicalesdoris.soniq.themes.PlayerTheme

import mx.musicalesdoris.soniq.library.sections.*
import mx.musicalesdoris.soniq.library.sections.favorites.SoniqFavoritesActions

@Composable
internal fun SoniqGenreDetailView(entry: GenreSummary, catalog: CatalogSnapshot, theme: PlayerTheme, actions: LibrarySongActions) {
    var newestFirst by rememberSaveable { mutableStateOf(true) }
    val songs = remember(entry, newestFirst) {
        entry.songs.sortedBy { if (newestFirst) -it.importedAt else it.importedAt }
    }
    val title = entry.name
    LazyColumn(Modifier.fillMaxSize(), contentPadding = libraryPadding, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        item { CollectionHero(title, collectionInfo(songs), theme) }
        item {
            SoniqFavoritesActions(songs.any(Song::isAvailable), theme,
                { actions.play(songs, null, false, title) }, { actions.play(songs, null, true, title) })
        }
        item { CollectionHeading("Canciones del género", theme) { LibrarySort("Añadidas", newestFirst, theme) { newestFirst = !newestFirst } } }
        collectionSongs(songs, title, catalog, theme, actions)
    }
}
