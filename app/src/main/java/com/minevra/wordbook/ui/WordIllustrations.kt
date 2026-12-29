package com.minevra.wordbook.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Registry of all words that have handcrafted, rich multi-layer filled vector illustrations.
 */
object WordIllustrationRegistry {

    private val SUPPORTED_KEYS: Set<String> = setOf(
        // Fruits & Vegetables 1
        "apple", "banana", "orange", "grape", "strawberry", "watermelon", "pear", "cherry",
        "lemon", "peach", "pineapple", "mango", "kiwi", "melon",
        "tomato", "potato", "carrot", "onion", "cucumber", "broccoli", "corn", "pepper",
        "lettuce", "mushroom",
        // Fruits & Vegetables 2
        "avocado", "blueberry", "raspberry", "blackberry", "pomegranate", "fig", "plum",
        "apricot", "coconut", "lime", "grapefruit",
        "eggplant", "garlic", "spinach", "cabbage", "cauliflower", "pumpkin", "zucchini",
        "radish", "celery", "pea", "beetroot",
        // Drinks & Beverages
        "water", "milk", "coffee", "tea", "orange_juice", "lemonade", "smoothie",
        "hot_chocolate", "soda", "milkshake", "iced_tea", "espresso", "cappuccino",
        "apple_juice", "sparkling_water", "herbal_tea", "coconut_water", "cocoa",
        // Meals, Dishes & Snacks 1
        "bread", "cheese", "egg", "butter", "sandwich", "pizza", "burger", "pasta",
        "soup", "salad", "rice", "cake", "cookie", "chocolate", "ice_cream", "pancake",
        "donut", "fries", "steak", "chicken", "fish", "popcorn",
        // Kitchen Tools & Cooking Methods
        "knife", "fork", "spoon", "plate", "bowl", "cup", "pan", "pot", "kettle",
        "whisk", "grater", "cutting_board", "oven", "blender", "colander",
        "boil", "fry", "bake", "grill", "chop",
        // Iconic World Cuisine dishes
        "sushi", "ramen", "taco", "croissant", "dumpling", "kebab"
    )

    fun normalizeKey(raw: String): String =
        raw.trim().lowercase().replace(' ', '_').replace('-', '_')

    fun hasIllustration(visualKey: String?): Boolean {
        if (visualKey.isNullOrBlank()) return false
        val norm = normalizeKey(visualKey)
        return norm in SUPPORTED_KEYS ||
            norm in SECTION1_VISUAL_KEYS ||
            norm in SECTION2_VISUAL_KEYS ||
            norm in SECTION3_VISUAL_KEYS ||
            norm in SECTION4_VISUAL_KEYS
    }
}

@Composable
fun WordIllustrationCanvas(
    visualKey: String,
    size: Dp = 148.dp,
    modifier: Modifier = Modifier
) {
    val key = WordIllustrationRegistry.normalizeKey(visualKey)
    Canvas(modifier = modifier.size(size)) {
        // Subtle soft ground shadow
        drawOval(
            color = Color.Black.copy(alpha = 0.09f),
            topLeft = Offset(this.size.width * 0.22f, this.size.height * 0.84f),
            size = Size(this.size.width * 0.56f, this.size.height * 0.10f)
        )
        when (key) {
            // ===== FRUITS 1 =====
            "apple" -> drawApple()
            "banana" -> drawBanana()
            "orange" -> drawCitrusBall(Color(0xFFFFA94D), Color(0xFFEA580C), showLeaf = true)
            "grape" -> drawGrape()
            "strawberry" -> drawStrawberry()
            "watermelon" -> drawWatermelon()
            "pear" -> drawPear()
            "cherry" -> drawCherry()
            "lemon" -> drawLemonOrLime(Color(0xFFFFF066), Color(0xFFEAB308))
            "peach" -> drawPeach()
            "pineapple" -> drawPineapple()
            "mango" -> drawMango()
            "kiwi" -> drawKiwi()
            "melon" -> drawMelon()
            // ===== VEGETABLES 1 =====
            "tomato" -> drawTomato()
            "potato" -> drawPotato()
            "carrot" -> drawCarrot()
            "onion" -> drawOnion()
            "cucumber" -> drawCucumber(Color(0xFF40C057), Color(0xFF1B7A34), bumps = true)
            "broccoli" -> drawBroccoli(Color(0xFF40C057), Color(0xFF2B8A3E), Color(0xFF74C69D))
            "corn" -> drawCorn()
            "pepper" -> drawBellPepper()
            "lettuce" -> drawLeafyHead(Color(0xFF8CE99A), Color(0xFF37B24D), Color(0xFF2B8A3E))
            "mushroom" -> drawMushroom()
            // ===== FRUITS 2 =====
            "avocado" -> drawAvocado()
            "blueberry" -> drawBlueberryCluster()
            "raspberry" -> drawDrupeletBerry(Color(0xFFF03E3E), Color(0xFFA61E4D))
            "blackberry" -> drawDrupeletBerry(Color(0xFF3B1F54), Color(0xFF1A0D2E))
            "pomegranate" -> drawPomegranate()
            "fig" -> drawFig()
            "plum" -> drawPlumOrApricot(Color(0xFF9C36B5), Color(0xFF5F1E7A), Color(0xFFCE93D8))
            "apricot" -> drawPlumOrApricot(Color(0xFFFFB74D), Color(0xFFEA580C), Color(0xFFFFE0B2))
            "coconut" -> drawCoconut()
            "lime" -> drawLemonOrLime(Color(0xFF82C91E), Color(0xFF2B8A3E))
            "grapefruit" -> drawGrapefruit()
            // ===== VEGETABLES 2 =====
            "eggplant" -> drawEggplant()
            "garlic" -> drawGarlic()
            "spinach" -> drawSpinachLeaves()
            "cabbage" -> drawLeafyHead(Color(0xFF69DB7C), Color(0xFF2F9E44), Color(0xFF1E7E34))
            "cauliflower" -> drawBroccoli(Color(0xFFFFFBF0), Color(0xFFE9E2D0), Color(0xFF51CF66))
            "pumpkin" -> drawPumpkin()
            "zucchini" -> drawCucumber(Color(0xFF2F9E44), Color(0xFF14532D), bumps = false)
            "radish" -> drawRadish()
            "celery" -> drawCelery()
            "pea" -> drawPeaPod()
            "beetroot" -> drawBeetroot()
            // ===== DRINKS =====
            "water" -> drawTallGlass(Color(0xFF74C0FC), Color(0xFF228BE6), hasIce = true)
            "sparkling_water" -> drawTallGlass(Color(0xFFA5D8FF), Color(0xFF339AF0), hasBubbles = true)
            "milk" -> drawTallGlass(Color(0xFFFFFFFF), Color(0xFFE9ECEF), hasOutline = true)
            "orange_juice" -> drawTallGlass(Color(0xFFFFA94D), Color(0xFFF76707), hasStraw = true, citrusRim = Color(0xFFFF922B))
            "apple_juice" -> drawTallGlass(Color(0xFFFCC419), Color(0xFFD97706), hasStraw = true)
            "lemonade" -> drawTallGlass(Color(0xFFFFF3BF), Color(0xFFFAB005), hasIce = true, hasStraw = true, citrusRim = Color(0xFFFFE066))
            "iced_tea" -> drawTallGlass(Color(0xFFD97706), Color(0xFF92400E), hasIce = true, hasStraw = true, citrusRim = Color(0xFFFFE066))
            "soda" -> drawSodaCan()
            "smoothie" -> drawSmoothieCup(Color(0xFFF783AC), Color(0xFFD6336C), whipped = false)
            "milkshake" -> drawSmoothieCup(Color(0xFFFFC9C9), Color(0xFFF06595), whipped = true)
            "coffee" -> drawWarmMug(Color(0xFF495057), Color(0xFF212529), Color(0xFF6F4E37), steam = true)
            "tea" -> drawTeaCup(Color(0xFF20C997), Color(0xFFD97706), hasBag = true)
            "herbal_tea" -> drawTeaCup(Color(0xFF51CF66), Color(0xFF94D82D), hasLeaf = true)
            "hot_chocolate" -> drawWarmMug(Color(0xFFE03131), Color(0xFFA61E4D), Color(0xFF5C3A21), steam = true, marshmallows = true)
            "cocoa" -> drawWarmMug(Color(0xFF845EF7), Color(0xFF5F3DC4), Color(0xFF4A2C1D), steam = true, marshmallows = true)
            "espresso" -> drawEspressoCup()
            "cappuccino" -> drawWarmMug(Color(0xFFFD7E14), Color(0xFFD9480F), Color(0xFFF8F0E5), steam = true, foam = true)
            "coconut_water" -> drawCoconutDrink()
            // ===== MEALS, DISHES & SNACKS 1 =====
            "bread" -> drawBreadLoaf()
            "cheese" -> drawCheeseWedge()
            "egg" -> drawFriedEgg()
            "butter" -> drawButterStick()
            "sandwich" -> drawSandwich()
            "pizza" -> drawPizzaSlice()
            "burger" -> drawBurger()
            "pasta" -> drawPastaBowl()
            "soup" -> drawSoupBowl()
            "salad" -> drawSaladBowl()
            "rice" -> drawRiceBowl()
            "cake" -> drawCakeSlice()
            "cookie" -> drawCookie()
            "chocolate" -> drawChocolateBar()
            "ice_cream" -> drawIceCreamCone()
            "pancake" -> drawPancakeStack()
            "donut" -> drawDonut()
            "fries" -> drawFriesBox()
            "steak" -> drawSteak()
            "chicken" -> drawChickenDrumstick()
            "fish" -> drawCookedFish()
            "popcorn" -> drawPopcornBucket()
            // ===== KITCHEN TOOLS & COOKING METHODS =====
            "knife" -> drawKnife()
            "fork" -> drawFork()
            "spoon" -> drawSpoon()
            "plate" -> drawPlate()
            "bowl" -> drawEmptyBowl()
            "cup" -> drawWarmMug(Color(0xFF339AF0), Color(0xFF1971C2), Color(0xFFD0EBFF), steam = false)
            "pan" -> drawFryingPan(withFlame = false)
            "pot" -> drawCookingPot(boiling = false)
            "kettle" -> drawKettle()
            "whisk" -> drawWhisk()
            "grater" -> drawGrater()
            "cutting_board" -> drawCuttingBoard()
            "oven" -> drawOven(baking = false)
            "blender" -> drawBlender()
            "colander" -> drawColander()
            "boil" -> drawCookingPot(boiling = true)
            "fry" -> drawFryingPan(withFlame = true)
            "bake" -> drawOven(baking = true)
            "grill" -> drawGrill()
            "chop" -> drawChopScene()
            // ===== WORLD CUISINE =====
            "sushi" -> drawSushi()
            "ramen" -> drawRamen()
            "taco" -> drawTaco()
            "croissant" -> drawCroissant()
            "dumpling" -> drawDumpling()
            "kebab" -> drawKebab()
            else -> if (!drawSection1Illustration(key)) {
                if (!drawSection2Illustration(key)) {
                    if (!drawSection3Illustration(key)) {
                        drawSection4Illustration(key)
                    }
                }
            }
        }
    }
}

