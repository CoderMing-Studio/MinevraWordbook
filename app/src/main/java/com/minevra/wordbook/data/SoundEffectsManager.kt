package com.minevra.wordbook.data

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.SoundPool
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

object SoundEffectsManager {

    private const val PREF_NAME = "minevra_wordbook_prefs"
    private const val KEY_SOUND_ENABLED = "sound_effects_enabled_v1"
    private const val SAMPLE_RATE = 44100

    private const val KIND_CORRECT = 1
    private const val KIND_WRONG = 2
    private const val KIND_CELEBRATION = 3

    private val executor = Executors.newSingleThreadExecutor { r ->
        Thread(r, "minevra-sfx").apply { isDaemon = true }
    }

    @Volatile
    private var soundPool: SoundPool? = null

    @Volatile
    private var initStarted = false

    private val soundIdByKind = ConcurrentHashMap<Int, Int>()
    private val loadedSoundIds = ConcurrentHashMap.newKeySet<Int>()
    private val pendingPlaySoundIds = ConcurrentHashMap.newKeySet<Int>()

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

    /**
     * Pre-synthesizes WAV assets into cache and loads them into a native SoundPool
     * so every practice sound plays instantaneously with zero AudioTrack startup drops
     * and mixes smoothly alongside TTS audio.
     */
    fun preload(context: Context) {
        if (initStarted) return
        synchronized(this) {
            if (initStarted) return
            initStarted = true
        }
        val appCtx = context.applicationContext
        executor.execute {
            initSoundPoolInternal(appCtx)
        }
    }

    fun playCorrect(context: Context) {
        if (!isEnabled(context)) return
        playKind(context.applicationContext, KIND_CORRECT)
    }

    fun playWrong(context: Context) {
        if (!isEnabled(context)) return
        playKind(context.applicationContext, KIND_WRONG)
    }

    fun playCelebration(context: Context) {
        if (!isEnabled(context)) return
        playKind(context.applicationContext, KIND_CELEBRATION)
    }

    private fun playKind(appCtx: Context, kind: Int) {
        val pool = soundPool
        val sid = soundIdByKind[kind]
        if (pool != null && sid != null && sid in loadedSoundIds) {
            val stream = pool.play(sid, 1f, 1f, 1, 0, 1f)
            if (stream != 0) return
        }
        // Not loaded yet or SoundPool unavailable -> initialize / queue or play fallback
        executor.execute {
            val readyPool = initSoundPoolInternal(appCtx)
            val loadedSid = soundIdByKind[kind]
            if (readyPool != null && loadedSid != null) {
                if (loadedSid in loadedSoundIds) {
                    val stream = readyPool.play(loadedSid, 1f, 1f, 1, 0, 1f)
                    if (stream != 0) return@execute
                } else {
                    pendingPlaySoundIds.add(loadedSid)
                    return@execute
                }
            }
            playStaticFallback(getPcm(kind))
        }
    }

    @Synchronized
    private fun initSoundPoolInternal(appCtx: Context): SoundPool? {
        soundPool?.let { return it }
        return try {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val pool = SoundPool.Builder()
                .setMaxStreams(4)
                .setAudioAttributes(attrs)
                .build()
            pool.setOnLoadCompleteListener { sp, sampleId, status ->
                if (status == 0) {
                    loadedSoundIds.add(sampleId)
                    if (pendingPlaySoundIds.remove(sampleId)) {
                        sp.play(sampleId, 1f, 1f, 1, 0, 1f)
                    }
                }
            }

            val dir = File(appCtx.cacheDir, "minevra_sfx_v2").apply { mkdirs() }
            val files = listOf(
                KIND_CORRECT to File(dir, "correct.wav"),
                KIND_WRONG to File(dir, "wrong.wav"),
                KIND_CELEBRATION to File(dir, "celebration.wav")
            )
            for ((kind, file) in files) {
                if (!file.exists() || file.length() < 64L) {
                    val wavBytes = encodeWav(getPcm(kind))
                    FileOutputStream(file).use { it.write(wavBytes) }
                }
                val sid = pool.load(file.absolutePath, 1)
                if (sid != 0) {
                    soundIdByKind[kind] = sid
                }
            }
            soundPool = pool
            pool
        } catch (_: Throwable) {
            null
        }
    }

    private fun getPcm(kind: Int): ShortArray = when (kind) {
        KIND_CORRECT -> correctPcm ?: buildCorrectPcm().also { correctPcm = it }
        KIND_WRONG -> wrongPcm ?: buildWrongPcm().also { wrongPcm = it }
        else -> celebrationPcm ?: buildCelebrationPcm().also { celebrationPcm = it }
    }

