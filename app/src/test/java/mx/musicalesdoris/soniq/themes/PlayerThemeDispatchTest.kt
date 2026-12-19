package mx.musicalesdoris.soniq.themes

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerThemeDispatchTest {
    @Test
    fun activePresetsConfigureEveryLibraryAndPlayerComponent() {
        assertEquals(PlayerThemeID.entries.toSet(), PlayerTheme.all.map(PlayerTheme::id).toSet())
        assertTrue(PlayerTheme.all.all(PlayerTheme::isOperational))
        for (theme in PlayerTheme.all) {
            assertEquals(LibraryComponent.entries.toSet(), theme.componentDefaults.keys)
            assertTrue(LibraryComponent.entries.all { theme.variant(it).name == theme.id.name })
        }
    }

    @Test
    fun segmentedNavigationCanBeConfiguredWithoutAddingATheme() {
        val configured = PlayerTheme.soniq.copy(
            componentDefaults = mapOf(LibraryComponent.navigation to ComponentVariantID.segmented)
        )
        assertEquals(ComponentVariantID.segmented, configured.variant(LibraryComponent.navigation))
        assertEquals(ComponentVariantID.soniq, configured.variant(LibraryComponent.song))
        assertEquals(PlayerThemeID.soniq, configured.id)
    }
}
