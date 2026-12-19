package mx.musicalesdoris.soniq.library.components.song

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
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
import mx.musicalesdoris.soniq.library.components.album.EmbeddedArtworkView
import mx.musicalesdoris.soniq.platform.ui.soniqClickable
import mx.musicalesdoris.soniq.player.soniq.SoniqIcon
import mx.musicalesdoris.soniq.player.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.library.Song
import mx.musicalesdoris.soniq.themes.LibraryComponent
import mx.musicalesdoris.soniq.themes.ComponentVariantID
import mx.musicalesdoris.soniq.themes.PlayerTheme


@Composable
internal fun SongRow(
    song: Song, artworkCandidates: List<String>, selected: Boolean, theme: PlayerTheme,
    onFavorite: () -> Unit, onDelete: () -> Unit, destructiveActionTitle: String = "Quitar de la biblioteca",
    onSelect: () -> Unit
) {
    val actions: @Composable () -> Unit = {
        SongRowActions(song, theme, onFavorite, onDelete, destructiveActionTitle)
    }
    when (theme.variant(LibraryComponent.song)) {
        ComponentVariantID.neon -> NeonSongRow(song, artworkCandidates, selected, theme, onSelect, trailing = actions)
        ComponentVariantID.aurora -> AuroraSongRow(song, artworkCandidates, selected, theme, onSelect, trailing = actions)
        else -> SoniqSongRow(song, artworkCandidates, selected, theme, onFavorite, onDelete, destructiveActionTitle, onSelect)
    }
}

@Composable
internal fun SongRow(
    song: Song, theme: PlayerTheme, onSelect: () -> Unit, interactive: Boolean = true,
    handle: @Composable () -> Unit = {}
) {
    when (theme.variant(LibraryComponent.song)) {
        ComponentVariantID.neon -> NeonSongRow(song, emptyList(), false, theme, onSelect, interactive, handle)
        ComponentVariantID.aurora -> AuroraSongRow(song, emptyList(), false, theme, onSelect, interactive, handle)
        else -> SoniqQueueSongRow(song, theme, onSelect, interactive, handle)
    }
}

@Composable
internal fun ThemedSongRowContent(
    song: Song, artworkCandidates: List<String>, selected: Boolean, theme: PlayerTheme, modifier: Modifier,
    artworkShape: Shape, artworkPlaceholder: Color, interactive: Boolean, onSelect: () -> Unit
) {
    val label = stringResource(if (song.isAvailable) R.string.play_song else R.string.restore_song, song.title)
    val click = if (interactive) Modifier.soniqClickable(role = Role.Button, focusColor = theme.accent,
        onClickLabel = label, onClick = onSelect) else Modifier
    Row(modifier.then(click).semantics { this.selected = selected }, verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(48.dp).clip(artworkShape).background(artworkPlaceholder), contentAlignment = Alignment.Center) {
            EmbeddedArtworkView(artworkCandidates, "Portada de ${song.title}") {
                SoniqIcon(if (selected) SoniqSymbol.Wave else SoniqSymbol.Note, theme.accent, 20.dp)
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(song.title, color = theme.primaryText, fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(song.displayArtistName ?: stringResource(R.string.unknown_artist), color = theme.secondaryText,
                fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (!song.isAvailable) Text(stringResource(R.string.unavailable_song), color = theme.accent, fontSize = 11.sp)
        }
        Text(song.displayDuration, color = theme.secondaryText, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
    }
}
