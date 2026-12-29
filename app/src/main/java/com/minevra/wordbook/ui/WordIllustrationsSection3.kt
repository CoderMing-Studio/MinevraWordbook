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

internal val SECTION3_VISUAL_KEYS: Set<String> = setOf(
    // Classroom & School Supplies (20)
    "book", "notebook", "pencil", "pen", "eraser", "ruler", "scissors", "backpack",
    "chalkboard", "marker", "crayon", "highlighter", "stapler", "paperclip", "globe",
    "calculator", "folder", "sharpener", "protractor", "textbook",
    // Money, Buying & Paying (14)
    "coin", "banknote", "wallet", "credit_card", "receipt", "cash_register", "piggy_bank",
    "price_tag", "shopping_cart", "barcode", "safe", "atm", "discount", "cash",
    // Everyday Devices & Gadgets (20)
    "smartphone", "laptop", "tablet", "desktop", "keyboard", "computer_mouse", "monitor",
    "headphones", "earbuds", "speaker", "camera", "smartwatch", "printer", "scanner",
    "router", "usb_drive", "charger", "battery", "microphone", "gamepad",
    // Basic Science & Planets (20)
    "mercury", "venus", "earth", "mars", "jupiter", "saturn", "uranus", "neptune",
    "moon", "solar_system", "magnet", "microscope", "telescope", "beaker", "test_tube",
    "atom", "dna", "prism", "thermometer", "fossil",
    // Space Exploration & Astronomy (18)
    "astronaut", "satellite", "space_station", "rover", "comet", "asteroid", "meteor",
    "galaxy", "nebula", "black_hole", "eclipse", "constellation", "orbit", "crater",
    "launchpad", "spacesuit", "supernova", "exoplanet"
)

internal fun DrawScope.drawSection3Illustration(key: String): Boolean {
    when (key) {
        // ===== CLASSROOM & SCHOOL SUPPLIES =====
        "book" -> drawClosedBook(Color(0xFFEF4444), Color(0xFFB91C1C), Color(0xFFFDE047))
        "textbook" -> drawClosedBook(Color(0xFF2563EB), Color(0xFF1D4ED8), Color(0xFF93C5FD), thick = true)
        "notebook" -> drawSpiralNotebook()
        "pencil" -> drawPencil()
        "pen" -> drawFountainPen()
        "marker" -> drawMarker(Color(0xFF22C55E), Color(0xFF15803D), chisel = false)
        "highlighter" -> drawMarker(Color(0xFFFACC15), Color(0xFFEAB308), chisel = true)
        "crayon" -> drawCrayon()
        "eraser" -> drawEraser()
        "ruler" -> drawRuler()
        "protractor" -> drawProtractor()
        "scissors" -> drawScissors()
        "backpack" -> drawBackpack()
        "chalkboard" -> drawChalkboard()
        "stapler" -> drawStapler()
        "paperclip" -> drawPaperclip()
        "globe" -> drawClassroomGlobe()
        "calculator" -> drawCalculator()
        "folder" -> drawFolder()
        "sharpener" -> drawSharpener()

        // ===== MONEY, BUYING & PAYING =====
        "coin" -> drawGoldCoin()
        "banknote" -> drawBanknote()
        "cash" -> drawCashStack()
        "wallet" -> drawWallet()
        "credit_card" -> drawCreditCard()
        "receipt" -> drawReceipt()
        "cash_register" -> drawCashRegister()
        "piggy_bank" -> drawPiggyBank()
        "price_tag" -> drawPriceTag(discount = false)
        "discount" -> drawPriceTag(discount = true)
        "shopping_cart" -> drawShoppingCart()
        "barcode" -> drawBarcode()
        "safe" -> drawSafeBox()
        "atm" -> drawAtmMachine()

        // ===== EVERYDAY DEVICES & GADGETS =====
        "smartphone" -> drawHandheldDevice(isTablet = false)
        "tablet" -> drawHandheldDevice(isTablet = true)
        "laptop" -> drawLaptop()
        "monitor" -> drawMonitor(withTower = false)
        "desktop" -> drawMonitor(withTower = true)
        "keyboard" -> drawKeyboard()
        "computer_mouse" -> drawComputerMouse()
        "headphones" -> drawHeadphones()
        "earbuds" -> drawEarbuds()
        "speaker" -> drawSpeaker()
        "camera" -> drawCamera()
        "smartwatch" -> drawSmartwatch()
        "printer" -> drawPrinter()
        "scanner" -> drawScanner()
        "router" -> drawWifiRouter()
        "usb_drive" -> drawUsbDrive()
        "charger" -> drawCharger()
        "battery" -> drawBattery()
        "microphone" -> drawMicrophone()
        "gamepad" -> drawGamepad()

        // ===== BASIC SCIENCE & PLANETS =====
        "mercury" -> drawRockyPlanet(Color(0xFFCBD5E1), Color(0xFF64748B), Color(0xFF94A3B8), radiusF = 0.25f, craters = true)
        "venus" -> drawBandedPlanet(Color(0xFFFDE68A), Color(0xFFD97706), Color(0xFFFEF3C7), radiusF = 0.30f)
        "earth" -> drawEarthPlanet()
        "mars" -> drawRockyPlanet(Color(0xFFF97316), Color(0xFFB91C1C), Color(0xFFEA580C), radiusF = 0.28f, craters = true, iceCap = true)
        "jupiter" -> drawJupiterPlanet()
        "saturn" -> drawRingedPlanet(Color(0xFFFDE68A), Color(0xFFD97706), Color(0xFFFCD34D), tiltDeg = -18f)
        "uranus" -> drawRingedPlanet(Color(0xFFA5F3FC), Color(0xFF06B6D4), Color(0xFFE0F2FE), tiltDeg = 72f)
        "neptune" -> drawBandedPlanet(Color(0xFF60A5FA), Color(0xFF1D4ED8), Color(0xFF93C5FD), radiusF = 0.31f)
        "moon" -> drawMoonFull()
        "solar_system" -> drawSolarSystem()
        "magnet" -> drawMagnet()
        "microscope" -> drawMicroscope()
        "telescope" -> drawTelescope()
        "beaker" -> drawBeaker()
        "test_tube" -> drawTestTube()
        "atom" -> drawAtom()
        "dna" -> drawDnaHelix()
        "prism" -> drawLightPrism()
        "thermometer" -> drawThermometer()
        "fossil" -> drawFossil()

        // ===== SPACE EXPLORATION & ASTRONOMY =====
        "astronaut" -> drawAstronautHelmet()
        "spacesuit" -> drawSpacesuitFull()
        "satellite" -> drawSatellite()
        "space_station" -> drawSpaceStation()
        "rover" -> drawMarsRover()
        "comet" -> drawComet()
        "asteroid" -> drawAsteroid()
        "meteor" -> drawMeteorShower()
        "galaxy" -> drawSpiralGalaxy()
        "nebula" -> drawNebulaCloud()
        "black_hole" -> drawBlackHole()
        "eclipse" -> drawSolarEclipse()
        "constellation" -> drawConstellation()
        "orbit" -> drawOrbitDiagram()
        "crater" -> drawCraterSurface()
        "launchpad" -> drawLaunchpad()
        "supernova" -> drawSupernova()
        "exoplanet" -> drawExoplanet()

        else -> return false
    }
    return true
}

/* ==================== CLASSROOM & SCHOOL SUPPLIES ==================== */

