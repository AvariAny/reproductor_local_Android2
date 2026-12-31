package mx.musicalesdoris.soniq.library.models

data class FolderSource(val key: String, val label: String)

enum class LibrarySection(val title: String) {
    SONGS("Canciones"), FAVORITES("Favoritos"), PLAYLISTS("Listas"), ALBUMS("Álbumes"),
    ARTISTS("Artistas"), GENRES("Géneros"), FOLDERS("Carpetas")
}

data class Playlist(
    val id: String,
    val title: String,
    val description: String?,
    val coverFileName: String?,
    val createdAt: Long,
    val updatedAt: Long,
    val songIDs: List<String>
)
data class PlaylistSummary(val playlist: Playlist, val songs: List<Song>)
data class AlbumSummary(val id: String, val title: String, val artist: String?, val songs: List<Song>, val artworkCandidates: List<String>)
data class ArtistSummary(val id: String, val name: String, val songs: List<Song>, val albums: List<AlbumSummary>)
data class GenreSummary(val id: String, val name: String, val songs: List<Song>)
data class FolderSummary(val source: FolderSource, val songs: List<Song>)


internal fun List<Song>.knownDuration(): Long? = DurationText.total(this)
