package com.metrolist.android.playback

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import androidx.compose.runtime.snapshotFlow
import com.metrolist.shared.db.MusicDatabase
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.dj_callout_favorite
import com.metrolist.shared.generated.resources.dj_callout_new
import com.metrolist.shared.generated.resources.dj_callout_same_artist
import com.metrolist.shared.generated.resources.dj_chill_next_1
import com.metrolist.shared.generated.resources.dj_chill_next_2
import com.metrolist.shared.generated.resources.dj_chill_next_3
import com.metrolist.shared.generated.resources.dj_chill_prev_1
import com.metrolist.shared.generated.resources.dj_chill_prev_2
import com.metrolist.shared.generated.resources.dj_chill_prev_3
import com.metrolist.shared.generated.resources.dj_greeting_afternoon
import com.metrolist.shared.generated.resources.dj_greeting_evening
import com.metrolist.shared.generated.resources.dj_greeting_morning
import com.metrolist.shared.generated.resources.dj_greeting_night
import com.metrolist.shared.generated.resources.dj_hype_next_1
import com.metrolist.shared.generated.resources.dj_hype_next_2
import com.metrolist.shared.generated.resources.dj_hype_next_3
import com.metrolist.shared.generated.resources.dj_hype_prev_1
import com.metrolist.shared.generated.resources.dj_hype_prev_2
import com.metrolist.shared.generated.resources.dj_hype_prev_3
import com.metrolist.shared.generated.resources.dj_radio_next_1
import com.metrolist.shared.generated.resources.dj_radio_next_2
import com.metrolist.shared.generated.resources.dj_radio_next_3
import com.metrolist.shared.generated.resources.dj_radio_prev_1
import com.metrolist.shared.generated.resources.dj_radio_prev_2
import com.metrolist.shared.generated.resources.dj_radio_prev_3
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.settings.DjFrequency
import com.metrolist.shared.settings.DjStyle
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.state.SongLikeState
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import java.io.File
import java.io.RandomAccessFile
import java.time.LocalTime
import java.util.Locale
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

private const val NATURAL_END_WINDOW_MS = 4_000L
private const val CROSSFADE_ALLOWANCE_MS = 12_000L
private const val SPEECH_TIMEOUT_MS = 20_000L
private const val DUCKED_GAIN = 0.22f
private const val DUCK_IN_MS = 450L
private const val DUCK_OUT_MS = 900L
private const val SESSION_GAP_MS = 45 * 60_000L
private const val CHIME = "[merit-dj-chime]"
private const val RESTART_WITHIN_MS = 15_000L

/**
 * Merit DJ: a radio-style host between songs. It talks over the start of the next song with the music
 * ducked underneath, opens with a short chime, greets you by time of day at the start of a session, and
 * calls out favourites, artists that keep going and songs you've never played. It uses the most natural
 * voice the phone has for its own language, speaks only when a song ends by itself, and has three
 * personalities.
 */
