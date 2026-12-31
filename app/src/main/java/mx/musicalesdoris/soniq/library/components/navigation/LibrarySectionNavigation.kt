package mx.musicalesdoris.soniq.library.components.navigation

import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.Composable
import mx.musicalesdoris.soniq.library.models.LibrarySection
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.themes.PlayerThemeID

@Composable
internal fun LibrarySectionNavigation(
    selection: LibrarySection, theme: PlayerTheme, scrollState: ScrollState, onSelect: (LibrarySection) -> Unit
) {
    when (theme.id) {
        PlayerThemeID.neon -> NeonSectionNavigation(selection, theme, scrollState, onSelect)
        PlayerThemeID.aurora -> AuroraSectionNavigation(selection, theme, scrollState, onSelect)
        PlayerThemeID.soniq -> SoniqSectionNavigation(selection, theme, scrollState, onSelect)
    }
}
