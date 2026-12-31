package mx.musicalesdoris.soniq.library.components.miniplayer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.musicalesdoris.soniq.R
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.platform.ui.PlayerDragMotion
import mx.musicalesdoris.soniq.platform.ui.SoniqTwoLineTitle
import mx.musicalesdoris.soniq.platform.ui.SoniqUiTags
import mx.musicalesdoris.soniq.platform.ui.playerVerticalDrag
import mx.musicalesdoris.soniq.platform.ui.soniqClickable
import mx.musicalesdoris.soniq.platform.ui.soniqCompactLargeText
import mx.musicalesdoris.soniq.platform.ui.soniqTitleMarquee
import mx.musicalesdoris.soniq.player.audio.PlaybackState
import mx.musicalesdoris.soniq.player.views.controlLabel
import mx.musicalesdoris.soniq.player.views.controlSymbol
import mx.musicalesdoris.soniq.player.views.playbackTimeString
import mx.musicalesdoris.soniq.player.views.soniq.SoniqChromeButtonStyle
import mx.musicalesdoris.soniq.player.views.soniq.SoniqIcon
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme

private val chromeInk = Color(0xFF304F69)
private val chromeColors = listOf(Color(0xA6FFFFFF), Color(0xFF82BCEB))
private val chromeBorder = Color(0xFF78ABD1)

@Composable
internal fun SoniqMiniPlayer(
    song: Song?, playback: PlaybackState, theme: PlayerTheme,
    onTogglePlayback: () -> Unit, onNext: () -> Unit, onOpenPlayer: () -> Unit,
    expansion: PlayerDragMotion, onExpansionComplete: (Float, Float) -> Unit
) {
    val format = song?.fileFormat ?: stringResource(R.string.generic_audio_format)
    Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)) {
        val shell = RoundedCornerShape(24.dp)
        Row(Modifier.fillMaxWidth().playerVerticalDrag(down = false, motion = expansion, onComplete = onExpansionComplete)
            .shadow(8.dp, shell).clip(shell)
            .background(Brush.verticalGradient(listOf(Color(0xFFCFE8FC), Color(0xFF94C7F2))))
            .border(1.2.dp, theme.border, shell).padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.width(56.dp), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SoniqChromeButtonStyle(
                    playback.controlSymbol,
                    playback.controlLabel, chromeInk, 48.dp, 25.dp,
                    song != null, colors = chromeColors, border = chromeBorder, pressedAlpha = 0.75f, onClick = onTogglePlayback
                )
                Text(format, Modifier.background(Color(0xFF0A2940), RoundedCornerShape(3.dp)).padding(horizontal = 5.dp, vertical = 2.dp),
                    color = theme.secondaryAccent, fontSize = 8.sp, lineHeight = 10.sp, fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace, letterSpacing = 1.sp, maxLines = 1)
            }
            DigitalDisplay(song, playback, Modifier.weight(1f), onOpenPlayer)
            Column(Modifier.width(48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                SoniqChromeButtonStyle(SoniqSymbol.Next, stringResource(R.string.next_song), chromeInk, 42.dp, 19.dp,
                    playback.canAdvance, colors = chromeColors, border = chromeBorder, pressedAlpha = 0.75f, modifier = Modifier.testTag(SoniqUiTags.MINI_NEXT), onClick = onNext)
                SoniqIcon(SoniqSymbol.Note, theme.secondaryText, 12.dp)
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 15.dp).clearAndSetSemantics {},
            horizontalArrangement = Arrangement.SpaceBetween) {
            MiniDecoration(format, theme.secondaryText)
            MiniDecoration("★ ★ ★", theme.accent)
            MiniDecoration("USB ♫", theme.secondaryText)
        }
    }
}

@Composable
private fun DigitalDisplay(song: Song?, playback: PlaybackState, modifier: Modifier, onOpenPlayer: () -> Unit) {
    val shape = RoundedCornerShape(7.dp)
    val muted = Color(0xFF7DA3C2)
    val openLabel = stringResource(R.string.open_player)
    val compactText = soniqCompactLargeText()
    Column(modifier.heightIn(min = 77.dp).clip(shape).background(
        Brush.verticalGradient(listOf(Color(0xFF08172B), Color(0xFF030D1F))))
        .border(0.8.dp, Color(0xFF4F80AB), shape)
        .soniqClickable(role = Role.Button, shape = shape, focusColor = Color(0xFF7DD6FA),
            onClickLabel = openLabel, onClick = onOpenPlayer)
        .semantics {
            testTag = SoniqUiTags.OPEN_PLAYER
            contentDescription = openLabel
        }
        .padding(horizontal = if (compactText) 6.dp else 10.dp, vertical = 7.dp),
        verticalArrangement = if (compactText) Arrangement.spacedBy(2.dp) else Arrangement.SpaceBetween) {
        if (!compactText) Text("DIGITAL AUDIO PLAYER", Modifier.align(Alignment.CenterHorizontally), color = Color(0xFF6B8FB5),
            fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Medium, fontSize = 8.sp, lineHeight = 10.sp,
            letterSpacing = 1.1.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF1F4D82)))
        val title = song?.title ?: stringResource(R.string.no_song_selected)
        val titleStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.SemiBold, fontSize = 11.sp, lineHeight = 13.sp)
        if (compactText) {
            SoniqTwoLineTitle(title, Color(0xFF7DD6FA), titleStyle)
        } else {
            key(title) {
                Text(title, Modifier.soniqTitleMarquee(), color = Color(0xFF7DD6FA), style = titleStyle,
                    maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
            }
        }
        Text(song?.displayArtistName ?: stringResource(R.string.unknown_artist), color = muted,
            fontFamily = FontFamily.Monospace, fontSize = 9.sp, lineHeight = 12.sp,
            maxLines = if (compactText) 2 else 1, overflow = TextOverflow.Ellipsis)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(playbackTimeString(playback.currentTime), Modifier.testTag(SoniqUiTags.MINI_ELAPSED), color = muted, fontFamily = FontFamily.Monospace, fontSize = 8.sp, lineHeight = 10.sp)
            Box(Modifier.weight(1f).height(4.dp).clip(CircleShape).background(Color(0xFF0D3052))) {
                Box(Modifier.fillMaxWidth(playback.progress).height(4.dp).background(Color(0xFF52C9FA)))
            }
            Text(playbackTimeString(playback.duration), color = muted, fontFamily = FontFamily.Monospace, fontSize = 8.sp, lineHeight = 10.sp)
        }
    }
}

@Composable
private fun MiniDecoration(value: String, ink: Color) {
    Text(value, color = ink.copy(alpha = 0.68f), fontFamily = FontFamily.Monospace,
        fontSize = 8.sp, lineHeight = 10.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.sp, maxLines = 1)
}
