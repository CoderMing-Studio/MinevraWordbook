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

internal val SECTION2_VISUAL_KEYS: Set<String> = setOf(
    // Pets & Farm Animals 1
    "cat", "dog", "cow", "pig", "sheep", "horse", "animal_chicken", "duck", "rabbit",
    "goat", "donkey", "rooster", "turkey", "hamster", "goldfish", "parrot", "mouse", "puppy", "kitten", "goose",
    // Wild & Sea Life 2
    "lion", "tiger", "elephant", "giraffe", "monkey", "bear", "zebra", "wolf", "fox",
    "deer", "panda", "kangaroo", "penguin", "whale", "dolphin", "shark", "octopus", "jellyfish", "crab", "seal",
    // Birds, Insects & Reptiles 3
    "eagle", "owl", "swan", "flamingo", "peacock", "butterfly", "bee", "ladybug", "ant",
    "spider", "dragonfly", "mosquito", "turtle", "frog", "snake", "crocodile", "lizard", "chameleon",
    // Weather & Seasons + Extreme
    "sun", "sunny", "rain", "snow", "cloud", "cloudy", "wind", "storm", "rainbow", "fog", "ice", "lightning",
    "spring", "summer", "autumn", "winter", "tornado", "hurricane", "flood", "drought",
    // Plants & Landscapes
    "tree", "flower", "rose", "sunflower", "tulip", "daisy", "cactus", "grass", "leaf", "palm", "pine", "bamboo",
    "mountain", "hill", "valley", "river", "lake", "ocean", "beach", "island", "forest", "desert", "volcano", "waterfall", "cave",
    // Vehicles & City Places + Directions
    "car", "bus", "train", "bicycle", "motorcycle", "airplane", "ship", "boat", "taxi", "truck",
    "subway", "tram", "helicopter", "scooter", "fire_truck", "rocket", "ferry",
    "school", "hospital", "library", "museum", "park", "bank", "hotel", "restaurant", "cafe", "cinema", "station", "bridge", "stadium", "bakery",
    "left", "right", "dir_straight", "turn", "crosswalk", "traffic_light", "roundabout", "map", "compass",
    // Time
    "morning", "noon", "evening", "night", "calendar", "midnight",
    // Basic Colors & Shapes + Nuanced Shades
    "red", "blue", "green", "yellow", "color_orange", "purple", "pink", "brown", "black", "white", "gray",
    "circle", "square", "triangle", "rectangle", "star", "diamond", "oval", "pentagon", "hexagon", "crescent",
    "crimson", "scarlet", "burgundy", "navy", "turquoise", "teal", "emerald", "olive",
    "amber", "gold", "silver", "ivory", "beige", "lavender", "indigo", "coral", "magenta", "charcoal",
    // Five Senses
    "sight", "hearing", "smell", "taste", "touch"
)