private fun DrawScope.drawClosedBook(coverLight: Color, coverDark: Color, accent: Color, thick: Boolean = false) {
    val w = size.width; val h = size.height
    val spineW = if (thick) 0.14f else 0.10f
    // Pages bottom edge
    drawRoundRect(
        color = Color(0xFFF8FAFC),
        topLeft = Offset(w * 0.24f, h * 0.72f),
        size = Size(w * 0.56f, h * (if (thick) 0.13f else 0.09f)),
        cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
    )
    // Back cover shadow
    drawRoundRect(
        color = coverDark,
        topLeft = Offset(w * 0.20f, h * 0.18f),
        size = Size(w * 0.62f, h * 0.62f),
        cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
    )
    // Front cover
    drawRoundRect(
        brush = Brush.linearGradient(listOf(coverLight, coverDark)),
        topLeft = Offset(w * 0.20f, h * 0.14f),
        size = Size(w * 0.60f, h * 0.62f),
        cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
    )
    // Spine strip
    drawRoundRect(
        color = coverDark.copy(alpha = 0.85f),
        topLeft = Offset(w * 0.20f, h * 0.14f),
        size = Size(w * spineW, h * 0.62f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
    )
    // Title emblem
    drawRoundRect(
        color = accent,
        topLeft = Offset(w * 0.38f, h * 0.26f),
        size = Size(w * 0.32f, h * 0.14f),
        cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
    )
    drawLine(Color.White.copy(alpha = 0.75f), Offset(w * 0.40f, h * 0.52f), Offset(w * 0.68f, h * 0.52f), w * 0.025f, StrokeCap.Round)
    drawLine(Color.White.copy(alpha = 0.55f), Offset(w * 0.44f, h * 0.60f), Offset(w * 0.64f, h * 0.60f), w * 0.022f, StrokeCap.Round)
    // Bookmark ribbon
    val ribbon = Path().apply {
        moveTo(w * 0.64f, h * 0.76f)
        lineTo(w * 0.72f, h * 0.76f)
        lineTo(w * 0.72f, h * 0.89f)
        lineTo(w * 0.68f, h * 0.84f)
        lineTo(w * 0.64f, h * 0.89f)
        close()
    }
    drawPath(ribbon, Color(0xFFF59E0B))
}

private fun DrawScope.drawSpiralNotebook() {
    val w = size.width; val h = size.height
    drawRoundRect(
        brush = Brush.linearGradient(listOf(Color(0xFF38BDF8), Color(0xFF0284C7))),
        topLeft = Offset(w * 0.22f, h * 0.14f),
        size = Size(w * 0.58f, h * 0.70f),
        cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
    )
    // White label patch with lines
    drawRoundRect(
        color = Color(0xFFF8FAFC),
        topLeft = Offset(w * 0.34f, h * 0.24f),
        size = Size(w * 0.36f, h * 0.26f),
        cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
    )
    for (i in 0..2) {
        val y = h * (0.31f + i * 0.065f)
        drawLine(Color(0xFF94A3B8), Offset(w * 0.38f, y), Offset(w * 0.66f, y), w * 0.018f, StrokeCap.Round)
    }
    // Spiral wire rings on left
    for (i in 0..6) {
        val y = h * (0.20f + i * 0.095f)
        drawCircle(Color(0xFF1E293B), w * 0.025f, Offset(w * 0.26f, y))
        drawLine(Color(0xFFCBD5E1), Offset(w * 0.16f, y), Offset(w * 0.26f, y), w * 0.026f, StrokeCap.Round)
    }
}

private fun DrawScope.drawPencil() {
    val w = size.width; val h = size.height
    rotate(-40f, Offset(w * 0.5f, h * 0.5f)) {
        // Eraser end
        drawRoundRect(Color(0xFFF472B6), Offset(w * 0.42f, h * 0.10f), Size(w * 0.16f, h * 0.11f), CornerRadius(w * 0.04f, w * 0.04f))
        // Silver ferrule
        drawRect(Color(0xFFCBD5E1), Offset(w * 0.42f, h * 0.19f), Size(w * 0.16f, h * 0.07f))
        drawLine(Color(0xFF64748B), Offset(w * 0.42f, h * 0.225f), Offset(w * 0.58f, h * 0.225f), w * 0.015f)
        // Yellow hexagonal body
        drawRect(Color(0xFFFACC15), Offset(w * 0.42f, h * 0.26f), Size(w * 0.16f, h * 0.44f))
        drawRect(Color(0xFFEAB308), Offset(w * 0.52f, h * 0.26f), Size(w * 0.06f, h * 0.44f))
        drawRect(Color(0xFFFEF08A), Offset(w * 0.42f, h * 0.26f), Size(w * 0.04f, h * 0.44f))
        // Wood cone
        val cone = Path().apply {
            moveTo(w * 0.42f, h * 0.70f)
            lineTo(w * 0.58f, h * 0.70f)
            lineTo(w * 0.50f, h * 0.89f)
            close()
        }
        drawPath(cone, Color(0xFFFDE68A))
        // Graphite tip
        val tip = Path().apply {
            moveTo(w * 0.47f, h * 0.82f)
            lineTo(w * 0.53f, h * 0.82f)
            lineTo(w * 0.50f, h * 0.89f)
            close()
        }
        drawPath(tip, Color(0xFF1E293B))
    }
}

private fun DrawScope.drawFountainPen() {
    val w = size.width; val h = size.height
    rotate(-40f, Offset(w * 0.5f, h * 0.5f)) {
        // Barrel
        drawRoundRect(
            brush = Brush.linearGradient(listOf(Color(0xFF3B82F6), Color(0xFF1E3A8A))),
            topLeft = Offset(w * 0.43f, h * 0.12f),
            size = Size(w * 0.14f, h * 0.54f),
            cornerRadius = CornerRadius(w * 0.07f, w * 0.07f)
        )
        // Gold pocket clip & band
        drawRoundRect(Color(0xFFFACC15), Offset(w * 0.56f, h * 0.18f), Size(w * 0.04f, h * 0.26f), CornerRadius(w * 0.02f, w * 0.02f))
        drawRect(Color(0xFFFACC15), Offset(w * 0.43f, h * 0.58f), Size(w * 0.14f, h * 0.045f))
        // Metallic nib
        val nib = Path().apply {
            moveTo(w * 0.44f, h * 0.65f)
            lineTo(w * 0.56f, h * 0.65f)
            lineTo(w * 0.58f, h * 0.75f)
            lineTo(w * 0.50f, h * 0.89f)
            lineTo(w * 0.42f, h * 0.75f)
            close()
        }
        drawPath(nib, Brush.linearGradient(listOf(Color(0xFFE2E8F0), Color(0xFF94A3B8))))
        drawLine(Color(0xFF1E293B), Offset(w * 0.50f, h * 0.75f), Offset(w * 0.50f, h * 0.89f), w * 0.014f)
        drawCircle(Color(0xFF1E293B), w * 0.018f, Offset(w * 0.50f, h * 0.75f))
    }
}

private fun DrawScope.drawMarker(light: Color, dark: Color, chisel: Boolean) {
    val w = size.width; val h = size.height
    rotate(-38f, Offset(w * 0.5f, h * 0.5f)) {
        // Thick white/colored body
        drawRoundRect(
            color = if (chisel) light else Color(0xFFF1F5F9),
            topLeft = Offset(w * 0.39f, h * 0.14f),
            size = Size(w * 0.22f, h * 0.50f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
        )
        drawRect(dark, Offset(w * 0.39f, h * 0.24f), Size(w * 0.22f, h * 0.16f))
        // Collar
        drawRoundRect(Color(0xFF334155), Offset(w * 0.42f, h * 0.63f), Size(w * 0.16f, h * 0.11f), CornerRadius(w * 0.02f, w * 0.02f))
        // Tip
        val tip = Path().apply {
            moveTo(w * 0.45f, h * 0.74f)
            lineTo(w * 0.55f, h * 0.74f)
            if (chisel) {
                lineTo(w * 0.57f, h * 0.86f)
                lineTo(w * 0.44f, h * 0.82f)
            } else {
                lineTo(w * 0.52f, h * 0.86f)
                lineTo(w * 0.48f, h * 0.86f)
            }
            close()
        }
        drawPath(tip, light)
    }
}

private fun DrawScope.drawCrayon() {
    val w = size.width; val h = size.height
    rotate(-38f, Offset(w * 0.5f, h * 0.5f)) {
        drawRoundRect(Color(0xFFF97316), Offset(w * 0.40f, h * 0.14f), Size(w * 0.20f, h * 0.56f), CornerRadius(w * 0.03f, w * 0.03f))
        // Paper wrapper with black stripes
        drawRect(Color(0xFFFDBA74), Offset(w * 0.40f, h * 0.24f), Size(w * 0.20f, h * 0.36f))
        drawRect(Color(0xFF1E293B), Offset(w * 0.40f, h * 0.27f), Size(w * 0.20f, h * 0.04f))
        drawRect(Color(0xFF1E293B), Offset(w * 0.40f, h * 0.53f), Size(w * 0.20f, h * 0.04f))
        drawOval(Color(0xFF1E293B), Offset(w * 0.44f, h * 0.36f), Size(w * 0.12f, h * 0.12f))
        // Wax tip
        val tip = Path().apply {
            moveTo(w * 0.40f, h * 0.70f)
            lineTo(w * 0.60f, h * 0.70f)
            lineTo(w * 0.54f, h * 0.87f)
            lineTo(w * 0.46f, h * 0.87f)
            close()
        }
        drawPath(tip, Color(0xFFEA580C))
    }
}

private fun DrawScope.drawEraser() {
    val w = size.width; val h = size.height
    rotate(-22f, Offset(w * 0.5f, h * 0.5f)) {
        // Pink rubber half
        drawRoundRect(
            brush = Brush.linearGradient(listOf(Color(0xFFFDA4AF), Color(0xFFF43F5E))),
            topLeft = Offset(w * 0.16f, h * 0.32f),
            size = Size(w * 0.42f, h * 0.34f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )
        // Blue rubber half
        drawRoundRect(
            brush = Brush.linearGradient(listOf(Color(0xFF60A5FA), Color(0xFF2563EB))),
            topLeft = Offset(w * 0.54f, h * 0.32f),
            size = Size(w * 0.30f, h * 0.34f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )
        // Paper sleeve band
        drawRect(Color(0xFFF8FAFC), Offset(w * 0.46f, h * 0.315f), Size(w * 0.13f, h * 0.35f))
    }
}

private fun DrawScope.drawRuler() {
    val w = size.width; val h = size.height
    rotate(-30f, Offset(w * 0.5f, h * 0.5f)) {
        drawRoundRect(
            brush = Brush.linearGradient(listOf(Color(0xFFFDE047), Color(0xFFEAB308))),
            topLeft = Offset(w * 0.10f, h * 0.36f),
            size = Size(w * 0.80f, h * 0.24f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )
        for (i in 0..10) {
            val x = w * (0.16f + i * 0.068f)
            val tickH = if (i % 2 == 0) h * 0.09f else h * 0.055f
            drawLine(Color(0xFF713F12), Offset(x, h * 0.36f), Offset(x, h * 0.36f + tickH), w * 0.018f, StrokeCap.Round)
        }
    }
}

private fun DrawScope.drawProtractor() {
    val w = size.width; val h = size.height
    val arcPath = Path().apply {
        moveTo(w * 0.12f, h * 0.72f)
        cubicTo(w * 0.12f, h * 0.20f, w * 0.88f, h * 0.20f, w * 0.88f, h * 0.72f)
        close()
    }
    drawPath(arcPath, Brush.linearGradient(listOf(Color(0xFF7DD3FC).copy(alpha = 0.85f), Color(0xFF0284C7).copy(alpha = 0.85f))))
    drawPath(arcPath, Color(0xFF0369A1), style = Stroke(w * 0.03f))
    // Inner cutout
    val inner = Path().apply {
        moveTo(w * 0.28f, h * 0.66f)
        cubicTo(w * 0.28f, h * 0.42f, w * 0.72f, h * 0.42f, w * 0.72f, h * 0.66f)
        close()
    }
    drawPath(inner, Color(0xFFE0F2FE))
    // Degree ticks
    for (deg in 15..165 step 15) {
        val rad = deg * PI / 180.0
        val cx = w * 0.50f; val cy = h * 0.72f
        val r1 = w * 0.34f; val r2 = w * 0.38f
        drawLine(
            Color(0xFF0C4A6E),
            Offset(cx + (cos(rad) * r1).toFloat(), cy - (sin(rad) * r1).toFloat()),
            Offset(cx + (cos(rad) * r2).toFloat(), cy - (sin(rad) * r2).toFloat()),
            w * 0.016f
        )
    }
}

private fun DrawScope.drawScissors() {
    val w = size.width; val h = size.height
    // Two metallic crossing blades
    val b1 = Path().apply {
        moveTo(w * 0.36f, h * 0.58f)
        lineTo(w * 0.76f, h * 0.16f)
        lineTo(w * 0.82f, h * 0.22f)
        lineTo(w * 0.46f, h * 0.62f)
        close()
    }
    val b2 = Path().apply {
        moveTo(w * 0.42f, h * 0.62f)
        lineTo(w * 0.20f, h * 0.18f)
        lineTo(w * 0.28f, h * 0.16f)
        lineTo(w * 0.54f, h * 0.56f)
        close()
    }
    drawPath(b1, Color(0xFFCBD5E1))
    drawPath(b2, Color(0xFF94A3B8))
    // Pivot screw
    drawCircle(Color(0xFF475569), w * 0.035f, Offset(w * 0.46f, h * 0.52f))
    // Red plastic handle loops
    drawCircle(Color(0xFFEF4444), w * 0.12f, Offset(w * 0.32f, h * 0.74f), style = Stroke(w * 0.06f))
    drawCircle(Color(0xFFDC2626), w * 0.12f, Offset(w * 0.64f, h * 0.74f), style = Stroke(w * 0.06f))
}

private fun DrawScope.drawBackpack() {
    val w = size.width; val h = size.height
    // Top carry handle
    drawArc(Color(0xFF1D4ED8), 180f, 180f, false, Offset(w * 0.38f, h * 0.10f), Size(w * 0.24f, h * 0.16f), style = Stroke(w * 0.055f, cap = StrokeCap.Round))
    // Side water-bottle pockets
    drawRoundRect(Color(0xFF1E40AF), Offset(w * 0.14f, h * 0.48f), Size(w * 0.12f, h * 0.28f), CornerRadius(w * 0.05f, w * 0.05f))
    drawRoundRect(Color(0xFF1E40AF), Offset(w * 0.74f, h * 0.48f), Size(w * 0.12f, h * 0.28f), CornerRadius(w * 0.05f, w * 0.05f))
    // Main body
    drawRoundRect(
        brush = Brush.linearGradient(listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8))),
        topLeft = Offset(w * 0.21f, h * 0.18f),
        size = Size(w * 0.58f, h * 0.66f),
        cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
    )
    // Front pocket
    drawRoundRect(
        brush = Brush.linearGradient(listOf(Color(0xFF60A5FA), Color(0xFF2563EB))),
        topLeft = Offset(w * 0.29f, h * 0.50f),
        size = Size(w * 0.42f, h * 0.28f),
        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
    )
    // Zipper & yellow accent tab
    drawLine(Color(0xFFDBEAFE), Offset(w * 0.33f, h * 0.57f), Offset(w * 0.67f, h * 0.57f), w * 0.024f, StrokeCap.Round)
    drawCircle(Color(0xFFFACC15), w * 0.032f, Offset(w * 0.58f, h * 0.57f))
    // Top flap stripe
    drawLine(Color(0xFFFACC15), Offset(w * 0.32f, h * 0.35f), Offset(w * 0.68f, h * 0.35f), w * 0.032f, StrokeCap.Round)
}

private fun DrawScope.drawChalkboard() {
    val w = size.width; val h = size.height
    // Wooden frame
    drawRoundRect(Color(0xFFB45309), Offset(w * 0.10f, h * 0.18f), Size(w * 0.80f, h * 0.56f), CornerRadius(w * 0.05f, w * 0.05f))
    // Dark green slate board
    drawRoundRect(
        brush = Brush.linearGradient(listOf(Color(0xFF166534), Color(0xFF14532D))),
        topLeft = Offset(w * 0.15f, h * 0.23f),
        size = Size(w * 0.70f, h * 0.46f),
        cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
    )
    // Chalk scribbles (A+ / math)
    drawLine(Color.White.copy(alpha = 0.85f), Offset(w * 0.24f, h * 0.36f), Offset(w * 0.54f, h * 0.36f), w * 0.024f, StrokeCap.Round)
    drawLine(Color.White.copy(alpha = 0.7f), Offset(w * 0.24f, h * 0.47f), Offset(w * 0.66f, h * 0.47f), w * 0.024f, StrokeCap.Round)
    drawLine(Color(0xFFFDE047), Offset(w * 0.24f, h * 0.57f), Offset(w * 0.45f, h * 0.57f), w * 0.024f, StrokeCap.Round)
    // Chalk ledge + piece of chalk
    drawRoundRect(Color(0xFF92400E), Offset(w * 0.14f, h * 0.72f), Size(w * 0.72f, h * 0.07f), CornerRadius(w * 0.02f, w * 0.02f))
    drawRoundRect(Color.White, Offset(w * 0.56f, h * 0.68f), Size(w * 0.14f, h * 0.045f), CornerRadius(w * 0.015f, w * 0.015f))
}

private fun DrawScope.drawStapler() {
    val w = size.width; val h = size.height
    // Base plate
    drawRoundRect(Color(0xFF475569), Offset(w * 0.14f, h * 0.66f), Size(w * 0.72f, h * 0.12f), CornerRadius(w * 0.04f, w * 0.04f))
    // Metal anvil & hinge
    drawRect(Color(0xFFCBD5E1), Offset(w * 0.20f, h * 0.62f), Size(w * 0.58f, h * 0.05f))
    // Angled red top arm
    val arm = Path().apply {
        moveTo(w * 0.16f, h * 0.44f)
        lineTo(w * 0.78f, h * 0.54f)
        lineTo(w * 0.84f, h * 0.66f)
        lineTo(w * 0.70f, h * 0.66f)
        lineTo(w * 0.16f, h * 0.56f)
        close()
    }
    drawPath(arm, Brush.linearGradient(listOf(Color(0xFFEF4444), Color(0xFFB91C1C))))
    drawCircle(Color(0xFFE2E8F0), w * 0.03f, Offset(w * 0.76f, h * 0.62f))
}

private fun DrawScope.drawPaperclip() {
    val w = size.width; val h = size.height
    rotate(28f, Offset(w * 0.5f, h * 0.5f)) {
        val clip = Path().apply {
            moveTo(w * 0.36f, h * 0.28f)
            lineTo(w * 0.36f, h * 0.72f)
            cubicTo(w * 0.36f, h * 0.86f, w * 0.64f, h * 0.86f, w * 0.64f, h * 0.72f)
            lineTo(w * 0.64f, h * 0.24f)
            cubicTo(w * 0.64f, h * 0.12f, w * 0.43f, h * 0.12f, w * 0.43f, h * 0.24f)
            lineTo(w * 0.43f, h * 0.66f)
            cubicTo(w * 0.43f, h * 0.74f, w * 0.56f, h * 0.74f, w * 0.56f, h * 0.66f)
            lineTo(w * 0.56f, h * 0.34f)
        }
        drawPath(clip, Color(0xFF64748B), style = Stroke(w * 0.055f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(clip, Color(0xFFCBD5E1), style = Stroke(w * 0.025f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

private fun DrawScope.drawClassroomGlobe() {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.44f)
    // Stand base
    drawRoundRect(Color(0xFFB45309), Offset(w * 0.30f, h * 0.80f), Size(w * 0.40f, h * 0.09f), CornerRadius(w * 0.04f, w * 0.04f))
    drawLine(Color(0xFFD97706), Offset(w * 0.50f, h * 0.72f), Offset(w * 0.50f, h * 0.81f), w * 0.05f)
    // Meridian C-ring
    drawArc(Color(0xFFD97706), -65f, 190f, false, Offset(w * 0.18f, h * 0.12f), Size(w * 0.64f, h * 0.64f), style = Stroke(w * 0.045f, cap = StrokeCap.Round))
    // Ocean sphere
    drawCircle(Brush.radialGradient(listOf(Color(0xFF38BDF8), Color(0xFF0369A1)), Offset(w * 0.42f, h * 0.36f), w * 0.32f), w * 0.27f, c)
    // Continents
    drawOval(Color(0xFF4ADE80), Offset(w * 0.33f, h * 0.28f), Size(w * 0.18f, h * 0.16f))
    drawOval(Color(0xFF22C55E), Offset(w * 0.50f, h * 0.42f), Size(w * 0.19f, h * 0.17f))
    drawOval(Color(0xFF4ADE80), Offset(w * 0.36f, h * 0.50f), Size(w * 0.12f, h * 0.14f))
}

private fun DrawScope.drawCalculator() {
    val w = size.width; val h = size.height
    drawRoundRect(
        brush = Brush.linearGradient(listOf(Color(0xFF475569), Color(0xFF1E293B))),
        topLeft = Offset(w * 0.22f, h * 0.12f),
        size = Size(w * 0.56f, h * 0.76f),
        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
    )
    // Green LCD display
    drawRoundRect(Color(0xFFBBF7D0), Offset(w * 0.28f, h * 0.19f), Size(w * 0.44f, h * 0.15f), CornerRadius(w * 0.03f, w * 0.03f))
    drawLine(Color(0xFF166534), Offset(w * 0.50f, h * 0.265f), Offset(w * 0.67f, h * 0.265f), w * 0.03f, StrokeCap.Round)
    // Buttons grid
    for (r in 0..3) {
        for (c in 0..2) {
            val bx = w * (0.29f + c * 0.155f)
            val by = h * (0.40f + r * 0.115f)
            val col = if (c == 2 && r == 3) Color(0xFFF97316) else if (c == 2) Color(0xFF38BDF8) else Color(0xFFE2E8F0)
            drawRoundRect(col, Offset(bx, by), Size(w * 0.115f, h * 0.085f), CornerRadius(w * 0.025f, w * 0.025f))
        }
    }
}

private fun DrawScope.drawFolder() {
    val w = size.width; val h = size.height
    // Back tab
    drawRoundRect(Color(0xFFD97706), Offset(w * 0.14f, h * 0.22f), Size(w * 0.32f, h * 0.16f), CornerRadius(w * 0.04f, w * 0.04f))
    drawRoundRect(Color(0xFFD97706), Offset(w * 0.14f, h * 0.28f), Size(w * 0.72f, h * 0.52f), CornerRadius(w * 0.06f, w * 0.06f))
    // White paper peeking out
    drawRect(Color(0xFFF8FAFC), Offset(w * 0.22f, h * 0.29f), Size(w * 0.56f, h * 0.14f))
    // Front folder flap
    drawRoundRect(
        brush = Brush.linearGradient(listOf(Color(0xFFFDE047), Color(0xFFF59E0B))),
        topLeft = Offset(w * 0.14f, h * 0.36f),
        size = Size(w * 0.72f, h * 0.45f),
        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
    )
}

private fun DrawScope.drawSharpener() {
    val w = size.width; val h = size.height
    val body = Path().apply {
        moveTo(w * 0.22f, h * 0.24f)
        lineTo(w * 0.78f, h * 0.24f)
        quadraticTo(w * 0.70f, h * 0.52f, w * 0.78f, h * 0.80f)
        lineTo(w * 0.22f, h * 0.80f)
        quadraticTo(w * 0.30f, h * 0.52f, w * 0.22f, h * 0.24f)
        close()
    }
    drawPath(body, Brush.linearGradient(listOf(Color(0xFFEC4899), Color(0xFFBE185D))))
    // Steel blade & screw
    drawRect(Color(0xFFE2E8F0), Offset(w * 0.36f, h * 0.34f), Size(w * 0.26f, h * 0.36f))
    drawLine(Color(0xFF475569), Offset(w * 0.46f, h * 0.34f), Offset(w * 0.46f, h * 0.70f), w * 0.02f)
    drawCircle(Color(0xFF64748B), w * 0.04f, Offset(w * 0.54f, h * 0.52f))
}

/* ==================== MONEY, BUYING & PAYING ==================== */

private fun DrawScope.drawGoldCoin() {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)
    drawCircle(Color(0xFFB45309), w * 0.34f, Offset(w * 0.52f, h * 0.52f))
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFEF08A), Color(0xFFF59E0B)), Offset(w * 0.40f, h * 0.38f), w * 0.36f), w * 0.34f, c)
    drawCircle(Color(0xFFD97706), w * 0.26f, c, style = Stroke(w * 0.03f))
    // Dollar emblem lines
    drawLine(Color(0xFF92400E), Offset(w * 0.50f, h * 0.33f), Offset(w * 0.50f, h * 0.67f), w * 0.04f, StrokeCap.Round)
    drawArc(Color(0xFF92400E), 110f, 220f, false, Offset(w * 0.42f, h * 0.38f), Size(w * 0.16f, h * 0.12f), style = Stroke(w * 0.038f, cap = StrokeCap.Round))
    drawArc(Color(0xFF92400E), -70f, 220f, false, Offset(w * 0.42f, h * 0.50f), Size(w * 0.16f, h * 0.12f), style = Stroke(w * 0.038f, cap = StrokeCap.Round))
}

private fun DrawScope.drawBanknote() {
    val w = size.width; val h = size.height
    rotate(-8f, Offset(w * 0.5f, h * 0.5f)) {
        drawRoundRect(
            brush = Brush.linearGradient(listOf(Color(0xFF4ADE80), Color(0xFF15803D))),
            topLeft = Offset(w * 0.10f, h * 0.28f),
            size = Size(w * 0.80f, h * 0.44f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
        )
        drawRoundRect(Color(0xFFDCFCE7), Offset(w * 0.16f, h * 0.34f), Size(w * 0.68f, h * 0.32f), CornerRadius(w * 0.03f, w * 0.03f), style = Stroke(w * 0.025f))
        drawCircle(Color(0xFF166534), w * 0.12f, Offset(w * 0.50f, h * 0.50f))
        drawCircle(Color(0xFFBBF7D0), w * 0.08f, Offset(w * 0.50f, h * 0.50f))
        drawCircle(Color(0xFFBBF7D0), w * 0.035f, Offset(w * 0.24f, h * 0.50f))
        drawCircle(Color(0xFFBBF7D0), w * 0.035f, Offset(w * 0.76f, h * 0.50f))
    }
}

private fun DrawScope.drawCashStack() {
    val w = size.width; val h = size.height
    for (i in 2 downTo 0) {
        val dy = i * h * 0.08f
        drawRoundRect(
            color = if (i == 0) Color(0xFF22C55E) else Color(0xFF15803D),
            topLeft = Offset(w * 0.12f, h * 0.30f + dy),
            size = Size(w * 0.76f, h * 0.34f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )
    }
    drawRoundRect(Color(0xFFDCFCE7), Offset(w * 0.17f, h * 0.34f), Size(w * 0.66f, h * 0.26f), CornerRadius(w * 0.03f, w * 0.03f), style = Stroke(w * 0.02f))
    // Paper currency band
    drawRect(Color(0xFFFACC15), Offset(w * 0.42f, h * 0.30f), Size(w * 0.16f, h * 0.50f))
}

private fun DrawScope.drawWallet() {
    val w = size.width; val h = size.height
    // Green bill peeking from top
    drawRoundRect(Color(0xFF22C55E), Offset(w * 0.24f, h * 0.20f), Size(w * 0.46f, h * 0.20f), CornerRadius(w * 0.03f, w * 0.03f))
    // Brown leather body
    drawRoundRect(
        brush = Brush.linearGradient(listOf(Color(0xFFA97142), Color(0xFF5C3A21))),
        topLeft = Offset(w * 0.14f, h * 0.28f),
        size = Size(w * 0.70f, h * 0.50f),
        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
    )
    // Clasp flap
    drawRoundRect(Color(0xFF78350F), Offset(w * 0.64f, h * 0.44f), Size(w * 0.22f, h * 0.18f), CornerRadius(w * 0.05f, w * 0.05f))
    drawCircle(Color(0xFFFACC15), w * 0.035f, Offset(w * 0.72f, h * 0.53f))
}

private fun DrawScope.drawCreditCard() {
    val w = size.width; val h = size.height
    rotate(-6f, Offset(w * 0.5f, h * 0.5f)) {
        drawRoundRect(
            brush = Brush.linearGradient(listOf(Color(0xFF6366F1), Color(0xFF312E81))),
            topLeft = Offset(w * 0.10f, h * 0.24f),
            size = Size(w * 0.80f, h * 0.50f),
            cornerRadius = CornerRadius(w * 0.07f, w * 0.07f)
        )
        // Gold EMV chip
        drawRoundRect(Color(0xFFFACC15), Offset(w * 0.19f, h * 0.36f), Size(w * 0.15f, h * 0.12f), CornerRadius(w * 0.025f, w * 0.025f))
        // Card number bars
        for (i in 0..3) {
            drawLine(Color.White.copy(alpha = 0.85f), Offset(w * (0.19f + i * 0.16f), h * 0.57f), Offset(w * (0.30f + i * 0.16f), h * 0.57f), w * 0.028f, StrokeCap.Round)
        }
        // Dual overlapping circles logo
        drawCircle(Color(0xFFEF4444), w * 0.065f, Offset(w * 0.70f, h * 0.65f))
        drawCircle(Color(0xFFF59E0B).copy(alpha = 0.88f), w * 0.065f, Offset(w * 0.77f, h * 0.65f))
    }
}

private fun DrawScope.drawReceipt() {
    val w = size.width; val h = size.height
    val paper = Path().apply {
        moveTo(w * 0.24f, h * 0.14f)
        lineTo(w * 0.76f, h * 0.14f)
        lineTo(w * 0.76f, h * 0.82f)
        lineTo(w * 0.68f, h * 0.76f)
        lineTo(w * 0.60f, h * 0.82f)
        lineTo(w * 0.50f, h * 0.76f)
        lineTo(w * 0.40f, h * 0.82f)
        lineTo(w * 0.32f, h * 0.76f)
        lineTo(w * 0.24f, h * 0.82f)
        close()
    }
    drawPath(paper, Color(0xFFF8FAFC))
    drawPath(paper, Color(0xFFCBD5E1), style = Stroke(w * 0.02f))
    for (i in 0..3) {
        val y = h * (0.28f + i * 0.11f)
        drawLine(Color(0xFF94A3B8), Offset(w * 0.32f, y), Offset(w * 0.56f, y), w * 0.024f, StrokeCap.Round)
        drawLine(Color(0xFF475569), Offset(w * 0.62f, y), Offset(w * 0.69f, y), w * 0.024f, StrokeCap.Round)
    }
    drawLine(Color(0xFF16A34A), Offset(w * 0.32f, h * 0.69f), Offset(w * 0.68f, h * 0.69f), w * 0.032f, StrokeCap.Round)
}

private fun DrawScope.drawCashRegister() {
    val w = size.width; val h = size.height
    // Top price screen
    drawRoundRect(Color(0xFF334155), Offset(w * 0.52f, h * 0.14f), Size(w * 0.28f, h * 0.16f), CornerRadius(w * 0.03f, w * 0.03f))
    drawRect(Color(0xFF4ADE80), Offset(w * 0.56f, h * 0.18f), Size(w * 0.20f, h * 0.08f))
    drawRect(Color(0xFF64748B), Offset(w * 0.63f, h * 0.30f), Size(w * 0.06f, h * 0.09f))
    // Main sloped register body
    drawRoundRect(
        brush = Brush.linearGradient(listOf(Color(0xFF64748B), Color(0xFF334155))),
        topLeft = Offset(w * 0.16f, h * 0.38f),
        size = Size(w * 0.68f, h * 0.28f),
        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
    )
    // Keypad
    for (r in 0..1) for (c in 0..3) {
        drawRoundRect(Color(0xFFE2E8F0), Offset(w * (0.24f + c * 0.135f), h * (0.44f + r * 0.09f)), Size(w * 0.09f, h * 0.06f), CornerRadius(w * 0.015f, w * 0.015f))
    }
    // Cash drawer at bottom
    drawRoundRect(Color(0xFF1E293B), Offset(w * 0.14f, h * 0.66f), Size(w * 0.72f, h * 0.16f), CornerRadius(w * 0.03f, w * 0.03f))
    drawRoundRect(Color(0xFFFACC15), Offset(w * 0.42f, h * 0.72f), Size(w * 0.16f, h * 0.045f), CornerRadius(w * 0.02f, w * 0.02f))
}

private fun DrawScope.drawPiggyBank() {
    val w = size.width; val h = size.height
    // Falling gold coin into slot
    drawCircle(Color(0xFFFACC15), w * 0.08f, Offset(w * 0.50f, h * 0.20f))
    // Legs
    drawRoundRect(Color(0xFFEC4899), Offset(w * 0.28f, h * 0.68f), Size(w * 0.10f, h * 0.15f), CornerRadius(w * 0.03f, w * 0.03f))
    drawRoundRect(Color(0xFFEC4899), Offset(w * 0.60f, h * 0.68f), Size(w * 0.10f, h * 0.15f), CornerRadius(w * 0.03f, w * 0.03f))
    // Ear
    drawOval(Color(0xFFDB2777), Offset(w * 0.25f, h * 0.28f), Size(w * 0.14f, h * 0.18f))
    // Round pink body
    drawOval(
        brush = Brush.radialGradient(listOf(Color(0xFFFBCFE8), Color(0xFFF472B6)), Offset(w * 0.42f, h * 0.44f), w * 0.36f),
        topLeft = Offset(w * 0.18f, h * 0.32f),
        size = Size(w * 0.64f, h * 0.44f)
    )
    // Snout
    drawOval(Color(0xFFEC4899), Offset(w * 0.11f, h * 0.46f), Size(w * 0.14f, h * 0.16f))
    // Coin slot
    drawLine(Color(0xFF831843), Offset(w * 0.42f, h * 0.36f), Offset(w * 0.58f, h * 0.36f), w * 0.03f, StrokeCap.Round)
    // Eye
    drawCircle(Color(0xFF1E293B), w * 0.028f, Offset(w * 0.31f, h * 0.48f))
}

private fun DrawScope.drawPriceTag(discount: Boolean) {
    val w = size.width; val h = size.height
    rotate(-18f, Offset(w * 0.5f, h * 0.5f)) {
        val tag = Path().apply {
            moveTo(w * 0.20f, h * 0.32f)
            lineTo(w * 0.34f, h * 0.22f)
            lineTo(w * 0.84f, h * 0.22f)
            lineTo(w * 0.84f, h * 0.72f)
            lineTo(w * 0.34f, h * 0.72f)
            lineTo(w * 0.20f, h * 0.62f)
            close()
        }
        drawPath(
            tag,
            Brush.linearGradient(
                if (discount) listOf(Color(0xFFEF4444), Color(0xFFB91C1C))
                else listOf(Color(0xFFFBBF24), Color(0xFFD97706))
            )
        )
        drawCircle(Color.White, w * 0.045f, Offset(w * 0.33f, h * 0.47f))
        if (discount) {
            // Percent symbol (%)
            drawLine(Color.White, Offset(w * 0.50f, h * 0.60f), Offset(w * 0.70f, h * 0.34f), w * 0.042f, StrokeCap.Round)
            drawCircle(Color.White, w * 0.045f, Offset(w * 0.51f, h * 0.39f), style = Stroke(w * 0.028f))
            drawCircle(Color.White, w * 0.045f, Offset(w * 0.69f, h * 0.55f), style = Stroke(w * 0.028f))
        } else {
            drawLine(Color.White, Offset(w * 0.48f, h * 0.42f), Offset(w * 0.74f, h * 0.42f), w * 0.036f, StrokeCap.Round)
            drawLine(Color.White.copy(alpha = 0.75f), Offset(w * 0.48f, h * 0.54f), Offset(w * 0.66f, h * 0.54f), w * 0.03f, StrokeCap.Round)
        }
    }
}

private fun DrawScope.drawShoppingCart() {
    val w = size.width; val h = size.height
    val basket = Path().apply {
        moveTo(w * 0.14f, h * 0.24f)
        lineTo(w * 0.26f, h * 0.24f)
        lineTo(w * 0.36f, h * 0.64f)
        lineTo(w * 0.76f, h * 0.64f)
        lineTo(w * 0.84f, h * 0.34f)
        lineTo(w * 0.30f, h * 0.34f)
    }
    drawPath(basket, Color(0xFF0EA5E9).copy(alpha = 0.25f))
    drawPath(basket, Color(0xFF0284C7), style = Stroke(w * 0.05f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawLine(Color(0xFF0284C7), Offset(w * 0.33f, h * 0.49f), Offset(w * 0.80f, h * 0.49f), w * 0.03f)
    drawCircle(Color(0xFF1E293B), w * 0.065f, Offset(w * 0.40f, h * 0.78f))
    drawCircle(Color(0xFF1E293B), w * 0.065f, Offset(w * 0.70f, h * 0.78f))
    drawCircle(Color(0xFF94A3B8), w * 0.025f, Offset(w * 0.40f, h * 0.78f))
    drawCircle(Color(0xFF94A3B8), w * 0.025f, Offset(w * 0.70f, h * 0.78f))
}

private fun DrawScope.drawBarcode() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFFF8FAFC), Offset(w * 0.12f, h * 0.22f), Size(w * 0.76f, h * 0.56f), CornerRadius(w * 0.05f, w * 0.05f))
    drawRoundRect(Color(0xFFCBD5E1), Offset(w * 0.12f, h * 0.22f), Size(w * 0.76f, h * 0.56f), CornerRadius(w * 0.05f, w * 0.05f), style = Stroke(w * 0.025f))
    val bars = listOf(0.20f to 0.04f, 0.27f to 0.02f, 0.33f to 0.05f, 0.42f to 0.025f, 0.48f to 0.045f, 0.56f to 0.02f, 0.62f to 0.05f, 0.71f to 0.03f, 0.77f to 0.035f)
    for ((x, bw) in bars) {
        drawRect(Color(0xFF0F172A), Offset(w * x, h * 0.31f), Size(w * bw, h * 0.38f))
    }
    drawLine(Color(0xFFEF4444), Offset(w * 0.15f, h * 0.50f), Offset(w * 0.85f, h * 0.50f), w * 0.022f, StrokeCap.Round)
}

private fun DrawScope.drawSafeBox() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF334155), Offset(w * 0.16f, h * 0.18f), Size(w * 0.68f, h * 0.64f), CornerRadius(w * 0.08f, w * 0.08f))
    drawRoundRect(Color(0xFF64748B), Offset(w * 0.23f, h * 0.25f), Size(w * 0.54f, h * 0.50f), CornerRadius(w * 0.05f, w * 0.05f))
    // Hinges
    drawRoundRect(Color(0xFF1E293B), Offset(w * 0.14f, h * 0.30f), Size(w * 0.06f, h * 0.12f), CornerRadius(w * 0.02f, w * 0.02f))
    drawRoundRect(Color(0xFF1E293B), Offset(w * 0.14f, h * 0.58f), Size(w * 0.06f, h * 0.12f), CornerRadius(w * 0.02f, w * 0.02f))
    // Combination dial wheel
    val c = Offset(w * 0.52f, h * 0.50f)
    drawCircle(Color(0xFFE2E8F0), w * 0.14f, c)
    drawCircle(Color(0xFF1E293B), w * 0.09f, c)
    for (deg in 0 until 360 step 90) {
        val rad = deg * PI / 180.0
        drawLine(Color(0xFFFACC15), c, Offset(c.x + (cos(rad) * w * 0.12f).toFloat(), c.y + (sin(rad) * w * 0.12f).toFloat()), w * 0.025f, StrokeCap.Round)
    }
}

private fun DrawScope.drawAtmMachine() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF334155), Offset(w * 0.18f, h * 0.14f), Size(w * 0.64f, h * 0.72f), CornerRadius(w * 0.06f, w * 0.06f))
    // Glowing blue screen
    drawRoundRect(Color(0xFF38BDF8), Offset(w * 0.25f, h * 0.21f), Size(w * 0.50f, h * 0.26f), CornerRadius(w * 0.03f, w * 0.03f))
    drawLine(Color.White, Offset(w * 0.31f, h * 0.30f), Offset(w * 0.65f, h * 0.30f), w * 0.026f, StrokeCap.Round)
    drawLine(Color.White.copy(alpha = 0.7f), Offset(w * 0.31f, h * 0.38f), Offset(w * 0.54f, h * 0.38f), w * 0.022f, StrokeCap.Round)
    // Cash slot with green bill emerging
    drawRect(Color(0xFF0F172A), Offset(w * 0.28f, h * 0.55f), Size(w * 0.44f, h * 0.06f))
    drawRoundRect(Color(0xFF22C55E), Offset(w * 0.34f, h * 0.58f), Size(w * 0.32f, h * 0.22f), CornerRadius(w * 0.02f, w * 0.02f))
    drawCircle(Color(0xFFDCFCE7), w * 0.05f, Offset(w * 0.50f, h * 0.69f))
}

