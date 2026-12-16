package mx.musicalesdoris.soniq.platform.storage

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "saf_root")
internal data class SafRoot(val uri: String, val label: String, @PrimaryKey val id: Int = 0)

@Entity(tableName = "saf_tree_entries", indices = [Index("songID")])
internal data class SafTreeEntry(
    @PrimaryKey val documentKey: String,
    val songID: String? = null,
    val fileName: String? = null,
    val modifiedAt: Long? = null,
    val sizeBytes: Long? = null,
    val excluded: Boolean = false
)

@Dao
internal interface SafTreeDao {
    @Query("SELECT * FROM saf_root WHERE id = 0")
    fun observeRoot(): Flow<SafRoot?>

    @Query("SELECT * FROM saf_root WHERE id = 0")
    suspend fun currentRoot(): SafRoot?

    @Upsert
    suspend fun saveRoot(root: SafRoot)

    @Query("DELETE FROM saf_root WHERE id = 0")
    suspend fun detachRoot()

    @Query("SELECT * FROM saf_tree_entries WHERE documentKey = :key")
    suspend fun findEntry(key: String): SafTreeEntry?

    @Upsert
    suspend fun saveEntry(entry: SafTreeEntry)

    @Query("UPDATE saf_tree_entries SET excluded = 1, songID = NULL WHERE songID = :id")
    suspend fun excludeAliasesOf(id: String)
}
