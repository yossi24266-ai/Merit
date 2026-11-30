package com.metrolist.android.playback

import android.content.Context
import android.media.AudioFormat
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import com.metrolist.shared.model.SongItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.time.Duration.Companion.minutes

/** Formats a song can be saved in. [extension] is null for the original file, which keeps its own extension. */
enum class AudioExportFormat(
    val extension: String?,
) {
    ORIGINAL(null),
    M4A("m4a"),
    MP4("mp4"),
    WAV("wav"),
}

/** A part of a song to save, in microseconds from the start. */
data class AudioExportRange(
    val startUs: Long,
    val endUs: Long,
)

class AudioExportFailedException(
    message: String,
) : Exception(message)

/** Saves a copy of a song to a file the user picked, converting it when needed. */
class AudioFileExporter(
    private val context: Context,
    private val audioCacheManager: AudioCacheManager,
    private val downloadManager: SongDownloadManager,
) {
    /** True when the song has to be downloaded before it can be saved. */
    suspend fun needsDownload(song: SongItem): Boolean = !audioCacheManager.isDownloaded(song.id) && !audioCacheManager.isCached(song.id)

    /** The file extension the original format would get, used to suggest a file name. */
    suspend fun originalExtension(song: SongItem): String =
        when (audioCacheManager.storedMimeType(song.id)?.lowercase()) {
            "audio/webm" -> "webm"
            "audio/mp4", "audio/x-m4a", "audio/aac", "audio/mp4a-latm" -> "m4a"
            "audio/mpeg", "audio/mp3" -> "mp3"
            "audio/flac" -> "flac"
            else -> "opus"
        }

    suspend fun export(
        song: SongItem,
        format: AudioExportFormat,
        destination: Uri,
        range: AudioExportRange? = null,
    ) = withContext(Dispatchers.IO) {
        if (range != null && format == AudioExportFormat.ORIGINAL) {
            throw AudioExportFailedException("A part of a song can't be saved in the original format")
        }
        val workDir = File(context.cacheDir, "merit_export").apply { mkdirs() }
        val safeId = song.id.replace(Regex("[^A-Za-z0-9_-]"), "_") + "_" + System.nanoTime()
        val source = File(workDir, "$safeId.source")
        val pcm = File(workDir, "$safeId.pcm")
        val converted = File(workDir, "$safeId.converted")
        try {
            if (audioCacheManager.copyStoredAudio(song.id, source) == null) {
                downloadAndWait(song)
                audioCacheManager.copyStoredAudio(song.id, source)
                    ?: throw AudioExportFailedException("The song could not be downloaded")
            }
            val output =
                when (format) {
                    AudioExportFormat.ORIGINAL -> {
                        source
                    }

                    AudioExportFormat.WAV -> {
                        val pcmFormat = decodeToPcm(source, pcm, range)
                        writeWav(pcm, pcmFormat, converted, song)
                        converted
                    }

                    AudioExportFormat.M4A, AudioExportFormat.MP4 -> {
                        val pcmFormat = decodeToPcm(source, pcm, range)
                        encodeAac(pcm, pcmFormat, converted)
                        converted
                    }
                }
            val stream =
                context.contentResolver.openOutputStream(destination, "w")
                    ?: throw AudioExportFailedException("Could not open the destination file")
            stream.use { target -> output.inputStream().use { it.copyTo(target) } }
        } finally {
            source.delete()
            pcm.delete()
            converted.delete()
        }
    }

    private suspend fun downloadAndWait(song: SongItem) {
        downloadManager.download(song)
        withTimeoutOrNull(30.minutes) {
            downloadManager.requests.first { requests ->
                val request = requests.firstOrNull { it.song.id == song.id }
                request == null ||
                    request.state == DownloadQueueState.COMPLETED ||
                    request.state == DownloadQueueState.FAILED ||
                    request.state == DownloadQueueState.CANCELLED
            }
        } ?: throw AudioExportFailedException("The download did not finish in time")
    }

    private data class PcmFormat(
        val sampleRate: Int,
        val channels: Int,
    )

    /** Decodes [source], or only [range] of it, to interleaved 16-bit little-endian PCM in [target]. */
    private suspend fun decodeToPcm(
        source: File,
        target: File,
        range: AudioExportRange? = null,
    ): PcmFormat {
        val extractor = MediaExtractor()
        var decoder: MediaCodec? = null
        try {
            extractor.setDataSource(source.absolutePath)
            val track =
                (0 until extractor.trackCount).firstOrNull { index ->
                    extractor.getTrackFormat(index).getString(MediaFormat.KEY_MIME)?.startsWith("audio/") == true
                } ?: throw AudioExportFailedException("No audio track found")
            extractor.selectTrack(track)
            val inputFormat = extractor.getTrackFormat(track)
            val mime = inputFormat.getString(MediaFormat.KEY_MIME)!!
            val codec = MediaCodec.createDecoderByType(mime)
            decoder = codec
            codec.configure(inputFormat, null, null, 0)
            codec.start()
            if (range != null && range.startUs > 0) extractor.seekTo(range.startUs, MediaExtractor.SEEK_TO_PREVIOUS_SYNC)

            var sampleRate = inputFormat.getInteger(MediaFormat.KEY_SAMPLE_RATE)
            var channels = inputFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
            var floatPcm = false
            val info = MediaCodec.BufferInfo()
            var inputDone = false
            var outputDone = false
            BufferedOutputStream(target.outputStream()).use { out ->
                while (!outputDone) {
                    currentCoroutineContext().ensureActive()
                    if (!inputDone) {
                        val inIndex = codec.dequeueInputBuffer(TIMEOUT_US)
                        if (inIndex >= 0) {
                            val buffer = codec.getInputBuffer(inIndex)!!
                            val size = extractor.readSampleData(buffer, 0)
                            // Stop reading a little after the end of the part being saved.
                            val pastRange = range != null && size >= 0 && extractor.sampleTime > range.endUs + RANGE_READ_AHEAD_US
                            if (size < 0 || pastRange) {
                                codec.queueInputBuffer(inIndex, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                                inputDone = true
                            } else {
                                codec.queueInputBuffer(inIndex, 0, size, extractor.sampleTime, 0)
                                extractor.advance()
                            }
                        }
                    }
                    val outIndex = codec.dequeueOutputBuffer(info, TIMEOUT_US)
                    when {
                        outIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                            val format = codec.outputFormat
                            sampleRate = format.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                            channels = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
                            floatPcm =
                                format.containsKey(MediaFormat.KEY_PCM_ENCODING) &&
                                format.getInteger(MediaFormat.KEY_PCM_ENCODING) == AudioFormat.ENCODING_PCM_FLOAT
                        }

                        outIndex >= 0 -> {
                            if (info.size > 0) {
                                val buffer = codec.getOutputBuffer(outIndex)!!
                                buffer.position(info.offset)
                                buffer.limit(info.offset + info.size)
                                val data = if (floatPcm) floatToPcm16(buffer) else ByteArray(info.size).also { buffer.get(it) }
                                writeInRange(out, data, info.presentationTimeUs, sampleRate, channels, range)
                            }
                            codec.releaseOutputBuffer(outIndex, false)
                            if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) outputDone = true
                        }
                    }
                }
            }
            if (target.length() == 0L) throw AudioExportFailedException("The audio could not be decoded")
            return PcmFormat(sampleRate, channels)
        } finally {
            runCatching { decoder?.stop() }
            runCatching { decoder?.release() }
            extractor.release()
        }
    }

    /** Writes the frames of [data] that fall inside [range], or all of them when there is no range. */
    private fun writeInRange(
        out: BufferedOutputStream,
        data: ByteArray,
        startUs: Long,
        sampleRate: Int,
        channels: Int,
        range: AudioExportRange?,
    ) {
        if (range == null) {
            out.write(data)
            return
        }
        val bytesPerFrame = channels * 2
        val frames = data.size / bytesPerFrame
        val first = ((range.startUs - startUs) * sampleRate / 1_000_000L).coerceIn(0L, frames.toLong()).toInt()
        val last = ((range.endUs - startUs) * sampleRate / 1_000_000L).coerceIn(first.toLong(), frames.toLong()).toInt()
        if (last > first) out.write(data, first * bytesPerFrame, (last - first) * bytesPerFrame)
    }

    private fun floatToPcm16(buffer: ByteBuffer): ByteArray {
        val floats = buffer.order(ByteOrder.nativeOrder()).asFloatBuffer()
        val out = ByteBuffer.allocate(floats.remaining() * 2).order(ByteOrder.LITTLE_ENDIAN)
        while (floats.hasRemaining()) {
            out.putShort((floats.get().coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort())
        }
        return out.array()
    }

    private fun writeWav(
        pcm: File,
        format: PcmFormat,
        target: File,
        song: SongItem,
    ) {
        val info = wavInfoChunk(song)
        val dataSize = pcm.length()
        if (dataSize + 36 + info.size > UInt.MAX_VALUE.toLong()) throw AudioExportFailedException("The song is too long for WAV")
        val header =
            ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
                put("RIFF".toByteArray(Charsets.US_ASCII))
                putInt((36 + info.size + dataSize).toInt())
                put("WAVE".toByteArray(Charsets.US_ASCII))
                put("fmt ".toByteArray(Charsets.US_ASCII))
                putInt(16)
                putShort(1)
                putShort(format.channels.toShort())
                putInt(format.sampleRate)
                putInt(format.sampleRate * format.channels * 2)
                putShort((format.channels * 2).toShort())
                putShort(16)
                // Header continues after the INFO chunk with "data" and its size.
            }
        RandomAccessFile(target, "rw").use { file ->
            file.setLength(0)
            file.write(header.array(), 0, 36)
            file.write(info)
            val dataHeader = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN)
            dataHeader.put("data".toByteArray(Charsets.US_ASCII))
            dataHeader.putInt(dataSize.toInt())
            file.write(dataHeader.array())
            BufferedInputStream(pcm.inputStream()).use { input ->
                val buffer = ByteArray(64 * 1024)
                while (true) {
                    val read = input.read(buffer)
                    if (read <= 0) break
                    file.write(buffer, 0, read)
                }
            }
        }
    }

    /** A RIFF LIST/INFO chunk carrying the title and artist so players show them. */
    private fun wavInfoChunk(song: SongItem): ByteArray {
        val fields =
            listOfNotNull(
                "INAM" to song.title,
                song.artists.joinToString(", ") { it.name }.takeIf(String::isNotBlank)?.let { "IART" to it },
            )
        val body = ByteArrayOutputStream()
        body.write("INFO".toByteArray(Charsets.US_ASCII))
        fields.forEach { (id, value) ->
            val text = value.toByteArray(Charsets.UTF_8) + 0.toByte()
            val padded = if (text.size % 2 == 1) text + 0.toByte() else text
            body.write(id.toByteArray(Charsets.US_ASCII))
            body.write(ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(text.size).array())
            body.write(padded)
        }
        val content = body.toByteArray()
        return "LIST".toByteArray(Charsets.US_ASCII) +
            ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(content.size).array() +
            content
    }

    /** Encodes 16-bit PCM to AAC-LC inside an MPEG-4 container. */
    private suspend fun encodeAac(
        pcm: File,
        format: PcmFormat,
        target: File,
    ) {
        val channels = format.channels.coerceIn(1, 2)
        val sourceChannels = format.channels
        val mediaFormat =
            MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, format.sampleRate, channels).apply {
                setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
                setInteger(MediaFormat.KEY_BIT_RATE, AAC_BIT_RATE)
                setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, PCM_CHUNK_BYTES)
            }
        val encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC)
        target.delete()
        val muxer = MediaMuxer(target.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        var muxerStarted = false
        try {
            encoder.configure(mediaFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            encoder.start()
            val info = MediaCodec.BufferInfo()
            var trackIndex = -1
            var inputDone = false
            var outputDone = false
            var framesFed = 0L
            val bytesPerFrame = channels * 2
            BufferedInputStream(pcm.inputStream(), PCM_CHUNK_BYTES * 2).use { input ->
                var sourceChunk = ByteArray(0)
                while (!outputDone) {
                    currentCoroutineContext().ensureActive()
                    if (!inputDone) {
                        val inIndex = encoder.dequeueInputBuffer(TIMEOUT_US)
                        if (inIndex >= 0) {
                            val buffer = encoder.getInputBuffer(inIndex)!!
                            buffer.clear()
                            val frames = (minOf(buffer.capacity(), PCM_CHUNK_BYTES) / bytesPerFrame).coerceAtLeast(1)
                            val chunkBytes = frames * sourceChannels * 2
                            if (sourceChunk.size != chunkBytes) sourceChunk = ByteArray(chunkBytes)
                            val read = readFully(input, sourceChunk)
                            if (read <= 0) {
                                encoder.queueInputBuffer(inIndex, 0, 0, presentationTimeUs(framesFed, format.sampleRate), MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                                inputDone = true
                            } else {
                                val samples = downmix(sourceChunk, read, sourceChannels, channels)
                                buffer.put(samples)
                                encoder.queueInputBuffer(inIndex, 0, samples.size, presentationTimeUs(framesFed, format.sampleRate), 0)
                                framesFed += samples.size / bytesPerFrame
                            }
                        }
                    }
                    val outIndex = encoder.dequeueOutputBuffer(info, TIMEOUT_US)
                    when {
                        outIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                            trackIndex = muxer.addTrack(encoder.outputFormat)
                            muxer.start()
                            muxerStarted = true
                        }

                        outIndex >= 0 -> {
                            val isConfig = info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG != 0
                            if (!isConfig && info.size > 0 && muxerStarted) {
                                val buffer = encoder.getOutputBuffer(outIndex)!!
                                buffer.position(info.offset)
                                buffer.limit(info.offset + info.size)
                                muxer.writeSampleData(trackIndex, buffer, info)
                            }
                            encoder.releaseOutputBuffer(outIndex, false)
                            if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) outputDone = true
                        }
                    }
                }
            }
            if (!muxerStarted) throw AudioExportFailedException("The audio could not be encoded")
        } finally {
            runCatching { encoder.stop() }
            runCatching { encoder.release() }
            if (muxerStarted) runCatching { muxer.stop() }
            runCatching { muxer.release() }
        }
    }

    private fun readFully(
        input: BufferedInputStream,
        buffer: ByteArray,
    ): Int {
        var total = 0
        while (total < buffer.size) {
            val read = input.read(buffer, total, buffer.size - total)
            if (read <= 0) break
            total += read
        }
        return total
    }

    /** Keeps the first [outChannels] channels when a source has more than AAC stereo allows. */
    private fun downmix(
        source: ByteArray,
        length: Int,
        sourceChannels: Int,
        outChannels: Int,
    ): ByteArray {
        if (sourceChannels == outChannels) return source.copyOf(length)
        val frames = length / (sourceChannels * 2)
        val out = ByteArray(frames * outChannels * 2)
        for (frame in 0 until frames) {
            for (channel in 0 until outChannels) {
                val from = (frame * sourceChannels + channel) * 2
                val to = (frame * outChannels + channel) * 2
                out[to] = source[from]
                out[to + 1] = source[from + 1]
            }
        }
        return out
    }

    private fun presentationTimeUs(
        frames: Long,
        sampleRate: Int,
    ): Long = frames * 1_000_000L / sampleRate

    private companion object {
        const val TIMEOUT_US = 10_000L
        const val RANGE_READ_AHEAD_US = 500_000L
        const val AAC_BIT_RATE = 256_000
        const val PCM_CHUNK_BYTES = 16 * 1024
    }
}