internal fun DrawScope.drawSection2Illustration(key: String): Boolean {
    when (key) {
        // ===== PETS & FARM ANIMALS =====
        "cat", "kitten" -> drawCuteAnimalFace(Color(0xFFFFA94D), Color(0xFFD9480F), ears = "pointed", whiskers = true)
        "dog", "puppy" -> drawCuteAnimalFace(Color(0xFFD9A066), Color(0xFF8D5524), ears = "floppy", snout = Color(0xFFFFF3E0))
        "cow" -> drawCuteAnimalFace(Color(0xFFF8F9FA), Color(0xFFDEE2E6), ears = "side", spots = Color(0xFF212529), snout = Color(0xFFFFC9C9), horns = true)
        "pig" -> drawCuteAnimalFace(Color(0xFFFFC9C9), Color(0xFFF783AC), ears = "pointed", snout = Color(0xFFF06595), pigNose = true)
        "sheep" -> drawSheep()
        "horse", "donkey" -> drawCuteAnimalFace(if (key == "horse") Color(0xFF9C5221) else Color(0xFF868E96), if (key == "horse") Color(0xFF5C3A21) else Color(0xFF495057), ears = "tall", snout = Color(0xFFE6C29F))
        "animal_chicken", "rooster", "turkey" -> drawBirdCute(if (key == "turkey") Color(0xFF8D5524) else Color.White, comb = Color(0xFFE03131), beak = Color(0xFFF59F00))
        "duck", "goose" -> drawBirdCute(if (key == "duck") Color(0xFFFFE066) else Color(0xFFF1F5F9), beak = Color(0xFFF76707))
        "rabbit" -> drawCuteAnimalFace(Color(0xFFF8F9FA), Color(0xFFE9ECEF), ears = "bunny", snout = Color(0xFFFFC9C9))
        "goat" -> drawCuteAnimalFace(Color(0xFFE9ECEF), Color(0xFFADB5BD), ears = "side", horns = true, beard = true)
        "hamster" -> drawCuteAnimalFace(Color(0xFFFFD8A8), Color(0xFFE8590C), ears = "round", cheeks = Color(0xFFFFC9C9))
        "mouse" -> drawCuteAnimalFace(Color(0xFFADB5BD), Color(0xFF6C757D), ears = "big_round", whiskers = true)
        "goldfish" -> drawFishColored(Color(0xFFFF922B), Color(0xFFF76707))
        "parrot" -> drawParrot()

        // ===== WILD & SEA ANIMALS =====
        "lion" -> drawLion()
        "tiger" -> drawCuteAnimalFace(Color(0xFFFF922B), Color(0xFFD9480F), ears = "round", stripes = Color(0xFF1E293B), snout = Color.White)
        "elephant" -> drawElephant()
        "giraffe" -> drawGiraffe()
        "monkey" -> drawCuteAnimalFace(Color(0xFF8D5524), Color(0xFF5C3A21), ears = "big_round", snout = Color(0xFFFFD8A8))
        "bear" -> drawCuteAnimalFace(Color(0xFF8D5524), Color(0xFF5C3A21), ears = "round", snout = Color(0xFFE6C29F))
        "panda" -> drawPanda()
        "zebra" -> drawCuteAnimalFace(Color.White, Color(0xFFE2E8F0), ears = "tall", stripes = Color(0xFF1E293B))
        "wolf" -> drawCuteAnimalFace(Color(0xFF94A3B8), Color(0xFF475569), ears = "pointed", snout = Color.White)
        "fox" -> drawCuteAnimalFace(Color(0xFFF76707), Color(0xFFC92A2A), ears = "pointed", snout = Color.White)
        "deer" -> drawDeer()
        "kangaroo" -> drawCuteAnimalFace(Color(0xFFD97706), Color(0xFF92400E), ears = "tall", snout = Color(0xFFFFE0B2))
        "penguin" -> drawPenguin()
        "whale" -> drawWhale()
        "dolphin" -> drawFishColored(Color(0xFF74C0FC), Color(0xFF1C7ED6))
        "shark" -> drawFishColored(Color(0xFF94A3B8), Color(0xFF475569), fin = true)
        "octopus" -> drawOctopus()
        "jellyfish" -> drawJellyfish()
        "crab" -> drawCrab()
        "seal" -> drawCuteAnimalFace(Color(0xFF94A3B8), Color(0xFF64748B), ears = "none", whiskers = true, snout = Color(0xFFE2E8F0))

        // ===== BIRDS, INSECTS & REPTILES =====
        "eagle" -> drawBirdCute(Color(0xFF5C3A21), headCol = Color.White, beak = Color(0xFFFACC15))
        "owl" -> drawOwl()
        "swan" -> drawBirdCute(Color.White, beak = Color(0xFFF76707))
        "flamingo" -> drawBirdCute(Color(0xFFF783AC), beak = Color(0xFF1E293B))
        "peacock" -> drawPeacock()
        "butterfly" -> drawButterfly()
        "bee" -> drawBee()
        "ladybug" -> drawLadybug()
        "ant" -> drawAnt()
        "spider" -> drawSpider()
        "dragonfly" -> drawDragonfly()
        "mosquito" -> drawDragonfly(Color(0xFF64748B))
        "turtle" -> drawTurtle()
        "frog" -> drawFrog()
        "snake" -> drawSnake()
        "crocodile" -> drawCrocodile()
        "lizard", "chameleon" -> drawLizard(if (key == "chameleon") Color(0xFF20C997) else Color(0xFF74B816))

        // ===== WEATHER & SEASONS =====
        "sun", "sunny", "summer" -> drawSun()
        "cloud", "cloudy" -> drawCloudScene(Color(0xFFE2E8F0), Color(0xFFCBD5E1))
        "rain" -> drawRainScene()
        "snow", "winter" -> drawSnowScene()
        "wind" -> drawWindScene()
        "storm", "lightning" -> drawStormScene()
        "rainbow" -> drawRainbowScene()
        "fog" -> drawFogScene()
        "ice" -> drawIceCube()
        "spring" -> drawFlowerScene(Color(0xFFF06595), Color(0xFFFFE066))
        "autumn" -> drawAutumnLeaf()
        "tornado", "hurricane" -> drawTornado()
        "flood" -> drawWavesScene(Color(0xFF228BE6), Color(0xFF1971C2))
        "drought" -> drawSun(cracked = true)

        // ===== PLANTS & LANDSCAPES =====
        "tree", "forest" -> drawTree(count = if (key == "forest") 3 else 1)
        "pine" -> drawPineTree()
        "palm" -> drawPalmTree()
        "bamboo" -> drawBamboo()
        "flower", "daisy" -> drawFlowerScene(Color.White, Color(0xFFFACC15))
        "rose" -> drawRose()
        "sunflower" -> drawFlowerScene(Color(0xFFFACC15), Color(0xFF5C3A21))
        "tulip" -> drawTulip()
        "cactus" -> drawCactus()
        "grass" -> drawGrass()
        "leaf" -> drawSingleLeaf()
        "mountain", "hill" -> drawMountainScene(tall = key == "mountain")
        "valley" -> drawValleyScene()
        "river", "lake", "ocean" -> drawWavesScene(Color(0xFF38BDF8), Color(0xFF0284C7))
        "beach" -> drawBeachScene()
        "island" -> drawIslandScene()
        "desert" -> drawDesertScene()
        "volcano" -> drawVolcanoScene()
        "waterfall" -> drawWaterfallScene()
        "cave" -> drawCaveScene()

        // ===== VEHICLES & CITY PLACES + DIRECTIONS =====
        "car", "taxi" -> drawCar(if (key == "taxi") Color(0xFFFACC15) else Color(0xFFE03131), taxiSign = key == "taxi")
        "bus" -> drawBus()
        "train", "subway", "tram" -> drawTrain(if (key == "tram") Color(0xFF40C057) else Color(0xFF228BE6))
        "bicycle" -> drawBicycle()
        "motorcycle", "scooter" -> drawBicycle(motor = true)
        "airplane" -> drawAirplane()
        "helicopter" -> drawHelicopter()
        "rocket" -> drawRocket()
        "ship", "boat", "ferry" -> drawShip()
        "truck", "fire_truck" -> drawTruck(if (key == "fire_truck") Color(0xFFE03131) else Color(0xFF339AF0))
        "school", "library", "museum", "bank", "hotel", "station" -> drawBuilding(
            when (key) {
                "school" -> Color(0xFFF59F00)
                "bank" -> Color(0xFF475569)
                "hotel" -> Color(0xFF7950F2)
                "museum" -> Color(0xFFD9A066)
                else -> Color(0xFF339AF0)
            }
        )
        "hospital" -> drawHospital()
        "park" -> drawTree(count = 2)
        "restaurant", "cafe", "bakery" -> drawStorefront(if (key == "cafe") Color(0xFF8D5524) else Color(0xFFE03131))
        "cinema" -> drawCinema()
        "bridge" -> drawBridge()
        "stadium" -> drawStadium()
        "left" -> drawArrowSign(180f, Color(0xFF228BE6))
        "right" -> drawArrowSign(0f, Color(0xFF228BE6))
        "dir_straight" -> drawArrowSign(-90f, Color(0xFF40C057))
        "turn" -> drawTurnSign()
        "crosswalk" -> drawCrosswalk()
        "traffic_light" -> drawTrafficLight()
        "roundabout" -> drawRoundabout()
        "map" -> drawMapIcon()
        "compass" -> drawCompass()

        // ===== TIME =====
        "morning" -> drawSkyTime(Color(0xFFFFA94D), Color(0xFFFFF3BF), sunY = 0.64f)
        "noon" -> drawSkyTime(Color(0xFF38BDF8), Color(0xFFBAE6FD), sunY = 0.28f)
        "evening" -> drawSkyTime(Color(0xFF6D28D9), Color(0xFFF97316), sunY = 0.66f)
        "night", "midnight" -> drawNightSky()
        "calendar" -> drawCalendar()

        // ===== BASIC COLORS =====
        "red" -> drawColorSplash(Color(0xFFEF4444), Color(0xFFB91C1C))
        "blue" -> drawColorSplash(Color(0xFF3B82F6), Color(0xFF1D4ED8))
        "green" -> drawColorSplash(Color(0xFF22C55E), Color(0xFF15803D))
        "yellow" -> drawColorSplash(Color(0xFFFACC15), Color(0xFFCA8A04))
        "color_orange" -> drawColorSplash(Color(0xFFF97316), Color(0xFFEA580C))
        "purple" -> drawColorSplash(Color(0xFFA855F7), Color(0xFF6B21A8))
        "pink" -> drawColorSplash(Color(0xFFF472B6), Color(0xFFDB2777))
        "brown" -> drawColorSplash(Color(0xFFA97142), Color(0xFF5C3A21))
        "black" -> drawColorSplash(Color(0xFF334155), Color(0xFF0F172A))
        "white" -> drawColorSplash(Color(0xFFFFFFFF), Color(0xFFE2E8F0), border = Color(0xFF94A3B8))
        "gray" -> drawColorSplash(Color(0xFF94A3B8), Color(0xFF475569))

        // ===== NUANCED SHADES =====
        "crimson" -> drawColorSplash(Color(0xFFDC143C), Color(0xFF8B0000))
        "scarlet" -> drawColorSplash(Color(0xFFFF2400), Color(0xFFC41E3A))
        "burgundy" -> drawColorSplash(Color(0xFF800020), Color(0xFF4A0010))
        "navy" -> drawColorSplash(Color(0xFF1E3A8A), Color(0xFF0F172A))
        "turquoise" -> drawColorSplash(Color(0xFF40E0D0), Color(0xFF0D9488))
        "teal" -> drawColorSplash(Color(0xFF14B8A6), Color(0xFF115E59))
        "emerald" -> drawColorSplash(Color(0xFF10B981), Color(0xFF047857))
        "olive" -> drawColorSplash(Color(0xFF84A93C), Color(0xFF4D6B1A))
        "amber" -> drawColorSplash(Color(0xFFF59E0B), Color(0xFFB45309))
        "gold" -> drawColorSplash(Color(0xFFFFD700), Color(0xFFB8860B))
        "silver" -> drawColorSplash(Color(0xFFE2E8F0), Color(0xFF94A3B8))
        "ivory" -> drawColorSplash(Color(0xFFFFFFF0), Color(0xFFE7E2CC), border = Color(0xFFC9C0A6))
        "beige" -> drawColorSplash(Color(0xFFE6D5B8), Color(0xFFC2A87E))
        "lavender" -> drawColorSplash(Color(0xFFC4B5FD), Color(0xFF8B5CF6))
        "indigo" -> drawColorSplash(Color(0xFF4F46E5), Color(0xFF312E81))
        "coral" -> drawColorSplash(Color(0xFFFF7F50), Color(0xFFE05232))
        "magenta" -> drawColorSplash(Color(0xFFFF00FF), Color(0xFFA21CAF))
        "charcoal" -> drawColorSplash(Color(0xFF475569), Color(0xFF1E293B))

        // ===== GEOMETRIC SHAPES =====
        "circle" -> drawCircle(Brush.radialGradient(listOf(Color(0xFF60A5FA), Color(0xFF2563EB)), Offset(size.width * 0.4f, size.height * 0.4f), size.width * 0.4f), size.width * 0.34f, Offset(size.width * 0.5f, size.height * 0.5f))
        "square" -> drawRoundRect(Brush.linearGradient(listOf(Color(0xFF4ADE80), Color(0xFF16A34A))), Offset(size.width * 0.20f, size.height * 0.20f), Size(size.width * 0.60f, size.height * 0.60f), CornerRadius(12f, 12f))
        "rectangle" -> drawRoundRect(Brush.linearGradient(listOf(Color(0xFFA78BFA), Color(0xFF7C3AED))), Offset(size.width * 0.12f, size.height * 0.28f), Size(size.width * 0.76f, size.height * 0.44f), CornerRadius(12f, 12f))
        "triangle" -> drawPolygonShape(3, Color(0xFFFACC15), Color(0xFFD97706))
        "pentagon" -> drawPolygonShape(5, Color(0xFF38BDF8), Color(0xFF0284C7))
        "hexagon" -> drawPolygonShape(6, Color(0xFFF472B6), Color(0xFFDB2777))
        "diamond" -> drawPolygonShape(4, Color(0xFF22D3EE), Color(0xFF0891B2))
        "oval" -> drawOval(Brush.linearGradient(listOf(Color(0xFFFFA94D), Color(0xFFEA580C))), Offset(size.width * 0.14f, size.height * 0.26f), Size(size.width * 0.72f, size.height * 0.48f))
        "star" -> drawBigStar(Color(0xFFFACC15), Color(0xFFD97706))
        "crescent" -> drawCrescent()

        // ===== FIVE SENSES =====
        "sight" -> drawSection1Illustration("eye")
        "hearing" -> drawSection1Illustration("ear")
        "smell" -> drawSection1Illustration("nose")
        "taste" -> drawSection1Illustration("mouth")
        "touch" -> drawSection1Illustration("hand")

        else -> return false
    }
    return true
}

