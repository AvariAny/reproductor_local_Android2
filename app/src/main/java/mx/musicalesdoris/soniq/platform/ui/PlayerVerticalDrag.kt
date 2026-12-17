package mx.musicalesdoris.soniq.platform.ui

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private val settleDistance = 96.dp
private val minimumFlingDistance = 24.dp
private val settleVelocity = 650.dp

internal fun completesPlayerDrag(distanceDp: Float, velocityDp: Float): Boolean =
    distanceDp >= settleDistance.value || (distanceDp >= minimumFlingDistance.value && velocityDp >= settleVelocity.value)

internal class PlayerDragMotion(private val scope: CoroutineScope) {
    var distance by mutableFloatStateOf(0f)
        private set
    private var animation: Job? = null

    fun dragTo(pixels: Float) {
        animation?.cancel()
        distance = pixels
    }

    fun settle(target: Float = 0f, velocity: Float = 0f, onEnd: () -> Unit = {}) {
        animation?.cancel()
        animation = scope.launch {
            animate(distance, target, initialVelocity = velocity, animationSpec = tween(210)) { value, _ ->
                distance = value
            }
            onEnd()
        }
    }
}

@Composable
internal fun rememberPlayerDragMotion(): PlayerDragMotion {
    val scope = rememberCoroutineScope()
    return remember(scope) { PlayerDragMotion(scope) }
}

@Composable
internal fun Modifier.playerVerticalDrag(
    down: Boolean,
    motion: PlayerDragMotion,
    startRegion: (() -> Rect?)? = null,
    onComplete: (Float, Float) -> Unit
): Modifier {
    val complete by rememberUpdatedState(onComplete)
    val region by rememberUpdatedState(startRegion)
    val coordinates = remember { mutableStateOf<LayoutCoordinates?>(null) }
    val density = LocalDensity.current.density
    val pass = if (startRegion == null) PointerEventPass.Main else PointerEventPass.Initial
    return onGloballyPositioned { coordinates.value = it }.pointerInput(down, density, motion, pass) {
        // Keep distance independent of the graphics layer moving the gesture surface.
        fun windowPoint(position: Offset): Offset =
            coordinates.value?.takeIf { it.isAttached }?.localToWindow(position) ?: position
        val direction = if (down) 1f else -1f
        val slop = viewConfiguration.touchSlop
        awaitEachGesture {
            val first = awaitFirstDown(requireUnconsumed = false, pass = pass)
            val start = windowPoint(first.position)
            val bounds = region
            if (bounds != null && bounds()?.contains(start) != true) return@awaitEachGesture
            var dragging = false
            var settled = false
            val velocity = VelocityTracker()
            velocity.addPosition(first.uptimeMillis, Offset.Zero)
            try {
                while (true) {
                    val changes = awaitPointerEvent(pass).changes
                    val change = changes.firstOrNull { it.id == first.id } ?: break
                    if (change.isConsumed || changes.any { it.id != first.id && it.pressed }) break
                    val path = windowPoint(change.position) - start
                    val travel = path.y * direction
                    velocity.addPosition(change.uptimeMillis, path)
                    if (!change.pressed) {
                        if (dragging) {
                            change.consume()
                            val speed = velocity.calculateVelocity().y * direction
                            val distance = (travel - slop).coerceAtLeast(0f)
                            motion.dragTo(distance)
                            if (completesPlayerDrag(distance / density, speed / density)) {
                                complete(distance, speed.coerceAtLeast(0f))
                                settled = true
                            }
                        }
                        break
                    }
                    if (!dragging && path.getDistance() >= slop) {
                        if (travel <= 0f || travel < abs(path.x) * 1.25f) break
                        dragging = true
                    }
                    if (dragging) {
                        change.consume()
                        motion.dragTo((travel - slop).coerceAtLeast(0f))
                    }
                }
            } finally {
                if (dragging && !settled) motion.settle()
            }
        }
    }
}
