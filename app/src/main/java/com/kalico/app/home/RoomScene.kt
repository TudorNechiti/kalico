package com.kalico.app.home

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.kalico.app.ui.drawRug
import com.kalico.app.ui.inkOval
import com.kalico.app.ui.inkPath
import com.kalico.app.ui.inkRect
import com.kalico.app.ui.theme.Ink
import com.kalico.app.ui.theme.Paper
import com.kalico.app.ui.theme.Veil
import kotlin.math.min

/** Where things are in the room, as fractions of the room's width and height. */
object RoomLayout {
    const val FLOOR_TOP = 0.60f
    const val CAT_BOTTOM = 0.90f
    const val CAT_MIN_X = 0.24f
    const val CAT_MAX_X = 0.66f

    private val window = Rect(0.33f, 0.164f, 0.63f, 0.454f)
    private val frame = Rect(0.72f, 0.16f, 0.92f, 0.40f)
    private val lamp = Rect(0.02f, 0.18f, 0.20f, 0.90f)
    val litter = Rect(0.76f, 0.80f, 0.98f, 0.96f)

    /** The lamp, moved down if needed so that its shade starts below [minTop] (the hearts badge). */
    fun lampRect(size: Size, minTop: Float): Rect {
        val r = lamp.toPx(size)
        return r.copy(top = r.top.coerceAtLeast(minTop).coerceAtMost(r.bottom * 0.6f))
    }

    /** The window, made smaller if needed so that it starts below [minTop] (the hearts badge). It is never stretched. */
    fun windowRect(size: Size, minTop: Float): Rect {
        val r = window.toPx(size)
        val top = r.top.coerceAtLeast(minTop).coerceAtMost(r.bottom - r.height * 0.4f)
        val u = min(r.width / WINDOW_W, (r.bottom - top) / WINDOW_H)
        return Rect(r.center.x - WINDOW_W * u / 2, r.bottom - WINDOW_H * u, r.center.x + WINDOW_W * u / 2, r.bottom)
    }

    /** The photo frame on the wall. It is never stretched. */
    fun frameRect(size: Size): Rect {
        val r = frame.toPx(size)
        val u = min(r.width / FRAME_W, r.height / FRAME_H)
        val half = Offset(FRAME_W * u / 2, FRAME_H * u / 2)
        return Rect(r.center - half, r.center + half)
    }

    /** The photo inside the frame. */
    fun photoRect(size: Size): Rect = frameRect(size).let { it.deflate(it.width * 9 / FRAME_W) }

    /** Grows a small target so it's at least [min] pixels each way, easy to hit with a finger. */
    fun Rect.touchable(min: Float): Rect {
        val dx = ((min - width) / 2).coerceAtLeast(0f)
        val dy = ((min - height) / 2).coerceAtLeast(0f)
        return Rect(left - dx, top - dy, right + dx, bottom + dy)
    }

    fun Rect.toPx(size: Size) = Rect(left * size.width, top * size.height, right * size.width, bottom * size.height)
}

// Sizes in the units of design/mockup.html, where the room is 336 x 404.
private const val WINDOW_W = 101f
private const val WINDOW_H = 117f
private const val FRAME_W = 67f
private const val FRAME_H = 97f

private val Wall = Color(0xFFC9DDD0)
private val WallPattern = Color(0xFFB2CCBD)
private val Baseboard = Color(0xFFEFE8D8)
private val Floor = Color(0xFFC99766)
private val FloorLine = Color(0xFFA87745)
private val Wood = Color(0xFF7A5234)
private val FrameWood = Color(0xFF9A6A42)
private val StripeRed = Color(0xFFB93A2E)
private val Leaf = Color(0xFF3F6B4A)
private val Flower = Color(0xFFD9574A)
private val Lampshade = Color(0xFFF2C45A)