/* ==================== ANIMALS ==================== */
private fun DrawScope.drawCuteAnimalFace(
    light: Color, dark: Color, ears: String,
    snout: Color? = null, whiskers: Boolean = false, spots: Color? = null,
    stripes: Color? = null, horns: Boolean = false, pigNose: Boolean = false,
    beard: Boolean = false, cheeks: Color? = null
) {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.54f)
    when (ears) {
        "pointed" -> {
            val l = Path().apply { moveTo(w * 0.24f, h * 0.46f); lineTo(w * 0.22f, h * 0.18f); lineTo(w * 0.44f, h * 0.34f); close() }
            val r = Path().apply { moveTo(w * 0.76f, h * 0.46f); lineTo(w * 0.78f, h * 0.18f); lineTo(w * 0.56f, h * 0.34f); close() }
            drawPath(l, dark); drawPath(r, dark)
        }
        "floppy" -> {
            drawOval(dark, Offset(w * 0.12f, h * 0.36f), Size(w * 0.22f, h * 0.42f))
            drawOval(dark, Offset(w * 0.66f, h * 0.36f), Size(w * 0.22f, h * 0.42f))
        }
        "round" -> {
            drawCircle(dark, w * 0.12f, Offset(w * 0.26f, h * 0.30f))
            drawCircle(dark, w * 0.12f, Offset(w * 0.74f, h * 0.30f))
        }
        "big_round" -> {
            drawCircle(dark, w * 0.16f, Offset(w * 0.22f, h * 0.34f))
            drawCircle(dark, w * 0.16f, Offset(w * 0.78f, h * 0.34f))
            drawCircle(Color(0xFFFFC9C9), w * 0.09f, Offset(w * 0.22f, h * 0.34f))
            drawCircle(Color(0xFFFFC9C9), w * 0.09f, Offset(w * 0.78f, h * 0.34f))
        }
        "bunny" -> {
            drawOval(light, Offset(w * 0.28f, h * 0.08f), Size(w * 0.16f, h * 0.40f))
            drawOval(light, Offset(w * 0.56f, h * 0.08f), Size(w * 0.16f, h * 0.40f))
            drawOval(Color(0xFFFFC9C9), Offset(w * 0.32f, h * 0.14f), Size(w * 0.08f, h * 0.28f))
            drawOval(Color(0xFFFFC9C9), Offset(w * 0.60f, h * 0.14f), Size(w * 0.08f, h * 0.28f))
        }
        "tall" -> {
            drawOval(dark, Offset(w * 0.26f, h * 0.14f), Size(w * 0.14f, h * 0.30f))
            drawOval(dark, Offset(w * 0.60f, h * 0.14f), Size(w * 0.14f, h * 0.30f))
        }
        "side" -> {
            drawOval(dark, Offset(w * 0.12f, h * 0.38f), Size(w * 0.22f, h * 0.14f))
            drawOval(dark, Offset(w * 0.66f, h * 0.38f), Size(w * 0.22f, h * 0.14f))
        }
    }
    if (horns) {
        drawArc(Color(0xFFFDE68A), 140f, 110f, false, Offset(w * 0.22f, h * 0.16f), Size(w * 0.20f, h * 0.24f), style = Stroke(8f, cap = StrokeCap.Round))
        drawArc(Color(0xFFFDE68A), -70f, 110f, false, Offset(w * 0.58f, h * 0.16f), Size(w * 0.20f, h * 0.24f), style = Stroke(8f, cap = StrokeCap.Round))
    }
    drawCircle(Brush.radialGradient(listOf(light, dark), c - Offset(10f, 10f), w * 0.42f), w * 0.30f, c)
    if (spots != null) {
        drawCircle(spots, w * 0.10f, Offset(w * 0.34f, h * 0.42f))
        drawCircle(spots, w * 0.08f, Offset(w * 0.68f, h * 0.48f))
    }
    if (stripes != null) {
        for (i in 0..2) drawLine(stripes, Offset(w * (0.42f + i * 0.08f), h * 0.26f), Offset(w * (0.42f + i * 0.08f), h * 0.38f), 5f, StrokeCap.Round)
    }
    if (cheeks != null) {
        drawCircle(cheeks, w * 0.08f, Offset(w * 0.30f, h * 0.60f))
        drawCircle(cheeks, w * 0.08f, Offset(w * 0.70f, h * 0.60f))
    }
    if (snout != null) {
        drawOval(snout, Offset(w * 0.34f, h * 0.54f), Size(w * 0.32f, h * 0.22f))
    }
    // Eyes & Nose
    drawCircle(Color(0xFF1F2937), w * 0.042f, Offset(w * 0.39f, h * 0.48f))
    drawCircle(Color(0xFF1F2937), w * 0.042f, Offset(w * 0.61f, h * 0.48f))
    if (pigNose) {
        drawCircle(Color(0xFFA61E4D), w * 0.025f, Offset(w * 0.45f, h * 0.63f))
        drawCircle(Color(0xFFA61E4D), w * 0.025f, Offset(w * 0.55f, h * 0.63f))
    } else {
        drawOval(Color(0xFF1F2937), Offset(w * 0.45f, h * 0.58f), Size(w * 0.10f, h * 0.07f))
    }
    if (whiskers) {
        drawLine(Color(0xFF334155), Offset(w * 0.14f, h * 0.58f), Offset(w * 0.32f, h * 0.60f), 3.5f, StrokeCap.Round)
        drawLine(Color(0xFF334155), Offset(w * 0.14f, h * 0.66f), Offset(w * 0.32f, h * 0.64f), 3.5f, StrokeCap.Round)
        drawLine(Color(0xFF334155), Offset(w * 0.68f, h * 0.60f), Offset(w * 0.86f, h * 0.58f), 3.5f, StrokeCap.Round)
        drawLine(Color(0xFF334155), Offset(w * 0.68f, h * 0.64f), Offset(w * 0.86f, h * 0.66f), 3.5f, StrokeCap.Round)
    }
    if (beard) {
        val bp = Path().apply { moveTo(w * 0.42f, h * 0.78f); lineTo(w * 0.50f, h * 0.90f); lineTo(w * 0.58f, h * 0.78f); close() }
        drawPath(bp, Color(0xFFCED4DA))
    }
}

private fun DrawScope.drawSheep() {
    val w = size.width; val h = size.height
    listOf(0.32f to 0.38f, 0.50f to 0.28f, 0.68f to 0.38f, 0.28f to 0.56f, 0.72f to 0.56f, 0.40f to 0.68f, 0.60f to 0.68f).forEach { (xf, yf) ->
        drawCircle(Color(0xFFF8F9FA), w * 0.16f, Offset(w * xf, h * yf))
    }
    drawOval(Color(0xFF334155), Offset(w * 0.36f, h * 0.42f), Size(w * 0.28f, h * 0.30f))
    drawCircle(Color.White, w * 0.032f, Offset(w * 0.44f, h * 0.52f))
    drawCircle(Color.White, w * 0.032f, Offset(w * 0.56f, h * 0.52f))
}

private fun DrawScope.drawLion() {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.52f)
    for (i in 0 until 10) {
        val a = (i * 36.0) * PI / 180.0
        drawCircle(Color(0xFFB45309), w * 0.14f, Offset(c.x + w * 0.26f * cos(a).toFloat(), c.y + h * 0.26f * sin(a).toFloat()))
    }
    drawCuteAnimalFace(Color(0xFFFACC15), Color(0xFFF59F00), ears = "round", snout = Color(0xFFFFF3BF))
}

private fun DrawScope.drawPanda() {
    val w = size.width; val h = size.height
    drawCircle(Color(0xFF1E293B), w * 0.12f, Offset(w * 0.26f, h * 0.28f))
    drawCircle(Color(0xFF1E293B), w * 0.12f, Offset(w * 0.74f, h * 0.28f))
    drawCircle(Color.White, w * 0.30f, Offset(w * 0.50f, h * 0.54f))
    drawOval(Color(0xFF1E293B), Offset(w * 0.30f, h * 0.42f), Size(w * 0.16f, h * 0.18f))
    drawOval(Color(0xFF1E293B), Offset(w * 0.54f, h * 0.42f), Size(w * 0.16f, h * 0.18f))
    drawCircle(Color.White, w * 0.035f, Offset(w * 0.39f, h * 0.49f))
    drawCircle(Color.White, w * 0.035f, Offset(w * 0.61f, h * 0.49f))
    drawOval(Color(0xFF1E293B), Offset(w * 0.44f, h * 0.60f), Size(w * 0.12f, h * 0.08f))
}

private fun DrawScope.drawElephant() {
    val w = size.width; val h = size.height
    drawOval(Color(0xFF94A3B8), Offset(w * 0.10f, h * 0.26f), Size(w * 0.28f, h * 0.42f))
    drawOval(Color(0xFF94A3B8), Offset(w * 0.62f, h * 0.26f), Size(w * 0.28f, h * 0.42f))
    drawCircle(Color(0xFFCBD5E1), w * 0.26f, Offset(w * 0.50f, h * 0.46f))
    drawRoundRect(Color(0xFF94A3B8), Offset(w * 0.43f, h * 0.50f), Size(w * 0.14f, h * 0.34f), CornerRadius(14f, 14f))
    drawCircle(Color(0xFF1E293B), w * 0.038f, Offset(w * 0.40f, h * 0.44f))
    drawCircle(Color(0xFF1E293B), w * 0.038f, Offset(w * 0.60f, h * 0.44f))
}

private fun DrawScope.drawGiraffe() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFFFACC15), Offset(w * 0.42f, h * 0.40f), Size(w * 0.16f, h * 0.46f), CornerRadius(12f, 12f))
    drawOval(Color(0xFFFACC15), Offset(w * 0.30f, h * 0.22f), Size(w * 0.40f, h * 0.30f))
    drawLine(Color(0xFF92400E), Offset(w * 0.42f, h * 0.24f), Offset(w * 0.40f, h * 0.12f), 6f, StrokeCap.Round)
    drawLine(Color(0xFF92400E), Offset(w * 0.58f, h * 0.24f), Offset(w * 0.60f, h * 0.12f), 6f, StrokeCap.Round)
    drawCircle(Color(0xFF92400E), w * 0.045f, Offset(w * 0.48f, h * 0.58f))
    drawCircle(Color(0xFF92400E), w * 0.04f, Offset(w * 0.52f, h * 0.72f))
    drawCircle(Color(0xFF1E293B), w * 0.035f, Offset(w * 0.41f, h * 0.34f))
    drawCircle(Color(0xFF1E293B), w * 0.035f, Offset(w * 0.59f, h * 0.34f))
}

private fun DrawScope.drawDeer() {
    val w = size.width; val h = size.height
    drawLine(Color(0xFF6B4226), Offset(w * 0.38f, h * 0.32f), Offset(w * 0.26f, h * 0.12f), 7f, StrokeCap.Round)
    drawLine(Color(0xFF6B4226), Offset(w * 0.62f, h * 0.32f), Offset(w * 0.74f, h * 0.12f), 7f, StrokeCap.Round)
    drawCuteAnimalFace(Color(0xFFD9A066), Color(0xFF9C5221), ears = "side", snout = Color(0xFFFFF3E0))
}

