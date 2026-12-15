package mx.musicalesdoris.soniq.platform.storage

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [SongEntity::class], version = 3)
abstract class SoniqDatabase : RoomDatabase() {
    abstract fun catalogDao(): CatalogDao

    companion object {
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE songs ADD COLUMN contentSha256 TEXT")
                db.execSQL("UPDATE songs SET metadataScanned = 0")
            }
        }

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE songs ADD COLUMN albumTitle TEXT")
                db.execSQL("ALTER TABLE songs ADD COLUMN genreName TEXT")
                db.execSQL("ALTER TABLE songs ADD COLUMN trackNumber INTEGER")
                db.execSQL("ALTER TABLE songs ADD COLUMN sourceFolderKey TEXT")
                db.execSQL("ALTER TABLE songs ADD COLUMN sourceFolderLabel TEXT")
                db.execSQL("ALTER TABLE songs ADD COLUMN artworkFileName TEXT")
                db.execSQL("ALTER TABLE songs ADD COLUMN isAvailable INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE songs ADD COLUMN metadataScanned INTEGER NOT NULL DEFAULT 0")
            }
        }
    }
}