/* ==================== HELPER: STEM + LEAF ==================== */
private fun DrawScope.drawStemAndLeaf(stemStart: Offset, stemEnd: Offset, leafRight: Boolean = true) {
    drawLine(Color(0xFF6B4226), stemStart, stemEnd, strokeWidth = size.width * 0.042f, cap = StrokeCap.Round)
    val dir = if (leafRight) 1f else -1f
    val lx = stemEnd.x
    val ly = stemEnd.y + size.height * 0.04f
    val leaf = Path().apply {
        moveTo(lx, ly)
        quadraticTo(lx + dir * size.width * 0.16f, ly - size.height * 0.12f, lx + dir * size.width * 0.22f, ly - size.height * 0.02f)
        quadraticTo(lx + dir * size.width * 0.12f, ly + size.height * 0.08f, lx, ly)
        close()
    }
    drawPath(leaf, Brush.linearGradient(listOf(Color(0xFF51CF66), Color(0xFF2B8A3E))))
}

/* ==================== FRUITS 1 ==================== */
private fun DrawScope.drawApple() {
    val w = size.width; val h = size.height
    drawStemAndLeaf(Offset(w * 0.50f, h * 0.30f), Offset(w * 0.48f, h * 0.15f))
    val body = Path().apply {
        moveTo(w * 0.50f, h * 0.31f)
        cubicTo(w * 0.30f, h * 0.20f, w * 0.12f, h * 0.36f, w * 0.18f, h * 0.62f)
        cubicTo(w * 0.24f, h * 0.84f, w * 0.42f, h * 0.88f, w * 0.50f, h * 0.82f)
        cubicTo(w * 0.58f, h * 0.88f, w * 0.76f, h * 0.84f, w * 0.82f, h * 0.62f)
        cubicTo(w * 0.88f, h * 0.36f, w * 0.70f, h * 0.20f, w * 0.50f, h * 0.31f)
        close()
    }
    drawPath(body, Brush.radialGradient(listOf(Color(0xFFFF6B6B), Color(0xFFE03131), Color(0xFFA61E24)), Offset(w * 0.38f, h * 0.42f), w * 0.52f))
    drawOval(Color(0x66FFFFFF), Offset(w * 0.26f, h * 0.38f), Size(w * 0.11f, h * 0.18f))
}

private fun DrawScope.drawBanana() {
    val w = size.width; val h = size.height
    val body = Path().apply {
        moveTo(w * 0.74f, h * 0.20f)
        cubicTo(w * 0.86f, h * 0.46f, w * 0.64f, h * 0.84f, w * 0.18f, h * 0.74f)
        cubicTo(w * 0.14f, h * 0.72f, w * 0.14f, h * 0.66f, w * 0.20f, h * 0.64f)
        cubicTo(w * 0.52f, h * 0.64f, w * 0.68f, h * 0.44f, w * 0.66f, h * 0.22f)
        close()
    }
    drawPath(body, Brush.linearGradient(listOf(Color(0xFFFFF066), Color(0xFFFACC15), Color(0xFFEAB308))))
    val ridge = Path().apply {
        moveTo(w * 0.70f, h * 0.28f)
        cubicTo(w * 0.72f, h * 0.52f, w * 0.52f, h * 0.74f, w * 0.24f, h * 0.70f)
    }
    drawPath(ridge, Color(0x88FFF9DB), style = Stroke(w * 0.03f, cap = StrokeCap.Round))
    drawRoundRect(Color(0xFF6B4226), Offset(w * 0.66f, h * 0.14f), Size(w * 0.08f, h * 0.10f), CornerRadius(6f, 6f))
    drawCircle(Color(0xFF5C3A21), w * 0.028f, Offset(w * 0.17f, h * 0.70f))
}

private fun DrawScope.drawCitrusBall(light: Color, dark: Color, showLeaf: Boolean) {
    val w = size.width; val h = size.height
    if (showLeaf) drawStemAndLeaf(Offset(w * 0.50f, h * 0.24f), Offset(w * 0.50f, h * 0.16f))
    drawCircle(Brush.radialGradient(listOf(light, dark), Offset(w * 0.38f, h * 0.40f), w * 0.42f), w * 0.32f, Offset(w * 0.50f, h * 0.54f))
    drawOval(Color(0x55FFFFFF), Offset(w * 0.28f, h * 0.35f), Size(w * 0.12f, h * 0.17f))
    listOf(0.62f to 0.58f, 0.68f to 0.50f, 0.58f to 0.68f, 0.44f to 0.70f).forEach { (xf, yf) ->
        drawCircle(dark.copy(alpha = 0.45f), w * 0.015f, Offset(w * xf, h * yf))
    }
}

private fun DrawScope.drawGrape() {
    val w = size.width; val h = size.height
    drawStemAndLeaf(Offset(w * 0.50f, h * 0.26f), Offset(w * 0.50f, h * 0.14f))
    val coords = listOf(
        0.34f to 0.36f, 0.50f to 0.34f, 0.66f to 0.36f,
        0.38f to 0.49f, 0.52f to 0.48f, 0.64f to 0.50f,
        0.43f to 0.62f, 0.57f to 0.62f,
        0.50f to 0.74f
    )
    coords.forEach { (xf, yf) ->
        val c = Offset(w * xf, h * yf)
        drawCircle(Brush.radialGradient(listOf(Color(0xFFB197FC), Color(0xFF7048E8), Color(0xFF4C1D95)), c - Offset(w * 0.03f, h * 0.03f), w * 0.14f), w * 0.105f, c)
        drawCircle(Color(0x66FFFFFF), w * 0.025f, c - Offset(w * 0.035f, h * 0.035f))
    }
}

private fun DrawScope.drawStrawberry() {
    val w = size.width; val h = size.height
    val berry = Path().apply {
        moveTo(w * 0.50f, h * 0.28f)
        cubicTo(w * 0.20f, h * 0.24f, w * 0.18f, h * 0.56f, w * 0.50f, h * 0.86f)
        cubicTo(w * 0.82f, h * 0.56f, w * 0.80f, h * 0.24f, w * 0.50f, h * 0.28f)
        close()
    }
    drawPath(berry, Brush.radialGradient(listOf(Color(0xFFFF6B6B), Color(0xFFE03131), Color(0xFFC92A2A)), Offset(w * 0.42f, h * 0.42f), w * 0.48f))
    // Seeds
    listOf(0.38f to 0.44f, 0.52f to 0.42f, 0.62f to 0.46f, 0.42f to 0.57f, 0.56f to 0.58f, 0.49f to 0.70f).forEach { (xf, yf) ->
        drawOval(Color(0xFFFFE066), Offset(w * xf, h * yf), Size(w * 0.032f, h * 0.048f))
    }
    // Green leafy crown
    val crown = Path().apply {
        moveTo(w * 0.50f, h * 0.22f)
        lineTo(w * 0.30f, h * 0.26f); lineTo(w * 0.40f, h * 0.34f)
        lineTo(w * 0.50f, h * 0.28f); lineTo(w * 0.60f, h * 0.34f)
        lineTo(w * 0.70f, h * 0.26f); close()
    }
    drawPath(crown, Color(0xFF2F9E44))
    drawLine(Color(0xFF2B8A3E), Offset(w * 0.50f, h * 0.24f), Offset(w * 0.50f, h * 0.14f), strokeWidth = w * 0.04f, cap = StrokeCap.Round)
}

private fun DrawScope.drawWatermelon() {
    val w = size.width; val h = size.height
    // Green rind semicircle
    drawArc(Color(0xFF2B8A3E), 10f, 160f, true, Offset(w * 0.10f, h * 0.12f), Size(w * 0.80f, h * 0.74f))
    drawArc(Color(0xFFD8F5A2), 12f, 156f, true, Offset(w * 0.15f, h * 0.16f), Size(w * 0.70f, h * 0.66f))
    drawArc(Brush.radialGradient(listOf(Color(0xFFFF6B6B), Color(0xFFE03131)), Offset(w * 0.5f, h * 0.48f), w * 0.35f), 14f, 152f, true, Offset(w * 0.18f, h * 0.19f), Size(w * 0.64f, h * 0.60f))
    // Black seeds
    listOf(0.36f to 0.56f, 0.46f to 0.64f, 0.56f to 0.62f, 0.64f to 0.54f, 0.50f to 0.52f).forEach { (xf, yf) ->
        drawOval(Color(0xFF1F2937), Offset(w * xf, h * yf), Size(w * 0.036f, h * 0.055f))
    }
}

private fun DrawScope.drawPear() {
    val w = size.width; val h = size.height
    drawStemAndLeaf(Offset(w * 0.50f, h * 0.24f), Offset(w * 0.49f, h * 0.13f))
    val pear = Path().apply {
        moveTo(w * 0.50f, h * 0.22f)
        cubicTo(w * 0.38f, h * 0.22f, w * 0.36f, h * 0.42f, w * 0.26f, h * 0.56f)
        cubicTo(w * 0.18f, h * 0.72f, w * 0.30f, h * 0.86f, w * 0.50f, h * 0.86f)
        cubicTo(w * 0.70f, h * 0.86f, w * 0.82f, h * 0.72f, w * 0.74f, h * 0.56f)
        cubicTo(w * 0.64f, h * 0.42f, w * 0.62f, h * 0.22f, w * 0.50f, h * 0.22f)
        close()
    }
    drawPath(pear, Brush.radialGradient(listOf(Color(0xFFD8F5A2), Color(0xFF94D82D), Color(0xFF5C940D)), Offset(w * 0.40f, h * 0.52f), w * 0.48f))
    drawOval(Color(0x66FFFFFF), Offset(w * 0.32f, h * 0.54f), Size(w * 0.09f, h * 0.16f))
}

private fun DrawScope.drawCherry() {
    val w = size.width; val h = size.height
    val s1 = Path().apply { moveTo(w * 0.34f, h * 0.60f); quadraticTo(w * 0.42f, h * 0.30f, w * 0.56f, h * 0.18f) }
    val s2 = Path().apply { moveTo(w * 0.66f, h * 0.64f); quadraticTo(w * 0.64f, h * 0.34f, w * 0.56f, h * 0.18f) }
    drawPath(s1, Color(0xFF2B8A3E), style = Stroke(w * 0.036f, cap = StrokeCap.Round))
    drawPath(s2, Color(0xFF2B8A3E), style = Stroke(w * 0.036f, cap = StrokeCap.Round))
    drawStemAndLeaf(Offset(w * 0.56f, h * 0.18f), Offset(w * 0.56f, h * 0.14f))
    listOf(Offset(w * 0.34f, h * 0.68f), Offset(w * 0.65f, h * 0.72f)).forEach { c ->
        drawCircle(Brush.radialGradient(listOf(Color(0xFFFF6B6B), Color(0xFFC92A2A), Color(0xFF7F1D1D)), c - Offset(w * 0.05f, h * 0.05f), w * 0.22f), w * 0.16f, c)
        drawCircle(Color(0x77FFFFFF), w * 0.042f, c - Offset(w * 0.055f, h * 0.055f))
    }
}

