package mx.musicalesdoris.soniq.library.components.song

import androidx.compose.runtime.Composable
import mx.musicalesdoris.soniq.library.Song
import mx.musicalesdoris.soniq.themes.LibraryComponent
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.themes.OperationalVariant


@Composable
internal fun SongRow(
    song: Song, artworkCandidates: List<String>, selected: Boolean, theme: PlayerTheme,
    onFavorite: () -> Unit, onDelete: () -> Unit, destructiveActionTitle: String = "Quitar de la biblioteca",
    onSelect: () -> Unit
) {
    theme.OperationalVariant(LibraryComponent.song, soniq = {
        SoniqSongRow(song, artworkCandidates, selected, theme, onFavorite, onDelete, destructiveActionTitle, onSelect)
    })
}

@Composable
internal fun SongRow(
    song: Song, theme: PlayerTheme, onSelect: () -> Unit, interactive: Boolean = true,
    handle: @Composable () -> Unit = {}
) {
    theme.OperationalVariant(LibraryComponent.song, soniq = { SoniqQueueSongRow(song, theme, onSelect, interactive, handle) })
}
