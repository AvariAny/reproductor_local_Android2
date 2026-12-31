package mx.musicalesdoris.soniq.library.sections.genres

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.library.components.genre.GenreRow
import mx.musicalesdoris.soniq.library.models.GenreSummary
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.library.sections.LibrarySongActions
import mx.musicalesdoris.soniq.platform.ui.*
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun SoniqGenresView(catalog: LibraryQueries, theme: PlayerTheme, actions: LibrarySongActions, onOpen: (GenreSummary) -> Unit) {
    var newestFirst by rememberSaveable { mutableStateOf(true) }
    val entries = remember(catalog, newestFirst) {
        catalog.genres.sortedBy { it.songs.maxOf(Song::importedAt).let { timestamp -> if (newestFirst) -timestamp else timestamp } }
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = libraryPadding) {
        item {
            LibrarySectionHeading("Tus géneros", countLabel(entries.size, "género", "géneros") + " · En tu dispositivo",
                newestFirst, theme) { newestFirst = !newestFirst }
        }

        if (entries.isEmpty()) item { LibraryEmpty("Aún no hay géneros", SoniqSymbol.Grid, theme) }
        items(entries, key = { it.id }) { entry ->
            val songs = entry.songs.sortedByDescending(Song::importedAt)
            GenreRow(entry, theme, { onOpen(entry) },
                { actions.play(songs, null, false, entry.name) }, { actions.play(songs, null, true, entry.name) })
        }
    }
}
