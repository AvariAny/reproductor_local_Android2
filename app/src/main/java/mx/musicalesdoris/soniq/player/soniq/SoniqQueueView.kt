package mx.musicalesdoris.soniq.player.soniq

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.musicalesdoris.soniq.R
import mx.musicalesdoris.soniq.library.CatalogSnapshot
import mx.musicalesdoris.soniq.library.Song
import mx.musicalesdoris.soniq.library.components.album.EmbeddedArtworkView
import mx.musicalesdoris.soniq.library.components.song.SoniqQueueSongRow
import mx.musicalesdoris.soniq.platform.media.MediaSessionConnection.Playback
import mx.musicalesdoris.soniq.player.PlayerViewModel
import mx.musicalesdoris.soniq.themes.PlayerTheme

private val ink = Color(0xFF121F38)
private val muted = Color(0xFF4A5C7D)
private val blue = Color(0xFF2157F5)
private val surface = Color.White.copy(alpha = 0.72f)

@Composable
internal fun SoniqQueueView(
    player: PlayerViewModel, playback: Playback, catalog: CatalogSnapshot, theme: PlayerTheme, onDismiss: () -> Unit
) {
    val indexed = remember(catalog) { catalog.songs.associateBy(Song::id) }
    val selected = indexed[playback.selectedSongID]
    val selectionIndex = playback.queueIDs.indexOf(playback.selectedSongID)
    val upcoming = if (selectionIndex >= 0) playback.queueIDs.drop(selectionIndex + 1).mapNotNull(indexed::get) else emptyList()
    val played = if (selectionIndex >= 0) playback.queueIDs.take(selectionIndex).mapNotNull(indexed::get) else emptyList()
    var showsPlayed by rememberSaveable { mutableStateOf(false) }
    var showOptions by remember { mutableStateOf(false) }
    val list = rememberLazyListState()
    var dropTarget by remember { mutableStateOf<String?>(null) }
    val upcomingIDs = remember(upcoming) { upcoming.map(Song::id).toHashSet() }
    Box(Modifier.fillMaxWidth().fillMaxHeight(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 520.dp).fillMaxWidth().fillMaxHeight()) {
            LazyColumn(Modifier.weight(1f).padding(horizontal = 22.dp), state = list) {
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
                            DropdownMenu(expanded = showOptions, onDismissRequest = { showOptions = false }) {
                                DropdownMenuItem(text = { Text(stringResource(R.string.shuffle)) }, onClick = {
                                    player.toggleShuffle()
                                    showOptions = false
                                })
                                DropdownMenuItem(text = { Text(stringResource(R.string.repeat_song)) }, onClick = {
                                    player.toggleRepeat()
                                    showOptions = false
                                })
                                DropdownMenuItem(text = { Text(stringResource(R.string.clear_queue)) }, enabled = upcoming.isNotEmpty(),
                                    onClick = {
                                        player.clearUpcomingQueue()
                                        showOptions = false
                                    })
                            }
                        }
                    }
                    QueueLabel(stringResource(R.string.now_playing), blue, Modifier.padding(bottom = 10.dp))
                    QueueCurrent(selected, selected?.let(catalog::artworkCandidates).orEmpty(), playback.progress)
                    Row(Modifier.fillMaxWidth().padding(start = 5.dp, top = 21.dp, bottom = 9.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        QueueLabel(stringResource(R.string.up_next, upcoming.size), muted, Modifier.weight(1f))
                        SoniqChromeButtonStyle(SoniqSymbol.Shuffle,
                            stringResource(if (playback.shufflesSongs) R.string.shuffle_off else R.string.shuffle_on),
                            if (playback.shufflesSongs) blue else ink, 36.dp, 17.dp, onClick = player::toggleShuffle)
                        SoniqChromeButtonStyle(if (playback.repeatsSong) SoniqSymbol.RepeatOne else SoniqSymbol.Repeat,
                            stringResource(if (playback.repeatsSong) R.string.repeat_off else R.string.repeat_on),
                            if (playback.repeatsSong) blue else ink, 36.dp, 17.dp, onClick = player::toggleRepeat)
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
                    Column(Modifier.fillMaxWidth().clip(shape)
                        .background(if (dropTarget == song.id) Color(0xFFD5E7FC) else surface)) {
                        if (index > 0) HorizontalDivider(Modifier.padding(start = 70.dp), color = muted.copy(alpha = 0.20f))
                        SoniqQueueSongRow(song, theme, onSelect = { player.selectQueued(song) }) {
                            Box(Modifier.size(48.dp).semantics {
                                contentDescription = dragLabel
                                customActions = actions
                            }.pointerInput(song.id, upcomingIDs, list) {
                                var y = 0f
                                var after = false
                                detectDragGesturesAfterLongPress(
                                    onDragStart = {
                                        val row = list.layoutInfo.visibleItemsInfo.firstOrNull { it.key == song.id }
                                        y = row?.let { it.offset + it.size / 2f } ?: 0f
                                        dropTarget = song.id
                                    },
                                    onDrag = { change, amount ->
                                        change.consume()
                                        y += amount.y
                                        val target = list.layoutInfo.visibleItemsInfo.firstOrNull {
                                            it.key in upcomingIDs && y >= it.offset && y < it.offset + it.size
                                        }
                                        dropTarget = target?.key as? String
                                        after = target != null && y >= target.offset + target.size / 2f
                                    },
                                    onDragEnd = {
                                        dropTarget?.takeIf { it != song.id }?.let { player.moveUpcoming(song.id, it, after) }
                                        dropTarget = null
                                    },
                                    onDragCancel = { dropTarget = null }
                                )
                            }, contentAlignment = Alignment.Center) { SoniqIcon(SoniqSymbol.Handle, muted, 16.dp) }
                        }
                    }
                }
                item("played") {
                    Row(Modifier.fillMaxWidth().padding(top = 16.dp, bottom = if (showsPlayed) 0.dp else 16.dp)
                        .clip(RoundedCornerShape(20.dp)).background(Color.White.copy(alpha = if (showsPlayed) 0.45f else 0.12f))
                        .border(1.dp, muted.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
                        .clickable(role = Role.Button) { showsPlayed = !showsPlayed }.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        QueueLabel(stringResource(R.string.played_queue, played.size), muted, Modifier.weight(1f))
                        SoniqIcon(if (showsPlayed) SoniqSymbol.Up else SoniqSymbol.Down, muted, 16.dp)
                    }
                }
                if (showsPlayed) itemsIndexed(played, key = { _, song -> song.id }) { _, song ->
                    SoniqQueueSongRow(song, theme, onSelect = { player.selectQueued(song) })
                }
            }
            Row(Modifier.fillMaxWidth().background(theme.bottomGlow.copy(alpha = 0.96f)).padding(horizontal = 26.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                QueueLabel(stringResource(R.string.on_device), blue)
                Box(Modifier.clickable(enabled = upcoming.isNotEmpty(), role = Role.Button, onClick = player::clearUpcomingQueue)
                    .padding(vertical = 16.dp, horizontal = 6.dp)) {
                    QueueLabel(stringResource(R.string.clear_queue).uppercase(),
                        if (upcoming.isEmpty()) muted else Color(0xFFAF2335))
                }
            }
        }
    }
}

