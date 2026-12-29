package com.minevra.wordbook.ui

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal val SECTION4_VISUAL_KEYS: Set<String> = setOf(
    // Popular Sports & Equipment (20)
    "soccer", "basketball", "tennis", "volleyball", "baseball", "badminton",
    "swimming", "cycling", "running", "boxing", "golf", "skiing", "archery",
    "bowling", "table_tennis", "racket", "helmet", "trophy", "medal", "whistle",
    // Musical Instruments (20)
    "piano", "guitar", "violin", "drum", "flute", "trumpet", "saxophone", "cello",
    "harp", "accordion", "banjo", "ukulele", "clarinet", "trombone", "tambourine",
    "xylophone", "cymbals", "harmonica", "electric_guitar", "maracas"
)

internal fun DrawScope.drawSection4Illustration(key: String): Boolean {
    when (key) {
        // ===== POPULAR SPORTS & EQUIPMENT =====
        "soccer" -> drawSoccerBall()
        "basketball" -> drawBasketball()
        "tennis" -> drawTennisBall()
        "volleyball" -> drawVolleyball()
        "baseball" -> drawBaseball()
        "badminton" -> drawShuttlecock()
        "swimming" -> drawSwimmingGoggles()
        "cycling" -> drawCyclingWheel()
        "running" -> drawRunningShoe()
        "boxing" -> drawBoxingGlove()
        "golf" -> drawGolfGreen()
        "skiing" -> drawSkis()
        "archery" -> drawArcheryTarget()
        "bowling" -> drawBowlingPinBall()
        "table_tennis" -> drawPingPongPaddle()
        "racket" -> drawTennisRacket()
        "helmet" -> drawSportsHelmet()
        "trophy" -> drawGoldenTrophy()
        "medal" -> drawGoldMedal()
        "whistle" -> drawRefereeWhistle()

        // ===== MUSICAL INSTRUMENTS =====
        "piano" -> drawGrandPianoKeys()
        "guitar" -> drawAcousticGuitar(small = false)
        "ukulele" -> drawAcousticGuitar(small = true)
        "electric_guitar" -> drawElectricGuitar()
        "violin" -> drawBowedString(isCello = false)
        "cello" -> drawBowedString(isCello = true)
        "banjo" -> drawBanjo()
        "harp" -> drawHarp()
        "drum" -> drawSnareDrum()
        "tambourine" -> drawTambourine()
        "xylophone" -> drawXylophone()
        "cymbals" -> drawCymbals()
        "maracas" -> drawMaracas()
        "flute" -> drawFlute()
        "clarinet" -> drawClarinet()
        "trumpet" -> drawTrumpet()
        "trombone" -> drawTrombone()
        "saxophone" -> drawSaxophone()
        "accordion" -> drawAccordion()
        "harmonica" -> drawHarmonica()

        else -> return false
    }
    return true
}

/* ==================== POPULAR SPORTS & EQUIPMENT ==================== */

private fun DrawScope.drawSoccerBall() {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)
    val r = w * 0.34f
    drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFFE2E8F0)), Offset(w * 0.38f, h * 0.36f), r * 1.4f), r, c)
    drawCircle(Color(0xFF94A3B8), r, c, style = Stroke(w * 0.02f))
    // Center pentagon
    val pent = Path()
    for (i in 0..4) {
        val a = -PI / 2.0 + i * 2.0 * PI / 5.0
        val px = c.x + (cos(a) * r * 0.36f).toFloat()
        val py = c.y + (sin(a) * r * 0.36f).toFloat()
        if (i == 0) pent.moveTo(px, py) else pent.lineTo(px, py)
        // Seam lines out to edge patches
        val ex = c.x + (cos(a) * r * 0.88f).toFloat()
        val ey = c.y + (sin(a) * r * 0.88f).toFloat()
        drawLine(Color(0xFF475569), Offset(px, py), Offset(ex, ey), w * 0.018f)
        drawCircle(Color(0xFF1E293B), r * 0.16f, Offset(ex, ey))
    }
    pent.close()
    drawPath(pent, Color(0xFF1E293B))
}

private fun DrawScope.drawBasketball() {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)
    val r = w * 0.34f
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFB923C), Color(0xFFC2410C)), Offset(w * 0.38f, h * 0.36f), r * 1.4f), r, c)
    drawLine(Color(0xFF431407), Offset(c.x - r, c.y), Offset(c.x + r, c.y), w * 0.026f)
    drawLine(Color(0xFF431407), Offset(c.x, c.y - r), Offset(c.x, c.y + r), w * 0.026f)
    drawArc(Color(0xFF431407), -65f, 130f, false, Offset(w * 0.05f, h * 0.24f), Size(w * 0.34f, h * 0.52f), style = Stroke(w * 0.026f))
    drawArc(Color(0xFF431407), 115f, 130f, false, Offset(w * 0.61f, h * 0.24f), Size(w * 0.34f, h * 0.52f), style = Stroke(w * 0.026f))
}

private fun DrawScope.drawTennisBall() {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)
    val r = w * 0.33f
    drawCircle(Brush.radialGradient(listOf(Color(0xFFD9F99D), Color(0xFF84CC16)), Offset(w * 0.38f, h * 0.36f), r * 1.4f), r, c)
    drawArc(Color.White, -55f, 110f, false, Offset(w * 0.02f, h * 0.22f), Size(w * 0.38f, h * 0.56f), style = Stroke(w * 0.042f, cap = StrokeCap.Round))
    drawArc(Color.White, 125f, 110f, false, Offset(w * 0.60f, h * 0.22f), Size(w * 0.38f, h * 0.56f), style = Stroke(w * 0.042f, cap = StrokeCap.Round))
}

