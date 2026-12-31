package mx.musicalesdoris.soniq.library.services

import java.text.BreakIterator
import java.util.Locale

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

internal data class PlaylistEdit(val title: String, val description: String?) {
    fun replacementCover(current: String?, staged: String?, remove: Boolean) =
        staged ?: current.takeUnless { remove }
}

/** Preserve request order. Existence and membership are checked inside Room. */
internal fun membershipCandidates(songIDs: List<String>) = songIDs.filter(String::isNotBlank).distinct()

internal fun playlistEdit(name: String, description: String): PlaylistEdit? =
    playlistTitle(name)?.let { PlaylistEdit(it, normalizedDescription(description)) }
