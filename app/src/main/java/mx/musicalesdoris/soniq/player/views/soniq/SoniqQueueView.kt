package mx.musicalesdoris.soniq.player.views.soniq

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListLayoutInfo
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.RippleConfiguration
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.isActive
import mx.musicalesdoris.soniq.R
import mx.musicalesdoris.soniq.library.components.album.EmbeddedArtworkView
import mx.musicalesdoris.soniq.library.components.song.SongRow
import mx.musicalesdoris.soniq.library.components.song.queueRowEndPadding
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.platform.ui.soniqClickable
import mx.musicalesdoris.soniq.player.PlayerViewModel
import mx.musicalesdoris.soniq.player.audio.PlaybackState
import mx.musicalesdoris.soniq.player.queue.RepeatMode
import mx.musicalesdoris.soniq.player.views.nextAction
import mx.musicalesdoris.soniq.player.views.symbol
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.themes.PlayerThemeID

private val soniqInk = Color(0xFF121F38)
private val soniqMuted = Color(0xFF4A5C7D)
private val soniqBlue = Color(0xFF2157F5)
private val soniqSurface = Color.White.copy(alpha = 0.72f)
private val handleSize = 48.dp

private data class QueueDrag(val id: String, val index: Int, val height: Int, val center: Float, val finger: Float)

private data class QueueDrop(val id: String, val after: Boolean, val index: Int)

