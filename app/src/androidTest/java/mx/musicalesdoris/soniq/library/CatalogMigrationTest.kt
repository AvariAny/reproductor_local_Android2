package mx.musicalesdoris.soniq.library

import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.util.UUID
import kotlinx.coroutines.runBlocking
import mx.musicalesdoris.soniq.platform.storage.SoniqDatabase
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CatalogMigrationTest {
    @Test fun migratesExportedStageOneSchemaWithoutChangingIdentityOrTags() = runBlocking {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val name = "s2-migration-${UUID.randomUUID()}.db"
        val path = context.getDatabasePath(name)
        path.parentFile?.mkdirs()
        val schema = instrumentation.context.assets.open(
            "mx.musicalesdoris.soniq.platform.storage.SoniqDatabase/1.json"
        ).bufferedReader().use { JSONObject(it.readText()).getJSONObject("database") }
        val entity = schema.getJSONArray("entities").getJSONObject(0)
        val key = "${'$'}{TABLE_NAME}"
        try {
            SQLiteDatabase.openOrCreateDatabase(path, null).use { db ->
                db.execSQL(entity.getString("createSql").replace(key, "songs"))
                db.execSQL(entity.getJSONArray("indices").getJSONObject(0).getString("createSql").replace(key, "songs"))
                val queries = schema.getJSONArray("setupQueries")
                for (i in 0 until queries.length()) db.execSQL(queries.getString(i))
                db.execSQL("INSERT INTO songs VALUES ('legacy', 'provider/doc', 'content://provider/doc', " +
                    "'Original.mp3', 'Original', 'EMBEDDED', 'Ána', 'EMBEDDED', 1234, 5678, 4242)")
                db.version = 1
            }
            val migrated = Room.databaseBuilder(context, SoniqDatabase::class.java, name)
                .addMigrations(SoniqDatabase.MIGRATION_1_2, SoniqDatabase.MIGRATION_2_3).build()
            try {
                val item = migrated.catalogDao().snapshot().single()
                assertEquals("legacy", item.id)
                assertEquals("provider/doc", item.documentKey)
                assertEquals("content://provider/doc", item.documentUri)
                assertEquals("Ána", item.artistName)
                assertEquals(4242L, item.importedAt)
                assertFalse(item.metadataScanned)
                assertTrue(item.isAvailable)
                assertNull(item.albumTitle)
            } finally { migrated.close() }
        } finally { context.deleteDatabase(name) }
        Unit
    }
}
