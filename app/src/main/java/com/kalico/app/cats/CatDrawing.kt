package com.kalico.app.cats

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.kalico.app.ui.inkOval
import com.kalico.app.ui.inkPath
import com.kalico.app.ui.theme.Ink
import com.kalico.app.ui.theme.Veil
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

enum class CatPose { SIT, WALK, SLEEP, EAT, HAPPY }

private enum class Eyes { OPEN, HAPPY, CLOSED }

private val Blush = Color(0xFFF28C9A)
private val Moonlight = Color(0xFFAEB8E6)
private val LightLine = Color(0xFFF3EBDD)

/** Everything needed to paint one cat right now: its coat, darkened at night, and the colour of its outline. */
private class Coat(look: CatLook, night: Float) {
    private val shade = 0.35f * night
    val line = lerp(Ink, Moonlight, night)
    val fur = lerp(look.fur, Veil, shade)
    val belly = lerp(look.belly, Veil, shade)
    val muzzle = lerp(look.muzzle, Veil, shade)
    val paws = lerp(look.paws, Veil, shade)
    val eye = look.eye
    val earInner = lerp(look.earInner, Veil, shade)
    val nose = lerp(look.nose, Veil, shade)
    val stripes = look.stripes?.let { lerp(it, Veil, shade) }
    val ginger = look.patches?.let { lerp(it.ginger, Veil, shade) }
    val dark = look.patches?.let { lerp(it.dark, Veil, shade) }
    /** Whiskers and closed eyes: light on a dark cat, ink on a light one. */
    val feature = if (look.fur.luminance() < 0.12f) LightLine else Ink
}

/**
 * A cute drawn cat. The drawing lives in a 100×100 box with the ground at the bottom,
 * so give it a square modifier, e.g. `Modifier.size(140.dp)`.
 *
 * @param seed makes two cats blink and wag out of sync.
 * @param night 0 = day, 1 = asleep in the dark: a darker coat with a moonlit outline, so both cats stay visible.
 */
