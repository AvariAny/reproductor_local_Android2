package mx.musicalesdoris.soniq.library.components.header

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.platform.ui.LibraryIconButton
import mx.musicalesdoris.soniq.platform.ui.soniqHeaderIconEdge
import mx.musicalesdoris.soniq.player.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun LibraryHeaderMenu(
    label: String, theme: PlayerTheme, menuMinWidth: Dp = Dp.Unspecified,
    content: @Composable ((() -> Unit) -> Unit) -> Unit
) {
    var expanded by remember(label) { mutableStateOf(false) }
    Box {
        LibraryIconButton(SoniqSymbol.Settings, label, theme, edge = soniqHeaderIconEdge, chrome = true) {
            expanded = true
        }
        DropdownMenu(expanded, { expanded = false }, modifier = Modifier.widthIn(min = menuMinWidth),
            containerColor = Color(0xFFF5FAFF), shape = RoundedCornerShape(15.dp)) {
            content { action ->
                expanded = false
                action()
            }
        }
    }
}
