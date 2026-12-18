package com.metrolist.shared.ui.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.metrolist.shared.equalizer.AudioSpectrumMeter
import com.metrolist.shared.ui.theme.asVividTone
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.pow

private const val BAR_COUNT = 96
private const val FRAME_INTERVAL_NS = 33_000_000L

/** Smoothed bar heights for the visualizer ring, 0..1, updated about 30 times a second while playing. */
private class VisualizerState {
    val bars = FloatArray(BAR_COUNT)
    var bass = 0f
    var frame by mutableLongStateOf(0L)
}

/**
 * Merit's visualizer: bars that pulse around the outside of [shape] with the music, mirrored so the bass
 * sits at both ends of the ring, coloured from [primary] to [secondary], with a glow that breathes on the
 * kick. Bars settle to a thin outline while paused.
 */
fun Modifier.meritVisualizer(
    enabled: Boolean,
    playing: Boolean,
    shape: Shape,
    primary: Color,
    secondary: Color,
): Modifier =
    if (!enabled) {
        this
    } else {
        composed {
            val state = remember { VisualizerState() }
            DisposableEffect(Unit) {
                AudioSpectrumMeter.addConsumer()
                onDispose { AudioSpectrumMeter.removeConsumer() }
            }
            LaunchedEffect(playing) {
                var last = 0L
                while (true) {
                    val now = withFrameNanos { it }
                    if (now - last < FRAME_INTERVAL_NS) continue
                    last = now
                    val levels = if (playing) withContext(Dispatchers.Default) { AudioSpectrumMeter.levels() } else null
                    update(state, levels)
                    state.frame = now
                    // Once everything has settled while paused there is nothing left to animate.
                    if (!playing && state.bars.all { it < 0.002f } && state.bass < 0.002f) break
                }
            }
            val vividPrimary = primary.asVividTone()
            val vividSecondary = secondary.asVividTone()
            drawBehind {
                state.frame // Read so each new frame redraws.
                if (size.minDimension <= 0f) return@drawBehind
                val path = Path().apply { addOutline(shape.createOutline(size, layoutDirection, this@drawBehind)) }
                val measure = PathMeasure().apply { setPath(path, true) }
                val length = measure.length
                if (length <= 0f) return@drawBehind
                val gap = 6.dp.toPx()
                val maxBar = 30.dp.toPx()
                val barWidth = (length / BAR_COUNT * 0.5f).coerceIn(1.5f, 6.dp.toPx())
                // Breathing glow on the low end.
                drawPath(
                    path,
                    color = vividPrimary.copy(alpha = 0.18f + 0.35f * state.bass),
                    style = Stroke(width = 4.dp.toPx() + 14.dp.toPx() * state.bass),
                )
                for (i in 0 until BAR_COUNT) {
                    val u = (i + 0.5f) / BAR_COUNT
                    val distance = u * length
                    val position = measure.getPosition(distance)
                    val tangent = measure.getTangent(distance)
                    // Outward normal: perpendicular to the direction of travel around the outline.
                    var nx = tangent.y
                    var ny = -tangent.x
                    val center = Offset(size.width / 2f, size.height / 2f)
                    if ((position.x - center.x) * nx + (position.y - center.y) * ny < 0f) {
                        nx = -nx
                        ny = -ny
                    }
                    val height = 2.dp.toPx() + maxBar * state.bars[i]
                    val start = Offset(position.x + nx * gap, position.y + ny * gap)
                    val end = Offset(start.x + nx * height, start.y + ny * height)
                    val mirror = 1f - abs(2f * u - 1f)
                    drawLine(
                        color = lerp(vividPrimary, vividSecondary, mirror).copy(alpha = 0.92f),
                        start = start,
                        end = end,
                        strokeWidth = barWidth,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
    }

private fun update(
    state: VisualizerState,
    levels: FloatArray?,
) {
    val bands = levels?.size ?: 0
    for (i in 0 until BAR_COUNT) {
        val target =
            if (levels == null || bands == 0) {
                0f
            } else {
                // Mirror the spectrum so the ring is symmetric: bass at the ends, treble in the middle.
                val u = (i + 0.5f) / BAR_COUNT
                val mirrored = 1f - abs(2f * u - 1f)
                val position = mirrored * (bands - 1)
                val low = position.toInt().coerceIn(0, bands - 1)
                val high = (low + 1).coerceAtMost(bands - 1)
                val frac = position - low
                val raw = levels[low] * (1f - frac) + levels[high] * frac
                // Meter levels span -60..0 dB; music lives in the top half, so stretch that range out.
                val shaped = ((raw - 0.38f) / 0.55f).coerceIn(0f, 1f).pow(1.4f)
                // Treble is naturally quieter; lift it so the whole ring moves.
                shaped * (1f + 0.6f * mirrored)
            }.coerceIn(0f, 1f)
        val current = state.bars[i]
        state.bars[i] = if (target > current) current + (target - current) * 0.6f else current * 0.82f + target * 0.18f
    }
    val bassTarget =
        if (levels == null || levels.size < 3) {
            0f
        } else {
            ((max(levels[0], max(levels[1], levels[2])) - 0.45f) / 0.45f).coerceIn(0f, 1f).pow(2f)
        }
    state.bass = if (bassTarget > state.bass) bassTarget else state.bass * 0.88f
}
