package com.metrolist.shared.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.material3.ColorScheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private fun ColorScheme.isDarkScheme(): Boolean = surface.luminance() < 0.5f

/** Translucent tint for Merit glass surfaces. Lower [opacity] lets more of what is behind show through. */
fun meritGlassColor(
    colorScheme: ColorScheme,
    opacity: Float = 0.62f,
): Color = colorScheme.surfaceContainerHigh.copy(alpha = opacity)

/** The soft light reflection across the top of a glass surface. */
fun meritGlassSheen(colorScheme: ColorScheme): Brush {
    val strength = if (colorScheme.isDarkScheme()) 0.13f else 0.5f
    return Brush.verticalGradient(
        0f to Color.White.copy(alpha = strength),
        0.45f to Color.White.copy(alpha = strength * 0.15f),
        1f to Color.Transparent,
    )
}

/** A light catching glass edge: bright at the top left, fading, then a hint of the accent colour. */
fun meritGlassBorder(
    colorScheme: ColorScheme,
    width: Dp = 1.dp,
): BorderStroke {
    val highlight = if (colorScheme.isDarkScheme()) 0.38f else 0.9f
    return BorderStroke(
        width,
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = highlight),
                Color.White.copy(alpha = 0.06f),
                colorScheme.secondary.copy(alpha = 0.4f),
            ),
        ),
    )
}

/** Frosted glass: translucent tint, top sheen and a light edge, clipped to [shape]. */
fun Modifier.meritGlass(
    shape: Shape,
    colorScheme: ColorScheme,
    opacity: Float = 0.62f,
): Modifier =
    clip(shape)
        .background(meritGlassColor(colorScheme, opacity), shape)
        .background(meritGlassSheen(colorScheme), shape)
        .border(meritGlassBorder(colorScheme), shape)
