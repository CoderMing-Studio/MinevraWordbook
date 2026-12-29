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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 24 unique, vibrant, multi-layered filled vector horizontal banners drawn with Compose Canvas
 * for every category in the Learn catalog.
 */
@Composable
fun CourseCoverIllustration(
    illustrationKey: String,
    height: Dp = 148.dp,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        when (illustrationKey) {
            "food_drink" -> drawFoodDrinkCover()
            "emotions_moods", "prism_waves" -> drawPrismWavesCover()
            "personality_character" -> drawPersonalityCover()
            "people_relationships" -> drawPeopleCover()
            "home_living" -> drawHomeLivingCover()
            "clothes_shopping" -> drawClothesCover()
            "health_body" -> drawHealthBodyCover()
            "animals_wildlife" -> drawAnimalsCover()
            "nature_weather" -> drawNatureWeatherCover()
            "city_travel", "sunrise_city" -> drawSunriseCityCover()
            "colors_shapes" -> drawColorsShapesCover()
            "actions_senses" -> drawActionsSensesCover()
            "education_academia" -> drawEducationCover()
            "work_career" -> drawWorkCareerCover()
            "money_economics" -> drawMoneyCover()
            "tech_digital" -> drawTechDigitalCover()
            "science_space" -> drawScienceSpaceCover()
            "sports_hobbies" -> drawSportsCover()
            "arts_media" -> drawArtsMediaCover()
            "society_law" -> drawSocietyLawCover()
            "thinking_philosophy" -> drawThinkingCover()
            "everyday_basics" -> drawEverydayBasicsCover()
            "grammar_connectors" -> drawGrammarCover()
            "phrases_expressions" -> drawPhrasesCover()
            else -> drawSunriseCityCover()
        }
    }
}

/* ==================== 1. FOOD & DRINK ==================== */
private fun DrawScope.drawFoodDrinkCover() {
    val w = size.width
    val h = size.height
    drawRect(
        brush = Brush.linearGradient(
            listOf(Color(0xFFFF7A59), Color(0xFFFFA94D), Color(0xFFFFD43B)),
            start = Offset(0f, 0f), end = Offset(w, h)
        )
    )
    // Soft warm sunlight circles
    drawCircle(Color(0x33FFFFFF), radius = h * 0.65f, center = Offset(w * 0.18f, h * 0.2f))
    drawCircle(Color(0x28FFF3BF), radius = h * 0.50f, center = Offset(w * 0.85f, h * 0.25f))

    // Wooden kitchen table surface
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF9C5221), Color(0xFF6B3410)), startY = h * 0.72f, endY = h),
        topLeft = Offset(0f, h * 0.72f),
        size = Size(w, h * 0.28f)
    )

    // Ceramic fruit bowl (left-center)
    val bowlPath = Path().apply {
        moveTo(w * 0.12f, h * 0.56f)
        lineTo(w * 0.46f, h * 0.56f)
        cubicTo(w * 0.44f, h * 0.82f, w * 0.14f, h * 0.82f, w * 0.12f, h * 0.56f)
        close()
    }
    // Fruits peeking out of bowl
    // Red apple
    drawCircle(Color(0xFFE03131), radius = h * 0.15f, center = Offset(w * 0.22f, h * 0.50f))
    drawCircle(Color(0x66FFFFFF), radius = h * 0.045f, center = Offset(w * 0.20f, h * 0.45f))
    // Golden orange
    drawCircle(Color(0xFFFF922B), radius = h * 0.14f, center = Offset(w * 0.34f, h * 0.48f))
    drawCircle(Color(0x55FFF9DB), radius = h * 0.04f, center = Offset(w * 0.32f, h * 0.44f))
    // Green pear / lime
    drawCircle(Color(0xFF51CF66), radius = h * 0.12f, center = Offset(w * 0.28f, h * 0.40f))
    // Leaf
    val leaf = Path().apply {
        moveTo(w * 0.28f, h * 0.28f)
        quadraticTo(w * 0.34f, h * 0.18f, w * 0.37f, h * 0.28f)
        quadraticTo(w * 0.33f, h * 0.33f, w * 0.28f, h * 0.28f)
        close()
    }
    drawPath(leaf, Color(0xFF2B8A3E))
    drawPath(bowlPath, Color(0xFFFFF8F0))
    drawLine(Color(0xFFE9D8C4), Offset(w * 0.14f, h * 0.62f), Offset(w * 0.44f, h * 0.62f), strokeWidth = 5f, cap = StrokeCap.Round)

    // Steaming coffee / tea mug on the right
    val mugX = w * 0.62f
    val mugY = h * 0.42f
    val mugW = w * 0.18f
    val mugH = h * 0.34f
    // Handle
    drawArc(
        color = Color(0xFF2B59C3),
        startAngle = -75f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(mugX + mugW - 10f, mugY + mugH * 0.18f),
        size = Size(mugW * 0.44f, mugH * 0.62f),
        style = Stroke(width = 9f, cap = StrokeCap.Round)
    )
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF4C7CF3), Color(0xFF2B59C3)), startY = mugY, endY = mugY + mugH),
        topLeft = Offset(mugX, mugY),
        size = Size(mugW, mugH),
        cornerRadius = CornerRadius(14f, 14f)
    )
    // Steam wisps
    for (i in 0..2) {
        val sx = mugX + mugW * (0.26f + i * 0.24f)
        val steam = Path().apply {
            moveTo(sx, mugY - 8f)
            cubicTo(sx - 8f, mugY - 22f, sx + 8f, mugY - 34f, sx, mugY - 46f)
        }
        drawPath(steam, Color(0xAAFFFFFF), style = Stroke(width = 4f, cap = StrokeCap.Round))
    }
    // Croissant silhouette bottom-right
    drawOval(Color(0xFFD97706), Offset(w * 0.80f, h * 0.66f), Size(w * 0.15f, h * 0.14f))
    drawOval(Color(0xFFF59E0B), Offset(w * 0.82f, h * 0.63f), Size(w * 0.11f, h * 0.12f))
}

