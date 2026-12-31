package mx.musicalesdoris.soniq.library.sections.folders

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.library.models.DurationText
import mx.musicalesdoris.soniq.library.models.FolderSummary
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.library.sections.*
import mx.musicalesdoris.soniq.library.sections.favorites.SoniqFavoritesActions
import mx.musicalesdoris.soniq.platform.ui.*
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun SoniqFolderDetailView(
    entry: FolderSummary, songs: List<Song>, newestFirst: Boolean, catalog: LibraryQueries,
    theme: PlayerTheme, actions: LibrarySongActions, onToggleSort: () -> Unit
) {
    val title = entry.source.label
    LazyColumn(Modifier.fillMaxSize(), contentPadding = libraryPadding, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        item { CollectionHero(title, collectionInfo(songs) { DurationText.seconds(it, padded = true) }, theme) }
        item {
            SoniqFavoritesActions(songs.any(Song::isAvailable), theme,
                { actions.play(songs, null, false, title) }, { actions.play(songs, null, true, title) })
        }
        item { CollectionHeading("Canciones de la carpeta", theme) { LibrarySort("Añadidas", newestFirst, theme, onToggleSort) } }
        collectionSongs(songs, title, catalog, theme, actions)
    }
}