/* ==================== EVERYDAY DEVICES & GADGETS ==================== */

private fun DrawScope.drawHandheldDevice(isTablet: Boolean) {
    val w = size.width; val h = size.height
    val left = if (isTablet) 0.16f else 0.28f
    val width = if (isTablet) 0.68f else 0.44f
    drawRoundRect(Color(0xFF1E293B), Offset(w * left, h * 0.12f), Size(w * width, h * 0.76f), CornerRadius(w * 0.08f, w * 0.08f))
    drawRoundRect(
        brush = Brush.linearGradient(listOf(Color(0xFF38BDF8), Color(0xFF6366F1))),
        topLeft = Offset(w * (left + 0.04f), h * 0.18f),
        size = Size(w * (width - 0.08f), h * 0.62f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
    )
    // App icons on screen
    val cols = if (isTablet) 4 else 3
    for (r in 0..1) for (c in 0 until cols) {
        val ix = w * (left + 0.08f + c * (if (isTablet) 0.14f else 0.105f))
        val iy = h * (0.28f + r * 0.14f)
        val col = listOf(Color(0xFFFACC15), Color(0xFF4ADE80), Color(0xFFF472B6), Color(0xFFFB923C))[(r * cols + c) % 4]
        drawRoundRect(col, Offset(ix, iy), Size(w * 0.075f, h * 0.075f), CornerRadius(w * 0.02f, w * 0.02f))
    }
    // Home bar
    drawLine(Color(0xFF94A3B8), Offset(w * 0.44f, h * 0.84f), Offset(w * 0.56f, h * 0.84f), w * 0.022f, StrokeCap.Round)
}

private fun DrawScope.drawLaptop() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF334155), Offset(w * 0.18f, h * 0.20f), Size(w * 0.64f, h * 0.46f), CornerRadius(w * 0.05f, w * 0.05f))
    drawRoundRect(
        brush = Brush.linearGradient(listOf(Color(0xFF38BDF8), Color(0xFF3B82F6))),
        topLeft = Offset(w * 0.23f, h * 0.25f),
        size = Size(w * 0.54f, h * 0.36f),
        cornerRadius = CornerRadius(w * 0.025f, w * 0.025f)
    )
    // Keyboard base
    val base = Path().apply {
        moveTo(w * 0.14f, h * 0.67f)
        lineTo(w * 0.86f, h * 0.67f)
        lineTo(w * 0.92f, h * 0.78f)
        lineTo(w * 0.08f, h * 0.78f)
        close()
    }
    drawPath(base, Color(0xFFCBD5E1))
    drawRoundRect(Color(0xFF64748B), Offset(w * 0.42f, h * 0.71f), Size(w * 0.16f, h * 0.04f), CornerRadius(w * 0.015f, w * 0.015f))
}

