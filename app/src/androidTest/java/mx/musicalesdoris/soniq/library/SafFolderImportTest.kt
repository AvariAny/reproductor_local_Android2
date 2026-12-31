package mx.musicalesdoris.soniq.library

import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.library.services.FileAccessService
import mx.musicalesdoris.soniq.platform.AppContainer
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Uses only the generated SONIQ-51 directory selected in native DocumentsUI. */
@RunWith(AndroidJUnit4::class)
class SafFolderImportTest {
    @Test fun incrementalCancellationRebootExclusionAndDetach() = runBlocking<Unit> {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val phase = InstrumentationRegistry.getArguments().getString("soniqTreePhase")
        assumeTrue("Requires the SONIQ-51 fixture in the isolated emulator", phase in setOf("before", "record", "after", "detach"))
        val context = instrumentation.targetContext
        val app = AppContainer.from(context)
        val documentAccess = FileAccessService(context)
        val root = requireNotNull(app.folders.root.first())
        assertEquals("SONIQ-51", root.label)
        val uri = Uri.parse(root.uri)
        assertTrue(documentAccess.hasReadAccess(uri))
        val marker = context.cacheDir.resolve("soniq-51-root-fixture")
        fun List<Song>.fixture() = filter { it.uri.toString().startsWith("$uri/document/") }

        val entries = app.library.snapshot().fixture()
        assertTrue(entries.size >= 4)
        val sameNames = entries.filter { it.fileName == "Igual.mp3" }
        assertEquals(2, sameNames.size)
        assertEquals(setOf("B", "Profundo"), sameNames.map { it.sourceFolder?.label }.toSet())
        assertEquals(2, sameNames.map(Song::title).distinct().size)
        if (phase == "before") {
            // The harness stages one additional audio file at the root before running this phase.
            val job = launch {
                val running = coroutineContext[kotlinx.coroutines.Job]!!
                app.folders.scan { progress -> if (progress.added == 1) running.cancel() }
                error("The first new item must cancel the scan")
            }
            job.join()
            assertTrue(job.isCancelled)
            val updated = app.library.snapshot().fixture()
            assertEquals(entries.size + 1, updated.size)
            val firstRescan = app.folders.scan {}
            assertEquals(0, firstRescan.added)
            assertEquals(updated.size, firstRescan.existing)
            assertEquals(1, firstRescan.rejected)
            marker.writeText(updated.map(Song::id).sorted().joinToString("\n"))
        } else if (phase == "record") {
            app.library.refreshCatalog(forceMetadata = false)
            val available = app.library.snapshot().fixture()
            assertTrue(available.size >= 4)
            assertTrue(available.all { documentAccess.canOpen(it.uri) })
            marker.writeText(available.map(Song::id).sorted().joinToString("\n"))
        } else {
            assertEquals(marker.readLines(), entries.map(Song::id).sorted())
            assertTrue(entries.all { documentAccess.canOpen(it.uri) })
            if (phase == "detach") {
                val removed = sameNames.single { it.sourceFolder?.label == "B" }
                assertTrue(app.library.delete(removed))
                assertTrue(documentAccess.canOpen(removed.uri))
                val rescan = app.folders.scan {}
                assertEquals(1, rescan.excluded)
                assertEquals(0, rescan.added)
                assertTrue(app.folders.detach())
                assertNull(app.folders.root.first())
                assertTrue(documentAccess.hasReadAccess(uri))
                val remaining = app.library.snapshot().fixture()
                assertEquals(entries.map(Song::id).toSet() - removed.id, remaining.map(Song::id).toSet())
                assertTrue(remaining.all { documentAccess.canOpen(it.uri) })
                assertTrue(documentAccess.canOpen(removed.uri))
            }
        }
        println("IM-01/02/05 fase $phase, raíz $uri, UUID de prueba: ${entries.map(Song::id)}")
    }

    @Test fun measuresSyntheticSafCatalog() = runBlocking<Unit> {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val expected = InstrumentationRegistry.getArguments().getString("soniqTreeScale")?.toIntOrNull()
        assumeTrue("Requires the isolated SONIQ-51-Escala directory", expected in setOf(100, 1_000))
        val app = AppContainer.from(instrumentation.targetContext)
        val root = requireNotNull(app.folders.root.first())
        assertEquals("SONIQ-51-Escala", root.label)
        val pssBefore = android.os.Debug.getPss()
        val start = android.os.SystemClock.elapsedRealtime()
        val result = app.folders.scan {}
        val importMs = android.os.SystemClock.elapsedRealtime() - start
        val pssAfter = android.os.Debug.getPss()
        val afterImport = android.os.SystemClock.elapsedRealtime()
        val repeated = app.folders.scan {}
        val rescanMs = android.os.SystemClock.elapsedRealtime() - afterImport
        assertEquals(expected, result.added + result.existing)
        assertEquals(0, result.directoryErrors + result.rejected + result.excluded)
        assertEquals(0, repeated.added)
        assertEquals(expected, repeated.existing)
        println("PF-01 preliminar: $expected pistas, ${result.added} nuevas, importación ${importMs} ms, " +
            "reescaneo ${rescanMs} ms, PSS antes ${pssBefore} KiB, después ${pssAfter} KiB")
    }
}
