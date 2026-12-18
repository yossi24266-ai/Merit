package com.metrolist.android.playback

import android.os.SystemClock
import androidx.media3.common.C
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.AudioProcessorChain
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.audio.SonicAudioProcessor
import com.merit.stretch.StretchNative
import com.metrolist.shared.settings.Settings
import java.nio.ByteBuffer
import kotlin.math.abs
import kotlin.math.roundToLong

/**
 * Speed and pitch through Rubber Band (independent changes) or a sinc resampler (pitch linked to speed),
 * replacing Media3's Sonic, whose pitch shifting smears chords and adds a metallic buzz.
 */
internal class StretchAudioProcessor : BaseAudioProcessor() {
    @Volatile private var speed = 1f

    @Volatile private var pitch = 1f
    private var handle = 0L
    private var finer = true
    private var scratch: ByteBuffer = ByteBuffer.allocateDirect(0)
    private var loadWindowAudioUs = 0L
    private var loadWindowCpuNs = 0L

    fun setParameters(
        speed: Float,
        pitch: Float,
    ) {
        this.speed = speed
        this.pitch = pitch
    }

    override fun onConfigure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        if (inputAudioFormat.encoding != C.ENCODING_PCM_16BIT) throw AudioProcessor.UnhandledAudioFormatException(inputAudioFormat)
        return inputAudioFormat
    }

    // Media3 configures processors once per format but re-checks isActive on every flush, which is when new
    // playback parameters take effect, so activity has to follow the current speed and pitch like Sonic's does.
    override fun isActive(): Boolean = super.isActive() && (speed != 1f || pitch != 1f)

    override fun getDurationAfterProcessorApplied(durationUs: Long): Long =
        if (isActive) (durationUs / speed.toDouble()).roundToLong() else durationUs

    override fun queueInput(inputBuffer: ByteBuffer) {
        val handle = handle
        val bytesPerFrame = inputAudioFormat.bytesPerFrame
        val frames = inputBuffer.remaining() / bytesPerFrame
        if (frames == 0) return
        if (handle == 0L) {
            // Never go silent if the engine couldn't start; play at normal speed instead.
            replaceOutputBuffer(inputBuffer.remaining()).put(inputBuffer).flip()
            return
        }
        val bytes = frames * bytesPerFrame
        val started = SystemClock.elapsedRealtimeNanos()
        if (inputBuffer.isDirect) {
            StretchNative.nProcess(handle, inputBuffer, inputBuffer.position(), frames, false)
        } else {
            if (scratch.capacity() < bytes) scratch = ByteBuffer.allocateDirect(bytes)
            scratch.clear()
            scratch.put(inputBuffer.duplicate().apply { limit(position() + bytes) })
            StretchNative.nProcess(handle, scratch, 0, frames, false)
        }
        inputBuffer.position(inputBuffer.position() + bytes)
        trackLoad(frames, SystemClock.elapsedRealtimeNanos() - started)
    }

    override fun onQueueEndOfStream() {
        if (handle != 0L) StretchNative.nProcess(handle, scratch, 0, 0, true)
    }

    override fun getOutput(): ByteBuffer {
        val handle = handle
        if (handle != 0L) {
            val frames = StretchNative.nAvailable(handle)
            if (frames > 0) {
                val bytesPerFrame = inputAudioFormat.bytesPerFrame
                val buffer = replaceOutputBuffer(frames * bytesPerFrame)
                val written = StretchNative.nRetrieve(handle, buffer, buffer.position(), frames)
                buffer.limit(buffer.position() + written * bytesPerFrame)
            }
        }
        return super.getOutput()
    }

    override fun isEnded(): Boolean = super.isEnded() && (handle == 0L || StretchNative.nAvailable(handle) < 0)

    override fun onFlush(streamMetadata: AudioProcessor.StreamMetadata) {
        release()
        if (!isActive) return
        finer = Settings.shared.stretchBestQuality && !finerTooSlow
        create()
    }

    override fun onReset() {
        release()
        speed = 1f
        pitch = 1f
    }

    private fun create() {
        handle =
            StretchNative.nCreate(
                inputAudioFormat.sampleRate,
                inputAudioFormat.channelCount,
                speed.toDouble(),
                pitch.toDouble(),
                finer,
                Settings.shared.stretchNaturalVoices,
            )
        loadWindowAudioUs = 0L
        loadWindowCpuNs = 0L
    }

    private fun release() {
        if (handle != 0L) StretchNative.nDestroy(handle)
        handle = 0L
    }

    // The finer engine costs several times more CPU; a slow phone that can't keep up switches to the faster
    // engine instead of stuttering.
    private fun trackLoad(
        frames: Int,
        cpuNs: Long,
    ) {
        if (!finer || speed == pitch) return
        loadWindowAudioUs += frames * C.MICROS_PER_SECOND / inputAudioFormat.sampleRate
        loadWindowCpuNs += cpuNs
        if (loadWindowAudioUs < LOAD_WINDOW_US) return
        val load = loadWindowCpuNs / 1000.0 / loadWindowAudioUs
        loadWindowAudioUs = 0L
        loadWindowCpuNs = 0L
        if (load > MAX_FINER_LOAD) {
            finerTooSlow = true
            finer = false
            release()
            create()
        }
    }

    private companion object {
        const val LOAD_WINDOW_US = 3_000_000L
        const val MAX_FINER_LOAD = 0.5

        @Volatile var finerTooSlow = false
    }
}

/** Media3's default chain with Sonic swapped for [StretchAudioProcessor]. */
internal class StretchAudioProcessorChain(
    private val delegate: AudioProcessorChain,
    private val stretch: StretchAudioProcessor,
) : AudioProcessorChain by delegate {
    @Volatile private var speed = 1f

    private val processors: Array<AudioProcessor> =
        delegate.audioProcessors
            .map { processor -> if (processor is SonicAudioProcessor) stretch else processor }
            .toTypedArray()

    override fun getAudioProcessors(): Array<AudioProcessor> = processors

    override fun applyPlaybackParameters(playbackParameters: PlaybackParameters): PlaybackParameters {
        speed = playbackParameters.speed
        stretch.setParameters(playbackParameters.speed, playbackParameters.pitch)
        return playbackParameters
    }

    override fun getMediaDuration(playoutDuration: Long): Long =
        if (abs(speed - 1f) < 1e-6f) playoutDuration else (playoutDuration * speed.toDouble()).roundToLong()
}