private fun DrawScope.drawVolleyball() {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)
    val r = w * 0.34f
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFEF08A), Color(0xFFFACC15)), Offset(w * 0.40f, h * 0.36f), r * 1.4f), r, c)
    // Blue panel sweep
    drawArc(Color(0xFF2563EB), 200f, 120f, true, Offset(c.x - r, c.y - r), Size(r * 2f, r * 2f))
    drawArc(Color(0xFFF8FAFC), 40f, 110f, true, Offset(c.x - r, c.y - r), Size(r * 2f, r * 2f))
    // Curved seam lines
    for (deg in listOf(0f, 120f, 240f)) {
        rotate(deg, c) {
            val p = Path().apply {
                moveTo(c.x, c.y)
                quadraticTo(c.x + r * 0.45f, c.y - r * 0.22f, c.x + r * 0.96f, c.y - r * 0.10f)
            }
            drawPath(p, Color(0xFF1E3A8A), style = Stroke(w * 0.025f))
        }
    }
    drawCircle(Color(0xFF1E3A8A), r, c, style = Stroke(w * 0.022f))
}

private fun DrawScope.drawBaseball() {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)
    val r = w * 0.33f
    drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFFE2E8F0)), Offset(w * 0.38f, h * 0.38f), r * 1.4f), r, c)
    drawArc(Color(0xFFDC2626), -55f, 110f, false, Offset(w * 0.03f, h * 0.22f), Size(w * 0.38f, h * 0.56f), style = Stroke(w * 0.03f, cap = StrokeCap.Round))
    drawArc(Color(0xFFDC2626), 125f, 110f, false, Offset(w * 0.59f, h * 0.22f), Size(w * 0.38f, h * 0.56f), style = Stroke(w * 0.03f, cap = StrokeCap.Round))
    for (y in listOf(0.36f, 0.46f, 0.56f, 0.64f)) {
        drawLine(Color(0xFFDC2626), Offset(w * 0.32f, h * y), Offset(w * 0.39f, h * (y - 0.02f)), w * 0.02f, StrokeCap.Round)
        drawLine(Color(0xFFDC2626), Offset(w * 0.61f, h * (y - 0.02f)), Offset(w * 0.68f, h * y), w * 0.02f, StrokeCap.Round)
    }
}

private fun DrawScope.drawShuttlecock() {
    val w = size.width; val h = size.height
    rotate(-32f, Offset(w * 0.5f, h * 0.5f)) {
        val skirt = Path().apply {
            moveTo(w * 0.38f, h * 0.60f)
            lineTo(w * 0.24f, h * 0.20f)
            lineTo(w * 0.76f, h * 0.20f)
            lineTo(w * 0.62f, h * 0.60f)
            close()
        }
        drawPath(skirt, Color(0xFFF8FAFC))
        drawPath(skirt, Color(0xFFCBD5E1), style = Stroke(w * 0.025f))
        // Feather ribs
        drawLine(Color(0xFF94A3B8), Offset(w * 0.44f, h * 0.60f), Offset(w * 0.39f, h * 0.20f), w * 0.018f)
        drawLine(Color(0xFF94A3B8), Offset(w * 0.56f, h * 0.60f), Offset(w * 0.61f, h * 0.20f), w * 0.018f)
        drawLine(Color(0xFF94A3B8), Offset(w * 0.50f, h * 0.60f), Offset(w * 0.50f, h * 0.20f), w * 0.018f)
        // Red band + cork dome
        drawRect(Color(0xFFEF4444), Offset(w * 0.37f, h * 0.57f), Size(w * 0.26f, h * 0.06f))
        drawArc(Color(0xFFFDE68A), 0f, 180f, true, Offset(w * 0.37f, h * 0.52f), Size(w * 0.26f, h * 0.28f))
    }
}

private fun DrawScope.drawSwimmingGoggles() {
    val w = size.width; val h = size.height
    // Water ripples below
    drawLine(Color(0xFF38BDF8), Offset(w * 0.16f, h * 0.74f), Offset(w * 0.84f, h * 0.74f), w * 0.04f, StrokeCap.Round)
    drawLine(Color(0xFF7DD3FC), Offset(w * 0.24f, h * 0.82f), Offset(w * 0.76f, h * 0.82f), w * 0.03f, StrokeCap.Round)
    // Strap
    drawLine(Color(0xFF1E3A8A), Offset(w * 0.12f, h * 0.44f), Offset(w * 0.88f, h * 0.44f), w * 0.06f, StrokeCap.Round)
    // Twin goggles lenses
    drawRoundRect(Color(0xFF0F172A), Offset(w * 0.16f, h * 0.30f), Size(w * 0.31f, h * 0.28f), CornerRadius(w * 0.11f, w * 0.11f))
    drawRoundRect(Color(0xFF0F172A), Offset(w * 0.53f, h * 0.30f), Size(w * 0.31f, h * 0.28f), CornerRadius(w * 0.11f, w * 0.11f))
    drawRoundRect(Color(0xFF38BDF8), Offset(w * 0.20f, h * 0.34f), Size(w * 0.23f, h * 0.20f), CornerRadius(w * 0.08f, w * 0.08f))
    drawRoundRect(Color(0xFF38BDF8), Offset(w * 0.57f, h * 0.34f), Size(w * 0.23f, h * 0.20f), CornerRadius(w * 0.08f, w * 0.08f))
}

private fun DrawScope.drawCyclingWheel() {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)
    // Spokes
    for (deg in 0 until 360 step 30) {
        val rad = deg * PI / 180.0
        drawLine(Color(0xFF94A3B8), c, Offset(c.x + (cos(rad) * w * 0.30f).toFloat(), c.y + (sin(rad) * w * 0.30f).toFloat()), w * 0.014f)
    }
    // Tire & bright rim
    drawCircle(Color(0xFF1E293B), w * 0.34f, c, style = Stroke(w * 0.075f))
    drawCircle(Color(0xFFEF4444), w * 0.29f, c, style = Stroke(w * 0.025f))
    // Gear hub
    drawCircle(Color(0xFFFACC15), w * 0.07f, c)
    drawCircle(Color(0xFF334155), w * 0.03f, c)
}

