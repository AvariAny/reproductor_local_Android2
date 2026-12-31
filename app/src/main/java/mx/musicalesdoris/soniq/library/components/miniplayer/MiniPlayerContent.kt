package mx.musicalesdoris.soniq.library.components.miniplayer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.musicalesdoris.soniq.R
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.platform.ui.SoniqUiTags
import mx.musicalesdoris.soniq.platform.ui.soniqClickable
import mx.musicalesdoris.soniq.player.audio.PlaybackState
import mx.musicalesdoris.soniq.player.views.controlLabel
import mx.musicalesdoris.soniq.player.views.controlSymbol
import mx.musicalesdoris.soniq.player.views.soniq.SoniqChromeButtonStyle
import mx.musicalesdoris.soniq.player.views.soniq.SoniqIcon
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun MiniPlayerContent(song: Song?, playback: PlaybackState, theme: PlayerTheme,
    onTogglePlayback: () -> Unit, onOpenPlayer: () -> Unit) {
    val openPlayer = stringResource(R.string.open_player)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.weight(1f).testTag(SoniqUiTags.OPEN_PLAYER)
            .semantics { contentDescription = openPlayer }.soniqClickable(role = Role.Button, focusColor = theme.accent,
            onClickLabel = openPlayer, onClick = onOpenPlayer), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(Modifier.size(40.dp).background(theme.background, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center) { SoniqIcon(SoniqSymbol.Note, theme.accent, 19.dp) }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(song?.title ?: stringResource(R.string.no_song_selected), color = theme.primaryText, fontSize = 14.sp,
                    fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(song?.displayArtistName ?: stringResource(R.string.unknown_artist), color = theme.secondaryText,
                    fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                LinearProgressIndicator(progress = { playback.progress }, Modifier.fillMaxWidth(), color = theme.accent)
            }
        }
        SoniqChromeButtonStyle(playback.controlSymbol,
            playback.controlLabel,
            theme.primaryText, 40.dp, enabled = song != null,
            colors = listOf(theme.surface, theme.surface), border = theme.border, onClick = onTogglePlayback)
    }
}