internal class MeritDj(
    private val context: Context,
    private val scope: CoroutineScope,
    private val player: AndroidPlaybackPlayer,
    private val database: MusicDatabase,
) {
    private var tts: TextToSpeech? = null
    private var ready = false
    private var chimeReady = false
    private var songsSinceTalk = Int.MAX_VALUE / 2
    private var lastSong: SongItem? = null
    private var lastPosition = 0L
    private var lastDuration = 0L
    private var reachedEnd = false
    private var talking = false
    private var lastTalkAt = 0L
    private var appliedVoice = Settings.shared.djVoice

    fun start() {
        scope.launch {
            snapshotFlow { Settings.shared.meritDj }.collectLatest { enabled ->
                if (enabled) ensureVoice() else shutdownVoice()
            }
        }
        scope.launch { player.currentPosition.collect { lastPosition = it } }
        scope.launch { player.duration.collect { if (it > 0) lastDuration = it } }
        scope.launch { player.onEOFPlaybackInstance.collect { reachedEnd = true } }
        scope.launch {
            player.currentSong.collect { song ->
                val previous = lastSong
                // Crossfades start the next song early, so allow for the fade when judging a natural ending.
                val window = NATURAL_END_WINDOW_MS + if (Settings.shared.crossfadeEnabled) CROSSFADE_ALLOWANCE_MS else 0L
                val endedNaturally = reachedEnd || (lastDuration > 0 && lastDuration - lastPosition <= window)
                reachedEnd = false
                lastSong = song
                lastPosition = 0
                lastDuration = 0
                if (song == null || previous == null || previous.id == song.id) return@collect
                if (!Settings.shared.meritDj || !endedNaturally || talking) return@collect
                val every =
                    when (Settings.shared.djFrequency) {
                        DjFrequency.EVERY_SONG -> 1
                        DjFrequency.SOMETIMES -> 3
                        DjFrequency.RARELY -> 6
                    }
                if (++songsSinceTalk < every) return@collect
                songsSinceTalk = 0
                scope.launch { announce(previous, song) }
            }
        }
    }

    fun release() = shutdownVoice()

    private suspend fun announce(
        previous: SongItem,
        next: SongItem,
    ) {
        val voice = tts?.takeIf { ready } ?: return
        val style = Settings.shared.djStyle
        val line = compose(style, previous, next)
        talking = true
        val pauseMusic = Settings.shared.djPausesMusic
        val wasPlaying = player.isPlaying.value
        try {
            if (Settings.shared.djVoice != appliedVoice) {
                configureVoice(voice)
                appliedVoice = Settings.shared.djVoice
            }
            applyPersonality(voice, style)
            if (pauseMusic) {
                // Pause mode: stop the new song, talk, then start it again from the top.
                duck(from = 1f, to = 0f, durationMs = DUCK_IN_MS)
                player.pause()
                player.setDjDuckGain(1f)
            } else {
                duck(from = 1f, to = DUCKED_GAIN, durationMs = DUCK_IN_MS)
            }
            val done = CompletableDeferred<Unit>()
            val id = "merit-dj-${System.nanoTime()}"
            voice.setOnUtteranceProgressListener(
                object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) = Unit

                    override fun onDone(utteranceId: String?) {
                        if (utteranceId == id) done.complete(Unit)
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        done.complete(Unit)
                    }
                },
            )
            if (chimeReady) voice.playEarcon(CHIME, TextToSpeech.QUEUE_FLUSH, Bundle(), "$id-chime")
            voice.speak(line, if (chimeReady) TextToSpeech.QUEUE_ADD else TextToSpeech.QUEUE_FLUSH, Bundle(), id)
            withTimeoutOrNull(SPEECH_TIMEOUT_MS) { done.await() }
            lastTalkAt = System.currentTimeMillis()
        } finally {
            if (pauseMusic) {
                if (wasPlaying && player.currentSong.value?.id == next.id) {
                    if (player.currentPosition.value < RESTART_WITHIN_MS) player.seekTo(0)
                    player.resume()
                }
            } else {
                duck(from = DUCKED_GAIN, to = 1f, durationMs = DUCK_OUT_MS)
            }
            talking = false
        }
    }

    private suspend fun compose(
        style: DjStyle,
        previous: SongItem,
        next: SongItem,
    ): String {
        val (prevLines, nextLines) =
            when (style) {
                DjStyle.CHILL ->
                    listOf(Res.string.dj_chill_prev_1, Res.string.dj_chill_prev_2, Res.string.dj_chill_prev_3) to
                        listOf(Res.string.dj_chill_next_1, Res.string.dj_chill_next_2, Res.string.dj_chill_next_3)
                DjStyle.HYPE ->
                    listOf(Res.string.dj_hype_prev_1, Res.string.dj_hype_prev_2, Res.string.dj_hype_prev_3) to
                        listOf(Res.string.dj_hype_next_1, Res.string.dj_hype_next_2, Res.string.dj_hype_next_3)
                DjStyle.RADIO ->
                    listOf(Res.string.dj_radio_prev_1, Res.string.dj_radio_prev_2, Res.string.dj_radio_prev_3) to
                        listOf(Res.string.dj_radio_next_1, Res.string.dj_radio_next_2, Res.string.dj_radio_next_3)
            }
        val prevArtist = previous.artists.firstOrNull()?.name.orEmpty()
        val nextArtist = next.artists.firstOrNull()?.name.orEmpty()
        val parts = mutableListOf<String>()
        if (System.currentTimeMillis() - lastTalkAt > SESSION_GAP_MS) parts += getString(greeting())
        parts += getString(prevLines.random(), previous.title, prevArtist)
        val callout: StringResource? =
            when {
                nextArtist.isNotEmpty() && nextArtist == prevArtist -> Res.string.dj_callout_same_artist
                SongLikeState.isLiked(next.id) -> Res.string.dj_callout_favorite
                neverPlayed(next.id) -> Res.string.dj_callout_new
                else -> null
            }
        callout?.let { parts += getString(it, nextArtist) }
        parts += getString(nextLines.random(), next.title, nextArtist)
        return parts.joinToString(" ")
    }

    private fun greeting(): StringResource =
        when (LocalTime.now().hour) {
            in 5..11 -> Res.string.dj_greeting_morning
            in 12..16 -> Res.string.dj_greeting_afternoon
            in 17..21 -> Res.string.dj_greeting_evening
            else -> Res.string.dj_greeting_night
        }

    private suspend fun neverPlayed(songId: String): Boolean =
        withContext(Dispatchers.IO) { runCatching { database.dao().playCountForSong(songId) <= 1 }.getOrDefault(false) }

    private fun applyPersonality(
        voice: TextToSpeech,
        style: DjStyle,
    ) {
        val (rate, pitch) =
            when (style) {
                // Pitch stays natural: shifting it is what makes phone voices sound robotic.
                DjStyle.CHILL -> 0.94f to 1f
                DjStyle.HYPE -> 1.08f to 1f
                DjStyle.RADIO -> 1f to 1f
            }
        voice.setSpeechRate(rate)
        voice.setPitch(pitch)
    }

    private suspend fun duck(
        from: Float,
        to: Float,
        durationMs: Long,
    ) {
        val steps = 15
        for (step in 1..steps) {
            val t = step / steps.toFloat()
            player.setDjDuckGain(from + (to - from) * t * t * (3 - 2 * t))
            delay(durationMs / steps)
        }
    }

    private fun ensureVoice() {
        if (tts != null) return
        tts =
            TextToSpeech(context.applicationContext) { status ->
                ready = status == TextToSpeech.SUCCESS
                if (ready) tts?.let(::configureVoice)
            }
    }

    // Pick the most natural voice for the phone's own language. Online voices are usually far more
    // natural than the offline ones, so they win when they're as good or better.
    private fun configureVoice(engine: TextToSpeech) {
        val locale = Locale.getDefault()
        // A voice picked in Merit wins, then the one picked in the phone's text-to-speech settings.
        val picked = Settings.shared.djVoice.takeIf { it.isNotEmpty() }?.let { name -> runCatching { engine.voices }.getOrNull()?.firstOrNull { it.name == name } }
        val chosen = runCatching { engine.defaultVoice }.getOrNull()
        if (picked != null) {
            engine.voice = picked
        } else if (chosen != null && chosen.locale.language == locale.language) {
            engine.voice = chosen
        } else {
            pickBestVoice(engine, locale)
        }
        chimeReady =
            runCatching {
                val file = File(context.cacheDir, "merit-dj-chime.wav")
                if (!file.exists()) writeChime(file)
                engine.addEarcon(CHIME, file) == TextToSpeech.SUCCESS
            }.getOrDefault(false)
    }

    private fun pickBestVoice(
        engine: TextToSpeech,
        locale: Locale,
    ) {
        val voices: Set<Voice> = runCatching { engine.voices }.getOrNull().orEmpty()
        voices
            .filter {
                it.locale.language == locale.language &&
                    !it.features.orEmpty().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)
            }.sortedWith(
                compareByDescending<Voice> { it.quality }
                    .thenByDescending { it.isNetworkConnectionRequired }
                    .thenByDescending { it.locale.country == locale.country }
                    .thenBy { it.latency },
            ).firstOrNull()
            ?.let { engine.voice = it }
    }

    private fun shutdownVoice() {
        tts?.shutdown()
        tts = null
        ready = false
        chimeReady = false
        player.setDjDuckGain(1f)
    }
}