private fun DrawScope.drawLemonOrLime(light: Color, dark: Color) {
    val w = size.width; val h = size.height
    rotate(-20f) {
        drawOval(Brush.radialGradient(listOf(light, dark), Offset(w * 0.42f, h * 0.42f), w * 0.45f), Offset(w * 0.16f, h * 0.28f), Size(w * 0.68f, h * 0.46f))
        drawCircle(dark, w * 0.055f, Offset(w * 0.15f, h * 0.51f))
        drawCircle(dark, w * 0.055f, Offset(w * 0.85f, h * 0.51f))
        drawOval(Color(0x66FFFFFF), Offset(w * 0.30f, h * 0.35f), Size(w * 0.24f, h * 0.10f))
    }
    drawStemAndLeaf(Offset(w * 0.56f, h * 0.26f), Offset(w * 0.56f, h * 0.20f))
}

private fun DrawScope.drawPeach() {
    val w = size.width; val h = size.height
    drawStemAndLeaf(Offset(w * 0.50f, h * 0.28f), Offset(w * 0.50f, h * 0.16f))
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFFD8A8), Color(0xFFFF922B), Color(0xFFF06595)), Offset(w * 0.38f, h * 0.42f), w * 0.44f), w * 0.31f, Offset(w * 0.50f, h * 0.55f))
    val crease = Path().apply {
        moveTo(w * 0.52f, h * 0.28f)
        quadraticTo(w * 0.62f, h * 0.54f, w * 0.50f, h * 0.84f)
    }
    drawPath(crease, Color(0x44C92A2A), style = Stroke(w * 0.03f, cap = StrokeCap.Round))
    drawOval(Color(0x55FFFFFF), Offset(w * 0.28f, h * 0.38f), Size(w * 0.10f, h * 0.16f))
}

private fun DrawScope.drawPineapple() {
    val w = size.width; val h = size.height
    // Spiky green crown
    val leaves = listOf(-26f, -12f, 0f, 12f, 26f)
    leaves.forEach { deg ->
        rotate(deg, pivot = Offset(w * 0.50f, h * 0.36f)) {
            val lp = Path().apply {
                moveTo(w * 0.50f, h * 0.38f)
                lineTo(w * 0.44f, h * 0.16f)
                lineTo(w * 0.50f, h * 0.10f)
                lineTo(w * 0.56f, h * 0.16f)
                close()
            }
            drawPath(lp, if (deg == 0f) Color(0xFF40C057) else Color(0xFF2B8A3E))
        }
    }
    drawOval(Brush.verticalGradient(listOf(Color(0xFFFFD43B), Color(0xFFF59F00), Color(0xFFD97706)), h * 0.34f, h * 0.88f), Offset(w * 0.24f, h * 0.34f), Size(w * 0.52f, h * 0.54f))
    // Crisscross diamond texture
    for (i in 0..3) {
        val y = h * (0.44f + i * 0.10f)
        drawLine(Color(0x5592400E), Offset(w * 0.30f, y), Offset(w * 0.70f, y + h * 0.08f), strokeWidth = 3f)
        drawLine(Color(0x5592400E), Offset(w * 0.70f, y), Offset(w * 0.30f, y + h * 0.08f), strokeWidth = 3f)
    }
}

private fun DrawScope.drawMango() {
    val w = size.width; val h = size.height
    drawStemAndLeaf(Offset(w * 0.48f, h * 0.24f), Offset(w * 0.48f, h * 0.14f))
    rotate(18f) {
        drawOval(
            Brush.linearGradient(listOf(Color(0xFFFF6B6B), Color(0xFFFFA94D), Color(0xFFFFD43B), Color(0xFF82C91E))),
            Offset(w * 0.24f, h * 0.22f),
            Size(w * 0.52f, h * 0.64f)
        )
        drawOval(Color(0x55FFFFFF), Offset(w * 0.34f, h * 0.32f), Size(w * 0.10f, h * 0.20f))
    }
}

private fun DrawScope.drawKiwi() {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.52f)
    drawCircle(Color(0xFF8D6E63), w * 0.34f, c)
    drawCircle(Brush.radialGradient(listOf(Color(0xFFD8F5A2), Color(0xFF74B816)), c, w * 0.30f), w * 0.29f, c)
    drawCircle(Color(0xFFF4FCE3), w * 0.09f, c)
    for (i in 0 until 12) {
        val a = (i * 30.0) * PI / 180.0
        val sx = c.x + (w * 0.16f) * cos(a).toFloat()
        val sy = c.y + (h * 0.16f) * sin(a).toFloat()
        drawCircle(Color(0xFF1F2937), w * 0.022f, Offset(sx, sy))
    }
}

private fun DrawScope.drawMelon() {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.54f)
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFFE066), Color(0xFF94D82D), Color(0xFF5C940D)), c - Offset(w * 0.1f, h * 0.1f), w * 0.42f), w * 0.33f, c)
    for (deg in listOf(-28f, 0f, 28f)) {
        drawOval(Color(0x33FFFFFF), Offset(w * (0.34f + deg * 0.002f), h * 0.22f), Size(w * 0.32f, h * 0.64f), style = Stroke(3.5f))
    }
    drawStemAndLeaf(Offset(w * 0.50f, h * 0.22f), Offset(w * 0.50f, h * 0.13f))
}

/* ==================== VEGETABLES 1 ==================== */
private fun DrawScope.drawTomato() {
    val w = size.width; val h = size.height
    drawOval(Brush.radialGradient(listOf(Color(0xFFFF6B6B), Color(0xFFFA5252), Color(0xFFC92A2A)), Offset(w * 0.38f, h * 0.42f), w * 0.46f), Offset(w * 0.16f, h * 0.28f), Size(w * 0.68f, h * 0.56f))
    drawOval(Color(0x55FFFFFF), Offset(w * 0.26f, h * 0.38f), Size(w * 0.14f, h * 0.10f))
    val star = Path().apply {
        moveTo(w * 0.50f, h * 0.20f); lineTo(w * 0.36f, h * 0.30f); lineTo(w * 0.46f, h * 0.36f)
        lineTo(w * 0.50f, h * 0.30f); lineTo(w * 0.54f, h * 0.36f); lineTo(w * 0.64f, h * 0.30f); close()
    }
    drawPath(star, Color(0xFF2B8A3E))
}

private fun DrawScope.drawPotato() {
    val w = size.width; val h = size.height
    rotate(-12f) {
        drawOval(Brush.radialGradient(listOf(Color(0xFFE6C29F), Color(0xFFC2915E), Color(0xFF8D633A)), Offset(w * 0.38f, h * 0.42f), w * 0.48f), Offset(w * 0.16f, h * 0.30f), Size(w * 0.68f, h * 0.46f))
        listOf(0.34f to 0.48f, 0.56f to 0.44f, 0.64f to 0.60f, 0.42f to 0.62f).forEach { (xf, yf) ->
            drawCircle(Color(0xFF6B4226).copy(alpha = 0.45f), w * 0.025f, Offset(w * xf, h * yf))
        }
    }
}

