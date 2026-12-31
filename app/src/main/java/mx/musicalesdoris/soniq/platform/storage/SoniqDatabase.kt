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
}
