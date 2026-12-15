package mx.musicalesdoris.soniq.library.sections.artists

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.platform.ui.*
import mx.musicalesdoris.soniq.player.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme

import mx.musicalesdoris.soniq.library.components.artist.SoniqArtistRow

@Composable
internal fun SoniqArtistsView(catalog: CatalogSnapshot, theme: PlayerTheme, onOpen: (ArtistSummary) -> Unit) {
    var newestFirst by rememberSaveable { mutableStateOf(true) }
    val entries = remember(catalog, newestFirst) {
        catalog.artists.sortedBy { it.songs.maxOf(Song::importedAt).let { timestamp -> if (newestFirst) -timestamp else timestamp } }
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = libraryPadding) {
        item() {
            LibrarySectionHeading("Tus artistas", countLabel(entries.size, "artista", "artistas") + " · " + countLabel(catalog.albums.size, "álbum", "álbumes") + " en tu dispositivo",
                newestFirst, theme) { newestFirst = !newestFirst }
        }
        if (entries.isEmpty()) item() { LibraryEmpty("Aún no hay artistas", SoniqSymbol.Wave, theme) }
        items(entries, key = ArtistSummary::id) { entry -> SoniqArtistRow(entry, theme) { onOpen(entry) } }

    }
}
