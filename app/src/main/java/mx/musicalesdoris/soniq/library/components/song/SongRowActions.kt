package mx.musicalesdoris.soniq.library.components.song

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import mx.musicalesdoris.soniq.R
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.platform.ui.LibraryOptions
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun SongRowActions(
    song: Song, theme: PlayerTheme, onFavorite: () -> Unit, onDelete: () -> Unit, destructiveActionTitle: String
) {
    val favoriteLabel = stringResource(if (song.isFavorite) R.string.remove_favorite else R.string.add_favorite)
    LibraryOptions("Opciones de ${song.title}", theme, listOf(favoriteLabel to onFavorite, destructiveActionTitle to onDelete))
}