/* ==================== 2. EMOTIONS & MOODS ==================== */
private fun DrawScope.drawPrismWavesCover() {
    val w = size.width
    val h = size.height
    drawRect(
        brush = Brush.linearGradient(
            listOf(Color(0xFF1E1B4B), Color(0xFF6D28D9), Color(0xFFEC4899), Color(0xFFF97316), Color(0xFFFACC15)),
            start = Offset(0f, 0f), end = Offset(w, h)
        )
    )
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0x88FDE047), Color(0x00FDE047)), Offset(w * 0.82f, h * 0.26f), h * 0.52f),
        radius = h * 0.52f, center = Offset(w * 0.82f, h * 0.26f)
    )
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0x7738BDF8), Color(0x0038BDF8)), Offset(w * 0.18f, h * 0.30f), h * 0.48f),
        radius = h * 0.48f, center = Offset(w * 0.18f, h * 0.30f)
    )
    val wave1 = Path().apply {
        moveTo(0f, h); lineTo(0f, h * 0.56f)
        cubicTo(w * 0.25f, h * 0.36f, w * 0.50f, h * 0.72f, w * 0.75f, h * 0.48f)
        cubicTo(w * 0.88f, h * 0.38f, w * 0.95f, h * 0.44f, w, h * 0.40f)
        lineTo(w, h); close()
    }
    drawPath(wave1, Brush.horizontalGradient(listOf(Color(0xCC4C1D95), Color(0xCCDB2777), Color(0xCCEA580C))))
    val wave2 = Path().apply {
        moveTo(0f, h); lineTo(0f, h * 0.72f)
        cubicTo(w * 0.28f, h * 0.86f, w * 0.52f, h * 0.52f, w * 0.80f, h * 0.70f)
        cubicTo(w * 0.90f, h * 0.76f, w * 0.96f, h * 0.68f, w, h * 0.64f)
        lineTo(w, h); close()
    }
    drawPath(wave2, Brush.horizontalGradient(listOf(Color(0xDD1E1B4B), Color(0xDD7C3AED), Color(0xDDF43F5E))))
    val cx = w * 0.52f; val cy = h * 0.46f; val r = h * 0.24f
    val leftF = Path().apply { moveTo(cx, cy - r); lineTo(cx - r * 0.78f, cy); lineTo(cx, cy + r); close() }
    val rightF = Path().apply { moveTo(cx, cy - r); lineTo(cx + r * 0.78f, cy); lineTo(cx, cy + r); close() }
    drawPath(leftF, Color(0xE6FFFFFF))
    drawPath(rightF, Color(0xCCFDE68A))
    drawSparkles(listOf(0.26f to 0.26f, 0.35f to 0.18f, 0.70f to 0.22f, 0.78f to 0.44f, 0.16f to 0.52f))
}

/* ==================== 3. PERSONALITY & CHARACTER ==================== */
private fun DrawScope.drawPersonalityCover() {
    val w = size.width; val h = size.height
    drawRect(Brush.linearGradient(listOf(Color(0xFF1A103D), Color(0xFF4C1D95), Color(0xFF9333EA), Color(0xFFE879F9))))
    drawCircle(Brush.radialGradient(listOf(Color(0x66FDE047), Color(0x00FDE047)), Offset(w * 0.5f, h * 0.5f), h * 0.7f), h * 0.7f, Offset(w * 0.5f, h * 0.5f))
    // 3 faceted character crystals
    drawDiamondGem(Offset(w * 0.28f, h * 0.55f), h * 0.24f, Color(0xFF38BDF8), Color(0xFF0284C7))
    drawDiamondGem(Offset(w * 0.52f, h * 0.46f), h * 0.32f, Color(0xFFFDE047), Color(0xFFF59E0B))
    drawDiamondGem(Offset(w * 0.75f, h * 0.58f), h * 0.22f, Color(0xFFF472B6), Color(0xFFDB2777))
    drawSparkles(listOf(0.18f to 0.26f, 0.40f to 0.20f, 0.65f to 0.22f, 0.85f to 0.30f))
}

