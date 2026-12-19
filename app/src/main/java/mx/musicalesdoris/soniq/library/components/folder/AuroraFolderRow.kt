package mx.musicalesdoris.soniq.library.components.folder

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.musicalesdoris.soniq.player.soniq.SoniqIcon
import mx.musicalesdoris.soniq.player.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme
import androidx.compose.foundation.shape.CircleShape
import mx.musicalesdoris.soniq.library.FolderSummary

@Composable
internal fun AuroraFolderRow(folder: FolderSummary, theme: PlayerTheme, modifier: Modifier) {
    Row(modifier.heightIn(min = 66.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(34.dp).background(theme.surface, CircleShape), contentAlignment = Alignment.Center) {
            SoniqIcon(SoniqSymbol.Folder, theme.accent, 17.dp)
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(folder.source.label, color = theme.primaryText, fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(mx.musicalesdoris.soniq.platform.ui.countLabel(folder.songs.size), color = theme.secondaryText,
                fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.MiddleEllipsis)
        }
    }
}
