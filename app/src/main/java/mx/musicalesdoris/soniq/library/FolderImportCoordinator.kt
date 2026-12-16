package mx.musicalesdoris.soniq.library

import android.net.Uri
import android.provider.DocumentsContract
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import mx.musicalesdoris.soniq.platform.documents.AudioDocumentAccess
import mx.musicalesdoris.soniq.platform.documents.AudioTreeAccess
import mx.musicalesdoris.soniq.platform.storage.SafRoot
import mx.musicalesdoris.soniq.platform.storage.SoniqDatabase

internal class FolderImportCoordinator(
    database: SoniqDatabase,
    private val library: SongLibrary,
    private val documents: AudioDocumentAccess,
    private val tree: AudioTreeAccess
) {
    private val roots = database.safTreeDao()
    val root = roots.observeRoot()

    suspend fun choose(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        if (uri.scheme != "content" || !DocumentsContract.isTreeUri(uri)) return@withContext false
        val root = documents.grantUri(uri)
        val grants = library.grants
        grants.mutations.withLock {
            attemptDocument {
                val previous = roots.currentRoot()
                val alreadyPersisted = documents.hasReadAccess(root)
                withContext(NonCancellable) {
                    var saved = false
                    try {
                        documents.persistReadAccess(root)
                        val label = attemptDocument { tree.rootLabel(root) } ?: previous
                            ?.takeIf { it.uri == root.toString() }?.label ?: "Carpeta seleccionada"
                        roots.saveRoot(SafRoot(root.toString(), label))
                        saved = true
                        if (previous != null && previous.uri != root.toString()) grants.releaseOrphan(previous.uri)
                        true
                    } finally {
                        if (!saved && !alreadyPersisted) grants.releaseOrphan(root.toString())
                    }
                }
            } ?: false
        }
    }

    suspend fun detach(): Boolean = withContext(Dispatchers.IO) {
        val grants = library.grants
        grants.mutations.withLock {
            attemptDocument {
                val previous = roots.currentRoot() ?: return@attemptDocument true
                withContext(NonCancellable) {
                    roots.detachRoot()
                    grants.releaseOrphan(previous.uri)
                    true
                }
            } ?: false
        }
    }

    suspend fun scan(onProgress: (FolderScanProgress) -> Unit): FolderScanProgress = withContext(Dispatchers.IO) {
        val folder = roots.currentRoot() ?: return@withContext FolderScanProgress(rootUnavailable = true)
        val root = Uri.parse(folder.uri)
        if (!documents.hasReadAccess(root)) return@withContext FolderScanProgress(rootUnavailable = true)

        val directories = ArrayDeque<Pair<String, String>>()
        val visited = mutableSetOf<String>()
        val rootId = DocumentsContract.getTreeDocumentId(root)
        directories.addLast(rootId to folder.label)
        visited.add(rootId)
        var progress = FolderScanProgress()
        while (directories.isNotEmpty()) {
            currentCoroutineContext().ensureActive()
            val (id, name) = directories.removeFirst()
            val listing = attemptDocument { tree.list(root, id) }
            if (listing == null || listing.incomplete) {
                progress = progress.copy(directoryErrors = progress.directoryErrors + 1)
                onProgress(progress)
            }
            listing?.children?.forEach { child ->
                currentCoroutineContext().ensureActive()
                if (!visited.add(child.id)) return@forEach
                if (child.directory) {
                    directories.addLast(child.id to child.name)
                } else if (tree.isAudio(child)) {
                    val uri = tree.documentUri(root, child.id)
                    val document = AudioDocumentAccess.Document(child.name, child.size, tree.folderSource(root, id, name))
                    val result = library.importer.importFromTree(root, uri, document, child.modifiedAt)
                    progress = progress.record(result)
                    onProgress(progress)
                }
            }
        }
        progress
    }
}

internal data class FolderScanProgress(
    val added: Int = 0,
    val existing: Int = 0,
    val rejected: Int = 0,
    val excluded: Int = 0,
    val directoryErrors: Int = 0,
    val rootUnavailable: Boolean = false
) {
    fun record(result: SongDocumentImporter.TreeResult): FolderScanProgress = when (result) {
        SongDocumentImporter.TreeResult.ADDED -> copy(added = added + 1)
        SongDocumentImporter.TreeResult.EXISTING -> copy(existing = existing + 1)
        SongDocumentImporter.TreeResult.REJECTED -> copy(rejected = rejected + 1)
        SongDocumentImporter.TreeResult.EXCLUDED -> copy(excluded = excluded + 1)
    }
}