private fun DrawScope.drawRunningShoe() {
    val w = size.width; val h = size.height
    // Speed lines behind
    drawLine(Color(0xFF38BDF8), Offset(w * 0.06f, h * 0.44f), Offset(w * 0.20f, h * 0.44f), w * 0.028f, StrokeCap.Round)
    drawLine(Color(0xFF38BDF8), Offset(w * 0.08f, h * 0.54f), Offset(w * 0.18f, h * 0.54f), w * 0.028f, StrokeCap.Round)
    // Shoe upper
    val upper = Path().apply {
        moveTo(w * 0.22f, h * 0.64f)
        lineTo(w * 0.24f, h * 0.34f)
        lineTo(w * 0.42f, h * 0.34f)
        lineTo(w * 0.54f, h * 0.46f)
        quadraticTo(w * 0.84f, h * 0.48f, w * 0.88f, h * 0.66f)
        close()
    }
    drawPath(upper, Brush.linearGradient(listOf(Color(0xFFEF4444), Color(0xFFB91C1C))))
    // White cushioning sole
    drawRoundRect(Color(0xFFF8FAFC), Offset(w * 0.19f, h * 0.64f), Size(w * 0.72f, h * 0.11f), CornerRadius(w * 0.05f, w * 0.05f))
    drawLine(Color(0xFFFACC15), Offset(w * 0.34f, h * 0.56f), Offset(w * 0.66f, h * 0.54f), w * 0.04f, StrokeCap.Round)
}

private fun DrawScope.drawBoxingGlove() {
    val w = size.width; val h = size.height
    // Padded red glove dome
    drawRoundRect(
        brush = Brush.radialGradient(listOf(Color(0xFFF87171), Color(0xFFB91C1C)), Offset(w * 0.44f, h * 0.36f), w * 0.38f),
        topLeft = Offset(w * 0.24f, h * 0.18f),
        size = Size(w * 0.56f, h * 0.48f),
        cornerRadius = CornerRadius(w * 0.24f, w * 0.24f)
    )
    // Tucked thumb
    drawOval(Color(0xFFDC2626), Offset(w * 0.16f, h * 0.36f), Size(w * 0.22f, h * 0.28f))
    // White wrist cuff
    drawRoundRect(Color(0xFFF8FAFC), Offset(w * 0.30f, h * 0.62f), Size(w * 0.42f, h * 0.20f), CornerRadius(w * 0.05f, w * 0.05f))
    drawLine(Color(0xFFEF4444), Offset(w * 0.38f, h * 0.72f), Offset(w * 0.64f, h * 0.72f), w * 0.032f, StrokeCap.Round)
}

private fun DrawScope.drawGolfGreen() {
    val w = size.width; val h = size.height
    // Green mound
    drawOval(Brush.linearGradient(listOf(Color(0xFF4ADE80), Color(0xFF16A34A))), Offset(w * 0.12f, h * 0.60f), Size(w * 0.76f, h * 0.26f))
    // Hole
    drawOval(Color(0xFF14532D), Offset(w * 0.48f, h * 0.68f), Size(w * 0.16f, h * 0.07f))
    // Flagpole & red pennant
    drawLine(Color(0xFFF8FAFC), Offset(w * 0.56f, h * 0.70f), Offset(w * 0.56f, h * 0.18f), w * 0.032f, StrokeCap.Round)
    val flag = Path().apply {
        moveTo(w * 0.56f, h * 0.18f)
        lineTo(w * 0.84f, h * 0.28f)
        lineTo(w * 0.56f, h * 0.38f)
        close()
    }
    drawPath(flag, Color(0xFFEF4444))
    // White dimpled golf ball
    drawCircle(Color.White, w * 0.075f, Offset(w * 0.33f, h * 0.67f))
}

private fun DrawScope.drawSkis() {
    val w = size.width; val h = size.height
    // Crossed skis
    rotate(28f, Offset(w * 0.5f, h * 0.5f)) {
        drawRoundRect(Color(0xFF3B82F6), Offset(w * 0.43f, h * 0.10f), Size(w * 0.14f, h * 0.78f), CornerRadius(w * 0.07f, w * 0.07f))
        drawRect(Color(0xFF1E293B), Offset(w * 0.43f, h * 0.44f), Size(w * 0.14f, h * 0.12f))
    }
    rotate(-28f, Offset(w * 0.5f, h * 0.5f)) {
        drawRoundRect(Color(0xFFEF4444), Offset(w * 0.43f, h * 0.10f), Size(w * 0.14f, h * 0.78f), CornerRadius(w * 0.07f, w * 0.07f))
        drawRect(Color(0xFF1E293B), Offset(w * 0.43f, h * 0.44f), Size(w * 0.14f, h * 0.12f))
    }
}

private fun DrawScope.drawArcheryTarget() {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.48f, h * 0.52f)
    drawCircle(Color(0xFF38BDF8), w * 0.34f, c)
    drawCircle(Color.White, w * 0.26f, c)
    drawCircle(Color(0xFFEF4444), w * 0.18f, c)
    drawCircle(Color(0xFFFACC15), w * 0.095f, c)
    // Arrow hitting bullseye
    drawLine(Color(0xFF78350F), Offset(w * 0.50f, h * 0.50f), Offset(w * 0.86f, h * 0.18f), w * 0.036f, StrokeCap.Round)
    drawLine(Color(0xFF22C55E), Offset(w * 0.78f, h * 0.14f), Offset(w * 0.86f, h * 0.18f), w * 0.032f, StrokeCap.Round)
    drawLine(Color(0xFF22C55E), Offset(w * 0.86f, h * 0.18f), Offset(w * 0.88f, h * 0.27f), w * 0.032f, StrokeCap.Round)
}

