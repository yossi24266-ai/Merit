package com.metrolist.shared.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toArgb
import com.materialkolor.hct.Hct
import kotlin.math.abs

/**
 * The "Match the song" look: theme colours and a blurred backdrop taken from the current song's artwork.
 * Each platform fills this in when the song changes; it stays empty while the option is off.
 */
object MeritSongMood {
    var colors: CustomThemeColors? by mutableStateOf(null)
    var artwork: ImageBitmap? by mutableStateOf(null)

    fun clear() {
        colors = null
        artwork = null
    }
}

/** Side length of the small artwork copy that the backdrop is blurred from. */
const val SONG_MOOD_ARTWORK_SIZE = 48

private const val HUE_BINS = 24
private const val MIN_ACCENT_HUE_GAP = 35.0

/**
 * Picks secondary and tertiary accents from [pixels] that differ in hue from [primary], so the theme
 * carries the artwork's other colours instead of shades of one. Falls back to neighbouring hues for
 * single-colour artwork.
 */
fun songMoodColors(
    pixels: IntArray,
    primary: Color,
): CustomThemeColors {
    val primaryHct = Hct.fromInt(primary.toArgb())
    val weights = DoubleArray(HUE_BINS)
    val chromaSums = DoubleArray(HUE_BINS)
    val toneSums = DoubleArray(HUE_BINS)
    for (argb in pixels) {
        val hct = Hct.fromInt(argb or (0xFF shl 24))
        if (hct.chroma < 12.0 || hct.tone < 12.0 || hct.tone > 95.0) continue
        val bin = ((hct.hue / 360.0) * HUE_BINS).toInt().coerceIn(0, HUE_BINS - 1)
        weights[bin] += hct.chroma
        chromaSums[bin] += hct.chroma * hct.chroma
        toneSums[bin] += hct.tone * hct.chroma
    }
    val accents =
        weights.indices
            .filter { weights[it] > 0.0 && hueDistance(binHue(it), primaryHct.hue) >= MIN_ACCENT_HUE_GAP }
            .sortedByDescending { weights[it] }
            .fold(mutableListOf<Int>()) { chosen, bin ->
                if (chosen.size < 2 && chosen.all { hueDistance(binHue(it), binHue(bin)) >= MIN_ACCENT_HUE_GAP }) chosen += bin
                chosen
            }.map { bin ->
                val chroma = (chromaSums[bin] / weights[bin]).coerceIn(36.0, 90.0)
                val tone = (toneSums[bin] / weights[bin]).coerceIn(45.0, 75.0)
                Color(Hct.from(binHue(bin), chroma, tone).toInt())
            }
    val fallbackChroma = primaryHct.chroma.coerceAtLeast(36.0)
    val secondary = accents.getOrNull(0) ?: Color(Hct.from((primaryHct.hue + 40.0) % 360.0, fallbackChroma, 65.0).toInt())
    val tertiary = accents.getOrNull(1) ?: Color(Hct.from((primaryHct.hue + 320.0) % 360.0, fallbackChroma, 70.0).toInt())
    return CustomThemeColors(primary = primary, secondary = secondary, tertiary = tertiary, surfaceTint = 60)
}

/** A soft three-pass box blur of a square ARGB image, done in place, so the backdrop has no hard edges. */
fun blurSongMoodArtwork(
    pixels: IntArray,
    size: Int,
    radius: Int = 4,
) {
    val scratch = IntArray(pixels.size)
    repeat(3) {
        boxBlur(pixels, scratch, size, radius, horizontal = true)
        boxBlur(scratch, pixels, size, radius, horizontal = false)
    }
}

private fun boxBlur(
    source: IntArray,
    target: IntArray,
    size: Int,
    radius: Int,
    horizontal: Boolean,
) {
    for (line in 0 until size) {
        for (i in 0 until size) {
            var r = 0
            var g = 0
            var b = 0
            for (k in -radius..radius) {
                val j = (i + k).coerceIn(0, size - 1)
                val p = if (horizontal) source[line * size + j] else source[j * size + line]
                r += (p shr 16) and 0xFF
                g += (p shr 8) and 0xFF
                b += p and 0xFF
            }
            val n = radius * 2 + 1
            val out = (0xFF shl 24) or ((r / n) shl 16) or ((g / n) shl 8) or (b / n)
            if (horizontal) target[line * size + i] = out else target[i * size + line] = out
        }
    }
}

private fun binHue(bin: Int): Double = (bin + 0.5) * 360.0 / HUE_BINS

private fun hueDistance(
    a: Double,
    b: Double,
): Double {
    val d = abs(a - b) % 360.0
    return if (d > 180.0) 360.0 - d else d
}
