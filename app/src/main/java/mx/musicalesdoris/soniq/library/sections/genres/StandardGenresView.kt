package mx.musicalesdoris.soniq.library.sections.genres

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.library.components.genre.GenreRow
import mx.musicalesdoris.soniq.library.models.GenreSummary
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.library.sections.*
import mx.musicalesdoris.soniq.platform.ui.LibraryEmpty
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun StandardGenresView(
    catalog: LibraryQueries, theme: PlayerTheme, actions: LibrarySongActions, onOpen: (GenreSummary) -> Unit
) {
    var newestFirst by rememberSaveable { mutableStateOf(true) }
    val entries = remember(catalog.genres, newestFirst) {
        catalog.genres.sortedBy { entry -> entry.songs.maxOf(Song::importedAt).let { if (newestFirst) -it else it } }
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = standardLibraryPadding,
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { StandardLibraryHeading("Tus géneros", theme) { StandardSort(newestFirst) { newestFirst = !newestFirst } } }
        if (entries.isEmpty()) item { LibraryEmpty("Aún no hay géneros", SoniqSymbol.Grid, theme) }
        items(entries, key = { it.id }) { entry ->
            val songs = remember(entry.songs) { entry.songs.sortedByDescending(Song::importedAt) }
            GenreRow(entry, theme, { onOpen(entry) },
                { actions.play(songs, null, false, entry.name) },
                { actions.play(songs, null, true, entry.name) })
        }
    }
}