/* ==================== 4. PEOPLE & RELATIONSHIPS ==================== */
private fun DrawScope.drawPeopleCover() {
    val w = size.width; val h = size.height
    drawRect(Brush.linearGradient(listOf(Color(0xFFF43F5E), Color(0xFFFB7185), Color(0xFFFDBA74))))
    // Warm overlapping hearts / friendship circles
    drawCircle(Color(0x44FFFFFF), h * 0.48f, Offset(w * 0.28f, h * 0.50f))
    drawCircle(Color(0x44FEF08A), h * 0.48f, Offset(w * 0.72f, h * 0.50f))
    // Stylized people silhouettes
    val people = listOf(Triple(0.32f, 0.44f, Color(0xFF881337)), Triple(0.50f, 0.38f, Color(0xFFFFF1F2)), Triple(0.68f, 0.44f, Color(0xFF9F1239)))
    people.forEach { (xf, yf, col) ->
        drawCircle(col, h * 0.13f, Offset(w * xf, h * yf))
        drawOval(col, Offset(w * xf - h * 0.22f, h * (yf + 0.17f)), Size(h * 0.44f, h * 0.44f))
    }
    drawSparkles(listOf(0.20f to 0.24f, 0.50f to 0.14f, 0.80f to 0.24f))
}

/* ==================== 5. HOME & LIVING ==================== */
private fun DrawScope.drawHomeLivingCover() {
    val w = size.width; val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF1E3A5F), Color(0xFF3B6998), Color(0xFFF4A261))))
    // Cozy hills
    drawOval(Color(0xFF2A5C45), Offset(-w * 0.1f, h * 0.68f), Size(w * 0.7f, h * 0.55f))
    drawOval(Color(0xFF1F4736), Offset(w * 0.45f, h * 0.70f), Size(w * 0.7f, h * 0.55f))
    // House body
    val hx = w * 0.34f; val hy = h * 0.42f; val hw = w * 0.32f; val hh = h * 0.42f
    drawRoundRect(Color(0xFFFFF3E0), Offset(hx, hy), Size(hw, hh), CornerRadius(8f, 8f))
    // Roof
    val roof = Path().apply {
        moveTo(hx - 18f, hy + 4f)
        lineTo(hx + hw / 2f, h * 0.16f)
        lineTo(hx + hw + 18f, hy + 4f)
        close()
    }
    drawPath(roof, Color(0xFFD9534F))
    // Warm glowing door & windows
    drawRoundRect(Color(0xFF8D5524), Offset(hx + hw * 0.42f, hy + hh * 0.46f), Size(hw * 0.18f, hh * 0.54f), CornerRadius(6f, 6f))
    drawRoundRect(Color(0xFFFFD166), Offset(hx + hw * 0.12f, hy + hh * 0.22f), Size(hw * 0.20f, hh * 0.28f), CornerRadius(5f, 5f))
    drawRoundRect(Color(0xFFFFD166), Offset(hx + hw * 0.68f, hy + hh * 0.22f), Size(hw * 0.20f, hh * 0.28f), CornerRadius(5f, 5f))
    // Moon
    drawCircle(Color(0xFFFFF3BF), h * 0.11f, Offset(w * 0.80f, h * 0.24f))
}

/* ==================== 6. CLOTHES & SHOPPING ==================== */
private fun DrawScope.drawClothesCover() {
    val w = size.width; val h = size.height
    drawRect(Brush.linearGradient(listOf(Color(0xFFBE185D), Color(0xFFEC4899), Color(0xFFF9A8D4))))
    // Boutique striped awning at top
    val stripeCount = 8
    val sw = w / stripeCount
    for (i in 0 until stripeCount) {
        val col = if (i % 2 == 0) Color(0xFFFFF1F2) else Color(0xFF9D174D)
        drawRoundRect(col, Offset(i * sw, -10f), Size(sw + 1f, h * 0.28f), CornerRadius(14f, 14f))
    }
    // Two colorful shopping bags
    drawShoppingBag(Offset(w * 0.28f, h * 0.46f), Size(w * 0.18f, h * 0.44f), Color(0xFFFDE047), Color(0xFFF59E0B))
    drawShoppingBag(Offset(w * 0.52f, h * 0.40f), Size(w * 0.20f, h * 0.50f), Color(0xFF38BDF8), Color(0xFF0284C7))
    drawSparkles(listOf(0.16f to 0.45f, 0.82f to 0.42f, 0.48f to 0.34f))
}

