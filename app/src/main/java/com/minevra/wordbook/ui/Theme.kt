package com.minevra.wordbook.ui

import android.graphics.BlurMaskFilter
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.minevra.wordbook.R

enum class AppThemeOption(
    val key: String,
    val label: String,
    val subtitle: String,
    val isDark: Boolean,
    val swatchPrimary: Color,
    val swatchBg: Color,
    val isSnowTheme: Boolean = false
) {
    PURE_WHITE("pure_white", "Pure White", "Crisp bright white surfaces", false, Color(0xFF111827), Color(0xFFFFFFFF)),
    WARM_PAPER("warm_paper", "Warm Paper", "Classic soft paper tone", false, Color(0xFF1D1C1A), Color(0xFFFAF9F5)),
    DARK("dark", "Dark", "Warm monochrome dark surfaces", true, Color(0xFFF2F0E9), Color(0xFF191918)),
    CORAL_PINK("coral_pink", "Coral Pink", "Soft blush with coral accents", false, Color(0xFFFF887A), Color(0xFFFFF3F1)),
    FROST_SNOW("frost_snow", "Frost Snow", "Dynamic · Crisp winter frost & snowfall", false, Color(0xFF2B6CB0), Color(0xFFEAF4FC), isSnowTheme = true),
    WINTER_NIGHT("winter_night", "Winter Night", "Dynamic · Deep arctic night & snowfall", true, Color(0xFF93C5FD), Color(0xFF0E1B2E), isSnowTheme = true);

    companion object {
        fun fromKey(key: String?): AppThemeOption = when (key) {
            "burgundy" -> DARK
            else -> entries.firstOrNull { it.key == key } ?: WARM_PAPER
        }
    }
}

enum class AppFontOption(
    val key: String,
    val label: String,
    val sampleText: String
) {
    DEFAULT("default", "Default", "Aa Bb"),
    LATO("lato", "Lato", "Aa Bb"),
    NOTO_SANS("noto_sans", "Noto Sans", "Aa Bb"),
    NOTO_SERIF("noto_serif", "Noto Serif", "Aa Bb"),
    MONO("mono", "Mono", "Aa Bb");

    fun toFontFamily(): FontFamily = when (this) {
        DEFAULT -> FontFamily.Default
        LATO -> FontFamily(
            Font(R.font.lato_regular, FontWeight.Normal),
            Font(R.font.lato_bold, FontWeight.Bold)
        )
        NOTO_SANS -> FontFamily(
            Font(R.font.noto_sans_regular, FontWeight.Normal),
            Font(R.font.noto_sans_bold, FontWeight.Bold)
        )
        NOTO_SERIF -> FontFamily(
            Font(R.font.noto_serif_regular, FontWeight.Normal),
            Font(R.font.noto_serif_bold, FontWeight.Bold)
        )
        MONO -> FontFamily(
            Font(R.font.liberation_mono_regular, FontWeight.Normal),
            Font(R.font.liberation_mono_bold, FontWeight.Bold)
        )
    }

    companion object {
        fun fromKey(key: String?): AppFontOption =
            entries.firstOrNull { it.key == key } ?: DEFAULT
    }
}

enum class HeadwordFontOption(
    val key: String,
    val label: String,
    val sampleText: String
) {
    DEFAULT_SERIF("default_serif", "Classic Serif", "Wordbook"),
    NOTO_SERIF("noto_serif", "Noto Serif", "Wordbook"),
    LIBERATION_SERIF("liberation_serif", "Liberation Serif", "Wordbook"),
    DEJAVU_SERIF("dejavu_serif", "DejaVu Serif", "Wordbook");

    fun toFontFamily(): FontFamily = when (this) {
        DEFAULT_SERIF -> FontFamily.Serif
        NOTO_SERIF -> FontFamily(
            Font(R.font.noto_serif_regular, FontWeight.Normal),
            Font(R.font.noto_serif_bold, FontWeight.Bold)
        )
        LIBERATION_SERIF -> FontFamily(
            Font(R.font.liberation_serif_regular, FontWeight.Normal),
            Font(R.font.liberation_serif_bold, FontWeight.Bold)
        )
        DEJAVU_SERIF -> FontFamily(
            Font(R.font.dejavu_serif_regular, FontWeight.Normal),
            Font(R.font.dejavu_serif_bold, FontWeight.Bold)
        )
    }

    companion object {
        fun fromKey(key: String?): HeadwordFontOption =
            entries.firstOrNull { it.key == key } ?: DEFAULT_SERIF
    }
}

