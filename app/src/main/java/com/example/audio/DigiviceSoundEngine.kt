package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.sin

enum class DigiviceSoundEffect {
    BUTTON_BEEP,
    FEED,
    TRAIN,
    CLEAN,
    SLEEP_TOGGLE,
    HEAL,
    PRAISE,
    HATCH,
    ALERT_CALL,
    BATTLE_START,
    BATTLE_HIT,
    BATTLE_CRIT,
    BATTLE_WIN,
    BATTLE_LOSE,
    EVOLVE_START,
    EVOLVE_COMPLETE,
    STEP_SYNC
}

data class ToneNote(
    val frequencyHz: Double,
    val durationMs: Int,
    val pauseAfterMs: Int = 18,
    val volume: Double = 0.28
)

class DigiviceSoundEngine(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    private var activeJob: Job? = null

    @Volatile
    private var soundEnabled: Boolean = prefs.getBoolean(KEY_SOUND_ENABLED, true)

    fun isSoundEnabled(): Boolean = soundEnabled

    fun setSoundEnabled(enabled: Boolean) {
        soundEnabled = enabled
        prefs.edit().putBoolean(KEY_SOUND_ENABLED, enabled).apply()
        if (enabled) {
            play(DigiviceSoundEffect.BUTTON_BEEP)
        }
    }

    fun play(effect: DigiviceSoundEffect, force: Boolean = false) {
        if (!soundEnabled && !force) return
        val previous = activeJob
        activeJob = scope.launch {
            previous?.cancel()
            playBlockingPcm(synthesizePcm16(effect))
        }
    }

    private fun playBlockingPcm(samples: ShortArray) {
        if (samples.isEmpty()) return
        var track: AudioTrack? = null
        try {
            val bufferBytes = maxOf(
                samples.size * 2,
                AudioTrack.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(1024)
            )
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufferBytes)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            if (track.state == AudioTrack.STATE_INITIALIZED) {
                track.write(samples, 0, samples.size)
                track.play()
                val durationMs = (samples.size * 1000L) / SAMPLE_RATE + 35L
                Thread.sleep(durationMs)
                runCatching { track.stop() }
            }
        } catch (_: InterruptedException) {
            // Cancelled by a newer sound effect
        } catch (e: Throwable) {
            Log.w(TAG, "Unable to play retro sound effect: ${e.message}")
        } finally {
            runCatching { track?.release() }
        }
    }

    companion object {
        private const val TAG = "DigiviceSoundEngine"
        const val PREFS_NAME = "digivpet_alerts_prefs"
        const val KEY_SOUND_ENABLED = "sound_effects_enabled"
        const val SAMPLE_RATE = 22050

        fun sequenceFor(effect: DigiviceSoundEffect): List<ToneNote> = when (effect) {
            DigiviceSoundEffect.BUTTON_BEEP -> listOf(
                ToneNote(1174.66, 45, 0, 0.22)
            )
            DigiviceSoundEffect.FEED -> listOf(
                ToneNote(523.25, 65, 20),
                ToneNote(659.25, 65, 20),
                ToneNote(783.99, 95, 0)
            )
            DigiviceSoundEffect.TRAIN -> listOf(
                ToneNote(440.0, 55, 16),
                ToneNote(587.33, 55, 16),
                ToneNote(783.99, 55, 16),
                ToneNote(1046.50, 100, 0)
            )
            DigiviceSoundEffect.CLEAN -> listOf(
                ToneNote(1318.51, 50, 10),
                ToneNote(880.0, 50, 10),
                ToneNote(1046.50, 55, 10),
                ToneNote(1567.98, 90, 0)
            )
            DigiviceSoundEffect.SLEEP_TOGGLE -> listOf(
                ToneNote(659.25, 80, 22, 0.24),
                ToneNote(523.25, 80, 22, 0.22),
                ToneNote(392.00, 130, 0, 0.20)
            )
            DigiviceSoundEffect.HEAL -> listOf(
                ToneNote(523.25, 60, 14),
                ToneNote(659.25, 60, 14),
                ToneNote(783.99, 60, 14),
                ToneNote(1046.50, 70, 14),
                ToneNote(1318.51, 110, 0)
            )
            DigiviceSoundEffect.PRAISE -> listOf(
                ToneNote(783.99, 65, 18),
                ToneNote(1046.50, 95, 0)
            )
            DigiviceSoundEffect.HATCH -> listOf(
                ToneNote(440.0, 60, 25),
                ToneNote(554.37, 60, 25),
                ToneNote(659.25, 70, 20),
                ToneNote(880.0, 130, 0)
            )
            DigiviceSoundEffect.ALERT_CALL -> listOf(
                ToneNote(1567.98, 95, 75, 0.30),
                ToneNote(1567.98, 95, 0, 0.30)
            )
            DigiviceSoundEffect.BATTLE_START -> listOf(
                ToneNote(523.25, 60, 16),
                ToneNote(659.25, 60, 16),
                ToneNote(783.99, 60, 16),
                ToneNote(523.25, 55, 16),
                ToneNote(1046.50, 130, 0)
            )
            DigiviceSoundEffect.BATTLE_HIT -> listOf(
                ToneNote(880.0, 42, 8, 0.26),
                ToneNote(329.63, 65, 0, 0.28)
            )
            DigiviceSoundEffect.BATTLE_CRIT -> listOf(
                ToneNote(1318.51, 40, 8, 0.32),
                ToneNote(1760.0, 45, 8, 0.32),
                ToneNote(987.77, 45, 8, 0.28),
                ToneNote(1567.98, 85, 0, 0.32)
            )
            DigiviceSoundEffect.BATTLE_WIN -> listOf(
                ToneNote(523.25, 75, 18),
                ToneNote(659.25, 75, 18),
                ToneNote(783.99, 75, 18),
                ToneNote(1046.50, 110, 28),
                ToneNote(783.99, 75, 18),
                ToneNote(1046.50, 180, 0)
            )
            DigiviceSoundEffect.BATTLE_LOSE -> listOf(
                ToneNote(440.0, 110, 22, 0.26),
                ToneNote(392.0, 110, 22, 0.24),
                ToneNote(349.23, 110, 22, 0.22),
                ToneNote(261.63, 180, 0, 0.20)
            )
            DigiviceSoundEffect.EVOLVE_START -> listOf(
                ToneNote(392.0, 70, 14),
                ToneNote(493.88, 70, 14),
                ToneNote(587.33, 70, 14),
                ToneNote(783.99, 70, 14),
                ToneNote(987.77, 70, 14),
                ToneNote(1174.66, 130, 0)
            )
            DigiviceSoundEffect.EVOLVE_COMPLETE -> listOf(
                ToneNote(523.25, 65, 14),
                ToneNote(659.25, 65, 14),
                ToneNote(783.99, 65, 14),
                ToneNote(1046.50, 85, 16),
                ToneNote(1318.51, 95, 16),
                ToneNote(1567.98, 210, 0)
            )
            DigiviceSoundEffect.STEP_SYNC -> listOf(
                ToneNote(659.25, 60, 16),
                ToneNote(880.0, 60, 16),
                ToneNote(1174.66, 110, 0)
            )
        }

        /**
         * Synthesizes a 90s handheld square-wave PCM 16-bit mono waveform with gentle attack/release
         * envelopes so transitions sound crisp without digital clicks.
         */
        fun synthesizePcm16(
            effect: DigiviceSoundEffect,
            sampleRate: Int = SAMPLE_RATE
        ): ShortArray {
            val notes = sequenceFor(effect)
            val totalSamples = notes.sumOf { note ->
                ((note.durationMs + note.pauseAfterMs) * sampleRate) / 1000
            }
            if (totalSamples <= 0) return ShortArray(0)

            val pcm = ShortArray(totalSamples)
            var cursor = 0
            val fadeSamples = maxOf(1, (sampleRate * 4) / 1000)

            for (note in notes) {
                val toneCount = (note.durationMs * sampleRate) / 1000
                val pauseCount = (note.pauseAfterMs * sampleRate) / 1000
                val amp = (Short.MAX_VALUE * note.volume.coerceIn(0.05, 0.6))

                for (i in 0 until toneCount) {
                    if (cursor >= totalSamples) break
                    val angle = 2.0 * PI * note.frequencyHz * i / sampleRate
                    // Classic 8-bit square-ish piezo wave (fundamental + soft 3rd harmonic)
                    val wave = if (sin(angle) >= 0.0) 0.78 else -0.78
                    val softSine = 0.22 * sin(angle)
                    val envIn = min(1.0, i.toDouble() / fadeSamples)
                    val envOut = min(1.0, (toneCount - 1 - i).coerceAtLeast(0).toDouble() / fadeSamples)
                    val sample = (wave + softSine) * amp * min(envIn, envOut)
                    pcm[cursor++] = sample.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                cursor = (cursor + pauseCount).coerceAtMost(totalSamples)
            }
            return pcm
        }
    }
}
