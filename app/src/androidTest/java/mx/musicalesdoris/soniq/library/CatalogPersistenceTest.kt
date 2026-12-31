package mx.musicalesdoris.soniq.library

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.util.UUID
import kotlinx.coroutines.runBlocking
import mx.musicalesdoris.soniq.library.models.MetadataSource
import mx.musicalesdoris.soniq.platform.storage.SongEntity
import mx.musicalesdoris.soniq.platform.storage.SoniqDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CatalogPersistenceTest {
    @Test fun sameDocumentKeepsStableIDAndHomonymRemainsDistinctAfterReopen() {
        runBlocking {
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            val dbName = "catalog-test-${UUID.randomUUID()}.db"
            fun openDb(): SoniqDatabase = Room.databaseBuilder(context, SoniqDatabase::class.java, dbName).build()
            val song = SongEntity(
                "first", "provider/one", "content://provider/document/one", "Titular.mp3",
                "Titular", MetadataSource.FILE_NAME.name, null, null, 9000, 400, 10
            )
            try {
                val db = openDb()
                try {
                    val catalog = db.catalogDao()
                    assertNotEquals(-1L, catalog.insert(song))
                    assertEquals(-1L, catalog.insert(song.copy(id = "duplicate")))
                    assertNotEquals(-1L, catalog.insert(song.copy(
                        id = "homonym", documentKey = "provider/two", documentUri = "content://provider/document/two"
                    )))
                } finally {
                    db.close()
                }

                val reopened = openDb()
                try {
                    assertEquals(listOf("first", "homonym"), reopened.catalogDao().snapshot().map { it.id })
                    assertEquals("first", reopened.catalogDao().findDocument("provider/one")?.id)
                } finally {
                    reopened.close()
                }
            } finally {
                context.deleteDatabase(dbName)
            }
        }
    }
}