private fun DrawScope.drawCarrot() {
    val w = size.width; val h = size.height
    // Leafy green fronds
    for (deg in listOf(-24f, 0f, 24f)) {
        rotate(deg, Offset(w * 0.50f, h * 0.26f)) {
            drawOval(Color(0xFF40C057), Offset(w * 0.45f, h * 0.10f), Size(w * 0.10f, h * 0.18f))
        }
    }
    val body = Path().apply {
        moveTo(w * 0.32f, h * 0.28f)
        quadraticTo(w * 0.50f, h * 0.22f, w * 0.68f, h * 0.28f)
        lineTo(w * 0.52f, h * 0.86f)
        quadraticTo(w * 0.50f, h * 0.89f, w * 0.48f, h * 0.86f)
        close()
    }
    drawPath(body, Brush.horizontalGradient(listOf(Color(0xFFFFA94D), Color(0xFFF76707), Color(0xFFD9480F))))
    for (i in 0..3) {
        val y = h * (0.38f + i * 0.11f)
        drawLine(Color(0x669C3608), Offset(w * 0.40f, y), Offset(w * 0.56f, y), strokeWidth = 3.5f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawOnion() {
    val w = size.width; val h = size.height
    drawLine(Color(0xFF51CF66), Offset(w * 0.50f, h * 0.26f), Offset(w * 0.44f, h * 0.12f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
    drawLine(Color(0xFF40C057), Offset(w * 0.50f, h * 0.26f), Offset(w * 0.56f, h * 0.12f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
    val bulb = Path().apply {
        moveTo(w * 0.50f, h * 0.24f)
        cubicTo(w * 0.16f, h * 0.40f, w * 0.16f, h * 0.82f, w * 0.50f, h * 0.84f)
        cubicTo(w * 0.84f, h * 0.82f, w * 0.84f, h * 0.40f, w * 0.50f, h * 0.24f)
        close()
    }
    drawPath(bulb, Brush.radialGradient(listOf(Color(0xFFE599F7), Color(0xFFAE3EC9), Color(0xFF701A75)), Offset(w * 0.42f, h * 0.50f), w * 0.45f))
    drawOval(Color(0x33FFFFFF), Offset(w * 0.36f, h * 0.34f), Size(w * 0.28f, h * 0.46f), style = Stroke(3.5f))
}

private fun DrawScope.drawCucumber(light: Color, dark: Color, bumps: Boolean) {
    val w = size.width; val h = size.height
    rotate(-35f) {
        drawRoundRect(Brush.verticalGradient(listOf(light, dark), h * 0.34f, h * 0.66f), Offset(w * 0.12f, h * 0.37f), Size(w * 0.76f, h * 0.26f), CornerRadius(w * 0.13f, w * 0.13f))
        if (bumps) {
            listOf(0.28f to 0.46f, 0.46f to 0.54f, 0.64f to 0.45f, 0.74f to 0.55f).forEach { (xf, yf) ->
                drawCircle(dark.copy(alpha = 0.7f), w * 0.024f, Offset(w * xf, h * yf))
            }
        }
        drawLine(Color(0x55FFFFFF), Offset(w * 0.22f, h * 0.43f), Offset(w * 0.72f, h * 0.43f), strokeWidth = 5f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawBroccoli(topLight: Color, topDark: Color, stemColor: Color) {
    val w = size.width; val h = size.height
    drawRoundRect(stemColor, Offset(w * 0.42f, h * 0.52f), Size(w * 0.16f, h * 0.34f), CornerRadius(12f, 12f))
    val puffs = listOf(0.30f to 0.44f, 0.44f to 0.32f, 0.58f to 0.34f, 0.70f to 0.46f, 0.50f to 0.48f)
    puffs.forEach { (xf, yf) ->
        val c = Offset(w * xf, h * yf)
        drawCircle(Brush.radialGradient(listOf(topLight, topDark), c - Offset(6f, 6f), w * 0.20f), w * 0.16f, c)
    }
}

private fun DrawScope.drawCorn() {
    val w = size.width; val h = size.height
    drawOval(Brush.horizontalGradient(listOf(Color(0xFFFFE066), Color(0xFFFAB005))), Offset(w * 0.32f, h * 0.16f), Size(w * 0.36f, h * 0.64f))
    for (r in 0..4) {
        for (col in 0..2) {
            drawCircle(Color(0x66D97706), w * 0.025f, Offset(w * (0.40f + col * 0.10f), h * (0.28f + r * 0.09f)))
        }
    }
    // Green husks
    val leftHusk = Path().apply { moveTo(w * 0.50f, h * 0.86f); quadraticTo(w * 0.18f, h * 0.70f, w * 0.24f, h * 0.42f); quadraticTo(w * 0.38f, h * 0.62f, w * 0.50f, h * 0.80f); close() }
    val rightHusk = Path().apply { moveTo(w * 0.50f, h * 0.86f); quadraticTo(w * 0.82f, h * 0.70f, w * 0.76f, h * 0.42f); quadraticTo(w * 0.62f, h * 0.62f, w * 0.50f, h * 0.80f); close() }
    drawPath(leftHusk, Color(0xFF40C057))
    drawPath(rightHusk, Color(0xFF2F9E44))
}

private fun DrawScope.drawBellPepper() {
    val w = size.width; val h = size.height
    drawLine(Color(0xFF2B8A3E), Offset(w * 0.50f, h * 0.28f), Offset(w * 0.54f, h * 0.14f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
    drawOval(Color(0xFFD9480F), Offset(w * 0.20f, h * 0.28f), Size(w * 0.30f, h * 0.56f))
    drawOval(Color(0xFFD9480F), Offset(w * 0.50f, h * 0.28f), Size(w * 0.30f, h * 0.56f))
    drawOval(Brush.verticalGradient(listOf(Color(0xFFFF6B6B), Color(0xFFE03131))), Offset(w * 0.32f, h * 0.26f), Size(w * 0.36f, h * 0.60f))
    drawOval(Color(0x55FFFFFF), Offset(w * 0.38f, h * 0.34f), Size(w * 0.09f, h * 0.20f))
}

private fun DrawScope.drawLeafyHead(light: Color, mid: Color, dark: Color) {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.52f)
    drawCircle(dark, w * 0.34f, c)
    listOf(0.36f to 0.42f, 0.64f to 0.42f, 0.38f to 0.62f, 0.62f to 0.62f).forEach { (xf, yf) ->
        drawCircle(mid, w * 0.21f, Offset(w * xf, h * yf))
    }
    drawCircle(light, w * 0.19f, c)
    drawArc(Color(0x77FFFFFF), 200f, 120f, false, Offset(w * 0.32f, h * 0.34f), Size(w * 0.36f, h * 0.36f), style = Stroke(5f, cap = StrokeCap.Round))
}

private fun DrawScope.drawMushroom() {
    val w = size.width; val h = size.height
    drawRoundRect(Brush.horizontalGradient(listOf(Color(0xFFFFF8F0), Color(0xFFE6D5C3))), Offset(w * 0.38f, h * 0.50f), Size(w * 0.24f, h * 0.34f), CornerRadius(16f, 16f))
    drawArc(Brush.radialGradient(listOf(Color(0xFFFF6B6B), Color(0xFFC92A2A)), Offset(w * 0.44f, h * 0.34f), w * 0.42f), 180f, 180f, true, Offset(w * 0.14f, h * 0.20f), Size(w * 0.72f, h * 0.64f))
    listOf(0.34f to 0.38f, 0.52f to 0.30f, 0.66f to 0.40f).forEach { (xf, yf) ->
        drawCircle(Color(0xEEFFF5F5), w * 0.055f, Offset(w * xf, h * yf))
    }
}

/* ==================== FRUITS & VEGETABLES 2 ==================== */
private fun DrawScope.drawAvocado() {
    val w = size.width; val h = size.height
    drawOval(Color(0xFF2B580C), Offset(w * 0.24f, h * 0.16f), Size(w * 0.52f, h * 0.70f))
    drawOval(Brush.verticalGradient(listOf(Color(0xFFD8F5A2), Color(0xFF94D82D))), Offset(w * 0.30f, h * 0.22f), Size(w * 0.40f, h * 0.58f))
    drawCircle(Brush.radialGradient(listOf(Color(0xFFA0522D), Color(0xFF5C3A21)), Offset(w * 0.46f, h * 0.56f), w * 0.16f), w * 0.13f, Offset(w * 0.50f, h * 0.60f))
    drawCircle(Color(0x55FFFFFF), w * 0.035f, Offset(w * 0.46f, h * 0.55f))
}

private fun DrawScope.drawBlueberryCluster() {
    val w = size.width; val h = size.height
    listOf(Offset(w * 0.36f, h * 0.58f) to 0.19f, Offset(w * 0.64f, h * 0.60f) to 0.18f, Offset(w * 0.50f, h * 0.42f) to 0.20f).forEach { (c, r) ->
        drawCircle(Brush.radialGradient(listOf(Color(0xFF748FFC), Color(0xFF3B5BDB), Color(0xFF1E3A8A)), c - Offset(w * 0.05f, h * 0.05f), w * r * 1.4f), w * r, c)
        drawCircle(Color(0xFF1E1B4B), w * 0.045f, c - Offset(0f, w * r * 0.55f))
    }
}

private fun DrawScope.drawDrupeletBerry(light: Color, dark: Color) {
    val w = size.width; val h = size.height
    drawStemAndLeaf(Offset(w * 0.50f, h * 0.26f), Offset(w * 0.50f, h * 0.16f))
    val pts = listOf(0.38f to 0.38f, 0.50f to 0.36f, 0.62f to 0.38f, 0.35f to 0.50f, 0.50f to 0.50f, 0.65f to 0.50f, 0.41f to 0.63f, 0.59f to 0.63f, 0.50f to 0.74f)
    pts.forEach { (xf, yf) ->
        val c = Offset(w * xf, h * yf)
        drawCircle(Brush.radialGradient(listOf(light, dark), c - Offset(4f, 4f), w * 0.14f), w * 0.105f, c)
        drawCircle(Color(0x55FFFFFF), w * 0.025f, c - Offset(w * 0.03f, h * 0.03f))
    }
}

private fun DrawScope.drawPomegranate() {
    val w = size.width; val h = size.height
    val crown = Path().apply { moveTo(w * 0.40f, h * 0.26f); lineTo(w * 0.44f, h * 0.14f); lineTo(w * 0.50f, h * 0.22f); lineTo(w * 0.56f, h * 0.14f); lineTo(w * 0.60f, h * 0.26f); close() }
    drawPath(crown, Color(0xFFB91C1C))
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFF6B6B), Color(0xFFC92A2A), Color(0xFF7F1D1D)), Offset(w * 0.40f, h * 0.42f), w * 0.45f), w * 0.32f, Offset(w * 0.50f, h * 0.55f))
    // Jewel seeds window
    drawArc(Color(0xFFFFE3E3), 20f, 95f, true, Offset(w * 0.36f, h * 0.38f), Size(w * 0.42f, h * 0.42f))
    listOf(0.58f to 0.62f, 0.66f to 0.66f, 0.60f to 0.71f).forEach { (xf, yf) ->
        drawCircle(Color(0xFFC92A2A), w * 0.032f, Offset(w * xf, h * yf))
    }
}

private fun DrawScope.drawFig() {
    val w = size.width; val h = size.height
    val fig = Path().apply {
        moveTo(w * 0.50f, h * 0.18f)
        cubicTo(w * 0.42f, h * 0.34f, w * 0.22f, h * 0.46f, w * 0.24f, h * 0.66f)
        cubicTo(w * 0.26f, h * 0.84f, w * 0.74f, h * 0.84f, w * 0.76f, h * 0.66f)
        cubicTo(w * 0.78f, h * 0.46f, w * 0.58f, h * 0.34f, w * 0.50f, h * 0.18f)
        close()
    }
    drawPath(fig, Brush.verticalGradient(listOf(Color(0xFF7048E8), Color(0xFF4C1D95))))
    drawCircle(Color(0xFFFF8787), w * 0.15f, Offset(w * 0.50f, h * 0.64f))
}

private fun DrawScope.drawPlumOrApricot(light: Color, dark: Color, sheen: Color) {
    val w = size.width; val h = size.height
    drawStemAndLeaf(Offset(w * 0.50f, h * 0.26f), Offset(w * 0.50f, h * 0.15f))
    drawOval(Brush.radialGradient(listOf(light, dark), Offset(w * 0.38f, h * 0.42f), w * 0.44f), Offset(w * 0.21f, h * 0.24f), Size(w * 0.58f, h * 0.62f))
    drawOval(sheen.copy(alpha = 0.45f), Offset(w * 0.30f, h * 0.36f), Size(w * 0.11f, h * 0.20f))
}

private fun DrawScope.drawCoconut() {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.52f)
    drawCircle(Brush.radialGradient(listOf(Color(0xFF8D6E63), Color(0xFF4E342E)), c - Offset(10f, 10f), w * 0.42f), w * 0.33f, c)
    drawCircle(Color(0xFFFFFFFF), w * 0.24f, Offset(w * 0.56f, h * 0.56f))
    drawCircle(Color(0xFFE0F2FE), w * 0.16f, Offset(w * 0.56f, h * 0.56f))
}

private fun DrawScope.drawGrapefruit() {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.52f)
    drawCircle(Color(0xFFFFA94D), w * 0.34f, c)
    drawCircle(Color(0xFFFFF4E6), w * 0.30f, c)
    for (i in 0 until 8) {
        drawArc(Color(0xFFFF6B6B), i * 45f + 4f, 37f, true, Offset(w * 0.23f, h * 0.25f), Size(w * 0.54f, h * 0.54f))
    }
    drawCircle(Color(0xFFFFF4E6), w * 0.045f, c)
}

private fun DrawScope.drawEggplant() {
    val w = size.width; val h = size.height
    rotate(-20f) {
        val body = Path().apply {
            moveTo(w * 0.46f, h * 0.24f)
            cubicTo(w * 0.32f, h * 0.38f, w * 0.24f, h * 0.72f, w * 0.46f, h * 0.84f)
            cubicTo(w * 0.68f, h * 0.90f, w * 0.78f, h * 0.66f, w * 0.66f, h * 0.40f)
            cubicTo(w * 0.60f, h * 0.28f, w * 0.54f, h * 0.22f, w * 0.46f, h * 0.24f)
            close()
        }
        drawPath(body, Brush.radialGradient(listOf(Color(0xFF9C36B5), Color(0xFF5F1E7A), Color(0xFF3B0764)), Offset(w * 0.44f, h * 0.46f), w * 0.5f))
        drawOval(Color(0x44FFFFFF), Offset(w * 0.38f, h * 0.48f), Size(w * 0.08f, h * 0.20f))
        val cap = Path().apply { moveTo(w * 0.40f, h * 0.28f); lineTo(w * 0.50f, h * 0.14f); lineTo(w * 0.62f, h * 0.28f); lineTo(w * 0.50f, h * 0.34f); close() }
        drawPath(cap, Color(0xFF2F9E44))
    }
}

private fun DrawScope.drawGarlic() {
    val w = size.width; val h = size.height
    val stem = Path().apply { moveTo(w * 0.46f, h * 0.32f); lineTo(w * 0.50f, h * 0.14f); lineTo(w * 0.54f, h * 0.32f); close() }
    drawPath(stem, Color(0xFFE5DBFF))
    drawOval(Color(0xFFF3F0FF), Offset(w * 0.20f, h * 0.36f), Size(w * 0.28f, h * 0.46f))
    drawOval(Color(0xFFF3F0FF), Offset(w * 0.52f, h * 0.36f), Size(w * 0.28f, h * 0.46f))
    drawOval(Color(0xFFFFFFFF), Offset(w * 0.34f, h * 0.30f), Size(w * 0.32f, h * 0.54f))
    drawOval(Color(0xFFD0BFFF), Offset(w * 0.34f, h * 0.30f), Size(w * 0.32f, h * 0.54f), style = Stroke(3f))
}

private fun DrawScope.drawSpinachLeaves() {
    val w = size.width; val h = size.height
    listOf(-25f to Color(0xFF2B8A3E), 25f to Color(0xFF37B24D), 0f to Color(0xFF51CF66)).forEach { (deg, col) ->
        rotate(deg, Offset(w * 0.50f, h * 0.80f)) {
            drawOval(col, Offset(w * 0.32f, h * 0.20f), Size(w * 0.36f, h * 0.52f))
            drawLine(Color(0x88D8F5A2), Offset(w * 0.50f, h * 0.82f), Offset(w * 0.50f, h * 0.30f), strokeWidth = 4f, cap = StrokeCap.Round)
        }
    }
}

private fun DrawScope.drawPumpkin() {
    val w = size.width; val h = size.height
    drawLine(Color(0xFF2B8A3E), Offset(w * 0.50f, h * 0.30f), Offset(w * 0.56f, h * 0.14f), strokeWidth = w * 0.065f, cap = StrokeCap.Round)
    drawOval(Color(0xFFD9480F), Offset(w * 0.14f, h * 0.30f), Size(w * 0.36f, h * 0.54f))
    drawOval(Color(0xFFD9480F), Offset(w * 0.50f, h * 0.30f), Size(w * 0.36f, h * 0.54f))
    drawOval(Brush.verticalGradient(listOf(Color(0xFFFFA94D), Color(0xFFF76707))), Offset(w * 0.30f, h * 0.28f), Size(w * 0.40f, h * 0.58f))
}

private fun DrawScope.drawRadish() {
    val w = size.width; val h = size.height
    for (deg in listOf(-24f, 0f, 24f)) {
        rotate(deg, Offset(w * 0.50f, h * 0.32f)) {
            drawOval(Color(0xFF40C057), Offset(w * 0.44f, h * 0.10f), Size(w * 0.12f, h * 0.22f))
        }
    }
    drawCircle(Brush.verticalGradient(listOf(Color(0xFFE64980), Color(0xFFF06595), Color(0xFFFFFFFF)), h * 0.30f, h * 0.80f), w * 0.24f, Offset(w * 0.50f, h * 0.54f))
    drawLine(Color(0xFFF8F9FA), Offset(w * 0.50f, h * 0.76f), Offset(w * 0.50f, h * 0.88f), strokeWidth = 5f, cap = StrokeCap.Round)
}

private fun DrawScope.drawCelery() {
    val w = size.width; val h = size.height
    listOf(0.36f to -10f, 0.50f to 0f, 0.64f to 10f).forEach { (xf, deg) ->
        rotate(deg, Offset(w * 0.50f, h * 0.84f)) {
            drawRoundRect(Color(0xFF94D82D), Offset(w * xf - w * 0.06f, h * 0.28f), Size(w * 0.12f, h * 0.56f), CornerRadius(12f, 12f))
            drawCircle(Color(0xFF40C057), w * 0.08f, Offset(w * xf, h * 0.24f))
        }
    }
}

private fun DrawScope.drawPeaPod() {
    val w = size.width; val h = size.height
    rotate(-20f) {
        drawArc(Color(0xFF2F9E44), 10f, 160f, false, Offset(w * 0.12f, h * 0.18f), Size(w * 0.76f, h * 0.58f), style = Stroke(w * 0.14f, cap = StrokeCap.Round))
        listOf(0.30f to 0.56f, 0.44f to 0.62f, 0.58f to 0.62f, 0.71f to 0.56f).forEach { (xf, yf) ->
            drawCircle(Color(0xFF8CE99A), w * 0.068f, Offset(w * xf, h * yf))
            drawCircle(Color(0x66FFFFFF), w * 0.02f, Offset(w * (xf - 0.02f), h * (yf - 0.02f)))
        }
    }
}

private fun DrawScope.drawBeetroot() {
    val w = size.width; val h = size.height
    for (deg in listOf(-20f, 0f, 20f)) {
        rotate(deg, Offset(w * 0.50f, h * 0.30f)) {
            drawOval(Color(0xFF2B8A3E), Offset(w * 0.44f, h * 0.10f), Size(w * 0.12f, h * 0.22f))
        }
    }
    drawCircle(Brush.radialGradient(listOf(Color(0xFFC2255C), Color(0xFF861945)), Offset(w * 0.42f, h * 0.48f), w * 0.32f), w * 0.24f, Offset(w * 0.50f, h * 0.55f))
    drawLine(Color(0xFF861945), Offset(w * 0.50f, h * 0.78f), Offset(w * 0.50f, h * 0.89f), strokeWidth = 5f, cap = StrokeCap.Round)
}

/* ==================== DRINKS & BEVERAGES ==================== */
private fun DrawScope.drawTallGlass(
    liquidTop: Color,
    liquidBottom: Color,
    hasIce: Boolean = false,
    hasStraw: Boolean = false,
    hasBubbles: Boolean = false,
    hasOutline: Boolean = false,
    citrusRim: Color? = null
) {
    val w = size.width; val h = size.height
    if (hasStraw) {
        drawLine(Color(0xFFFF6B6B), Offset(w * 0.62f, h * 0.30f), Offset(w * 0.74f, h * 0.12f), strokeWidth = w * 0.05f, cap = StrokeCap.Round)
    }
    if (citrusRim != null) {
        drawCircle(citrusRim, w * 0.13f, Offset(w * 0.70f, h * 0.28f))
        drawCircle(Color(0xFFFFF9DB), w * 0.09f, Offset(w * 0.70f, h * 0.28f))
    }
    val glass = Path().apply {
        moveTo(w * 0.28f, h * 0.24f); lineTo(w * 0.72f, h * 0.24f)
        lineTo(w * 0.66f, h * 0.86f); lineTo(w * 0.34f, h * 0.86f); close()
    }
    drawPath(glass, Color(0x33CBD5E1))
    val liquid = Path().apply {
        moveTo(w * 0.30f, h * 0.34f); lineTo(w * 0.70f, h * 0.34f)
        lineTo(w * 0.65f, h * 0.84f); lineTo(w * 0.35f, h * 0.84f); close()
    }
    drawPath(liquid, Brush.verticalGradient(listOf(liquidTop, liquidBottom), h * 0.34f, h * 0.84f))
    if (hasIce) {
        drawRoundRect(Color(0x99FFFFFF), Offset(w * 0.38f, h * 0.42f), Size(w * 0.13f, h * 0.12f), CornerRadius(6f, 6f))
        drawRoundRect(Color(0x88FFFFFF), Offset(w * 0.50f, h * 0.54f), Size(w * 0.12f, h * 0.12f), CornerRadius(6f, 6f))
    }
    if (hasBubbles) {
        listOf(0.42f to 0.72f, 0.55f to 0.64f, 0.46f to 0.50f, 0.58f to 0.42f).forEach { (xf, yf) ->
            drawCircle(Color(0xCCFFFFFF), w * 0.028f, Offset(w * xf, h * yf))
        }
    }
    drawPath(glass, if (hasOutline) Color(0xFF94A3B8) else Color(0x88FFFFFF), style = Stroke(4f, join = StrokeJoin.Round))
    drawLine(Color(0x66FFFFFF), Offset(w * 0.36f, h * 0.38f), Offset(w * 0.39f, h * 0.76f), strokeWidth = 5f, cap = StrokeCap.Round)
}

private fun DrawScope.drawWarmMug(
    mugLight: Color,
    mugDark: Color,
    drinkColor: Color,
    steam: Boolean = true,
    marshmallows: Boolean = false,
    foam: Boolean = false
) {
    val w = size.width; val h = size.height
    if (steam) {
        for (i in 0..1) {
            val sx = w * (0.40f + i * 0.16f)
            val p = Path().apply { moveTo(sx, h * 0.30f); cubicTo(sx - 10f, h * 0.22f, sx + 10f, h * 0.16f, sx, h * 0.10f) }
            drawPath(p, Color(0x8894A3B8), style = Stroke(5f, cap = StrokeCap.Round))
        }
    }
    drawArc(mugDark, -80f, 160f, false, Offset(w * 0.62f, h * 0.44f), Size(w * 0.24f, h * 0.28f), style = Stroke(w * 0.07f, cap = StrokeCap.Round))
    drawRoundRect(Brush.horizontalGradient(listOf(mugLight, mugDark)), Offset(w * 0.22f, h * 0.36f), Size(w * 0.48f, h * 0.48f), CornerRadius(18f, 18f))
    drawOval(drinkColor, Offset(w * 0.25f, h * 0.32f), Size(w * 0.42f, h * 0.12f))
    if (marshmallows) {
        drawRoundRect(Color.White, Offset(w * 0.34f, h * 0.33f), Size(w * 0.09f, h * 0.07f), CornerRadius(5f, 5f))
        drawRoundRect(Color(0xFFFFE3E3), Offset(w * 0.47f, h * 0.34f), Size(w * 0.09f, h * 0.07f), CornerRadius(5f, 5f))
    }
    if (foam) {
        drawCircle(Color(0xFFFFF8F0), w * 0.10f, Offset(w * 0.38f, h * 0.35f))
        drawCircle(Color(0xFFFFF8F0), w * 0.11f, Offset(w * 0.52f, h * 0.34f))
    }
}

private fun DrawScope.drawTeaCup(cupColor: Color, teaColor: Color, hasBag: Boolean = false, hasLeaf: Boolean = false) {
    val w = size.width; val h = size.height
    drawOval(Color(0xFFDEE2E6), Offset(w * 0.14f, h * 0.74f), Size(w * 0.72f, h * 0.14f))
    drawArc(cupColor, -75f, 150f, false, Offset(w * 0.64f, h * 0.46f), Size(w * 0.20f, h * 0.22f), style = Stroke(w * 0.06f, cap = StrokeCap.Round))
    drawArc(cupColor, 0f, 180f, true, Offset(w * 0.22f, h * 0.32f), Size(w * 0.52f, h * 0.50f))
    drawOval(teaColor, Offset(w * 0.25f, h * 0.49f), Size(w * 0.46f, h * 0.11f))
    if (hasBag) {
        drawLine(Color(0xFF495057), Offset(w * 0.56f, h * 0.54f), Offset(w * 0.66f, h * 0.68f), strokeWidth = 3f)
        drawRoundRect(Color(0xFFFFE066), Offset(w * 0.62f, h * 0.64f), Size(w * 0.09f, h * 0.10f), CornerRadius(4f, 4f))
    }
    if (hasLeaf) {
        drawStemAndLeaf(Offset(w * 0.48f, h * 0.46f), Offset(w * 0.48f, h * 0.34f))
    }
}

private fun DrawScope.drawSodaCan() {
    val w = size.width; val h = size.height
    drawRoundRect(Brush.horizontalGradient(listOf(Color(0xFFFF6B6B), Color(0xFFE03131), Color(0xFFA61E24))), Offset(w * 0.28f, h * 0.20f), Size(w * 0.44f, h * 0.66f), CornerRadius(18f, 18f))
    drawOval(Color(0xFFDEE2E6), Offset(w * 0.30f, h * 0.18f), Size(w * 0.40f, h * 0.09f))
    drawLine(Color.White, Offset(w * 0.30f, h * 0.52f), Offset(w * 0.70f, h * 0.44f), strokeWidth = h * 0.08f)
}

private fun DrawScope.drawSmoothieCup(top: Color, bottom: Color, whipped: Boolean) {
    val w = size.width; val h = size.height
    drawLine(Color(0xFF40C057), Offset(w * 0.52f, h * 0.34f), Offset(w * 0.64f, h * 0.10f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
    val cup = Path().apply { moveTo(w * 0.26f, h * 0.34f); lineTo(w * 0.74f, h * 0.34f); lineTo(w * 0.64f, h * 0.86f); lineTo(w * 0.36f, h * 0.86f); close() }
    drawPath(cup, Brush.verticalGradient(listOf(top, bottom), h * 0.34f, h * 0.86f))
    if (whipped) {
        drawCircle(Color.White, w * 0.14f, Offset(w * 0.42f, h * 0.32f))
        drawCircle(Color.White, w * 0.14f, Offset(w * 0.58f, h * 0.32f))
        drawCircle(Color.White, w * 0.12f, Offset(w * 0.50f, h * 0.24f))
        drawCircle(Color(0xFFE03131), w * 0.055f, Offset(w * 0.50f, h * 0.17f))
    } else {
        drawArc(Color(0x99FFFFFF), 180f, 180f, true, Offset(w * 0.26f, h * 0.20f), Size(w * 0.48f, h * 0.28f))
    }
}

private fun DrawScope.drawEspressoCup() {
    val w = size.width; val h = size.height
    drawOval(Color(0xFFE9ECEF), Offset(w * 0.20f, h * 0.74f), Size(w * 0.60f, h * 0.12f))
    drawRoundRect(Color(0xFFFFFFFF), Offset(w * 0.30f, h * 0.44f), Size(w * 0.40f, h * 0.34f), CornerRadius(14f, 14f))
    drawRoundRect(Color(0xFFCED4DA), Offset(w * 0.30f, h * 0.44f), Size(w * 0.40f, h * 0.34f), CornerRadius(14f, 14f), style = Stroke(3f))
    drawOval(Color(0xFF3E2723), Offset(w * 0.33f, h * 0.42f), Size(w * 0.34f, h * 0.09f))
}

private fun DrawScope.drawCoconutDrink() {
    val w = size.width; val h = size.height
    drawLine(Color(0xFFFF6B6B), Offset(w * 0.54f, h * 0.40f), Offset(w * 0.72f, h * 0.14f), strokeWidth = w * 0.05f, cap = StrokeCap.Round)
    drawCircle(Color(0xFF51CF66), w * 0.32f, Offset(w * 0.50f, h * 0.56f))
    drawOval(Color.White, Offset(w * 0.32f, h * 0.32f), Size(w * 0.36f, h * 0.14f))
    drawOval(Color(0xFFE0F2FE), Offset(w * 0.37f, h * 0.35f), Size(w * 0.26f, h * 0.08f))
}

/* ==================== MEALS, DISHES & SNACKS 1 ==================== */
private fun DrawScope.drawBreadLoaf() {
    val w = size.width; val h = size.height
    drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFF59F00), Color(0xFFD97706))), Offset(w * 0.12f, h * 0.36f), Size(w * 0.76f, h * 0.42f), CornerRadius(32f, 32f))
    for (i in 0..2) {
        val x = w * (0.28f + i * 0.18f)
        drawLine(Color(0xFFFFF3BF), Offset(x, h * 0.42f), Offset(x + w * 0.07f, h * 0.54f), strokeWidth = 6f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawCheeseWedge() {
    val w = size.width; val h = size.height
    val top = Path().apply { moveTo(w * 0.16f, h * 0.46f); lineTo(w * 0.84f, h * 0.34f); lineTo(w * 0.84f, h * 0.54f); lineTo(w * 0.16f, h * 0.54f); close() }
    drawPath(top, Color(0xFFFFE066))
    drawRoundRect(Color(0xFFFAB005), Offset(w * 0.16f, h * 0.50f), Size(w * 0.68f, h * 0.30f), CornerRadius(8f, 8f))
    listOf(0.32f to 0.64f to 0.06f, 0.56f to 0.60f to 0.075f, 0.70f to 0.72f to 0.045f).forEach { (pt, r) ->
        drawCircle(Color(0xFFD97706), w * r, Offset(w * pt.first, h * pt.second))
    }
}

private fun DrawScope.drawFriedEgg() {
    val w = size.width; val h = size.height
    drawCircle(Color.White, w * 0.30f, Offset(w * 0.44f, h * 0.52f))
    drawCircle(Color.White, w * 0.25f, Offset(w * 0.60f, h * 0.54f))
    drawCircle(Color(0xFFE9ECEF), w * 0.30f, Offset(w * 0.44f, h * 0.52f), style = Stroke(3f))
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFFE066), Color(0xFFF59F00)), Offset(w * 0.46f, h * 0.48f), w * 0.18f), w * 0.15f, Offset(w * 0.50f, h * 0.52f))
    drawCircle(Color(0x88FFFFFF), w * 0.04f, Offset(w * 0.45f, h * 0.47f))
}

private fun DrawScope.drawButterStick() {
    val w = size.width; val h = size.height
    drawOval(Color(0xFFDEE2E6), Offset(w * 0.10f, h * 0.60f), Size(w * 0.80f, h * 0.24f))
    drawRoundRect(Color(0xFFFFF3BF), Offset(w * 0.20f, h * 0.38f), Size(w * 0.52f, h * 0.30f), CornerRadius(8f, 8f))
    drawRoundRect(Color(0xFFFFE066), Offset(w * 0.64f, h * 0.44f), Size(w * 0.14f, h * 0.24f), CornerRadius(6f, 6f))
}

private fun DrawScope.drawSandwich() {
    val w = size.width; val h = size.height
    val tri = Path().apply { moveTo(w * 0.16f, h * 0.72f); lineTo(w * 0.50f, h * 0.22f); lineTo(w * 0.84f, h * 0.72f); close() }
    drawPath(tri, Color(0xFFE6A15C))
    drawLine(Color(0xFF40C057), Offset(w * 0.20f, h * 0.68f), Offset(w * 0.80f, h * 0.68f), strokeWidth = h * 0.06f, cap = StrokeCap.Round)
    drawLine(Color(0xFFFF6B6B), Offset(w * 0.22f, h * 0.74f), Offset(w * 0.78f, h * 0.74f), strokeWidth = h * 0.05f, cap = StrokeCap.Round)
    drawLine(Color(0xFFF59F00), Offset(w * 0.18f, h * 0.79f), Offset(w * 0.82f, h * 0.79f), strokeWidth = h * 0.055f, cap = StrokeCap.Round)
}

private fun DrawScope.drawPizzaSlice() {
    val w = size.width; val h = size.height
    val slice = Path().apply { moveTo(w * 0.50f, h * 0.86f); lineTo(w * 0.18f, h * 0.26f); lineTo(w * 0.82f, h * 0.26f); close() }
    drawPath(slice, Color(0xFFFFD43B))
    drawRoundRect(Color(0xFFD97706), Offset(w * 0.16f, h * 0.18f), Size(w * 0.68f, h * 0.12f), CornerRadius(14f, 14f))
    listOf(0.42f to 0.42f, 0.58f to 0.44f, 0.50f to 0.62f).forEach { (xf, yf) ->
        drawCircle(Color(0xFFE03131), w * 0.065f, Offset(w * xf, h * yf))
    }
}

private fun DrawScope.drawBurger() {
    val w = size.width; val h = size.height
    // Top bun
    drawArc(Color(0xFFF59F00), 180f, 180f, true, Offset(w * 0.16f, h * 0.20f), Size(w * 0.68f, h * 0.42f))
    listOf(0.36f to 0.30f, 0.50f to 0.27f, 0.64f to 0.31f).forEach { (xf, yf) -> drawOval(Color(0xFFFFF9DB), Offset(w * xf, h * yf), Size(w * 0.05f, h * 0.03f)) }
    // Lettuce, cheese, patty, bottom bun
    drawRoundRect(Color(0xFF40C057), Offset(w * 0.14f, h * 0.42f), Size(w * 0.72f, h * 0.09f), CornerRadius(10f, 10f))
    drawRoundRect(Color(0xFFFFD43B), Offset(w * 0.16f, h * 0.50f), Size(w * 0.68f, h * 0.07f), CornerRadius(6f, 6f))
    drawRoundRect(Color(0xFF6B3410), Offset(w * 0.16f, h * 0.56f), Size(w * 0.68f, h * 0.12f), CornerRadius(12f, 12f))
    drawRoundRect(Color(0xFFD97706), Offset(w * 0.18f, h * 0.68f), Size(w * 0.64f, h * 0.13f), CornerRadius(12f, 12f))
}

private fun DrawScope.drawPastaBowl() {
    val w = size.width; val h = size.height
    drawArc(Color(0xFFFFE066), 180f, 180f, true, Offset(w * 0.18f, h * 0.24f), Size(w * 0.64f, h * 0.50f))
    drawCircle(Color(0xFFE03131), w * 0.14f, Offset(w * 0.50f, h * 0.42f))
    drawCircle(Color(0xFF40C057), w * 0.05f, Offset(w * 0.52f, h * 0.36f))
    drawArc(Color(0xFF339AF0), 0f, 180f, true, Offset(w * 0.14f, h * 0.34f), Size(w * 0.72f, h * 0.52f))
}

private fun DrawScope.drawSoupBowl() {
    val w = size.width; val h = size.height
    for (i in 0..1) {
        val sx = w * (0.42f + i * 0.16f)
        val p = Path().apply { moveTo(sx, h * 0.36f); cubicTo(sx - 8f, h * 0.28f, sx + 8f, h * 0.22f, sx, h * 0.14f) }
        drawPath(p, Color(0x8894A3B8), style = Stroke(5f, cap = StrokeCap.Round))
    }
    drawArc(Color(0xFFFF922B), 0f, 180f, true, Offset(w * 0.14f, h * 0.36f), Size(w * 0.72f, h * 0.48f))
    drawOval(Color(0xFFE8590C), Offset(w * 0.18f, h * 0.46f), Size(w * 0.64f, h * 0.18f))
    drawCircle(Color(0xFF51CF66), w * 0.04f, Offset(w * 0.46f, h * 0.54f))
    drawCircle(Color(0xFFFFE066), w * 0.035f, Offset(w * 0.56f, h * 0.55f))
}

private fun DrawScope.drawSaladBowl() {
    val w = size.width; val h = size.height
    listOf(0.32f to 0.44f, 0.50f to 0.36f, 0.68f to 0.44f).forEach { (xf, yf) ->
        drawCircle(Color(0xFF51CF66), w * 0.16f, Offset(w * xf, h * yf))
    }
    drawCircle(Color(0xFFFF6B6B), w * 0.065f, Offset(w * 0.42f, h * 0.42f))
    drawCircle(Color(0xFFFFD43B), w * 0.06f, Offset(w * 0.60f, h * 0.44f))
    drawArc(Color(0xFFA0522D), 0f, 180f, true, Offset(w * 0.14f, h * 0.36f), Size(w * 0.72f, h * 0.50f))
}

private fun DrawScope.drawRiceBowl() {
    val w = size.width; val h = size.height
    drawArc(Color.White, 180f, 180f, true, Offset(w * 0.20f, h * 0.26f), Size(w * 0.60f, h * 0.48f))
    drawArc(Color(0xFFE03131), 0f, 180f, true, Offset(w * 0.14f, h * 0.34f), Size(w * 0.72f, h * 0.52f))
    drawLine(Color(0xFF6B4226), Offset(w * 0.58f, h * 0.34f), Offset(w * 0.84f, h * 0.14f), strokeWidth = 6f, cap = StrokeCap.Round)
    drawLine(Color(0xFF6B4226), Offset(w * 0.64f, h * 0.38f), Offset(w * 0.88f, h * 0.22f), strokeWidth = 6f, cap = StrokeCap.Round)
}

private fun DrawScope.drawCakeSlice() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFFFFE0B2), Offset(w * 0.18f, h * 0.44f), Size(w * 0.64f, h * 0.38f), CornerRadius(10f, 10f))
    drawRect(Color(0xFFF06595), Offset(w * 0.18f, h * 0.58f), Size(w * 0.64f, h * 0.08f))
    drawRoundRect(Color(0xFFFFF0F6), Offset(w * 0.16f, h * 0.36f), Size(w * 0.68f, h * 0.14f), CornerRadius(12f, 12f))
    drawCircle(Color(0xFFE03131), w * 0.09f, Offset(w * 0.50f, h * 0.28f))
}

