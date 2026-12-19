package mx.musicalesdoris.soniq.library.sections

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.library.components.header.LibraryHeaderOptions
import mx.musicalesdoris.soniq.library.components.song.SongRow
import mx.musicalesdoris.soniq.platform.ui.*
import mx.musicalesdoris.soniq.player.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme

// Each destination owns its content and supplies actions to the shared library chrome.
internal typealias LibraryDestinationLayout = @Composable (LibraryHeaderOptions?, @Composable () -> Unit) -> Unit

@Composable
internal fun MissingCollection(theme: PlayerTheme) {
    LibraryEmpty("Colección no disponible", SoniqSymbol.Grid, theme)
}

@Composable
internal fun rememberCollectionOrder(songs: List<Song>, newestFirst: Boolean): List<Song> =
    remember(songs, newestFirst) {
        if (newestFirst) songs.sortedByDescending(Song::importedAt) else songs.sortedBy(Song::importedAt)
    }

/** Actions delegated to the existing activity ViewModels. */
internal class LibrarySongActions(
    val selectedSongID: String?,
    val play: (List<Song>, Song?, Boolean, String) -> Unit,
    val recover: (Song) -> Unit,
    val favorite: (Song) -> Unit,
    val delete: (Song) -> Unit
) {
    fun collectionHeader(
        title: String, songs: List<Song>, sort: Pair<String, () -> Unit>? = null
    ): LibraryHeaderOptions? {
        if (songs.none(Song::isAvailable)) return null
        return LibraryHeaderOptions("Opciones de $title", listOf(
            "Reproducir" to { play(songs, null, false, title) },
            "Aleatorio" to { play(songs, null, true, title) }
        ) + listOfNotNull(sort))
    }

    fun select(song: Song, songs: List<Song>, title: String) {
        if (song.isAvailable) play(songs, song, false, title) else recover(song)
    }
}

internal fun LazyListScope.collectionSongs(
    songs: List<Song>, title: String, catalog: CatalogSnapshot, theme: PlayerTheme, actions: LibrarySongActions,
    removeTitle: String = "Quitar de la biblioteca", remove: (Song) -> Unit = actions.delete
) {
    items(songs, key = Song::id) { song ->
        SongRow(song, catalog.artworkCandidates(song), song.id == actions.selectedSongID, theme,
            onFavorite = { actions.favorite(song) }, onDelete = { remove(song) }, destructiveActionTitle = removeTitle) {
            actions.select(song, songs, title)
        }
    }
}

@Composable
internal fun CollectionHero(
    title: String, subtitle: String, theme: PlayerTheme, description: String? = null,
    titleContent: (@Composable () -> Unit)? = null, artwork: (@Composable () -> Unit)? = null
) {
    Column(Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        if (artwork != null) {
            artwork()
            Spacer(Modifier.height(17.dp))
        }
        if (titleContent != null) titleContent()
        else Text(title, fontWeight = FontWeight.Bold, fontSize = 29.sp, lineHeight = 33.sp, color = theme.primaryText,
            textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(5.dp))
        LibraryCaption(subtitle, theme)
        if (!description.isNullOrBlank()) Text(description, Modifier.padding(top = 8.dp), color = theme.secondaryText,
            fontSize = 12.sp, textAlign = TextAlign.Center)
    }
}

@Composable
internal fun CollectionHeading(title: String, theme: PlayerTheme, sort: (@Composable () -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f), color = theme.primaryText, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        sort?.invoke()
    }
}
