package com.kalico.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp
import com.kalico.app.ui.theme.Kalico

private val Red = Color(0xFFD9574A)
private val Yellow = Color(0xFFF2C45A)
private val Bubble = Color(0xFFDCEFF7)
private val Skin = Color(0xFFF6D9B0)
private val Kibble = Color(0xFFA87745)

/** Stands for "the colour of the card behind the icon". */
private val CardFill = Color.Unspecified

/** One shape of an icon: SVG path data on a 24 x 24 grid, with a flat fill (null = none) and an ink outline. */
internal class Layer(
    data: String,
    val fill: Color? = null,
    val stroke: Float = 2f,
    val cap: StrokeCap = StrokeCap.Round,
    val rotate: Float = 0f,
    val pivot: Offset = Offset.Zero,
    /** Filled with the ink colour, without an outline. */
    val solid: Boolean = false,
) {
    val path: Path by lazy { PathParser().parsePathString(data).toPath() }
}

private fun circle(cx: Float, cy: Float, r: Float) = oval(cx, cy, r, r)

private fun oval(cx: Float, cy: Float, rx: Float, ry: Float) =
    "M${cx - rx} ${cy}a$rx $ry 0 1 0 ${rx * 2} 0a$rx $ry 0 1 0 ${-rx * 2} 0z"

private fun rect(x: Float, y: Float, w: Float, h: Float, r: Float) =
    "M${x + r} ${y}h${w - 2 * r}a$r $r 0 0 1 $r ${r}v${h - 2 * r}a$r $r 0 0 1 ${-r} ${r}h${-(w - 2 * r)}" +
        "a$r $r 0 0 1 ${-r} ${-r}v${-(h - 2 * r)}a$r $r 0 0 1 $r ${-r}z"

/** The app's own drawn icons. They match the ones in design/mockup.html. */
enum class KIcon(internal vararg val layers: Layer) {
    HAND(
        Layer(
            "M8 21c-2.5 -2 -3.5 -5 -3.5 -8V8.5a1.6 1.6 0 0 1 3.2 0V5a1.6 1.6 0 0 1 3.2 0V4.5a1.6 1.6 0 0 1 3.2 0V6" +
                "a1.6 1.6 0 0 1 3.2 0v5.5c1.6 -1.6 4 -0.6 3.3 1.4L17.2 17.5c-0.5 1.4 -1.5 2.6 -2.9 3.5z",
            Skin,
        ),
        Layer("M7.7 8.5V12M10.9 5v7M14.1 6v6"),
    ),
    BOWL(
        Layer(circle(8f, 9f, 1.8f), Kibble),
        Layer(circle(12f, 7.5f, 1.8f), Kibble),
        Layer(circle(16f, 9f, 1.8f), Kibble),
        Layer("M3 12h18l-2.2 7.2a1.5 1.5 0 0 1 -1.4 1H6.6a1.5 1.5 0 0 1 -1.4 -1z", Red),
    ),
    SPONGE(
        Layer(rect(3f, 11f, 15f, 9.5f, 3f), Yellow),
        Layer("M7 14.5h0.01M11 16.5h0.01M14 14h0.01"),
        Layer(circle(17.5f, 6f, 2.5f), Bubble),
        Layer(circle(11.5f, 6.5f, 1.5f), Bubble),
        Layer(circle(21f, 10.5f, 1.3f), Bubble),
    ),
    YARN(
        Layer(circle(11f, 12f, 8f), Red),
        Layer("M5.5 8.5c4 1 8.5 4 10.5 9M3.5 13c4 0 7.5 3 8.5 7M9 4.5c4 1 8.5 5 9.5 9.5M17.5 17.5c2 2 3.5 0.5 5 2.5"),
    ),
    MOON(Layer("M19.5 14.5A8 8 0 0 1 9.5 4.5a8 8 0 1 0 10 10z", Yellow)),
    HOME(
        Layer("M5.5 10.5V20h13v-9.5L12 5z", CardFill),
        Layer("M2.5 12L12 4l9.5 8"),
        Layer("M10 20v-5.5h4V20z", Red),
    ),
    PHOTO(
        Layer(rect(6.5f, 3.5f, 15f, 13f, 1.5f), CardFill, rotate = 8f, pivot = Offset(14f, 10f)),
        Layer(rect(2.5f, 6.5f, 16f, 14f, 1.5f), CardFill),
        Layer(circle(7.5f, 11f, 1.6f), Yellow),
        Layer("M3 18l4.5 -3.5l3.5 2.5l3 -2l4 3"),
    ),
    GEAR(
        Layer(
            "M12 2v4M12 18v4M2 12h4M18 12h4M4.9 4.9l2.9 2.9M16.2 16.2l2.9 2.9M19.1 4.9l-2.9 2.9M7.8 16.2l-2.9 2.9",
            stroke = 3.4f,
            cap = StrokeCap.Butt,
        ),
        Layer(circle(12f, 12f, 6.5f), CardFill),
        Layer(circle(12f, 12f, 2.5f)),
    ),
    HEART(
        Layer("M12 20.5S4 15.8 4 10.3A4.3 4.3 0 0 1 12 8a4.3 4.3 0 0 1 8 2.3c0 5.5 -8 10.2 -8 10.2z", Red),
    ),
    CHECK(Layer("M4.5 12.5l5 5l10 -11", stroke = 3f)),
    PAW(
        Layer(
            oval(12f, 16f, 5.2f, 4.2f) + circle(5.3f, 10.5f, 2.1f) + circle(9.5f, 6.5f, 2.3f) +
                circle(14.5f, 6.5f, 2.3f) + circle(18.7f, 10.5f, 2.1f),
            solid = true,
        ),
    ),
    SPARKLE(Layer("M12 3l2.2 6.8L21 12l-6.8 2.2L12 21l-2.2 -6.8L3 12l6.8 -2.2z", Yellow)),
}

/** Draws [icon] into a square of [sizePx] at [topLeft]. */
fun DrawScope.drawIcon(icon: KIcon, ink: Color, card: Color, topLeft: Offset = Offset.Zero, sizePx: Float = size.minDimension) {
    val s = sizePx / 24f
    withTransform({
        translate(topLeft.x, topLeft.y)
        scale(s, s, Offset.Zero)
    }) {
        icon.layers.forEach { layer ->
            withTransform({ if (layer.rotate != 0f) rotate(layer.rotate, layer.pivot) }) {
                if (layer.solid) {
                    drawPath(layer.path, ink)
                } else {
                    layer.fill?.let { drawPath(layer.path, if (it == CardFill) card else it) }
                    drawPath(layer.path, ink, style = Stroke(layer.stroke, cap = layer.cap, join = StrokeJoin.Round))
                }
            }
        }
    }
}

/** A drawn icon. Its size is in dp, so it doesn't grow with the phone's text size: that space is for the words. */
@Composable
fun KalicoIcon(
    icon: KIcon,
    size: Dp,
    modifier: Modifier = Modifier,
    ink: Color = Kalico.colors.iconInk,
    card: Color = Kalico.colors.card,
) {
    Canvas(modifier.size(size)) { drawIcon(icon, ink, card) }
}