private fun DrawScope.drawPenguin() {
    val w = size.width; val h = size.height
    drawOval(Color(0xFF1E293B), Offset(w * 0.24f, h * 0.18f), Size(w * 0.52f, h * 0.66f))
    drawOval(Color.White, Offset(w * 0.32f, h * 0.36f), Size(w * 0.36f, h * 0.44f))
    drawCircle(Color.White, w * 0.045f, Offset(w * 0.42f, h * 0.34f))
    drawCircle(Color.White, w * 0.045f, Offset(w * 0.58f, h * 0.34f))
    drawCircle(Color(0xFF0F172A), w * 0.022f, Offset(w * 0.42f, h * 0.34f))
    drawCircle(Color(0xFF0F172A), w * 0.022f, Offset(w * 0.58f, h * 0.34f))
    val bk = Path().apply { moveTo(w * 0.44f, h * 0.42f); lineTo(w * 0.56f, h * 0.42f); lineTo(w * 0.50f, h * 0.52f); close() }
    drawPath(bk, Color(0xFFF97316))
}

private fun DrawScope.drawWhale() {
    val w = size.width; val h = size.height
    drawArc(Color(0xFF228BE6), 180f, 180f, true, Offset(w * 0.14f, h * 0.34f), Size(w * 0.64f, h * 0.62f))
    drawRect(Color(0xFF228BE6), Offset(w * 0.14f, h * 0.60f), Size(w * 0.64f, h * 0.16f))
    drawLine(Color(0xFF74C0FC), Offset(w * 0.42f, h * 0.34f), Offset(w * 0.36f, h * 0.16f), 6f, StrokeCap.Round)
    drawLine(Color(0xFF74C0FC), Offset(w * 0.42f, h * 0.34f), Offset(w * 0.48f, h * 0.16f), 6f, StrokeCap.Round)
    drawCircle(Color.White, w * 0.04f, Offset(w * 0.30f, h * 0.54f))
    drawCircle(Color(0xFF0F172A), w * 0.02f, Offset(w * 0.30f, h * 0.54f))
}

private fun DrawScope.drawFishColored(light: Color, dark: Color, fin: Boolean = false) {
    val w = size.width; val h = size.height
    if (fin) {
        val f = Path().apply { moveTo(w * 0.44f, h * 0.34f); lineTo(w * 0.56f, h * 0.14f); lineTo(w * 0.60f, h * 0.36f); close() }
        drawPath(f, dark)
    }
    val tail = Path().apply { moveTo(w * 0.68f, h * 0.50f); lineTo(w * 0.88f, h * 0.30f); lineTo(w * 0.88f, h * 0.70f); close() }
    drawPath(tail, dark)
    drawOval(Brush.horizontalGradient(listOf(light, dark)), Offset(w * 0.14f, h * 0.32f), Size(w * 0.60f, h * 0.36f))
    drawCircle(Color.White, w * 0.045f, Offset(w * 0.28f, h * 0.46f))
    drawCircle(Color(0xFF0F172A), w * 0.022f, Offset(w * 0.27f, h * 0.46f))
}

private fun DrawScope.drawOctopus() {
    val w = size.width; val h = size.height
    for (i in 0..4) drawLine(Color(0xFF9C36B5), Offset(w * (0.28f + i * 0.11f), h * 0.56f), Offset(w * (0.20f + i * 0.15f), h * 0.84f), 10f, StrokeCap.Round)
    drawCircle(Color(0xFFAE3EC9), w * 0.26f, Offset(w * 0.50f, h * 0.42f))
    drawCircle(Color.White, w * 0.055f, Offset(w * 0.40f, h * 0.44f))
    drawCircle(Color.White, w * 0.055f, Offset(w * 0.60f, h * 0.44f))
    drawCircle(Color(0xFF1E293B), w * 0.026f, Offset(w * 0.40f, h * 0.44f))
    drawCircle(Color(0xFF1E293B), w * 0.026f, Offset(w * 0.60f, h * 0.44f))
}

private fun DrawScope.drawJellyfish() {
    val w = size.width; val h = size.height
    for (i in 0..3) drawLine(Color(0xFFF783AC), Offset(w * (0.32f + i * 0.12f), h * 0.50f), Offset(w * (0.32f + i * 0.12f), h * 0.84f), 6f, StrokeCap.Round)
    drawArc(Color(0xFFF06595), 180f, 180f, true, Offset(w * 0.20f, h * 0.22f), Size(w * 0.60f, h * 0.58f))
}

private fun DrawScope.drawCrab() {
    val w = size.width; val h = size.height
    drawCircle(Color(0xFFE03131), w * 0.11f, Offset(w * 0.24f, h * 0.34f))
    drawCircle(Color(0xFFE03131), w * 0.11f, Offset(w * 0.76f, h * 0.34f))
    drawOval(Color(0xFFFA5252), Offset(w * 0.20f, h * 0.42f), Size(w * 0.60f, h * 0.36f))
    drawCircle(Color.White, w * 0.045f, Offset(w * 0.40f, h * 0.54f))
    drawCircle(Color.White, w * 0.045f, Offset(w * 0.60f, h * 0.54f))
    drawCircle(Color(0xFF1E293B), w * 0.022f, Offset(w * 0.40f, h * 0.54f))
    drawCircle(Color(0xFF1E293B), w * 0.022f, Offset(w * 0.60f, h * 0.54f))
}

private fun DrawScope.drawBirdCute(bodyCol: Color, headCol: Color = bodyCol, comb: Color? = null, beak: Color = Color(0xFFF59F00)) {
    val w = size.width; val h = size.height
    if (comb != null) drawCircle(comb, w * 0.08f, Offset(w * 0.50f, h * 0.20f))
    drawOval(bodyCol, Offset(w * 0.24f, h * 0.44f), Size(w * 0.52f, h * 0.38f))
    drawCircle(headCol, w * 0.20f, Offset(w * 0.50f, h * 0.36f))
    val bk = Path().apply { moveTo(w * 0.66f, h * 0.32f); lineTo(w * 0.84f, h * 0.38f); lineTo(w * 0.66f, h * 0.44f); close() }
    drawPath(bk, beak)
    drawCircle(Color(0xFF1E293B), w * 0.036f, Offset(w * 0.56f, h * 0.34f))
}

private fun DrawScope.drawParrot() {
    val w = size.width; val h = size.height
    drawOval(Color(0xFFE03131), Offset(w * 0.28f, h * 0.24f), Size(w * 0.42f, h * 0.58f))
    drawOval(Color(0xFF228BE6), Offset(w * 0.34f, h * 0.44f), Size(w * 0.28f, h * 0.34f))
    drawOval(Color(0xFFFACC15), Offset(w * 0.56f, h * 0.30f), Size(w * 0.20f, h * 0.14f))
    drawCircle(Color(0xFF1E293B), w * 0.036f, Offset(w * 0.52f, h * 0.34f))
}

private fun DrawScope.drawOwl() {
    val w = size.width; val h = size.height
    drawOval(Color(0xFF8D5524), Offset(w * 0.24f, h * 0.20f), Size(w * 0.52f, h * 0.64f))
    drawCircle(Color(0xFFFFF3BF), w * 0.13f, Offset(w * 0.39f, h * 0.40f))
    drawCircle(Color(0xFFFFF3BF), w * 0.13f, Offset(w * 0.61f, h * 0.40f))
    drawCircle(Color(0xFF1E293B), w * 0.055f, Offset(w * 0.39f, h * 0.40f))
    drawCircle(Color(0xFF1E293B), w * 0.055f, Offset(w * 0.61f, h * 0.40f))
    val bk = Path().apply { moveTo(w * 0.45f, h * 0.48f); lineTo(w * 0.55f, h * 0.48f); lineTo(w * 0.50f, h * 0.58f); close() }
    drawPath(bk, Color(0xFFF59F00))
}

private fun DrawScope.drawPeacock() {
    val w = size.width; val h = size.height
    drawArc(Color(0xFF20C997), 180f, 180f, true, Offset(w * 0.10f, h * 0.22f), Size(w * 0.80f, h * 0.80f))
    for (i in 0..4) drawCircle(Color(0xFFFACC15), w * 0.05f, Offset(w * (0.24f + i * 0.13f), h * (0.44f - (if (i == 2) 0.10f else if (i == 1 || i == 3) 0.06f else 0f))))
    drawOval(Color(0xFF1C7ED6), Offset(w * 0.38f, h * 0.46f), Size(w * 0.24f, h * 0.38f))
}

private fun DrawScope.drawButterfly() {
    val w = size.width; val h = size.height
    drawCircle(Color(0xFFFF922B), w * 0.20f, Offset(w * 0.30f, h * 0.38f))
    drawCircle(Color(0xFFFF922B), w * 0.20f, Offset(w * 0.70f, h * 0.38f))
    drawCircle(Color(0xFFF06595), w * 0.16f, Offset(w * 0.34f, h * 0.62f))
    drawCircle(Color(0xFFF06595), w * 0.16f, Offset(w * 0.66f, h * 0.62f))
    drawRoundRect(Color(0xFF1E293B), Offset(w * 0.46f, h * 0.28f), Size(w * 0.08f, h * 0.46f), CornerRadius(10f, 10f))
}

private fun DrawScope.drawBee() {
    val w = size.width; val h = size.height
    drawOval(Color(0xAAFFFFFF), Offset(w * 0.32f, h * 0.20f), Size(w * 0.18f, h * 0.24f))
    drawOval(Color(0xAAFFFFFF), Offset(w * 0.50f, h * 0.20f), Size(w * 0.18f, h * 0.24f))
    drawOval(Color(0xFFFACC15), Offset(w * 0.20f, h * 0.38f), Size(w * 0.60f, h * 0.38f))
    drawLine(Color(0xFF1E293B), Offset(w * 0.42f, h * 0.40f), Offset(w * 0.42f, h * 0.74f), 10f)
    drawLine(Color(0xFF1E293B), Offset(w * 0.58f, h * 0.40f), Offset(w * 0.58f, h * 0.74f), 10f)
}

