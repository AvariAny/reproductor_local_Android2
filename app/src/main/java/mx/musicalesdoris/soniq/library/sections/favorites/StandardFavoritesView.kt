package mx.musicalesdoris.soniq.library.sections.favorites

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


@Composable
internal fun StandardFavoritesView(catalog: CatalogSnapshot, theme: PlayerTheme, actions: LibrarySongActions) {
    var query by rememberSaveable { mutableStateOf("") }
    var newestFirst by rememberSaveable { mutableStateOf(true) }
    val favorites = if (newestFirst) catalog.favorites else catalog.favorites.asReversed()
    val songs = remember(favorites, query) { favorites.filter { it.title.contains(query.trim(), ignoreCase = true) } }
    val title = LibrarySection.FAVORITES.title
    LazyColumn(Modifier.fillMaxSize(), contentPadding = standardLibraryPadding,
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { StandardLibraryHeading("Tus favoritos", theme) {
            StandardSort(newestFirst) { newestFirst = !newestFirst }
        } }
        item { StandardSearchField(query, { query = it }, "Buscar favoritos") }
        if (songs.isEmpty()) item {
            LibraryEmpty(if (query.isBlank()) "Aún no tienes favoritos" else "No se encontraron canciones",
                SoniqSymbol.Heart, theme)
        } else {
            item { StandardPlayActions(favorites, title, actions) }
            collectionSongs(songs, title, catalog, theme, actions, playbackSongs = favorites)
        }
    }
}
