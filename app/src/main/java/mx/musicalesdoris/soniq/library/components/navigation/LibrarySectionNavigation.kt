package mx.musicalesdoris.soniq.library.components.navigation

import androidx.compose.runtime.Composable
import androidx.compose.foundation.ScrollState
import mx.musicalesdoris.soniq.library.LibrarySection
import mx.musicalesdoris.soniq.themes.LibraryComponent
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.themes.OperationalVariant


@Composable
internal fun LibrarySectionNavigation(
    selection: LibrarySection, theme: PlayerTheme, scrollState: ScrollState, onSelect: (LibrarySection) -> Unit
) {
    theme.OperationalVariant(LibraryComponent.navigation, soniq = {
        SoniqSectionNavigation(selection, theme, scrollState, onSelect)
    })
}
