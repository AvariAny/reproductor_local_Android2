package mx.musicalesdoris.soniq.library

import android.net.Uri
import java.util.Locale

enum class MetadataSource { EMBEDDED, FILE_NAME, FLAC }

data class Song(
    val id: String,
    val uri: Uri,
    val fileName: String,
    val title: String,
    val titleSource: MetadataSource,
    val artistName: String?,
    val artistSource: MetadataSource?,
    val duration: Long?,
    val sizeBytes: Long?,
    val importedAt: Long,
    val albumTitle: String?,
    val genreName: String?,
    val trackNumber: Int?,
    val sourceFolder: FolderSource?,
    val artworkFileName: String?,
    val isAvailable: Boolean,
    val favoritedAt: Long? = null
) {
    val isFavorite: Boolean get() = favoritedAt != null
    internal val displayArtistName: String? get() = artistName?.trim()?.takeIf(String::isNotEmpty)

    val fileFormat: String
        get() = fileName.substringAfterLast('.', "").uppercase(Locale.ROOT).ifBlank { "AUDIO" }

    val displayDuration: String
        get() = duration?.let(::formatPlaybackTime) ?: "—"
}

internal fun formatPlaybackTime(milliseconds: Long): String {
    val seconds = milliseconds.coerceAtLeast(0) / 1000
    return "%d:%02d".format(Locale.getDefault(), seconds / 60, seconds % 60)
}
