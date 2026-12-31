package mx.musicalesdoris.soniq.library.models

import mx.musicalesdoris.soniq.platform.storage.SongEntity

/** Filters the playback projection only. Records with lost access remain in Room. */
internal object LibraryAvailability {
    fun playable(entries: List<SongEntity>): List<Song> =
        entries.filter(SongEntity::isAvailable).map(SongEntity::toSong)
}
