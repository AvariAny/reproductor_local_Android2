package mx.musicalesdoris.soniq.platform.storage

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [SongEntity::class, PlaylistEntity::class, PlaylistSongEntity::class], version = 4)
abstract class SoniqDatabase : RoomDatabase() {
    abstract fun catalogDao(): CatalogDao
    abstract fun playlistDao(): PlaylistDao

    companion object {
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE songs ADD COLUMN favoritedAt INTEGER")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS playlists (id TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL," +
                        " descriptionText TEXT, coverFileName TEXT, createdAt INTEGER NOT NULL, updatedAt INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS playlist_songs (playlistID TEXT NOT NULL, songID TEXT NOT NULL," +
                        " position INTEGER NOT NULL, PRIMARY KEY(playlistID, songID)," +
                        " FOREIGN KEY(playlistID) REFERENCES playlists(id) ON UPDATE NO ACTION ON DELETE CASCADE," +
                        " FOREIGN KEY(songID) REFERENCES songs(id) ON UPDATE NO ACTION ON DELETE CASCADE)"
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_playlist_songs_songID ON playlist_songs(songID)")
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_playlist_songs_playlistID_position" +
                        " ON playlist_songs(playlistID, position)"
                )
            }
        }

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