/* ==================== 7. HEALTH & BODY ==================== */
private fun DrawScope.drawHealthBodyCover() {
    val w = size.width; val h = size.height
    drawRect(Brush.linearGradient(listOf(Color(0xFF065F46), Color(0xFF10B981), Color(0xFF6EE7B7))))
    // Fresh botanical circles
    drawCircle(Color(0x33FFFFFF), h * 0.45f, Offset(w * 0.20f, h * 0.72f))
    drawCircle(Color(0x28A7F3D0), h * 0.52f, Offset(w * 0.82f, h * 0.32f))
    // Glowing heartbeat pulse line
    val pulse = Path().apply {
        moveTo(0f, h * 0.56f)
        lineTo(w * 0.28f, h * 0.56f)
        lineTo(w * 0.36f, h * 0.30f)
        lineTo(w * 0.44f, h * 0.76f)
        lineTo(w * 0.52f, h * 0.22f)
        lineTo(w * 0.60f, h * 0.64f)
        lineTo(w * 0.68f, h * 0.56f)
        lineTo(w, h * 0.56f)
    }
    drawPath(pulse, Color(0x55FFFFFF), style = Stroke(width = 16f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(pulse, Color.White, style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    // Plus badge
    drawCircle(Color(0xFFFF6B6B), h * 0.16f, Offset(w * 0.80f, h * 0.52f))
    drawLine(Color.White, Offset(w * 0.80f, h * 0.43f), Offset(w * 0.80f, h * 0.61f), strokeWidth = 7f, cap = StrokeCap.Round)
    drawLine(Color.White, Offset(w * 0.80f - h * 0.09f, h * 0.52f), Offset(w * 0.80f + h * 0.09f, h * 0.52f), strokeWidth = 7f, cap = StrokeCap.Round)
}

/* ==================== 8. ANIMALS & WILDLIFE ==================== */
private fun DrawScope.drawAnimalsCover() {
    val w = size.width; val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFFEA580C), Color(0xFFF97316), Color(0xFFFDE047))))
    // Huge golden savanna sun
    drawCircle(Color(0xFFFFFBEB), h * 0.28f, Offset(w * 0.68f, h * 0.42f))
    // Rolling savanna hills
    val hill1 = Path().apply {
        moveTo(0f, h); lineTo(0f, h * 0.66f)
        cubicTo(w * 0.3f, h * 0.50f, w * 0.65f, h * 0.72f, w, h * 0.58f)
        lineTo(w, h); close()
    }
    drawPath(hill1, Color(0xFF9A3412))
    val hill2 = Path().apply {
        moveTo(0f, h); lineTo(0f, h * 0.78f)
        cubicTo(w * 0.35f, h * 0.68f, w * 0.70f, h * 0.84f, w, h * 0.74f)
        lineTo(w, h); close()
    }
    drawPath(hill2, Color(0xFF431407))
    // Iconic acacia tree silhouette
    val tx = w * 0.26f
    drawLine(Color(0xFF431407), Offset(tx, h * 0.78f), Offset(tx, h * 0.34f), strokeWidth = 10f, cap = StrokeCap.Round)
    drawLine(Color(0xFF431407), Offset(tx, h * 0.52f), Offset(tx - w * 0.08f, h * 0.36f), strokeWidth = 6f, cap = StrokeCap.Round)
    drawLine(Color(0xFF431407), Offset(tx, h * 0.48f), Offset(tx + w * 0.09f, h * 0.34f), strokeWidth = 6f, cap = StrokeCap.Round)
    drawOval(Color(0xFF431407), Offset(tx - w * 0.16f, h * 0.24f), Size(w * 0.32f, h * 0.15f))
    // Flying birds
    drawBirds(listOf(Offset(w * 0.54f, h * 0.26f) to 10f, Offset(w * 0.60f, h * 0.20f) to 8f, Offset(w * 0.78f, h * 0.28f) to 9f), Color(0xFF7C2D12))
}

/* ==================== 9. NATURE, WEATHER & ENVIRONMENT ==================== */
private fun DrawScope.drawNatureWeatherCover() {
    val w = size.width; val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF0284C7), Color(0xFF38BDF8), Color(0xFFBAE6FD))))
    drawCircle(Color(0xFFFDE047), h * 0.18f, Offset(w * 0.80f, h * 0.26f))
    drawCloud(Offset(w * 0.24f, h * 0.26f), h * 0.0085f, Color(0xEEFFFFFF))
    drawCloud(Offset(w * 0.56f, h * 0.20f), h * 0.0065f, Color(0xCCFFFFFF))
    // Snow-capped mountains
    val m1 = Path().apply { moveTo(w * 0.05f, h); lineTo(w * 0.32f, h * 0.34f); lineTo(w * 0.60f, h); close() }
    val m2 = Path().apply { moveTo(w * 0.42f, h); lineTo(w * 0.72f, h * 0.40f); lineTo(w * 1.02f, h); close() }
    drawPath(m1, Color(0xFF15803D))
    drawPath(m2, Color(0xFF166534))
    // Pine trees foreground
    listOf(0.14f to 0.32f, 0.22f to 0.26f, 0.84f to 0.30f).forEach { (xf, sz) ->
        val px = w * xf
        val tree = Path().apply {
            moveTo(px, h * (1f - sz))
            lineTo(px - h * sz * 0.42f, h)
            lineTo(px + h * sz * 0.42f, h)
            close()
        }
        drawPath(tree, Color(0xFF064E3B))
    }
}