object AppFontScale {
    // Steps: -1 (Small), 0 (Default), 1 (Large), 2 (Extra Large)
    fun labelFor(step: Int): String = when (step.coerceIn(-1, 2)) {
        -1 -> "Small"
        0 -> "Default"
        1 -> "Large"
        2 -> "Extra Large"
        else -> "Default"
    }

    fun multiplierFor(step: Int): Float = when (step.coerceIn(-1, 2)) {
        -1 -> 0.90f
        0 -> 1.00f
        1 -> 1.12f
        2 -> 1.24f
        else -> 1.00f
    }
}

@Immutable
data class WordbookColors(
    val bg: Color,
    val bgElevated: Color,
    val bgSoft: Color,
    val bgHover: Color,
    val ink: Color,
    val inkSecondary: Color,
    val inkMuted: Color,
    val border: Color,
    val borderStrong: Color,
    val accent: Color,
    val accentInk: Color,
    val danger: Color,
    val dangerBg: Color,
    val glowPrimary: Color,
    val glowSubtle: Color,
    val scrim: Color,
    val isDark: Boolean
)

val PureWhiteWordbookColors = WordbookColors(
    bg = Color(0xFFFFFFFF),
    bgElevated = Color(0xFFFFFFFF),
    bgSoft = Color(0xFFF3F4F6),
    bgHover = Color(0xFFE5E7EB),
    ink = Color(0xFF111827),
    inkSecondary = Color(0xFF4B5563),
    inkMuted = Color(0xFF6B7280),
    border = Color(0xFFE5E7EB),
    borderStrong = Color(0xFFD1D5DB),
    accent = Color(0xFF111827),
    accentInk = Color(0xFFFFFFFF),
    danger = Color(0xFFB91C1C),
    dangerBg = Color(0xFFFEF2F2),
    glowPrimary = Color(0x20111827),
    glowSubtle = Color(0x124B5563),
    scrim = Color(0x66000000),
    isDark = false
)

val LightWordbookColors = WordbookColors(
    bg = Color(0xFFFAF9F5),
    bgElevated = Color(0xFFFFFFFF),
    bgSoft = Color(0xFFF2F0E9),
    bgHover = Color(0xFFEAE7DE),
    ink = Color(0xFF1D1C1A),
    inkSecondary = Color(0xFF5B5850),
    inkMuted = Color(0xFF8C887D),
    border = Color(0xFFE7E4DC),
    borderStrong = Color(0xFFD4D0C5),
    accent = Color(0xFF1D1C1A),
    accentInk = Color(0xFFFAF9F5),
    danger = Color(0xFF7A2E2E),
    dangerBg = Color(0xFFF6ECEC),
    glowPrimary = Color(0x281D1C1A),
    glowSubtle = Color(0x165B5850),
    scrim = Color(0x6B100F0D),
    isDark = false
)

val DarkWordbookColors = WordbookColors(
    bg = Color(0xFF191918),
    bgElevated = Color(0xFF222220),
    bgSoft = Color(0xFF2B2B28),
    bgHover = Color(0xFF343430),
    ink = Color(0xFFF2F0E9),
    inkSecondary = Color(0xFFB5B1A6),
    inkMuted = Color(0xFF7F7B72),
    border = Color(0xFF31302C),
    borderStrong = Color(0xFF43413B),
    accent = Color(0xFFF2F0E9),
    accentInk = Color(0xFF191918),
    danger = Color(0xFFD88A8A),
    dangerBg = Color(0xFF352323),
    glowPrimary = Color(0x36F2F0E9),
    glowSubtle = Color(0x20D4D0C5),
    scrim = Color(0x99080807),
    isDark = true
)

val CoralPinkWordbookColors = WordbookColors(
    bg = Color(0xFFFFF3F1),
    bgElevated = Color(0xFFFFFFFF),
    bgSoft = Color(0xFFFFE5E1),
    bgHover = Color(0xFFFFD6CF),
    ink = Color(0xFF3A1D1B),
    inkSecondary = Color(0xFF7A4B47),
    inkMuted = Color(0xFFA87672),
    border = Color(0xFFF7D5D0),
    borderStrong = Color(0xFFEEBCB5),
    accent = Color(0xFFFF887A),
    accentInk = Color(0xFFFFFFFF),
    danger = Color(0xFFB91C1C),
    dangerBg = Color(0xFFFFE4E6),
    glowPrimary = Color(0x40FF887A),
    glowSubtle = Color(0x24FF887A),
    scrim = Color(0x663A1D1B),
    isDark = false
)