/** The room behind the cats, as it looks by day. [NightLayer] goes on top of it. [wallTop] is in pixels: see [RoomLayout.lampRect]. */
@Composable
fun RoomBackground(night: Float, litter: Float, wallTop: Float, modifier: Modifier = Modifier) {
    // Its own layer, so the walking cats don't make the whole room draw again in every frame.
    Canvas(modifier.graphicsLayer()) {
        val w = size.width
        val h = size.height
        val u = w / 336f
        val floorTop = RoomLayout.FLOOR_TOP * h

        // Wall with a stencilled pattern of little four-leaf flowers.
        drawRect(Wall, size = Size(w, floorTop))
        var row = 0
        var y = 10 * u
        while (y < floorTop) {
            var x = if (row % 2 == 0) 12 * u else 36 * u
            while (x < w) {
                for ((dx, dy) in Petals) drawCircle(WallPattern, 1.7f * u, Offset(x + dx * u, y + dy * u))
                x += 48 * u
            }
            y += 20 * u
            row++
        }

        // Wooden floor with planks.
        drawRect(Floor, topLeft = Offset(0f, floorTop), size = Size(w, h - floorTop))
        val plank = h * 0.07f
        var line = floorTop + plank
        var i = 0
        while (line < h + plank) {
            drawLine(FloorLine, Offset(0f, line), Offset(w, line), strokeWidth = 2 * u)
            val seam = w * (0.25f + 0.3f * (i % 3))
            drawLine(FloorLine, Offset(seam, line - plank), Offset(seam, line), strokeWidth = 2 * u)
            line += plank
            i++
        }
        inkRect(Baseboard, -4 * u, floorTop - 6 * u, w + 8 * u, 11 * u, 0f, 1.5f * u)

        drawRug(w * 0.5f, h * 0.875f, w * 0.40f, h * 0.0755f, u)
        drawWindow(RoomLayout.windowRect(size, wallTop + 6.dp.toPx()))
        drawFrame(RoomLayout.frameRect(size))
        drawLitterBox(RoomLayout.run { RoomLayout.litter.toPx(size) }, litter)
        drawLamp(RoomLayout.lampRect(size, wallTop), night)
    }
}

/** The dark that falls over the room, and the moonlit window that shines through it. The cats are drawn above this. */
@Composable
fun NightLayer(night: Float, wallTop: Float, modifier: Modifier = Modifier) {
    Canvas(modifier.graphicsLayer { alpha = night }) {
        val w = size.width
        val h = size.height
        drawRect(Veil.copy(alpha = 0.6f))
        // Moonlight on the floor.
        val beam = Path().apply {
            moveTo(w * 0.375f, h * 0.62f)
            lineTo(w * 0.625f, h * 0.62f)
            lineTo(w * 0.756f, h)
            lineTo(w * 0.333f, h)
            close()
        }
        drawPath(beam, Color(0xFFDDE6FF).copy(alpha = 0.10f))
        inMockupUnits(RoomLayout.windowRect(size, wallTop + 6.dp.toPx()), WINDOW_W, 111f, 28f) {
            clipRect(120f, 35f, 203f, 138f) {
                drawRect(Brush.verticalGradient(listOf(Color(0xFF18224A), Color(0xFF3A4A80)), 34f, 139f), Offset(117f, 34f), Size(89f, 105f))
                drawCircle(Color(0xFFFFF3C4), 11f, Offset(181f, 63f))
                for ((x, y) in Stars) drawCircle(Paper, 1.6f, Offset(x, y))
                drawWindowBars(Color(0xFF8D93B5))
            }
            drawGeraniums(dark = true)
        }
    }
}

private val Petals = listOf(0f to -3.5f, 0f to 3.5f, -3.5f to 0f, 3.5f to 0f)
private val Stars = listOf(135f to 55f, 148f to 92f, 152f to 46f, 130f to 120f, 197f to 96f)

/** Lets [draw] use the coordinates of the mockup, where this object's top left corner is at ([x], [y]). */
private inline fun DrawScope.inMockupUnits(r: Rect, width: Float, x: Float, y: Float, crossinline draw: DrawScope.() -> Unit) {
    val u = r.width / width
    withTransform({
        translate(r.left - x * u, r.top - y * u)
        scale(u, u, Offset.Zero)
    }) { draw() }
}

private fun DrawScope.drawWindow(r: Rect) = inMockupUnits(r, WINDOW_W, 111f, 28f) {
    inkRect(Paper, 111f, 28f, 101f, 117f, 6f)
    clipRect(117f, 34f, 206f, 139f) {
        drawRect(Brush.verticalGradient(listOf(Color(0xFF9CCDE8), Color(0xFFDCEFF7)), 34f, 139f), Offset(117f, 34f), Size(89f, 105f))
        inkOval(Lampshade, 139f, 63f, 10f, 10f, 1.5f)
        drawCircle(Paper, 8f, Offset(168f, 99f))
        drawCircle(Paper, 10.5f, Offset(176f, 95f))
        drawCircle(Paper, 8f, Offset(185f, 99f))
        drawWindowBars(Paper)
    }
    drawRect(Ink, Offset(117f, 34f), Size(89f, 105f), style = androidx.compose.ui.graphics.drawscope.Stroke(1.5f))
    inkRect(Paper, 105f, 145f, 113f, 7f, 2f)
    drawGeraniums(dark = false)
    // Curtains with striped hems, on a rod.
    for (x in listOf(98f, 204f)) {
        inkRect(Paper, x, 22f, 21f, 126f, 8f)
        drawLine(StripeRed, Offset(x + 3, 134f), Offset(x + 18, 134f), 2f)
        drawLine(StripeRed, Offset(x + 3, 139f), Offset(x + 18, 139f), 2f)
    }
    drawLine(Wood, Offset(92f, 22f), Offset(231f, 22f), 4f, StrokeCap.Round)
}