/* ==================== 10. CITY, TRAVEL & TRANSPORT ==================== */
private fun DrawScope.drawSunriseCityCover() {
    val w = size.width; val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF2B2D6E), Color(0xFF5B4BDB), Color(0xFFB36AE2), Color(0xFFFF9A76), Color(0xFFFFD384))))
    val sunCenter = Offset(w * 0.72f, h * 0.42f)
    drawCircle(Brush.radialGradient(listOf(Color(0x66FFEAA7), Color(0x00FFEAA7)), sunCenter, h * 0.72f), h * 0.72f, sunCenter)
    drawCircle(Color(0xFFFFF3C4), h * 0.21f, sunCenter)
    drawCloud(Offset(w * 0.18f, h * 0.24f), h * 0.0085f, Color(0x55FFF1E6))
    val backHill = Path().apply {
        moveTo(0f, h); lineTo(0f, h * 0.64f)
        cubicTo(w * 0.16f, h * 0.40f, w * 0.30f, h * 0.56f, w * 0.48f, h * 0.48f)
        cubicTo(w * 0.64f, h * 0.41f, w * 0.80f, h * 0.60f, w, h * 0.50f)
        lineTo(w, h); close()
    }
    drawPath(backHill, Brush.verticalGradient(listOf(Color(0xFF6B4C9A), Color(0xFF3E2C6C)), h * 0.40f, h))
    val buildings = listOf(
        Triple(0.05f, 0.09f, 0.34f), Triple(0.15f, 0.07f, 0.44f), Triple(0.24f, 0.10f, 0.30f),
        Triple(0.36f, 0.08f, 0.38f), Triple(0.58f, 0.08f, 0.36f), Triple(0.68f, 0.11f, 0.46f), Triple(0.81f, 0.09f, 0.33f)
    )
    buildings.forEachIndexed { idx, (xf, wf, hf) ->
        val bx = w * xf; val bw = w * wf; val bh = h * hf; val by = h - bh
        drawRoundRect(if (idx % 2 == 0) Color(0xFF1A1740) else Color(0xFF252059), Offset(bx, by), Size(bw, bh + 8f), CornerRadius(8f, 8f))
        val rows = (bh / (h * 0.10f)).toInt().coerceIn(2, 4)
        for (r in 0 until rows) {
            for (col in 0..1) {
                if ((idx + r + col) % 3 == 0) continue
                drawRoundRect(Color(0xFFFFE082), Offset(bx + bw * (0.22f + col * 0.36f), by + h * 0.06f + r * h * 0.08f), Size(bw * 0.22f, h * 0.035f), CornerRadius(3f, 3f))
            }
        }
    }
    drawBirds(listOf(Offset(w * 0.56f, h * 0.30f) to 10f, Offset(w * 0.61f, h * 0.25f) to 8f), Color(0xCC2B2D6E))
}

/* ==================== 11. COLORS, SHAPES, TIME & MATERIALS ==================== */
private fun DrawScope.drawColorsShapesCover() {
    val w = size.width; val h = size.height
    drawRect(Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFF1E293B))))
    // Bold Bauhaus overlapping geometric shapes
    drawCircle(Color(0xFFEF4444), h * 0.32f, Offset(w * 0.22f, h * 0.54f))
    drawRoundRect(Color(0xFF3B82F6), Offset(w * 0.34f, h * 0.18f), Size(h * 0.56f, h * 0.56f), CornerRadius(18f, 18f))
    val tri = Path().apply {
        moveTo(w * 0.68f, h * 0.16f)
        lineTo(w * 0.52f, h * 0.84f)
        lineTo(w * 0.86f, h * 0.84f)
        close()
    }
    drawPath(tri, Color(0xFFFACC15))
    drawCircle(Color(0xCC10B981), h * 0.22f, Offset(w * 0.82f, h * 0.38f))
    drawCircle(Color(0xCCEC4899), h * 0.16f, Offset(w * 0.42f, h * 0.72f))
}

/* ==================== 12. ACTIONS, MOVEMENT & SENSES ==================== */
private fun DrawScope.drawActionsSensesCover() {
    val w = size.width; val h = size.height
    drawRect(Brush.linearGradient(listOf(Color(0xFF0E7490), Color(0xFF06B6D4), Color(0xFF22D3EE))))
    // Sweeping motion ribbons
    for (i in 0..3) {
        val y = h * (0.24f + i * 0.18f)
        val ribbon = Path().apply {
            moveTo(0f, y)
            cubicTo(w * 0.33f, y - h * 0.18f, w * 0.66f, y + h * 0.18f, w, y - h * 0.08f)
        }
        drawPath(ribbon, Color.White.copy(alpha = 0.25f + i * 0.16f), style = Stroke(width = (16 - i * 2).toFloat(), cap = StrokeCap.Round))
    }
    // Dynamic arrow circle
    drawCircle(Color(0xFFFDE047), h * 0.22f, Offset(w * 0.72f, h * 0.50f))
    val arrow = Path().apply {
        moveTo(w * 0.68f, h * 0.42f); lineTo(w * 0.78f, h * 0.50f); lineTo(w * 0.68f, h * 0.58f); close()
    }
    drawPath(arrow, Color(0xFF0E7490))
}

/* ==================== 13. EDUCATION & ACADEMIA ==================== */
private fun DrawScope.drawEducationCover() {
    val w = size.width; val h = size.height
    drawRect(Brush.linearGradient(listOf(Color(0xFF1E3A8A), Color(0xFF2563EB), Color(0xFF60A5FA))))
    drawCircle(Color(0x28FFFFFF), h * 0.6f, Offset(w * 0.80f, h * 0.3f))
    // Stacked colorful books
    drawRoundRect(Color(0xFFEF4444), Offset(w * 0.16f, h * 0.66f), Size(w * 0.38f, h * 0.16f), CornerRadius(8f, 8f))
    drawRoundRect(Color(0xFFF59E0B), Offset(w * 0.20f, h * 0.50f), Size(w * 0.34f, h * 0.15f), CornerRadius(8f, 8f))
    drawRoundRect(Color(0xFF10B981), Offset(w * 0.18f, h * 0.35f), Size(w * 0.36f, h * 0.14f), CornerRadius(8f, 8f))
    // Graduation cap on right
    val capX = w * 0.72f; val capY = h * 0.46f
    val board = Path().apply {
        moveTo(capX, capY - h * 0.16f); lineTo(capX + w * 0.16f, capY); lineTo(capX, capY + h * 0.14f); lineTo(capX - w * 0.16f, capY); close()
    }
    drawPath(board, Color(0xFF0F172A))
    drawLine(Color(0xFFFDE047), Offset(capX + w * 0.12f, capY + 4f), Offset(capX + w * 0.12f, capY + h * 0.26f), strokeWidth = 5f, cap = StrokeCap.Round)
    drawCircle(Color(0xFFFDE047), 7f, Offset(capX + w * 0.12f, capY + h * 0.28f))
}

