package mx.musicalesdoris.soniq.player.soniq

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import mx.musicalesdoris.soniq.platform.ui.SoniqUiTags
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.R
import mx.musicalesdoris.soniq.platform.media.MediaSessionConnection.Playback
import mx.musicalesdoris.soniq.platform.ui.soniqClickable
import mx.musicalesdoris.soniq.player.PlayerViewModel
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun SoniqTransportControls(player: PlayerViewModel, playback: Playback, theme: PlayerTheme) {
    val hasSong = playback.selectedSongID != null
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            SoniqModeButton(SoniqSymbol.Shuffle, stringResource(if (playback.shufflesSongs) R.string.shuffle_off else R.string.shuffle_on),
                playback.shufflesSongs, hasSong, theme, player::toggleShuffle)
        }
        Box(Modifier.weight(1.18f), contentAlignment = Alignment.Center) {
            SoniqChromeButtonStyle(SoniqSymbol.Previous, stringResource(R.string.previous_song), theme.primaryText,
                57.dp, enabled = hasSong, elevation = 5.dp, onClick = player::previousSong)
        }
        Box(Modifier.weight(1.6f), contentAlignment = Alignment.Center) {
            SoniqChromeButtonStyle(
                if (playback.isPlaying) SoniqSymbol.Pause else SoniqSymbol.Play,
                stringResource(if (playback.isPlaying) R.string.pause else R.string.play),
                theme.primaryText, 78.dp, 31.dp, hasSong, 5.dp, onClick = player::togglePlayback
            )
        }
        Box(Modifier.weight(1.18f), contentAlignment = Alignment.Center) {
            SoniqChromeButtonStyle(SoniqSymbol.Next, stringResource(R.string.next_song), theme.primaryText,
                57.dp, enabled = playback.canAdvance, elevation = 5.dp,
                modifier = Modifier.testTag(SoniqUiTags.PLAYER_NEXT), onClick = player::nextSong)
        }
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            SoniqModeButton(
                if (playback.repeatsSong) SoniqSymbol.RepeatOne else SoniqSymbol.Repeat,
                stringResource(if (playback.repeatsSong) R.string.repeat_off else R.string.repeat_on),
                playback.repeatsSong, hasSong, theme, player::toggleRepeat
            )
        }
    }
}

@Composable
private fun SoniqModeButton(
    symbol: SoniqSymbol, description: String, selected: Boolean,
    enabled: Boolean, theme: PlayerTheme, onClick: () -> Unit
) {
    Box(Modifier.size(48.dp).clip(CircleShape).alpha(if (enabled) 1f else 0.5f)
        .soniqClickable(enabled = enabled, role = Role.Button, shape = CircleShape, focusColor = theme.accent,
            onClick = onClick)
        .semantics { contentDescription = description }, contentAlignment = Alignment.Center) {
        val ink: Color = if (selected) theme.accent else theme.primaryText
        SoniqIcon(symbol, ink, 20.dp)
    }
}
