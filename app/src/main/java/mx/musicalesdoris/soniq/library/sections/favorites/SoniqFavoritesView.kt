package mx.musicalesdoris.soniq.library.sections.favorites

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.library.models.LibrarySection
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.library.sections.LibrarySongActions
import mx.musicalesdoris.soniq.library.sections.collectionSongs
import mx.musicalesdoris.soniq.platform.ui.*
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun SoniqFavoritesView(catalog: LibraryQueries, theme: PlayerTheme, actions: LibrarySongActions) {
    var newestFirst by rememberSaveable { mutableStateOf(true) }
    val songs = if (newestFirst) catalog.favorites else catalog.favorites.asReversed()
    val title = LibrarySection.FAVORITES.title
    LazyColumn(Modifier.fillMaxSize(), contentPadding = libraryPadding, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        item { SoniqFavoritesHero(songs, theme) }
        item {
            SoniqFavoritesActions(songs.any(Song::isAvailable), theme,
                { actions.play(songs, null, false, title) }, { actions.play(songs, null, true, title) })
        }
        item { SoniqFavoritesHeading(newestFirst, theme) { newestFirst = !newestFirst } }
        if (songs.isEmpty()) item { LibraryEmpty("Aún no tienes favoritos", SoniqSymbol.Heart, theme) }
        collectionSongs(songs, title, catalog, theme, actions)
    }
}
