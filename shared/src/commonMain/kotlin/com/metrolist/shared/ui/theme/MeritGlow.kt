/*
 * Merit, based on the Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.ColorScheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Merit's "glow and gradients" look: soft colour light behind screens, glowing outlines and coloured shadows.

/**
 * Paints a soft aurora behind the content: a primary-coloured glow from the top start corner and an
 * accent-coloured glow from the top end corner, both fading out before the middle of the screen.
 * The glow is fixed to the container, so scrolling content moves over it.
 */
fun Modifier.meritAurora(colorScheme: ColorScheme): Modifier {
    val dark = colorScheme.surface.luminance() < 0.5f
    val strength = if (dark) 0.30f else 0.16f
    val primary = colorScheme.primary.copy(alpha = strength)
    val secondary = colorScheme.secondary.copy(alpha = strength * 0.8f)
    return drawBehind {
        val width = size.width
        val height = size.height
        if (width <= 0f || height <= 0f) return@drawBehind
        val radius = maxOf(width, height * 0.5f)
        drawRect(
            brush =
                Brush.radialGradient(
                    colors = listOf(primary, Color.Transparent),
                    center = Offset(width * 0.1f, 0f),
                    radius = radius,
                ),
        )
        drawRect(
            brush =
                Brush.radialGradient(
                    colors = listOf(secondary, Color.Transparent),
                    center = Offset(width * 0.95f, height * 0.06f),
                    radius = radius * 0.75f,
                ),
        )
    }
}

/** Violet-to-cyan gradient used for glowing outlines. */
fun meritGlowBrush(colorScheme: ColorScheme): Brush = Brush.linearGradient(listOf(colorScheme.primary, colorScheme.secondary))

/** A thin glowing outline in the Merit gradient. */
fun meritGlowBorder(
    colorScheme: ColorScheme,
    width: Dp = 1.5.dp,
): BorderStroke = BorderStroke(width, meritGlowBrush(colorScheme))

/**
 * A coloured shadow that reads as a glow around [shape]. Android draws coloured shadows from
 * Android 9; older versions show a normal grey shadow.
 */
fun Modifier.meritGlowShadow(
    shape: Shape,
    color: Color,
    elevation: Dp = 24.dp,
): Modifier = shadow(elevation = elevation, shape = shape, clip = false, ambientColor = color, spotColor = color)

/** Brightens a colour so a glow made from dark album art still reads as light rather than shadow. */
fun Color.asGlowColor(): Color {
    val hsv = toHsv()
    if (hsv.any { it.isNaN() }) return this
    return Color.hsv(hsv[0].coerceIn(0f, 360f), hsv[1].coerceIn(0f, 1f), maxOf(hsv[2], 0.85f).coerceIn(0f, 1f))
}

/** A saturated mid-tone of this colour that white text reads well on, for hero cards in any theme. */
fun Color.asVividTone(): Color {
    val hsv = toHsv()
    if (hsv.any { it.isNaN() }) return this
    return Color.hsv(hsv[0].coerceIn(0f, 360f), maxOf(hsv[1], 0.6f).coerceIn(0f, 1f), 0.7f)
}
