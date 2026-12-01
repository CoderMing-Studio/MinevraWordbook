package com.minevra.wordbook.ui

import android.graphics.BlurMaskFilter
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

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

val LocalWordbookColors = staticCompositionLocalOf { LightWordbookColors }
val LocalGlowEnabled = staticCompositionLocalOf { true }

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
    darkTheme: Boolean,
    glowEnabled: Boolean,
    content: @Composable () -> Unit
) {
    val target = if (darkTheme) DarkWordbookColors else LightWordbookColors
    val spec = tween<Color>(durationMillis = 140, easing = FastOutSlowInEasing)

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
        isDark = darkTheme
    )

    CompositionLocalProvider(
        LocalWordbookColors provides colors,
        LocalGlowEnabled provides glowEnabled
    ) {
        content()
    }
}

/**
 * Soft warm-monochrome ambient glow that can be toggled cleanly ON/OFF in Settings.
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
                // Smooth layered fallback for Android 8.0 / 8.1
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
