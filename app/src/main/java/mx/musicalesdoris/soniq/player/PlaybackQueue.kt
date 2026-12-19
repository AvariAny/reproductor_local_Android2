package mx.musicalesdoris.soniq.player

import java.security.MessageDigest
import java.util.Collections
import kotlin.random.Random

/** Queue order and transport rules from PlayerViewModel.swift. The service owns the instance. */
internal class PlaybackQueue(private val random: Random = Random.Default) {
    data class Snapshot(
        val ids: List<String>,
        val sequential: List<String>,
        val shuffled: Boolean,
        val repeating: Boolean,
        val previousOrders: Map<String, String> = emptyMap()
    )

    var repeatsSong = false
    var shufflesSongs = false
        private set
    private var catalog: List<String> = emptyList()
    private var available: Set<String> = emptySet()
    private data class VisibleOrder(val retainedUnavailable: String?, val ids: List<String>)

    private var visibleOrder: VisibleOrder? = null
    private var active: List<String>? = null
        set(value) {
            if (field !== value) visibleOrder = null
            field = value
        }
    private var sequential: List<String>? = null
    private val lastSequences = mutableMapOf<String, String>()
    var selectedSongID: String? = null
        private set

    fun reset() {
        clearSelection()
        repeatsSong = false
    }

    fun clearSelection() {
        selectedSongID = null
        active = null
        sequential = null
        shufflesSongs = false
    }

    fun beginCollection(orderedIDs: List<String>, requestedID: String?, shuffled: Boolean, context: String = ""): String? {
        val members = orderedIDs.distinct().filter(available::contains)
        if (members.isEmpty() || requestedID != null && requestedID !in members) return null
        val order = if (shuffled) {
            val collection = signature(listOf(context) + members.sorted())
            differentShuffle(members, lastSequences[collection]).also { lastSequences[collection] = signature(it) }
        } else members
        active = order
        sequential = members
        shufflesSongs = shuffled
        return if (shuffled) order.first() else requestedID ?: order.first()
    }

    private fun differentShuffle(members: List<String>, previous: String?): List<String> {
        val shuffled = members.shuffled(random)
        if (shuffled.size < 2 || previous == null || signature(shuffled) != previous) return shuffled
        return shuffled.drop(1) + shuffled.first()
    }

    private fun signature(values: List<String>): String {
        val hash = MessageDigest.getInstance("SHA-256")
        for (value in values) {
            hash.update(value.length.toString().encodeToByteArray())
            hash.update(':'.code.toByte())
            hash.update(value.encodeToByteArray())
        }
        return hash.digest().joinToString("") { "%02x".format(it.toInt() and 255) }
    }

    val ids: List<String> get() {
        val source = active ?: return catalog
        val retained = selectedSongID?.takeUnless(available::contains)
        visibleOrder?.let { if (it.retainedUnavailable == retained) return it.ids }
        val visible = Collections.unmodifiableList(source.filter { it in available || it == retained })
        visibleOrder = VisibleOrder(retained, visible)
        return visible
    }

    val upcoming: List<String> get() {
        val order = ids
        val index = order.indexOf(selectedSongID)
        return if (index < 0) emptyList() else order.subList(index + 1, order.size)
    }
    val canAdvance: Boolean get() = nextSong() != null

    fun updateCatalog(newIDs: List<String>) {
        if (catalog == newIDs) return
        catalog = Collections.unmodifiableList(newIDs.toList())
        available = catalog.toHashSet()
        visibleOrder = null
    }

    fun select(id: String, preservingQueue: Boolean): Boolean {
        if (id !in available || preservingQueue && id !in ids) return false
        selectedSongID = id
        if (!preservingQueue) {
            active = catalog
            sequential = catalog
            shufflesSongs = false
        }
        return true
    }

    fun setShuffle(enabled: Boolean) {
        val current = selectedSongID ?: return
        if (shufflesSongs == enabled) return
        val order = active ?: catalog
        val index = order.indexOf(current)
        if (index < 0) return
        val future = order.drop(index + 1)
        val natural = sequential ?: order
        val futureSet = future.toHashSet()
        active = order.take(index + 1) +
            if (enabled) future.shuffled(random) else natural.filter(futureSet::contains)
        sequential = natural
        shufflesSongs = enabled
    }

    fun snapshot() = Snapshot(active ?: catalog, sequential ?: catalog, shufflesSongs, repeatsSong, lastSequences.toMap())

    fun restore(id: String, snapshot: Snapshot): Boolean {
        lastSequences.putAll(snapshot.previousOrders)
        if (id !in available || id !in snapshot.ids) return false
        val restored = snapshot.ids.distinct()
        val retained = restored.toHashSet()
        val original = snapshot.sequential.distinct().filter(retained::contains)
        val originalSet = original.toHashSet()
        active = restored
        sequential = original + restored.filterNot(originalSet::contains)
        selectedSongID = id
        shufflesSongs = snapshot.shuffled
        repeatsSong = snapshot.repeating
        return true
    }

    fun previousSong(positionMs: Long): String? {
        if (positionMs > 3_000) return null
        val order = ids
        return order.getOrNull(order.indexOf(selectedSongID) - 1)
    }

    fun nextSong(): String? {
        val order = ids
        val index = order.indexOf(selectedSongID)
        return if (index < 0) null else order.getOrNull(index + 1)
    }

    fun songAfterEnd(): String? = if (repeatsSong) selectedSongID else nextSong()

    fun moveUpcoming(id: String, target: String, after: Boolean): Boolean {
        val future = upcoming
        if (id == target || id !in future || target !in future) return false
        val order = active ?: catalog
        fun move(items: List<String>) = items.toMutableList().apply {
            remove(id)
            add(indexOf(target) + if (after) 1 else 0, id)
        }
        active = move(order)
        sequential = move(sequential ?: order)
        return true
    }

    fun clearUpcomingQueue() {
        val order = active ?: catalog
        val index = order.indexOf(selectedSongID)
        if (index < 0) return
        val prefix = order.take(index + 1)
        active = prefix
        sequential = prefix
    }
}