private fun DrawScope.drawCookie() {
    val w = size.width; val h = size.height
    drawCircle(Brush.radialGradient(listOf(Color(0xFFE6A15C), Color(0xFFB4692D)), Offset(w * 0.42f, h * 0.42f), w * 0.42f), w * 0.33f, Offset(w * 0.50f, h * 0.52f))
    listOf(0.36f to 0.42f, 0.58f to 0.38f, 0.48f to 0.56f, 0.64f to 0.58f, 0.38f to 0.64f).forEach { (xf, yf) ->
        drawCircle(Color(0xFF4A2511), w * 0.048f, Offset(w * xf, h * yf))
    }
}

private fun DrawScope.drawChocolateBar() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF5C3A21), Offset(w * 0.24f, h * 0.16f), Size(w * 0.52f, h * 0.68f), CornerRadius(10f, 10f))
    for (r in 0..2) {
        for (col in 0..1) {
            drawRoundRect(Color(0xFF7B4B2A), Offset(w * (0.28f + col * 0.23f), h * (0.20f + r * 0.16f)), Size(w * 0.20f, h * 0.13f), CornerRadius(5f, 5f))
        }
    }
    drawRoundRect(Color(0xFFE03131), Offset(w * 0.22f, h * 0.62f), Size(w * 0.56f, h * 0.24f), CornerRadius(8f, 8f))
}

