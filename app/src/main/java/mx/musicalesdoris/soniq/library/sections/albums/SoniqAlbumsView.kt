package mx.musicalesdoris.soniq.library.sections.albums

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.library.components.album.AlbumCard
import mx.musicalesdoris.soniq.library.models.AlbumSummary
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.platform.ui.*
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun SoniqAlbumsView(catalog: LibraryQueries, theme: PlayerTheme, onOpen: (AlbumSummary) -> Unit) {
    var newestFirst by rememberSaveable { mutableStateOf(true) }
    val entries = remember(catalog, newestFirst) {
        catalog.albums.sortedBy { it.songs.maxOf(Song::importedAt).let { timestamp -> if (newestFirst) -timestamp else timestamp } }
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        LazyVerticalGrid(GridCells.Fixed(if (maxWidth >= 290.dp) 2 else 1),
            contentPadding = libraryPadding, horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(21.dp)) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            LibrarySectionHeading("Tus álbumes", countLabel(entries.size, "álbum", "álbumes") + " · En tu dispositivo",
                newestFirst, theme) { newestFirst = !newestFirst }
        }
        if (entries.isEmpty()) item(span = { GridItemSpan(maxLineSpan) }) { LibraryEmpty("Aún no hay álbumes", SoniqSymbol.Grid, theme) }
        items(entries, key = AlbumSummary::id) { entry -> AlbumCard(entry, theme) { onOpen(entry) } }
        }
    }
}
