package mx.musicalesdoris.soniq.library.services

import android.database.sqlite.SQLiteException
import android.net.Uri
import java.io.IOException
import java.text.Normalizer
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import mx.musicalesdoris.soniq.library.models.ImportResult
import mx.musicalesdoris.soniq.library.models.Song

/** Both lists contain only children of the same complete SAF directory. */
internal fun matchLyricSidecars(
    audio: List<Pair<String, String>>, lyrics: List<Pair<String, String>>
): Map<String, String> {
    if (lyrics.isEmpty() || audio.isEmpty()) return emptyMap()
    fun base(entry: Pair<String, String>): String =
        Normalizer.normalize(entry.second.substringBeforeLast('.'), Normalizer.Form.NFC).lowercase(Locale.ROOT)

    val audioGroups = audio.groupBy(::base)
    return buildMap {
        for ((name, matches) in lyrics.groupBy(::base)) {
            if (name.isBlank()) continue
            val audioID = audioGroups[name]?.singleOrNull()?.first ?: continue
            val lyricsID = matches.singleOrNull()?.first ?: continue
            put(audioID, lyricsID)
        }
    }
}


internal inline fun <T> attemptDocument(block: () -> T): T? = try {
    block()
} catch (error: CancellationException) {
    throw error
} catch (_: IOException) {
    null
} catch (_: SecurityException) {
    null
} catch (_: IllegalArgumentException) {
    null
} catch (_: SQLiteException) {
    null
} catch (_: IllegalStateException) {
    null
}

internal sealed interface DocumentResult {
    val id: String
    data class Added(val song: Song) : DocumentResult { override val id get() = song.id }
    data class Existing(override val id: String, val recovered: Boolean = false) : DocumentResult
}

internal suspend fun importBatch(
    uris: List<Uri>, read: suspend (Uri) -> DocumentResult
): ImportResult {
    val added = mutableListOf<Song>()
    var duplicates = 0
    var recovered = 0
    var failed = 0
    for (uri in uris.distinct()) {
        currentCoroutineContext().ensureActive()
        when (val result = attemptDocument { read(uri) }) {
            is DocumentResult.Added -> added += result.song
            is DocumentResult.Existing -> if (result.recovered) recovered++ else duplicates++
            null -> failed++
        }
    }
    return ImportResult(added, duplicates, recovered, failed)
}
