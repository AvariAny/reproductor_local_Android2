package mx.musicalesdoris.soniq.platform.storage

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CatalogDao {
    @Query("SELECT * FROM songs ORDER BY importedAt, rowid")
    fun observeSongs(): Flow<List<SongEntity>>

    @Query("SELECT DISTINCT artworkFileName FROM songs WHERE artworkFileName IS NOT NULL")
    suspend fun artworkNames(): List<String>

    @Query("SELECT * FROM songs ORDER BY importedAt, rowid")
    suspend fun snapshot(): List<SongEntity>

    @Query("SELECT * FROM songs WHERE documentUri LIKE 'content://media/%'")
    suspend fun mediaBacked(): List<SongEntity>

    @Query("SELECT * FROM songs WHERE id = :id LIMIT 1")
    suspend fun findByID(id: String): SongEntity?

    @Query("SELECT * FROM songs WHERE documentKey = :documentKey LIMIT 1")
    suspend fun findDocument(documentKey: String): SongEntity?

    @Query("SELECT * FROM songs WHERE fileName = :fileName")
    suspend fun findAliasCandidates(fileName: String): List<SongEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM songs WHERE readGrantUri = :uri OR (readGrantUri IS NULL AND documentUri = :uri))")
    suspend fun usesReadGrant(uri: String): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(song: SongEntity): Long

    @Update
    suspend fun update(song: SongEntity): Int

    @Query("UPDATE songs SET favoritedAt = CASE WHEN favoritedAt IS NULL THEN :at ELSE NULL END WHERE id = :id")
    suspend fun toggleFavorite(id: String, at: Long): Int

    @Query("UPDATE songs SET isAvailable = :available WHERE id = :songID AND isAvailable != :available")
    suspend fun updateAvailability(songID: String, available: Boolean)
}
