package mx.musicalesdoris.soniq.platform.documents

import android.net.Uri
import android.util.Log
import kotlinx.coroutines.sync.Mutex
import mx.musicalesdoris.soniq.library.services.FileAccessService
import mx.musicalesdoris.soniq.platform.storage.CatalogDao
import mx.musicalesdoris.soniq.platform.storage.SafTreeDao

/** Ownership of grants follows committed catalog references and the active root. */
internal class SafGrants(
    private val documents: FileAccessService,
    private val catalog: CatalogDao,
    private val trees: SafTreeDao
) {
    val mutations = Mutex()

    // Call after committing while holding the same mutex used to acquire and change references.
    suspend fun releaseOrphan(uri: String?) {
        if (uri == null) return
        if (catalog.usesReadGrant(uri) || trees.currentRoot()?.uri == uri) return
        val grant = Uri.parse(uri)
        try {
            if (documents.hasPersistedAccess(grant)) documents.releaseReadAccess(grant)
        } catch (error: SecurityException) {
            Log.w("SafGrants", "Unable to release an unused read grant (" + error.javaClass.simpleName + ")")
        }
    }
}
