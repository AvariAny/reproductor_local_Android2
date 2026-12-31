package mx.musicalesdoris.soniq.library.components.genre

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.musicalesdoris.soniq.library.models.GenreSummary
import mx.musicalesdoris.soniq.platform.ui.countLabel
import mx.musicalesdoris.soniq.player.views.soniq.SoniqIcon
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun AuroraGenreRow(genre: GenreSummary, theme: PlayerTheme, modifier: Modifier) {
    Row(modifier.heightIn(min = 62.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(34.dp).background(theme.surface, CircleShape), contentAlignment = Alignment.Center) {
            SoniqIcon(SoniqSymbol.Wave, theme.accent, 17.dp)
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(genre.name, color = theme.primaryText, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(countLabel(genre.songs.size), color = theme.secondaryText, fontSize = 12.sp)
        }
    }
}
