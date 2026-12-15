package mx.musicalesdoris.soniq.library

import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import mx.musicalesdoris.soniq.platform.AppContainer
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

/** A real SAF grant is needed. Run explicitly on the isolated test catalog after importing the fixture. */
@RunWith(AndroidJUnit4::class)
class SafRecoveryTest {
    @Test fun revokeAndCheckSafIdentity() = runBlocking {
        val arguments = InstrumentationRegistry.getArguments()
        val mode = arguments.getString("soniqSafMode")
        assumeTrue("Requires the isolated AVD and imported fixture", mode == "revoke" || mode == "confirm")
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val library = AppContainer.from(context).library
        val title = arguments.getString("soniqSafTitle") ?: "Horizonte FLAC"
        if (mode == "revoke") library.refreshCatalog(forceMetadata = false)
        val original = library.songs.first().single { it.title == title }
        val marker = context.cacheDir.resolve("soniq-stage2-saf-test-id")
        if (mode == "revoke") {
            assertTrue(original.isAvailable)
            context.contentResolver.releasePersistableUriPermission(original.uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            library.refreshCatalog(forceMetadata = false)
            val unavailable = library.songs.first().single { it.id == original.id }
            assertFalse(unavailable.isAvailable)
            assertEquals(original.uri, unavailable.uri)
            assertEquals(original.importedAt, unavailable.importedAt)
            marker.writeText(original.id)
        } else {
            assertTrue(original.isAvailable)
            assertEquals(marker.readText(), original.id)
            arguments.getString("soniqExpectedAuthority")?.let { assertEquals(it, original.uri.authority) }
            assertTrue(context.contentResolver.persistedUriPermissions.any { it.uri == original.uri && it.isReadPermission })
            marker.delete()
        }
        Unit
    }
}