/* ==================== 14. WORK, CAREER & BUSINESS ==================== */
private fun DrawScope.drawWorkCareerCover() {
    val w = size.width; val h = size.height
    drawRect(Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFF334155), Color(0xFF475569))))
    // Rising bar pillars
    val bars = listOf(0.24f to Color(0xFF38BDF8), 0.38f to Color(0xFF60A5FA), 0.52f to Color(0xFF818CF8), 0.68f to Color(0xFFA78BFA), 0.84f to Color(0xFFFBBF24))
    bars.forEachIndexed { idx, (hf, col) ->
        val bx = w * (0.12f + idx * 0.16f)
        drawRoundRect(col, Offset(bx, h * (1f - hf)), Size(w * 0.11f, h * hf + 8f), CornerRadius(10f, 10f))
    }
}

/* ==================== 15. MONEY & ECONOMICS ==================== */
private fun DrawScope.drawMoneyCover() {
    val w = size.width; val h = size.height
    drawRect(Brush.linearGradient(listOf(Color(0xFF064E3B), Color(0xFF059669), Color(0xFF34D399))))
    // Gleaming stacked coins
    for (i in 0..3) {
        drawOval(Color(0xFFD97706), Offset(w * 0.18f, h * (0.68f - i * 0.10f)), Size(w * 0.22f, h * 0.16f))
        drawOval(Color(0xFFFACC15), Offset(w * 0.18f, h * (0.65f - i * 0.10f)), Size(w * 0.22f, h * 0.15f))
    }
    // Upward trend line
    val trend = Path().apply {
        moveTo(w * 0.48f, h * 0.74f); lineTo(w * 0.62f, h * 0.56f); lineTo(w * 0.72f, h * 0.62f); lineTo(w * 0.88f, h * 0.26f)
    }
    drawPath(trend, Color(0xFFFEF08A), style = Stroke(width = 8f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawCircle(Color.White, 9f, Offset(w * 0.88f, h * 0.26f))
}

/* ==================== 16. TECHNOLOGY & DIGITAL WORLD ==================== */
private fun DrawScope.drawTechDigitalCover() {
    val w = size.width; val h = size.height
    drawRect(Brush.linearGradient(listOf(Color(0xFF090D2E), Color(0xFF1E1B4B), Color(0xFF312E81))))
    // Glowing circuit lines & nodes
    val traces = listOf(
        listOf(Offset(0f, h * 0.30f), Offset(w * 0.25f, h * 0.30f), Offset(w * 0.35f, h * 0.50f), Offset(w * 0.62f, h * 0.50f)),
        listOf(Offset(0f, h * 0.70f), Offset(w * 0.30f, h * 0.70f), Offset(w * 0.45f, h * 0.35f), Offset(w * 0.82f, h * 0.35f)),
        listOf(Offset(w * 0.52f, h * 0.74f), Offset(w * 0.72f, h * 0.74f), Offset(w * 0.84f, h * 0.55f), Offset(w, h * 0.55f))
    )
    traces.forEachIndexed { idx, pts ->
        val p = Path().apply { moveTo(pts[0].x, pts[0].y); pts.drop(1).forEach { lineTo(it.x, it.y) } }
        val col = if (idx % 2 == 0) Color(0xFF38BDF8) else Color(0xFFA78BFA)
        drawPath(p, col.copy(alpha = 0.8f), style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawCircle(col, 9f, pts.last())
        drawCircle(Color.White, 4f, pts.last())
    }
    // Glowing chip center
    drawRoundRect(Color(0xFF38BDF8).copy(alpha = 0.25f), Offset(w * 0.42f, h * 0.34f), Size(w * 0.16f, h * 0.34f), CornerRadius(12f, 12f))
    drawRoundRect(Color(0xFF38BDF8), Offset(w * 0.42f, h * 0.34f), Size(w * 0.16f, h * 0.34f), CornerRadius(12f, 12f), style = Stroke(3f))
}

/* ==================== 17. SCIENCE & SPACE ==================== */
private fun DrawScope.drawScienceSpaceCover() {
    val w = size.width; val h = size.height
    drawRect(Brush.linearGradient(listOf(Color(0xFF030712), Color(0xFF1E1B4B), Color(0xFF4C1D95))))
    drawSparkles(listOf(0.12f to 0.22f, 0.28f to 0.68f, 0.42f to 0.18f, 0.78f to 0.24f, 0.88f to 0.72f, 0.62f to 0.82f))
    // Ringed planet
    val pc = Offset(w * 0.52f, h * 0.50f)
    drawCircle(Brush.radialGradient(listOf(Color(0xFF38BDF8), Color(0xFF1D4ED8)), pc - Offset(14f, 14f), h * 0.32f), h * 0.27f, pc)
    drawOval(Color(0xCCFDE047), Offset(pc.x - h * 0.52f, pc.y - h * 0.10f), Size(h * 1.04f, h * 0.20f), style = Stroke(width = 7f))
    // Little moon
    drawCircle(Color(0xFFF472B6), h * 0.09f, Offset(w * 0.22f, h * 0.36f))
}

/* ==================== 18. SPORTS & HOBBIES ==================== */
private fun DrawScope.drawSportsCover() {
    val w = size.width; val h = size.height
    drawRect(Brush.linearGradient(listOf(Color(0xFF15803D), Color(0xFF22C55E), Color(0xFF86EFAC))))
    // Running track arcs
    for (i in 0..2) {
        drawArc(Color.White.copy(alpha = 0.35f), 180f, 180f, false, Offset(w * 0.08f - i * 16f, h * 0.36f + i * 12f), Size(w * 0.84f + i * 32f, h * 1.1f), style = Stroke(6f))
    }
    // Stylized basketball/sport orb
    val bc = Offset(w * 0.50f, h * 0.48f)
    drawCircle(Color(0xFFF97316), h * 0.26f, bc)
    drawCircle(Color(0xFF9A3412), h * 0.26f, bc, style = Stroke(4f))
    drawLine(Color(0xFF9A3412), Offset(bc.x - h * 0.26f, bc.y), Offset(bc.x + h * 0.26f, bc.y), strokeWidth = 4f)
    drawLine(Color(0xFF9A3412), Offset(bc.x, bc.y - h * 0.26f), Offset(bc.x, bc.y + h * 0.26f), strokeWidth = 4f)
}

/* ==================== 19. ARTS, MEDIA & ENTERTAINMENT ==================== */
private fun DrawScope.drawArtsMediaCover() {
    val w = size.width; val h = size.height
    drawRect(Brush.linearGradient(listOf(Color(0xFF3B0764), Color(0xFF7E22CE), Color(0xFFEC4899))))
    // Spotlight cones
    val beam1 = Path().apply { moveTo(w * 0.20f, 0f); lineTo(w * 0.02f, h); lineTo(w * 0.42f, h); close() }
    val beam2 = Path().apply { moveTo(w * 0.80f, 0f); lineTo(w * 0.58f, h); lineTo(w * 0.98f, h); close() }
    drawPath(beam1, Color(0x28FDE047))
    drawPath(beam2, Color(0x2838BDF8))
    // Colorful artist palette blobs
    drawCircle(Color(0xFFFDE047), h * 0.16f, Offset(w * 0.34f, h * 0.56f))
    drawCircle(Color(0xFF38BDF8), h * 0.19f, Offset(w * 0.52f, h * 0.48f))
    drawCircle(Color(0xFFFB7185), h * 0.15f, Offset(w * 0.68f, h * 0.58f))
    drawSparkles(listOf(0.50f to 0.22f, 0.26f to 0.30f, 0.76f to 0.28f))
}

/* ==================== 20. SOCIETY, LAW & POLITICS ==================== */
private fun DrawScope.drawSocietyLawCover() {
    val w = size.width; val h = size.height
    drawRect(Brush.linearGradient(listOf(Color(0xFF1E293B), Color(0xFF334155), Color(0xFFD97706))))
    // Classical courthouse pediment & columns
    val ped = Path().apply { moveTo(w * 0.18f, h * 0.42f); lineTo(w * 0.50f, h * 0.16f); lineTo(w * 0.82f, h * 0.42f); close() }
    drawPath(ped, Color(0xFFFEF3C7))
    for (i in 0..3) {
        val cx = w * (0.26f + i * 0.15f)
        drawRoundRect(Color(0xFFFDE68A), Offset(cx, h * 0.44f), Size(w * 0.06f, h * 0.44f), CornerRadius(4f, 4f))
    }
    drawRect(Color(0xFFD97706), Offset(w * 0.14f, h * 0.86f), Size(w * 0.72f, h * 0.14f))
}

/* ==================== 21. THINKING, DEBATE & PHILOSOPHY ==================== */
private fun DrawScope.drawThinkingCover() {
    val w = size.width; val h = size.height
    drawRect(Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFF312E81), Color(0xFF6366F1))))
    // Glowing lightbulb idea orb
    val bc = Offset(w * 0.50f, h * 0.44f)
    drawCircle(Brush.radialGradient(listOf(Color(0x99FDE047), Color(0x00FDE047)), bc, h * 0.56f), h * 0.56f, bc)
    drawCircle(Color(0xFFFEF08A), h * 0.22f, bc)
    drawRoundRect(Color(0xFF94A3B8), Offset(bc.x - h * 0.10f, bc.y + h * 0.20f), Size(h * 0.20f, h * 0.12f), CornerRadius(6f, 6f))
    // Constellation nodes
    drawSparkles(listOf(0.18f to 0.30f, 0.26f to 0.66f, 0.76f to 0.28f, 0.84f to 0.64f))
}

