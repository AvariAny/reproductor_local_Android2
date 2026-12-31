package mx.musicalesdoris.soniq.library

import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.util.UUID
import kotlinx.coroutines.runBlocking
import mx.musicalesdoris.soniq.library.persistence.LibraryMigration
import mx.musicalesdoris.soniq.library.services.LyricsOrigin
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
                .addMigrations(LibraryMigration.MIGRATION_1_2, LibraryMigration.MIGRATION_2_3, LibraryMigration.MIGRATION_3_4, LibraryMigration.MIGRATION_4_5, LibraryMigration.MIGRATION_5_6, LibraryMigration.MIGRATION_6_7, LibraryMigration.MIGRATION_7_8).build()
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

    @Test fun migratesVersionsTwoThroughSevenWithMetadataGrantsAndRelationships() = runBlocking {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val tableKey = "$"+ "{TABLE_NAME}"
        for (version in 2..7) {
            val name = "s4-migration-$version-${UUID.randomUUID()}.db"
            val path = context.getDatabasePath(name)
            path.parentFile?.mkdirs()
            val schema = instrumentation.context.assets.open(
                "mx.musicalesdoris.soniq.platform.storage.SoniqDatabase/$version.json"
            ).bufferedReader().use { JSONObject(it.readText()).getJSONObject("database") }
            val entity = schema.getJSONArray("entities").getJSONObject(0)
            try {
                SQLiteDatabase.openOrCreateDatabase(path, null).use { db ->
                    db.execSQL(entity.getString("createSql").replace(tableKey, "songs"))
                    val indices = entity.getJSONArray("indices")
                    for (index in 0 until indices.length()) {
                        db.execSQL(indices.getJSONObject(index).getString("createSql").replace(tableKey, "songs"))
                    }
                    val entities = schema.getJSONArray("entities")
                    for (index in 1 until entities.length()) {
                        val other = entities.getJSONObject(index)
                        val table = other.getString("tableName")
                        db.execSQL(other.getString("createSql").replace(tableKey, table))
                        val otherIndices = other.optJSONArray("indices") ?: continue
                        for (i in 0 until otherIndices.length()) {
                            db.execSQL(otherIndices.getJSONObject(i).getString("createSql").replace(tableKey, table))
                        }
                    }
                    val queries = schema.getJSONArray("setupQueries")
                    for (index in 0 until queries.length()) db.execSQL(queries.getString(index))
                    db.execSQL("INSERT INTO songs (id, documentKey, documentUri, fileName, title, titleSource, " +
                        "artistName, artistSource, duration, sizeBytes, importedAt, albumTitle, genreName, trackNumber, " +
                        "sourceFolderKey, sourceFolderLabel, artworkFileName, isAvailable, metadataScanned) " +
                        "VALUES ('stable-uuid', 'documents/primary:Music/song.flac', 'content://documents/legacy', " +
                        "'song.flac', 'Canción', 'EMBEDDED', 'Dúo', 'EMBEDDED', 1999, 12000, 11, " +
                        "'Un álbum', 'Fusión', 2, 'documents/primary:Music', 'Music', 'cover.jpg', 0, 1)")
                    if (version >= 3) db.execSQL("UPDATE songs SET contentSha256 = 'legacy-checksum'")
                    if (version >= 4) {
                        db.execSQL("UPDATE songs SET favoritedAt = 123")
                        db.execSQL("INSERT INTO playlists VALUES ('list', 'Lista', '', NULL, 1, 1)")
                        db.execSQL("INSERT INTO playlist_songs VALUES ('list', 'stable-uuid', 0)")
                    }
                    if (version >= 5) {
                        db.execSQL("UPDATE songs SET readGrantUri = 'content://documents/legacy'")
                        db.execSQL("INSERT INTO saf_root VALUES ('content://documents/tree/folder', 'Original', 0)")
                        db.execSQL("INSERT INTO saf_tree_entries VALUES ('old/excluded', NULL, NULL, NULL, NULL, 1)")
                    }
                    if (version == 7) {
                        db.execSQL("INSERT INTO song_lyrics (songID,origin,revision,offsetMs,digest) VALUES ('stable-uuid',1,2,175,'manual')")
                        db.execSQL("INSERT INTO song_lyric_chunks VALUES ('stable-uuid',0,?)",
                            arrayOf("[00:01]Letra guardada".toByteArray()))
                    }
                    db.version = version
                }
                Room.databaseBuilder(context, SoniqDatabase::class.java, name)
                    .addMigrations(LibraryMigration.MIGRATION_1_2, LibraryMigration.MIGRATION_2_3, LibraryMigration.MIGRATION_3_4, LibraryMigration.MIGRATION_4_5, LibraryMigration.MIGRATION_5_6, LibraryMigration.MIGRATION_6_7, LibraryMigration.MIGRATION_7_8)
                    .build().useDatabase { db ->
                        val item = db.catalogDao().snapshot().single()
                        assertEquals("stable-uuid", item.id)
                        assertEquals("documents/primary:Music/song.flac", item.documentKey)
                        assertEquals("content://documents/legacy", item.documentUri)
                        assertEquals("Dúo", item.artistName)
                        assertEquals("Fusión", item.genreName)
                        assertEquals("Un álbum", item.albumTitle)
                        assertEquals(2, item.trackNumber)
                        assertEquals("Music", item.sourceFolderLabel)
                        assertEquals("cover.jpg", item.artworkFileName)
                        assertEquals(if (version >= 3) "legacy-checksum" else null, item.contentSha256)
                        assertFalse(item.isAvailable)
                        assertEquals(if (version >= 4) 123L else null, item.favoritedAt)
                        assertEquals("content://documents/legacy", item.readGrantUri)
                        assertEquals(if (version >= 5) "Original" else null, db.safTreeDao().currentRoot()?.label)
                        if (version >= 5) assertTrue(requireNotNull(db.safTreeDao().findEntry("old/excluded")).excluded)
                        assertTrue(db.mediaCatalogDao().entries("external_primary").isEmpty())
                        if (version == 7) {
                            val lyrics = checkNotNull(db.lyricsDao().find(item.id))
                            assertEquals(LyricsOrigin.MANUAL.code, lyrics.origin)
                            assertEquals(2L, lyrics.revision)
                            assertEquals(175, lyrics.offsetMs)
                            assertNull(lyrics.embeddedScanKey)
                            assertNull(lyrics.embeddedTimed)
                            assertEquals("Letra guardada", mx.musicalesdoris.soniq.player.lyrics.LRCParser
                                .parse(db.lyricsDao().chunks(item.id).single())?.lines?.single()?.text)
                        } else {
                            assertNull(db.lyricsDao().find(item.id))
                            assertTrue(db.lyricsDao().chunks(item.id).isEmpty())
                        }
                        if (version >= 4) {
                            db.openHelper.readableDatabase.query("SELECT songID FROM playlist_songs").use {
                                assertTrue(it.moveToFirst())
                                assertEquals("stable-uuid", it.getString(0))
                            }
                        }
                        db.openHelper.readableDatabase.query("PRAGMA foreign_key_check").use { assertFalse(it.moveToFirst()) }
                    }
            } finally {
                context.deleteDatabase(name)
            }
        }
    }
}

internal inline fun <T> SoniqDatabase.useDatabase(block: (SoniqDatabase) -> T): T =
    try {
        block(this)
    } finally {
        close()
    }
