package mx.musicalesdoris.soniq.library.components.genre

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.musicalesdoris.soniq.library.models.GenreSummary
import mx.musicalesdoris.soniq.platform.ui.countLabel
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun NeonGenreRow(genre: GenreSummary, theme: PlayerTheme, modifier: Modifier) {
    Row(modifier.heightIn(min = 62.dp).background(theme.surface, RoundedCornerShape(14.dp)).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(genre.name, color = theme.primaryText, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(countLabel(genre.songs.size), color = theme.secondaryText, fontSize = 12.sp)
        }
    }
}
