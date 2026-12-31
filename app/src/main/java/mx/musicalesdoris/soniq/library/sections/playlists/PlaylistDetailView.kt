package mx.musicalesdoris.soniq.library.sections.playlists

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.library.models.PlaylistSummary
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.library.sections.LibrarySongActions
import mx.musicalesdoris.soniq.platform.ui.*
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.themes.PlayerThemeID

@Composable
internal fun PlaylistDetailView(
    summary: PlaylistSummary, catalog: LibraryQueries, library: LibraryViewModel, actions: LibrarySongActions,
    theme: PlayerTheme, showingSongPicker: Boolean, onShowSongs: () -> Unit, onDismissSongs: () -> Unit
) {
    val playlist = summary.playlist
    val removeSong: (Song) -> Unit = { library.removeSong(playlist.id, it.id) }
    if (theme.id == PlayerThemeID.soniq) {
        SoniqPlaylistDetailView(summary, catalog, theme, actions, onShowSongs, removeSong)
    } else {
        StandardPlaylistDetailView(summary, catalog, theme, actions, onShowSongs, removeSong)
    }
    if (showingSongPicker) {
        Dialog(onDismissRequest = onDismissSongs) {
            Column(Modifier.fillMaxWidth().heightIn(max = 560.dp).clip(RoundedCornerShape(22.dp)).background(if (theme.id == PlayerThemeID.soniq) theme.topGlow else theme.background)
                .padding(16.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    LibraryTitle("Agregar canciones", theme, Modifier.weight(1f))
                    LibraryPill("Listo", theme, onClick = onDismissSongs)
                }
                if (catalog.songs.isEmpty()) LibraryEmpty("Sin canciones", SoniqSymbol.Wave, theme)
                LazyColumn(Modifier.weight(1f, fill = false)) {
                    items(catalog.songs, key = Song::id) { song ->
                        val alreadyAdded = song.id in playlist.songIDs
                        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            .soniqClickable(enabled = !alreadyAdded, role = Role.Button, focusColor = theme.accent,
                                onClick = { library.addSongs(playlist.id, listOf(song.id)) })
                            .padding(horizontal = 5.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(song.title, Modifier.weight(1f), color = theme.primaryText, fontSize = 15.sp)
                            if (alreadyAdded) LibraryCaption("Añadida ✓", theme)
                        }
                    }
                }
            }
        }
    }
}