private fun DrawScope.drawBowlingPinBall() {
    val w = size.width; val h = size.height
    // White bowling pin
    drawOval(Color(0xFFF8FAFC), Offset(w * 0.24f, h * 0.38f), Size(w * 0.24f, h * 0.44f))
    drawCircle(Color(0xFFF8FAFC), w * 0.085f, Offset(w * 0.36f, h * 0.24f))
    drawRect(Color(0xFFF8FAFC), Offset(w * 0.31f, h * 0.28f), Size(w * 0.10f, h * 0.14f))
    drawLine(Color(0xFFEF4444), Offset(w * 0.31f, h * 0.34f), Offset(w * 0.41f, h * 0.34f), w * 0.028f)
    drawLine(Color(0xFFEF4444), Offset(w * 0.30f, h * 0.40f), Offset(w * 0.42f, h * 0.40f), w * 0.024f)
    // Deep blue bowling ball
    val bc = Offset(w * 0.62f, h * 0.60f)
    drawCircle(Brush.radialGradient(listOf(Color(0xFF6366F1), Color(0xFF1E1B4B)), Offset(w * 0.56f, h * 0.52f), w * 0.28f), w * 0.23f, bc)
    // Three finger holes
    drawCircle(Color(0xFF0F172A), w * 0.028f, Offset(w * 0.58f, h * 0.53f))
    drawCircle(Color(0xFF0F172A), w * 0.028f, Offset(w * 0.66f, h * 0.52f))
    drawCircle(Color(0xFF0F172A), w * 0.028f, Offset(w * 0.63f, h * 0.60f))
}

private fun DrawScope.drawPingPongPaddle() {
    val w = size.width; val h = size.height
    rotate(-35f, Offset(w * 0.46f, h * 0.50f)) {
        // Wooden handle
        drawRoundRect(Color(0xFFD97706), Offset(w * 0.40f, h * 0.58f), Size(w * 0.14f, h * 0.28f), CornerRadius(w * 0.04f, w * 0.04f))
        // Red rubber blade
        drawCircle(Brush.radialGradient(listOf(Color(0xFFF87171), Color(0xFFDC2626)), Offset(w * 0.42f, h * 0.36f), w * 0.30f), w * 0.25f, Offset(w * 0.47f, h * 0.40f))
    }
    // White ping-pong ball bouncing
    drawCircle(Color.White, w * 0.10f, Offset(w * 0.78f, h * 0.26f))
    drawCircle(Color(0xFFCBD5E1), w * 0.10f, Offset(w * 0.78f, h * 0.26f), style = Stroke(w * 0.015f))
}

private fun DrawScope.drawTennisRacket() {
    val w = size.width; val h = size.height
    rotate(38f, Offset(w * 0.5f, h * 0.5f)) {
        // Strings mesh inside head
        for (x in listOf(0.38f, 0.44f, 0.50f, 0.56f, 0.62f)) {
            drawLine(Color(0xFFCBD5E1), Offset(w * x, h * 0.16f), Offset(w * x, h * 0.54f), w * 0.012f)
        }
        for (y in listOf(0.24f, 0.32f, 0.40f, 0.48f)) {
            drawLine(Color(0xFFCBD5E1), Offset(w * 0.33f, h * y), Offset(w * 0.67f, h * y), w * 0.012f)
        }
        // Oval frame
        drawOval(Color(0xFF2563EB), Offset(w * 0.30f, h * 0.13f), Size(w * 0.40f, h * 0.44f), style = Stroke(w * 0.048f))
        // Throat V + grip handle
        drawLine(Color(0xFF1D4ED8), Offset(w * 0.42f, h * 0.56f), Offset(w * 0.50f, h * 0.67f), w * 0.036f)
        drawLine(Color(0xFF1D4ED8), Offset(w * 0.58f, h * 0.56f), Offset(w * 0.50f, h * 0.67f), w * 0.036f)
        drawRoundRect(Color(0xFF1E293B), Offset(w * 0.455f, h * 0.66f), Size(w * 0.09f, h * 0.24f), CornerRadius(w * 0.03f, w * 0.03f))
    }
}

private fun DrawScope.drawSportsHelmet() {
    val w = size.width; val h = size.height
    // Aerodynamic helmet shell
    drawArc(
        brush = Brush.linearGradient(listOf(Color(0xFF38BDF8), Color(0xFF1D4ED8))),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(w * 0.12f, h * 0.22f),
        size = Size(w * 0.76f, h * 0.76f)
    )
    // Air vents
    drawRoundRect(Color(0xFF0F172A), Offset(w * 0.34f, h * 0.36f), Size(w * 0.14f, h * 0.06f), CornerRadius(w * 0.03f, w * 0.03f))
    drawRoundRect(Color(0xFF0F172A), Offset(w * 0.56f, h * 0.38f), Size(w * 0.14f, h * 0.06f), CornerRadius(w * 0.03f, w * 0.03f))
    // Chin strap
    drawLine(Color(0xFF334155), Offset(w * 0.32f, h * 0.60f), Offset(w * 0.44f, h * 0.78f), w * 0.036f, StrokeCap.Round)
    drawLine(Color(0xFF334155), Offset(w * 0.58f, h * 0.60f), Offset(w * 0.44f, h * 0.78f), w * 0.036f, StrokeCap.Round)
}

private fun DrawScope.drawGoldenTrophy() {
    val w = size.width; val h = size.height
    // Handles
    drawArc(Color(0xFFD97706), 90f, 180f, false, Offset(w * 0.16f, h * 0.22f), Size(w * 0.22f, h * 0.26f), style = Stroke(w * 0.048f))
    drawArc(Color(0xFFD97706), -90f, 180f, false, Offset(w * 0.62f, h * 0.22f), Size(w * 0.22f, h * 0.26f), style = Stroke(w * 0.048f))
    // Cup bowl
    val cup = Path().apply {
        moveTo(w * 0.26f, h * 0.16f)
        lineTo(w * 0.74f, h * 0.16f)
        cubicTo(w * 0.74f, h * 0.52f, w * 0.60f, h * 0.60f, w * 0.50f, h * 0.60f)
        cubicTo(w * 0.40f, h * 0.60f, w * 0.26f, h * 0.52f, w * 0.26f, h * 0.16f)
        close()
    }
    drawPath(cup, Brush.linearGradient(listOf(Color(0xFFFEF08A), Color(0xFFF59E0B), Color(0xFFB45309))))
    // Stem & pedestal base
    drawRect(Color(0xFFD97706), Offset(w * 0.45f, h * 0.58f), Size(w * 0.10f, h * 0.15f))
    drawRoundRect(Color(0xFF78350F), Offset(w * 0.28f, h * 0.72f), Size(w * 0.44f, h * 0.12f), CornerRadius(w * 0.03f, w * 0.03f))
    drawRect(Color(0xFFFDE047), Offset(w * 0.38f, h * 0.76f), Size(w * 0.24f, h * 0.04f))
}