    private fun buildCorrectPcm(): ShortArray {
        // Crisp bright ascending chime: E5 (659.25 Hz) -> B5 (987.77 Hz)
        val totalSamples = (SAMPLE_RATE * 0.30).toInt()
        val buf = DoubleArray(totalSamples)
        addTone(buf, freqHz = 659.25, startSec = 0.00, durSec = 0.14, gain = 0.62, harmonic = 0.24)
        addTone(buf, freqHz = 987.77, startSec = 0.075, durSec = 0.21, gain = 0.68, harmonic = 0.26)
        return toShortPcm(buf)
    }

    private fun buildWrongPcm(): ShortArray {
        // Clear soft descending double-pulse: 310 Hz -> 220 Hz
        val totalSamples = (SAMPLE_RATE * 0.30).toInt()
        val buf = DoubleArray(totalSamples)
        addTone(buf, freqHz = 310.0, startSec = 0.00, durSec = 0.13, gain = 0.62, harmonic = 0.18)
        addTone(buf, freqHz = 220.0, startSec = 0.095, durSec = 0.19, gain = 0.64, harmonic = 0.20)
        return toShortPcm(buf)
    }

    private fun buildCelebrationPcm(): ShortArray {
        // Bright ascending fanfare arpeggio: C5 -> E5 -> G5 -> C6
        val totalSamples = (SAMPLE_RATE * 0.60).toInt()
        val buf = DoubleArray(totalSamples)
        addTone(buf, freqHz = 523.25, startSec = 0.00, durSec = 0.16, gain = 0.54, harmonic = 0.20)
        addTone(buf, freqHz = 659.25, startSec = 0.09, durSec = 0.17, gain = 0.58, harmonic = 0.22)
        addTone(buf, freqHz = 783.99, startSec = 0.18, durSec = 0.18, gain = 0.62, harmonic = 0.24)
        addTone(buf, freqHz = 1046.50, startSec = 0.27, durSec = 0.31, gain = 0.68, harmonic = 0.26)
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
        val attackSamples = (0.005 * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val releaseSamples = (0.025 * SAMPLE_RATE).toInt().coerceAtLeast(1)

        for (i in 0 until count) {
            val idx = startIdx + i
            if (idx >= buffer.size) break
            val t = i.toDouble() / SAMPLE_RATE.toDouble()
            val progress = i.toDouble() / count.toDouble()
            val envAttack = if (i < attackSamples) i.toDouble() / attackSamples.toDouble() else 1.0
            val envDecay = exp(-3.4 * progress)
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

    private fun encodeWav(pcm: ShortArray): ByteArray {
        val dataSize = pcm.size * 2
        val byteRate = SAMPLE_RATE * 2
        val out = ByteArrayOutputStream(44 + dataSize)
        fun writeAscii(s: String) = out.write(s.toByteArray(Charsets.US_ASCII))
        fun writeIntLE(v: Int) {
            out.write(v and 0xFF)
            out.write((v shr 8) and 0xFF)
            out.write((v shr 16) and 0xFF)
            out.write((v shr 24) and 0xFF)
        }
        fun writeShortLE(v: Int) {
            out.write(v and 0xFF)
            out.write((v shr 8) and 0xFF)
        }
        writeAscii("RIFF")
        writeIntLE(36 + dataSize)
        writeAscii("WAVE")
        writeAscii("fmt ")
        writeIntLE(16) // PCM chunk size
        writeShortLE(1) // PCM format
        writeShortLE(1) // Mono
        writeIntLE(SAMPLE_RATE)
        writeIntLE(byteRate)
        writeShortLE(2) // Block align
        writeShortLE(16) // Bits per sample
        writeAscii("data")
        writeIntLE(dataSize)
        for (sample in pcm) {
            writeShortLE(sample.toInt())
        }
        return out.toByteArray()
    }

    private fun playStaticFallback(pcm: ShortArray) {
        var track: AudioTrack? = null
        try {
            val byteSize = pcm.size * 2
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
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
                .setBufferSizeInBytes(byteSize)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            val durationMs = ((pcm.size.toLong() * 1000L) / SAMPLE_RATE) + 120L
            Thread.sleep(durationMs)
        } catch (_: Throwable) {
        } finally {
            try { track?.stop() } catch (_: Throwable) {}
            try { track?.release() } catch (_: Throwable) {}
        }
    }
}