private fun DrawScope.drawLadybug() {
    val w = size.width; val h = size.height
    drawCircle(Color(0xFF1E293B), w * 0.14f, Offset(w * 0.50f, h * 0.28f))
    drawCircle(Color(0xFFE03131), w * 0.28f, Offset(w * 0.50f, h * 0.56f))
    drawLine(Color(0xFF1E293B), Offset(w * 0.50f, h * 0.30f), Offset(w * 0.50f, h * 0.84f), 5f)
    listOf(0.38f to 0.48f, 0.62f to 0.48f, 0.36f to 0.64f, 0.64f to 0.64f).forEach { (xf, yf) ->
        drawCircle(Color(0xFF1E293B), w * 0.048f, Offset(w * xf, h * yf))
    }
}

private fun DrawScope.drawAnt() {
    val w = size.width; val h = size.height
    drawCircle(Color(0xFF450A0A), w * 0.12f, Offset(w * 0.28f, h * 0.50f))
    drawCircle(Color(0xFF7F1D1D), w * 0.10f, Offset(w * 0.48f, h * 0.52f))
    drawOval(Color(0xFF450A0A), Offset(w * 0.56f, h * 0.40f), Size(w * 0.28f, h * 0.24f))
}

private fun DrawScope.drawSpider() {
    val w = size.width; val h = size.height
    for (i in -1..1) {
        drawLine(Color(0xFF1E293B), Offset(w * 0.50f, h * 0.52f), Offset(w * 0.14f, h * (0.36f + i * 0.16f)), 6f, StrokeCap.Round)
        drawLine(Color(0xFF1E293B), Offset(w * 0.50f, h * 0.52f), Offset(w * 0.86f, h * (0.36f + i * 0.16f)), 6f, StrokeCap.Round)
    }
    drawCircle(Color(0xFF1E293B), w * 0.18f, Offset(w * 0.50f, h * 0.54f))
    drawCircle(Color(0xFFE03131), w * 0.04f, Offset(w * 0.45f, h * 0.48f))
    drawCircle(Color(0xFFE03131), w * 0.04f, Offset(w * 0.55f, h * 0.48f))
}

private fun DrawScope.drawDragonfly(col: Color = Color(0xFF22D3EE)) {
    val w = size.width; val h = size.height
    drawOval(Color(0xAA7DD3FC), Offset(w * 0.14f, h * 0.34f), Size(w * 0.72f, h * 0.14f))
    drawOval(Color(0x887DD3FC), Offset(w * 0.18f, h * 0.48f), Size(w * 0.64f, h * 0.12f))
    drawRoundRect(col, Offset(w * 0.46f, h * 0.20f), Size(w * 0.08f, h * 0.64f), CornerRadius(10f, 10f))
}

private fun DrawScope.drawTurtle() {
    val w = size.width; val h = size.height
    drawCircle(Color(0xFF82C91E), w * 0.11f, Offset(w * 0.78f, h * 0.58f))
    drawArc(Color(0xFF2B8A3E), 180f, 180f, true, Offset(w * 0.18f, h * 0.32f), Size(w * 0.56f, h * 0.64f))
    drawRoundRect(Color(0xFF5C940D), Offset(w * 0.22f, h * 0.64f), Size(w * 0.14f, h * 0.14f), CornerRadius(8f, 8f))
    drawRoundRect(Color(0xFF5C940D), Offset(w * 0.56f, h * 0.64f), Size(w * 0.14f, h * 0.14f), CornerRadius(8f, 8f))
}

private fun DrawScope.drawFrog() {
    val w = size.width; val h = size.height
    drawCircle(Color(0xFF40C057), w * 0.11f, Offset(w * 0.34f, h * 0.32f))
    drawCircle(Color(0xFF40C057), w * 0.11f, Offset(w * 0.66f, h * 0.32f))
    drawCircle(Color.White, w * 0.06f, Offset(w * 0.34f, h * 0.32f))
    drawCircle(Color.White, w * 0.06f, Offset(w * 0.66f, h * 0.32f))
    drawCircle(Color(0xFF1E293B), w * 0.03f, Offset(w * 0.34f, h * 0.32f))
    drawCircle(Color(0xFF1E293B), w * 0.03f, Offset(w * 0.66f, h * 0.32f))
    drawOval(Color(0xFF51CF66), Offset(w * 0.18f, h * 0.38f), Size(w * 0.64f, h * 0.42f))
    drawArc(Color(0xFF1B7A34), 15f, 150f, false, Offset(w * 0.32f, h * 0.52f), Size(w * 0.36f, h * 0.18f), style = Stroke(5f, cap = StrokeCap.Round))
}

private fun DrawScope.drawSnake() {
    val w = size.width; val h = size.height
    val p = Path().apply {
        moveTo(w * 0.20f, h * 0.74f)
        cubicTo(w * 0.20f, h * 0.42f, w * 0.80f, h * 0.74f, w * 0.76f, h * 0.34f)
    }
    drawPath(p, Color(0xFF40C057), style = Stroke(w * 0.14f, cap = StrokeCap.Round))
    drawCircle(Color.White, w * 0.04f, Offset(w * 0.75f, h * 0.32f))
    drawCircle(Color(0xFF1E293B), w * 0.02f, Offset(w * 0.75f, h * 0.32f))
}

private fun DrawScope.drawCrocodile() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF2B8A3E), Offset(w * 0.14f, h * 0.44f), Size(w * 0.72f, h * 0.26f), CornerRadius(18f, 18f))
    drawCircle(Color(0xFF40C057), w * 0.08f, Offset(w * 0.34f, h * 0.42f))
    drawCircle(Color.White, w * 0.04f, Offset(w * 0.34f, h * 0.42f))
    drawCircle(Color(0xFF1E293B), w * 0.02f, Offset(w * 0.34f, h * 0.42f))
}

private fun DrawScope.drawLizard(col: Color) {
    val w = size.width; val h = size.height
    drawOval(col, Offset(w * 0.20f, h * 0.40f), Size(w * 0.56f, h * 0.26f))
    drawArc(col, -60f, 240f, false, Offset(w * 0.64f, h * 0.44f), Size(w * 0.22f, h * 0.22f), style = Stroke(10f, cap = StrokeCap.Round))
    drawCircle(Color(0xFFFACC15), w * 0.045f, Offset(w * 0.30f, h * 0.48f))
}

/* ==================== WEATHER, PLANTS & LANDSCAPES ==================== */
private fun DrawScope.drawSun(cracked: Boolean = false) {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)
    for (i in 0 until 8) {
        val a = (i * 45.0) * PI / 180.0
        drawLine(Color(0xFFF59F00), Offset(c.x + w * 0.28f * cos(a).toFloat(), c.y + h * 0.28f * sin(a).toFloat()), Offset(c.x + w * 0.40f * cos(a).toFloat(), c.y + h * 0.40f * sin(a).toFloat()), 8f, StrokeCap.Round)
    }
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFFF3BF), Color(0xFFFACC15), Color(0xFFF59F00)), c, w * 0.28f), w * 0.23f, c)
    if (cracked) drawRect(Color(0xFFD97706), Offset(w * 0.14f, h * 0.78f), Size(w * 0.72f, h * 0.08f))
}

private fun DrawScope.drawCloudScene(c1: Color, c2: Color) {
    val w = size.width; val h = size.height
    drawCircle(c2, w * 0.18f, Offset(w * 0.34f, h * 0.52f))
    drawCircle(c1, w * 0.22f, Offset(w * 0.50f, h * 0.46f))
    drawCircle(c2, w * 0.17f, Offset(w * 0.68f, h * 0.54f))
    drawRoundRect(c1, Offset(w * 0.22f, h * 0.52f), Size(w * 0.56f, h * 0.18f), CornerRadius(18f, 18f))
}

private fun DrawScope.drawRainScene() {
    drawCloudScene(Color(0xFF94A3B8), Color(0xFF64748B))
    val w = size.width; val h = size.height
    for (i in 0..3) drawLine(Color(0xFF38BDF8), Offset(w * (0.28f + i * 0.14f), h * 0.72f), Offset(w * (0.24f + i * 0.14f), h * 0.86f), 7f, StrokeCap.Round)
}

private fun DrawScope.drawSnowScene() {
    drawCloudScene(Color(0xFFCBD5E1), Color(0xFF94A3B8))
    val w = size.width; val h = size.height
    listOf(0.30f to 0.78f, 0.44f to 0.84f, 0.58f to 0.76f, 0.70f to 0.84f).forEach { (xf, yf) ->
        drawCircle(Color(0xFF74C0FC), w * 0.045f, Offset(w * xf, h * yf))
    }
}

private fun DrawScope.drawWindScene() {
    val w = size.width; val h = size.height
    for (i in 0..2) {
        val y = h * (0.34f + i * 0.16f)
        drawLine(Color(0xFF38BDF8), Offset(w * 0.16f, y), Offset(w * (0.76f - (i % 2) * 0.12f), y), 8f, StrokeCap.Round)
    }
}

private fun DrawScope.drawStormScene() {
    drawCloudScene(Color(0xFF475569), Color(0xFF334155))
    val w = size.width; val h = size.height
    val bolt = Path().apply { moveTo(w * 0.52f, h * 0.60f); lineTo(w * 0.42f, h * 0.76f); lineTo(w * 0.52f, h * 0.76f); lineTo(w * 0.46f, h * 0.90f); lineTo(w * 0.62f, h * 0.70f); lineTo(w * 0.52f, h * 0.70f); close() }
    drawPath(bolt, Color(0xFFFACC15))
}

private fun DrawScope.drawRainbowScene() {
    val w = size.width; val h = size.height
    val cols = listOf(Color(0xFFEF4444), Color(0xFFF97316), Color(0xFFFACC15), Color(0xFF22C55E), Color(0xFF3B82F6), Color(0xFF9333EA))
    cols.forEachIndexed { idx, col ->
        val inset = idx * (w * 0.045f)
        drawArc(col, 180f, 180f, false, Offset(w * 0.12f + inset, h * 0.28f + inset), Size(w * 0.76f - inset * 2, h * 0.76f - inset * 2), style = Stroke(w * 0.048f, cap = StrokeCap.Round))
    }
}

