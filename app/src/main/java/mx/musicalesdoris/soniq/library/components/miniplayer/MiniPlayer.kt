package mx.musicalesdoris.soniq.library.components.miniplayer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.musicalesdoris.soniq.library.CatalogSnapshot
import mx.musicalesdoris.soniq.platform.ui.PlayerDragMotion
import mx.musicalesdoris.soniq.player.PlayerViewModel
import mx.musicalesdoris.soniq.themes.LibraryComponent
import mx.musicalesdoris.soniq.themes.ComponentVariantID
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun MiniPlayer(
    catalog: CatalogSnapshot, player: PlayerViewModel, theme: PlayerTheme, onOpenPlayer: () -> Unit,
    expansion: PlayerDragMotion, onExpansionComplete: (Float, Float) -> Unit
) {
    val playback by player.playback.collectAsStateWithLifecycle()
    val selectedID = playback.selectedSongID
    val song = remember(catalog, selectedID) { catalog.songs.firstOrNull { it.id == selectedID } }
    when (theme.variant(LibraryComponent.miniPlayer)) {
        ComponentVariantID.soniq, ComponentVariantID.segmented -> SoniqMiniPlayer(
            song, playback, theme, player::togglePlayback, player::nextSong, onOpenPlayer, expansion, onExpansionComplete
        )
        ComponentVariantID.neon -> NeonMiniPlayer(song, playback, theme, player::togglePlayback, onOpenPlayer)
        ComponentVariantID.aurora -> AuroraMiniPlayer(song, playback, theme, player::togglePlayback, onOpenPlayer)
    }
}
