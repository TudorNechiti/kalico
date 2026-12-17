package com.kalico.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * [style], made just small enough that each of [texts] fits in [maxLines] lines of [maxWidth].
 * One size for all of them, so a row of buttons keeps matching labels.
 */
@Composable
fun rememberFittingStyle(texts: List<String>, style: TextStyle, maxWidth: Dp, maxLines: Int = 1): TextStyle {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    return remember(measurer, density, texts, style, maxWidth, maxLines) {
        val constraints = Constraints(maxWidth = with(density) { maxWidth.roundToPx() }.coerceAtLeast(1))
        var fitted = style
        while (
            with(density) { fitted.fontSize.toDp() } > MIN_TEXT_SIZE &&
            texts.any { measurer.measure(it, fitted, constraints = constraints).lineCount > maxLines }
        ) {
            val size = fitted.fontSize.value - 0.5f
            fitted = fitted.copy(
                fontSize = size.sp,
                lineHeight = if (style.lineHeight.isSp) style.lineHeight * (size / style.fontSize.value) else style.lineHeight,
            )
        }
        fitted
    }
}

/** The size actually seen on screen, after the phone's text size is applied. */
private val MIN_TEXT_SIZE = 12.dp
