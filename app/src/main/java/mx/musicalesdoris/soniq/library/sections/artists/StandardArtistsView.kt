package mx.musicalesdoris.soniq.library.sections.artists

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.library.components.artist.ArtistRow
import mx.musicalesdoris.soniq.library.models.ArtistSummary
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.library.sections.*
import mx.musicalesdoris.soniq.platform.ui.LibraryEmpty
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun StandardArtistsView(
    catalog: LibraryQueries, theme: PlayerTheme, onOpen: (ArtistSummary) -> Unit
) {
    var newestFirst by rememberSaveable { mutableStateOf(true) }
    val entries = remember(catalog.artists, newestFirst) {
        catalog.artists.sortedBy { entry -> entry.songs.maxOf(Song::importedAt).let { if (newestFirst) -it else it } }
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = standardLibraryPadding,
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { StandardLibraryHeading("Tus artistas", theme) { StandardSort(newestFirst) { newestFirst = !newestFirst } } }
        if (entries.isEmpty()) item { LibraryEmpty("Aún no hay artistas", SoniqSymbol.Wave, theme) }
        items(entries, key = { it.id }) { entry ->
            ArtistRow(entry, theme) { onOpen(entry) }
        }
    }
}
