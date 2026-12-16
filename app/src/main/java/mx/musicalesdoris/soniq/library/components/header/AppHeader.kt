package mx.musicalesdoris.soniq.library.components.header

import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import mx.musicalesdoris.soniq.themes.PlayerTheme

internal data class LibraryHeaderOptions(
    val label: String, val actions: List<Pair<String, () -> Unit>>
)

@Composable
internal fun AppHeader(
    title: String, theme: PlayerTheme, onBack: (() -> Unit)?, options: LibraryHeaderOptions?,
    settings: @Composable () -> Unit
) {
    SoniqAppHeader(title, theme, onBack) {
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
}
