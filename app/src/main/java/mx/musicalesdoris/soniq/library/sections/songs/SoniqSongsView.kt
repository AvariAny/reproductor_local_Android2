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
import mx.musicalesdoris.soniq.platform.ui.soniqCompactLargeText
import mx.musicalesdoris.soniq.R
import mx.musicalesdoris.soniq.library.CatalogSnapshot
import mx.musicalesdoris.soniq.library.Song
import mx.musicalesdoris.soniq.library.components.song.SongRow
import mx.musicalesdoris.soniq.library.sections.LibraryEmptySectionView
import mx.musicalesdoris.soniq.library.sections.LibrarySongActions
import mx.musicalesdoris.soniq.themes.LibraryComponent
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
    val rowType = theme.variant(LibraryComponent.song)
    val prioritizeSearch = soniqCompactLargeText()
    LazyColumn(
        modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (!prioritizeSearch) item(key = "library-stats") { SoniqLibraryStatsCard(catalog) }
        item(key = "song-search") { SoniqSongSearchField(query, { query = it }) }
        if (prioritizeSearch) item(key = "library-stats") { SoniqLibraryStatsCard(catalog) }
        if (songs.isEmpty()) {
            item {
                if (query.isBlank()) LibraryEmptySectionView(theme)
                else Text(stringResource(R.string.no_search_results), color = theme.secondaryText)
            }
        } else {
            item { SoniqCollectionHeading(songs.size, query.isNotBlank(), theme) }
            items(songs, key = Song::id, contentType = { rowType }) { song ->
                SongRow(song, catalog.artworkCandidates(song), song.id == actions.selectedSongID, theme,
                    onFavorite = { actions.favorite(song) }, onDelete = { actions.delete(song) }) { onSelect(song) }
            }
        }
    }
}
