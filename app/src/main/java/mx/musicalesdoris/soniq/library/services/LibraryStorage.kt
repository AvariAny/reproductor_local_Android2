package mx.musicalesdoris.soniq.library.services

import android.content.Context
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import mx.musicalesdoris.soniq.platform.AppContainer

internal data class LibraryStorage(
    val database: Long, val artwork: Long, val other: Long, val memory: Long,
    val songs: Long, val lists: Long, val unused: Long, val avatar: Long, val preferences: Long, val lyrics: Long,
    val unusedCovers: Set<String>
) {
    companion object {
        suspend fun inspect(context: Context): LibraryStorage = withContext(Dispatchers.IO) {
            fun File.bytes() = walkTopDown().filter(File::isFile).sumOf(File::length)
            val app = AppContainer.from(context)
            val usage = app.library.artworkUsage()
            val covers = File(context.filesDir, "album_artwork").bytes()
            val database = context.getDatabasePath("soniq.db")
            val dbBytes = listOf("", "-wal", "-shm").sumOf { File(database.path + it).length() }
            LibraryStorage(dbBytes, covers, (context.filesDir.bytes() - covers).coerceAtLeast(0),
                app.artworkFiles.memory.bytes, usage.tracks, usage.playlists, usage.unused,
                File(context.filesDir, "profile").bytes(), File(context.filesDir, "datastore").bytes(),
                app.library.lyricBytes(), usage.candidates)
        }
    }
}
