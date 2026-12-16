package mx.musicalesdoris.soniq.platform.storage

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Upsert

/** A MediaStore access route for a song in the shared catalog. */
@Entity(tableName = "media_entries", indices = [Index("songID"), Index("volume"), Index(value = ["device", "inode"])])
internal data class MediaCatalogEntry(
    @PrimaryKey val uri: String,
    val volume: String,
    val version: String,
    val stamp: String,
    val songID: String?,
    val device: Long?,
    val inode: Long?,
    val digest: String?,
    val present: Boolean = true,
    val excluded: Boolean = false
)

@Dao
internal interface MediaCatalogDao {
    @Query("SELECT * FROM media_entries WHERE volume = :volume")
    suspend fun entries(volume: String): List<MediaCatalogEntry>

    @Query("SELECT DISTINCT volume FROM media_entries WHERE present = 1 AND volume != ''")
    suspend fun attachedVolumes(): List<String>

    @Query("SELECT * FROM media_entries WHERE uri = :uri")
    suspend fun find(uri: String): MediaCatalogEntry?

    @Query("SELECT * FROM media_entries WHERE device = :device AND inode = :inode")
    suspend fun byFile(device: Long, inode: Long): List<MediaCatalogEntry>

    @Query("SELECT * FROM media_entries WHERE songID = :id AND present = 1")
    suspend fun bySong(id: String): List<MediaCatalogEntry>

    @Upsert
    suspend fun store(entry: MediaCatalogEntry)

    @Query("UPDATE media_entries SET excluded = 1, songID = NULL WHERE songID = :id")
    suspend fun excludeSong(id: String)

    @Query("UPDATE media_entries SET present = 0 WHERE uri = :uri")
    suspend fun markMissing(uri: String)
}