private fun DrawScope.drawGoldMedal() {
    val w = size.width; val h = size.height
    // V-ribbon
    val r1 = Path().apply {
        moveTo(w * 0.30f, h * 0.12f); lineTo(w * 0.45f, h * 0.12f); lineTo(w * 0.55f, h * 0.46f); lineTo(w * 0.42f, h * 0.46f); close()
    }
    val r2 = Path().apply {
        moveTo(w * 0.70f, h * 0.12f); lineTo(w * 0.55f, h * 0.12f); lineTo(w * 0.45f, h * 0.46f); lineTo(w * 0.58f, h * 0.46f); close()
    }
    drawPath(r1, Color(0xFF2563EB))
    drawPath(r2, Color(0xFFEF4444))
    // Medallion disc
    val c = Offset(w * 0.50f, h * 0.62f)
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFEF08A), Color(0xFFD97706)), Offset(w * 0.42f, h * 0.54f), w * 0.26f), w * 0.23f, c)
    drawCircle(Color(0xFFB45309), w * 0.17f, c, style = Stroke(w * 0.024f))
    // Star in center
    val star = Path()
    for (i in 0 until 10) {
        val a = -PI / 2.0 + i * PI / 5.0
        val rad = if (i % 2 == 0) w * 0.11f else w * 0.048f
        val x = c.x + (cos(a) * rad).toFloat()
        val y = c.y + (sin(a) * rad).toFloat()
        if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
    }
    star.close()
    drawPath(star, Color(0xFFFEF9C3))
}

private fun DrawScope.drawRefereeWhistle() {
    val w = size.width; val h = size.height
    // Mouthpiece + cylinder
    drawRoundRect(Color(0xFF64748B), Offset(w * 0.14f, h * 0.34f), Size(w * 0.44f, h * 0.18f), CornerRadius(w * 0.04f, w * 0.04f))
    // Round resonant chamber
    drawCircle(Brush.radialGradient(listOf(Color(0xFFE2E8F0), Color(0xFF475569)), Offset(w * 0.56f, h * 0.46f), w * 0.26f), w * 0.22f, Offset(w * 0.60f, h * 0.54f))
    drawCircle(Color(0xFF1E293B), w * 0.08f, Offset(w * 0.60f, h * 0.54f))
    // Ring loop
    drawCircle(Color(0xFF94A3B8), w * 0.06f, Offset(w * 0.84f, h * 0.46f), style = Stroke(w * 0.025f))
}

/* ==================== MUSICAL INSTRUMENTS ==================== */

private fun DrawScope.drawGrandPianoKeys() {
    val w = size.width; val h = size.height
    // Glossy piano frame
    drawRoundRect(Color(0xFF1E293B), Offset(w * 0.10f, h * 0.22f), Size(w * 0.80f, h * 0.56f), CornerRadius(w * 0.06f, w * 0.06f))
    // 7 white keys
    val kw = w * 0.72f / 7f
    for (i in 0..6) {
        drawRoundRect(Color.White, Offset(w * 0.14f + i * kw + 1.5f, h * 0.32f), Size(kw - 3f, h * 0.42f), CornerRadius(w * 0.015f, w * 0.015f))
    }
    // 5 black sharps/flats
    for (idx in listOf(0, 1, 3, 4, 5)) {
        drawRoundRect(Color(0xFF0F172A), Offset(w * 0.14f + (idx + 0.68f) * kw, h * 0.32f), Size(kw * 0.64f, h * 0.25f), CornerRadius(w * 0.012f, w * 0.012f))
    }
}

private fun DrawScope.drawAcousticGuitar(small: Boolean) {
    val w = size.width; val h = size.height
    val c1 = if (small) Color(0xFFF59E0B) else Color(0xFFD97706)
    val c2 = if (small) Color(0xFFB45309) else Color(0xFF78350F)
    rotate(36f, Offset(w * 0.5f, h * 0.5f)) {
        // Neck & headstock
        drawRect(Color(0xFF5C3A21), Offset(w * 0.46f, h * 0.12f), Size(w * 0.08f, h * 0.38f))
        drawRoundRect(Color(0xFF451A03), Offset(w * 0.44f, h * 0.08f), Size(w * 0.12f, h * 0.10f), CornerRadius(w * 0.02f, w * 0.02f))
        // Figure-8 body
        val scale = if (small) 0.82f else 1.0f
        drawCircle(Brush.radialGradient(listOf(c1, c2), Offset(w * 0.46f, h * 0.54f), w * 0.26f), w * 0.16f * scale, Offset(w * 0.50f, h * 0.54f))
        drawCircle(Brush.radialGradient(listOf(c1, c2), Offset(w * 0.46f, h * 0.72f), w * 0.30f), w * 0.22f * scale, Offset(w * 0.50f, h * 0.72f))
        // Sound hole & bridge
        drawCircle(Color(0xFF1E293B), w * 0.065f * scale, Offset(w * 0.50f, h * 0.60f))
        drawRect(Color(0xFF451A03), Offset(w * 0.42f, h * 0.75f), Size(w * 0.16f, h * 0.04f))
    }
}

private fun DrawScope.drawElectricGuitar() {
    val w = size.width; val h = size.height
    rotate(36f, Offset(w * 0.5f, h * 0.5f)) {
        drawRect(Color(0xFFFDE68A), Offset(w * 0.465f, h * 0.10f), Size(w * 0.07f, h * 0.42f))
        drawRoundRect(Color(0xFFDC2626), Offset(w * 0.45f, h * 0.06f), Size(w * 0.10f, h * 0.10f), CornerRadius(w * 0.02f, w * 0.02f))
        // Asymmetric red body
        val body = Path().apply {
            moveTo(w * 0.45f, h * 0.46f)
            lineTo(w * 0.34f, h * 0.42f)
            cubicTo(w * 0.26f, h * 0.56f, w * 0.28f, h * 0.86f, w * 0.50f, h * 0.88f)
            cubicTo(w * 0.72f, h * 0.86f, w * 0.72f, h * 0.58f, w * 0.64f, h * 0.48f)
            lineTo(w * 0.55f, h * 0.48f)
            close()
        }
        drawPath(body, Brush.linearGradient(listOf(Color(0xFFEF4444), Color(0xFF991B1B))))
        // White pickguard & silver pickups
        drawOval(Color.White, Offset(w * 0.37f, h * 0.54f), Size(w * 0.24f, h * 0.24f))
        drawRect(Color(0xFF1E293B), Offset(w * 0.42f, h * 0.60f), Size(w * 0.16f, h * 0.045f))
        drawRect(Color(0xFF1E293B), Offset(w * 0.42f, h * 0.69f), Size(w * 0.16f, h * 0.045f))
    }
}

