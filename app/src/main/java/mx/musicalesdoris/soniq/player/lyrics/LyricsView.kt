package mx.musicalesdoris.soniq.player.lyrics

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.ResolvedTextDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import mx.musicalesdoris.soniq.R
import mx.musicalesdoris.soniq.library.models.LyricsImportResult
import mx.musicalesdoris.soniq.platform.ui.SoniqPageSheet
import mx.musicalesdoris.soniq.player.PlayerViewModel
import mx.musicalesdoris.soniq.player.views.soniq.SoniqIcon
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun LyricsEntryCard(theme: PlayerTheme, hasLyrics: Boolean, plain: Boolean, soniq: Boolean, onClick: () -> Unit) {
    val title = when {
        plain -> R.string.lyrics_title
        soniq || hasLyrics -> R.string.lyrics_entry
        else -> R.string.lyrics_add_lrc
    }
    val subtitle = when {
        plain -> R.string.lyrics_entry_plain
        hasLyrics -> R.string.lyrics_entry_ready
        else -> R.string.lyrics_add_lrc
    }
    val shape = RoundedCornerShape(if (soniq) 18.dp else 22.dp)
    Row(
        Modifier.fillMaxWidth().heightIn(min = if (soniq) 72.dp else 68.dp).clip(shape)
            .background(theme.surface).clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = if (soniq) 17.dp else 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        SoniqIcon(SoniqSymbol.Quote, theme.accent, 22.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(title),
                color = theme.primaryText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            if (soniq) Text(stringResource(subtitle),
                color = theme.secondaryText, fontSize = 11.sp)
        }
        SoniqIcon(SoniqSymbol.Right, theme.secondaryText, 19.dp)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LyricsView(player: PlayerViewModel, theme: PlayerTheme, onDismiss: () -> Unit) {
    val playback by player.playback.collectAsStateWithLifecycle()
    val selection by player.lyrics.lyricSelection.collectAsStateWithLifecycle()
    val loaded by player.lyrics.loadedLyrics.collectAsStateWithLifecycle()
    val output by player.lyrics.outputOffset.collectAsStateWithLifecycle()
    val songID = playback.selectedSongID
    val record = selection.record.takeIf { selection.songID == songID }
    val current = loaded?.takeIf { it.matches(songID, record?.revision) && record?.digest != null }
    val hasLyrics = record?.digest != null
    val hasTiming = current?.lyrics?.lines?.isNotEmpty() == true
    val scope = rememberCoroutineScope()
    var pendingSong by rememberSaveable { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<Int?>(null) }
    var adjusting by rememberSaveable(songID) { mutableStateOf(false) }

    fun runAction(action: suspend () -> LyricsImportResult) {
        if (busy) return
        busy = true
        error = null
        scope.launch {
            try {
                error = errorMessage(action())
            } finally {
                busy = false
            }
        }
    }

    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        val target = pendingSong
        pendingSong = null
        if (uri != null && target != null) runAction { player.lyrics.importLyrics(target, uri) }
    }
    val pick = {
        if (songID != null && pendingSong == null && !busy) {
            pendingSong = songID
            try {
                // Several document providers report LRC as text/plain or application/octet-stream.
                importer.launch(arrayOf("*/*"))
            } catch (_: android.content.ActivityNotFoundException) {
                pendingSong = null
                error = R.string.lyrics_unavailable
            }
        }
    }
    val timing = LyricsTiming(record?.offsetMs ?: 0, output.milliseconds)
    SoniqPageSheet(title = stringResource(R.string.lyrics_title), theme = theme, onClose = onDismiss,
        closeLabel = stringResource(R.string.lyrics_close),
        action = {
            TextButton(onClick = pick, enabled = songID != null && !busy) {
                Text(stringResource(if (hasLyrics) R.string.lyrics_replace else R.string.lyrics_add),
                    color = theme.accent)
            }
        }
    ) {
        if (hasTiming) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                TextButton(onClick = { adjusting = true }, enabled = !busy) {
                    Text(stringResource(R.string.lyrics_sync), color = theme.accent)
                }
            }
        }
        error?.let {
            Text(stringResource(it), Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                .semantics { liveRegion = LiveRegionMode.Polite }, color = theme.primaryText)
        }
        when {
            songID != null && current?.lyrics != null -> key(songID, current.revision) {
                val text = current.lyrics.plainText
                if (text == null) {
                    LyricsLines(current.lyrics, songID, playback.isPlaying, playback.currentTime, playback.duration,
                        timing, player, theme, Modifier.weight(1f))
                } else {
                    LazyColumn(Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 28.dp, vertical = 24.dp)) {
                        items(current.lyrics.plainBlocks) { block ->
                            Text(block, color = theme.primaryText, fontSize = 21.sp, lineHeight = 29.sp,
                                modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth())
                        }
                    }
                }
            }
            busy || songID != null && (selection.songID != songID || hasLyrics && current == null) ->
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = theme.accent)
                }
            else -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(Modifier.verticalScroll(rememberScrollState()).padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SoniqIcon(SoniqSymbol.Quote, theme.accent, 36.dp)
                    Text(stringResource(if (hasLyrics) R.string.lyrics_unavailable else R.string.lyrics_empty),
                        color = theme.primaryText, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Text(stringResource(R.string.lyrics_hint), color = theme.secondaryText, textAlign = TextAlign.Center)
                    OutlinedButton(onClick = pick, enabled = songID != null) {
                        Text(stringResource(R.string.lyrics_choose), color = theme.accent)
                    }
                }
            }
        }
    }

    if (adjusting && songID != null && hasTiming) {
        LyricsOffsetDialog(timing, output.key != null, theme, busy, onDismiss = { adjusting = false }) { byOutput, delta ->
            val routeKey = output.key
            if (!byOutput || routeKey != null) runAction {
                if (byOutput && routeKey != null) player.lyrics.changeOutputLyricsOffset(routeKey, delta)
                else player.lyrics.changeSongLyricsOffset(songID, delta)
            }
        }
    }

}

