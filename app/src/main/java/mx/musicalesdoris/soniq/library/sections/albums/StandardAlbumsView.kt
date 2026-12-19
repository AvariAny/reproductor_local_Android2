package mx.musicalesdoris.soniq.library.sections.albums

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.library.sections.*
import mx.musicalesdoris.soniq.platform.ui.LibraryEmpty
import mx.musicalesdoris.soniq.player.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme
import androidx.compose.foundation.lazy.grid.*
import mx.musicalesdoris.soniq.library.components.album.AlbumCard

@Composable
internal fun StandardAlbumsView(catalog: CatalogSnapshot, theme: PlayerTheme, onOpen: (AlbumSummary) -> Unit) {
    var newestFirst by rememberSaveable { mutableStateOf(true) }
    val albums = remember(catalog.albums, newestFirst) {
        catalog.albums.sortedBy { album -> album.songs.maxOf(Song::importedAt).let { if (newestFirst) -it else it } }
    }
    LazyVerticalGrid(GridCells.Adaptive(130.dp), Modifier.fillMaxSize(), contentPadding = standardLibraryPadding,
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            StandardLibraryHeading("Tus álbumes", theme) { StandardSort(newestFirst) { newestFirst = !newestFirst } }
        }
        if (albums.isEmpty()) item(span = { GridItemSpan(maxLineSpan) }) {
            LibraryEmpty("Aún no hay álbumes", SoniqSymbol.Grid, theme)
        }
        items(albums, key = AlbumSummary::id) { album -> AlbumCard(album, theme) { onOpen(album) } }
    }
}
