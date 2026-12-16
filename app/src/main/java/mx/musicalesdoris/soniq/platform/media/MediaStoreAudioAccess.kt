package mx.musicalesdoris.soniq.platform.media

import android.Manifest
import android.content.ContentResolver
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.net.Uri
import android.os.Build
import android.os.CancellationSignal
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.provider.MediaStore.Audio.Media
import java.io.IOException
import java.util.Locale
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import mx.musicalesdoris.soniq.library.FolderSource
import mx.musicalesdoris.soniq.platform.documents.AudioDocumentAccess

internal class MediaStoreAudioAccess(private val context: Context) {
    private val resolver = context.contentResolver

    data class Volume(val name: String, val version: String, val generation: Long?)
    data class Audio(
        val uri: Uri, val volume: String, val version: String, val stamp: String,
        val document: AudioDocumentAccess.Document, val documentKeys: List<String>
    )

    fun hasPermission(): Boolean = context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED

    fun changes() = callbackFlow {
        val observer = object : ContentObserver(null) {
            override fun onChange(selfChange: Boolean, uri: Uri?) {
                trySend(Unit)
            }
        }
        resolver.registerContentObserver(Uri.parse("content://media"), true, observer)
        trySend(Unit)
        awaitClose { resolver.unregisterContentObserver(observer) }
    }

    fun volumes(): List<String> = if (Build.VERSION.SDK_INT >= 29) MediaStore.getExternalVolumeNames(context).sorted()
        else listOf("external")

    fun state(name: String): Volume = when {
        Build.VERSION.SDK_INT >= 30 -> Volume(name, MediaStore.getVersion(context, name), MediaStore.getGeneration(context, name))
        Build.VERSION.SDK_INT >= 29 -> Volume(name, MediaStore.getVersion(context), null)
        else -> Volume(name, "legacy", null)
    }

    fun list(volume: Volume, signal: CancellationSignal): List<Audio> {
        val uri = Media.getContentUri(volume.name)
        val hasRelativePath = Build.VERSION.SDK_INT >= 29
        val pathColumn = if (hasRelativePath) Media.RELATIVE_PATH else Media.DATA
        val projection = arrayOf(Media._ID, Media.DISPLAY_NAME, Media.MIME_TYPE, Media.SIZE, Media.DATE_MODIFIED,
            Media.IS_RINGTONE, Media.IS_ALARM, Media.IS_NOTIFICATION, pathColumn) +
            (if (Build.VERSION.SDK_INT >= 30) arrayOf(Media.GENERATION_MODIFIED, Media.IS_DOWNLOAD) else emptyArray()) +
            (if (Build.VERSION.SDK_INT >= 31) arrayOf(Media.IS_RECORDING) else emptyArray())
        val cursor = resolver.query(uri, projection, null, null, null, signal)
            ?: throw IOException("MediaStore returned no listing")
        return cursor.use {
            buildList {
                while (it.moveToNext()) {
                    signal.throwIfCanceled()
                    val name = it.getString(1)?.takeIf(String::isNotBlank) ?: continue
                    val reported = it.getString(8)
                    val modernVolume = if (volume.name == "external_primary") "primary" else volume.name
                    val location = if (hasRelativePath) {
                        reported?.trim('/')?.takeIf(String::isNotBlank)?.let { modernVolume to it }
                    } else legacyLocation(reported)
                    val path = location?.second
                    val download = Build.VERSION.SDK_INT >= 30 && it.getInt(10) != 0
                    val recording = Build.VERSION.SDK_INT >= 31 && it.getInt(11) != 0
                    if (!eligible(name, it.getString(2), path, it.getInt(5) != 0 || it.getInt(6) != 0 || it.getInt(7) != 0, recording)) continue
                    val label = path?.substringAfterLast('/')?.takeIf(String::isNotBlank)
                    val documentKey = location?.let { (volumeID, parent) ->
                        val documentPath = if (parent.isBlank()) name else "$parent/$name"
                        "$EXTERNAL_STORAGE/$volumeID:$documentPath"
                    }
                    val source = if (label != null && documentKey != null) FolderSource(documentKey.substringBeforeLast('/'), label) else null
                    val size = if (it.isNull(3)) null else it.getLong(3).takeIf { bytes -> bytes >= 0 }
                    val generation = if (Build.VERSION.SDK_INT >= 30) it.getLong(9) else it.getLong(4)
                    val id = it.getLong(0)
                    val aliases = buildList {
                        if (documentKey != null) add(documentKey)
                        // AOSP DownloadsProvider exposes indexed downloads as msf:<MediaStore ID>.
                        if (download) add("$DOWNLOADS/msf:$id")
                        if (path?.substringBefore('/')?.equals("Download", ignoreCase = true) == true && location?.first == "primary") {
                            add("$DOWNLOADS/raw:/storage/emulated/0/$path/$name")
                        }
                    }
                    add(Audio(ContentUris.withAppendedId(uri, id), volume.name, volume.version,
                        "$generation|${it.getLong(4)}|$size|$path|$name",
                        AudioDocumentAccess.Document(name, size, source), aliases))
                }
            }
        }
    }

    private fun legacyLocation(reported: String?): Pair<String, String>? {
        val parent = reported?.substringBeforeLast('/', "") ?: return null
        val primary = "/storage/emulated/0/"
        if (parent.startsWith(primary)) return "primary" to parent.removePrefix(primary)
        if (!parent.startsWith("/storage/") || parent.startsWith("/storage/emulated/")) return null
        val relative = parent.removePrefix("/storage/")
        val directory = relative.substringAfter('/', "")
        return relative.substringBefore('/') to directory.takeIf(String::isNotBlank).orEmpty()
    }

    fun documentAlias(uri: Uri): String? {
        if (Build.VERSION.SDK_INT < 29) return null
        return try {
            val document = MediaStore.getDocumentUri(context, uri) ?: return null
            if (DocumentsContract.isDocumentUri(context, document)) {
                "${document.authority}/${DocumentsContract.getDocumentId(document)}"
            } else null
        } catch (_: SecurityException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    companion object {
        private const val DOWNLOADS = "com.android.providers.downloads.documents"
        private const val EXTERNAL_STORAGE = "com.android.externalstorage.documents"
        val permission: String
            get() = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO
                else Manifest.permission.READ_EXTERNAL_STORAGE
        private val audioExtensions = setOf("mp3", "flac", "m4a", "aac", "wav", "ogg", "opus", "amr", "aif", "aiff", "caf")
        private val excludedFolders = setOf("ringtones", "alarms", "notifications", "recordings", "voice recordings")
        internal fun eligible(name: String, mime: String?, path: String?, alert: Boolean, recording: Boolean): Boolean {
            val firstFolder = path?.substringBefore('/')?.lowercase(Locale.ROOT)
            return !alert && !recording && firstFolder !in excludedFolders &&
                (mime?.startsWith("audio/", ignoreCase = true) == true ||
                    name.substringAfterLast('.', "").lowercase(Locale.ROOT) in audioExtensions)
        }
    }
}
