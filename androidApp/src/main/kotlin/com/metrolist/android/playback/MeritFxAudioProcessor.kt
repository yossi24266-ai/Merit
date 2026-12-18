package com.metrolist.android.playback

import androidx.compose.runtime.snapshots.Snapshot
import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import com.merit.stretch.MeritFxNative
import com.metrolist.shared.playback.MeritEffects
import java.nio.ByteBuffer

/**
 * Merit's sound effects (rooms, 8D, bass boost, karaoke and remix drums). It stays in the chain so effects
 * can be switched on mid-song, and copies audio straight through while every effect is off.
 */
internal class MeritFxAudioProcessor : BaseAudioProcessor() {
    private var handle = 0L
    private var applied: FloatArray? = null
    private var framesSinceCheck = Int.MAX_VALUE

    /** DJ Mix: a high-pass sweep (Hz) applied during a transition, 0 when off. */
    @Volatile var transitionHighpassHz = 0f

    /** DJ Mix: how much echo to send the song out on, 0..1. */
    @Volatile var transitionEcho = 0f

    /** The playing song's tempo, for beat-matched transitions; 0 until the beat is clear. */
    val bpm: Float
        get() = handle.takeIf { it != 0L }?.let { MeritFxNative.nBpm(it) } ?: 0f

    override fun onConfigure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        if (inputAudioFormat.encoding != C.ENCODING_PCM_16BIT) return AudioProcessor.AudioFormat.NOT_SET
        return inputAudioFormat
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val bytesPerFrame = inputAudioFormat.bytesPerFrame
        val frames = inputBuffer.remaining() / bytesPerFrame
        if (frames == 0) return
        val bytes = frames * bytesPerFrame
        refreshParameters(frames)
        val output = replaceOutputBuffer(bytes)
        output.put(inputBuffer.duplicate().apply { limit(position() + bytes) })
        output.flip()
        inputBuffer.position(inputBuffer.position() + bytes)
        val handle = handle
        if (handle != 0L && applied != null) MeritFxNative.nProcess(handle, output, 0, frames)
    }

    override fun onFlush(streamMetadata: AudioProcessor.StreamMetadata) {
        release()
        if (!isActive) return
        handle = MeritFxNative.nCreate(inputAudioFormat.sampleRate, inputAudioFormat.channelCount)
        applied = null
        framesSinceCheck = Int.MAX_VALUE
    }

    override fun onReset() = release()

    // Settings live in Compose state; reading a snapshot a few times a second is enough to feel instant.
    private fun refreshParameters(frames: Int) {
        framesSinceCheck += frames
        val highpass = transitionHighpassHz
        val echo = transitionEcho
        val transitioning = highpass > 0f || echo > 0f
        // Transitions sweep quickly, so they're followed every 20 ms instead of every 100 ms.
        if (framesSinceCheck < inputAudioFormat.sampleRate / if (transitioning || applied != null) 50 else 10) return
        framesSinceCheck = 0
        val handle = handle.takeIf { it != 0L } ?: return
        var next = Snapshot.withoutReadObservation { if (MeritEffects.active) MeritEffects.parameters() else null }
        if (transitioning) {
            next = (next ?: MeritEffects.neutral()).also { p ->
                p[MeritEffects.HIGHPASS_HZ] = maxOf(p[MeritEffects.HIGHPASS_HZ], highpass)
                if (echo > 0f) {
                    p[MeritEffects.REVERB_MIX] = maxOf(p[MeritEffects.REVERB_MIX], echo * 0.6f)
                    p[MeritEffects.REVERB_SIZE] = maxOf(p[MeritEffects.REVERB_SIZE], 0.9f)
                    p[MeritEffects.REVERB_PREDELAY_MS] = maxOf(p[MeritEffects.REVERB_PREDELAY_MS], 80f)
                }
            }
        }
        if (next == null) {
            applied = null
            return
        }
        if (applied?.contentEquals(next) == true) return
        // Turning effects on starts from a clean slate so old reverb tails don't burst in.
        if (applied == null) MeritFxNative.nReset(handle)
        MeritFxNative.nSet(handle, next)
        applied = next
    }

    private fun release() {
        if (handle != 0L) MeritFxNative.nDestroy(handle)
        handle = 0L
        applied = null
    }
}
