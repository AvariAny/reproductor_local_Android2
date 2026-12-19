package mx.musicalesdoris.soniq.library.components.header

import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import mx.musicalesdoris.soniq.themes.LibraryComponent
import mx.musicalesdoris.soniq.themes.ComponentVariantID
import mx.musicalesdoris.soniq.themes.PlayerTheme

internal data class LibraryHeaderOptions(
    val label: String, val actions: List<Pair<String, () -> Unit>>
)

@Composable
internal fun AppHeader(
    title: String, theme: PlayerTheme, onBack: (() -> Unit)?, options: LibraryHeaderOptions?,
    settings: @Composable () -> Unit
) {
    val menu: @Composable () -> Unit = {
        if (options == null) {
            settings()
        } else {
            LibraryHeaderMenu(options.label, theme) { select ->
                options.actions.forEach { (label, action) ->
                    DropdownMenuItem(text = { Text(label, color = theme.primaryText) }, onClick = { select(action) })
                }
            }
        }
    }
    when (theme.variant(LibraryComponent.header)) {
        ComponentVariantID.neon -> NeonAppHeader(title, theme, onBack, menu)
        ComponentVariantID.aurora -> AuroraAppHeader(title, theme, onBack, menu)
        else -> SoniqAppHeader(title, theme, onBack, menu)
    }
}
