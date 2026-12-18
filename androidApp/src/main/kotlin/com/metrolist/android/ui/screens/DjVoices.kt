package com.metrolist.android.ui.screens

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.dj_voice_default
import com.metrolist.shared.generated.resources.dj_voice_hq
import com.metrolist.shared.generated.resources.dj_voice_name
import com.metrolist.shared.generated.resources.dj_voice_online
import com.metrolist.shared.generated.resources.dj_voice_preview
import com.metrolist.shared.ui.settings.SettingsChoice
import org.jetbrains.compose.resources.stringResource
import java.util.Locale

/** Every installed text-to-speech voice as a DJ voice choice, plus a way to hear one. */
class DjVoicePicker(
    val choices: List<SettingsChoice>,
    val preview: (String) -> Unit,
)

@Composable
fun rememberDjVoicePicker(): DjVoicePicker {
    val context = LocalContext.current
    var voices by remember { mutableStateOf<List<Voice>>(emptyList()) }
    var engine by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(Unit) {
        lateinit var tts: TextToSpeech
        tts =
            TextToSpeech(context.applicationContext) { status ->
                if (status != TextToSpeech.SUCCESS) return@TextToSpeech
                val phone = Locale.getDefault()
                voices =
                    runCatching { tts.voices }
                        .getOrNull()
                        .orEmpty()
                        .filter { !it.features.orEmpty().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED) }
                        .sortedWith(
                            compareByDescending<Voice> { it.locale.language == phone.language }
                                .thenByDescending { it.locale.country == phone.country }
                                .thenBy { it.locale.toLanguageTag() }
                                .thenByDescending { it.quality }
                                .thenBy { it.name },
                        )
                engine = tts
            }
        onDispose {
            engine = null
            tts.shutdown()
        }
    }
    val defaultLabel = stringResource(Res.string.dj_voice_default)
    val onlineTag = stringResource(Res.string.dj_voice_online)
    val hqTag = stringResource(Res.string.dj_voice_hq)
    val previewLine = stringResource(Res.string.dj_voice_preview)
    val counters = mutableMapOf<String, Int>()
    val choices =
        listOf(SettingsChoice("", defaultLabel)) +
            voices.map { voice ->
                val language = voice.locale.getDisplayName(Locale.getDefault())
                val number = counters.merge(voice.locale.toLanguageTag(), 1, Int::plus) ?: 1
                val tags =
                    buildList {
                        if (voice.isNetworkConnectionRequired) add(onlineTag)
                        if (voice.quality >= Voice.QUALITY_HIGH) add(hqTag)
                    }
                val name = stringResource(Res.string.dj_voice_name, language, number)
                SettingsChoice(voice.name, if (tags.isEmpty()) name else "$name (${tags.joinToString()})")
            }
    return DjVoicePicker(choices) { voiceName ->
        val tts = engine ?: return@DjVoicePicker
        val voice = voices.firstOrNull { it.name == voiceName } ?: runCatching { tts.defaultVoice }.getOrNull()
        voice?.let { tts.voice = it }
        tts.speak(previewLine, TextToSpeech.QUEUE_FLUSH, Bundle(), "merit-dj-preview")
    }
}
