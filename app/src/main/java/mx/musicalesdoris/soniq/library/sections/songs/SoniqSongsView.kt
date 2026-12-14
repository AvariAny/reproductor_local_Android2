package mx.musicalesdoris.soniq.library.sections.songs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import mx.musicalesdoris.soniq.library.Song
import mx.musicalesdoris.soniq.library.components.song.SoniqSongRow
import mx.musicalesdoris.soniq.library.sections.LibraryEmptySectionView
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
fun SoniqSongsView(
    songs: List<Song>,
    selectedSongID: String?,
    theme: PlayerTheme,
    onSelect: (Song) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        item { SoniqLibraryStatsCard(songs, theme) }
        if (songs.isEmpty()) {
            item { LibraryEmptySectionView(theme) }
        } else {
            items(songs, key = Song::id) { song ->
                SoniqSongRow(song, song.id == selectedSongID, theme) { onSelect(song) }
            }
        }
    }
}
