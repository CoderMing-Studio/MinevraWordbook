package com.minevra.wordbook.data

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

object SoundEffectsManager {

    private const val PREF_NAME = "minevra_wordbook_prefs"
    private const val KEY_SOUND_ENABLED = "sound_effects_enabled_v1"
    private const val SAMPLE_RATE = 44100

    private val executor = Executors.newSingleThreadExecutor { r ->
        Thread(r, "minevra-sfx").apply { isDaemon = true }
    }

    @Volatile
    private var correctPcm: ShortArray? = null

    @Volatile
    private var wrongPcm: ShortArray? = null

    @Volatile
    private var celebrationPcm: ShortArray? = null

    fun isEnabled(context: Context): Boolean {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_SOUND_ENABLED, true)
    }

    fun setEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_SOUND_ENABLED, enabled)
            .apply()
    }

    fun playCorrect(context: Context) {
        if (!isEnabled(context)) return
        executor.execute {
            val pcm = correctPcm ?: buildCorrectPcm().also { correctPcm = it }
            playPcm(pcm)
        }
    }

    fun playWrong(context: Context) {
        if (!isEnabled(context)) return
        executor.execute {
            val pcm = wrongPcm ?: buildWrongPcm().also { wrongPcm = it }
            playPcm(pcm)
        }
    }

    fun playCelebration(context: Context) {
        if (!isEnabled(context)) return
        executor.execute {
            val pcm = celebrationPcm ?: buildCelebrationPcm().also { celebrationPcm = it }
            playPcm(pcm)
        }
    }

    private fun buildCorrectPcm(): ShortArray {
        // Crisp bright ascending chime: E5 (659.25 Hz) -> B5 (987.77 Hz)
        val totalSamples = (SAMPLE_RATE * 0.28).toInt()
        val buf = DoubleArray(totalSamples)
        addTone(buf, freqHz = 659.25, startSec = 0.00, durSec = 0.13, gain = 0.56, harmonic = 0.22)
        addTone(buf, freqHz = 987.77, startSec = 0.075, durSec = 0.20, gain = 0.62, harmonic = 0.24)
        return toShortPcm(buf)
    }

    private fun buildWrongPcm(): ShortArray {
        // Clear soft descending double-pulse: 310 Hz -> 220 Hz
        val totalSamples = (SAMPLE_RATE * 0.28).toInt()
        val buf = DoubleArray(totalSamples)
        addTone(buf, freqHz = 310.0, startSec = 0.00, durSec = 0.12, gain = 0.56, harmonic = 0.16)
        addTone(buf, freqHz = 220.0, startSec = 0.095, durSec = 0.18, gain = 0.58, harmonic = 0.18)
        return toShortPcm(buf)
    }

    private fun buildCelebrationPcm(): ShortArray {
        // Bright ascending fanfare arpeggio: C5 -> E5 -> G5 -> C6
        val totalSamples = (SAMPLE_RATE * 0.58).toInt()
        val buf = DoubleArray(totalSamples)
        addTone(buf, freqHz = 523.25, startSec = 0.00, durSec = 0.15, gain = 0.48, harmonic = 0.18)
        addTone(buf, freqHz = 659.25, startSec = 0.09, durSec = 0.16, gain = 0.52, harmonic = 0.20)
        addTone(buf, freqHz = 783.99, startSec = 0.18, durSec = 0.17, gain = 0.56, harmonic = 0.22)
        addTone(buf, freqHz = 1046.50, startSec = 0.27, durSec = 0.30, gain = 0.62, harmonic = 0.24)
        return toShortPcm(buf)
    }

    private fun addTone(
        buffer: DoubleArray,
        freqHz: Double,
        startSec: Double,
        durSec: Double,
        gain: Double,
        harmonic: Double
    ) {
        val startIdx = (startSec * SAMPLE_RATE).toInt().coerceAtLeast(0)
        val count = (durSec * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val attackSamples = (0.006 * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val releaseSamples = (0.025 * SAMPLE_RATE).toInt().coerceAtLeast(1)

        for (i in 0 until count) {
            val idx = startIdx + i
            if (idx >= buffer.size) break
            val t = i.toDouble() / SAMPLE_RATE.toDouble()
            val progress = i.toDouble() / count.toDouble()
            val envAttack = if (i < attackSamples) i.toDouble() / attackSamples.toDouble() else 1.0
            val envDecay = exp(-3.6 * progress)
            val envRelease = if (i > count - releaseSamples) {
                (count - i).toDouble() / releaseSamples.toDouble()
            } else {
                1.0
            }
            val env = envAttack * envDecay * envRelease
            val fundamental = sin(2.0 * PI * freqHz * t)
            val overtone = sin(2.0 * PI * (freqHz * 2.0) * t) * harmonic
            buffer[idx] += (fundamental + overtone) * gain * env
        }
    }

    private fun toShortPcm(buf: DoubleArray): ShortArray {
        return ShortArray(buf.size) { i ->
            (buf[i].coerceIn(-0.96, 0.96) * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun playPcm(pcm: ShortArray) {
        var track: AudioTrack? = null
        try {
            val byteSize = pcm.size * 2
            val minBuf = AudioTrack.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(4096)

            // Route via USAGE_GAME (Media stream) + MODE_STREAM so chimes always play reliably
            // even when phone ringtone is on silent/vibrate.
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
                .setBufferSizeInBytes(maxOf(minBuf, byteSize))
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            track.play()
            track.write(pcm, 0, pcm.size, AudioTrack.WRITE_BLOCKING)
            val durationMs = ((pcm.size.toLong() * 1000L) / SAMPLE_RATE) + 45L
            Thread.sleep(durationMs)
        } catch (_: Throwable) {
            // Silently ignore if audio hardware is unavailable
        } finally {
            try {
                track?.stop()
            } catch (_: Throwable) {
            }
            try {
                track?.release()
            } catch (_: Throwable) {
            }
        }
    }
}