/* ==================== 22. EVERYDAY LANGUAGE BASICS ==================== */
private fun DrawScope.drawEverydayBasicsCover() {
    val w = size.width; val h = size.height
    drawRect(Brush.linearGradient(listOf(Color(0xFF0EA5E9), Color(0xFF38BDF8), Color(0xFF7DD3FC))))
    // Two friendly chat bubbles
    drawRoundRect(Color.White, Offset(w * 0.14f, h * 0.22f), Size(w * 0.42f, h * 0.36f), CornerRadius(24f, 24f))
    drawRoundRect(Color(0xFFFDE047), Offset(w * 0.44f, h * 0.48f), Size(w * 0.42f, h * 0.36f), CornerRadius(24f, 24f))
    // Dots inside bubbles
    for (i in 0..2) {
        drawCircle(Color(0xFF0EA5E9), 6f, Offset(w * (0.27f + i * 0.08f), h * 0.40f))
        drawCircle(Color(0xFF92400E), 6f, Offset(w * (0.57f + i * 0.08f), h * 0.66f))
    }
}

/* ==================== 23. GRAMMAR WORDS & CONNECTORS ==================== */
private fun DrawScope.drawGrammarCover() {
    val w = size.width; val h = size.height
    drawRect(Brush.linearGradient(listOf(Color(0xFF4338CA), Color(0xFF6366F1), Color(0xFF818CF8))))
    // Interlocking chain/bridge pills
    drawRoundRect(Color(0xFF38BDF8), Offset(w * 0.12f, h * 0.34f), Size(w * 0.34f, h * 0.32f), CornerRadius(40f, 40f), style = Stroke(14f))
    drawRoundRect(Color(0xFFFDE047), Offset(w * 0.34f, h * 0.34f), Size(w * 0.34f, h * 0.32f), CornerRadius(40f, 40f), style = Stroke(14f))
    drawRoundRect(Color(0xFF34D399), Offset(w * 0.56f, h * 0.34f), Size(w * 0.34f, h * 0.32f), CornerRadius(40f, 40f), style = Stroke(14f))
}