private fun DrawScope.drawMonitor(withTower: Boolean) {
    val w = size.width; val h = size.height
    val mLeft = if (withTower) 0.10f else 0.14f
    val mW = if (withTower) 0.56f else 0.72f
    drawRoundRect(Color(0xFF1E293B), Offset(w * mLeft, h * 0.18f), Size(w * mW, h * 0.46f), CornerRadius(w * 0.05f, w * 0.05f))
    drawRoundRect(
        brush = Brush.linearGradient(listOf(Color(0xFF22D3EE), Color(0xFF2563EB))),
        topLeft = Offset(w * (mLeft + 0.04f), h * 0.22f),
        size = Size(w * (mW - 0.08f), h * 0.36f),
        cornerRadius = CornerRadius(w * 0.025f, w * 0.025f)
    )
    val cx = w * (mLeft + mW / 2f)
    drawRect(Color(0xFF64748B), Offset(cx - w * 0.05f, h * 0.64f), Size(w * 0.10f, h * 0.11f))
    drawRoundRect(Color(0xFF475569), Offset(cx - w * 0.16f, h * 0.74f), Size(w * 0.32f, h * 0.06f), CornerRadius(w * 0.03f, w * 0.03f))
    if (withTower) {
        drawRoundRect(Color(0xFF334155), Offset(w * 0.71f, h * 0.24f), Size(w * 0.20f, h * 0.56f), CornerRadius(w * 0.04f, w * 0.04f))
        drawCircle(Color(0xFF4ADE80), w * 0.025f, Offset(w * 0.81f, h * 0.35f))
        drawRect(Color(0xFF64748B), Offset(w * 0.75f, h * 0.46f), Size(w * 0.12f, h * 0.04f))
        drawRect(Color(0xFF64748B), Offset(w * 0.75f, h * 0.54f), Size(w * 0.12f, h * 0.04f))
    }
}

private fun DrawScope.drawKeyboard() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF334155), Offset(w * 0.08f, h * 0.30f), Size(w * 0.84f, h * 0.40f), CornerRadius(w * 0.06f, w * 0.06f))
    for (r in 0..2) {
        val count = if (r == 2) 5 else 7
        for (c in 0 until count) {
            val kx = w * (0.14f + c * 0.105f)
            val ky = h * (0.36f + r * 0.10f)
            val kw = if (r == 2 && c == 2) w * 0.28f else w * 0.08f
            val adjX = if (r == 2 && c > 2) kx + w * 0.20f else kx
            drawRoundRect(Color(0xFFE2E8F0), Offset(adjX, ky), Size(kw, h * 0.07f), CornerRadius(w * 0.015f, w * 0.015f))
        }
    }
}

private fun DrawScope.drawComputerMouse() {
    val w = size.width; val h = size.height
    // Cord
    val cord = Path().apply {
        moveTo(w * 0.50f, h * 0.22f)
        cubicTo(w * 0.50f, h * 0.10f, w * 0.66f, h * 0.14f, w * 0.66f, h * 0.08f)
    }
    drawPath(cord, Color(0xFF64748B), style = Stroke(w * 0.03f, cap = StrokeCap.Round))
    drawRoundRect(
        brush = Brush.linearGradient(listOf(Color(0xFFF8FAFC), Color(0xFFCBD5E1))),
        topLeft = Offset(w * 0.30f, h * 0.22f),
        size = Size(w * 0.40f, h * 0.60f),
        cornerRadius = CornerRadius(w * 0.20f, w * 0.20f)
    )
    drawLine(Color(0xFF94A3B8), Offset(w * 0.30f, h * 0.46f), Offset(w * 0.70f, h * 0.46f), w * 0.02f)
    drawLine(Color(0xFF94A3B8), Offset(w * 0.50f, h * 0.22f), Offset(w * 0.50f, h * 0.46f), w * 0.02f)
    // Scroll wheel
    drawRoundRect(Color(0xFF3B82F6), Offset(w * 0.47f, h * 0.30f), Size(w * 0.06f, h * 0.12f), CornerRadius(w * 0.03f, w * 0.03f))
}