@Composable
private fun LyricsLines(
    lyrics: LRCLyrics, songID: String, playing: Boolean, playbackPosition: Long, duration: Long?,
    timing: LyricsTiming, player: PlayerViewModel, theme: PlayerTheme, modifier: Modifier
) {
    val position = remember { mutableLongStateOf(player.lyrics.lyricsPosition(songID) ?: playbackPosition) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(songID, playing, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            if (playing) {
                while (true) {
                    player.lyrics.lyricsPosition(songID)?.let { position.longValue = it }
                    delay(33)
                }
            }
        }
    }
    LaunchedEffect(playing, playbackPosition) {
        if (!playing) position.longValue = player.lyrics.lyricsPosition(songID) ?: playbackPosition
    }
    val active by remember(lyrics, timing) {
        derivedStateOf { lyrics.activeIndex(timing.lyricTime(position.longValue)) }
    }
    val state = rememberLazyListState()
    val dragging by state.interactionSource.collectIsDraggedAsState()
    LaunchedEffect(active) {
        if (active >= 0 && !dragging) {
            val info = state.layoutInfo
            val itemHeight = info.visibleItemsInfo.firstOrNull { it.index == active }?.size ?: 0
            val center = (info.viewportSize.height - itemHeight).coerceAtLeast(0) / 2
            state.animateScrollToItem(active, -center)
        }
    }
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            Modifier.widthIn(max = 520.dp).fillMaxWidth().fillMaxHeight(), state = state,
            contentPadding = PaddingValues(horizontal = 28.dp, vertical = 70.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            itemsIndexed(lyrics.lines, key = { _, line -> line.id }) { index, line ->
                val current = index == active
                KaraokeLyricLine(
                    line, current, index < active, theme,
                    highlight = { lyrics.highlightedLength(index, timing.lyricTime(position.longValue), duration) },
                    onSeek = { player.lyrics.seekToLyric(songID, line.timeMs) }
                )
            }
        }
    }
}

