package com.kalico.app.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.kalico.app.care.CareEngine
import com.kalico.app.ui.theme.Ink
import com.kalico.app.ui.theme.Kalico
import kotlin.math.roundToInt

// ---- Drawing: flat shapes with an ink outline -------------------------------------------------------------------

fun DrawScope.inkRect(fill: Color, x: Float, y: Float, w: Float, h: Float, corner: Float, stroke: Float = 2f, ink: Color = Ink) {
    val radius = CornerRadius(corner)
    drawRoundRect(fill, Offset(x, y), Size(w, h), radius)
    drawRoundRect(ink, Offset(x, y), Size(w, h), radius, style = Stroke(stroke))
}

fun DrawScope.inkOval(fill: Color, cx: Float, cy: Float, rx: Float, ry: Float, stroke: Float = 2f, ink: Color = Ink) {
    drawOval(fill, Offset(cx - rx, cy - ry), Size(rx * 2, ry * 2))
    drawOval(ink, Offset(cx - rx, cy - ry), Size(rx * 2, ry * 2), style = Stroke(stroke))
}

fun DrawScope.inkPath(fill: Color, path: Path, stroke: Float = 2f, ink: Color = Ink) {
    drawPath(path, fill)
    drawPath(path, ink, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

/** The striped rug, as an ellipse: the cats' place in the room and on the other screens. */
fun DrawScope.drawRug(cx: Float, cy: Float, rx: Float, ry: Float, unit: Float, bands: Int = 3) {
    val red = Color(0xFFB93A2E)
    fun band(fx: Float, fy: Float, color: Color, width: Float, dashed: Boolean = false) = drawOval(
        color,
        Offset(cx - rx * fx, cy - ry * fy),
        Size(rx * fx * 2, ry * fy * 2),
        style = Stroke(
            width * unit,
            cap = StrokeCap.Round,
            pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(6 * unit, 5 * unit)) else null,
        ),
    )
    inkOval(Color(0xFFEDE4D0), cx, cy, rx, ry, 2 * unit)
    band(0.90f, 0.80f, red, if (bands == 3) 4f else 3f)
    if (bands >= 2) band(0.77f, 0.62f, Color(0xFF3F6B4A), 3f)
    if (bands >= 3) band(0.63f, 0.45f, red, 2f, dashed = true)
}

// ---- Cards and lines --------------------------------------------------------------------------------------------

/** A flat card with an outline. */
fun Modifier.inkCard(fill: Color, line: Color, corner: Dp = 18.dp, stroke: Dp = 2.dp) = drawBehind {
    val s = stroke.toPx()
    val radius = corner.toPx().coerceAtMost(size.minDimension / 2)
    inkRect(fill, s / 2, s / 2, size.width - s, size.height - s, radius - s / 2, s, line)
}

fun Modifier.dashedBorder(color: Color, corner: Dp = 18.dp) = drawBehind {
    val s = 2.dp.toPx()
    drawRoundRect(
        color,
        Offset(s / 2, s / 2),
        Size(size.width - s, size.height - s),
        CornerRadius(corner.toPx()),
        style = Stroke(s, cap = StrokeCap.Round, pathEffect = dashes()),
    )
}

@Composable
fun DashedLine(modifier: Modifier = Modifier, color: Color = Kalico.colors.line) {
    Canvas(modifier.height(2.dp)) {
        drawLine(
            color,
            Offset(1.dp.toPx(), size.height / 2),
            Offset(size.width - 1.dp.toPx(), size.height / 2),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
            pathEffect = dashes(),
        )
    }
}

private fun DrawScope.dashes() = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx()))

// ---- Buttons ----------------------------------------------------------------------------------------------------

/**
 * A button with a solid bottom edge. It sinks onto that edge while pressed, and stays down when [selected].
 *
 * @param selected null for a plain button; true or false for one of a group where one is chosen.
 */
@Composable
fun RaisedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean? = null,
    role: Role = if (selected == null) Role.Button else Role.RadioButton,
    corner: Dp = 18.dp,
    edge: Dp = 4.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = Kalico.colors
    val touch = remember { MutableInteractionSource() }
    val pressed by touch.collectIsPressedAsState()
    val down by animateFloatAsState(
        if (pressed || selected == true) 1f else 0f,
        tween(if (pressed) 80 else 120),
        label = "press",
    )
    val click = if (selected == null) {
        Modifier.clickable(touch, indication = null, role = role, onClick = onClick)
    } else {
        Modifier.selectable(selected, touch, indication = null, role = role, onClick = onClick)
    }
    Box(
        modifier
            .then(click)
            .drawBehind {
                val e = edge.toPx()
                val s = (if (selected == true) 2.5.dp else 2.dp).toPx()
                val h = size.height - e
                val radius = corner.toPx().coerceAtMost(h / 2)
                if (down < 1f) drawRoundRect(colors.line, Offset(0f, e), Size(size.width, h), CornerRadius(radius))
                inkRect(
                    if (selected == true) colors.selected else colors.card,
                    s / 2, s / 2 + e * down, size.width - s, h - s, radius - s / 2, s, colors.line,
                )
            }
            .padding(bottom = edge)
            .offset { IntOffset(0, (edge.toPx() * down).roundToInt()) },
        contentAlignment = Alignment.Center,
        content = content,
    )
}

// ---- Need rings -------------------------------------------------------------------------------------------------

/** How well one need is doing: a ring that fills clockwise from the top, around the need's icon. */
@Composable
fun NeedRing(icon: KIcon, label: String, value: Float, size: Dp, modifier: Modifier = Modifier) {
    val colors = Kalico.colors
    val filled by animateFloatAsState(value / CareEngine.MAX, tween(600), label = label)
    val color = when {
        value >= 60f -> colors.needOk
        value >= CareEngine.WANT_THRESHOLD -> colors.needMid
        else -> colors.needLow
    }
    Canvas(
        modifier
            .size(size)
            .semantics { contentDescription = "$label ${value.roundToInt()}%" },
    ) {
        val u = this.size.width / 44f
        val stroke = 5 * u
        val at = Offset(4 * u, 4 * u)
        val ring = Size(36 * u, 36 * u)
        drawOval(colors.track, at, ring, style = Stroke(stroke))
        drawArc(color, -90f, 360f * filled.coerceIn(0f, 1f), useCenter = false, at, ring, style = Stroke(stroke, cap = StrokeCap.Round))
        drawIcon(icon, colors.iconInk, colors.card, Offset(11 * u, 11 * u), 22 * u)
    }
}