private fun DrawScope.drawIceCreamCone() {
    val w = size.width; val h = size.height
    val cone = Path().apply { moveTo(w * 0.32f, h * 0.48f); lineTo(w * 0.68f, h * 0.48f); lineTo(w * 0.50f, h * 0.88f); close() }
    drawPath(cone, Color(0xFFF59F00))
    drawCircle(Color(0xFFF783AC), w * 0.20f, Offset(w * 0.50f, h * 0.38f))
    drawCircle(Color(0xFFFFF3BF), w * 0.16f, Offset(w * 0.50f, h * 0.25f))
    drawCircle(Color(0xFFE03131), w * 0.05f, Offset(w * 0.50f, h * 0.13f))
}

private fun DrawScope.drawPancakeStack() {
    val w = size.width; val h = size.height
    for (i in 0..2) {
        val y = h * (0.64f - i * 0.13f)
        drawOval(Color(0xFFD97706), Offset(w * 0.16f, y), Size(w * 0.68f, h * 0.18f))
        drawOval(Color(0xFFF59F00), Offset(w * 0.16f, y - 5f), Size(w * 0.68f, h * 0.16f))
    }
    drawRoundRect(Color(0xFFFFF3BF), Offset(w * 0.42f, h * 0.34f), Size(w * 0.16f, h * 0.09f), CornerRadius(4f, 4f))
}

