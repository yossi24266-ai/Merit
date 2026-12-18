package com.metrolist.shared.playback

import com.metrolist.shared.settings.MeritRemix
import com.metrolist.shared.settings.MeritRoom
import com.metrolist.shared.settings.Settings

/** Builds the parameter block for Merit's native effects engine from the user's effect settings. */
object MeritEffects {
    // Slots match the native Param enum in merit_fx.cpp.
    const val REVERB_MIX = 0
    const val REVERB_SIZE = 1
    const val REVERB_DAMP = 2
    const val REVERB_PREDELAY_MS = 3
    const val LOWPASS_HZ = 4
    const val HIGHPASS_HZ = 5
    const val DRIVE = 6
    const val WIDTH = 7
    const val SPIN = 8
    const val SPIN_SECONDS = 9
    const val BASS_DB = 10
    const val VOCAL_CUT = 11
    const val REMIX = 12
    const val DRUM_LEVEL = 13
    const val NOISE = 14
    const val PARAM_COUNT = 15

    /** Speed for the Slowed + reverb remix, with pitch following it like a record. */
    const val SLOWED_REVERB_SPEED = 0.82f

    val active: Boolean
        get() =
            Settings.shared.run {
                fxRoom != MeritRoom.OFF || fxRemix != MeritRemix.OFF || fxSpin || fxBass > 0.05f || fxKaraoke
            }

    /** A parameter block with every effect off. */
    fun neutral(): FloatArray =
        FloatArray(PARAM_COUNT).also {
            it[WIDTH] = 1f
            it[SPIN_SECONDS] = 8f
        }

    fun parameters(): FloatArray {
        val settings = Settings.shared
        val p = neutral()
        p[SPIN_SECONDS] = settings.fxSpinSeconds.coerceIn(3f, 16f)
        val room = if (settings.fxRemix == MeritRemix.SLOWED_REVERB && settings.fxRoom == MeritRoom.OFF) MeritRoom.DREAMY else settings.fxRoom
        applyRoom(p, room)
        if (settings.fxSpin) {
            p[SPIN] = 1f
            // A touch of space makes the circling read as a room around you rather than a pan knob.
            if (room == MeritRoom.OFF) reverb(p, mix = 0.14f, size = 0.55f, damp = 0.4f, predelay = 10f)
        }
        p[BASS_DB] = (p[BASS_DB] + settings.fxBass.coerceIn(0f, 12f)).coerceAtMost(14f)
        if (settings.fxKaraoke) p[VOCAL_CUT] = 1f
        when (settings.fxRemix) {
            MeritRemix.JERSEY_CLUB -> {
                p[REMIX] = 1f
                p[DRUM_LEVEL] = 0.7f
            }
            MeritRemix.PHONK -> {
                p[REMIX] = 2f
                p[DRUM_LEVEL] = 0.6f
                p[BASS_DB] = (p[BASS_DB] + 3f).coerceAtMost(14f)
            }
            else -> Unit
        }
        return p
    }

    private fun applyRoom(
        p: FloatArray,
        room: MeritRoom,
    ) {
        when (room) {
            MeritRoom.OFF -> Unit
            MeritRoom.STUDIO -> reverb(p, 0.18f, 0.3f, 0.5f, 5f)
            MeritRoom.HALL -> reverb(p, 0.35f, 0.8f, 0.35f, 25f)
            MeritRoom.STADIUM -> {
                reverb(p, 0.45f, 0.95f, 0.25f, 60f)
                p[WIDTH] = 1.25f
            }
            MeritRoom.CAR -> {
                reverb(p, 0.1f, 0.15f, 0.7f, 2f)
                p[LOWPASS_HZ] = 9000f
                p[BASS_DB] = 5f
                p[WIDTH] = 0.6f
            }
            MeritRoom.BATHROOM -> {
                reverb(p, 0.4f, 0.45f, 0.05f, 2f)
                p[HIGHPASS_HZ] = 150f
            }
            MeritRoom.NEXT_DOOR -> {
                reverb(p, 0.35f, 0.4f, 0.8f, 8f)
                p[LOWPASS_HZ] = 380f
                p[WIDTH] = 0.3f
                p[BASS_DB] = 3f
            }
            MeritRoom.OLD_RADIO -> {
                p[HIGHPASS_HZ] = 400f
                p[LOWPASS_HZ] = 3200f
                p[DRIVE] = 0.35f
                p[NOISE] = 0.4f
                p[WIDTH] = 0f
            }
            MeritRoom.UNDERWATER -> {
                reverb(p, 0.3f, 0.7f, 0.9f, 15f)
                p[LOWPASS_HZ] = 500f
                p[WIDTH] = 0.5f
            }
            MeritRoom.DREAMY -> reverb(p, 0.45f, 0.88f, 0.3f, 20f)
        }
    }

    private fun reverb(
        p: FloatArray,
        mix: Float,
        size: Float,
        damp: Float,
        predelay: Float,
    ) {
        p[REVERB_MIX] = mix
        p[REVERB_SIZE] = size
        p[REVERB_DAMP] = damp
        p[REVERB_PREDELAY_MS] = predelay
    }
}