private fun LazyListLayoutInfo.queueDrop(drag: QueueDrag, upcoming: Set<String>): QueueDrop? {
    val row = visibleItemsInfo.filter { it.key in upcoming }
        .minByOrNull { abs(drag.center - (it.offset + it.size / 2f)) } ?: return null
    if (row.key == drag.id) return null
    val after = drag.center >= row.offset + row.size / 2f
    val index = row.index - (if (drag.index < row.index) 1 else 0) + (if (after) 1 else 0)
    return QueueDrop(row.key as String, after, index).takeUnless { index == drag.index }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SoniqQueueView(
    player: PlayerViewModel, playback: PlaybackState, catalog: LibraryQueries, theme: PlayerTheme, onDismiss: () -> Unit
) {
    val soniq = theme.id == PlayerThemeID.soniq
    val ink = if (soniq) soniqInk else theme.primaryText
    val muted = if (soniq) soniqMuted else theme.secondaryText
    val blue = if (soniq) soniqBlue else theme.accent
    val surface = if (soniq) soniqSurface else theme.surface
    val indexed = catalog.byID
    val selected = indexed[playback.selectedSongID]
    val selectionIndex = playback.queueIDs.indexOf(playback.selectedSongID)
    val sessionUpcoming = remember(playback.queueIDs, selectionIndex, indexed) {
        if (selectionIndex >= 0) playback.queueIDs.drop(selectionIndex + 1).mapNotNull(indexed::get) else emptyList()
    }
    val sessionOrder = remember(sessionUpcoming) { sessionUpcoming.map(Song::id) }
    var pendingOrder by remember(playback.selectedSongID, sessionOrder) { mutableStateOf<List<String>?>(null) }
    val upcoming = pendingOrder?.mapNotNull(indexed::get) ?: sessionUpcoming
    val played = if (selectionIndex >= 0) playback.queueIDs.take(selectionIndex).mapNotNull(indexed::get) else emptyList()
    var showsPlayed by rememberSaveable { mutableStateOf(false) }
    var showOptions by remember { mutableStateOf(false) }
    val list = rememberLazyListState()
    var drag by remember { mutableStateOf<QueueDrag?>(null) }
    val upcomingIDs = remember(sessionOrder) { sessionOrder.toHashSet() }
    val canDrag by rememberUpdatedState(pendingOrder == null && upcomingIDs.size > 1)
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val edgeZone = with(LocalDensity.current) { 64.dp.toPx() }
    val scrollSpeed = with(LocalDensity.current) { 540.dp.toPx() }
    LaunchedEffect(drag?.id, sessionOrder, edgeZone, scrollSpeed) {
        if (drag == null) return@LaunchedEffect
        var lastFrame = withFrameNanos { it }
        while (isActive) {
            val frame = withFrameNanos { it }
            val finger = drag?.finger ?: break
            val layout = list.layoutInfo
            val first = layout.visibleItemsInfo.firstOrNull { it.key == sessionOrder.firstOrNull() }
            val last = layout.visibleItemsInfo.lastOrNull { it.key == sessionOrder.lastOrNull() }
            val top = if (first != null && first.offset >= layout.viewportStartOffset) 0f
                else (edgeZone - (finger - layout.viewportStartOffset)).coerceIn(0f, edgeZone)
            val bottom = if (last != null && last.offset + last.size <= layout.viewportEndOffset) 0f
                else (edgeZone - (layout.viewportEndOffset - finger)).coerceIn(0f, edgeZone)
            val seconds = ((frame - lastFrame) / 1_000_000_000f).coerceAtMost(0.05f)
            if (top != bottom) list.scrollBy((bottom - top) / edgeZone * scrollSpeed * seconds)
            lastFrame = frame
        }
    }
    val reorderGesture = Modifier.pointerInput(playback.selectedSongID, sessionOrder, isRtl) {
        // Keep the gesture on the viewport so a dragged row can leave the lazy composition.
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val fromEnd = if (isRtl) down.position.x else size.width - down.position.x
            val endPadding = queueRowEndPadding.toPx()
            if (!canDrag || fromEnd !in endPadding..(endPadding + handleSize.toPx())) {
                return@awaitEachGesture
            }
            val row = list.layoutInfo.visibleItemsInfo.firstOrNull {
                it.key in upcomingIDs &&
                    abs(down.position.y - (it.offset + it.size / 2f)) <= handleSize.toPx() / 2f
            } ?: return@awaitEachGesture
            val grabOffset = row.offset + row.size / 2f - down.position.y
            down.consume()
            try {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    if (change.isConsumed || event.changes.any { it.id != down.id && it.pressed }) break
                    change.consume()
                    val y = change.position.y
                    if (!change.pressed) {
                        val drop = drag?.copy(center = y + grabOffset)?.let {
                            list.layoutInfo.queueDrop(it, upcomingIDs)
                        }
                        if (drop != null) {
                            val id = row.key as String
                            pendingOrder = sessionOrder.toMutableList().apply {
                                remove(id)
                                add(indexOf(drop.id) + if (drop.after) 1 else 0, id)
                            }
                            player.moveUpcoming(id, drop.id, drop.after) { success ->
                                if (!success) pendingOrder = null
                            }
                        }
                        break
                    }
                    if (drag != null || abs(y - down.position.y) >= viewConfiguration.touchSlop) {
                        drag = QueueDrag(row.key as String, row.index, row.size, y + grabOffset, y)
                    }
                }
            } finally {
                drag = null
            }
        }
    }
    Box(Modifier.fillMaxWidth().fillMaxHeight(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 520.dp).fillMaxWidth().fillMaxHeight()) {
            Box(Modifier.weight(1f).padding(horizontal = 22.dp).clipToBounds()) {
                LazyColumn(Modifier.fillMaxSize().then(reorderGesture), state = list) {
                    item("header") {
                        Row(Modifier.fillMaxWidth().padding(top = 17.dp, bottom = 26.dp), verticalAlignment = Alignment.CenterVertically) {
                            SoniqChromeButtonStyle(SoniqSymbol.Down, stringResource(R.string.close_queue), ink, 44.dp, onClick = onDismiss)
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(stringResource(R.string.queue_title), color = ink, fontWeight = FontWeight.Bold, fontSize = 23.sp)
                                QueueLabel(pluralStringResource(R.plurals.song_count, playback.queueIDs.size, playback.queueIDs.size).uppercase(), muted)
                            }
                            Box {
                                SoniqChromeButtonStyle(SoniqSymbol.More, stringResource(R.string.queue_options), ink, 44.dp,
                                    onClick = { showOptions = true })
                                CompositionLocalProvider(LocalRippleConfiguration provides RippleConfiguration(color = blue)) {
                                    DropdownMenu(expanded = showOptions, onDismissRequest = { showOptions = false }) {
                                        val menuShape = Modifier.clip(RoundedCornerShape(8.dp))
                                        DropdownMenuItem(modifier = menuShape, text = { Text(stringResource(R.string.shuffle)) }, onClick = {
                                            player.toggleShuffle()
                                            showOptions = false
                                        })
                                        DropdownMenuItem(modifier = menuShape, text = { Text(stringResource(R.string.repeat_song)) }, onClick = {
                                            player.toggleRepeat()
                                            showOptions = false
                                        })
                                        DropdownMenuItem(
                                            modifier = menuShape,
                                            text = { Text(stringResource(R.string.clear_queue)) },
                                            enabled = upcoming.isNotEmpty(),
                                            onClick = {
                                                player.clearUpcomingQueue()
                                                showOptions = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        QueueLabel(stringResource(R.string.now_playing), blue, Modifier.padding(bottom = 10.dp))
                        QueueCurrent(selected, selected?.let(catalog::artworkCandidates).orEmpty(), player, theme)
                        Row(Modifier.fillMaxWidth().padding(start = 5.dp, top = 21.dp, bottom = 9.dp),
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            QueueLabel(stringResource(R.string.up_next, upcoming.size), muted, Modifier.weight(1f))
                            SoniqChromeButtonStyle(SoniqSymbol.Shuffle,
                                stringResource(if (playback.shufflesSongs) R.string.shuffle_off else R.string.shuffle_on),
                                if (playback.shufflesSongs) blue else ink, 36.dp, 17.dp, onClick = player::toggleShuffle)
                            SoniqChromeButtonStyle(playback.repeatMode.symbol,
                                playback.repeatMode.nextAction,
                                if (playback.repeatMode != RepeatMode.OFF) blue else ink, 36.dp, 17.dp, onClick = player::toggleRepeat)
                        }
                    }
                    if (upcoming.isEmpty()) item("empty") {
                        Text(stringResource(R.string.queue_empty), Modifier.fillMaxWidth()
                            .background(surface, RoundedCornerShape(21.dp)).padding(22.dp),
                            color = muted, textAlign = TextAlign.Center)
                    }
                    itemsIndexed(upcoming, key = { _, song -> song.id }) { index, song ->
                        val shape = RoundedCornerShape(
                            topStart = if (index == 0) 21.dp else 0.dp, topEnd = if (index == 0) 21.dp else 0.dp,
                            bottomStart = if (index == upcoming.lastIndex) 21.dp else 0.dp,
                            bottomEnd = if (index == upcoming.lastIndex) 21.dp else 0.dp
                        )
                        val dragLabel = stringResource(R.string.reorder_song, song.title)
                        val up = stringResource(R.string.move_up)
                        val down = stringResource(R.string.move_down)
                        val actions = buildList {
                            upcoming.getOrNull(index - 1)?.let { previous ->
                                add(CustomAccessibilityAction(up) { player.moveUpcoming(song.id, previous.id, false); true })
                            }
                            upcoming.getOrNull(index + 1)?.let { next ->
                                add(CustomAccessibilityAction(down) { player.moveUpcoming(song.id, next.id, true); true })
                            }
                        }
                        val active = drag
                        val hidden = active?.id == song.id
                        val rowModifier = if (hidden) {
                            Modifier.alpha(0f).semantics { hideFromAccessibility() }
                        } else if (active != null) {
                            Modifier.offset {
                                val dropIndex = list.layoutInfo.queueDrop(active, upcomingIDs)?.index ?: active.index
                                val lazyIndex = index + 1 // The header precedes the upcoming rows.
                                val displacement = when {
                                    lazyIndex in (active.index + 1)..dropIndex -> -active.height
                                    lazyIndex in dropIndex until active.index -> active.height
                                    else -> 0
                                }
                                IntOffset(0, displacement)
                            }
                        } else Modifier
                        Column(Modifier.then(rowModifier).fillMaxWidth().clip(shape).background(surface)) {
                            if (index > 0) HorizontalDivider(Modifier.padding(start = 70.dp), color = muted.copy(alpha = 0.20f))
                            SongRow(song, theme, onSelect = { player.selectQueued(song) }) {
                                Box(Modifier.size(handleSize).semantics {
                                    contentDescription = dragLabel
                                    customActions = actions
                                }, contentAlignment = Alignment.Center) { SoniqIcon(SoniqSymbol.Handle, muted, 16.dp) }
                            }
                        }
                    }
                    item("played") {
                        Row(Modifier.fillMaxWidth().padding(top = 16.dp, bottom = if (showsPlayed) 0.dp else 16.dp)
                            .clip(RoundedCornerShape(20.dp)).background(Color.White.copy(alpha = if (showsPlayed) 0.45f else 0.12f))
                            .border(1.dp, muted.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
                            .soniqClickable(shape = RoundedCornerShape(20.dp)) { showsPlayed = !showsPlayed }.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            QueueLabel(stringResource(R.string.played_queue, played.size), muted, Modifier.weight(1f))
                            SoniqIcon(if (showsPlayed) SoniqSymbol.Up else SoniqSymbol.Down, muted, 16.dp)
                        }
                    }
                    if (showsPlayed) itemsIndexed(played, key = { _, song -> song.id }) { _, song ->
                        SongRow(song, theme, onSelect = { player.selectQueued(song) })
                    }
                }
                drag?.let { active ->
                    indexed[active.id]?.let { song ->
                        val floatingShape = RoundedCornerShape(13.dp)
                        Box(Modifier.offset { IntOffset(0, (active.center - active.height / 2f).roundToInt()) }
                            .fillMaxWidth().shadow(7.dp, floatingShape).clip(floatingShape)
                            .background(if (soniq) Color(0xFFD5E7FC) else theme.background).semantics { hideFromAccessibility() }) {
                            SongRow(song, theme, onSelect = {}, interactive = false) {
                                Box(Modifier.size(handleSize), contentAlignment = Alignment.Center) {
                                    SoniqIcon(SoniqSymbol.Handle, muted, 16.dp)
                                }
                            }
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth().background(theme.bottomGlow.copy(alpha = 0.96f)).padding(horizontal = 26.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                QueueLabel(stringResource(R.string.on_device), blue)
                Box(Modifier.soniqClickable(enabled = upcoming.isNotEmpty(), role = Role.Button, onClick = player::clearUpcomingQueue)
                    .padding(vertical = 16.dp, horizontal = 6.dp)) {
                    QueueLabel(stringResource(R.string.clear_queue).uppercase(),
                        if (upcoming.isEmpty()) muted else if (soniq) Color(0xFFAF2335) else theme.accent)
                }
            }
        }
    }
}

@Composable
private fun QueueCurrent(song: Song?, candidates: List<String>, player: PlayerViewModel, theme: PlayerTheme) {
    val playback by player.playback.collectAsStateWithLifecycle()
    val soniq = theme.id == PlayerThemeID.soniq
    Row(Modifier.fillMaxWidth().background(if (soniq) Color(0xFF0D1A33) else theme.surface, RoundedCornerShape(21.dp)).padding(13.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(13.dp)) {
        Box(Modifier.size(58.dp).clip(RoundedCornerShape(10.dp))) {
            EmbeddedArtworkView(candidates, stringResource(R.string.current_artwork), placeholderWhileLoading = true) {
                SoniqOrbitArtwork()
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(song?.title ?: stringResource(R.string.no_song_selected), fontSize = 16.sp, lineHeight = 19.sp, color = Color.White,
                fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(song?.displayArtistName ?: stringResource(R.string.unknown_artist), color = if (soniq) Color(0xFFBACCE8) else theme.secondaryText,
                fontSize = 13.sp, lineHeight = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Box(Modifier.fillMaxWidth().padding(top = 3.dp)) {
                HorizontalDivider(thickness = 3.dp, color = Color.White.copy(alpha = 0.22f))
                HorizontalDivider(Modifier.fillMaxWidth(playback.progress), thickness = 3.dp, color = if (soniq) Color(0xFF59C4FC) else theme.accent)
            }
        }
        SoniqIcon(SoniqSymbol.Wave, if (soniq) Color(0xFF61C9FC) else theme.accent, 20.dp)
    }
}

@Composable
private fun QueueLabel(value: String, color: Color, modifier: Modifier = Modifier) {
    Text(value, modifier, color = color, fontSize = 10.sp, lineHeight = 13.sp, fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
}
