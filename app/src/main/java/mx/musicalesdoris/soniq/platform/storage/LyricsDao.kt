package mx.musicalesdoris.soniq.platform.storage

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Entity(
    tableName = "song_lyrics",
    foreignKeys = [ForeignKey(
        entity = SongEntity::class, parentColumns = ["id"], childColumns = ["songID"],
        onDelete = ForeignKey.CASCADE
    )]
)
internal data class SongLyricsEntity(
    @PrimaryKey val songID: String,
    val origin: Int = 0,
    val revision: Long = 0,
    val offsetMs: Int = 0,
    val digest: String? = null,
    val sourceKey: String? = null,
    val sourceName: String? = null,
    val sourceModifiedAt: Long? = null,
    val sourceSize: Long? = null,
    val embeddedScanKey: String? = null,
    val embeddedTimed: Boolean? = null
)

@Entity(
    tableName = "song_lyric_chunks", primaryKeys = ["songID", "part"],
    foreignKeys = [ForeignKey(
        entity = SongLyricsEntity::class, parentColumns = ["songID"], childColumns = ["songID"],
        onDelete = ForeignKey.CASCADE
    )]
)
internal data class SongLyricChunk(val songID: String, val part: Int, val bytes: ByteArray)

@Dao
internal interface LyricsDao {
    @Query("SELECT COALESCE(SUM(length(bytes)), 0) FROM song_lyric_chunks")
    suspend fun storedBytes(): Long

    @Query("SELECT * FROM song_lyrics WHERE songID = :songID")
    fun observe(songID: String): Flow<SongLyricsEntity?>

    @Query("SELECT * FROM song_lyrics WHERE songID = :songID")
    suspend fun find(songID: String): SongLyricsEntity?

    @Query("""
        SELECT songs.id FROM songs LEFT JOIN song_lyrics ON songID = songs.id
        WHERE (origin IS NULL OR origin IN (0, 4))
          AND (embeddedScanKey IS NULL OR embeddedScanKey !=
               COALESCE(contentSha256, documentUri || ':' || COALESCE(sizeBytes, -1)))
    """)
    suspend fun pendingEmbeddedIds(): List<String>

    @Query("SELECT bytes FROM song_lyric_chunks WHERE songID = :songID ORDER BY part")
    suspend fun chunks(songID: String): List<ByteArray>

    @Upsert
    suspend fun save(entity: SongLyricsEntity)

    @Insert
    suspend fun insertChunks(chunks: List<SongLyricChunk>)

    @Query("DELETE FROM song_lyric_chunks WHERE songID = :songID")
    suspend fun clearChunks(songID: String)
}