private fun DrawScope.drawHeadphones() {
    val w = size.width; val h = size.height
    drawArc(Color(0xFF334155), 180f, 180f, false, Offset(w * 0.18f, h * 0.16f), Size(w * 0.64f, h * 0.64f), style = Stroke(w * 0.075f, cap = StrokeCap.Round))
    // Ear cups
    drawRoundRect(Color(0xFF6366F1), Offset(w * 0.12f, h * 0.46f), Size(w * 0.18f, h * 0.32f), CornerRadius(w * 0.08f, w * 0.08f))
    drawRoundRect(Color(0xFF6366F1), Offset(w * 0.70f, h * 0.46f), Size(w * 0.18f, h * 0.32f), CornerRadius(w * 0.08f, w * 0.08f))
    drawRoundRect(Color(0xFF1E293B), Offset(w * 0.24f, h * 0.48f), Size(w * 0.08f, h * 0.28f), CornerRadius(w * 0.04f, w * 0.04f))
    drawRoundRect(Color(0xFF1E293B), Offset(w * 0.68f, h * 0.48f), Size(w * 0.08f, h * 0.28f), CornerRadius(w * 0.04f, w * 0.04f))
}

private fun DrawScope.drawEarbuds() {
    val w = size.width; val h = size.height
    // Left bud
    drawCircle(Color(0xFFF8FAFC), w * 0.12f, Offset(w * 0.34f, h * 0.38f))
    drawRoundRect(Color(0xFFE2E8F0), Offset(w * 0.32f, h * 0.46f), Size(w * 0.075f, h * 0.30f), CornerRadius(w * 0.04f, w * 0.04f))
    drawCircle(Color(0xFF334155), w * 0.035f, Offset(w * 0.28f, h * 0.38f))
    // Right bud
    drawCircle(Color(0xFFF8FAFC), w * 0.12f, Offset(w * 0.66f, h * 0.38f))
    drawRoundRect(Color(0xFFE2E8F0), Offset(w * 0.605f, h * 0.46f), Size(w * 0.075f, h * 0.30f), CornerRadius(w * 0.04f, w * 0.04f))
    drawCircle(Color(0xFF334155), w * 0.035f, Offset(w * 0.72f, h * 0.38f))
}

private fun DrawScope.drawSpeaker() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF1E293B), Offset(w * 0.24f, h * 0.14f), Size(w * 0.52f, h * 0.72f), CornerRadius(w * 0.07f, w * 0.07f))
    // Tweeter
    drawCircle(Color(0xFF475569), w * 0.09f, Offset(w * 0.50f, h * 0.30f))
    drawCircle(Color(0xFF94A3B8), w * 0.04f, Offset(w * 0.50f, h * 0.30f))
    // Woofer cone
    drawCircle(Color(0xFF475569), w * 0.18f, Offset(w * 0.50f, h * 0.62f))
    drawCircle(Color(0xFF0F172A), w * 0.12f, Offset(w * 0.50f, h * 0.62f))
    drawCircle(Color(0xFF38BDF8), w * 0.055f, Offset(w * 0.50f, h * 0.62f))
}

private fun DrawScope.drawCamera() {
    val w = size.width; val h = size.height
    // Top viewfinder bump
    drawRoundRect(Color(0xFF334155), Offset(w * 0.34f, h * 0.22f), Size(w * 0.32f, h * 0.14f), CornerRadius(w * 0.04f, w * 0.04f))
    // Shutter button
    drawRoundRect(Color(0xFFEF4444), Offset(w * 0.70f, h * 0.25f), Size(w * 0.10f, h * 0.06f), CornerRadius(w * 0.02f, w * 0.02f))
    // Camera body
    drawRoundRect(Color(0xFF1E293B), Offset(w * 0.12f, h * 0.30f), Size(w * 0.76f, h * 0.48f), CornerRadius(w * 0.08f, w * 0.08f))
    // Flash
    drawCircle(Color(0xFFFEF08A), w * 0.035f, Offset(w * 0.76f, h * 0.40f))
    // Multi-ring lens
    val lc = Offset(w * 0.50f, h * 0.54f)
    drawCircle(Color(0xFF64748B), w * 0.18f, lc)
    drawCircle(Color(0xFF0F172A), w * 0.14f, lc)
    drawCircle(Brush.radialGradient(listOf(Color(0xFF38BDF8), Color(0xFF1E3A8A)), Offset(w * 0.46f, h * 0.50f), w * 0.11f), w * 0.10f, lc)
    drawCircle(Color.White.copy(alpha = 0.7f), w * 0.028f, Offset(w * 0.46f, h * 0.49f))
}

private fun DrawScope.drawSmartwatch() {
    val w = size.width; val h = size.height
    // Bands
    drawRoundRect(Color(0xFF38BDF8), Offset(w * 0.36f, h * 0.10f), Size(w * 0.28f, h * 0.80f), CornerRadius(w * 0.06f, w * 0.06f))
    // Watch case
    drawRoundRect(Color(0xFF1E293B), Offset(w * 0.26f, h * 0.28f), Size(w * 0.48f, h * 0.44f), CornerRadius(w * 0.11f, w * 0.11f))
    // Digital Crown
    drawRoundRect(Color(0xFF94A3B8), Offset(w * 0.74f, h * 0.40f), Size(w * 0.05f, h * 0.11f), CornerRadius(w * 0.02f, w * 0.02f))
    // Activity rings on OLED display
    val c = Offset(w * 0.50f, h * 0.50f)
    drawCircle(Color(0xFF0F172A), w * 0.17f, c)
    drawArc(Color(0xFFEF4444), -90f, 270f, false, Offset(w * 0.36f, h * 0.36f), Size(w * 0.28f, h * 0.28f), style = Stroke(w * 0.032f, cap = StrokeCap.Round))
    drawArc(Color(0xFF4ADE80), -90f, 210f, false, Offset(w * 0.41f, h * 0.41f), Size(w * 0.18f, h * 0.18f), style = Stroke(w * 0.032f, cap = StrokeCap.Round))
}

private fun DrawScope.drawPrinter() {
    val w = size.width; val h = size.height
    // Top paper input tray
    drawRoundRect(Color(0xFFF8FAFC), Offset(w * 0.28f, h * 0.14f), Size(w * 0.44f, h * 0.24f), CornerRadius(w * 0.02f, w * 0.02f))
    drawRoundRect(Color(0xFFCBD5E1), Offset(w * 0.28f, h * 0.14f), Size(w * 0.44f, h * 0.24f), CornerRadius(w * 0.02f, w * 0.02f), style = Stroke(w * 0.02f))
    // Printer body
    drawRoundRect(Color(0xFF475569), Offset(w * 0.14f, h * 0.34f), Size(w * 0.72f, h * 0.34f), CornerRadius(w * 0.06f, w * 0.06f))
    drawCircle(Color(0xFF4ADE80), w * 0.03f, Offset(w * 0.76f, h * 0.44f))
    // Printed sheet coming out bottom
    drawRoundRect(Color(0xFFF8FAFC), Offset(w * 0.28f, h * 0.56f), Size(w * 0.44f, h * 0.28f), CornerRadius(w * 0.02f, w * 0.02f))
    drawRoundRect(Color(0xFFCBD5E1), Offset(w * 0.28f, h * 0.56f), Size(w * 0.44f, h * 0.28f), CornerRadius(w * 0.02f, w * 0.02f), style = Stroke(w * 0.02f))
    drawLine(Color(0xFF64748B), Offset(w * 0.36f, h * 0.66f), Offset(w * 0.64f, h * 0.66f), w * 0.022f, StrokeCap.Round)
    drawLine(Color(0xFF64748B), Offset(w * 0.36f, h * 0.74f), Offset(w * 0.56f, h * 0.74f), w * 0.022f, StrokeCap.Round)
}

private fun DrawScope.drawScanner() {
    val w = size.width; val h = size.height
    // Open angled lid
    val lid = Path().apply {
        moveTo(w * 0.16f, h * 0.52f)
        lineTo(w * 0.26f, h * 0.18f)
        lineTo(w * 0.84f, h * 0.26f)
        lineTo(w * 0.76f, h * 0.52f)
        close()
    }
    drawPath(lid, Color(0xFF64748B))
    // Flatbed base
    drawRoundRect(Color(0xFF1E293B), Offset(w * 0.12f, h * 0.52f), Size(w * 0.76f, h * 0.24f), CornerRadius(w * 0.04f, w * 0.04f))
    // Glowing green scan beam
    drawLine(Color(0xFF4ADE80), Offset(w * 0.20f, h * 0.56f), Offset(w * 0.80f, h * 0.56f), w * 0.035f, StrokeCap.Round)
}

private fun DrawScope.drawWifiRouter() {
    val w = size.width; val h = size.height
    // Two antennas
    drawLine(Color(0xFF334155), Offset(w * 0.26f, h * 0.54f), Offset(w * 0.22f, h * 0.22f), w * 0.045f, StrokeCap.Round)
    drawLine(Color(0xFF334155), Offset(w * 0.74f, h * 0.54f), Offset(w * 0.78f, h * 0.22f), w * 0.045f, StrokeCap.Round)
    // Wi-Fi arcs between antennas
    drawArc(Color(0xFF38BDF8), 225f, 90f, false, Offset(w * 0.36f, h * 0.28f), Size(w * 0.28f, h * 0.28f), style = Stroke(w * 0.035f, cap = StrokeCap.Round))
    drawArc(Color(0xFF0EA5E9), 225f, 90f, false, Offset(w * 0.28f, h * 0.18f), Size(w * 0.44f, h * 0.44f), style = Stroke(w * 0.035f, cap = StrokeCap.Round))
    // Router box
    drawRoundRect(Color(0xFF1E293B), Offset(w * 0.14f, h * 0.54f), Size(w * 0.72f, h * 0.22f), CornerRadius(w * 0.05f, w * 0.05f))
    // Status LEDs
    drawCircle(Color(0xFF4ADE80), w * 0.028f, Offset(w * 0.28f, h * 0.65f))
    drawCircle(Color(0xFF4ADE80), w * 0.028f, Offset(w * 0.38f, h * 0.65f))
    drawCircle(Color(0xFF38BDF8), w * 0.028f, Offset(w * 0.48f, h * 0.65f))
}

private fun DrawScope.drawUsbDrive() {
    val w = size.width; val h = size.height
    // Metal USB plug
    drawRoundRect(Color(0xFFCBD5E1), Offset(w * 0.38f, h * 0.14f), Size(w * 0.24f, h * 0.20f), CornerRadius(w * 0.02f, w * 0.02f))
    drawRect(Color(0xFF475569), Offset(w * 0.42f, h * 0.20f), Size(w * 0.055f, h * 0.06f))
    drawRect(Color(0xFF475569), Offset(w * 0.525f, h * 0.20f), Size(w * 0.055f, h * 0.06f))
    // Body
    drawRoundRect(
        brush = Brush.linearGradient(listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8))),
        topLeft = Offset(w * 0.30f, h * 0.32f),
        size = Size(w * 0.40f, h * 0.52f),
        cornerRadius = CornerRadius(w * 0.07f, w * 0.07f)
    )
    drawCircle(Color(0xFFDBEAFE), w * 0.045f, Offset(w * 0.50f, h * 0.74f))
}

private fun DrawScope.drawCharger() {
    val w = size.width; val h = size.height
    // Prongs
    drawRoundRect(Color(0xFF94A3B8), Offset(w * 0.38f, h * 0.12f), Size(w * 0.06f, h * 0.16f), CornerRadius(w * 0.02f, w * 0.02f))
    drawRoundRect(Color(0xFF94A3B8), Offset(w * 0.56f, h * 0.12f), Size(w * 0.06f, h * 0.16f), CornerRadius(w * 0.02f, w * 0.02f))
    // White adapter block
    drawRoundRect(Color(0xFFF8FAFC), Offset(w * 0.30f, h * 0.26f), Size(w * 0.40f, h * 0.34f), CornerRadius(w * 0.07f, w * 0.07f))
    drawRoundRect(Color(0xFFCBD5E1), Offset(w * 0.30f, h * 0.26f), Size(w * 0.40f, h * 0.34f), CornerRadius(w * 0.07f, w * 0.07f), style = Stroke(w * 0.025f))
    // Lightning bolt icon
    val bolt = Path().apply {
        moveTo(w * 0.52f, h * 0.33f)
        lineTo(w * 0.44f, h * 0.44f)
        lineTo(w * 0.50f, h * 0.44f)
        lineTo(w * 0.47f, h * 0.53f)
        lineTo(w * 0.56f, h * 0.42f)
        lineTo(w * 0.50f, h * 0.42f)
        close()
    }
    drawPath(bolt, Color(0xFF22C55E))
    // Cord down
    drawLine(Color(0xFF64748B), Offset(w * 0.50f, h * 0.60f), Offset(w * 0.50f, h * 0.84f), w * 0.055f, StrokeCap.Round)
}

