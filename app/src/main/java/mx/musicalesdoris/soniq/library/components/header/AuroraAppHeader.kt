package mx.musicalesdoris.soniq.library.components.header

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.musicalesdoris.soniq.platform.ui.LibraryIconButton
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun AuroraAppHeader(title: String, theme: PlayerTheme, onBack: (() -> Unit)?, menu: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        if (onBack != null) LibraryIconButton(SoniqSymbol.Left, "Volver", theme, edge = 42.dp, onClick = onBack)
        Text(title, Modifier.weight(1f), color = theme.primaryText, fontWeight = FontWeight.Bold, fontSize = 22.sp,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        menu()
    }
}
