/*
 * Merit, based on the Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.core.Animatable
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
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.metrolist.shared.settings.MeritBackgroundStyle
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.settings.SongBackdropStyle
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

// Merit's "glow and gradients" look: soft colour light behind screens, glowing outlines and coloured shadows.

/**
 * Paints a soft aurora behind the content: a primary-coloured glow from the top start corner and an
 * accent-coloured glow from the top end corner, both fading out before the middle of the screen.
 * The glow is fixed to the container, so scrolling content moves over it.
 */
fun Modifier.meritAurora(colorScheme: ColorScheme): Modifier =
    composed {
        val style = Settings.shared.meritBackground
        val photo = if (style == MeritBackgroundStyle.PHOTO) MeritBackgroundImage.bitmap else null
        val dim = Settings.shared.meritBackgroundDim.coerceIn(0f, 0.9f)
        val matchSong = Settings.shared.matchSongVibe
        val songBackdrop = Settings.shared.matchSongBackdrop
        val songIntensity = Settings.shared.matchSongIntensity.coerceIn(0f, 1f)
        val songColorsOnly = matchSong && songBackdrop == SongBackdropStyle.COLORS && MeritSongMood.colors != null
        val reducedMotion = rememberReducedMotion()
        val live =
            !reducedMotion &&
                (
                    style == MeritBackgroundStyle.AURORA_FLOW || style == MeritBackgroundStyle.STARFIELD || style == MeritBackgroundStyle.WAVES ||
                        (matchSong && songBackdrop != SongBackdropStyle.ARTWORK)
                )
        val clock =
            if (live) {
                rememberInfiniteTransition(label = "meritLiveBackground").animateFloat(
                    initialValue = 0f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(tween(LIVE_BACKGROUND_CYCLE_MS, easing = LinearEasing), RepeatMode.Restart),
                    label = "meritLiveBackgroundClock",
                )
            } else {
                remember { mutableFloatStateOf(0f) }
            }
        val stars = remember { meritStars() }
        // "Match the song": the current artwork, blurred, cross-fading from one song to the next.
        val songArtwork = MeritSongMood.artwork.takeIf { matchSong && songBackdrop != SongBackdropStyle.COLORS }
        var shownArtwork by remember { mutableStateOf(songArtwork) }
        var previousArtwork by remember { mutableStateOf<ImageBitmap?>(null) }
        val artworkFade = remember { Animatable(1f) }
        LaunchedEffect(songArtwork) {
            if (songArtwork === shownArtwork) return@LaunchedEffect
            previousArtwork = shownArtwork
            shownArtwork = songArtwork
            artworkFade.snapTo(0f)
            artworkFade.animateTo(1f, tween(SONG_ARTWORK_FADE_MS))
            previousArtwork = null
        }
        drawBehind {
            if (size.width <= 0f || size.height <= 0f) return@drawBehind
            val t = clock.value
            val current = shownArtwork
            val previous = previousArtwork
            when {
                current != null || previous != null -> {
                    val dark = colorScheme.surface.luminance() < 0.5f
                    val drift = if (songBackdrop == SongBackdropStyle.MOVING && live) t else null
                    previous?.let { drawSongArtwork(it, 1f, drift) }
                    current?.let { drawSongArtwork(it, if (previous != null) artworkFade.value else 1f, drift) }
                    // Stronger intensity lets more of the artwork through the readability veil.
                    val veil = 0.78f - 0.43f * songIntensity
                    drawRect(if (dark) Color.Black.copy(alpha = veil) else Color.White.copy(alpha = veil + 0.05f))
                    drawMeritGlow(colorScheme, strengthScale = 0.5f)
                }

                songColorsOnly -> drawMeritAuroraFlow(colorScheme, t, strengthScale = 0.6f + 0.8f * songIntensity)

                photo != null -> {
                    drawMeritPhoto(photo, dim)
                    drawMeritGlow(colorScheme, strengthScale = 0.6f)
                }

                style == MeritBackgroundStyle.AURORA_FLOW -> drawMeritAuroraFlow(colorScheme, t)

                style == MeritBackgroundStyle.STARFIELD -> {
                    drawMeritGlow(colorScheme, strengthScale = 0.8f)
                    drawMeritStars(stars, t)
                }

                style == MeritBackgroundStyle.WAVES -> drawMeritWaves(colorScheme, t)

                else -> drawMeritGlow(colorScheme)
            }
        }
    }

private const val LIVE_BACKGROUND_CYCLE_MS = 24_000

private fun ColorScheme.auroraStrength(): Float = if (surface.luminance() < 0.5f) 0.30f else 0.16f

/** The default Merit glow: primary light from the top start corner and accent light from the top end. */
private fun DrawScope.drawMeritGlow(
    colorScheme: ColorScheme,
    strengthScale: Float = 1f,
) {
    val strength = colorScheme.auroraStrength() * strengthScale
    val radius = maxOf(size.width, size.height * 0.5f)
    drawRect(
        brush =
            Brush.radialGradient(
                colors = listOf(colorScheme.primary.copy(alpha = strength), Color.Transparent),
                center = Offset(size.width * 0.1f, 0f),
                radius = radius,
            ),
    )
    drawRect(
        brush =
            Brush.radialGradient(
                colors = listOf(colorScheme.secondary.copy(alpha = strength * 0.8f), Color.Transparent),
                center = Offset(size.width * 0.95f, size.height * 0.06f),
                radius = radius * 0.75f,
            ),
    )
}

