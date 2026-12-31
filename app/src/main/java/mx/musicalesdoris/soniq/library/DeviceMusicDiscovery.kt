package mx.musicalesdoris.soniq.library

import android.os.CancellationSignal
import android.os.OperationCanceledException
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.InternalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.withContext
import mx.musicalesdoris.soniq.library.services.attemptDocument
import mx.musicalesdoris.soniq.platform.media.MediaStoreAudioAccess
import mx.musicalesdoris.soniq.platform.storage.MediaCatalogDao

/** Android's foreground discovery adapter for the shared SongLibrary. */
internal class DeviceMusicDiscovery(
    private val access: MediaStoreAudioAccess,
    private val entries: MediaCatalogDao,
    private val catalog: MediaCatalogReconciler
) {
    @OptIn(FlowPreview::class)
    suspend fun watch(progress: (Boolean) -> Unit) = withContext(Dispatchers.IO) {
        if (!access.hasPermission()) {
            catalog.permissionUnavailable()
            return@withContext
        }
        val completed = mutableMapOf<String, MediaStoreAudioAccess.Volume>()
        access.changes().conflate().debounce(350).collect {
            if (!access.hasPermission()) {
                catalog.permissionUnavailable()
                completed.clear()
                return@collect
            }
            val names = attemptDocument { access.volumes() } ?: return@collect
            val mounted = names.toSet()
            completed.keys.retainAll(mounted)
            for (detached in entries.attachedVolumes().filterNot(mounted::contains)) {
                for (entry in entries.entries(detached)) {
                    currentCoroutineContext().ensureActive()
                    catalog.markMissing(entry)
                }
            }
            val states = names.mapNotNull { attemptDocument { access.state(it) } }
            val pending = states.filter { it.generation == null || completed[it.name] != it }
            if (pending.isEmpty()) return@collect
            progress(true)
            try {
                for (volume in pending) {
                    currentCoroutineContext().ensureActive()
                    if (attemptDocument { reconcile(volume) } == true) completed[volume.name] = volume
                }
            } finally {
                progress(false)
            }
        }
    }

    @OptIn(InternalCoroutinesApi::class)
    private suspend fun reconcile(volume: MediaStoreAudioAccess.Volume): Boolean {
        val job = currentCoroutineContext()[Job]
        val signal = CancellationSignal()
        val handle = job?.invokeOnCompletion(onCancelling = true, invokeImmediately = true) { error ->
            if (error != null) signal.cancel()
        }
        val items = try {
            access.list(volume, signal)
        } catch (_: OperationCanceledException) {
            currentCoroutineContext().ensureActive()
            throw IOException("MediaStore query cancelled")
        } finally {
            handle?.dispose()
        }
        var complete = true
        for (item in items) {
            currentCoroutineContext().ensureActive()
            if (attemptDocument { catalog.accept(item) { access.documentAlias(item.uri) } } != true) complete = false
        }
        if (!access.hasPermission() || access.state(volume.name) != volume) return false
        val seen = items.mapTo(HashSet()) { it.uri.toString() }
        for (entry in entries.entries(volume.name)) {
            currentCoroutineContext().ensureActive()
            if (entry.uri !in seen) catalog.markMissing(entry)
        }
        return complete
    }
}
