@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.done
import com.metrolist.shared.generated.resources.fx_8d
import com.metrolist.shared.generated.resources.fx_8d_description
import com.metrolist.shared.generated.resources.fx_8d_speed
import com.metrolist.shared.generated.resources.fx_bass
import com.metrolist.shared.generated.resources.fx_bass_value
import com.metrolist.shared.generated.resources.fx_karaoke
import com.metrolist.shared.generated.resources.fx_karaoke_description
import com.metrolist.shared.generated.resources.fx_remix
import com.metrolist.shared.generated.resources.fx_remix_jersey
import com.metrolist.shared.generated.resources.fx_remix_off
import com.metrolist.shared.generated.resources.fx_remix_phonk
import com.metrolist.shared.generated.resources.fx_remix_slowed
import com.metrolist.shared.generated.resources.fx_room
import com.metrolist.shared.generated.resources.fx_room_bathroom
import com.metrolist.shared.generated.resources.fx_room_car
import com.metrolist.shared.generated.resources.fx_room_dreamy
import com.metrolist.shared.generated.resources.fx_room_hall
import com.metrolist.shared.generated.resources.fx_room_next_door
import com.metrolist.shared.generated.resources.fx_room_off
import com.metrolist.shared.generated.resources.fx_room_radio
import com.metrolist.shared.generated.resources.fx_room_stadium
import com.metrolist.shared.generated.resources.fx_room_studio
import com.metrolist.shared.generated.resources.fx_room_underwater
import com.metrolist.shared.generated.resources.reset
import com.metrolist.shared.playback.MeritEffects
import com.metrolist.shared.settings.MeritRemix
import com.metrolist.shared.settings.MeritRoom
import com.metrolist.shared.settings.Settings
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs
import kotlin.math.roundToInt

private val roomLabels: Map<MeritRoom, StringResource> =
    mapOf(
        MeritRoom.OFF to Res.string.fx_room_off,
        MeritRoom.STUDIO to Res.string.fx_room_studio,
        MeritRoom.HALL to Res.string.fx_room_hall,
        MeritRoom.STADIUM to Res.string.fx_room_stadium,
        MeritRoom.CAR to Res.string.fx_room_car,
        MeritRoom.BATHROOM to Res.string.fx_room_bathroom,
        MeritRoom.NEXT_DOOR to Res.string.fx_room_next_door,
        MeritRoom.OLD_RADIO to Res.string.fx_room_radio,
        MeritRoom.UNDERWATER to Res.string.fx_room_underwater,
        MeritRoom.DREAMY to Res.string.fx_room_dreamy,
    )

private val remixLabels: Map<MeritRemix, StringResource> =
    mapOf(
        MeritRemix.OFF to Res.string.fx_remix_off,
        MeritRemix.SLOWED_REVERB to Res.string.fx_remix_slowed,
        MeritRemix.JERSEY_CLUB to Res.string.fx_remix_jersey,
        MeritRemix.PHONK to Res.string.fx_remix_phonk,
    )

/**
 * Merit's effects: one-tap remixes, rooms, 8D, bass boost and karaoke. [onSpeedAndPitch] sets speed and pitch
 * together for the Slowed + reverb remix, or null where tempo can't change (such as a Listen Together guest).
 */
@Composable
fun EffectsControls(
    speed: Float,
    onSpeedAndPitch: ((Float) -> Unit)?,
    onDone: () -> Unit,
) {
    val settings = Settings.shared
    Column(Modifier.verticalScroll(rememberScrollState())) {
        SectionTitle(stringResource(Res.string.fx_remix))
        ChipRow {
            MeritRemix.entries.forEach { remix ->
                FilterChip(
                    selected = settings.fxRemix == remix,
                    enabled = remix != MeritRemix.SLOWED_REVERB || onSpeedAndPitch != null,
                    onClick = {
                        val wasSlowed = settings.fxRemix == MeritRemix.SLOWED_REVERB
                        settings.fxRemix = remix
                        if (remix == MeritRemix.SLOWED_REVERB) {
                            onSpeedAndPitch?.invoke(MeritEffects.SLOWED_REVERB_SPEED)
                        } else if (wasSlowed && abs(speed - MeritEffects.SLOWED_REVERB_SPEED) < 0.005f) {
                            onSpeedAndPitch?.invoke(1f)
                        }
                    },
                    label = { Text(stringResource(remixLabels.getValue(remix))) },
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        SectionTitle(stringResource(Res.string.fx_room))
        ChipRow {
            MeritRoom.entries.forEach { room ->
                FilterChip(
                    selected = settings.fxRoom == room,
                    onClick = { settings.fxRoom = room },
                    label = { Text(stringResource(roomLabels.getValue(room))) },
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        SwitchRow(
            title = stringResource(Res.string.fx_8d),
            description = stringResource(Res.string.fx_8d_description),
            checked = settings.fxSpin,
        ) { settings.fxSpin = it }
        if (settings.fxSpin) {
            // Faster on the right: the slider runs from a slow 16 second orbit to a quick 3 second one.
            Text(stringResource(Res.string.fx_8d_speed), style = MaterialTheme.typography.bodyMedium)
            Slider(
                value = 19f - settings.fxSpinSeconds.coerceIn(3f, 16f),
                onValueChange = { settings.fxSpinSeconds = 19f - it },
                valueRange = 3f..16f,
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(Res.string.fx_bass), Modifier.weight(1f))
            Text(
                stringResource(Res.string.fx_bass_value, settings.fxBass.roundToInt()),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Slider(
            value = settings.fxBass.coerceIn(0f, 12f),
            onValueChange = { settings.fxBass = it.roundToInt().toFloat() },
            valueRange = 0f..12f,
            steps = 11,
        )
        SwitchRow(
            title = stringResource(Res.string.fx_karaoke),
            description = stringResource(Res.string.fx_karaoke_description),
            checked = settings.fxKaraoke,
        ) { settings.fxKaraoke = it }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(
                onClick = {
                    if (settings.fxRemix == MeritRemix.SLOWED_REVERB && abs(speed - MeritEffects.SLOWED_REVERB_SPEED) < 0.005f) {
                        onSpeedAndPitch?.invoke(1f)
                    }
                    settings.fxRemix = MeritRemix.OFF
                    settings.fxRoom = MeritRoom.OFF
                    settings.fxSpin = false
                    settings.fxBass = 0f
                    settings.fxKaraoke = false
                },
                shapes = ButtonDefaults.shapes(),
            ) { Text(stringResource(Res.string.reset)) }
            Spacer(Modifier.width(8.dp))
            Button(onClick = onDone, shapes = ButtonDefaults.shapes()) { Text(stringResource(Res.string.done)) }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleSmall)
}

@Composable
private fun ChipRow(content: @Composable () -> Unit) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) { content() }
}

@Composable
private fun SwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