val BurgundyWordbookColors = WordbookColors(
    bg = Color(0xFF3C141B),
    bgElevated = Color(0xFF4E1B24),
    bgSoft = Color(0xFF64242F),
    bgHover = Color(0xFF762C39),
    ink = Color(0xFFFCEEEF),
    inkSecondary = Color(0xFFE0BFC2),
    inkMuted = Color(0xFFB98F93),
    border = Color(0xFF722B37),
    borderStrong = Color(0xFF8E3947),
    accent = Color(0xFFB44446),
    accentInk = Color(0xFFFFFFFF),
    danger = Color(0xFFFF8E8E),
    dangerBg = Color(0xFF5A1E24),
    glowPrimary = Color(0x44B44446),
    glowSubtle = Color(0x28B44446),
    scrim = Color(0xAA1F080C),
    isDark = true
)

val FrostSnowWordbookColors = WordbookColors(
    bg = Color(0xFFECF4FB),
    bgElevated = Color(0xFFFFFFFF),
    bgSoft = Color(0xFFDFECF7),
    bgHover = Color(0xFFD0E3F3),
    ink = Color(0xFF122336),
    inkSecondary = Color(0xFF3E5974),
    inkMuted = Color(0xFF6A85A0),
    border = Color(0xFFCCE0F1),
    borderStrong = Color(0xFFA9C8E4),
    accent = Color(0xFF2B6CB0),
    accentInk = Color(0xFFFFFFFF),
    danger = Color(0xFFB91C1C),
    dangerBg = Color(0xFFFEF2F2),
    glowPrimary = Color(0x362B6CB0),
    glowSubtle = Color(0x223B82C4),
    scrim = Color(0x660D1C2E),
    isDark = false
)

val WinterNightWordbookColors = WordbookColors(
    bg = Color(0xFF0C1626),
    bgElevated = Color(0xFF142238),
    bgSoft = Color(0xFF1C2E4A),
    bgHover = Color(0xFF253C5E),
    ink = Color(0xFFF0F7FF),
    inkSecondary = Color(0xFFB5CCE4),
    inkMuted = Color(0xFF7B97B6),
    border = Color(0xFF243A57),
    borderStrong = Color(0xFF365277),
    accent = Color(0xFF7CC4FA),
    accentInk = Color(0xFF091526),
    danger = Color(0xFFFF8A8A),
    dangerBg = Color(0xFF381E27),
    glowPrimary = Color(0x407CC4FA),
    glowSubtle = Color(0x247CC4FA),
    scrim = Color(0xA6050B14),
    isDark = true
)

fun colorsForTheme(option: AppThemeOption): WordbookColors = when (option) {
    AppThemeOption.PURE_WHITE -> PureWhiteWordbookColors
    AppThemeOption.WARM_PAPER -> LightWordbookColors
    AppThemeOption.DARK -> DarkWordbookColors
    AppThemeOption.CORAL_PINK -> CoralPinkWordbookColors
    AppThemeOption.FROST_SNOW -> FrostSnowWordbookColors
    AppThemeOption.WINTER_NIGHT -> WinterNightWordbookColors
}

val LocalWordbookColors = staticCompositionLocalOf { LightWordbookColors }
val LocalGlowEnabled = staticCompositionLocalOf { true }
val LocalIsSnowTheme = staticCompositionLocalOf { false }
val LocalAppFontFamily = staticCompositionLocalOf<FontFamily> { FontFamily.Default }
val LocalHeadwordFontFamily = staticCompositionLocalOf<FontFamily> { FontFamily.Serif }

// Ultra-snappy Claude-inspired motion tokens
object FastMotion {
    const val FAST_MS = 110
    const val NORMAL_MS = 145
    const val SHEET_STIFFNESS = 880f
    const val SPRING_DAMPING = 0.88f

    fun <T> snappySpring() = spring<T>(
        dampingRatio = SPRING_DAMPING,
        stiffness = SHEET_STIFFNESS
    )

    fun <T> fastTween(durationMs: Int = FAST_MS) = tween<T>(
        durationMillis = durationMs,
        easing = FastOutSlowInEasing
    )
}