/* ==================== 24. PHRASES & EXPRESSIONS ==================== */
private fun DrawScope.drawPhrasesCover() {
    val w = size.width; val h = size.height
    drawRect(Brush.linearGradient(listOf(Color(0xFF7C2D12), Color(0xFFEA580C), Color(0xFFF59E0B))))
    // Open storybook pages
    val leftPage = Path().apply {
        moveTo(w * 0.50f, h * 0.42f)
        quadraticTo(w * 0.32f, h * 0.34f, w * 0.16f, h * 0.46f)
        lineTo(w * 0.16f, h * 0.84f)
        quadraticTo(w * 0.34f, h * 0.76f, w * 0.50f, h * 0.84f)
        close()
    }
    val rightPage = Path().apply {
        moveTo(w * 0.50f, h * 0.42f)
        quadraticTo(w * 0.68f, h * 0.34f, w * 0.84f, h * 0.46f)
        lineTo(w * 0.84f, h * 0.84f)
        quadraticTo(w * 0.66f, h * 0.76f, w * 0.50f, h * 0.84f)
        close()
    }
    drawPath(leftPage, Color(0xFFFFFBEB))
    drawPath(rightPage, Color(0xFFFEF3C7))
    drawSparkles(listOf(0.50f to 0.22f, 0.38f to 0.28f, 0.62f to 0.28f, 0.30f to 0.18f, 0.70f to 0.18f))
}

/* ==================== SHARED ART HELPERS ==================== */
private fun DrawScope.drawCloud(center: Offset, scale: Float, color: Color) {
    drawCircle(color, 16f * scale, center)
    drawCircle(color, 13f * scale, Offset(center.x - 16f * scale, center.y + 4f * scale))
    drawCircle(color, 12f * scale, Offset(center.x + 16f * scale, center.y + 5f * scale))
}

private fun DrawScope.drawDiamondGem(center: Offset, r: Float, light: Color, dark: Color) {
    val left = Path().apply { moveTo(center.x, center.y - r); lineTo(center.x - r * 0.75f, center.y); lineTo(center.x, center.y + r); close() }
    val right = Path().apply { moveTo(center.x, center.y - r); lineTo(center.x + r * 0.75f, center.y); lineTo(center.x, center.y + r); close() }
    drawPath(left, light)
    drawPath(right, dark)
}

private fun DrawScope.drawShoppingBag(topLeft: Offset, sz: Size, fill: Color, handle: Color) {
    drawArc(handle, 180f, 180f, false, Offset(topLeft.x + sz.width * 0.24f, topLeft.y - sz.height * 0.26f), Size(sz.width * 0.52f, sz.height * 0.52f), style = Stroke(7f, cap = StrokeCap.Round))
    drawRoundRect(fill, topLeft, sz, CornerRadius(12f, 12f))
}

private fun DrawScope.drawBirds(items: List<Pair<Offset, Float>>, color: Color) {
    val stroke = Stroke(width = 2.6f, cap = StrokeCap.Round)
    items.forEach { (pt, sz) ->
        val bird = Path().apply {
            moveTo(pt.x - sz, pt.y)
            quadraticTo(pt.x - sz * 0.45f, pt.y - sz * 0.65f, pt.x, pt.y)
            quadraticTo(pt.x + sz * 0.45f, pt.y - sz * 0.65f, pt.x + sz, pt.y)
        }
        drawPath(bird, color, style = stroke)
    }
}

private fun DrawScope.drawSparkles(coords: List<Pair<Float, Float>>) {
    coords.forEachIndexed { i, (xf, yf) ->
        val r = if (i % 2 == 0) 5.5f else 3.8f
        drawCircle(Color.White.copy(alpha = 0.85f), r, Offset(size.width * xf, size.height * yf))
    }
}