private fun DrawScope.drawBowedString(isCello: Boolean) {
    val w = size.width; val h = size.height
    val c1 = if (isCello) Color(0xFFB45309) else Color(0xFFD97706)
    val c2 = if (isCello) Color(0xFF78350F) else Color(0xFF92400E)
    // Bow diagonal behind
    drawLine(Color(0xFF92400E), Offset(w * 0.16f, h * 0.74f), Offset(w * 0.84f, h * 0.26f), w * 0.028f, StrokeCap.Round)
    drawLine(Color(0xFFF8FAFC), Offset(w * 0.18f, h * 0.77f), Offset(w * 0.86f, h * 0.29f), w * 0.012f)
    // Neck & scroll
    drawRect(Color(0xFF1E293B), Offset(w * 0.47f, h * 0.12f), Size(w * 0.06f, h * 0.42f))
    drawCircle(c2, w * 0.048f, Offset(w * 0.50f, h * 0.12f))
    // Endpin for cello
    if (isCello) {
        drawLine(Color(0xFF94A3B8), Offset(w * 0.50f, h * 0.80f), Offset(w * 0.50f, h * 0.90f), w * 0.026f, StrokeCap.Round)
    }
    // Waisted wooden body
    val s = if (isCello) 1.08f else 0.92f
    drawOval(Brush.linearGradient(listOf(c1, c2)), Offset(w * (0.50f - 0.17f * s), h * 0.38f), Size(w * 0.34f * s, h * 0.22f * s))
    drawOval(Brush.linearGradient(listOf(c1, c2)), Offset(w * (0.50f - 0.21f * s), h * 0.54f), Size(w * 0.42f * s, h * 0.28f * s))
    // F-holes & chinrest/tailpiece
    drawLine(Color(0xFF1E293B), Offset(w * 0.41f, h * 0.56f), Offset(w * 0.39f, h * 0.66f), w * 0.02f, StrokeCap.Round)
    drawLine(Color(0xFF1E293B), Offset(w * 0.59f, h * 0.56f), Offset(w * 0.61f, h * 0.66f), w * 0.02f, StrokeCap.Round)
    drawRect(Color(0xFF1E293B), Offset(w * 0.47f, h * 0.68f), Size(w * 0.06f, h * 0.12f))
}

private fun DrawScope.drawBanjo() {
    val w = size.width; val h = size.height
    rotate(36f, Offset(w * 0.5f, h * 0.5f)) {
        drawRect(Color(0xFF78350F), Offset(w * 0.465f, h * 0.10f), Size(w * 0.07f, h * 0.44f))
        // Round drumhead body
        drawCircle(Color(0xFFB45309), w * 0.24f, Offset(w * 0.50f, h * 0.66f))
        drawCircle(Color(0xFFFEF3C7), w * 0.20f, Offset(w * 0.50f, h * 0.66f))
        drawRect(Color(0xFF78350F), Offset(w * 0.42f, h * 0.68f), Size(w * 0.16f, h * 0.035f))
    }
}

