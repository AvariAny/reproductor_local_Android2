package mx.musicalesdoris.soniq.player.views

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.R
import mx.musicalesdoris.soniq.library.models.DurationText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PlaybackProgressSlider(currentTime: Long, duration: Long?, color: Color, onSeek: (Long) -> Unit) {
    val maximum = duration?.takeIf { it > 0 }?.toFloat() ?: 1f
    var scrubbing by remember(duration) { mutableStateOf<Float?>(null) }
    val label = stringResource(R.string.song_progress)
    Slider(
        value = scrubbing ?: currentTime.toFloat().coerceIn(0f, maximum),
        onValueChange = { value ->
            scrubbing = value
            onSeek(value.toLong())
        },
        onValueChangeFinished = { scrubbing = null },
        modifier = Modifier.fillMaxWidth().height(40.dp).semantics { contentDescription = label + ", " + playbackTimeString(currentTime) + ", " + remainingLabel(currentTime, duration) },
        valueRange = 0f..maximum,
        enabled = duration != null && duration > 0,
        thumb = { Box(Modifier.size(12.dp)) },
        track = { state ->
            Box(Modifier.fillMaxWidth().height(5.dp).drawBehind {
                val geometry = playbackSliderGeometry(size.width, size.height, state.value / maximum,
                    layoutDirection == LayoutDirection.Rtl)
                val radius = size.height / 2f
                drawRoundRect(color.copy(alpha = 0.25f), cornerRadius = CornerRadius(radius))
                if (geometry.playedWidth > 0f) {
                    drawRoundRect(
                        color, Offset(geometry.playedStart, 0f), Size(geometry.playedWidth, size.height),
                        CornerRadius(radius.coerceAtMost(geometry.playedWidth / 2f))
                    )
                }
                // Draw all three shapes in track coordinates. The Material thumb slot keeps the original hit geometry.
                drawCircle(color, 12.dp.roundToPx() / 2f, geometry.thumbCenter)
            })
        }
    )
}

internal data class PlaybackSliderGeometry(val playedStart: Float, val playedWidth: Float, val thumbCenter: Offset)

internal fun playbackSliderGeometry(width: Float, height: Float, fraction: Float, rtl: Boolean): PlaybackSliderGeometry {
    val played = width * fraction.coerceIn(0f, 1f)
    val start = if (rtl) width - played else 0f
    return PlaybackSliderGeometry(start, played, Offset(if (rtl) start else played, height / 2f))
}

internal fun playbackTimeString(ms: Long?) = DurationText.clock(ms)
