package mx.musicalesdoris.soniq.library

import android.content.Intent
import android.net.Uri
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
    @Test fun revokeAndCheckSafIdentity() = runBlocking<Unit> {
        val arguments = InstrumentationRegistry.getArguments()
        val mode = arguments.getString("soniqSafMode")
        assumeTrue("Requires the isolated AVD and imported fixture", mode in setOf("revoke", "confirm", "prepareMove", "confirmMove"))
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val library = AppContainer.from(context).library
        val title = arguments.getString("soniqSafTitle") ?: "Horizonte FLAC"
        val marker = context.cacheDir.resolve("soniq-stage51-saf-test-id")
        if (mode == "revoke" || mode == "prepareMove") {
            library.refreshCatalog(forceMetadata = false)
            val original = library.songs.first().single { it.title == title }
            assertTrue(original.isAvailable)
            if (mode == "prepareMove") {
                val list = requireNotNull(library.createPlaylist("Validación SAF 5.1", "", null))
                assertTrue(library.addSongs(list, listOf(original.id)))
                if (original.favoritedAt == null) assertTrue(library.toggleFavorite(original.id))
                marker.writeText(listOf(original.id, original.uri.toString(), original.importedAt, list,
                    original.favoritedAt == null).joinToString("\n"))
            } else {
                context.contentResolver.releasePersistableUriPermission(original.uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                library.refreshCatalog(forceMetadata = false)
                val unavailable = library.songs.first().single { it.id == original.id }
                assertFalse(unavailable.isAvailable)
                assertEquals(original.uri, unavailable.uri)
                assertEquals(original.importedAt, unavailable.importedAt)
                marker.writeText(original.id)
            }
        } else {
            val data = marker.readLines()
            val recovered = library.songs.first().single { it.title == title }
            assertTrue(recovered.isAvailable)
            assertEquals(data.first(), recovered.id)
            arguments.getString("soniqExpectedAuthority")?.let { assertEquals(it, recovered.uri.authority) }
            val grants = context.contentResolver.persistedUriPermissions.filter { it.isReadPermission }.map { it.uri }
            assertTrue(recovered.uri in grants)
            if (mode == "confirmMove") {
                val old = Uri.parse(data[1])
                assertNotEquals(old, recovered.uri)
                assertFalse(old in grants)
                assertEquals(data[2].toLong(), recovered.importedAt)
                assertNotNull(recovered.favoritedAt)
                val list = library.playlists.first().single { it.id == data[3] }
                assertEquals(listOf(recovered.id), list.songIDs)
                if (data[4].toBoolean()) assertTrue(library.toggleFavorite(recovered.id))
                assertTrue(library.deletePlaylist(list.id))
                println("IM-02/03: $title, UUID ${recovered.id}, URI anterior liberada, favoritos y relaciones preservados")
            }
            marker.delete()
        }
    }
}