private fun DrawScope.drawDonut() {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.52f)
    drawCircle(Color(0xFFE6A15C), w * 0.32f, c)
    drawCircle(Color(0xFFF06595), w * 0.28f, c)
    drawCircle(Color(0xFFFFFFFF), w * 0.11f, c)
    listOf(0.36f to 0.38f, 0.62f to 0.40f, 0.64f to 0.62f, 0.36f to 0.64f).forEach { (xf, yf) ->
        drawLine(Color(0xFFFFE066), Offset(w * xf, h * yf), Offset(w * (xf + 0.05f), h * (yf + 0.03f)), strokeWidth = 6f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawFriesBox() {
    val w = size.width; val h = size.height
    for (i in 0..4) {
        val x = w * (0.28f + i * 0.10f)
        drawRoundRect(Color(0xFFFFD43B), Offset(x, h * (0.18f + (i % 2) * 0.05f)), Size(w * 0.075f, h * 0.40f), CornerRadius(6f, 6f))
    }
    val box = Path().apply { moveTo(w * 0.22f, h * 0.46f); lineTo(w * 0.78f, h * 0.46f); lineTo(w * 0.70f, h * 0.86f); lineTo(w * 0.30f, h * 0.86f); close() }
    drawPath(box, Color(0xFFE03131))
}

private fun DrawScope.drawSteak() {
    val w = size.width; val h = size.height
    rotate(-12f) {
        drawOval(Color(0xFF7F1D1D), Offset(w * 0.14f, h * 0.32f), Size(w * 0.72f, h * 0.44f))
        drawOval(Color(0xFF991B1B), Offset(w * 0.18f, h * 0.36f), Size(w * 0.64f, h * 0.34f))
        for (i in 0..2) {
            val x = w * (0.34f + i * 0.14f)
            drawLine(Color(0xFF450A0A), Offset(x, h * 0.42f), Offset(x + 10f, h * 0.64f), strokeWidth = 6f, cap = StrokeCap.Round)
        }
    }
}

private fun DrawScope.drawChickenDrumstick() {
    val w = size.width; val h = size.height
    rotate(-35f) {
        drawLine(Color(0xFFFFF8F0), Offset(w * 0.56f, h * 0.50f), Offset(w * 0.82f, h * 0.50f), strokeWidth = h * 0.09f, cap = StrokeCap.Round)
        drawCircle(Color(0xFFFFF8F0), w * 0.06f, Offset(w * 0.84f, h * 0.46f))
        drawCircle(Color(0xFFFFF8F0), w * 0.06f, Offset(w * 0.84f, h * 0.54f))
        drawOval(Brush.radialGradient(listOf(Color(0xFFF59F00), Color(0xFFB45309)), Offset(w * 0.36f, h * 0.44f), w * 0.30f), Offset(w * 0.16f, h * 0.32f), Size(w * 0.48f, h * 0.36f))
    }
}

private fun DrawScope.drawCookedFish() {
    val w = size.width; val h = size.height
    val tail = Path().apply { moveTo(w * 0.70f, h * 0.50f); lineTo(w * 0.88f, h * 0.32f); lineTo(w * 0.88f, h * 0.68f); close() }
    drawPath(tail, Color(0xFF339AF0))
    drawOval(Brush.horizontalGradient(listOf(Color(0xFF74C0FC), Color(0xFF1C7ED6))), Offset(w * 0.14f, h * 0.32f), Size(w * 0.62f, h * 0.36f))
    drawCircle(Color.White, w * 0.045f, Offset(w * 0.28f, h * 0.46f))
    drawCircle(Color(0xFF0F172A), w * 0.022f, Offset(w * 0.27f, h * 0.46f))
}

private fun DrawScope.drawPopcornBucket() {
    val w = size.width; val h = size.height
    listOf(0.34f to 0.34f, 0.50f to 0.28f, 0.66f to 0.34f, 0.42f to 0.40f, 0.58f to 0.40f).forEach { (xf, yf) ->
        drawCircle(Color(0xFFFFF3BF), w * 0.11f, Offset(w * xf, h * yf))
    }
    val bucket = Path().apply { moveTo(w * 0.24f, h * 0.42f); lineTo(w * 0.76f, h * 0.42f); lineTo(w * 0.68f, h * 0.86f); lineTo(w * 0.32f, h * 0.86f); close() }
    drawPath(bucket, Color.White)
    drawLine(Color(0xFFE03131), Offset(w * 0.40f, h * 0.44f), Offset(w * 0.42f, h * 0.84f), strokeWidth = w * 0.08f)
    drawLine(Color(0xFFE03131), Offset(w * 0.60f, h * 0.44f), Offset(w * 0.58f, h * 0.84f), strokeWidth = w * 0.08f)
}

/* ==================== KITCHEN TOOLS & COOKING METHODS ==================== */
private fun DrawScope.drawKnife() {
    val w = size.width; val h = size.height
    rotate(-40f) {
        val blade = Path().apply { moveTo(w * 0.14f, h * 0.44f); lineTo(w * 0.58f, h * 0.44f); lineTo(w * 0.58f, h * 0.62f); quadraticTo(w * 0.24f, h * 0.62f, w * 0.14f, h * 0.44f); close() }
        drawPath(blade, Brush.verticalGradient(listOf(Color(0xFFE2E8F0), Color(0xFF94A3B8))))
        drawRoundRect(Color(0xFF475569), Offset(w * 0.58f, h * 0.46f), Size(w * 0.30f, h * 0.12f), CornerRadius(8f, 8f))
    }
}

private fun DrawScope.drawFork() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF94A3B8), Offset(w * 0.46f, h * 0.44f), Size(w * 0.08f, h * 0.42f), CornerRadius(8f, 8f))
    drawRoundRect(Color(0xFFCBD5E1), Offset(w * 0.34f, h * 0.36f), Size(w * 0.32f, h * 0.12f), CornerRadius(10f, 10f))
    for (i in 0..2) {
        drawRoundRect(Color(0xFFCBD5E1), Offset(w * (0.35f + i * 0.12f), h * 0.14f), Size(w * 0.06f, h * 0.26f), CornerRadius(6f, 6f))
    }
}

private fun DrawScope.drawSpoon() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF94A3B8), Offset(w * 0.46f, h * 0.44f), Size(w * 0.08f, h * 0.42f), CornerRadius(8f, 8f))
    drawOval(Brush.radialGradient(listOf(Color(0xFFF1F5F9), Color(0xFF94A3B8)), Offset(w * 0.45f, h * 0.26f), w * 0.22f), Offset(w * 0.34f, h * 0.14f), Size(w * 0.32f, h * 0.34f))
}

private fun DrawScope.drawPlate() {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.52f)
    drawCircle(Color(0xFFE2E8F0), w * 0.36f, c)
    drawCircle(Color.White, w * 0.32f, c)
    drawCircle(Color(0xFFCBD5E1), w * 0.22f, c, style = Stroke(3.5f))
}

private fun DrawScope.drawEmptyBowl() {
    val w = size.width; val h = size.height
    drawArc(Color(0xFF4C7CF3), 0f, 180f, true, Offset(w * 0.14f, h * 0.34f), Size(w * 0.72f, h * 0.52f))
    drawOval(Color(0xFFDBEAFE), Offset(w * 0.16f, h * 0.44f), Size(w * 0.68f, h * 0.16f))
}