@Composable
fun MinevraWordbookTheme(
    themeOption: AppThemeOption = AppThemeOption.WARM_PAPER,
    darkTheme: Boolean = themeOption.isDark,
    glowEnabled: Boolean = true,
    snowEnabled: Boolean = themeOption.isSnowTheme,
    fontOption: AppFontOption = AppFontOption.DEFAULT,
    headwordFontOption: HeadwordFontOption = HeadwordFontOption.DEFAULT_SERIF,
    fontSizeStep: Int = 0,
    content: @Composable () -> Unit
) {
    val target = colorsForTheme(themeOption)
    val spec = tween<Color>(durationMillis = 160, easing = FastOutSlowInEasing)

    val bg by animateColorAsState(target.bg, spec, label = "bg")
    val bgElevated by animateColorAsState(target.bgElevated, spec, label = "bgElevated")
    val bgSoft by animateColorAsState(target.bgSoft, spec, label = "bgSoft")
    val bgHover by animateColorAsState(target.bgHover, spec, label = "bgHover")
    val ink by animateColorAsState(target.ink, spec, label = "ink")
    val inkSecondary by animateColorAsState(target.inkSecondary, spec, label = "inkSecondary")
    val inkMuted by animateColorAsState(target.inkMuted, spec, label = "inkMuted")
    val border by animateColorAsState(target.border, spec, label = "border")
    val borderStrong by animateColorAsState(target.borderStrong, spec, label = "borderStrong")
    val accent by animateColorAsState(target.accent, spec, label = "accent")
    val accentInk by animateColorAsState(target.accentInk, spec, label = "accentInk")

    val colors = WordbookColors(
        bg = bg,
        bgElevated = bgElevated,
        bgSoft = bgSoft,
        bgHover = bgHover,
        ink = ink,
        inkSecondary = inkSecondary,
        inkMuted = inkMuted,
        border = border,
        borderStrong = borderStrong,
        accent = accent,
        accentInk = accentInk,
        danger = target.danger,
        dangerBg = target.dangerBg,
        glowPrimary = target.glowPrimary,
        glowSubtle = target.glowSubtle,
        scrim = target.scrim,
        isDark = target.isDark
    )

    val baseDensity = LocalDensity.current
    val scaledDensity = Density(
        density = baseDensity.density,
        fontScale = baseDensity.fontScale * AppFontScale.multiplierFor(fontSizeStep)
    )
    val fontFamily = fontOption.toFontFamily()
    val headwordFontFamily = headwordFontOption.toFontFamily()

    CompositionLocalProvider(
        LocalWordbookColors provides colors,
        LocalGlowEnabled provides glowEnabled,
        LocalIsSnowTheme provides snowEnabled,
        LocalAppFontFamily provides fontFamily,
        LocalHeadwordFontFamily provides headwordFontFamily,
        LocalDensity provides scaledDensity
    ) {
        ProvideTextStyle(value = TextStyle(fontFamily = fontFamily)) {
            content()
        }
    }
}

/**
 * Soft ambient glow that can be toggled cleanly ON/OFF in Settings.
 */
fun Modifier.ambientGlow(
    color: Color,
    cornerRadius: Dp = 16.dp,
    blurRadius: Dp = 14.dp,
    offsetY: Dp = 3.dp,
    spread: Dp = 0.dp
): Modifier = composed {
    val glowEnabled = LocalGlowEnabled.current
    if (!glowEnabled || color.alpha <= 0f) {
        this
    } else {
        this.drawBehind {
            val blurPx = blurRadius.toPx().coerceAtLeast(1f)
            val spreadPx = spread.toPx()
            val offsetYPx = offsetY.toPx()
            val cornerPx = cornerRadius.toPx()

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                drawIntoCanvas { canvas ->
                    val paint = Paint()
                    val frameworkPaint = paint.asFrameworkPaint()
                    frameworkPaint.color = color.toArgb()
                    frameworkPaint.maskFilter = BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL)
                    canvas.drawRoundRect(
                        left = -spreadPx,
                        top = -spreadPx + offsetYPx,
                        right = size.width + spreadPx,
                        bottom = size.height + spreadPx + offsetYPx,
                        radiusX = cornerPx,
                        radiusY = cornerPx,
                        paint = paint
                    )
                }
            } else {
                for (step in 3 downTo 1) {
                    val expand = (blurPx * 0.28f) * step
                    drawRoundRect(
                        color = color.copy(alpha = color.alpha * (0.35f / step)),
                        topLeft = Offset(-expand, -expand + offsetYPx),
                        size = Size(size.width + expand * 2f, size.height + expand * 2f),
                        cornerRadius = CornerRadius(cornerPx + expand, cornerPx + expand)
                    )
                }
            }
        }
    }
}