@Composable
private fun QueueCurrent(song: Song?, candidates: List<String>, progress: Float) {
    Row(Modifier.fillMaxWidth().background(Color(0xFF0D1A33), RoundedCornerShape(21.dp)).padding(13.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(13.dp)) {
        Box(Modifier.size(58.dp).clip(RoundedCornerShape(10.dp))) {
            EmbeddedArtworkView(candidates, stringResource(R.string.current_artwork)) { SoniqOrbitArtwork() }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(song?.title ?: stringResource(R.string.no_song_selected), fontSize = 16.sp, lineHeight = 19.sp, color = Color.White,
                fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(song?.artistName ?: stringResource(R.string.unknown_artist), color = Color(0xFFBACCE8),
                fontSize = 13.sp, lineHeight = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Box(Modifier.fillMaxWidth().padding(top = 3.dp)) {
                HorizontalDivider(thickness = 3.dp, color = Color.White.copy(alpha = 0.22f))
                HorizontalDivider(Modifier.fillMaxWidth(progress), thickness = 3.dp, color = Color(0xFF59C4FC))
            }
        }
        SoniqIcon(SoniqSymbol.Wave, Color(0xFF61C9FC), 20.dp)
    }
}

@Composable
private fun QueueLabel(value: String, color: Color, modifier: Modifier = Modifier) {
    Text(value, modifier, color = color, fontSize = 10.sp, lineHeight = 13.sp, fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
}
