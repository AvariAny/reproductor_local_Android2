package mx.musicalesdoris.soniq.library.components.miniplayer

import androidx.compose.runtime.Composable
import mx.musicalesdoris.soniq.library.Song
import mx.musicalesdoris.soniq.platform.media.MediaSessionConnection.Playback
import mx.musicalesdoris.soniq.player.PlayerViewModel
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.themes.PlayerThemeID

@Composable
internal fun MiniPlayer(song: Song?, playback: Playback, player: PlayerViewModel, theme: PlayerTheme, onOpenPlayer: () -> Unit, onExpandPlayer: (Float) -> Unit) {
    when (theme.id) {
        PlayerThemeID.soniq -> SoniqMiniPlayer(song, playback, theme, player::togglePlayback, player::nextSong, onOpenPlayer, onExpandPlayer)
        PlayerThemeID.neon -> NeonMiniPlayer(song, playback, theme, player::togglePlayback, onOpenPlayer)
        PlayerThemeID.aurora -> AuroraMiniPlayer(song, playback, theme, player::togglePlayback, onOpenPlayer)
    }
}