private const val SONG_ARTWORK_FADE_MS = 900

/** The song's small pre-blurred artwork, stretched to fill; smooth filtering turns it into soft colour fields. */
private fun DrawScope.drawSongArtwork(
    artwork: ImageBitmap,
    alpha: Float,
    drift: Float?,
) {
    // Moving: a slow zoom and pan, like a camera breathing over the cover.
    val angle = (drift ?: 0f) * 2f * PI.toFloat()
    val zoom = if (drift == null) 1f else 1.18f + 0.06f * sin(angle * 2f)
    val side = maxOf(size.width, size.height) * zoom
    val panX = if (drift == null) 0f else side * 0.05f * cos(angle)
    val panY = if (drift == null) 0f else side * 0.04f * sin(angle)
    drawImage(
        image = artwork,
        dstOffset = IntOffset(((size.width - side) / 2f + panX).roundToInt(), ((size.height - side) / 2f + panY).roundToInt()),
        dstSize = IntSize(side.roundToInt(), side.roundToInt()),
        alpha = alpha,
        filterQuality = FilterQuality.High,
    )
}

/** The user's photo, cropped to fill, dimmed so text stays readable. */
private fun DrawScope.drawMeritPhoto(
    photo: ImageBitmap,
    dim: Float,
) {
    val scale = maxOf(size.width / photo.width, size.height / photo.height)
    val srcWidth = (size.width / scale).roundToInt().coerceIn(1, photo.width)
    val srcHeight = (size.height / scale).roundToInt().coerceIn(1, photo.height)
    drawImage(
        image = photo,
        srcOffset = IntOffset((photo.width - srcWidth) / 2, (photo.height - srcHeight) / 2),
        srcSize = IntSize(srcWidth, srcHeight),
        dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
    )
    drawRect(Color.Black.copy(alpha = dim))
}

/** Live: three glows drifting slowly around the screen. */
private fun DrawScope.drawMeritAuroraFlow(
    colorScheme: ColorScheme,
    t: Float,
    strengthScale: Float = 1.3f,
) {
    val strength = colorScheme.auroraStrength() * strengthScale
    val angle = t * 2f * PI.toFloat()
    val radius = maxOf(size.width, size.height * 0.45f)
    val blobs =
        listOf(
            Triple(colorScheme.primary, Offset(0.25f + 0.2f * sin(angle), 0.12f + 0.1f * cos(angle)), 1f),
            Triple(colorScheme.secondary, Offset(0.8f + 0.15f * cos(angle * 2f), 0.3f + 0.12f * sin(angle)), 0.8f),
            Triple(colorScheme.tertiary, Offset(0.4f + 0.25f * sin(angle + 2f), 0.7f + 0.1f * cos(angle * 2f)), 0.7f),
        )
    blobs.forEach { (color, center, scale) ->
        drawRect(
            brush =
                Brush.radialGradient(
                    colors = listOf(color.copy(alpha = strength), Color.Transparent),
                    center = Offset(size.width * center.x, size.height * center.y),
                    radius = radius * scale,
                ),
        )
    }
}

internal class MeritStar(
    val x: Float,
    val y: Float,
    val radius: Float,
    val phase: Float,
    val speed: Int,
)

private fun meritStars(): List<MeritStar> {
    val random = Random(7)
    return List(90) {
        MeritStar(
            x = random.nextFloat(),
            y = random.nextFloat(),
            radius = 0.6f + random.nextFloat() * 1.6f,
            phase = random.nextFloat(),
            speed = 1 + random.nextInt(3),
        )
    }
}

/** Live: twinkling stars that drift slowly upwards. */
private fun DrawScope.drawMeritStars(
    stars: List<MeritStar>,
    t: Float,
) {
    val density = size.minDimension / 400f
    stars.forEach { star ->
        val twinkle = 0.25f + 0.75f * abs(sin((t * star.speed * 6f + star.phase) * PI.toFloat()))
        val y = ((star.y - t * 0.15f * star.speed) % 1f + 1f) % 1f
        drawCircle(
            color = Color.White.copy(alpha = 0.85f * twinkle),
            radius = star.radius * density,
            center = Offset(star.x * size.width, y * size.height),
        )
    }
}

/** Live: soft gradient waves rolling across the bottom and top of the screen. */
private fun DrawScope.drawMeritWaves(
    colorScheme: ColorScheme,
    t: Float,
) {
    drawMeritGlow(colorScheme, strengthScale = 0.6f)
    val strength = colorScheme.auroraStrength()
    val shift = t * 2f * PI.toFloat()
    listOf(0.78f to 0f, 0.84f to 2f, 0.9f to 4f).forEachIndexed { index, (base, offset) ->
        val path = Path()
        val amplitude = size.height * (0.025f + index * 0.01f)
        path.moveTo(0f, size.height)
        val steps = 48
        for (step in 0..steps) {
            val x = size.width * step / steps
            val y = size.height * base + amplitude * sin(step / steps.toFloat() * 2f * PI.toFloat() * (1 + index) + shift * (1 + index * 0.5f) + offset)
            path.lineTo(x, y)
        }
        path.lineTo(size.width, size.height)
        path.close()
        drawPath(
            path = path,
            brush =
                Brush.horizontalGradient(
                    listOf(
                        colorScheme.primary.copy(alpha = strength * 0.9f),
                        colorScheme.secondary.copy(alpha = strength * 0.9f),
                    ),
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
