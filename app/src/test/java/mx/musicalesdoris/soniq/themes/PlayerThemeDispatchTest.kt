package mx.musicalesdoris.soniq.themes

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerThemeDispatchTest {
    @Test
    fun everyPresetIsOperationalWithUniqueStableDispatchID() {
        assertEquals(PlayerThemeID.entries.toSet(), PlayerTheme.all.map(PlayerTheme::id).toSet())
        assertTrue(PlayerTheme.all.all(PlayerTheme::isOperational))
        assertEquals(listOf("neon", "aurora", "soniq"), PlayerTheme.all.map { it.id.id })
    }

    @Test
    fun presentationChangesPreserveTheSingleDispatchKey() {
        for (theme in PlayerTheme.all) {
            val configured = theme.copy(name = "Personalizado")
            assertEquals(theme.id, configured.id)
            assertEquals(theme.id.name, configured.id.id)
        }
    }
}
