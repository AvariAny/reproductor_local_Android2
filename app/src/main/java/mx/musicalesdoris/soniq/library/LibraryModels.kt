package mx.musicalesdoris.soniq.library

import java.text.Normalizer
import java.util.Locale
import java.text.BreakIterator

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

internal const val PLAYLIST_TITLE_LIMIT = 60
private fun titleIterator(text: String): BreakIterator = BreakIterator.getCharacterInstance(Locale.ROOT).apply { setText(text) }
internal fun limitPlaylistTitle(text: String): String {
    val iterator = titleIterator(text)
    repeat(PLAYLIST_TITLE_LIMIT) { if (iterator.next() == BreakIterator.DONE) return text }
    return text.substring(0, iterator.current())
}
internal fun playlistTitleLength(text: String): Int {
    val iterator = titleIterator(text)
    var count = 0
    while (iterator.next() != BreakIterator.DONE) count++
    return count
}
internal fun playlistTitle(text: String): String? = limitPlaylistTitle(text).trim().takeIf(String::isNotEmpty)
internal fun normalizedDescription(text: String): String? = text.trim().takeIf(String::isNotEmpty)
internal fun List<Song>.knownDuration(): Long? = takeIf { entries -> entries.all { it.duration != null } }
    ?.sumOf { it.duration ?: 0L }

class CatalogSnapshot(
    val songs: List<Song>,
    playlists: List<Playlist> = emptyList(),
    prepareSections: Boolean = false
) {
    private data class AlbumKey(val title: String, val artist: String) {
        val id: String get() = "${title.length}:$title$artist"
    }

    private val byID = songs.associateBy(Song::id)
    val favorites = songs.filter(Song::isFavorite).sortedByDescending(Song::favoritedAt)
    val playlists = playlists.map { PlaylistSummary(it, it.songIDs.mapNotNull(byID::get)) }
    private val albumGroups by lazy { groupByKnownKey(::albumKey) }
    val albums by lazy {
        albumGroups.map { (key, members) ->
            val first = members.first()
            val ordered = members.sortedWith(compareBy<Song> { it.trackNumber ?: Int.MAX_VALUE }.thenBy { it.importedAt })
            AlbumSummary(key.id, requireNotNull(first.albumTitle), first.artistName, ordered, members.mapNotNull(Song::artworkFileName).distinct())
        }.sortedWith(compareBy({ folded(it.title) }, { folded(it.artist) }))
    }
    val artists by lazy {
        val albumsByArtist = albums.groupBy { folded(it.artist) }
        groupByKnownKey { folded(it.artistName) }.map { (key, entries) ->
            ArtistSummary(key, requireNotNull(entries.first().artistName), entries, albumsByArtist[key].orEmpty())
        }.sortedBy { it.id }
    }
    val genres by lazy {
        groupByKnownKey { folded(it.genreName) }.map { (key, entries) ->
            GenreSummary(key, requireNotNull(entries.first().genreName), entries)
        }.sortedBy { it.id }
    }
    val folders by lazy {
        groupByKnownKey { it.sourceFolder?.key }.values
            .map { FolderSummary(requireNotNull(it.first().sourceFolder), it) }
            .sortedBy { folded(it.source.label) }
    }
    private val albumArtwork by lazy {
        albumGroups.mapValues { (_, songs) -> songs.mapNotNull(Song::artworkFileName).distinct() }
    }

    val duration: Long? = songs.knownDuration()
    val sizeBytes: Long? = songs.takeIf { entries -> entries.all { it.sizeBytes != null } }
        ?.sumOf { it.sizeBytes ?: 0L }

    init {
        if (prepareSections) listOf(albums, artists, genres, folders)
    }

    fun artworkCandidates(song: Song): List<String> {
        val fromAlbum = albumKey(song)?.let { albumArtwork[it] }.orEmpty()
        return (listOfNotNull(song.artworkFileName) + fromAlbum).distinct()
    }

    fun search(query: String): List<Song> {
        val needle = folded(query) ?: return songs
        return songs.filter { folded(it.title)?.contains(needle) == true }
    }

    private fun albumKey(song: Song): AlbumKey? =
        folded(song.albumTitle)?.let { AlbumKey(it, folded(song.artistName).orEmpty()) }

    private fun <K> groupByKnownKey(key: (Song) -> K?): Map<K, List<Song>> =
        songs.mapNotNull { song -> key(song)?.let { it to song } }.groupBy({ it.first }, { it.second })

    private fun folded(text: String?): String? = text?.trim()?.takeIf(String::isNotEmpty)?.let {
        diacritics.replace(Normalizer.normalize(it, Normalizer.Form.NFD), "").lowercase(Locale.ROOT)
    }

    companion object {
        private val diacritics = Regex("\\p{M}+")
    }
}
