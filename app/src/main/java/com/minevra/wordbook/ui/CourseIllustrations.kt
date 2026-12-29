package com.minevra.wordbook.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Rich, multi-layered, filled vector illustrations drawn with Compose Canvas
 * for the horizontal Learn course cover banners.
 */
@Composable
fun CourseCoverIllustration(
    illustrationKey: String,
    height: Dp = 152.dp,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        when (illustrationKey) {
            "sunrise_city" -> drawSunriseCityCover()
            "prism_waves" -> drawPrismWavesCover()
            else -> drawSunriseCityCover()
        }
    }
}

private fun DrawScope.drawSunriseCityCover() {
    val w = size.width
    val h = size.height

    // Vibrant sunrise sky gradient
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF2B2D6E),
                Color(0xFF5B4BDB),
                Color(0xFFB36AE2),
                Color(0xFFFF9A76),
                Color(0xFFFFD384)
            )
        )
    )

    // Glowing sun + concentric halos
    val sunCenter = Offset(w * 0.72f, h * 0.42f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x66FFEAA7), Color(0x00FFEAA7)),
            center = sunCenter,
            radius = h * 0.72f
        ),
        radius = h * 0.72f,
        center = sunCenter
    )
    drawCircle(
        color = Color(0xFFFFF3C4),
        radius = h * 0.21f,
        center = sunCenter
    )
    drawCircle(
        color = Color(0xFFFFFFFF).copy(alpha = 0.75f),
        radius = h * 0.13f,
        center = sunCenter
    )

    // Soft clouds
    drawCloud(Offset(w * 0.18f, h * 0.24f), scale = h * 0.0085f, color = Color(0x55FFF1E6))
    drawCloud(Offset(w * 0.48f, h * 0.17f), scale = h * 0.0065f, color = Color(0x44FFE5EC))

    // Distant purple mountain range
    val backHill = Path().apply {
        moveTo(0f, h)
        lineTo(0f, h * 0.64f)
        cubicTo(w * 0.16f, h * 0.40f, w * 0.30f, h * 0.56f, w * 0.48f, h * 0.48f)
        cubicTo(w * 0.64f, h * 0.41f, w * 0.80f, h * 0.60f, w, h * 0.50f)
        lineTo(w, h)
        close()
    }
    drawPath(
        path = backHill,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF6B4C9A), Color(0xFF3E2C6C)),
            startY = h * 0.40f,
            endY = h
        )
    )

    // Midground teal-indigo hills
    val midHill = Path().apply {
        moveTo(0f, h)
        lineTo(0f, h * 0.74f)
        cubicTo(w * 0.22f, h * 0.58f, w * 0.42f, h * 0.76f, w * 0.68f, h * 0.64f)
        cubicTo(w * 0.84f, h * 0.57f, w * 0.92f, h * 0.68f, w, h * 0.66f)
        lineTo(w, h)
        close()
    }
    drawPath(
        path = midHill,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF342E73), Color(0xFF1F1C4D)),
            startY = h * 0.58f,
            endY = h
        )
    )

    // Stylized colorful city skyline silhouettes with warm lit windows
    val buildings = listOf(
        Triple(0.05f, 0.09f, 0.34f),
        Triple(0.15f, 0.07f, 0.44f),
        Triple(0.24f, 0.10f, 0.30f),
        Triple(0.36f, 0.08f, 0.38f),
        Triple(0.58f, 0.08f, 0.36f),
        Triple(0.68f, 0.11f, 0.46f),
        Triple(0.81f, 0.08f, 0.33f),
        Triple(0.90f, 0.07f, 0.26f)
    )
    buildings.forEachIndexed { idx, (xFrac, wFrac, hFrac) ->
        val bx = w * xFrac
        val bw = w * wFrac
        val bh = h * hFrac
        val by = h - bh
        val bColor = if (idx % 2 == 0) Color(0xFF1A1740) else Color(0xFF252059)
        drawRoundRect(
            color = bColor,
            topLeft = Offset(bx, by),
            size = Size(bw, bh + 8f),
            cornerRadius = CornerRadius(8f, 8f)
        )
        // Lit golden windows
        val cols = 2
        val rows = (bh / (h * 0.095f)).toInt().coerceIn(2, 4)
        val winW = bw * 0.22f
        val winH = h * 0.035f
        for (r in 0 until rows) {
            for (col in 0 until cols) {
                if ((idx + r + col) % 3 == 0) continue
                val wx = bx + bw * (0.22f + col * 0.36f)
                val wy = by + h * 0.055f + r * h * 0.075f
                if (wy + winH < h - 6f) {
                    drawRoundRect(
                        color = if ((r + idx) % 2 == 0) Color(0xFFFFE082) else Color(0xFFFFB74D),
                        topLeft = Offset(wx, wy),
                        size = Size(winW, winH),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                }
            }
        }
    }

    // Small flying birds near the sun
    val birdStroke = Stroke(width = 2.4f, cap = StrokeCap.Round)
    listOf(
        Offset(w * 0.56f, h * 0.30f) to 10f,
        Offset(w * 0.61f, h * 0.25f) to 8f,
        Offset(w * 0.52f, h * 0.35f) to 7f
    ).forEach { (pt, sz) ->
        val bird = Path().apply {
            moveTo(pt.x - sz, pt.y)
            quadraticTo(pt.x - sz * 0.45f, pt.y - sz * 0.65f, pt.x, pt.y)
            quadraticTo(pt.x + sz * 0.45f, pt.y - sz * 0.65f, pt.x + sz, pt.y)
        }
        drawPath(bird, color = Color(0xCC2B2D6E), style = birdStroke)
    }
}

