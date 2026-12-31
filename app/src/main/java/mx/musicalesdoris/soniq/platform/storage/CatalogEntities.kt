package mx.musicalesdoris.soniq.platform.storage

import android.net.Uri
import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import mx.musicalesdoris.soniq.library.models.FolderSource
import mx.musicalesdoris.soniq.library.models.MetadataSource
import mx.musicalesdoris.soniq.library.models.Playlist
import mx.musicalesdoris.soniq.library.models.Song

@Entity(tableName = "songs", indices = [Index(value = ["documentKey"], unique = true), Index("readGrantUri")])
data class SongEntity(
    @PrimaryKey val id: String,
    val documentKey: String,
    val documentUri: String,
    val fileName: String,
    val title: String,
    val titleSource: String,
    val artistName: String?,
    val artistSource: String?,
    val duration: Long?,
    val sizeBytes: Long?,
    val importedAt: Long,
    val albumTitle: String? = null,
    val genreName: String? = null,
    val trackNumber: Int? = null,
    val sourceFolderKey: String? = null,
    val sourceFolderLabel: String? = null,
    val artworkFileName: String? = null,
    @ColumnInfo(defaultValue = "1") val isAvailable: Boolean = true,
    @ColumnInfo(defaultValue = "0") val metadataScanned: Boolean = false,
    val contentSha256: String? = null,
    val favoritedAt: Long? = null,
    val readGrantUri: String? = null
) {
    val effectiveGrant: String? get() = readGrantUri ?: documentUri.takeUnless { Uri.parse(it).authority == "media" }

    fun toSong() = Song(
        id, Uri.parse(documentUri), fileName, title, MetadataSource.valueOf(titleSource),
        artistName, artistSource?.let(MetadataSource::valueOf), duration, sizeBytes, importedAt,
        albumTitle, genreName, trackNumber,
        if (sourceFolderKey != null && sourceFolderLabel != null) FolderSource(sourceFolderKey, sourceFolderLabel) else null,
        artworkFileName, isAvailable, favoritedAt
    )
}

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey val id: String,
    val title: String,
    val descriptionText: String?,
    val coverFileName: String?,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(
    tableName = "playlist_songs",
    primaryKeys = ["playlistID", "songID"],
    foreignKeys = [
        ForeignKey(entity = PlaylistEntity::class, parentColumns = ["id"], childColumns = ["playlistID"],
            onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = SongEntity::class, parentColumns = ["id"], childColumns = ["songID"],
            onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("songID"), Index(value = ["playlistID", "position"], unique = true)]
)
data class PlaylistSongEntity(val playlistID: String, val songID: String, val position: Long)

data class PlaylistRecord(
    @Embedded val playlist: PlaylistEntity,
    @Relation(parentColumn = "id", entityColumn = "playlistID") val members: List<PlaylistSongEntity>
) {
    fun toPlaylist() = Playlist(playlist.id, playlist.title, playlist.descriptionText, playlist.coverFileName,
        playlist.createdAt, playlist.updatedAt, members.sortedBy(PlaylistSongEntity::position).map(PlaylistSongEntity::songID))
}
