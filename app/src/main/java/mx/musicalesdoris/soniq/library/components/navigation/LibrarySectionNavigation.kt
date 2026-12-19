package mx.musicalesdoris.soniq.library.components.navigation

import androidx.compose.runtime.Composable
import androidx.compose.foundation.ScrollState
import mx.musicalesdoris.soniq.library.LibrarySection
import mx.musicalesdoris.soniq.themes.ComponentVariantID
import mx.musicalesdoris.soniq.themes.LibraryComponent
import mx.musicalesdoris.soniq.themes.PlayerTheme


@Composable
internal fun LibrarySectionNavigation(
    selection: LibrarySection, theme: PlayerTheme, scrollState: ScrollState, onSelect: (LibrarySection) -> Unit
) {
    when (theme.variant(LibraryComponent.navigation)) {
        ComponentVariantID.neon -> NeonSectionNavigation(selection, theme, scrollState, onSelect)
        ComponentVariantID.aurora -> AuroraSectionNavigation(selection, theme, scrollState, onSelect)
        ComponentVariantID.segmented -> SegmentedSectionNavigation(selection, theme, scrollState, onSelect)
        ComponentVariantID.soniq -> SoniqSectionNavigation(selection, theme, scrollState, onSelect)
    }
}
