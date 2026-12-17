package com.kalico.app.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.kalico.app.R

/** The ink that outlines every drawing, day and night. */
val Ink = Color(0xFF2A2438)

/** White paper: photo prints and the light parts of icons. */
val Paper = Color(0xFFFFFDF8)

/** What the dark looks like when it falls over the room. */
val Veil = Color(0xFF10183A)

/** The colours of the interface. What each one is for is described in design/DESIGN.md. */
@Immutable
data class KalicoColors(
    val paper: Color,
    val card: Color,
    val text: Color,
    val textSoft: Color,
    val line: Color,
    val selected: Color,
    val iconInk: Color,
    val track: Color,
    val needOk: Color,
    val needMid: Color,
    val needLow: Color,
    /** 0 = day, 1 = night, in between while the lamp goes on or off. */
    val night: Float,
) {
    val onSelected: Color get() = Ink
}

private val Day = KalicoColors(
    paper = Color(0xFFF6F2E9),
    card = Paper,
    text = Ink,
    textSoft = Color(0xFF5C5468),
    line = Ink,
    selected = Color(0xFFF2C45A),
    iconInk = Ink,
    track = Color(0xFFE4DCCB),
    needOk = Color(0xFF3F6B4A),
    needMid = Color(0xFFA0690C),
    needLow = Color(0xFFB93A2E),
    night = 0f,
)

private val Night = KalicoColors(
    paper = Color(0xFF1B2140),
    card = Color(0xFF262D52),
    text = Color(0xFFF3EBDD),
    textSoft = Color(0xFFC3C7DD),
    line = Color(0xFF7B84B5),
    selected = Color(0xFFF3E2A9),
    iconInk = Color(0xFFF3EBDD),
    track = Color(0xFF3A4270),
    needOk = Color(0xFF8CC79A),
    needMid = Color(0xFFE8B455),
    needLow = Color(0xFFF08A7A),
    night = 1f,
)

private fun mix(t: Float): KalicoColors = when (t) {
    0f -> Day
    1f -> Night
    else -> KalicoColors(
        paper = lerp(Day.paper, Night.paper, t),
        card = lerp(Day.card, Night.card, t),
        text = lerp(Day.text, Night.text, t),
        textSoft = lerp(Day.textSoft, Night.textSoft, t),
        line = lerp(Day.line, Night.line, t),
        selected = lerp(Day.selected, Night.selected, t),
        iconInk = lerp(Day.iconInk, Night.iconInk, t),
        track = lerp(Day.track, Night.track, t),
        needOk = lerp(Day.needOk, Night.needOk, t),
        needMid = lerp(Day.needMid, Night.needMid, t),
        needLow = lerp(Day.needLow, Night.needLow, t),
        night = t,
    )
}

private val LocalColors = compositionLocalOf { Day }

object Kalico {
    val colors: KalicoColors
        @Composable @ReadOnlyComposable get() = LocalColors.current
}

@OptIn(ExperimentalTextApi::class)
private val Fraunces = FontFamily(
    Font(
        R.font.fraunces,
        FontWeight.Bold,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(700),
            FontVariation.Setting("opsz", 28f),
            FontVariation.Setting("SOFT", 0f),
            FontVariation.Setting("WONK", 0f),
        ),
    ),
)

@OptIn(ExperimentalTextApi::class)
private val Atkinson = FontFamily(
    listOf(FontWeight.Normal, FontWeight.SemiBold, FontWeight.Bold).map {
        Font(R.font.atkinson_next, it, variationSettings = FontVariation.Settings(FontVariation.weight(it.weight)))
    },
)

// Generous sizes: the app is meant to be easy to read without glasses.
private val type = Typography(
    headlineMedium = TextStyle(fontFamily = Fraunces, fontSize = 30.sp, fontWeight = FontWeight.Bold, lineHeight = 36.sp),
    titleLarge = TextStyle(fontFamily = Fraunces, fontSize = 26.sp, fontWeight = FontWeight.Bold, lineHeight = 32.sp),
    titleMedium = TextStyle(fontFamily = Fraunces, fontSize = 22.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp),
    titleSmall = TextStyle(fontFamily = Atkinson, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, lineHeight = 26.sp),
    bodyLarge = TextStyle(fontFamily = Atkinson, fontSize = 19.sp, lineHeight = 26.sp),
    bodyMedium = TextStyle(fontFamily = Atkinson, fontSize = 17.sp, lineHeight = 23.sp),
    labelLarge = TextStyle(fontFamily = Atkinson, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, lineHeight = 22.sp),
)

/**
 * The whole app turns blue when the cats go to sleep.
 *
 * @param night null while the saved game is still loading; the first real value is shown at once, later ones fade in.
 */
@Composable
fun KalicoTheme(night: Boolean?, content: @Composable () -> Unit) {
    val amount = remember { Animatable(if (night == true) 1f else 0f) }
    var known by remember { mutableStateOf(night != null) }
    LaunchedEffect(night) {
        if (night == null) return@LaunchedEffect
        val target = if (night) 1f else 0f
        if (known) amount.animateTo(target, tween(900)) else amount.snapTo(target)
        known = true
    }
    val c = mix(amount.value)
    CompositionLocalProvider(LocalColors provides c) {
        MaterialTheme(
            colorScheme = lightColorScheme(
                primary = c.selected,
                onPrimary = c.onSelected,
                background = c.paper,
                onBackground = c.text,
                surface = c.paper,
                onSurface = c.text,
                onSurfaceVariant = c.textSoft,
                outline = c.line,
            ),
            typography = type,
            content = content,
        )
    }
}