private fun DrawScope.drawFogScene() {
    val w = size.width; val h = size.height
    for (i in 0..3) drawRoundRect(Color(0xFFCBD5E1), Offset(w * (0.14f + (i % 2) * 0.08f), h * (0.28f + i * 0.14f)), Size(w * 0.64f, h * 0.08f), CornerRadius(12f, 12f))
}

private fun DrawScope.drawIceCube() {
    val w = size.width; val h = size.height
    drawRoundRect(Brush.linearGradient(listOf(Color(0xFFE0F2FE), Color(0xFF38BDF8))), Offset(w * 0.22f, h * 0.22f), Size(w * 0.56f, h * 0.56f), CornerRadius(18f, 18f))
    drawLine(Color.White, Offset(w * 0.32f, h * 0.32f), Offset(w * 0.46f, h * 0.32f), 7f, StrokeCap.Round)
}

private fun DrawScope.drawAutumnLeaf() {
    val w = size.width; val h = size.height
    drawOval(Brush.verticalGradient(listOf(Color(0xFFF97316), Color(0xFFB91C1C))), Offset(w * 0.26f, h * 0.18f), Size(w * 0.48f, h * 0.56f))
    drawLine(Color(0xFF7C2D12), Offset(w * 0.50f, h * 0.30f), Offset(w * 0.50f, h * 0.86f), 6f, StrokeCap.Round)
}

private fun DrawScope.drawTornado() {
    val w = size.width; val h = size.height
    val widths = listOf(0.68f, 0.54f, 0.42f, 0.30f, 0.18f)
    widths.forEachIndexed { i, wf ->
        drawRoundRect(Color(0xFF64748B), Offset(w * (0.50f - wf / 2f), h * (0.20f + i * 0.13f)), Size(w * wf, h * 0.09f), CornerRadius(14f, 14f))
    }
}

private fun DrawScope.drawTree(count: Int) {
    val w = size.width; val h = size.height
    val xs = if (count == 1) listOf(0.50f) else if (count == 2) listOf(0.36f, 0.64f) else listOf(0.28f, 0.50f, 0.72f)
    xs.forEach { xf ->
        drawRoundRect(Color(0xFF8D5524), Offset(w * xf - w * 0.05f, h * 0.54f), Size(w * 0.10f, h * 0.30f), CornerRadius(6f, 6f))
        drawCircle(Color(0xFF40C057), w * 0.20f, Offset(w * xf, h * 0.40f))
    }
}

private fun DrawScope.drawPineTree() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF6B4226), Offset(w * 0.44f, h * 0.68f), Size(w * 0.12f, h * 0.18f), CornerRadius(6f, 6f))
    for (i in 0..2) {
        val topY = h * (0.14f + i * 0.16f)
        val botY = topY + h * 0.28f
        val hw = w * (0.22f + i * 0.08f)
        val tri = Path().apply { moveTo(w * 0.50f, topY); lineTo(w * 0.50f - hw, botY); lineTo(w * 0.50f + hw, botY); close() }
        drawPath(tri, Color(0xFF2B8A3E))
    }
}

private fun DrawScope.drawPalmTree() {
    val w = size.width; val h = size.height
    drawLine(Color(0xFFA97142), Offset(w * 0.50f, h * 0.84f), Offset(w * 0.46f, h * 0.36f), 12f, StrokeCap.Round)
    for (deg in listOf(-60f, -20f, 20f, 60f)) {
        rotate(deg, Offset(w * 0.46f, h * 0.36f)) { drawOval(Color(0xFF40C057), Offset(w * 0.46f, h * 0.30f), Size(w * 0.34f, h * 0.12f)) }
    }
}

private fun DrawScope.drawBamboo() {
    val w = size.width; val h = size.height
    listOf(0.36f, 0.52f, 0.68f).forEach { xf ->
        drawRoundRect(Color(0xFF51CF66), Offset(w * xf - w * 0.045f, h * 0.16f), Size(w * 0.09f, h * 0.68f), CornerRadius(8f, 8f))
        drawLine(Color(0xFF2B8A3E), Offset(w * xf - w * 0.05f, h * 0.40f), Offset(w * xf + w * 0.05f, h * 0.40f), 4f)
        drawLine(Color(0xFF2B8A3E), Offset(w * xf - w * 0.05f, h * 0.62f), Offset(w * xf + w * 0.05f, h * 0.62f), 4f)
    }
}

private fun DrawScope.drawFlowerScene(petalCol: Color, centerCol: Color) {
    val w = size.width; val h = size.height
    drawLine(Color(0xFF2B8A3E), Offset(w * 0.50f, h * 0.46f), Offset(w * 0.50f, h * 0.86f), 8f, StrokeCap.Round)
    val c = Offset(w * 0.50f, h * 0.42f)
    for (i in 0 until 6) {
        val a = (i * 60.0) * PI / 180.0
        drawCircle(petalCol, w * 0.13f, Offset(c.x + w * 0.16f * cos(a).toFloat(), c.y + h * 0.16f * sin(a).toFloat()))
    }
    drawCircle(centerCol, w * 0.12f, c)
}

private fun DrawScope.drawRose() {
    val w = size.width; val h = size.height
    drawLine(Color(0xFF2B8A3E), Offset(w * 0.50f, h * 0.48f), Offset(w * 0.50f, h * 0.86f), 8f, StrokeCap.Round)
    drawCircle(Color(0xFFE03131), w * 0.22f, Offset(w * 0.50f, h * 0.38f))
    drawArc(Color(0xFFFFC9C9), 0f, 240f, false, Offset(w * 0.36f, h * 0.24f), Size(w * 0.28f, h * 0.28f), style = Stroke(5f, cap = StrokeCap.Round))
}

private fun DrawScope.drawTulip() {
    val w = size.width; val h = size.height
    drawLine(Color(0xFF2B8A3E), Offset(w * 0.50f, h * 0.50f), Offset(w * 0.50f, h * 0.86f), 8f, StrokeCap.Round)
    drawArc(Color(0xFFF06595), 0f, 180f, true, Offset(w * 0.30f, h * 0.20f), Size(w * 0.40f, h * 0.44f))
}

private fun DrawScope.drawCactus() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF2F9E44), Offset(w * 0.40f, h * 0.18f), Size(w * 0.20f, h * 0.66f), CornerRadius(24f, 24f))
    drawRoundRect(Color(0xFF2F9E44), Offset(w * 0.20f, h * 0.36f), Size(w * 0.14f, h * 0.26f), CornerRadius(14f, 14f))
    drawRect(Color(0xFF2F9E44), Offset(w * 0.26f, h * 0.52f), Size(w * 0.18f, h * 0.10f))
    drawRoundRect(Color(0xFF2F9E44), Offset(w * 0.66f, h * 0.30f), Size(w * 0.14f, h * 0.24f), CornerRadius(14f, 14f))
    drawRect(Color(0xFF2F9E44), Offset(w * 0.56f, h * 0.44f), Size(w * 0.18f, h * 0.10f))
}

private fun DrawScope.drawGrass() {
    val w = size.width; val h = size.height
    for (i in 0..5) {
        val x = w * (0.20f + i * 0.12f)
        drawLine(Color(0xFF40C057), Offset(x, h * 0.84f), Offset(x + (if (i % 2 == 0) -10f else 10f), h * (0.40f + (i % 3) * 0.08f)), 9f, StrokeCap.Round)
    }
}

private fun DrawScope.drawSingleLeaf() {
    val w = size.width; val h = size.height
    drawOval(Brush.linearGradient(listOf(Color(0xFF69DB7C), Color(0xFF2B8A3E))), Offset(w * 0.26f, h * 0.18f), Size(w * 0.48f, h * 0.58f))
    drawLine(Color(0xFFD8F5A2), Offset(w * 0.50f, h * 0.26f), Offset(w * 0.50f, h * 0.86f), 6f, StrokeCap.Round)
}

private fun DrawScope.drawMountainScene(tall: Boolean) {
    val w = size.width; val h = size.height
    val peakY = if (tall) h * 0.18f else h * 0.44f
    val m = Path().apply { moveTo(w * 0.12f, h * 0.84f); lineTo(w * 0.50f, peakY); lineTo(w * 0.88f, h * 0.84f); close() }
    drawPath(m, if (tall) Color(0xFF64748B) else Color(0xFF40C057))
    if (tall) {
        val cap = Path().apply { moveTo(w * 0.38f, h * 0.38f); lineTo(w * 0.50f, peakY); lineTo(w * 0.62f, h * 0.38f); close() }
        drawPath(cap, Color.White)
    }
}

private fun DrawScope.drawValleyScene() {
    val w = size.width; val h = size.height
    val l = Path().apply { moveTo(0f, h * 0.84f); lineTo(w * 0.20f, h * 0.30f); lineTo(w * 0.54f, h * 0.84f); close() }
    val r = Path().apply { moveTo(w, h * 0.84f); lineTo(w * 0.80f, h * 0.30f); lineTo(w * 0.46f, h * 0.84f); close() }
    drawPath(l, Color(0xFF2F9E44)); drawPath(r, Color(0xFF40C057))
}

private fun DrawScope.drawWavesScene(c1: Color, c2: Color) {
    val w = size.width; val h = size.height
    for (i in 0..2) {
        val y = h * (0.36f + i * 0.18f)
        val p = Path().apply { moveTo(w * 0.12f, y); quadraticTo(w * 0.32f, y - 18f, w * 0.50f, y); quadraticTo(w * 0.68f, y + 18f, w * 0.88f, y) }
        drawPath(p, if (i % 2 == 0) c1 else c2, style = Stroke(12f, cap = StrokeCap.Round))
    }
}

