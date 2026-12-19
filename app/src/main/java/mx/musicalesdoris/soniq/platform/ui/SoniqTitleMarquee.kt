package mx.musicalesdoris.soniq.platform.ui

import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.foundation.MarqueeSpacing
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState

internal val LocalTitleMarqueeEnabled = compositionLocalOf { true }

@Composable
internal fun TitleMarqueePolicy(content: @Composable () -> Unit) {
    val resolver = LocalContext.current.contentResolver
    fun animationsEnabled() = Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
    var enabled by remember(resolver) { mutableStateOf(animationsEnabled()) }
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    DisposableEffect(resolver) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) { enabled = animationsEnabled() }
        }
        resolver.registerContentObserver(Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE), false, observer)
        enabled = animationsEnabled()
        onDispose { resolver.unregisterContentObserver(observer) }
    }
    CompositionLocalProvider(LocalTitleMarqueeEnabled provides
        (enabled && lifecycle.isAtLeast(Lifecycle.State.RESUMED)), content = content)
}

@Composable
internal fun Modifier.soniqTitleMarquee(enabled: Boolean = true): Modifier {
    if (!enabled || !LocalTitleMarqueeEnabled.current) return this
    var visible by remember { mutableStateOf(false) }
    val observed = onGloballyPositioned { visible = !it.boundsInWindow().isEmpty }
    return if (visible) observed.basicMarquee(
        iterations = Int.MAX_VALUE, initialDelayMillis = 1_400, repeatDelayMillis = 1_200,
        velocity = 26.dp, spacing = MarqueeSpacing(32.dp)
    ) else observed
}

/** Preserve wrapping and its measured height for titles with a two-line layout. */
@Composable
internal fun SoniqTwoLineTitle(title: String, color: Color, style: TextStyle) {
    if (!LocalTitleMarqueeEnabled.current) {
        Text(title, color = color, style = style, maxLines = 2, overflow = TextOverflow.Ellipsis)
        return
    }
    BoxWithConstraints {
        val layout = rememberTextMeasurer().measure(title, style, TextOverflow.Ellipsis,
            maxLines = 2, constraints = Constraints(maxWidth = constraints.maxWidth))
        if (layout.hasVisualOverflow) {
            val height = with(LocalDensity.current) { layout.size.height.toDp() }
            Box(Modifier.fillMaxWidth().height(height), contentAlignment = Alignment.Center) {
                key(title) {
                    Text(title, Modifier.fillMaxWidth().soniqTitleMarquee(), color = color, style = style,
                        maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                }
            }
        } else {
            Text(title, color = color, style = style, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}
