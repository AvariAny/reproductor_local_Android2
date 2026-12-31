package mx.musicalesdoris.soniq.library.components.folder

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.musicalesdoris.soniq.library.models.FolderSummary
import mx.musicalesdoris.soniq.player.views.soniq.SoniqIcon
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun NeonFolderRow(folder: FolderSummary, theme: PlayerTheme, modifier: Modifier) {
    Row(modifier.heightIn(min = 66.dp).background(theme.surface, RoundedCornerShape(14.dp)).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        SoniqIcon(SoniqSymbol.Folder, theme.accent, 20.dp)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(folder.source.label, color = theme.primaryText, fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(mx.musicalesdoris.soniq.platform.ui.countLabel(folder.songs.size), color = theme.secondaryText,
                fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.MiddleEllipsis)
        }
    }
}
