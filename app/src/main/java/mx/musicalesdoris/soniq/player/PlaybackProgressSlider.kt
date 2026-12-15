package mx.musicalesdoris.soniq.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PlaybackProgressSlider(currentTime: Long, duration: Long?, color: Color, onSeek: (Long) -> Unit) {
    val maximum = duration?.takeIf { it > 0 }?.toFloat() ?: 1f
    var scrubbing by remember(duration) { mutableStateOf<Float?>(null) }
    val label = stringResource(R.string.song_progress)
    val start = if (LocalLayoutDirection.current == LayoutDirection.Ltr) Alignment.CenterStart else Alignment.CenterEnd
    Slider(
        value = scrubbing ?: currentTime.toFloat().coerceIn(0f, maximum),
        onValueChange = { value ->
            scrubbing = value
            onSeek(value.toLong())
        },
        onValueChangeFinished = { scrubbing = null },
        modifier = Modifier.fillMaxWidth().height(40.dp).semantics { contentDescription = label },
        valueRange = 0f..maximum,
        enabled = duration != null && duration > 0,
        thumb = { Box(Modifier.size(12.dp).background(color, CircleShape)) },
        track = { state ->
            Box(Modifier.fillMaxWidth().height(5.dp).clip(CircleShape).background(color.copy(alpha = 0.25f))) {
                Box(Modifier.align(start).fillMaxWidth((state.value / maximum).coerceIn(0f, 1f))
                    .height(5.dp).background(color, CircleShape))
            }
        }
    )
}

internal fun playbackTimeString(ms: Long): String {
    val seconds = ms.coerceAtLeast(0) / 1_000
    return (seconds / 60).toString() + ":" + (seconds % 60).toString().padStart(2, '0')
}