private fun DrawScope.drawHarp() {
    val w = size.width; val h = size.height
    // Golden pillar & curved neck
    drawLine(Color(0xFFD97706), Offset(w * 0.26f, h * 0.16f), Offset(w * 0.26f, h * 0.82f), w * 0.065f, StrokeCap.Round)
    val curve = Path().apply {
        moveTo(w * 0.26f, h * 0.18f)
        cubicTo(w * 0.46f, h * 0.14f, w * 0.58f, h * 0.34f, w * 0.78f, h * 0.30f)
        lineTo(w * 0.40f, h * 0.82f)
    }
    drawPath(curve, Color(0xFFF59E0B), style = Stroke(w * 0.06f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawRoundRect(Color(0xFFB45309), Offset(w * 0.20f, h * 0.78f), Size(w * 0.32f, h * 0.08f), CornerRadius(w * 0.03f, w * 0.03f))
    // Harp strings
    for (i in 0..4) {
        val x = w * (0.34f + i * 0.075f)
        val topY = h * (0.20f + i * 0.028f)
        val botY = h * (0.78f - i * 0.07f)
        drawLine(Color(0xFFFEF08A), Offset(x, topY), Offset(x, botY), w * 0.016f)
    }
}

private fun DrawScope.drawSnareDrum() {
    val w = size.width; val h = size.height
    // Drumsticks above
    drawLine(Color(0xFFD97706), Offset(w * 0.22f, h * 0.16f), Offset(w * 0.58f, h * 0.38f), w * 0.032f, StrokeCap.Round)
    drawLine(Color(0xFFD97706), Offset(w * 0.78f, h * 0.16f), Offset(w * 0.42f, h * 0.38f), w * 0.032f, StrokeCap.Round)
    // Red cylindrical shell
    drawRoundRect(Brush.linearGradient(listOf(Color(0xFFEF4444), Color(0xFF991B1B))), Offset(w * 0.16f, h * 0.40f), Size(w * 0.68f, h * 0.36f), CornerRadius(w * 0.06f, w * 0.06f))
    // White drumhead oval on top
    drawOval(Color(0xFFF8FAFC), Offset(w * 0.16f, h * 0.32f), Size(w * 0.68f, h * 0.18f))
    drawOval(Color(0xFFCBD5E1), Offset(w * 0.16f, h * 0.32f), Size(w * 0.68f, h * 0.18f), style = Stroke(w * 0.03f))
    // Zigzag gold tension cords
    val zig = Path().apply {
        moveTo(w * 0.20f, h * 0.48f); lineTo(w * 0.35f, h * 0.74f); lineTo(w * 0.50f, h * 0.48f); lineTo(w * 0.65f, h * 0.74f); lineTo(w * 0.80f, h * 0.48f)
    }
    drawPath(zig, Color(0xFFFACC15), style = Stroke(w * 0.025f, join = StrokeJoin.Round))
}

private fun DrawScope.drawTambourine() {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)
    drawCircle(Color(0xFFFEF3C7), w * 0.28f, c)
    drawCircle(Color(0xFFB45309), w * 0.30f, c, style = Stroke(w * 0.075f))
    for (deg in 0 until 360 step 45) {
        val rad = deg * PI / 180.0
        drawCircle(Color(0xFFFACC15), w * 0.048f, Offset(c.x + (cos(rad) * w * 0.32f).toFloat(), c.y + (sin(rad) * w * 0.32f).toFloat()))
    }
}

private fun DrawScope.drawXylophone() {
    val w = size.width; val h = size.height
    // Frame rails
    drawLine(Color(0xFF78350F), Offset(w * 0.14f, h * 0.40f), Offset(w * 0.86f, h * 0.46f), w * 0.04f, StrokeCap.Round)
    drawLine(Color(0xFF78350F), Offset(w * 0.14f, h * 0.70f), Offset(w * 0.86f, h * 0.64f), w * 0.04f, StrokeCap.Round)
    val colors = listOf(Color(0xFFEF4444), Color(0xFFF97316), Color(0xFFFACC15), Color(0xFF22C55E), Color(0xFF38BDF8), Color(0xFFA855F7))
    colors.forEachIndexed { i, col ->
        val bx = w * (0.14f + i * 0.12f)
        val top = h * (0.24f + i * 0.032f)
        val bh = h * (0.54f - i * 0.064f)
        drawRoundRect(col, Offset(bx, top), Size(w * 0.095f, bh), CornerRadius(w * 0.025f, w * 0.025f))
        drawCircle(Color.White.copy(alpha = 0.7f), w * 0.016f, Offset(bx + w * 0.0475f, top + h * 0.06f))
    }
}

private fun DrawScope.drawCymbals() {
    val w = size.width; val h = size.height
    // Two tilted golden brass discs
    rotate(-18f, Offset(w * 0.42f, h * 0.44f)) {
        drawOval(Brush.linearGradient(listOf(Color(0xFFFEF08A), Color(0xFFD97706))), Offset(w * 0.14f, h * 0.34f), Size(w * 0.56f, h * 0.20f))
        drawOval(Color(0xFFB45309), Offset(w * 0.34f, h * 0.38f), Size(w * 0.16f, h * 0.10f))
    }
    rotate(18f, Offset(w * 0.58f, h * 0.64f)) {
        drawOval(Brush.linearGradient(listOf(Color(0xFFFDE047), Color(0xFFB45309))), Offset(w * 0.30f, h * 0.54f), Size(w * 0.56f, h * 0.20f))
        drawOval(Color(0xFF92400E), Offset(w * 0.50f, h * 0.58f), Size(w * 0.16f, h * 0.10f))
    }
}

private fun DrawScope.drawMaracas() {
    val w = size.width; val h = size.height
    for (dir in listOf(-1f, 1f)) {
        rotate(dir * 26f, Offset(w * 0.5f, h * 0.55f)) {
            drawRoundRect(Color(0xFFD97706), Offset(w * 0.46f, h * 0.50f), Size(w * 0.08f, h * 0.34f), CornerRadius(w * 0.04f, w * 0.04f))
            val bulbCol = if (dir < 0) Color(0xFFEF4444) else Color(0xFF22C55E)
            drawOval(bulbCol, Offset(w * 0.35f, h * 0.18f), Size(w * 0.30f, h * 0.36f))
            drawLine(Color(0xFFFACC15), Offset(w * 0.36f, h * 0.36f), Offset(w * 0.64f, h * 0.36f), w * 0.04f)
        }
    }
}

private fun DrawScope.drawFlute() {
    val w = size.width; val h = size.height
    rotate(-35f, Offset(w * 0.5f, h * 0.5f)) {
        drawRoundRect(Brush.linearGradient(listOf(Color(0xFFF8FAFC), Color(0xFF94A3B8))), Offset(w * 0.08f, h * 0.44f), Size(w * 0.84f, h * 0.11f), CornerRadius(w * 0.04f, w * 0.04f))
        // Embouchure & silver keys
        drawOval(Color(0xFF1E293B), Offset(w * 0.18f, h * 0.465f), Size(w * 0.07f, h * 0.055f))
        for (i in 0..5) {
            drawCircle(Color(0xFFE2E8F0), w * 0.032f, Offset(w * (0.36f + i * 0.085f), h * 0.495f))
            drawCircle(Color(0xFF475569), w * 0.032f, Offset(w * (0.36f + i * 0.085f), h * 0.495f), style = Stroke(w * 0.012f))
        }
    }
}

private fun DrawScope.drawClarinet() {
    val w = size.width; val h = size.height
    rotate(-38f, Offset(w * 0.5f, h * 0.5f)) {
        drawRoundRect(Color(0xFF1E293B), Offset(w * 0.12f, h * 0.44f), Size(w * 0.72f, h * 0.11f), CornerRadius(w * 0.03f, w * 0.03f))
        // Flared bell
        val bell = Path().apply {
            moveTo(w * 0.78f, h * 0.44f); lineTo(w * 0.90f, h * 0.38f); lineTo(w * 0.90f, h * 0.61f); lineTo(w * 0.78f, h * 0.55f); close()
        }
        drawPath(bell, Color(0xFF0F172A))
        drawLine(Color(0xFFE2E8F0), Offset(w * 0.89f, h * 0.39f), Offset(w * 0.89f, h * 0.60f), w * 0.022f)
        for (i in 0..4) {
            drawCircle(Color(0xFFE2E8F0), w * 0.028f, Offset(w * (0.34f + i * 0.085f), h * 0.495f))
        }
    }
}

private fun DrawScope.drawTrumpet() {
    val w = size.width; val h = size.height
    // Brass tubing loop
    drawRoundRect(Color(0xFFF59E0B), Offset(w * 0.24f, h * 0.46f), Size(w * 0.42f, h * 0.18f), CornerRadius(w * 0.09f, w * 0.09f), style = Stroke(w * 0.048f))
    // Main straight pipe
    drawLine(Color(0xFFFACC15), Offset(w * 0.12f, h * 0.46f), Offset(w * 0.68f, h * 0.46f), w * 0.055f, StrokeCap.Round)
    // 3 piston valves
    for (i in 0..2) {
        val x = w * (0.38f + i * 0.075f)
        drawLine(Color(0xFFD97706), Offset(x, h * 0.32f), Offset(x, h * 0.62f), w * 0.036f, StrokeCap.Round)
        drawCircle(Color(0xFFF8FAFC), w * 0.024f, Offset(x, h * 0.32f))
    }
    // Flared brass bell
    val bell = Path().apply {
        moveTo(w * 0.66f, h * 0.42f); lineTo(w * 0.88f, h * 0.28f); lineTo(w * 0.88f, h * 0.64f); lineTo(w * 0.66f, h * 0.50f); close()
    }
    drawPath(bell, Brush.linearGradient(listOf(Color(0xFFFEF08A), Color(0xFFD97706))))
}

private fun DrawScope.drawTrombone() {
    val w = size.width; val h = size.height
    rotate(-18f, Offset(w * 0.5f, h * 0.5f)) {
        // Long telescoping brass slide
        drawRoundRect(Color(0xFFFACC15), Offset(w * 0.16f, h * 0.46f), Size(w * 0.72f, h * 0.16f), CornerRadius(w * 0.08f, w * 0.08f), style = Stroke(w * 0.045f))
        // Upper bell tube
        drawLine(Color(0xFFF59E0B), Offset(w * 0.14f, h * 0.38f), Offset(w * 0.62f, h * 0.38f), w * 0.05f, StrokeCap.Round)
        val bell = Path().apply {
            moveTo(w * 0.58f, h * 0.35f); lineTo(w * 0.80f, h * 0.22f); lineTo(w * 0.80f, h * 0.52f); lineTo(w * 0.58f, h * 0.41f); close()
        }
        drawPath(bell, Brush.linearGradient(listOf(Color(0xFFFEF08A), Color(0xFFD97706))))
    }
}

private fun DrawScope.drawSaxophone() {
    val w = size.width; val h = size.height
    // Iconic J-shaped curved brass body
    val body = Path().apply {
        moveTo(w * 0.24f, h * 0.18f)
        lineTo(w * 0.38f, h * 0.20f)
        lineTo(w * 0.48f, h * 0.74f)
        cubicTo(w * 0.52f, h * 0.86f, w * 0.72f, h * 0.84f, w * 0.74f, h * 0.64f)
        lineTo(w * 0.76f, h * 0.52f)
    }
    drawPath(body, Color(0xFFF59E0B), style = Stroke(w * 0.10f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(body, Color(0xFFFEF08A), style = Stroke(w * 0.035f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    // Bell opening
    drawOval(Color(0xFFD97706), Offset(w * 0.63f, h * 0.44f), Size(w * 0.24f, h * 0.12f))
    drawOval(Color(0xFF78350F), Offset(w * 0.67f, h * 0.465f), Size(w * 0.16f, h * 0.07f))
    // Black mouthpiece
    drawLine(Color(0xFF1E293B), Offset(w * 0.20f, h * 0.18f), Offset(w * 0.30f, h * 0.18f), w * 0.055f, StrokeCap.Round)
    // Pearl keys
    for (i in 0..3) {
        drawCircle(Color.White, w * 0.025f, Offset(w * (0.41f + i * 0.022f), h * (0.34f + i * 0.10f)))
    }
}

private fun DrawScope.drawAccordion() {
    val w = size.width; val h = size.height
    // Pleated bellows in middle
    drawRect(Color(0xFF334155), Offset(w * 0.34f, h * 0.26f), Size(w * 0.32f, h * 0.48f))
    for (i in 0..3) {
        val x = w * (0.38f + i * 0.08f)
        drawLine(Color(0xFFF8FAFC), Offset(x, h * 0.26f), Offset(x, h * 0.74f), w * 0.022f)
    }
    // Red left & right shells
    drawRoundRect(Color(0xFFDC2626), Offset(w * 0.14f, h * 0.22f), Size(w * 0.22f, h * 0.56f), CornerRadius(w * 0.06f, w * 0.06f))
    drawRoundRect(Color(0xFFDC2626), Offset(w * 0.64f, h * 0.22f), Size(w * 0.22f, h * 0.56f), CornerRadius(w * 0.06f, w * 0.06f))
    // Piano keys on right, bass buttons on left
    for (i in 0..4) {
        drawRect(Color.White, Offset(w * 0.76f, h * (0.28f + i * 0.09f)), Size(w * 0.08f, h * 0.065f))
        drawCircle(Color.White, w * 0.022f, Offset(w * 0.22f, h * (0.32f + i * 0.09f)))
    }
}

private fun DrawScope.drawHarmonica() {
    val w = size.width; val h = size.height
    rotate(-12f, Offset(w * 0.5f, h * 0.5f)) {
        // Metallic silver cover plate
        drawRoundRect(Brush.linearGradient(listOf(Color(0xFFF8FAFC), Color(0xFF94A3B8))), Offset(w * 0.10f, h * 0.34f), Size(w * 0.80f, h * 0.32f), CornerRadius(w * 0.07f, w * 0.07f))
        // Blue center stripe
        drawRect(Color(0xFF2563EB), Offset(w * 0.14f, h * 0.44f), Size(w * 0.72f, h * 0.12f))
        // Blow holes along bottom edge
        for (i in 0..7) {
            drawRoundRect(Color(0xFF0F172A), Offset(w * (0.16f + i * 0.09f), h * 0.58f), Size(w * 0.055f, h * 0.065f), CornerRadius(w * 0.01f, w * 0.01f))
        }
    }
}
