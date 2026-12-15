package mx.musicalesdoris.soniq.platform.ui

import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.HoverInteraction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.withSaveLayer
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

internal fun Modifier.soniqClickable(
    enabled: Boolean = true,
    role: Role = Role.Button,
    onClickLabel: String? = null,
    shape: Shape = RoundedCornerShape(8.dp),
    pressedAlpha: Float = 0.84f,
    focusColor: Color = Color(0xFF2157F5),
    onClick: () -> Unit
): Modifier = clickable(
    interactionSource = null,
    indication = SoniqPressIndication(shape, pressedAlpha, focusColor),
    enabled = enabled,
    role = role,
    onClickLabel = onClickLabel,
    onClick = onClick
)

private data class SoniqPressIndication(val shape: Shape, val alpha: Float, val focusColor: Color) :
    IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode =
        object : Modifier.Node(), DrawModifierNode {
            private val paint = Paint().apply { alpha = this@SoniqPressIndication.alpha }
            private var pressed = false
            private var hovered = false
            private var focused = false

            override fun onAttach() {
                coroutineScope.launch {
                    interactionSource.interactions.collect { interaction ->
                        when (interaction) {
                            is PressInteraction.Press -> pressed = true
                            is PressInteraction.Release, is PressInteraction.Cancel -> pressed = false
                            is HoverInteraction.Enter -> hovered = true
                            is HoverInteraction.Exit -> hovered = false
                            is FocusInteraction.Focus -> focused = true
                            is FocusInteraction.Unfocus -> focused = false
                        }
                        invalidateDraw()
                    }
                }
            }

            override fun onDetach() {
                pressed = false
                hovered = false
                focused = false
            }

            override fun ContentDrawScope.draw() {
                if (pressed) {
                    // Chrome casts its shadow outside the hit area. Include it in the opacity layer.
                    val bounds = Rect(Offset.Zero, size).inflate(16.dp.toPx())
                    drawContext.canvas.withSaveLayer(bounds, paint) { drawContent() }
                } else drawContent()
                if (focused || hovered) {
                    drawOutline(
                        shape.createOutline(size, layoutDirection, this),
                        focusColor.copy(alpha = if (focused) 0.9f else 0.48f),
                        style = Stroke(if (focused) 3.dp.toPx() else 2.dp.toPx())
                    )
                }
            }
        }
}
