package com.metrolist.android.playback

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.snapshotFlow
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.dj_line_1
import com.metrolist.shared.generated.resources.dj_line_2
import com.metrolist.shared.generated.resources.dj_line_3
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.settings.Settings
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.jetbrains.compose.resources.getString

private const val SONGS_BETWEEN_TALKS = 3
private const val NATURAL_END_WINDOW_MS = 4_000L
private const val SPEECH_TIMEOUT_MS = 15_000L
private const val CROSSFADE_ALLOWANCE_MS = 12_000L

/**
 * Merit DJ: like a radio host, it now and then says what just played and what's next when one song rolls
 * into the next. Music pauses while it talks so every word is clear. It speaks in the phone's own voice and
 * language, and only on songs that ended by themselves, never when the listener skips.
 */
internal class MeritDj(
    private val context: Context,
    private val scope: CoroutineScope,
    private val player: AndroidPlaybackPlayer,
) {
    private var tts: TextToSpeech? = null
    private var ready = false
    private var songsSinceTalk = SONGS_BETWEEN_TALKS
    private var lastSong: SongItem? = null
    private var lastPosition = 0L
    private var lastDuration = 0L
    private var talking = false
    private var reachedEnd = false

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
                if (++songsSinceTalk < SONGS_BETWEEN_TALKS) return@collect
                songsSinceTalk = 0
                announce(previous, song)
            }
        }
    }

    fun release() = shutdownVoice()

    private suspend fun announce(
        previous: SongItem,
        next: SongItem,
    ) {
        val voice = tts?.takeIf { ready } ?: return
        val line =
            getString(
                listOf(Res.string.dj_line_1, Res.string.dj_line_2, Res.string.dj_line_3).random(),
                previous.title,
                previous.artists.joinToString { it.name },
                next.title,
                next.artists.joinToString { it.name },
            )
        talking = true
        val wasPlaying = player.isPlaying.value
        if (wasPlaying) player.pause()
        val done = CompletableDeferred<Unit>()
        val id = "merit-dj-${System.nanoTime()}"
        voice.setOnUtteranceProgressListener(
            object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) = Unit

                override fun onDone(utteranceId: String?) {
                    done.complete(Unit)
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    done.complete(Unit)
                }
            },
        )
        voice.speak(line, TextToSpeech.QUEUE_FLUSH, Bundle(), id)
        withTimeoutOrNull(SPEECH_TIMEOUT_MS) { done.await() }
        if (wasPlaying && player.currentSong.value?.id == next.id) player.resume()
        talking = false
    }

    private fun ensureVoice() {
        if (tts != null) return
        tts =
            TextToSpeech(context.applicationContext) { status ->
                ready = status == TextToSpeech.SUCCESS
            }
    }

    private fun shutdownVoice() {
        tts?.shutdown()
        tts = null
        ready = false
    }
}
