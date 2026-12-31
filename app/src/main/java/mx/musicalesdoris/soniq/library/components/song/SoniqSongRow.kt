package mx.musicalesdoris.soniq.library.components.song

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.musicalesdoris.soniq.R
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.platform.ui.soniqClickable
import mx.musicalesdoris.soniq.player.views.soniq.SoniqIcon
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme

internal val queueRowEndPadding = 5.dp

@Composable
internal fun SoniqSongRow(
    song: Song, artworkCandidates: List<String>, selected: Boolean, theme: PlayerTheme,
    onFavorite: () -> Unit, onDelete: () -> Unit, destructiveActionTitle: String = "Quitar de la biblioteca",
    onSelect: () -> Unit
) {
    val shape = RoundedCornerShape(13.dp)
    Row(Modifier.fillMaxWidth().heightIn(min = 60.dp).clip(shape)
        .then(if (selected) Modifier.background(Brush.verticalGradient(listOf(Color(0xFFF5FAFF), Color(0xFFD6EBFF))))
            .border(1.dp, theme.border, shape) else Modifier)
        .padding(horizontal = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.weight(1f).heightIn(min = 60.dp)
            .soniqClickable(role = Role.Button, shape = shape, focusColor = theme.accent,
                onClickLabel = stringResource(if (song.isAvailable) R.string.play_song else R.string.restore_song, song.title),
                onClick = onSelect)
            .semantics { this.selected = selected }.padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
            SoniqSongArtwork(song, artworkCandidates)
            Column(Modifier.weight(1f)) {
                Text(song.title, color = if (selected) theme.accent else theme.primaryText,
                    fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(song.displayArtistName ?: stringResource(R.string.unknown_artist),
                    color = theme.secondaryText, fontSize = 12.sp, lineHeight = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (!song.isAvailable) Text(stringResource(R.string.unavailable_song), color = theme.accent, fontSize = 11.sp)
            }
            Text(song.displayDuration, color = theme.secondaryText, fontFamily = FontFamily.Monospace, fontSize = 10.sp, lineHeight = 13.sp)
        }
        SongRowActions(song, theme, onFavorite, onDelete, destructiveActionTitle)
    }
}

@Composable
internal fun SoniqQueueSongRow(
    song: Song, theme: PlayerTheme, onSelect: () -> Unit, interactive: Boolean = true,
    handle: @Composable () -> Unit = {}
) {
    val interaction = if (interactive) {
        Modifier.soniqClickable(enabled = song.isAvailable, role = Role.Button, focusColor = theme.accent, onClick = onSelect)
    } else Modifier
    Row(Modifier.fillMaxWidth().heightIn(min = 63.dp).padding(start = 10.dp, end = queueRowEndPadding),
        verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.weight(1f).heightIn(min = 63.dp).then(interaction)
            .padding(vertical = 6.dp, horizontal = 3.dp),
            horizontalArrangement = Arrangement.spacedBy(11.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).background(Color(0xFFDBE8FC), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center) { SoniqIcon(SoniqSymbol.Wave, theme.accent, 20.dp) }
            Column(Modifier.weight(1f)) {
                Text(song.title, color = theme.primaryText, fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp, lineHeight = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(song.displayArtistName ?: stringResource(R.string.unknown_artist), color = theme.secondaryText,
                    fontSize = 12.sp, lineHeight = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Text(song.fileFormat, color = theme.secondaryText, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
        }
        handle()
    }
}
