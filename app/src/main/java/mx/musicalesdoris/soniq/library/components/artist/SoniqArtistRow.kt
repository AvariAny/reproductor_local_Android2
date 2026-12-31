package mx.musicalesdoris.soniq.library.components.artist

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.library.models.ArtistSummary
import mx.musicalesdoris.soniq.platform.ui.*
import mx.musicalesdoris.soniq.player.views.soniq.SoniqIcon
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun SoniqArtistRow(artist: ArtistSummary, theme: PlayerTheme, onOpen: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 72.dp)
        .soniqClickable(role = Role.Button, focusColor = theme.accent, onClick = onOpen).padding(horizontal = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        ArtistAvatar(artist, theme, Modifier.size(58.dp))
        LibraryRowLabels(artist.name, countLabel(artist.albums.size, "álbum", "álbumes"), theme, Modifier.weight(1f))
        SoniqIcon(SoniqSymbol.Right, theme.accent, 15.dp)
    }
}
