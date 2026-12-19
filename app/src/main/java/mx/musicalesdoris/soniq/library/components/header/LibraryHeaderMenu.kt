package mx.musicalesdoris.soniq.library.components.header

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import mx.musicalesdoris.soniq.themes.LibraryComponent
import mx.musicalesdoris.soniq.themes.ComponentVariantID
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun LibraryHeaderMenu(
    label: String, theme: PlayerTheme, menuMinWidth: Dp = Dp.Unspecified,
    content: @Composable ((() -> Unit) -> Unit) -> Unit
) {
    var expanded by remember(label) { mutableStateOf(false) }
    Box {
        val soniq = theme.variant(LibraryComponent.settingsMenu) == ComponentVariantID.soniq
        val buttonSurface = if (soniq) Modifier else Modifier.background(theme.surface, CircleShape)
        LibraryIconButton(SoniqSymbol.Settings, label, theme, modifier = buttonSurface,
            edge = if (soniq) soniqHeaderIconEdge else 42.dp, chrome = soniq) {
            expanded = true
        }
        DropdownMenu(expanded, { expanded = false }, modifier = Modifier.widthIn(min = menuMinWidth),
            containerColor = if (soniq) Color(0xFFF5FAFF) else MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(15.dp)) {
            content { action ->
                expanded = false
                action()
            }
        }
    }
}
