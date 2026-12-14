package mx.musicalesdoris.soniq.platform.media

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import java.io.IOException

class AudioMetadataAccess(private val context: Context) {
    data class AudioMetadata(val title: String?, val artist: String?, val duration: Long?)

    fun read(uri: Uri): AudioMetadata? {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            if (retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_AUDIO) != "yes") return null
            return AudioMetadata(
                title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE),
                artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST),
                duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull()?.takeIf { it > 0 }
            )
        } catch (error: RuntimeException) {
            throw IOException("No se pudieron leer los metadatos de audio", error)
        } finally {
            retriever.release()
        }
    }
}