private fun DrawScope.drawBeachScene() {
    val w = size.width; val h = size.height
    drawCircle(Color(0xFFFACC15), w * 0.14f, Offset(w * 0.72f, h * 0.28f))
    drawRect(Color(0xFF38BDF8), Offset(w * 0.12f, h * 0.52f), Size(w * 0.76f, h * 0.16f))
    drawRoundRect(Color(0xFFFDE68A), Offset(w * 0.12f, h * 0.64f), Size(w * 0.76f, h * 0.20f), CornerRadius(12f, 12f))
}

private fun DrawScope.drawIslandScene() {
    val w = size.width; val h = size.height
    drawRect(Color(0xFF228BE6), Offset(w * 0.10f, h * 0.68f), Size(w * 0.80f, h * 0.16f))
    drawArc(Color(0xFFFDE68A), 180f, 180f, true, Offset(w * 0.20f, h * 0.52f), Size(w * 0.60f, h * 0.36f))
    drawPalmTree()
}

private fun DrawScope.drawDesertScene() {
    val w = size.width; val h = size.height
    drawCircle(Color(0xFFFACC15), w * 0.14f, Offset(w * 0.74f, h * 0.26f))
    drawArc(Color(0xFFF59F00), 180f, 180f, true, Offset(w * 0.10f, h * 0.48f), Size(w * 0.56f, h * 0.68f))
    drawArc(Color(0xFFD97706), 180f, 180f, true, Offset(w * 0.36f, h * 0.54f), Size(w * 0.54f, h * 0.60f))
}

private fun DrawScope.drawVolcanoScene() {
    val w = size.width; val h = size.height
    val m = Path().apply { moveTo(w * 0.16f, h * 0.84f); lineTo(w * 0.38f, h * 0.36f); lineTo(w * 0.62f, h * 0.36f); lineTo(w * 0.84f, h * 0.84f); close() }
    drawPath(m, Color(0xFF57534E))
    drawCircle(Color(0xFFEF4444), w * 0.12f, Offset(w * 0.50f, h * 0.32f))
    drawCircle(Color(0xFFFACC15), w * 0.08f, Offset(w * 0.50f, h * 0.24f))
}

private fun DrawScope.drawWaterfallScene() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF64748B), Offset(w * 0.14f, h * 0.22f), Size(w * 0.72f, h * 0.62f), CornerRadius(14f, 14f))
    drawRoundRect(Color(0xFF38BDF8), Offset(w * 0.36f, h * 0.22f), Size(w * 0.28f, h * 0.60f), CornerRadius(10f, 10f))
    drawOval(Color(0xFFBAE6FD), Offset(w * 0.26f, h * 0.74f), Size(w * 0.48f, h * 0.12f))
}

private fun DrawScope.drawCaveScene() {
    val w = size.width; val h = size.height
    drawArc(Color(0xFF64748B), 180f, 180f, true, Offset(w * 0.12f, h * 0.24f), Size(w * 0.76f, h * 1.18f))
    drawArc(Color(0xFF0F172A), 180f, 180f, true, Offset(w * 0.30f, h * 0.48f), Size(w * 0.40f, h * 0.72f))
}

/* ==================== VEHICLES, CITY & DIRECTIONS ==================== */
private fun DrawScope.drawCar(col: Color, taxiSign: Boolean = false) {
    val w = size.width; val h = size.height
    if (taxiSign) drawRoundRect(Color(0xFF1E293B), Offset(w * 0.42f, h * 0.24f), Size(w * 0.16f, h * 0.08f), CornerRadius(4f, 4f))
    drawRoundRect(col, Offset(w * 0.24f, h * 0.32f), Size(w * 0.52f, h * 0.26f), CornerRadius(16f, 16f))
    drawRoundRect(Color(0xFFBAE6FD), Offset(w * 0.30f, h * 0.36f), Size(w * 0.40f, h * 0.14f), CornerRadius(8f, 8f))
    drawRoundRect(col, Offset(w * 0.12f, h * 0.48f), Size(w * 0.76f, h * 0.24f), CornerRadius(14f, 14f))
    drawCircle(Color(0xFF1E293B), w * 0.10f, Offset(w * 0.28f, h * 0.74f))
    drawCircle(Color(0xFF1E293B), w * 0.10f, Offset(w * 0.72f, h * 0.74f))
}

private fun DrawScope.drawBus() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFFFACC15), Offset(w * 0.14f, h * 0.28f), Size(w * 0.72f, h * 0.46f), CornerRadius(14f, 14f))
    for (i in 0..2) drawRoundRect(Color(0xFFBAE6FD), Offset(w * (0.20f + i * 0.20f), h * 0.34f), Size(w * 0.16f, h * 0.18f), CornerRadius(6f, 6f))
    drawCircle(Color(0xFF1E293B), w * 0.09f, Offset(w * 0.28f, h * 0.76f))
    drawCircle(Color(0xFF1E293B), w * 0.09f, Offset(w * 0.72f, h * 0.76f))
}

private fun DrawScope.drawTrain(col: Color) {
    val w = size.width; val h = size.height
    drawRoundRect(col, Offset(w * 0.24f, h * 0.18f), Size(w * 0.52f, h * 0.58f), CornerRadius(18f, 18f))
    drawRoundRect(Color(0xFFBAE6FD), Offset(w * 0.32f, h * 0.26f), Size(w * 0.36f, h * 0.24f), CornerRadius(10f, 10f))
    drawCircle(Color(0xFFFACC15), w * 0.05f, Offset(w * 0.36f, h * 0.64f))
    drawCircle(Color(0xFFFACC15), w * 0.05f, Offset(w * 0.64f, h * 0.64f))
}

private fun DrawScope.drawBicycle(motor: Boolean = false) {
    val w = size.width; val h = size.height
    drawCircle(Color(0xFF1E293B), w * 0.16f, Offset(w * 0.26f, h * 0.68f), style = Stroke(if (motor) 12f else 7f))
    drawCircle(Color(0xFF1E293B), w * 0.16f, Offset(w * 0.74f, h * 0.68f), style = Stroke(if (motor) 12f else 7f))
    drawLine(Color(0xFFE03131), Offset(w * 0.26f, h * 0.68f), Offset(w * 0.48f, h * 0.44f), 8f, StrokeCap.Round)
    drawLine(Color(0xFFE03131), Offset(w * 0.48f, h * 0.44f), Offset(w * 0.74f, h * 0.68f), 8f, StrokeCap.Round)
}

private fun DrawScope.drawAirplane() {
    val w = size.width; val h = size.height
    rotate(-25f) {
        drawRoundRect(Color(0xFF339AF0), Offset(w * 0.14f, h * 0.44f), Size(w * 0.72f, h * 0.14f), CornerRadius(20f, 20f))
        val wing = Path().apply { moveTo(w * 0.42f, h * 0.48f); lineTo(w * 0.56f, h * 0.16f); lineTo(w * 0.62f, h * 0.48f); lineTo(w * 0.56f, h * 0.84f); close() }
        drawPath(wing, Color(0xFF1971C2))
    }
}

private fun DrawScope.drawHelicopter() {
    val w = size.width; val h = size.height
    drawLine(Color(0xFF334155), Offset(w * 0.16f, h * 0.24f), Offset(w * 0.76f, h * 0.24f), 8f, StrokeCap.Round)
    drawLine(Color(0xFF334155), Offset(w * 0.46f, h * 0.24f), Offset(w * 0.46f, h * 0.38f), 7f)
    drawOval(Color(0xFFF59F00), Offset(w * 0.22f, h * 0.36f), Size(w * 0.48f, h * 0.34f))
    drawLine(Color(0xFFF59F00), Offset(w * 0.64f, h * 0.50f), Offset(w * 0.88f, h * 0.46f), 9f, StrokeCap.Round)
}

private fun DrawScope.drawRocket() {
    val w = size.width; val h = size.height
    val flame = Path().apply { moveTo(w * 0.42f, h * 0.72f); lineTo(w * 0.50f, h * 0.90f); lineTo(w * 0.58f, h * 0.72f); close() }
    drawPath(flame, Color(0xFFF97316))
    drawOval(Color(0xFFF1F5F9), Offset(w * 0.34f, h * 0.16f), Size(w * 0.32f, h * 0.58f))
    drawCircle(Color(0xFF38BDF8), w * 0.08f, Offset(w * 0.50f, h * 0.42f))
}

private fun DrawScope.drawShip() {
    val w = size.width; val h = size.height
    drawRoundRect(Color.White, Offset(w * 0.30f, h * 0.32f), Size(w * 0.40f, h * 0.26f), CornerRadius(8f, 8f))
    drawRect(Color(0xFFE03131), Offset(w * 0.44f, h * 0.18f), Size(w * 0.12f, h * 0.14f))
    val hull = Path().apply { moveTo(w * 0.14f, h * 0.56f); lineTo(w * 0.86f, h * 0.56f); lineTo(w * 0.74f, h * 0.80f); lineTo(w * 0.26f, h * 0.80f); close() }
    drawPath(hull, Color(0xFF1E3A8A))
}

private fun DrawScope.drawTruck(col: Color) {
    val w = size.width; val h = size.height
    drawRoundRect(col, Offset(w * 0.12f, h * 0.32f), Size(w * 0.48f, h * 0.40f), CornerRadius(10f, 10f))
    drawRoundRect(col, Offset(w * 0.62f, h * 0.44f), Size(w * 0.24f, h * 0.28f), CornerRadius(10f, 10f))
    drawCircle(Color(0xFF1E293B), w * 0.09f, Offset(w * 0.28f, h * 0.74f))
    drawCircle(Color(0xFF1E293B), w * 0.09f, Offset(w * 0.72f, h * 0.74f))
}

private fun DrawScope.drawBuilding(col: Color) {
    val w = size.width; val h = size.height
    drawRoundRect(col, Offset(w * 0.22f, h * 0.22f), Size(w * 0.56f, h * 0.62f), CornerRadius(10f, 10f))
    for (r in 0..2) for (c in 0..2) drawRoundRect(Color(0xFFFFF3BF), Offset(w * (0.28f + c * 0.16f), h * (0.30f + r * 0.15f)), Size(w * 0.10f, h * 0.10f), CornerRadius(4f, 4f))
}

