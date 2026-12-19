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
private const val UNKNOWN_GENRE_NAME = "Desconocido"
private const val UNKNOWN_GENRE_KEY = "desconocido"

internal fun <T> groupGenres(
    entries: List<T>, genreName: (T) -> String?, normalizedKey: (String?) -> String?
): List<Triple<String, String, List<T>>> =
    entries.groupBy { normalizedKey(genreName(it)) ?: UNKNOWN_GENRE_KEY }.map { (key, members) ->
        val name = if (key == UNKNOWN_GENRE_KEY && members.any { genreName(it).isNullOrBlank() }) {
            UNKNOWN_GENRE_NAME
        } else requireNotNull(genreName(members.first()))
        Triple(key, name, members)
    }.sortedBy { it.first }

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
    private val searchableTitles by lazy { songs.map { folded(it.title) } }
    private val foldedMetadata by lazy {
        buildMap {
            fun index(value: String?) {
                if (value != null && !containsKey(value)) put(value, folded(value))
            }
            for (song in songs) {
                index(song.albumTitle)
                index(song.artistName)
                index(song.genreName)
                index(song.sourceFolder?.label)
            }
        }
    }
    val favorites = songs.filter(Song::isFavorite).sortedByDescending(Song::favoritedAt)
    val playlists = playlists.map { PlaylistSummary(it, it.songIDs.mapNotNull(byID::get)) }
    private val albumGroups by lazy { groupByKnownKey(::albumKey) }
    val albums by lazy {
        albumGroups.map { (key, members) ->
            val first = members.first()
            val ordered = members.sortedWith(compareBy<Song> { it.trackNumber ?: Int.MAX_VALUE }.thenBy { it.importedAt })
            AlbumSummary(key.id, requireNotNull(first.albumTitle), first.artistName, ordered, albumArtwork[key].orEmpty())
        }.sortedWith(compareBy({ metadataKey(it.title) }, { metadataKey(it.artist) }))
    }
    val artists by lazy {
        val albumsByArtist = albums.groupBy { metadataKey(it.artist) }
        groupByKnownKey { metadataKey(it.artistName) }.map { (key, entries) ->
            ArtistSummary(key, requireNotNull(entries.first().artistName), entries, albumsByArtist[key].orEmpty())
        }.sortedBy { it.id }
    }
    val genres by lazy {
        groupGenres(songs, Song::genreName, ::metadataKey).map { (key, name, members) ->
            GenreSummary(key, name, members)
        }
    }
    val folders by lazy {
        groupByKnownKey { it.sourceFolder?.key }.values
            .map { FolderSummary(requireNotNull(it.first().sourceFolder), it) }
            .sortedBy { metadataKey(it.source.label) }
    }
    private val albumArtwork by lazy {
        albumGroups.mapValues { (_, songs) -> songs.mapNotNull(Song::artworkFileName).distinct() }
    }

    val duration: Long? = songs.knownDuration()
    val sizeBytes: Long? = songs.takeIf { entries -> entries.all { it.sizeBytes != null } }
        ?.sumOf { it.sizeBytes ?: 0L }

    init {
        if (prepareSections) listOf(albums, artists, genres, folders, searchableTitles)
    }

    fun artworkCandidates(song: Song): List<String> {
        val fromAlbum = albumKey(song)?.let { albumArtwork[it] }.orEmpty()
        return (listOfNotNull(song.artworkFileName) + fromAlbum).distinct()
    }

    fun search(query: String): List<Song> {
        val needle = folded(query) ?: return songs
        val titles = searchableTitles
        return songs.filterIndexed { index, _ -> titles[index]?.contains(needle) == true }
    }

    private fun albumKey(song: Song): AlbumKey? =
        metadataKey(song.albumTitle)?.let { AlbumKey(it, metadataKey(song.artistName).orEmpty()) }

    private fun metadataKey(value: String?): String? = value?.let { foldedMetadata[it] ?: folded(it) }

    private fun <K> groupByKnownKey(key: (Song) -> K?): Map<K, List<Song>> =
        buildMap<K, MutableList<Song>> {
            for (song in songs) {
                val group = key(song) ?: continue
                getOrPut(group, ::mutableListOf).add(song)
            }
        }

    private fun folded(text: String?): String? = text?.trim()?.takeIf(String::isNotEmpty)?.let {
        diacritics.replace(Normalizer.normalize(it, Normalizer.Form.NFD), "").lowercase(Locale.ROOT)
    }

    companion object {
        private val diacritics = Regex("\\p{M}+")
    }
}