private fun DrawScope.drawPrismWavesCover() {
    val w = size.width
    val h = size.height

    // Rich coral-magenta-indigo emotional spectrum background
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFF1E1B4B),
                Color(0xFF6D28D9),
                Color(0xFFEC4899),
                Color(0xFFF97316),
                Color(0xFFFACC15)
            ),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        )
    )

    // Soft glowing orbs representing emotional warmth & depth
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x88FDE047), Color(0x00FDE047)),
            center = Offset(w * 0.82f, h * 0.26f),
            radius = h * 0.52f
        ),
        radius = h * 0.52f,
        center = Offset(w * 0.82f, h * 0.26f)
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x7738BDF8), Color(0x0038BDF8)),
            center = Offset(w * 0.18f, h * 0.30f),
            radius = h * 0.48f
        ),
        radius = h * 0.48f,
        center = Offset(w * 0.18f, h * 0.30f)
    )

    // Layered expressive color waves
    val wave1 = Path().apply {
        moveTo(0f, h)
        lineTo(0f, h * 0.56f)
        cubicTo(w * 0.25f, h * 0.36f, w * 0.50f, h * 0.72f, w * 0.75f, h * 0.48f)
        cubicTo(w * 0.88f, h * 0.38f, w * 0.95f, h * 0.44f, w, h * 0.40f)
        lineTo(w, h)
        close()
    }
    drawPath(
        path = wave1,
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0xCC4C1D95), Color(0xCCDB2777), Color(0xCCEA580C))
        )
    )

    val wave2 = Path().apply {
        moveTo(0f, h)
        lineTo(0f, h * 0.72f)
        cubicTo(w * 0.28f, h * 0.86f, w * 0.52f, h * 0.52f, w * 0.80f, h * 0.70f)
        cubicTo(w * 0.90f, h * 0.76f, w * 0.96f, h * 0.68f, w, h * 0.64f)
        lineTo(w, h)
        close()
    }
    drawPath(
        path = wave2,
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0xDD1E1B4B), Color(0xDD7C3AED), Color(0xDDF43F5E))
        )
    )

    // Central floating faceted prism diamond
    val cx = w * 0.52f
    val cy = h * 0.46f
    val r = h * 0.24f
    val leftFacet = Path().apply {
        moveTo(cx, cy - r)
        lineTo(cx - r * 0.78f, cy)
        lineTo(cx, cy + r)
        close()
    }
    val rightFacet = Path().apply {
        moveTo(cx, cy - r)
        lineTo(cx + r * 0.78f, cy)
        lineTo(cx, cy + r)
        close()
    }
    drawPath(leftFacet, color = Color(0xE6FFFFFF))
    drawPath(rightFacet, color = Color(0xCCFDE68A))

    // Sparkling accent dots
    listOf(
        Triple(0.26f, 0.26f, 5.5f),
        Triple(0.35f, 0.18f, 3.5f),
        Triple(0.70f, 0.22f, 4.5f),
        Triple(0.78f, 0.44f, 6.0f),
        Triple(0.16f, 0.52f, 4.0f)
    ).forEach { (xf, yf, rad) ->
        drawCircle(
            color = Color.White.copy(alpha = 0.85f),
            radius = rad,
            center = Offset(w * xf, h * yf)
        )
    }
}

private fun DrawScope.drawCloud(center: Offset, scale: Float, color: Color) {
    drawCircle(color = color, radius = 16f * scale, center = center)
    drawCircle(color = color, radius = 13f * scale, center = Offset(center.x - 16f * scale, center.y + 4f * scale))
    drawCircle(color = color, radius = 12f * scale, center = Offset(center.x + 16f * scale, center.y + 5f * scale))
}
