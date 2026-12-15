package mx.musicalesdoris.soniq.player

import kotlin.random.Random

/** Queue order and transport rules from PlayerViewModel.swift. The service owns the instance. */
internal class PlaybackQueue(private val random: Random = Random.Default) {
    var repeatsSong = false
    var shufflesSongs = false
    private var catalog: List<String> = emptyList()
    private var unavailableSelectionIndex = -1
    private var activeQueueIDs: List<String>? = null
    var selectedSongID: String? = null
        private set

    fun reset() {
        clearSelection()
        repeatsSong = false
        shufflesSongs = false
    }

    fun clearSelection() {
        selectedSongID = null
        unavailableSelectionIndex = -1
        activeQueueIDs = null
    }

    fun beginCollection(orderedIDs: List<String>, requestedID: String?, shuffled: Boolean): String? {
        val available = catalog.toHashSet()
        val members = orderedIDs.distinct().filter(available::contains)
        val target = when {
            requestedID != null -> requestedID.takeIf(members::contains)
            shuffled -> members.randomOrNull(random)
            else -> members.firstOrNull()
        } ?: return null
        activeQueueIDs = members
        shufflesSongs = shuffled
        return target
    }

    val ids: List<String> get() {
        activeQueueIDs?.let { return it }
        val selected = selectedSongID ?: return catalog
        if (unavailableSelectionIndex < 0) return catalog
        return catalog.toMutableList().apply { add(unavailableSelectionIndex.coerceAtMost(size), selected) }
    }
    val upcoming: List<String> get() = ids.let { order ->
        val index = order.indexOf(selectedSongID)
        if (index >= 0) order.drop(index + 1) else emptyList()
    }
    val canAdvance: Boolean get() = ids.let { order ->
        val selected = selectedSongID ?: return false
        if (shufflesSongs) order.any { it != selected } else order.indexOf(selected) in 0 until order.lastIndex
    }

    fun updateCatalog(newIDs: List<String>) {
        val available = newIDs.toHashSet()
        unavailableSelectionIndex = if (selectedSongID in available) -1 else catalog.indexOf(selectedSongID)
            .takeIf { it >= 0 } ?: unavailableSelectionIndex
        catalog = newIDs
        activeQueueIDs = activeQueueIDs?.filter { it in available || it == selectedSongID }
    }

    fun select(id: String, preservingQueue: Boolean): Boolean {
        if (id !in catalog || preservingQueue && id !in ids) return false
        if (!preservingQueue) activeQueueIDs = null
        selectedSongID = id
        unavailableSelectionIndex = -1
        activeQueueIDs = activeQueueIDs?.filter { it in catalog }
        return true
    }

    fun previousSong(positionMs: Long): String? {
        val index = ids.indexOf(selectedSongID)
        return ids.getOrNull(index - 1).takeIf { positionMs <= 3_000 }
    }

    fun nextSong(): String? {
        val selected = selectedSongID ?: return null
        return if (shufflesSongs) ids.filter { it != selected }.randomOrNull(random)
        else ids.indexOf(selected).let { if (it >= 0) ids.getOrNull(it + 1) else null }
    }

    fun songAfterEnd(): String? = if (repeatsSong) selectedSongID else nextSong()

    fun moveUpcoming(id: String, target: String, after: Boolean): Boolean {
        val future = upcoming
        if (selectedSongID !in ids || id == target || id !in future || target !in future) return false
        val reordered = ids.toMutableList()
        reordered.remove(id)
        reordered.add(reordered.indexOf(target) + if (after) 1 else 0, id)
        activeQueueIDs = reordered
        return true
    }

    fun clearUpcomingQueue() {
        val currentIndex = ids.indexOf(selectedSongID)
        if (currentIndex >= 0) activeQueueIDs = ids.take(currentIndex + 1)
    }
}