private fun DrawScope.drawHospital() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFFF1F5F9), Offset(w * 0.20f, h * 0.20f), Size(w * 0.60f, h * 0.64f), CornerRadius(12f, 12f))
    drawLine(Color(0xFFE03131), Offset(w * 0.50f, h * 0.32f), Offset(w * 0.50f, h * 0.56f), 14f, StrokeCap.Round)
    drawLine(Color(0xFFE03131), Offset(w * 0.38f, h * 0.44f), Offset(w * 0.62f, h * 0.44f), 14f, StrokeCap.Round)
}

private fun DrawScope.drawStorefront(awningCol: Color) {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFFFFF8F0), Offset(w * 0.18f, h * 0.34f), Size(w * 0.64f, h * 0.50f), CornerRadius(10f, 10f))
    drawRoundRect(awningCol, Offset(w * 0.14f, h * 0.24f), Size(w * 0.72f, h * 0.18f), CornerRadius(10f, 10f))
    drawRoundRect(Color(0xFF74C0FC), Offset(w * 0.26f, h * 0.50f), Size(w * 0.48f, h * 0.24f), CornerRadius(8f, 8f))
}

private fun DrawScope.drawCinema() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF1E293B), Offset(w * 0.14f, h * 0.26f), Size(w * 0.72f, h * 0.52f), CornerRadius(14f, 14f))
    val play = Path().apply { moveTo(w * 0.42f, h * 0.38f); lineTo(w * 0.64f, h * 0.52f); lineTo(w * 0.42f, h * 0.66f); close() }
    drawPath(play, Color(0xFFFACC15))
}

private fun DrawScope.drawBridge() {
    val w = size.width; val h = size.height
    drawLine(Color(0xFFE03131), Offset(w * 0.10f, h * 0.64f), Offset(w * 0.90f, h * 0.64f), 10f, StrokeCap.Round)
    drawArc(Color(0xFFE03131), 180f, 180f, false, Offset(w * 0.18f, h * 0.34f), Size(w * 0.64f, h * 0.60f), style = Stroke(8f))
}

private fun DrawScope.drawStadium() {
    val w = size.width; val h = size.height
    drawOval(Color(0xFF94A3B8), Offset(w * 0.12f, h * 0.34f), Size(w * 0.76f, h * 0.44f))
    drawOval(Color(0xFF40C057), Offset(w * 0.22f, h * 0.42f), Size(w * 0.56f, h * 0.28f))
}

private fun DrawScope.drawArrowSign(deg: Float, col: Color) {
    val w = size.width; val h = size.height
    drawCircle(col, w * 0.34f, Offset(w * 0.50f, h * 0.50f))
    rotate(deg) {
        drawLine(Color.White, Offset(w * 0.32f, h * 0.50f), Offset(w * 0.66f, h * 0.50f), 12f, StrokeCap.Round)
        drawLine(Color.White, Offset(w * 0.54f, h * 0.36f), Offset(w * 0.68f, h * 0.50f), 12f, StrokeCap.Round)
        drawLine(Color.White, Offset(w * 0.54f, h * 0.64f), Offset(w * 0.68f, h * 0.50f), 12f, StrokeCap.Round)
    }
}

private fun DrawScope.drawTurnSign() {
    val w = size.width; val h = size.height
    drawCircle(Color(0xFF228BE6), w * 0.34f, Offset(w * 0.50f, h * 0.50f))
    val p = Path().apply { moveTo(w * 0.38f, h * 0.68f); lineTo(w * 0.38f, h * 0.42f); lineTo(w * 0.66f, h * 0.42f) }
    drawPath(p, Color.White, style = Stroke(11f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.drawCrosswalk() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF334155), Offset(w * 0.16f, h * 0.20f), Size(w * 0.68f, h * 0.60f), CornerRadius(14f, 14f))
    for (i in 0..3) drawRoundRect(Color.White, Offset(w * (0.24f + i * 0.15f), h * 0.32f), Size(w * 0.08f, h * 0.36f), CornerRadius(4f, 4f))
}

private fun DrawScope.drawTrafficLight() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF1E293B), Offset(w * 0.34f, h * 0.14f), Size(w * 0.32f, h * 0.72f), CornerRadius(16f, 16f))
    drawCircle(Color(0xFFEF4444), w * 0.085f, Offset(w * 0.50f, h * 0.30f))
    drawCircle(Color(0xFFFACC15), w * 0.085f, Offset(w * 0.50f, h * 0.50f))
    drawCircle(Color(0xFF22C55E), w * 0.085f, Offset(w * 0.50f, h * 0.70f))
}

private fun DrawScope.drawRoundabout() {
    val w = size.width; val h = size.height
    drawCircle(Color(0xFF228BE6), w * 0.34f, Offset(w * 0.50f, h * 0.50f))
    drawCircle(Color.White, w * 0.18f, Offset(w * 0.50f, h * 0.50f), style = Stroke(10f))
}

private fun DrawScope.drawMapIcon() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFFFDE68A), Offset(w * 0.14f, h * 0.24f), Size(w * 0.72f, h * 0.54f), CornerRadius(14f, 14f))
    drawLine(Color(0xFF38BDF8), Offset(w * 0.20f, h * 0.64f), Offset(w * 0.80f, h * 0.36f), 10f, StrokeCap.Round)
    drawCircle(Color(0xFFE03131), w * 0.08f, Offset(w * 0.54f, h * 0.44f))
}

private fun DrawScope.drawCompass() {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)
    drawCircle(Color(0xFF334155), w * 0.34f, c)
    drawCircle(Color.White, w * 0.28f, c)
    val n = Path().apply { moveTo(c.x, c.y - h * 0.22f); lineTo(c.x - w * 0.07f, c.y); lineTo(c.x + w * 0.07f, c.y); close() }
    val s = Path().apply { moveTo(c.x, c.y + h * 0.22f); lineTo(c.x - w * 0.07f, c.y); lineTo(c.x + w * 0.07f, c.y); close() }
    drawPath(n, Color(0xFFE03131)); drawPath(s, Color(0xFF64748B))
}

/* ==================== TIME, COLORS & SHAPES ==================== */
private fun DrawScope.drawSkyTime(top: Color, bot: Color, sunY: Float) {
    val w = size.width; val h = size.height
    drawRoundRect(Brush.verticalGradient(listOf(top, bot)), Offset(w * 0.14f, h * 0.16f), Size(w * 0.72f, h * 0.68f), CornerRadius(24f, 24f))
    drawCircle(Color(0xFFFDE047), w * 0.16f, Offset(w * 0.50f, h * sunY))
}

private fun DrawScope.drawNightSky() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF0F172A), Offset(w * 0.14f, h * 0.16f), Size(w * 0.72f, h * 0.68f), CornerRadius(24f, 24f))
    drawCircle(Color(0xFFFEF08A), w * 0.16f, Offset(w * 0.46f, h * 0.46f))
    drawCircle(Color(0xFF0F172A), w * 0.14f, Offset(w * 0.54f, h * 0.42f))
    drawCircle(Color.White, 5f, Offset(w * 0.70f, h * 0.30f))
    drawCircle(Color.White, 4f, Offset(w * 0.30f, h * 0.66f))
}

private fun DrawScope.drawCalendar() {
    val w = size.width; val h = size.height
    drawRoundRect(Color.White, Offset(w * 0.18f, h * 0.22f), Size(w * 0.64f, h * 0.62f), CornerRadius(14f, 14f))
    drawRoundRect(Color(0xFFE03131), Offset(w * 0.18f, h * 0.22f), Size(w * 0.64f, h * 0.18f), CornerRadius(14f, 14f))
    for (r in 0..1) for (c in 0..2) drawRoundRect(Color(0xFFCBD5E1), Offset(w * (0.28f + c * 0.18f), h * (0.48f + r * 0.16f)), Size(w * 0.10f, h * 0.10f), CornerRadius(4f, 4f))
}

private fun DrawScope.drawColorSplash(light: Color, dark: Color, border: Color? = null) {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.50f)
    drawCircle(Brush.radialGradient(listOf(light, dark), c - Offset(w * 0.12f, h * 0.12f), w * 0.45f), w * 0.34f, c)
    if (border != null) drawCircle(border, w * 0.34f, c, style = Stroke(4f))
    drawOval(Color(0x44FFFFFF), Offset(w * 0.30f, h * 0.26f), Size(w * 0.22f, h * 0.14f))
}

private fun DrawScope.drawPolygonShape(sides: Int, light: Color, dark: Color) {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.52f); val r = w * 0.34f
    val p = Path()
    for (i in 0 until sides) {
        val a = (i * (360.0 / sides) - 90.0) * PI / 180.0
        val x = c.x + r * cos(a).toFloat(); val y = c.y + r * sin(a).toFloat()
        if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
    }
    p.close()
    drawPath(p, Brush.linearGradient(listOf(light, dark)))
}

private fun DrawScope.drawBigStar(light: Color, dark: Color) {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.52f); val r = w * 0.36f
    val p = Path()
    for (i in 0 until 10) {
        val rad = if (i % 2 == 0) r else r * 0.44f
        val a = (i * 36.0 - 90.0) * PI / 180.0
        val x = c.x + rad * cos(a).toFloat(); val y = c.y + rad * sin(a).toFloat()
        if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
    }
    p.close()
    drawPath(p, Brush.linearGradient(listOf(light, dark)))
}

private fun DrawScope.drawCrescent() {
    val w = size.width; val h = size.height
    drawCircle(Color(0xFFFACC15), w * 0.30f, Offset(w * 0.46f, h * 0.50f))
    drawCircle(Color(0xFF1E293B), w * 0.25f, Offset(w * 0.60f, h * 0.44f))
}