@Composable
fun CatSprite(
    profile: CatProfile,
    pose: CatPose,
    facingRight: Boolean,
    modifier: Modifier = Modifier,
    seed: Int = 0,
    night: Float = 0f,
) {
    val t = rememberInfiniteTransition(label = "cat-${profile.id}")
    val tail by t.animateFloat(
        initialValue = -12f, targetValue = 12f,
        animationSpec = infiniteRepeatable(tween(1300 + seed * 230, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "tail",
    )
    val blinkCycle = 4200 + seed * 900
    val blink by t.animateFloat(
        initialValue = 1f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = blinkCycle
                1f at blinkCycle - 260
                0.08f at blinkCycle - 160
                1f at blinkCycle - 40
            },
        ),
        label = "blink",
    )
    val phase by t.animateFloat(
        initialValue = 0f, targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(560, easing = LinearEasing)),
        label = "step",
    )
    val breath by t.animateFloat(
        initialValue = 0.97f, targetValue = 1.03f,
        animationSpec = infiniteRepeatable(tween(1900 + seed * 150, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breath",
    )

    Canvas(modifier) {
        val u = size.width / 100f
        val look = Coat(profile.look, night)

        // The drawing has the tail on the right, so a cat walking right is mirrored.
        scale(scaleX = if (facingRight) -1f else 1f, scaleY = 1f) {
            when (pose) {
                CatPose.SLEEP -> drawSleeping(u, look, breath)
                CatPose.WALK -> {
                    val s = sin(phase)
                    rotate(s * 3f, pivot = Offset(50f * u, 96f * u)) {
                        drawSitting(
                            u, look, tailAngle = tail * 1.6f, eyes = Eyes.OPEN, blink = blink,
                            bodyDy = -abs(s) * 2.5f, headDy = -abs(s) * 2.5f, headTilt = -6f,
                            pawLeft = (-s * 3f).coerceAtMost(0f), pawRight = (s * 3f).coerceAtMost(0f),
                            breath = 1f, blush = false,
                        )
                    }
                }
                CatPose.EAT -> drawSitting(
                    u, look, tailAngle = tail, eyes = Eyes.HAPPY, blink = 1f,
                    bodyDy = 0f, headDy = 6f + sin(phase) * 1.3f, headTilt = 0f,
                    pawLeft = 0f, pawRight = 0f, breath = breath, blush = true,
                )
                CatPose.HAPPY -> translate(top = -abs(sin(phase * 0.5f)) * 5f * u) {
                    drawSitting(
                        u, look, tailAngle = tail * 1.8f, eyes = Eyes.HAPPY, blink = 1f,
                        bodyDy = 0f, headDy = 0f, headTilt = sin(phase * 0.5f) * 5f,
                        pawLeft = 0f, pawRight = 0f, breath = breath, blush = true,
                    )
                }
                CatPose.SIT -> drawSitting(
                    u, look, tailAngle = tail, eyes = Eyes.OPEN, blink = blink,
                    bodyDy = 0f, headDy = 0f, headTilt = 0f,
                    pawLeft = 0f, pawRight = 0f, breath = breath, blush = false,
                )
            }
        }
    }
}

private fun DrawScope.drawSitting(
    u: Float,
    look: Coat,
    tailAngle: Float,
    eyes: Eyes,
    blink: Float,
    bodyDy: Float,
    headDy: Float,
    headTilt: Float,
    pawLeft: Float,
    pawRight: Float,
    breath: Float,
    blush: Boolean,
) {
    translate(top = bodyDy * u) {
        // Tail, behind the body.
        rotate(tailAngle * 0.6f, pivot = Offset(68f * u, 90f * u)) {
            tail(u, look) { moveTo(68f * u, 90f * u); cubicTo(82f * u, 92f * u, 92f * u, 84f * u, 88f * u, 68f * u) }
        }
        // Body.
        scale(1f + (breath - 1f) * 0.5f, breath, pivot = Offset(50f * u, 94f * u)) {
            coat(
                u, look,
                Path().apply {
                    moveTo(30f * u, 94f * u)
                    cubicTo(22f * u, 70f * u, 34f * u, 48f * u, 50f * u, 48f * u)
                    cubicTo(66f * u, 48f * u, 78f * u, 70f * u, 70f * u, 94f * u)
                    close()
                },
            ) { ginger, dark ->
                oval(u, 28f, 72f, 20f, 26f, ginger)
                oval(u, 35f, 59f, 17f, 16f, dark)
                oval(u, 72f, 66f, 17f, 22f, ginger)
                oval(u, 73f, 82f, 14f, 13f, dark)
            }
            oval(u, 50f, 78f, 22f, 28f, look.belly)
            look.stripes?.let { s ->
                line(u, 30f, 70f, 36f, 71.5f, s, 2.4f)
                line(u, 28.5f, 78f, 35f, 79f, s, 2.4f)
                line(u, 70f, 70f, 64f, 71.5f, s, 2.4f)
                line(u, 71.5f, 78f, 65f, 79f, s, 2.4f)
            }
        }
    }

    // Front paws.
    inkOval(look.paws, 42f * u, (93f + pawLeft) * u, 7f * u, 4.5f * u, LINE * u, look.line)
    inkOval(look.paws, 58f * u, (93f + pawRight) * u, 7f * u, 4.5f * u, LINE * u, look.line)

    // Head.
    rotate(headTilt, pivot = Offset(50f * u, (52f + headDy) * u)) {
        translate(top = headDy * u) { drawHead(u, look, eyes, blink, blush) }
    }
}

private fun DrawScope.drawSleeping(u: Float, look: Coat, breath: Float) {
    // A curled-up loaf with the tail wrapped around the front.
    scale(1f, breath, pivot = Offset(52f * u, 96f * u)) {
        coat(u, look, ovalPath(u, 52f, 78f, 36f, 18f)) { ginger, dark ->
            oval(u, 80f, 70f, 30f, 24f, ginger)
            oval(u, 62f, 63f, 26f, 17f, dark)
        }
        look.stripes?.let { s ->
            line(u, 54f, 63f, 54f, 69f, s, 2.5f)
            line(u, 64f, 64f, 64f, 70f, s, 2.5f)
            line(u, 74f, 66.5f, 74f, 72f, s, 2.5f)
        }
    }
    tail(u, look) { moveTo(86f * u, 82f * u); cubicTo(94f * u, 96f * u, 64f * u, 98f * u, 42f * u, 93f * u) }

    // The head, resting on the front.
    shape(u, look.ginger ?: look.fur, look.line) { moveTo(17f * u, 68f * u); lineTo(15f * u, 53f * u); lineTo(29f * u, 61f * u); close() }
    shape(u, look.dark ?: look.fur, look.line) { moveTo(43f * u, 67f * u); lineTo(43f * u, 52f * u); lineTo(31f * u, 61f * u); close() }
    coat(u, look, ovalPath(u, 30f, 75f, 17f, 14f)) { ginger, dark ->
        oval(u, 18f, 71f, 21f, 19f, ginger)
        oval(u, 42f, 71f, 21f, 19f, ginger)
        oval(u, 41f, 63f, 14f, 10f, dark)
    }
    look.stripes?.let { s ->
        line(u, 30f, 62.5f, 30f, 66.5f, s, 1.8f)
        line(u, 26f, 63.2f, 26.5f, 66.5f, s, 1.8f)
        line(u, 34f, 63.2f, 33.5f, 66.5f, s, 1.8f)
    }
    oval(u, 30f, 82f, 14f, 9f, look.muzzle)
    arc(u, 20.5f, 75.5f, 23.5f, 78.5f, 26.5f, 75.5f, look.feature, 1.8f)
    arc(u, 33.5f, 75.5f, 36.5f, 78.5f, 39.5f, 75.5f, look.feature, 1.8f)
    nose(u, look, 30f, 79.5f, 1.5f, 2f)
}

private fun DrawScope.drawHead(u: Float, look: Coat, eyes: Eyes, blink: Float, blush: Boolean) {
    // Ears.
    shape(u, look.ginger ?: look.fur, look.line) { moveTo(29f * u, 28f * u); lineTo(30f * u, 6f * u); lineTo(47f * u, 19f * u); close() }
    shape(u, look.dark ?: look.fur, look.line) { moveTo(71f * u, 28f * u); lineTo(70f * u, 6f * u); lineTo(53f * u, 19f * u); close() }
    triangle(u, 33f, 21f, 33.5f, 12f, 40f, 17f, look.earInner)
    triangle(u, 67f, 21f, 66.5f, 12f, 60f, 17f, look.earInner)

    coat(u, look, ovalPath(u, 50f, 36f, 23f, 19f)) { ginger, dark ->
        // Both sides of the face, with the white stripe left free in the middle.
        oval(u, 34f, 31f, 27f, 27f, ginger)
        oval(u, 66f, 31f, 27f, 27f, ginger)
        oval(u, 41f, 20f, 13f, 14f, dark)
        oval(u, 64f, 20f, 21f, 15f, dark)
    }

    look.stripes?.let { s ->
        line(u, 50f, 19.5f, 50f, 25f, s, 2.4f)
        line(u, 44f, 20.5f, 45f, 25f, s, 2.4f)
        line(u, 56f, 20.5f, 55f, 25f, s, 2.4f)
        line(u, 29f, 37f, 33.5f, 37.5f, s, 1.8f)
        line(u, 71f, 37f, 66.5f, 37.5f, s, 1.8f)
        // The pale rings around a tabby's eyes.
        oval(u, 40.5f, 35f, 13f, 12.5f, look.muzzle)
        oval(u, 59.5f, 35f, 13f, 12.5f, look.muzzle)
    }
    oval(u, 50f, 44.5f, 18f, 13f, look.muzzle)

    // Eyes.
    for (cx in listOf(40.5f, 59.5f)) {
        when (eyes) {
            Eyes.OPEN -> {
                inkOval(look.eye, cx * u, 35f * u, 4.8f * u, 4.8f * blink * u, 1.3f * u, look.line)
                oval(u, cx, 35f, 3.8f, 7.6f * blink, Ink)
            }
            Eyes.HAPPY -> arc(u, cx - 4.5f, 37f, cx, 30.5f, cx + 4.5f, 37f, look.feature, 2.2f)
            Eyes.CLOSED -> arc(u, cx - 4.5f, 34f, cx, 38.5f, cx + 4.5f, 34f, look.feature, 2.2f)
        }
    }

    if (blush) {
        oval(u, 33.5f, 42f, 7f, 4f, Blush.copy(alpha = 0.6f))
        oval(u, 66.5f, 42f, 7f, 4f, Blush.copy(alpha = 0.6f))
    }

    // Nose, mouth and whiskers.
    nose(u, look, 50f, 41f, 2.5f, 3f)
    arc(u, 50f, 44.5f, 47f, 48.5f, 44f, 45.5f, Ink, 1.5f)
    arc(u, 50f, 44.5f, 53f, 48.5f, 56f, 45.5f, Ink, 1.5f)
    line(u, 36f, 43f, 27f, 41.5f, look.feature, 1f)
    line(u, 36f, 46f, 28f, 48f, look.feature, 1f)
    line(u, 64f, 43f, 73f, 41.5f, look.feature, 1f)
    line(u, 64f, 46f, 72f, 48f, look.feature, 1f)
}

// Small helpers that work in the 100×100 drawing units.

/** Width of the outline around every part of the cat. */
private const val LINE = 2.2f

private fun DrawScope.shape(u: Float, fill: Color, line: Color, build: Path.() -> Unit) =
    inkPath(fill, Path().apply(build), LINE * u, line)

/** A thick line in the outline colour with a thinner fur-coloured one on top. */
private fun DrawScope.tail(u: Float, look: Coat, build: Path.() -> Unit) {
    val path = Path().apply(build)
    drawPath(path, look.line, style = Stroke(width = 12f * u, cap = StrokeCap.Round))
    drawPath(path, look.ginger ?: look.fur, style = Stroke(width = 7.6f * u, cap = StrokeCap.Round))
    val measure = PathMeasure().apply { setPath(path, false) }
    fun mark(from: Float, to: Float, color: Color, cap: StrokeCap) {
        val part = Path()
        measure.getSegment(measure.length * from, measure.length * to, part, true)
        drawPath(part, color, style = Stroke(width = 7.6f * u, cap = cap))
    }
    // A dark tip for a calico, dark rings for a tabby.
    look.dark?.let { mark(0.68f, 1f, it, StrokeCap.Round) }
    look.stripes?.let { s ->
        for (at in listOf(0.3f, 0.52f, 0.74f)) mark(at, at + 0.09f, s, StrokeCap.Butt)
        mark(0.95f, 1f, s, StrokeCap.Round)
    }
}

private fun ovalPath(u: Float, cx: Float, cy: Float, rx: Float, ry: Float) =
    Path().apply { addOval(Rect((cx - rx) * u, (cy - ry) * u, (cx + rx) * u, (cy + ry) * u)) }

/** A part of the body with its outline. [patches] draws the calico patches, which never go over the edge. */
private fun DrawScope.coat(u: Float, look: Coat, path: Path, patches: DrawScope.(ginger: Color, dark: Color) -> Unit) {
    drawPath(path, look.fur)
    if (look.ginger != null && look.dark != null) clipPath(path) { patches(look.ginger, look.dark) }
    drawPath(path, look.line, style = Stroke(LINE * u))
}

private fun DrawScope.nose(u: Float, look: Coat, cx: Float, top: Float, half: Float, height: Float) = inkPath(
    look.nose,
    Path().apply { moveTo((cx - half) * u, top * u); lineTo((cx + half) * u, top * u); lineTo(cx * u, (top + height) * u); close() },
    u,
    Ink,
)

private fun DrawScope.oval(u: Float, cx: Float, cy: Float, w: Float, h: Float, color: Color) =
    drawOval(color, topLeft = Offset((cx - w / 2) * u, (cy - h / 2) * u), size = Size(w * u, h * u))

private fun DrawScope.line(u: Float, x1: Float, y1: Float, x2: Float, y2: Float, color: Color, width: Float) =
    drawLine(color, Offset(x1 * u, y1 * u), Offset(x2 * u, y2 * u), strokeWidth = width * u, cap = StrokeCap.Round)

private fun DrawScope.triangle(
    u: Float, x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float, color: Color,
) {
    val p = Path().apply {
        moveTo(x1 * u, y1 * u); lineTo(x2 * u, y2 * u); lineTo(x3 * u, y3 * u); close()
    }
    drawPath(p, color)
}

private fun DrawScope.arc(
    u: Float, x1: Float, y1: Float, cx: Float, cy: Float, x2: Float, y2: Float, color: Color, width: Float,
) {
    val p = Path().apply {
        moveTo(x1 * u, y1 * u)
        quadraticTo(cx * u, cy * u, x2 * u, y2 * u)
    }
    drawPath(p, color, style = Stroke(width = width * u, cap = StrokeCap.Round))
}