private fun DrawScope.drawBattery() {
    val w = size.width; val h = size.height
    // Positive terminal cap
    drawRoundRect(Color(0xFF94A3B8), Offset(w * 0.40f, h * 0.14f), Size(w * 0.20f, h * 0.08f), CornerRadius(w * 0.025f, w * 0.025f))
    // Shell
    drawRoundRect(Color(0xFF1E293B), Offset(w * 0.28f, h * 0.21f), Size(w * 0.44f, h * 0.64f), CornerRadius(w * 0.06f, w * 0.06f))
    // 3 green charge bars
    for (i in 0..2) {
        drawRoundRect(Color(0xFF4ADE80), Offset(w * 0.34f, h * (0.31f + i * 0.17f)), Size(w * 0.32f, h * 0.12f), CornerRadius(w * 0.025f, w * 0.025f))
    }
}

private fun DrawScope.drawMicrophone() {
    val w = size.width; val h = size.height
    // Mic capsule
    drawRoundRect(
        brush = Brush.linearGradient(listOf(Color(0xFF94A3B8), Color(0xFF475569))),
        topLeft = Offset(w * 0.36f, h * 0.16f),
        size = Size(w * 0.28f, h * 0.40f),
        cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
    )
    // Grille lines
    for (i in 0..2) {
        val y = h * (0.26f + i * 0.07f)
        drawLine(Color(0xFF1E293B), Offset(w * 0.39f, y), Offset(w * 0.61f, y), w * 0.02f, StrokeCap.Round)
    }
    // U-stand
    drawArc(Color(0xFF334155), 0f, 180f, false, Offset(w * 0.28f, h * 0.32f), Size(w * 0.44f, h * 0.36f), style = Stroke(w * 0.045f, cap = StrokeCap.Round))
    drawLine(Color(0xFF334155), Offset(w * 0.50f, h * 0.68f), Offset(w * 0.50f, h * 0.82f), w * 0.045f)
    drawLine(Color(0xFF334155), Offset(w * 0.34f, h * 0.82f), Offset(w * 0.66f, h * 0.82f), w * 0.055f, StrokeCap.Round)
}

private fun DrawScope.drawGamepad() {
    val w = size.width; val h = size.height
    // Grips
    drawOval(Color(0xFF334155), Offset(w * 0.10f, h * 0.34f), Size(w * 0.28f, h * 0.44f))
    drawOval(Color(0xFF334155), Offset(w * 0.62f, h * 0.34f), Size(w * 0.28f, h * 0.44f))
    // Center bridge
    drawRoundRect(Color(0xFF475569), Offset(w * 0.20f, h * 0.32f), Size(w * 0.60f, h * 0.32f), CornerRadius(w * 0.12f, w * 0.12f))
    // D-pad on left
    drawLine(Color(0xFFE2E8F0), Offset(w * 0.25f, h * 0.48f), Offset(w * 0.39f, h * 0.48f), w * 0.045f, StrokeCap.Round)
    drawLine(Color(0xFFE2E8F0), Offset(w * 0.32f, h * 0.41f), Offset(w * 0.32f, h * 0.55f), w * 0.045f, StrokeCap.Round)
    // Colored face buttons on right
    drawCircle(Color(0xFF22C55E), w * 0.036f, Offset(w * 0.68f, h * 0.42f))
    drawCircle(Color(0xFFEF4444), w * 0.036f, Offset(w * 0.75f, h * 0.48f))
    drawCircle(Color(0xFF3B82F6), w * 0.036f, Offset(w * 0.68f, h * 0.54f))
    drawCircle(Color(0xFFFACC15), w * 0.036f, Offset(w * 0.61f, h * 0.48f))
}

/* ==================== BASIC SCIENCE & PLANETS ==================== */

private fun DrawScope.drawRockyPlanet(light: Color, dark: Color, crater: Color, radiusF: Float, craters: Boolean = true, iceCap: Boolean = false) {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)
    val r = w * radiusF
    drawCircle(Brush.radialGradient(listOf(light, dark), Offset(w * 0.38f, h * 0.38f), r * 1.4f), r, c)
    if (craters) {
        drawCircle(crater.copy(alpha = 0.55f), r * 0.22f, Offset(c.x - r * 0.30f, c.y - r * 0.15f))
        drawCircle(crater.copy(alpha = 0.50f), r * 0.16f, Offset(c.x + r * 0.32f, c.y + r * 0.22f))
        drawCircle(crater.copy(alpha = 0.45f), r * 0.11f, Offset(c.x + r * 0.10f, c.y - r * 0.42f))
    }
    if (iceCap) {
        drawOval(Color.White.copy(alpha = 0.85f), Offset(c.x - r * 0.35f, c.y - r * 0.92f), Size(r * 0.70f, r * 0.22f))
    }
}

private fun DrawScope.drawBandedPlanet(light: Color, dark: Color, band: Color, radiusF: Float) {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)
    val r = w * radiusF
    drawCircle(Brush.radialGradient(listOf(light, dark), Offset(w * 0.38f, h * 0.38f), r * 1.4f), r, c)
    drawLine(band.copy(alpha = 0.45f), Offset(c.x - r * 0.82f, c.y - r * 0.25f), Offset(c.x + r * 0.82f, c.y - r * 0.25f), r * 0.16f, StrokeCap.Round)
    drawLine(dark.copy(alpha = 0.4f), Offset(c.x - r * 0.88f, c.y + r * 0.16f), Offset(c.x + r * 0.88f, c.y + r * 0.16f), r * 0.14f, StrokeCap.Round)
}

private fun DrawScope.drawEarthPlanet() {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)
    val r = w * 0.32f
    drawCircle(Brush.radialGradient(listOf(Color(0xFF38BDF8), Color(0xFF1D4ED8)), Offset(w * 0.38f, h * 0.38f), r * 1.4f), r, c)
    drawOval(Color(0xFF4ADE80), Offset(w * 0.28f, h * 0.30f), Size(w * 0.22f, h * 0.20f))
    drawOval(Color(0xFF22C55E), Offset(w * 0.48f, h * 0.45f), Size(w * 0.24f, h * 0.22f))
    drawOval(Color(0xFF86EFAC), Offset(w * 0.34f, h * 0.58f), Size(w * 0.14f, h * 0.14f))
    // White cloud swirl
    drawLine(Color.White.copy(alpha = 0.8f), Offset(w * 0.42f, h * 0.33f), Offset(w * 0.64f, h * 0.33f), w * 0.038f, StrokeCap.Round)
    drawLine(Color.White.copy(alpha = 0.7f), Offset(w * 0.27f, h * 0.55f), Offset(w * 0.45f, h * 0.55f), w * 0.032f, StrokeCap.Round)
}

private fun DrawScope.drawJupiterPlanet() {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)
    val r = w * 0.35f
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFED7AA), Color(0xFFC2410C)), Offset(w * 0.40f, h * 0.38f), r * 1.4f), r, c)
    drawLine(Color(0xFF9A3412).copy(alpha = 0.6f), Offset(c.x - r * 0.84f, c.y - r * 0.34f), Offset(c.x + r * 0.84f, c.y - r * 0.34f), r * 0.15f, StrokeCap.Round)
    drawLine(Color(0xFFFFF7ED).copy(alpha = 0.65f), Offset(c.x - r * 0.92f, c.y - r * 0.04f), Offset(c.x + r * 0.92f, c.y - r * 0.04f), r * 0.16f, StrokeCap.Round)
    drawLine(Color(0xFFEA580C).copy(alpha = 0.55f), Offset(c.x - r * 0.84f, c.y + r * 0.30f), Offset(c.x + r * 0.84f, c.y + r * 0.30f), r * 0.15f, StrokeCap.Round)
    // Great Red Spot
    drawOval(Color(0xFFDC2626), Offset(c.x + r * 0.10f, c.y + r * 0.16f), Size(r * 0.44f, r * 0.28f))
}

private fun DrawScope.drawRingedPlanet(light: Color, dark: Color, ringColor: Color, tiltDeg: Float) {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)
    rotate(tiltDeg, c) {
        // Back ring half
        drawArc(ringColor.copy(alpha = 0.7f), 180f, 180f, false, Offset(w * 0.08f, h * 0.38f), Size(w * 0.84f, h * 0.24f), style = Stroke(w * 0.065f))
        // Planet sphere
        drawCircle(Brush.radialGradient(listOf(light, dark), Offset(w * 0.40f, h * 0.38f), w * 0.32f), w * 0.24f, c)
        // Front ring half
        drawArc(ringColor, 0f, 180f, false, Offset(w * 0.08f, h * 0.38f), Size(w * 0.84f, h * 0.24f), style = Stroke(w * 0.065f))
    }
}

private fun DrawScope.drawMoonFull() {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFEF9C3), Color(0xFFCBD5E1)), Offset(w * 0.38f, h * 0.38f), w * 0.40f), w * 0.32f, c)
    drawCircle(Color(0xFF94A3B8).copy(alpha = 0.45f), w * 0.08f, Offset(w * 0.38f, h * 0.40f))
    drawCircle(Color(0xFF94A3B8).copy(alpha = 0.40f), w * 0.06f, Offset(w * 0.60f, h * 0.56f))
    drawCircle(Color(0xFF94A3B8).copy(alpha = 0.35f), w * 0.045f, Offset(w * 0.56f, h * 0.34f))
}

private fun DrawScope.drawSolarSystem() {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)
    // Dark space backdrop circle
    drawCircle(Color(0xFF0F172A), w * 0.42f, c)
    // Orbits
    drawCircle(Color(0xFF475569), w * 0.19f, c, style = Stroke(w * 0.014f))
    drawCircle(Color(0xFF475569), w * 0.28f, c, style = Stroke(w * 0.014f))
    drawCircle(Color(0xFF475569), w * 0.36f, c, style = Stroke(w * 0.014f))
    // Glowing Sun at center
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFEF08A), Color(0xFFF97316)), c, w * 0.12f), w * 0.11f, c)
    // Orbiting planets
    drawCircle(Color(0xFF38BDF8), w * 0.045f, Offset(w * 0.69f, h * 0.50f))
    drawCircle(Color(0xFFEF4444), w * 0.038f, Offset(w * 0.31f, h * 0.30f))
    drawCircle(Color(0xFFFDE047), w * 0.055f, Offset(w * 0.34f, h * 0.80f))
}

private fun DrawScope.drawMagnet() {
    val w = size.width; val h = size.height
    // Red horseshoe U-shape
    drawArc(Color(0xFFEF4444), 180f, 180f, false, Offset(w * 0.22f, h * 0.18f), Size(w * 0.56f, h * 0.56f), style = Stroke(w * 0.13f, cap = StrokeCap.Butt))
    drawRect(Color(0xFFEF4444), Offset(w * 0.155f, h * 0.46f), Size(w * 0.13f, h * 0.20f))
    drawRect(Color(0xFFEF4444), Offset(w * 0.715f, h * 0.46f), Size(w * 0.13f, h * 0.20f))
    // Silver poles
    drawRect(Color(0xFFE2E8F0), Offset(w * 0.155f, h * 0.66f), Size(w * 0.13f, h * 0.14f))
    drawRect(Color(0xFFE2E8F0), Offset(w * 0.715f, h * 0.66f), Size(w * 0.13f, h * 0.14f))
    // Electric sparks underneath
    drawLine(Color(0xFFFACC15), Offset(w * 0.42f, h * 0.78f), Offset(w * 0.58f, h * 0.78f), w * 0.028f, StrokeCap.Round)
}

private fun DrawScope.drawMicroscope() {
    val w = size.width; val h = size.height
    // Base
    drawRoundRect(Color(0xFF334155), Offset(w * 0.20f, h * 0.76f), Size(w * 0.60f, h * 0.10f), CornerRadius(w * 0.04f, w * 0.04f))
    // Curved arm
    drawArc(Color(0xFF64748B), -90f, 180f, false, Offset(w * 0.38f, h * 0.28f), Size(w * 0.34f, h * 0.48f), style = Stroke(w * 0.07f, cap = StrokeCap.Round))
    // Stage platform
    drawRect(Color(0xFF1E293B), Offset(w * 0.24f, h * 0.60f), Size(w * 0.34f, h * 0.055f))
    // Slanted optical tube
    rotate(22f, Offset(w * 0.44f, h * 0.36f)) {
        drawRoundRect(Color(0xFF38BDF8), Offset(w * 0.38f, h * 0.14f), Size(w * 0.13f, h * 0.36f), CornerRadius(w * 0.03f, w * 0.03f))
        drawRect(Color(0xFF0F172A), Offset(w * 0.40f, h * 0.48f), Size(w * 0.09f, h * 0.07f))
    }
    // Focus knob
    drawCircle(Color(0xFFFACC15), w * 0.05f, Offset(w * 0.66f, h * 0.48f))
}

private fun DrawScope.drawTelescope() {
    val w = size.width; val h = size.height
    // Tripod legs
    drawLine(Color(0xFF475569), Offset(w * 0.50f, h * 0.54f), Offset(w * 0.28f, h * 0.86f), w * 0.045f, StrokeCap.Round)
    drawLine(Color(0xFF475569), Offset(w * 0.50f, h * 0.54f), Offset(w * 0.72f, h * 0.86f), w * 0.045f, StrokeCap.Round)
    drawLine(Color(0xFF334155), Offset(w * 0.50f, h * 0.54f), Offset(w * 0.50f, h * 0.84f), w * 0.038f, StrokeCap.Round)
    // Tilted optical tube
    rotate(-28f, Offset(w * 0.50f, h * 0.42f)) {
        drawRoundRect(Color(0xFFE2E8F0), Offset(w * 0.18f, h * 0.34f), Size(w * 0.62f, h * 0.16f), CornerRadius(w * 0.04f, w * 0.04f))
        drawRoundRect(Color(0xFF3B82F6), Offset(w * 0.68f, h * 0.31f), Size(w * 0.16f, h * 0.22f), CornerRadius(w * 0.04f, w * 0.04f))
        drawRect(Color(0xFF1E293B), Offset(w * 0.12f, h * 0.38f), Size(w * 0.08f, h * 0.08f))
    }
    drawCircle(Color(0xFFFACC15), w * 0.045f, Offset(w * 0.50f, h * 0.52f))
}

