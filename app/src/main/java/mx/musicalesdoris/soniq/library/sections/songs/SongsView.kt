package mx.musicalesdoris.soniq.library.sections.songs

import androidx.compose.runtime.Composable
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.library.sections.LibrarySongActions
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.themes.PlayerThemeID

@Composable
internal fun SongsView(catalog: LibraryQueries, actions: LibrarySongActions, theme: PlayerTheme, onSelect: (Song) -> Unit) {
    if (theme.id == PlayerThemeID.soniq) {
        SoniqSongsView(catalog, actions, theme, onSelect)
    } else {
        StandardSongsView(catalog, actions, theme, onSelect)
    }
}