/** A soft two-note station chime (E5 then B5 with a shimmer), written once as a small WAV. */
private fun writeChime(file: File) {
    val rate = 44_100
    val frames = (rate * 0.9).toInt()
    val notes = listOf(0.0 to 659.25, 0.16 to 987.77)
    val bytes = ByteArray(frames * 2)
    for (i in 0 until frames) {
        val t = i / rate.toDouble()
        var v = 0.0
        for ((start, hz) in notes) {
            val local = t - start
            if (local < 0) continue
            val env = (1 - exp(-local * 120)) * exp(-local * 4.5)
            v += env * (sin(2 * PI * hz * local) + 0.35 * sin(4 * PI * hz * local) + 0.12 * sin(2 * PI * hz * 3.01 * local))
        }
        val sample = (v * 0.28 * Short.MAX_VALUE).toInt().coerceIn(-32768, 32767)
        bytes[i * 2] = sample.toByte()
        bytes[i * 2 + 1] = (sample shr 8).toByte()
    }
    RandomAccessFile(file, "rw").use { out ->
        out.setLength(0)
        fun intLe(value: Int) = out.write(byteArrayOf(value.toByte(), (value shr 8).toByte(), (value shr 16).toByte(), (value shr 24).toByte()))
        fun shortLe(value: Int) = out.write(byteArrayOf(value.toByte(), (value shr 8).toByte()))
        out.writeBytes("RIFF")
        intLe(36 + bytes.size)
        out.writeBytes("WAVEfmt ")
        intLe(16)
        shortLe(1)
        shortLe(1)
        intLe(rate)
        intLe(rate * 2)
        shortLe(2)
        shortLe(16)
        out.writeBytes("data")
        intLe(bytes.size)
        out.write(bytes)
    }
}
