package mx.musicalesdoris.soniq.platform.storage

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [SongEntity::class], version = 1)
abstract class SoniqDatabase : RoomDatabase() {
    abstract fun catalogDao(): CatalogDao
}
