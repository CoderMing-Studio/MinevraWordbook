package com.minevra.wordbook.data

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class TtsManager(context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    @Volatile
    private var isReady: Boolean = false

    init {
        try {
            tts = TextToSpeech(context.applicationContext, this)
        } catch (_: Exception) {
            isReady = false
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val engine = tts ?: return
            val locales = listOf(Locale.US, Locale.UK, Locale.ENGLISH)
            var configured = false
            for (loc in locales) {
                val res = engine.setLanguage(loc)
                if (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED) {
                    configured = true
                    break
                }
            }
            if (configured) {
                try {
                    val bestVoice = engine.voices
                        ?.filter { v ->
                            !v.isNetworkConnectionRequired &&
                                v.locale?.language.equals("en", ignoreCase = true)
                        }
                        ?.sortedWith(
                            compareByDescending<android.speech.tts.Voice> {
                                it.locale?.country.equals("US", ignoreCase = true)
                            }.thenByDescending { it.quality }
                                .thenBy { it.latency }
                        )
                        ?.firstOrNull()
                    if (bestVoice != null) {
                        engine.voice = bestVoice
                    }
                } catch (_: Exception) {
                }
                engine.setSpeechRate(0.88f)
                engine.setPitch(1.0f)
            }
            isReady = true
        } else {
            isReady = false
        }
    }

    fun speak(text: String, rate: Float = 0.88f): Boolean {
        val clean = text.trim()
        if (clean.isEmpty()) return false
        val engine = tts ?: return false
        if (!isReady) return false
        return try {
            engine.setSpeechRate(rate.coerceIn(0.45f, 1.4f))
            engine.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "minevra_tts_${System.currentTimeMillis()}")
            true
        } catch (_: Exception) {
            false
        }
    }

    fun stop() {
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
    }

    fun shutdown() {
        isReady = false
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
    }
}