private fun DrawScope.drawBeaker() {
    val w = size.width; val h = size.height
    // Glass flask body
    val flask = Path().apply {
        moveTo(w * 0.38f, h * 0.18f)
        lineTo(w * 0.62f, h * 0.18f)
        lineTo(w * 0.60f, h * 0.38f)
        lineTo(w * 0.80f, h * 0.78f)
        quadraticTo(w * 0.82f, h * 0.84f, w * 0.74f, h * 0.84f)
        lineTo(w * 0.26f, h * 0.84f)
        quadraticTo(w * 0.18f, h * 0.84f, w * 0.20f, h * 0.78f)
        lineTo(w * 0.40f, h * 0.38f)
        close()
    }
    drawPath(flask, Color(0xFFE0F2FE).copy(alpha = 0.75f))
    // Glowing green liquid inside
    val liq = Path().apply {
        moveTo(w * 0.32f, h * 0.56f)
        lineTo(w * 0.68f, h * 0.56f)
        lineTo(w * 0.78f, h * 0.79f)
        lineTo(w * 0.22f, h * 0.79f)
        close()
    }
    drawPath(liq, Brush.linearGradient(listOf(Color(0xFF4ADE80), Color(0xFF16A34A))))
    drawPath(flask, Color(0xFF38BDF8), style = Stroke(w * 0.032f, join = StrokeJoin.Round))
    // Bubbles
    drawCircle(Color.White.copy(alpha = 0.8f), w * 0.03f, Offset(w * 0.44f, h * 0.68f))
    drawCircle(Color.White.copy(alpha = 0.8f), w * 0.022f, Offset(w * 0.55f, h * 0.62f))
    drawCircle(Color(0xFF4ADE80), w * 0.028f, Offset(w * 0.50f, h * 0.46f))
}

private fun DrawScope.drawTestTube() {
    val w = size.width; val h = size.height
    rotate(28f, Offset(w * 0.5f, h * 0.5f)) {
        // Glass cylinder
        drawRoundRect(Color(0xFFE0F2FE), Offset(w * 0.40f, h * 0.16f), Size(w * 0.20f, h * 0.68f), CornerRadius(w * 0.10f, w * 0.10f))
        // Purple liquid bottom
        drawRoundRect(Color(0xFFA855F7), Offset(w * 0.42f, h * 0.46f), Size(w * 0.16f, h * 0.36f), CornerRadius(w * 0.08f, w * 0.08f))
        drawRoundRect(Color(0xFF38BDF8), Offset(w * 0.40f, h * 0.16f), Size(w * 0.20f, h * 0.68f), CornerRadius(w * 0.10f, w * 0.10f), style = Stroke(w * 0.03f))
        // Rim
        drawLine(Color(0xFF38BDF8), Offset(w * 0.36f, h * 0.16f), Offset(w * 0.64f, h * 0.16f), w * 0.045f, StrokeCap.Round)
    }
}

private fun DrawScope.drawAtom() {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)
    for (deg in listOf(0f, 60f, 120f)) {
        rotate(deg, c) {
            drawOval(Color(0xFF38BDF8), Offset(w * 0.12f, h * 0.34f), Size(w * 0.76f, h * 0.32f), style = Stroke(w * 0.032f))
        }
    }
    // Nucleus
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFDE047), Color(0xFFEF4444)), c, w * 0.12f), w * 0.10f, c)
    // Electrons
    drawCircle(Color(0xFF6366F1), w * 0.042f, Offset(w * 0.86f, h * 0.50f))
    drawCircle(Color(0xFF22C55E), w * 0.042f, Offset(w * 0.32f, h * 0.20f))
    drawCircle(Color(0xFFF472B6), w * 0.042f, Offset(w * 0.32f, h * 0.80f))
}

private fun DrawScope.drawDnaHelix() {
    val w = size.width; val h = size.height
    val steps = 8
    val s1 = Path()
    val s2 = Path()
    for (i in 0..steps) {
        val t = i.toFloat() / steps
        val y = h * (0.14f + t * 0.72f)
        val dx = sin(t * PI * 2.0).toFloat() * w * 0.20f
        val x1 = w * 0.50f + dx
        val x2 = w * 0.50f - dx
        if (i == 0) {
            s1.moveTo(x1, y); s2.moveTo(x2, y)
        } else {
            s1.lineTo(x1, y); s2.lineTo(x2, y)
        }
        if (i in 1 until steps) {
            val rungCol = if (i % 2 == 0) Color(0xFFFACC15) else Color(0xFF4ADE80)
            drawLine(rungCol, Offset(x1, y), Offset(x2, y), w * 0.032f, StrokeCap.Round)
        }
    }
    drawPath(s1, Color(0xFF3B82F6), style = Stroke(w * 0.055f, cap = StrokeCap.Round))
    drawPath(s2, Color(0xFFEC4899), style = Stroke(w * 0.055f, cap = StrokeCap.Round))
}

private fun DrawScope.drawLightPrism() {
    val w = size.width; val h = size.height
    // Incoming white ray
    drawLine(Color(0xFFE2E8F0), Offset(w * 0.06f, h * 0.54f), Offset(w * 0.40f, h * 0.46f), w * 0.04f, StrokeCap.Round)
    // Outgoing rainbow spectrum
    val rainbow = listOf(Color(0xFFEF4444), Color(0xFFF97316), Color(0xFFFACC15), Color(0xFF22C55E), Color(0xFF3B82F6), Color(0xFFA855F7))
    rainbow.forEachIndexed { i, col ->
        drawLine(col, Offset(w * 0.58f, h * (0.43f + i * 0.025f)), Offset(w * 0.94f, h * (0.34f + i * 0.075f)), w * 0.03f, StrokeCap.Round)
    }
    // Glass triangle
    val tri = Path().apply {
        moveTo(w * 0.50f, h * 0.18f)
        lineTo(w * 0.76f, h * 0.76f)
        lineTo(w * 0.24f, h * 0.76f)
        close()
    }
    drawPath(tri, Color(0xFFBAE6FD).copy(alpha = 0.72f))
    drawPath(tri, Color(0xFF0284C7), style = Stroke(w * 0.035f, join = StrokeJoin.Round))
}

private fun DrawScope.drawThermometer() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFFE2E8F0), Offset(w * 0.41f, h * 0.12f), Size(w * 0.18f, h * 0.60f), CornerRadius(w * 0.09f, w * 0.09f))
    drawCircle(Color(0xFFE2E8F0), w * 0.16f, Offset(w * 0.50f, h * 0.72f))
    // Red mercury column & bulb
    drawRoundRect(Color(0xFFEF4444), Offset(w * 0.46f, h * 0.30f), Size(w * 0.08f, h * 0.42f), CornerRadius(w * 0.04f, w * 0.04f))
    drawCircle(Color(0xFFEF4444), w * 0.11f, Offset(w * 0.50f, h * 0.72f))
    // Scale marks
    for (i in 0..4) {
        val y = h * (0.22f + i * 0.085f)
        drawLine(Color(0xFF475569), Offset(w * 0.62f, y), Offset(w * 0.70f, y), w * 0.024f, StrokeCap.Round)
    }
}

private fun DrawScope.drawFossil() {
    val w = size.width; val h = size.height
    // Stone slab
    drawOval(Color(0xFFD6C5B3), Offset(w * 0.12f, h * 0.18f), Size(w * 0.76f, h * 0.64f))
    drawOval(Color(0xFFA89078), Offset(w * 0.18f, h * 0.24f), Size(w * 0.64f, h * 0.52f))
    // Ammonite spiral shell inside rock
    val spiral = Path()
    val cx = w * 0.50f; val cy = h * 0.50f
    for (i in 0..42) {
        val a = i * 0.30
        val r = w * 0.006f * i
        val x = cx + (cos(a) * r).toFloat()
        val y = cy + (sin(a) * r).toFloat()
        if (i == 0) spiral.moveTo(x, y) else spiral.lineTo(x, y)
    }
    drawPath(spiral, Color(0xFFFEF3C7), style = Stroke(w * 0.048f, cap = StrokeCap.Round))
    drawPath(spiral, Color(0xFF78350F), style = Stroke(w * 0.016f, cap = StrokeCap.Round))
}

/* ==================== SPACE EXPLORATION & ASTRONOMY ==================== */

private fun DrawScope.drawAstronautHelmet() {
    val w = size.width; val h = size.height
    // Shoulders collar
    drawRoundRect(Color(0xFFE2E8F0), Offset(w * 0.20f, h * 0.68f), Size(w * 0.60f, h * 0.18f), CornerRadius(w * 0.09f, w * 0.09f))
    drawRect(Color(0xFFEF4444), Offset(w * 0.28f, h * 0.68f), Size(w * 0.44f, h * 0.055f))
    // Helmet dome
    drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFFCBD5E1)), Offset(w * 0.40f, h * 0.34f), w * 0.36f), w * 0.30f, Offset(w * 0.50f, h * 0.46f))
    // Gold reflective visor
    drawRoundRect(
        brush = Brush.linearGradient(listOf(Color(0xFFFDE047), Color(0xFFD97706))),
        topLeft = Offset(w * 0.29f, h * 0.31f),
        size = Size(w * 0.42f, h * 0.28f),
        cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
    )
    drawOval(Color.White.copy(alpha = 0.55f), Offset(w * 0.35f, h * 0.35f), Size(w * 0.14f, h * 0.08f))
}

private fun DrawScope.drawSpacesuitFull() {
    val w = size.width; val h = size.height
    // Backpack life-support unit
    drawRoundRect(Color(0xFF94A3B8), Offset(w * 0.28f, h * 0.34f), Size(w * 0.44f, h * 0.34f), CornerRadius(w * 0.06f, w * 0.06f))
    // Arms & legs
    drawRoundRect(Color(0xFFF1F5F9), Offset(w * 0.18f, h * 0.40f), Size(w * 0.14f, h * 0.26f), CornerRadius(w * 0.07f, w * 0.07f))
    drawRoundRect(Color(0xFFF1F5F9), Offset(w * 0.68f, h * 0.40f), Size(w * 0.14f, h * 0.26f), CornerRadius(w * 0.07f, w * 0.07f))
    drawRoundRect(Color(0xFFF1F5F9), Offset(w * 0.34f, h * 0.62f), Size(w * 0.13f, h * 0.24f), CornerRadius(w * 0.05f, w * 0.05f))
    drawRoundRect(Color(0xFFF1F5F9), Offset(w * 0.53f, h * 0.62f), Size(w * 0.13f, h * 0.24f), CornerRadius(w * 0.05f, w * 0.05f))
    // Torso
    drawRoundRect(Color.White, Offset(w * 0.32f, h * 0.36f), Size(w * 0.36f, h * 0.30f), CornerRadius(w * 0.08f, w * 0.08f))
    // Chest control module
    drawRoundRect(Color(0xFF334155), Offset(w * 0.40f, h * 0.44f), Size(w * 0.20f, h * 0.12f), CornerRadius(w * 0.025f, w * 0.025f))
    drawCircle(Color(0xFFEF4444), w * 0.025f, Offset(w * 0.46f, h * 0.50f))
    drawCircle(Color(0xFF38BDF8), w * 0.025f, Offset(w * 0.54f, h * 0.50f))
    // Helmet
    drawCircle(Color.White, w * 0.15f, Offset(w * 0.50f, h * 0.24f))
    drawRoundRect(Color(0xFF1E3A8A), Offset(w * 0.39f, h * 0.17f), Size(w * 0.22f, h * 0.14f), CornerRadius(w * 0.07f, w * 0.07f))
}

private fun DrawScope.drawSatellite() {
    val w = size.width; val h = size.height
    rotate(-28f, Offset(w * 0.5f, h * 0.5f)) {
        // Solar wings
        drawRoundRect(Color(0xFF2563EB), Offset(w * 0.08f, h * 0.38f), Size(w * 0.28f, h * 0.22f), CornerRadius(w * 0.02f, w * 0.02f))
        drawRoundRect(Color(0xFF2563EB), Offset(w * 0.64f, h * 0.38f), Size(w * 0.28f, h * 0.22f), CornerRadius(w * 0.02f, w * 0.02f))
        drawLine(Color(0xFF93C5FD), Offset(w * 0.22f, h * 0.38f), Offset(w * 0.22f, h * 0.60f), w * 0.015f)
        drawLine(Color(0xFF93C5FD), Offset(w * 0.78f, h * 0.38f), Offset(w * 0.78f, h * 0.60f), w * 0.015f)
        // Gold foil core
        drawRoundRect(Color(0xFFF59E0B), Offset(w * 0.38f, h * 0.34f), Size(w * 0.24f, h * 0.30f), CornerRadius(w * 0.04f, w * 0.04f))
        // Dish antenna
        drawArc(Color(0xFFE2E8F0), 0f, 180f, true, Offset(w * 0.40f, h * 0.60f), Size(w * 0.20f, h * 0.16f))
        drawLine(Color(0xFF94A3B8), Offset(w * 0.50f, h * 0.68f), Offset(w * 0.50f, h * 0.78f), w * 0.025f, StrokeCap.Round)
    }
}