@Composable
private fun KaraokeLyricLine(
    line: LyricLine, active: Boolean, past: Boolean, theme: PlayerTheme,
    highlight: () -> Float, onSeek: () -> Unit
) {
    val text = line.text.ifEmpty { "♪" }
    val seekLabel = stringResource(R.string.lyrics_seek_to)
    val activeLabel = stringResource(R.string.lyrics_active)
    val shape = RoundedCornerShape(4.dp)
    Box(Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(shape)
        .clickable(role = Role.Button, onClickLabel = seekLabel, onClick = onSeek)
        .semantics { if (active) stateDescription = activeLabel }) {
        Text(text, Modifier.fillMaxWidth(), fontSize = 25.sp, lineHeight = 30.sp, fontWeight = FontWeight.SemiBold,
            color = theme.secondaryText.copy(alpha = when { active -> 0.65f; past -> 0.5f; else -> 1f }))
        if (active) {
            var layout by remember(text) { mutableStateOf<TextLayoutResult?>(null) }
            val mask = remember { Path() }
            Text(text, Modifier.fillMaxWidth().clearAndSetSemantics {}.drawWithContent {
                val measured = layout ?: return@drawWithContent
                val progress = highlight()
                mask.reset()
                for (row in 0 until measured.lineCount) {
                    val start = measured.getLineStart(row)
                    val end = measured.getLineEnd(row, visibleEnd = true)
                    val fraction = if (line.words.isNotEmpty()) {
                        (progress - start) / (end - start).coerceAtLeast(1)
                    } else {
                        progress / line.text.length.coerceAtLeast(1) * measured.lineCount - row
                    }.coerceIn(0f, 1f)
                    if (fraction == 0f) continue
                    val left = measured.getLineLeft(row)
                    val right = measured.getLineRight(row)
                    val width = (right - left) * fraction
                    val rtl = measured.getParagraphDirection(start.coerceAtMost(text.lastIndex)) == ResolvedTextDirection.Rtl
                    mask.addRect(Rect(if (rtl) right - width else left, measured.getLineTop(row),
                        if (rtl) right else left + width, measured.getLineBottom(row)))
                }
                clipPath(mask) { this@drawWithContent.drawContent() }
            }, color = theme.accent, fontSize = 25.sp, lineHeight = 30.sp, fontWeight = FontWeight.SemiBold,
                onTextLayout = { layout = it })
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LyricsOffsetDialog(
    timing: LyricsTiming, hasOutputKey: Boolean, theme: PlayerTheme, busy: Boolean,
    onDismiss: () -> Unit, onAdjust: (Boolean, Int?) -> Unit
) {
    var forOutput by rememberSaveable { mutableStateOf(false) }
    val offset = if (forOutput) timing.outputOffsetMs else timing.songOffsetMs
    val enabled = !busy && (!forOutput || hasOutputKey)
    val signed = if (offset > 0) "+$offset" else offset.toString()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.lyrics_sync)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !forOutput, onClick = { forOutput = false },
                        label = { Text(stringResource(R.string.lyrics_this_song)) })
                    FilterChip(selected = forOutput, onClick = { forOutput = true },
                        label = { Text(stringResource(R.string.lyrics_output)) })
                }
                Text(stringResource(R.string.lyrics_offset_ms, signed),
                    fontFamily = FontFamily.Monospace, fontSize = 32.sp, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onAdjust(forOutput, -LyricsTiming.STEP_MS) }, enabled = enabled) {
                        Text(stringResource(R.string.lyrics_earlier), color = theme.accent)
                    }
                    OutlinedButton(onClick = { onAdjust(forOutput, LyricsTiming.STEP_MS) }, enabled = enabled) {
                        Text(stringResource(R.string.lyrics_later), color = theme.accent)
                    }
                }
                TextButton(onClick = { onAdjust(forOutput, null) }, enabled = enabled && offset != 0) {
                    Text(stringResource(R.string.lyrics_reset), color = theme.accent)
                }
                Text(stringResource(if (forOutput && !hasOutputKey) R.string.lyrics_unknown_output else R.string.lyrics_offsets_hint))
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.lyrics_close)) } }
    )
}

private fun errorMessage(result: LyricsImportResult): Int? = when (result) {
    LyricsImportResult.SAVED, LyricsImportResult.UNCHANGED -> null
    LyricsImportResult.INVALID -> R.string.lyrics_invalid
    LyricsImportResult.TOO_LARGE -> R.string.lyrics_too_large
    LyricsImportResult.UNAVAILABLE -> R.string.lyrics_unavailable
    LyricsImportResult.SONG_REMOVED -> R.string.lyrics_song_removed
}