private fun DrawScope.drawFryingPan(withFlame: Boolean) {
    val w = size.width; val h = size.height
    drawLine(Color(0xFF334155), Offset(w * 0.64f, h * 0.52f), Offset(w * 0.90f, h * 0.42f), strokeWidth = h * 0.08f, cap = StrokeCap.Round)
    drawRoundRect(Color(0xFF1E293B), Offset(w * 0.12f, h * 0.46f), Size(w * 0.58f, h * 0.20f), CornerRadius(14f, 14f))
    if (withFlame) {
        for (i in 0..2) {
            val fx = w * (0.26f + i * 0.15f)
            val fl = Path().apply { moveTo(fx, h * 0.84f); quadraticTo(fx - 12f, h * 0.74f, fx, h * 0.68f); quadraticTo(fx + 12f, h * 0.74f, fx, h * 0.84f); close() }
            drawPath(fl, Color(0xFFF97316))
        }
        drawCircle(Color.White, w * 0.10f, Offset(w * 0.40f, h * 0.44f))
        drawCircle(Color(0xFFFACC15), w * 0.05f, Offset(w * 0.40f, h * 0.44f))
    }
}

private fun DrawScope.drawCookingPot(boiling: Boolean) {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF64748B), Offset(w * 0.12f, h * 0.46f), Size(w * 0.76f, h * 0.08f), CornerRadius(8f, 8f))
    drawRoundRect(Brush.horizontalGradient(listOf(Color(0xFF94A3B8), Color(0xFF475569))), Offset(w * 0.20f, h * 0.42f), Size(w * 0.60f, h * 0.40f), CornerRadius(14f, 14f))
    if (boiling) {
        listOf(0.36f to 0.34f, 0.50f to 0.26f, 0.62f to 0.34f, 0.46f to 0.16f).forEach { (xf, yf) ->
            drawCircle(Color(0xFF74C0FC), w * 0.055f, Offset(w * xf, h * yf))
        }
    } else {
        drawRoundRect(Color(0xFFCBD5E1), Offset(w * 0.18f, h * 0.34f), Size(w * 0.64f, h * 0.09f), CornerRadius(8f, 8f))
        drawArc(Color(0xFF475569), 180f, 180f, false, Offset(w * 0.42f, h * 0.26f), Size(w * 0.16f, h * 0.14f), style = Stroke(6f))
    }
}

private fun DrawScope.drawKettle() {
    val w = size.width; val h = size.height
    drawArc(Color(0xFF334155), 180f, 180f, false, Offset(w * 0.30f, h * 0.18f), Size(w * 0.40f, h * 0.34f), style = Stroke(8f))
    drawArc(Color(0xFFE03131), 180f, 180f, true, Offset(w * 0.20f, h * 0.34f), Size(w * 0.60f, h * 0.52f))
    drawLine(Color(0xFFE03131), Offset(w * 0.24f, h * 0.62f), Offset(w * 0.10f, h * 0.44f), strokeWidth = w * 0.09f, cap = StrokeCap.Round)
}

private fun DrawScope.drawWhisk() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF6B4226), Offset(w * 0.44f, h * 0.56f), Size(w * 0.12f, h * 0.30f), CornerRadius(10f, 10f))
    for (s in listOf(0.16f, 0.28f, 0.38f)) {
        drawOval(Color(0xFF94A3B8), Offset(w * (0.50f - s / 2f), h * 0.16f), Size(w * s, h * 0.44f), style = Stroke(4f))
    }
}

private fun DrawScope.drawGrater() {
    val w = size.width; val h = size.height
    drawArc(Color(0xFF475569), 180f, 180f, false, Offset(w * 0.38f, h * 0.14f), Size(w * 0.24f, h * 0.16f), style = Stroke(7f))
    val body = Path().apply { moveTo(w * 0.32f, h * 0.26f); lineTo(w * 0.68f, h * 0.26f); lineTo(w * 0.74f, h * 0.84f); lineTo(w * 0.26f, h * 0.84f); close() }
    drawPath(body, Color(0xFFCBD5E1))
    for (r in 0..3) for (c in 0..2) drawCircle(Color(0xFF475569), w * 0.025f, Offset(w * (0.38f + c * 0.12f), h * (0.38f + r * 0.11f)))
}

private fun DrawScope.drawCuttingBoard() {
    val w = size.width; val h = size.height
    drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFD9A066), Color(0xFFA97142))), Offset(w * 0.18f, h * 0.22f), Size(w * 0.64f, h * 0.62f), CornerRadius(16f, 16f))
    drawRoundRect(Color(0xFFFFFFFF), Offset(w * 0.42f, h * 0.28f), Size(w * 0.16f, h * 0.06f), CornerRadius(8f, 8f))
}

private fun DrawScope.drawOven(baking: Boolean) {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF475569), Offset(w * 0.16f, h * 0.20f), Size(w * 0.68f, h * 0.66f), CornerRadius(14f, 14f))
    for (i in 0..2) drawCircle(Color(0xFFCBD5E1), w * 0.032f, Offset(w * (0.32f + i * 0.18f), h * 0.29f))
    drawRoundRect(if (baking) Color(0xFFFFA94D) else Color(0xFF1E293B), Offset(w * 0.24f, h * 0.40f), Size(w * 0.52f, h * 0.36f), CornerRadius(10f, 10f))
    if (baking) {
        drawArc(Color(0xFFD97706), 180f, 180f, true, Offset(w * 0.34f, h * 0.56f), Size(w * 0.32f, h * 0.26f))
    }
}

private fun DrawScope.drawBlender() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF334155), Offset(w * 0.30f, h * 0.66f), Size(w * 0.40f, h * 0.20f), CornerRadius(12f, 12f))
    val jar = Path().apply { moveTo(w * 0.28f, h * 0.22f); lineTo(w * 0.72f, h * 0.22f); lineTo(w * 0.64f, h * 0.66f); lineTo(w * 0.36f, h * 0.66f); close() }
    drawPath(jar, Color(0xFF8CE99A))
    drawRoundRect(Color(0xFF1E293B), Offset(w * 0.26f, h * 0.16f), Size(w * 0.48f, h * 0.08f), CornerRadius(6f, 6f))
}

private fun DrawScope.drawColander() {
    val w = size.width; val h = size.height
    drawArc(Color(0xFF38BDF8), 0f, 180f, true, Offset(w * 0.14f, h * 0.34f), Size(w * 0.72f, h * 0.50f))
    for (i in 0..4) drawCircle(Color.White, w * 0.028f, Offset(w * (0.28f + i * 0.11f), h * 0.66f))
}

private fun DrawScope.drawGrill() {
    val w = size.width; val h = size.height
    drawArc(Color(0xFF1E293B), 0f, 180f, true, Offset(w * 0.18f, h * 0.30f), Size(w * 0.64f, h * 0.46f))
    drawLine(Color(0xFF475569), Offset(w * 0.36f, h * 0.70f), Offset(w * 0.28f, h * 0.88f), strokeWidth = 7f, cap = StrokeCap.Round)
    drawLine(Color(0xFF475569), Offset(w * 0.64f, h * 0.70f), Offset(w * 0.72f, h * 0.88f), strokeWidth = 7f, cap = StrokeCap.Round)
    for (i in 0..2) drawCircle(Color(0xFFF97316), w * 0.07f, Offset(w * (0.36f + i * 0.14f), h * 0.46f))
}

private fun DrawScope.drawChopScene() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFFD9A066), Offset(w * 0.12f, h * 0.56f), Size(w * 0.76f, h * 0.26f), CornerRadius(12f, 12f))
    for (i in 0..2) drawCircle(Color(0xFFF76707), w * 0.065f, Offset(w * (0.26f + i * 0.14f), h * 0.68f))
    drawLine(Color(0xFFCBD5E1), Offset(w * 0.54f, h * 0.56f), Offset(w * 0.78f, h * 0.24f), strokeWidth = w * 0.11f, cap = StrokeCap.Round)
}

/* ==================== ICONIC WORLD CUISINE ==================== */
private fun DrawScope.drawSushi() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF1E293B), Offset(w * 0.20f, h * 0.34f), Size(w * 0.60f, h * 0.40f), CornerRadius(24f, 24f))
    drawOval(Color.White, Offset(w * 0.24f, h * 0.30f), Size(w * 0.52f, h * 0.24f))
    drawOval(Color(0xFFFF6B6B), Offset(w * 0.36f, h * 0.36f), Size(w * 0.28f, h * 0.12f))
}

private fun DrawScope.drawRamen() {
    val w = size.width; val h = size.height
    drawArc(Color(0xFF1E293B), 0f, 180f, true, Offset(w * 0.14f, h * 0.36f), Size(w * 0.72f, h * 0.50f))
    drawOval(Color(0xFFFFD43B), Offset(w * 0.18f, h * 0.44f), Size(w * 0.64f, h * 0.18f))
    drawCircle(Color.White, w * 0.09f, Offset(w * 0.60f, h * 0.50f))
    drawCircle(Color(0xFFF59F00), w * 0.045f, Offset(w * 0.60f, h * 0.50f))
}

private fun DrawScope.drawTaco() {
    val w = size.width; val h = size.height
    drawArc(Color(0xFF40C057), 180f, 180f, true, Offset(w * 0.18f, h * 0.28f), Size(w * 0.64f, h * 0.52f))
    drawArc(Color(0xFFFFD43B), 180f, 180f, true, Offset(w * 0.14f, h * 0.36f), Size(w * 0.72f, h * 0.54f))
    drawCircle(Color(0xFFE03131), w * 0.055f, Offset(w * 0.42f, h * 0.44f))
    drawCircle(Color(0xFFE03131), w * 0.055f, Offset(w * 0.58f, h * 0.46f))
}

private fun DrawScope.drawCroissant() {
    val w = size.width; val h = size.height
    drawArc(Brush.horizontalGradient(listOf(Color(0xFFD97706), Color(0xFFF59F00), Color(0xFFD97706))), 190f, 160f, false, Offset(w * 0.18f, h * 0.34f), Size(w * 0.64f, h * 0.54f), style = Stroke(w * 0.22f, cap = StrokeCap.Round))
}

private fun DrawScope.drawDumpling() {
    val w = size.width; val h = size.height
    drawArc(Color(0xFFFFF3BF), 180f, 180f, true, Offset(w * 0.16f, h * 0.34f), Size(w * 0.68f, h * 0.56f))
    drawArc(Color(0xFFE6C29F), 180f, 180f, false, Offset(w * 0.16f, h * 0.34f), Size(w * 0.68f, h * 0.56f), style = Stroke(6f))
}

private fun DrawScope.drawKebab() {
    val w = size.width; val h = size.height
    drawLine(Color(0xFF94A3B8), Offset(w * 0.14f, h * 0.84f), Offset(w * 0.86f, h * 0.16f), strokeWidth = 6f, cap = StrokeCap.Round)
    listOf(0.30f to 0.68f to Color(0xFF7F1D1D), 0.44f to 0.54f to Color(0xFF40C057), 0.58f to 0.42f to Color(0xFF991B1B), 0.70f to 0.30f to Color(0xFFFF6B6B)).forEach { (pt, col) ->
        drawCircle(col, w * 0.09f, Offset(w * pt.first, h * pt.second))
    }
}
