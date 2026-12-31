package mx.musicalesdoris.soniq.library.models

data class ImportResult(val added: List<Song>, val duplicates: Int, val recovered: Int, val failed: Int)

enum class TreeResult { ADDED, EXISTING, REJECTED, EXCLUDED }
data class TreeImport(val result: TreeResult, val songID: String? = null)

internal data class FolderScanProgress(
    val added: Int = 0,
    val existing: Int = 0,
    val rejected: Int = 0,
    val excluded: Int = 0,
    val directoryErrors: Int = 0,
    val rootUnavailable: Boolean = false
) {
    fun record(result: TreeResult): FolderScanProgress = when (result) {
        TreeResult.ADDED -> copy(added = added + 1)
        TreeResult.EXISTING -> copy(existing = existing + 1)
        TreeResult.REJECTED -> copy(rejected = rejected + 1)
        TreeResult.EXCLUDED -> copy(excluded = excluded + 1)
    }
}
