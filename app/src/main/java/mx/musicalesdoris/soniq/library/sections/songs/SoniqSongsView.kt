package mx.musicalesdoris.soniq.library.sections.songs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.res.stringResource
import mx.musicalesdoris.soniq.R
import mx.musicalesdoris.soniq.library.CatalogSnapshot
import mx.musicalesdoris.soniq.library.Song
import mx.musicalesdoris.soniq.library.components.song.SoniqSongRow
import mx.musicalesdoris.soniq.library.sections.LibraryEmptySectionView
import mx.musicalesdoris.soniq.library.sections.LibrarySongActions
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun SoniqSongsView(
    catalog: CatalogSnapshot,
    actions: LibrarySongActions,
    theme: PlayerTheme,
    onSelect: (Song) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by rememberSaveable { mutableStateOf("") }
    val songs = remember(catalog, query) { catalog.search(query) }
    LazyColumn(
        modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        item { SoniqLibraryStatsCard(catalog) }
        item { SoniqSongSearchField(query, { query = it }) }
        if (songs.isEmpty()) {
            item {
                if (query.isBlank()) LibraryEmptySectionView(theme)
                else Text(stringResource(R.string.no_search_results), color = theme.secondaryText)
            }
        } else {
            item { SoniqCollectionHeading(songs.size, query.isNotBlank(), theme) }
            items(songs, key = Song::id) { song ->
                SoniqSongRow(song, catalog.artworkCandidates(song), song.id == actions.selectedSongID, theme,
                    onFavorite = { actions.favorite(song) }, onDelete = { actions.delete(song) }) { onSelect(song) }
            }
        }
    }
}
