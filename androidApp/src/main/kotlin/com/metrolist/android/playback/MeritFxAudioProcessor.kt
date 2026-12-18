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
        if (framesSinceCheck < inputAudioFormat.sampleRate / 10) return
        framesSinceCheck = 0
        val handle = handle.takeIf { it != 0L } ?: return
        val next = Snapshot.withoutReadObservation { if (MeritEffects.active) MeritEffects.parameters() else null }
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
