package mx.musicalesdoris.soniq.platform.storage

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import mx.musicalesdoris.soniq.library.services.membershipCandidates

@Dao
abstract class PlaylistDao {
    @Transaction
    @Query("SELECT * FROM playlists ORDER BY createdAt, id")
    abstract fun observePlaylists(): Flow<List<PlaylistRecord>>

    @Query("SELECT DISTINCT coverFileName FROM playlists WHERE coverFileName IS NOT NULL")
    abstract suspend fun coverNames(): List<String>

    @Query("SELECT * FROM playlists WHERE id = :id")
    abstract suspend fun findPlaylist(id: String): PlaylistEntity?

    @Insert
    abstract suspend fun insertPlaylist(playlist: PlaylistEntity)

    @Update
    abstract suspend fun updatePlaylist(playlist: PlaylistEntity): Int

    @Query("DELETE FROM playlists WHERE id = :id")
    abstract suspend fun deletePlaylist(id: String): Int

    @Query("SELECT id FROM songs WHERE id = :id")
    protected abstract suspend fun existingSong(id: String): String?

    @Query("SELECT COALESCE(MAX(position), -1) + 1 FROM playlist_songs WHERE playlistID = :id")
    protected abstract suspend fun nextPosition(id: String): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    protected abstract suspend fun insertMember(member: PlaylistSongEntity): Long

    @Query("DELETE FROM playlist_songs WHERE playlistID = :playlistID AND songID = :songID")
    protected abstract suspend fun deleteMember(playlistID: String, songID: String): Int

    @Query("UPDATE playlists SET updatedAt = :at WHERE id = :id")
    protected abstract suspend fun touch(id: String, at: Long)

    @Query("UPDATE playlists SET updatedAt = :at WHERE id IN (SELECT playlistID FROM playlist_songs WHERE songID = :songID)")
    protected abstract suspend fun touchListsContaining(songID: String, at: Long)

    @Query("DELETE FROM songs WHERE id = :id")
    protected abstract suspend fun deleteSongRow(id: String): Int

    @Transaction
    open suspend fun deleteSong(id: String, at: Long): Boolean {
        touchListsContaining(id, at)
        return deleteSongRow(id) == 1
    }

    @Transaction
    open suspend fun addSongs(playlistID: String, songIDs: List<String>, at: Long): Boolean {
        if (findPlaylist(playlistID) == null) return false
        var position = nextPosition(playlistID)
        var changed = false
        for (songID in membershipCandidates(songIDs)) {
            if (existingSong(songID) != null &&
                insertMember(PlaylistSongEntity(playlistID, songID, position)) != -1L
            ) {
                position++
                changed = true
            }
        }
        if (changed) touch(playlistID, at)
        return changed
    }

    @Transaction
    open suspend fun removeSong(playlistID: String, songID: String, at: Long): Boolean {
        if (deleteMember(playlistID, songID) == 0) return false
        touch(playlistID, at)
        return true
    }
}
