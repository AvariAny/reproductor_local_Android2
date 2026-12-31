package mx.musicalesdoris.soniq.library.sections.playlists

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.library.components.playlist.SoniqPlaylistArtwork
import mx.musicalesdoris.soniq.library.models.DurationText
import mx.musicalesdoris.soniq.library.models.PlaylistSummary
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.library.sections.*
import mx.musicalesdoris.soniq.library.sections.favorites.SoniqFavoritesActions
import mx.musicalesdoris.soniq.platform.ui.*
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun SoniqPlaylistDetailView(
    summary: PlaylistSummary, catalog: LibraryQueries, theme: PlayerTheme, actions: LibrarySongActions,
    onAddSongs: () -> Unit, onRemoveSong: (Song) -> Unit
) {
    var newestFirst by rememberSaveable { mutableStateOf(true) }
    val playlist = summary.playlist
    val songs = if (newestFirst) summary.songs.asReversed() else summary.songs
    LazyColumn(Modifier.fillMaxSize(), contentPadding = libraryPadding, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        item {
            CollectionHero(playlist.title, collectionInfo(songs) { DurationText.minutes(it) }, theme, playlist.description) {
                SoniqPlaylistArtwork(playlist, Modifier.size(174.dp).shadow(12.dp, RoundedCornerShape(8.dp)))
            }
        }
        item {
            SoniqFavoritesActions(songs.any(Song::isAvailable), theme,
                { actions.play(songs, null, false, playlist.title) }, { actions.play(songs, null, true, playlist.title) })
        }
        item { CollectionHeading("Canciones de la lista", theme) { LibrarySort("Añadidas", newestFirst, theme) { newestFirst = !newestFirst } } }
        if (songs.isEmpty()) item {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                LibraryEmpty("Esta lista está vacía", SoniqSymbol.Queue, theme)
                LibraryPill("Agregar canciones", theme, primary = true, icon = SoniqSymbol.Plus, onClick = onAddSongs)
            }
        }
        collectionSongs(songs, playlist.title, catalog, theme, actions, "Quitar de la lista", onRemoveSong)
    }
}