private fun DrawScope.drawSpaceStation() {
    val w = size.width; val h = size.height
    // Main central truss beam
    drawLine(Color(0xFF94A3B8), Offset(w * 0.10f, h * 0.50f), Offset(w * 0.90f, h * 0.50f), w * 0.04f)
    // 4 pairs of huge amber solar arrays
    for (x in listOf(0.14f, 0.26f, 0.66f, 0.78f)) {
        drawRoundRect(Color(0xFFD97706), Offset(w * x, h * 0.18f), Size(w * 0.08f, h * 0.28f), CornerRadius(w * 0.015f, w * 0.015f))
        drawRoundRect(Color(0xFFD97706), Offset(w * x, h * 0.54f), Size(w * 0.08f, h * 0.28f), CornerRadius(w * 0.015f, w * 0.015f))
    }
    // White pressurized habitat modules
    drawRoundRect(Color(0xFFF8FAFC), Offset(w * 0.42f, h * 0.30f), Size(w * 0.16f, h * 0.40f), CornerRadius(w * 0.05f, w * 0.05f))
    drawRoundRect(Color(0xFFE2E8F0), Offset(w * 0.36f, h * 0.44f), Size(w * 0.28f, h * 0.12f), CornerRadius(w * 0.04f, w * 0.04f))
}

private fun DrawScope.drawMarsRover() {
    val w = size.width; val h = size.height
    // Camera mast
    drawLine(Color(0xFF94A3B8), Offset(w * 0.34f, h * 0.44f), Offset(w * 0.34f, h * 0.22f), w * 0.04f)
    drawRoundRect(Color(0xFFF8FAFC), Offset(w * 0.24f, h * 0.18f), Size(w * 0.20f, h * 0.11f), CornerRadius(w * 0.03f, w * 0.03f))
    drawCircle(Color(0xFF38BDF8), w * 0.032f, Offset(w * 0.30f, h * 0.235f))
    // Rover chassis
    drawRoundRect(Color(0xFFF59E0B), Offset(w * 0.22f, h * 0.44f), Size(w * 0.54f, h * 0.18f), CornerRadius(w * 0.04f, w * 0.04f))
    // Suspension & 3 wheels
    drawLine(Color(0xFF475569), Offset(w * 0.24f, h * 0.72f), Offset(w * 0.74f, h * 0.72f), w * 0.035f)
    for (wx in listOf(0.24f, 0.49f, 0.74f)) {
        drawCircle(Color(0xFF1E293B), w * 0.085f, Offset(w * wx, h * 0.74f))
        drawCircle(Color(0xFF94A3B8), w * 0.035f, Offset(w * wx, h * 0.74f))
    }
}

private fun DrawScope.drawComet() {
    val w = size.width; val h = size.height
    // Bright icy tail
    val tail = Path().apply {
        moveTo(w * 0.34f, h * 0.62f)
        lineTo(w * 0.88f, h * 0.14f)
        lineTo(w * 0.78f, h * 0.42f)
        lineTo(w * 0.40f, h * 0.72f)
        close()
    }
    drawPath(tail, Brush.linearGradient(listOf(Color(0xFF38BDF8), Color(0xFF38BDF8).copy(alpha = 0.08f))))
    // Glowing coma & icy core
    drawCircle(Color(0xFF7DD3FC).copy(alpha = 0.45f), w * 0.19f, Offset(w * 0.32f, h * 0.66f))
    drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFF0284C7)), Offset(w * 0.30f, h * 0.64f), w * 0.14f), w * 0.12f, Offset(w * 0.32f, h * 0.66f))
}

private fun DrawScope.drawAsteroid() {
    val w = size.width; val h = size.height
    val rock = Path().apply {
        moveTo(w * 0.30f, h * 0.24f)
        lineTo(w * 0.62f, h * 0.18f)
        lineTo(w * 0.82f, h * 0.38f)
        lineTo(w * 0.76f, h * 0.70f)
        lineTo(w * 0.46f, h * 0.82f)
        lineTo(w * 0.20f, h * 0.66f)
        lineTo(w * 0.18f, h * 0.40f)
        close()
    }
    drawPath(rock, Brush.linearGradient(listOf(Color(0xFFA8A29E), Color(0xFF57534E))))
    drawCircle(Color(0xFF44403C), w * 0.08f, Offset(w * 0.42f, h * 0.44f))
    drawCircle(Color(0xFF44403C), w * 0.055f, Offset(w * 0.62f, h * 0.56f))
    drawCircle(Color(0xFF44403C), w * 0.04f, Offset(w * 0.48f, h * 0.66f))
}

private fun DrawScope.drawMeteorShower() {
    val w = size.width; val h = size.height
    drawCircle(Color(0xFF0F172A), w * 0.42f, Offset(w * 0.50f, h * 0.50f))
    val streaks = listOf(Triple(0.28f, 0.48f, 0.26f), Triple(0.46f, 0.68f, 0.30f), Triple(0.56f, 0.42f, 0.20f))
    for ((x, y, len) in streaks) {
        drawLine(
            brush = Brush.linearGradient(listOf(Color(0xFFFDE047), Color(0xFFF97316).copy(alpha = 0.1f)), Offset(w * x, h * y), Offset(w * (x + len), h * (y - len))),
            start = Offset(w * x, h * y),
            end = Offset(w * (x + len), h * (y - len)),
            strokeWidth = w * 0.045f,
            cap = StrokeCap.Round
        )
        drawCircle(Color(0xFFFEF08A), w * 0.04f, Offset(w * x, h * y))
    }
}

private fun DrawScope.drawSpiralGalaxy() {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)
    drawCircle(Color(0xFF0F172A), w * 0.42f, c)
    for (arm in 0..1) {
        val path = Path()
        for (i in 0..24) {
            val a = i * 0.24 + arm * PI
            val r = w * 0.015f * i
            val x = c.x + (cos(a) * r).toFloat()
            val y = c.y + (sin(a) * r * 0.62f).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, Color(0xFFA855F7).copy(alpha = 0.85f), style = Stroke(w * 0.055f, cap = StrokeCap.Round))
        drawPath(path, Color(0xFF38BDF8).copy(alpha = 0.6f), style = Stroke(w * 0.022f, cap = StrokeCap.Round))
    }
    drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFFFDE047), Color.Transparent), c, w * 0.16f), w * 0.15f, c)
}

private fun DrawScope.drawNebulaCloud() {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)
    drawCircle(Color(0xFF0F172A), w * 0.42f, c)
    drawCircle(Brush.radialGradient(listOf(Color(0xFFEC4899).copy(alpha = 0.75f), Color.Transparent), Offset(w * 0.40f, h * 0.44f), w * 0.30f), w * 0.28f, Offset(w * 0.40f, h * 0.44f))
    drawCircle(Brush.radialGradient(listOf(Color(0xFF38BDF8).copy(alpha = 0.70f), Color.Transparent), Offset(w * 0.60f, h * 0.56f), w * 0.28f), w * 0.26f, Offset(w * 0.60f, h * 0.56f))
    drawCircle(Brush.radialGradient(listOf(Color(0xFFA855F7).copy(alpha = 0.65f), Color.Transparent), c, w * 0.24f), w * 0.22f, c)
    // Bright newborn stars
    for ((sx, sy) in listOf(0.36f to 0.38f, 0.58f to 0.44f, 0.48f to 0.62f, 0.64f to 0.60f)) {
        drawCircle(Color.White, w * 0.022f, Offset(w * sx, h * sy))
    }
}

private fun DrawScope.drawBlackHole() {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)
    // Glowing orange accretion halo
    drawCircle(Brush.radialGradient(listOf(Color(0xFFF97316), Color(0xFFEF4444).copy(alpha = 0.4f), Color.Transparent), c, w * 0.42f), w * 0.38f, c)
    rotate(-14f, c) {
        drawOval(Color(0xFFFDE047), Offset(w * 0.08f, h * 0.40f), Size(w * 0.84f, h * 0.20f), style = Stroke(w * 0.045f))
    }
    // Event horizon abyss
    drawCircle(Color(0xFF020617), w * 0.20f, c)
    drawCircle(Color(0xFFFACC15), w * 0.205f, c, style = Stroke(w * 0.018f))
}

private fun DrawScope.drawSolarEclipse() {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)
    drawCircle(Color(0xFF0F172A), w * 0.42f, c)
    // Solar corona glow
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFDE047), Color(0xFFF97316).copy(alpha = 0.5f), Color.Transparent), c, w * 0.36f), w * 0.34f, c)
    // Dark moon disk occluding the Sun
    drawCircle(Color(0xFF020617), w * 0.22f, c)
    // Diamond-ring flare
    drawCircle(Color.White, w * 0.045f, Offset(w * 0.66f, h * 0.34f))
}

private fun DrawScope.drawConstellation() {
    val w = size.width; val h = size.height
    drawCircle(Color(0xFF0F172A), w * 0.42f, Offset(w * 0.50f, h * 0.50f))
    val pts = listOf(
        Offset(w * 0.22f, h * 0.38f),
        Offset(w * 0.35f, h * 0.34f),
        Offset(w * 0.46f, h * 0.44f),
        Offset(w * 0.56f, h * 0.56f),
        Offset(w * 0.74f, h * 0.54f),
        Offset(w * 0.76f, h * 0.36f),
        Offset(w * 0.56f, h * 0.38f)
    )
    for (i in 0 until pts.lastIndex) {
        drawLine(Color(0xFF38BDF8).copy(alpha = 0.7f), pts[i], pts[i + 1], w * 0.018f)
    }
    drawLine(Color(0xFF38BDF8).copy(alpha = 0.7f), pts[6], pts[3], w * 0.018f)
    for (p in pts) {
        drawCircle(Color(0xFFFEF08A), w * 0.032f, p)
    }
}

private fun DrawScope.drawOrbitDiagram() {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)
    rotate(-22f, c) {
        drawOval(Color(0xFF38BDF8), Offset(w * 0.10f, h * 0.28f), Size(w * 0.80f, h * 0.44f), style = Stroke(w * 0.032f))
    }
    // Central planet
    drawCircle(Brush.radialGradient(listOf(Color(0xFF60A5FA), Color(0xFF1D4ED8)), Offset(w * 0.44f, h * 0.44f), w * 0.22f), w * 0.18f, c)
    // Orbiting moon/body
    drawCircle(Color(0xFFFACC15), w * 0.075f, Offset(w * 0.80f, h * 0.35f))
}

private fun DrawScope.drawCraterSurface() {
    val w = size.width; val h = size.height
    // Lunar horizon dome
    drawArc(Color(0xFFCBD5E1), 180f, 180f, true, Offset(w * 0.06f, h * 0.36f), Size(w * 0.88f, h * 0.84f))
    // Big prominent impact crater
    drawOval(Color(0xFF94A3B8), Offset(w * 0.26f, h * 0.50f), Size(w * 0.48f, h * 0.20f))
    drawOval(Color(0xFF64748B), Offset(w * 0.32f, h * 0.54f), Size(w * 0.36f, h * 0.13f))
    // Smaller craters
    drawOval(Color(0xFF94A3B8), Offset(w * 0.18f, h * 0.68f), Size(w * 0.16f, h * 0.08f))
    drawOval(Color(0xFF94A3B8), Offset(w * 0.68f, h * 0.66f), Size(w * 0.14f, h * 0.07f))
}

private fun DrawScope.drawLaunchpad() {
    val w = size.width; val h = size.height
    // Concrete pad
    drawRect(Color(0xFF475569), Offset(w * 0.12f, h * 0.76f), Size(w * 0.76f, h * 0.09f))
    // Red steel gantry tower
    drawRect(Color(0xFFEF4444), Offset(w * 0.24f, h * 0.22f), Size(w * 0.11f, h * 0.54f))
    drawLine(Color(0xFFFCA5A5), Offset(w * 0.35f, h * 0.34f), Offset(w * 0.52f, h * 0.34f), w * 0.032f)
    drawLine(Color(0xFFFCA5A5), Offset(w * 0.35f, h * 0.50f), Offset(w * 0.52f, h * 0.50f), w * 0.032f)
    // White rocket standing ready
    drawRoundRect(Color(0xFFF8FAFC), Offset(w * 0.52f, h * 0.26f), Size(w * 0.16f, h * 0.44f), CornerRadius(w * 0.08f, w * 0.08f))
    // Orange ignition plume
    drawOval(Color(0xFFF97316), Offset(w * 0.51f, h * 0.68f), Size(w * 0.18f, h * 0.12f))
    drawOval(Color(0xFFFDE047), Offset(w * 0.54f, h * 0.69f), Size(w * 0.12f, h * 0.08f))
}

private fun DrawScope.drawSupernova() {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)
    drawCircle(Color(0xFF0F172A), w * 0.42f, c)
    // Shockwave ring
    drawCircle(Color(0xFF38BDF8).copy(alpha = 0.65f), w * 0.33f, c, style = Stroke(w * 0.04f))
    // Starburst rays
    for (deg in 0 until 360 step 45) {
        val rad = deg * PI / 180.0
        val len = if (deg % 90 == 0) w * 0.34f else w * 0.22f
        drawLine(Color(0xFFFDE047), c, Offset(c.x + (cos(rad) * len).toFloat(), c.y + (sin(rad) * len).toFloat()), w * 0.032f, StrokeCap.Round)
    }
    drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFFF97316), Color.Transparent), c, w * 0.22f), w * 0.20f, c)
}

private fun DrawScope.drawExoplanet() {
    val w = size.width; val h = size.height
    // Distant glowing alien star
    drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFF38BDF8), Color.Transparent), Offset(w * 0.24f, h * 0.28f), w * 0.18f), w * 0.16f, Offset(w * 0.24f, h * 0.28f))
    // Exotic violet-teal world
    val c = Offset(w * 0.56f, h * 0.56f)
    drawCircle(Brush.radialGradient(listOf(Color(0xFF2DD4BF), Color(0xFF6D28D9)), Offset(w * 0.46f, h * 0.46f), w * 0.36f), w * 0.28f, c)
    // Thin glowing atmosphere rim
    drawCircle(Color(0xFF5EEAD4).copy(alpha = 0.7f), w * 0.285f, c, style = Stroke(w * 0.024f))
}
