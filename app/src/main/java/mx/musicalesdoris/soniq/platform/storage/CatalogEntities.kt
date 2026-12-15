package mx.musicalesdoris.soniq.platform.storage

import android.net.Uri
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import mx.musicalesdoris.soniq.library.FolderSource
import mx.musicalesdoris.soniq.library.MetadataSource
import mx.musicalesdoris.soniq.library.Song

@Entity(tableName = "songs", indices = [Index(value = ["documentKey"], unique = true)])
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
    val contentSha256: String? = null
) {
    fun toSong() = Song(
        id, Uri.parse(documentUri), fileName, title, MetadataSource.valueOf(titleSource),
        artistName, artistSource?.let(MetadataSource::valueOf), duration, sizeBytes, importedAt,
        albumTitle, genreName, trackNumber,
        if (sourceFolderKey != null && sourceFolderLabel != null) FolderSource(sourceFolderKey, sourceFolderLabel) else null,
        artworkFileName, isAvailable
    )
}
