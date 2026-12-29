package com.minevra.wordbook

import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.minevra.wordbook.data.DictionaryEngine
import com.minevra.wordbook.data.IncomingTextRequest
import com.minevra.wordbook.data.TextWordExtractor
import com.minevra.wordbook.data.TtsManager
import com.minevra.wordbook.data.WordbookStorage
import com.minevra.wordbook.ui.AppFontOption
import com.minevra.wordbook.ui.AppThemeOption
import com.minevra.wordbook.ui.FullScreenSnowfallContainer
import com.minevra.wordbook.ui.HeadwordFontOption
import com.minevra.wordbook.ui.MinevraWordbookTheme
import com.minevra.wordbook.ui.WordbookApp

class MainActivity : ComponentActivity() {

    private lateinit var ttsManager: TtsManager
    private var incomingTextState = mutableStateOf<IncomingTextRequest?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        handleIncomingIntent(intent)

        val storage = WordbookStorage(applicationContext)
        val dictionaryEngine = DictionaryEngine(applicationContext)
        ttsManager = TtsManager(applicationContext)
        com.minevra.wordbook.data.SoundEffectsManager.preload(applicationContext)

        val systemDark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES

        setContent {
            var themeOption by remember {
                mutableStateOf(AppThemeOption.fromKey(storage.loadThemeId(systemDark)))
            }
            var fontOption by remember {
                mutableStateOf(AppFontOption.fromKey(storage.loadFontId()))
            }
            var headwordFontOption by remember {
                mutableStateOf(HeadwordFontOption.fromKey(storage.loadHeadwordFontId()))
            }
            var fontSizeStep by remember {
                mutableIntStateOf(storage.loadFontSizeStep())
            }
            var glowEnabled by remember { mutableStateOf(storage.loadGlowEnabled()) }
            var snowEnabled by remember { mutableStateOf(storage.loadSnowEnabled(themeOption.isSnowTheme)) }
            val incomingRequest by incomingTextState

            LaunchedEffect(themeOption) {
                val isDark = themeOption.isDark
                enableEdgeToEdge(
                    statusBarStyle = if (isDark) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (isDark) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                )
            }

            MinevraWordbookTheme(
                themeOption = themeOption,
                glowEnabled = glowEnabled,
                snowEnabled = snowEnabled,
                fontOption = fontOption,
                headwordFontOption = headwordFontOption,
                fontSizeStep = fontSizeStep
            ) {
                FullScreenSnowfallContainer(
                    enabled = snowEnabled,
                    isDarkSnowTheme = themeOption.isDark
                ) {
                    WordbookApp(
                        themeOption = themeOption,
                        onSelectTheme = { next ->
                            themeOption = next
                            storage.saveThemeId(next.key, next.isDark)
                            if (next.isSnowTheme && !snowEnabled) {
                                snowEnabled = true
                                storage.saveSnowEnabled(true)
                            }
                        },
                        fontOption = fontOption,
                        onSelectFont = { next ->
                            fontOption = next
                            storage.saveFontId(next.key)
                        },
                        headwordFontOption = headwordFontOption,
                        onSelectHeadwordFont = { next ->
                            headwordFontOption = next
                            storage.saveHeadwordFontId(next.key)
                        },
                        fontSizeStep = fontSizeStep,
                        onSelectFontSizeStep = { step ->
                            val clamped = step.coerceIn(-1, 2)
                            fontSizeStep = clamped
                            storage.saveFontSizeStep(clamped)
                        },
                        glowEnabled = glowEnabled,
                        onToggleGlow = { enabled ->
                            glowEnabled = enabled
                            storage.saveGlowEnabled(enabled)
                        },
                        snowEnabled = snowEnabled,
                        onToggleSnow = { enabled ->
                            snowEnabled = enabled
                            storage.saveSnowEnabled(enabled)
                        },
                        storage = storage,
                        dictionaryEngine = dictionaryEngine,
                        ttsManager = ttsManager,
                        incomingTextRequest = incomingRequest,
                        onConsumeIncomingText = { incomingTextState.value = null }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        val rawText: String? = when (intent.action) {
            Intent.ACTION_PROCESS_TEXT -> {
                intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString()
            }
            Intent.ACTION_SEND -> {
                if (intent.type?.startsWith("text/") == true) {
                    intent.getStringExtra(Intent.EXTRA_TEXT)
                        ?: intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString()
                } else {
                    null
                }
            }
            else -> null
        }

        val trimmed = rawText?.trim().orEmpty()
        if (trimmed.isNotEmpty()) {
            val bulk = TextWordExtractor.isBulkText(trimmed)
            val payload = if (bulk) trimmed else TextWordExtractor.cleanIncomingSnippet(trimmed)
            if (payload.isNotEmpty()) {
                incomingTextState.value = IncomingTextRequest(
                    id = System.nanoTime(),
                    text = payload,
                    isBulk = bulk
                )
            }
        }
    }

    override fun onDestroy() {
        if (::ttsManager.isInitialized) {
            ttsManager.shutdown()
        }
        super.onDestroy()
    }
}
