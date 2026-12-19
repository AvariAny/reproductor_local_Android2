package mx.musicalesdoris.soniq.library.sections.songs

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
import mx.musicalesdoris.soniq.themes.LibraryComponent
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.library.components.song.SongRow

@Composable
internal fun StandardSongsView(
    catalog: CatalogSnapshot, actions: LibrarySongActions, theme: PlayerTheme, onSelect: (Song) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    val songs = remember(catalog, query) { catalog.search(query) }
    val rowType = theme.variant(LibraryComponent.song)
    LazyColumn(Modifier.fillMaxSize(), contentPadding = standardLibraryPadding,
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { StandardLibraryHeading("Tus canciones", theme) }
        item { StandardSearchField(query, { query = it }, "Buscar canciones") }
        if (songs.isEmpty()) item {
            if (query.isBlank()) LibraryEmptySectionView(theme)
            else LibraryEmpty("No se encontraron canciones", SoniqSymbol.Search, theme)
        }
        items(songs, key = Song::id, contentType = { rowType }) { song ->
            SongRow(song, catalog.artworkCandidates(song), song.id == actions.selectedSongID, theme,
                onFavorite = { actions.favorite(song) }, onDelete = { actions.delete(song) }) { onSelect(song) }
        }
    }
}