private fun DrawScope.drawWindowBars(color: Color) {
    drawLine(color, Offset(161.5f, 34f), Offset(161.5f, 139f), 4.5f)
    drawLine(color, Offset(117f, 86.5f), Offset(206f, 86.5f), 4.5f)
}

private fun DrawScope.drawGeraniums(dark: Boolean) {
    fun c(color: Color) = if (dark) Color(color.red * 0.42f, color.green * 0.42f, color.blue * 0.42f) else color
    val pot = Path().apply { moveTo(179f, 128f); lineTo(199f, 128f); lineTo(196f, 144f); lineTo(182f, 144f); close() }
    inkPath(c(Color(0xFFC9713F)), pot)
    inkOval(c(Leaf), 182f, 122f, 6f, 6f, 1.5f)
    inkOval(c(Leaf), 195f, 121f, 6f, 6f, 1.5f)
    inkOval(c(Leaf), 189f, 117f, 7f, 7f, 1.5f)
    inkOval(c(Flower), 184f, 111f, 4f, 4f, 1.5f)
    inkOval(c(Flower), 194f, 109f, 4.5f, 4.5f, 1.5f)
    inkOval(c(Flower), 189f, 104f, 4f, 4f, 1.5f)
}

/** The empty frame on its nail. HomeScreen puts the photo in it. */
private fun DrawScope.drawFrame(r: Rect) = inMockupUnits(r, FRAME_W, 242f, 40f) {
    drawLine(Ink, Offset(255f, 41f), Offset(275.5f, 29f), 1.5f)
    drawLine(Ink, Offset(275.5f, 29f), Offset(296f, 41f), 1.5f)
    drawCircle(Ink, 2.5f, Offset(275.5f, 29f))
    inkRect(FrameWood, 242f, 40f, 67f, 97f, 4f)
    inkRect(Paper, 248f, 46f, 55f, 85f, 0f, 1.5f)
}

private fun DrawScope.drawLitterBox(r: Rect, litter: Float) {
    val u = r.width / 74f
    val v = r.height / 65f
    fun box(color: Color, x: Float, y: Float, w: Float, h: Float, corner: Float, stroke: Float = 2f) =
        inkRect(color, r.left + x * u, r.top + y * v, w * u, h * v, corner * u, stroke * u)
    box(Color(0xFF6F8FA8), 0f, 16f, 74f, 49f, 10f)
    box(Color(0xFFE8D9B5), 5f, 10f, 64f, 14f, 6f, 1.5f)
    // A few little lumps when it needs cleaning.
    val lumps = when {
        litter >= 70f -> 3
        litter >= 40f -> 2
        litter >= 15f -> 1
        else -> 0
    }
    repeat(lumps) { i -> inkOval(Wood, r.left + (20 + i * 16) * u, r.top + 11 * v, 5 * u, 3.5f * v, 1.5f * u) }
    box(Color(0xFF8FAFC6), 0f, 16f, 74f, 12f, 6f)
}

private fun DrawScope.drawLamp(r: Rect, night: Float) {
    val u = r.width / 60.5f
    val cx = r.center.x
    val shadeBottom = r.top + r.height * 0.22f
    if (night < 1f) {
        val light = Color(0xFFFFE39A)
        val reach = 132 * u
        drawCircle(
            Brush.radialGradient(
                listOf(light.copy(alpha = 0.7f * (1 - night)), light.copy(alpha = 0f)),
                center = Offset(cx, shadeBottom),
                radius = reach,
            ),
            radius = reach,
            center = Offset(cx, shadeBottom),
        )
    }
    // Pole, base and pull cord.
    val foot = r.bottom - 7 * u
    drawLine(Ink, Offset(cx, shadeBottom), Offset(cx, foot), 7 * u)
    drawLine(Wood, Offset(cx, shadeBottom), Offset(cx, foot), 3.5f * u)
    inkOval(Wood, cx, foot, 18 * u, 6.5f * u, 2 * u)
    drawLine(Ink, Offset(cx + 12 * u, shadeBottom), Offset(cx + 12 * u, shadeBottom + 22 * u), 1.5f * u)
    inkOval(Flower, cx + 12 * u, shadeBottom + 25 * u, 3.8f * u, 3.8f * u, 1.5f * u)
    // Shade.
    val shade = Path().apply {
        moveTo(cx - 15.5f * u, r.top)
        lineTo(cx + 15.5f * u, r.top)
        lineTo(cx + 29 * u, shadeBottom)
        lineTo(cx - 29 * u, shadeBottom)
        close()
    }
    inkPath(lerp(Lampshade, Color(0xFFB9AC93), night), shade, 2 * u)
}
