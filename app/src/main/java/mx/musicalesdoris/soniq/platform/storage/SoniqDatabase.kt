package mx.musicalesdoris.soniq.platform.storage

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [SongEntity::class, PlaylistEntity::class, PlaylistSongEntity::class,
        SafRoot::class, SafTreeEntry::class, MediaCatalogEntry::class,
        SongLyricsEntity::class, SongLyricChunk::class],
    version = 8
)
abstract class SoniqDatabase : RoomDatabase() {
    abstract fun catalogDao(): CatalogDao
    abstract fun playlistDao(): PlaylistDao
    internal abstract fun safTreeDao(): SafTreeDao
    internal abstract fun mediaCatalogDao(): MediaCatalogDao
    internal abstract fun lyricsDao(): LyricsDao

    companion object {
        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE song_lyrics ADD COLUMN embeddedScanKey TEXT")
                db.execSQL("ALTER TABLE song_lyrics ADD COLUMN embeddedTimed INTEGER")
            }
        }
        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS song_lyrics (songID TEXT NOT NULL PRIMARY KEY," +
                        " origin INTEGER NOT NULL, revision INTEGER NOT NULL, offsetMs INTEGER NOT NULL," +
                        " digest TEXT, sourceKey TEXT, sourceName TEXT, sourceModifiedAt INTEGER, sourceSize INTEGER," +
                        " FOREIGN KEY(songID) REFERENCES songs(id) ON UPDATE NO ACTION ON DELETE CASCADE)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS song_lyric_chunks (songID TEXT NOT NULL, part INTEGER NOT NULL," +
                        " bytes BLOB NOT NULL, PRIMARY KEY(songID, part)," +
                        " FOREIGN KEY(songID) REFERENCES song_lyrics(songID) ON UPDATE NO ACTION ON DELETE CASCADE)"
                )
            }
        }
        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS media_entries (uri TEXT NOT NULL PRIMARY KEY, volume TEXT NOT NULL," +
                        " version TEXT NOT NULL, stamp TEXT NOT NULL, songID TEXT, device INTEGER, inode INTEGER," +
                        " digest TEXT, present INTEGER NOT NULL, excluded INTEGER NOT NULL)"
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_media_entries_songID ON media_entries(songID)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_media_entries_volume ON media_entries(volume)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_media_entries_device_inode ON media_entries(device, inode)")
            }
        }
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE songs ADD COLUMN readGrantUri TEXT")
                db.execSQL("UPDATE songs SET readGrantUri = documentUri")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_songs_readGrantUri ON songs(readGrantUri)")
                db.execSQL("CREATE TABLE IF NOT EXISTS saf_root (id INTEGER NOT NULL PRIMARY KEY, uri TEXT NOT NULL, label TEXT NOT NULL)")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS saf_tree_entries (documentKey TEXT NOT NULL PRIMARY KEY," +
                        " songID TEXT, fileName TEXT, modifiedAt INTEGER, sizeBytes INTEGER, excluded INTEGER NOT NULL)"
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_saf_tree_entries_songID ON saf_tree_entries(songID)")
            }
        }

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
