package mx.musicalesdoris.soniq.library

import java.text.Normalizer
import java.util.Locale

data class FolderSource(val key: String, val label: String)

data class AlbumSummary(val title: String, val artist: String?, val songs: List<Song>)
data class ArtistSummary(val name: String, val songs: List<Song>)
data class GenreSummary(val name: String, val songs: List<Song>)
data class FolderSummary(val source: FolderSource, val songs: List<Song>)

class CatalogSnapshot(val songs: List<Song>) {
    private data class AlbumKey(val title: String, val artist: String)

    private val albumGroups by lazy { groupByKnownKey(::albumKey) }
    val albums by lazy {
        albumGroups.values.map { members ->
            val first = members.first()
            val ordered = members.sortedWith(compareBy<Song> { it.trackNumber ?: Int.MAX_VALUE }
                .thenBy { it.importedAt })
            AlbumSummary(requireNotNull(first.albumTitle), first.artistName, ordered)
        }
    }
    val artists by lazy {
        groupByKnownKey { folded(it.artistName) }.values.map { ArtistSummary(requireNotNull(it.first().artistName), it) }
    }
    val genres by lazy {
        groupByKnownKey { folded(it.genreName) }.values.map { GenreSummary(requireNotNull(it.first().genreName), it) }
    }
    val folders by lazy {
        groupByKnownKey { it.sourceFolder?.key }.values.map { FolderSummary(requireNotNull(it.first().sourceFolder), it) }
    }
    private val albumArtwork by lazy {
        albumGroups.mapValues { (_, songs) -> songs.mapNotNull(Song::artworkFileName).distinct() }
    }

    val duration: Long? = songs.takeIf { entries -> entries.all { it.duration != null } }
        ?.sumOf { it.duration ?: 0L }
    val sizeBytes: Long? = songs.takeIf { entries -> entries.all { it.sizeBytes != null } }
        ?.sumOf { it.sizeBytes ?: 0L }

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
        diacritics.replace(Normalizer.normalize(it, Normalizer.Form.NFD), "").lowercase(Locale.getDefault())
    }

    companion object {
        private val diacritics = Regex("\\p{M}+")
    }
}
