package mx.musicalesdoris.soniq.library.sections

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.library.components.header.LibraryHeaderOptions
import mx.musicalesdoris.soniq.library.components.song.SongRow
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.platform.ui.*
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol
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
    songs: List<Song>, title: String, catalog: LibraryQueries, theme: PlayerTheme, actions: LibrarySongActions,
    removeTitle: String = "Quitar de la biblioteca", remove: (Song) -> Unit = actions.delete,
    playbackSongs: List<Song> = songs
) {
    items(songs, key = Song::id) { song ->
        SongRow(song, catalog.artworkCandidates(song), song.id == actions.selectedSongID, theme,
            onFavorite = { actions.favorite(song) }, onDelete = { remove(song) }, destructiveActionTitle = removeTitle) {
            actions.select(song, playbackSongs, title)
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

internal val standardLibraryPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 16.dp)

@Composable
internal fun StandardLibraryHeading(title: String, theme: PlayerTheme, action: (@Composable () -> Unit)? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold, color = theme.primaryText)
        action?.invoke()
    }
}

@Composable
internal fun StandardCollectionHeading(
    title: String, subtitle: String, theme: PlayerTheme, artwork: (@Composable () -> Unit)? = null
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        artwork?.invoke()
        Column(Modifier.weight(1f)) {
            Text(title, color = theme.primaryText, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(subtitle, color = theme.secondaryText, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
internal fun StandardSort(newestFirst: Boolean, onToggle: () -> Unit) {
    TextButton(onClick = onToggle) { Text(if (newestFirst) "Más recientes" else "Más antiguas") }
}

@Composable
internal fun StandardPlayActions(songs: List<Song>, title: String, actions: LibrarySongActions) {
    val canPlay = songs.any(Song::isAvailable)
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(enabled = canPlay, onClick = { actions.play(songs, null, false, title) }) { Text("Reproducir") }
        OutlinedButton(enabled = canPlay, onClick = { actions.play(songs, null, true, title) }) { Text("Aleatorio") }
    }
}

@Composable
internal fun StandardSearchField(query: String, onQuery: (String) -> Unit, label: String) {
    val keyboard = LocalSoftwareKeyboardController.current
    val focus = LocalFocusManager.current
    OutlinedTextField(query, onQuery, Modifier.fillMaxWidth(), label = { Text(label) }, singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search), keyboardActions = KeyboardActions(onSearch = {
            focus.clearFocus()
            keyboard?.hide()
        }))
}
