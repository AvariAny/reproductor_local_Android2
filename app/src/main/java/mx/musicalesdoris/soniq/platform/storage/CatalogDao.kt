package mx.musicalesdoris.soniq.platform.storage

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CatalogDao {
    @Query("SELECT * FROM songs ORDER BY importedAt, rowid")
    fun observeSongs(): Flow<List<SongEntity>>

    @Query("SELECT * FROM songs ORDER BY importedAt, rowid")
    suspend fun snapshot(): List<SongEntity>

    @Query("SELECT * FROM songs WHERE documentKey = :documentKey LIMIT 1")
    suspend fun findDocument(documentKey: String): SongEntity?

    @Query("SELECT * FROM songs WHERE fileName = :fileName AND sizeBytes IS :sizeBytes")
    suspend fun findAliasCandidates(fileName: String, sizeBytes: Long?): List<SongEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(song: SongEntity): Long

    @Query("UPDATE songs SET documentUri = :uri WHERE id = :songID")
    suspend fun updateDocumentUri(songID: String, uri: String)
}
