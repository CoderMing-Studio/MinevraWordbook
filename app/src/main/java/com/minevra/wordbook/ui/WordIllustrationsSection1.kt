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

internal val SECTION1_VISUAL_KEYS: Set<String> = setOf(
    // Emotions 1 & 2 (expressive character faces)
    "happy", "sad", "angry", "scared", "surprised", "tired", "excited", "bored",
    "shy", "proud", "calm", "worried", "confused", "lonely", "hungry", "thirsty",
    "sick", "sleepy", "nervous", "love",
    "annoyed", "disappointed", "embarrassed", "relieved", "grateful", "jealous",
    "curious", "frustrated", "hopeful", "anxious", "guilty", "ashamed", "amazed",
    "disgusted", "cheerful", "stressed", "determined", "confident", "upset", "thrilled",
    // Physical Appearance
    "glasses", "beard", "mustache", "curly", "straight", "bald", "freckles",
    "blonde", "brunette", "smile", "ponytail",
    // Home & Furniture 1
    "bed", "chair", "table", "sofa", "desk", "lamp", "mirror", "door", "window",
    "bookshelf", "wardrobe", "carpet", "curtain", "pillow", "blanket", "stairs", "balcony", "garden",
    // Appliances 2
    "fridge", "washing_machine", "microwave", "toaster", "vacuum", "iron", "fan",
    "heater", "clock", "broom", "bucket", "towel", "hanger", "trash_can",
    "dishwasher", "air_conditioner", "dryer", "remote",
    // Tools & DIY
    "hammer", "screwdriver", "wrench", "saw", "drill", "pliers", "nail", "screw",
    "tape_measure", "ladder", "paintbrush", "roller", "glue", "level", "toolbox", "bolt", "flashlight",
    // Clothes & Accessories 1
    "shirt", "t_shirt", "pants", "jeans", "dress", "skirt", "jacket", "coat",
    "sweater", "hoodie", "shorts", "socks", "shoes", "boots", "sneakers",
    "hat", "cap", "scarf", "gloves", "belt", "bag", "watch",
    // Fabrics & Patterns 2
    "striped", "polka_dot", "plaid", "floral", "checkered", "denim", "leather", "wool", "cotton", "silk",
    // Body Parts 1 & Organs 2
    "head", "eye", "ear", "nose", "mouth", "tooth", "hand", "foot",
    "heart", "brain", "lungs", "stomach", "bone", "muscle", "spine",
    // Hygiene
    "toothbrush", "toothpaste", "soap", "shampoo", "comb", "hairbrush",
    "razor", "sunscreen", "deodorant", "lotion", "tissue", "perfume", "sponge"
)

internal fun DrawScope.drawSection1Illustration(key: String): Boolean {
    when (key) {
        // ===== EXPRESSIVE EMOTION FACES =====
        "happy", "cheerful" -> drawEmotionFace(Color(0xFFFFE066), Color(0xFFF59F00), eyeStyle = "happy", mouthStyle = "big_smile", blush = true)
        "excited", "thrilled" -> drawEmotionFace(Color(0xFFFFE066), Color(0xFFF76707), eyeStyle = "star", mouthStyle = "open_smile", blush = true, sparkles = true)
        "love" -> drawEmotionFace(Color(0xFFFFC9C9), Color(0xFFF06595), eyeStyle = "heart", mouthStyle = "big_smile", blush = true)
        "sad", "upset" -> drawEmotionFace(Color(0xFF91A7FF), Color(0xFF4263EB), eyeStyle = "sad", mouthStyle = "frown", tear = true)
        "lonely" -> drawEmotionFace(Color(0xFFA5B4FC), Color(0xFF4F46E5), eyeStyle = "down", mouthStyle = "small_frown")
        "angry", "frustrated" -> drawEmotionFace(Color(0xFFFF8787), Color(0xFFE03131), eyeStyle = "angry", mouthStyle = "angry_frown", angerVein = true)
        "annoyed" -> drawEmotionFace(Color(0xFFFFA94D), Color(0xFFD9480F), eyeStyle = "side", mouthStyle = "flat")
        "scared" -> drawEmotionFace(Color(0xFFBAC8FF), Color(0xFF5C7CFA), eyeStyle = "wide", mouthStyle = "scream", sweat = true)
        "surprised", "amazed" -> drawEmotionFace(Color(0xFFFFEC99), Color(0xFFFAB005), eyeStyle = "wide", mouthStyle = "o_mouth", sparkles = key == "amazed")
        "tired", "sleepy" -> drawEmotionFace(Color(0xFFD0BFFF), Color(0xFF7950F2), eyeStyle = "closed", mouthStyle = "yawn", zzz = true)
        "bored" -> drawEmotionFace(Color(0xFFCED4DA), Color(0xFF868E96), eyeStyle = "half", mouthStyle = "flat")
        "shy", "embarrassed", "ashamed" -> drawEmotionFace(Color(0xFFFFD8A8), Color(0xFFF06595), eyeStyle = "down", mouthStyle = "small_smile", blush = true, sweat = key != "shy")
        "proud", "confident" -> drawEmotionFace(Color(0xFFFFE066), Color(0xFFF59F00), eyeStyle = "confident", mouthStyle = "smirk", sparkles = true)
        "calm", "relieved" -> drawEmotionFace(Color(0xFF96F2D7), Color(0xFF12B886), eyeStyle = "closed_happy", mouthStyle = "gentle_smile", sweat = key == "relieved")
        "worried", "anxious", "nervous", "stressed" -> drawEmotionFace(Color(0xFFFFD43B), Color(0xFFE8590C), eyeStyle = "worried", mouthStyle = "wavy", sweat = true)
        "confused", "curious" -> drawEmotionFace(Color(0xFFA5D8FF), Color(0xFF228BE6), eyeStyle = "one_raised", mouthStyle = "skew", questionMark = true)
        "disappointed", "guilty" -> drawEmotionFace(Color(0xFFB197FC), Color(0xFF6741D9), eyeStyle = "sad", mouthStyle = "small_frown", sweat = key == "guilty")
        "grateful", "hopeful" -> drawEmotionFace(Color(0xFFFFF3BF), Color(0xFF40C057), eyeStyle = "happy", mouthStyle = "gentle_smile", blush = true, sparkles = true)
        "jealous" -> drawEmotionFace(Color(0xFF8CE99A), Color(0xFF2F9E44), eyeStyle = "side", mouthStyle = "skew")
        "disgusted" -> drawEmotionFace(Color(0xFFA9E34B), Color(0xFF5C940D), eyeStyle = "squint", mouthStyle = "wavy")
        "determined" -> drawEmotionFace(Color(0xFFFFA94D), Color(0xFFE8590C), eyeStyle = "angry", mouthStyle = "flat")
        "sick" -> drawEmotionFace(Color(0xFFB2F2BB), Color(0xFF2F9E44), eyeStyle = "squint", mouthStyle = "wavy", thermometer = true)
        "hungry" -> drawEmotionFace(Color(0xFFFFE066), Color(0xFFF59F00), eyeStyle = "happy", mouthStyle = "tongue")
        "thirsty" -> drawEmotionFace(Color(0xFFFFD8A8), Color(0xFF339AF0), eyeStyle = "worried", mouthStyle = "tongue", sweat = true)

        // ===== PHYSICAL APPEARANCE =====
        "glasses" -> drawGlasses()
        "beard" -> drawFaceFeature(hasBeard = true)
        "mustache" -> drawMustache()
        "curly" -> drawHairPortrait(style = "curly", hairColor = Color(0xFF5C3A21))
        "straight" -> drawHairPortrait(style = "straight", hairColor = Color(0xFF212529))
        "bald" -> drawHairPortrait(style = "bald", hairColor = Color.Transparent)
        "blonde" -> drawHairPortrait(style = "straight", hairColor = Color(0xFFFACC15))
        "brunette" -> drawHairPortrait(style = "straight", hairColor = Color(0xFF5C3A21))
        "ponytail" -> drawHairPortrait(style = "ponytail", hairColor = Color(0xFF6B4226))
        "freckles" -> drawFaceFeature(hasFreckles = true)
        "smile" -> drawEmotionFace(Color(0xFFFFE066), Color(0xFFF59F00), eyeStyle = "happy", mouthStyle = "big_smile", blush = true)

        // ===== HOME & FURNITURE 1 =====
        "bed" -> drawBed()
        "chair" -> drawChair()
        "table" -> drawTable()
        "sofa" -> drawSofa()
        "desk" -> drawDesk()
        "lamp" -> drawLamp()
        "mirror" -> drawMirror()
        "door" -> drawDoor()
        "window" -> drawWindow()
        "bookshelf" -> drawBookshelf()
        "wardrobe" -> drawWardrobe()
        "carpet" -> drawCarpet()
        "curtain" -> drawCurtain()
        "pillow" -> drawPillow()
        "blanket" -> drawBlanket()
        "stairs" -> drawStairs()
        "balcony" -> drawBalcony()
        "garden" -> drawGarden()

        // ===== HOUSEHOLD APPLIANCES 2 =====
        "fridge" -> drawFridge()
        "washing_machine" -> drawWasherOrDryer(Color(0xFF38BDF8), bubbles = true)
        "dryer" -> drawWasherOrDryer(Color(0xFFFFA94D), bubbles = false)
        "microwave" -> drawMicrowave()
        "toaster" -> drawToaster()
        "vacuum" -> drawVacuum()
        "iron" -> drawClothesIron()
        "fan" -> drawFan()
        "heater" -> drawHeater()
        "clock" -> drawClock()
        "broom" -> drawBroom()
        "bucket" -> drawBucket()
        "towel" -> drawTowel()
        "hanger" -> drawHanger()
        "trash_can" -> drawTrashCan()
        "dishwasher" -> drawDishwasher()
        "air_conditioner" -> drawAirConditioner()
        "remote" -> drawRemote()

        // ===== TOOLS & DIY =====
        "hammer" -> drawHammer()
        "screwdriver" -> drawScrewdriver()
        "wrench" -> drawWrench()
        "saw" -> drawSaw()
        "drill" -> drawDrill()
        "pliers" -> drawPliers()
        "nail" -> drawNailOrScrew(threaded = false)
        "screw" -> drawNailOrScrew(threaded = true)
        "bolt" -> drawBolt()
        "tape_measure" -> drawTapeMeasure()
        "ladder" -> drawLadder()
        "paintbrush" -> drawPaintbrush()
        "roller" -> drawPaintRoller()
        "glue" -> drawGlueBottle()
        "level" -> drawSpiritLevel()
        "toolbox" -> drawToolbox()
        "flashlight" -> drawFlashlight()

        // ===== CLOTHES & ACCESSORIES 1 =====
        "shirt" -> drawShirt(collar = true, color = Color(0xFF339AF0))
        "t_shirt" -> drawShirt(collar = false, color = Color(0xFFFF6B6B))
        "sweater" -> drawShirt(collar = false, color = Color(0xFF40C057), longSleeve = true)
        "hoodie" -> drawShirt(collar = false, color = Color(0xFF7950F2), longSleeve = true, hood = true)
        "jacket" -> drawJacket(Color(0xFFF59F00), longCoat = false)
        "coat" -> drawJacket(Color(0xFF8D5524), longCoat = true)
        "pants" -> drawPants(Color(0xFF495057), shortLen = false)
        "jeans" -> drawPants(Color(0xFF228BE6), shortLen = false, stitches = true)
        "shorts" -> drawPants(Color(0xFF20C997), shortLen = true)
        "dress" -> drawDress()
        "skirt" -> drawSkirt()
        "socks" -> drawSocks()
        "shoes" -> drawShoe(Color(0xFF5C3A21), highBoot = false, sneaker = false)
        "boots" -> drawShoe(Color(0xFF8D5524), highBoot = true, sneaker = false)
        "sneakers" -> drawShoe(Color(0xFFE03131), highBoot = false, sneaker = true)
        "hat" -> drawHat()
        "cap" -> drawCap()
        "scarf" -> drawScarf()
        "gloves" -> drawGloves()
        "belt" -> drawBelt()
        "bag" -> drawHandbag()
        "watch" -> drawWatch()

        // ===== FABRICS & PATTERNS 2 =====
        "striped" -> drawFabricSwatch("striped")
        "polka_dot" -> drawFabricSwatch("polka_dot")
        "plaid" -> drawFabricSwatch("plaid")
        "floral" -> drawFabricSwatch("floral")
        "checkered" -> drawFabricSwatch("checkered")
        "denim" -> drawFabricSwatch("denim")
        "leather" -> drawFabricSwatch("leather")
        "wool" -> drawFabricSwatch("wool")
        "cotton" -> drawFabricSwatch("cotton")
        "silk" -> drawFabricSwatch("silk")

        // ===== BODY PARTS 1 & ORGANS 2 =====
        "head" -> drawHairPortrait(style = "short", hairColor = Color(0xFF5C3A21))
        "eye" -> drawEye()
        "ear" -> drawEar()
        "nose" -> drawNose()
        "mouth" -> drawMouth()
        "tooth" -> drawTooth()
        "hand" -> drawHand()
        "foot" -> drawFoot()
        "heart" -> drawHeartOrgan()
        "brain" -> drawBrain()
        "lungs" -> drawLungs()
        "stomach" -> drawStomach()
        "bone" -> drawBone()
        "muscle" -> drawMuscle()
        "spine" -> drawSpine()

        // ===== PERSONAL CARE & HYGIENE =====
        "toothbrush" -> drawToothbrush()
        "toothpaste" -> drawToothpaste()
        "soap" -> drawSoapBar()
        "shampoo" -> drawBottle(Color(0xFF38BDF8), Color(0xFF0284C7), pump = true)
        "lotion" -> drawBottle(Color(0xFFFDE047), Color(0xFFF59E0B), pump = true)
        "sunscreen" -> drawBottle(Color(0xFFFFA94D), Color(0xFFEA580C), sunIcon = true)
        "deodorant" -> drawBottle(Color(0xFF69DB7C), Color(0xFF2B8A3E))
        "comb" -> drawComb()
        "hairbrush" -> drawHairbrush()
        "razor" -> drawRazor()
        "tissue" -> drawTissueBox()
        "perfume" -> drawPerfume()
        "sponge" -> drawSponge()

        else -> return false
    }
    return true
}

/* ==================== EXPRESSIVE CHARACTER FACES ==================== */
private fun DrawScope.drawEmotionFace(
    topColor: Color,
    bottomColor: Color,
    eyeStyle: String,
    mouthStyle: String,
    blush: Boolean = false,
    tear: Boolean = false,
    sweat: Boolean = false,
    angerVein: Boolean = false,
    sparkles: Boolean = false,
    zzz: Boolean = false,
    questionMark: Boolean = false,
    thermometer: Boolean = false
) {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.52f)
    val r = w * 0.34f
    drawCircle(Brush.radialGradient(listOf(topColor, bottomColor), c - Offset(r * 0.35f, r * 0.35f), r * 1.45f), r, c)
    // Glossy top highlight
    drawOval(Color(0x44FFFFFF), Offset(c.x - r * 0.58f, c.y - r * 0.78f), Size(r * 0.70f, r * 0.36f))

    if (blush) {
        drawOval(Color(0x55FF6B6B), Offset(w * 0.23f, h * 0.54f), Size(w * 0.14f, h * 0.08f))
        drawOval(Color(0x55FF6B6B), Offset(w * 0.63f, h * 0.54f), Size(w * 0.14f, h * 0.08f))
    }

    val ink = Color(0xFF1F2937)
    val leftEye = Offset(w * 0.38f, h * 0.46f)
    val rightEye = Offset(w * 0.62f, h * 0.46f)
    val strokeW = w * 0.036f

    when (eyeStyle) {
        "happy", "closed_happy" -> {
            listOf(leftEye, rightEye).forEach { e ->
                drawArc(ink, 195f, 150f, false, Offset(e.x - w * 0.06f, e.y - h * 0.04f), Size(w * 0.12f, h * 0.09f), style = Stroke(strokeW, cap = StrokeCap.Round))
            }
        }
        "star" -> {
            listOf(leftEye, rightEye).forEach { e -> drawMiniStar(e, w * 0.075f, Color(0xFFFEF08A), ink) }
        }
        "heart" -> {
            listOf(leftEye, rightEye).forEach { e -> drawMiniHeart(e, w * 0.075f, Color(0xFFE03131)) }
        }
        "angry" -> {
            listOf(leftEye, rightEye).forEach { e -> drawCircle(ink, w * 0.042f, e + Offset(0f, h * 0.02f)) }
            drawLine(ink, Offset(w * 0.29f, h * 0.36f), Offset(w * 0.45f, h * 0.42f), strokeW, StrokeCap.Round)
            drawLine(ink, Offset(w * 0.71f, h * 0.36f), Offset(w * 0.55f, h * 0.42f), strokeW, StrokeCap.Round)
        }
        "sad", "worried" -> {
            listOf(leftEye, rightEye).forEach { e -> drawCircle(ink, w * 0.042f, e + Offset(0f, h * 0.02f)) }
            drawLine(ink, Offset(w * 0.29f, h * 0.42f), Offset(w * 0.44f, h * 0.36f), strokeW, StrokeCap.Round)
            drawLine(ink, Offset(w * 0.71f, h * 0.42f), Offset(w * 0.56f, h * 0.36f), strokeW, StrokeCap.Round)
        }
        "wide" -> {
            listOf(leftEye, rightEye).forEach { e ->
                drawCircle(Color.White, w * 0.075f, e)
                drawCircle(ink, w * 0.036f, e)
            }
        }
        "closed" -> {
            listOf(leftEye, rightEye).forEach { e ->
                drawArc(ink, 15f, 150f, false, Offset(e.x - w * 0.06f, e.y - h * 0.03f), Size(w * 0.12f, h * 0.08f), style = Stroke(strokeW, cap = StrokeCap.Round))
            }
        }
        "half" -> {
            listOf(leftEye, rightEye).forEach { e ->
                drawCircle(ink, w * 0.038f, e + Offset(0f, h * 0.02f))
                drawLine(ink, Offset(e.x - w * 0.06f, e.y - h * 0.01f), Offset(e.x + w * 0.06f, e.y - h * 0.01f), strokeW, StrokeCap.Round)
            }
        }
        "side" -> {
            listOf(leftEye, rightEye).forEach { e ->
                drawCircle(Color.White, w * 0.06f, e)
                drawCircle(ink, w * 0.032f, e + Offset(w * 0.024f, 0f))
            }
        }
        "squint" -> {
            drawLine(ink, Offset(w * 0.32f, h * 0.42f), Offset(w * 0.43f, h * 0.47f), strokeW, StrokeCap.Round)
            drawLine(ink, Offset(w * 0.32f, h * 0.51f), Offset(w * 0.43f, h * 0.47f), strokeW, StrokeCap.Round)
            drawLine(ink, Offset(w * 0.68f, h * 0.42f), Offset(w * 0.57f, h * 0.47f), strokeW, StrokeCap.Round)
            drawLine(ink, Offset(w * 0.68f, h * 0.51f), Offset(w * 0.57f, h * 0.47f), strokeW, StrokeCap.Round)
        }
        "one_raised" -> {
            listOf(leftEye, rightEye).forEach { e -> drawCircle(ink, w * 0.042f, e) }
            drawLine(ink, Offset(w * 0.31f, h * 0.39f), Offset(w * 0.44f, h * 0.39f), strokeW, StrokeCap.Round)
            drawArc(ink, 200f, 140f, false, Offset(w * 0.55f, h * 0.33f), Size(w * 0.14f, h * 0.08f), style = Stroke(strokeW, cap = StrokeCap.Round))
        }
        else -> {
            listOf(leftEye, rightEye).forEach { e -> drawCircle(ink, w * 0.044f, e) }
        }
    }

    when (mouthStyle) {
        "big_smile" -> drawArc(ink, 15f, 150f, false, Offset(w * 0.34f, h * 0.52f), Size(w * 0.32f, h * 0.20f), style = Stroke(strokeW * 1.1f, cap = StrokeCap.Round))
        "open_smile" -> {
            drawArc(Color(0xFF7F1D1D), 0f, 180f, true, Offset(w * 0.34f, h * 0.54f), Size(w * 0.32f, h * 0.22f))
            drawArc(Color(0xFFFF8787), 15f, 150f, true, Offset(w * 0.40f, h * 0.64f), Size(w * 0.20f, h * 0.11f))
        }
        "gentle_smile", "small_smile" -> drawArc(ink, 25f, 130f, false, Offset(w * 0.38f, h * 0.55f), Size(w * 0.24f, h * 0.14f), style = Stroke(strokeW, cap = StrokeCap.Round))
        "smirk" -> drawArc(ink, 20f, 100f, false, Offset(w * 0.40f, h * 0.54f), Size(w * 0.24f, h * 0.14f), style = Stroke(strokeW, cap = StrokeCap.Round))
        "frown", "angry_frown" -> drawArc(ink, 200f, 140f, false, Offset(w * 0.36f, h * 0.62f), Size(w * 0.28f, h * 0.16f), style = Stroke(strokeW * 1.1f, cap = StrokeCap.Round))
        "small_frown" -> drawArc(ink, 210f, 120f, false, Offset(w * 0.40f, h * 0.63f), Size(w * 0.20f, h * 0.12f), style = Stroke(strokeW, cap = StrokeCap.Round))
        "o_mouth", "yawn" -> drawOval(Color(0xFF7F1D1D), Offset(w * 0.43f, h * 0.60f), Size(w * 0.14f, h * 0.15f))
        "scream" -> drawOval(Color(0xFF1F2937), Offset(w * 0.40f, h * 0.58f), Size(w * 0.20f, h * 0.20f))
        "flat" -> drawLine(ink, Offset(w * 0.38f, h * 0.66f), Offset(w * 0.62f, h * 0.66f), strokeW, StrokeCap.Round)
        "skew" -> drawLine(ink, Offset(w * 0.38f, h * 0.68f), Offset(w * 0.62f, h * 0.62f), strokeW, StrokeCap.Round)
        "wavy" -> {
            val wp = Path().apply {
                moveTo(w * 0.36f, h * 0.66f)
                quadraticTo(w * 0.43f, h * 0.60f, w * 0.50f, h * 0.66f)
                quadraticTo(w * 0.57f, h * 0.72f, w * 0.64f, h * 0.66f)
            }
            drawPath(wp, ink, style = Stroke(strokeW, cap = StrokeCap.Round))
        }
        "tongue" -> {
            drawArc(ink, 15f, 150f, false, Offset(w * 0.36f, h * 0.54f), Size(w * 0.28f, h * 0.16f), style = Stroke(strokeW, cap = StrokeCap.Round))
            drawArc(Color(0xFFFF6B6B), 0f, 180f, true, Offset(w * 0.46f, h * 0.62f), Size(w * 0.14f, h * 0.16f))
        }
    }

    if (tear) {
        val t = Path().apply {
            moveTo(w * 0.35f, h * 0.54f)
            quadraticTo(w * 0.29f, h * 0.66f, w * 0.35f, h * 0.68f)
            quadraticTo(w * 0.41f, h * 0.66f, w * 0.35f, h * 0.54f); close()
        }
        drawPath(t, Color(0xFF38BDF8))
    }
    if (sweat) {
        val s = Path().apply {
            moveTo(w * 0.77f, h * 0.26f)
            quadraticTo(w * 0.71f, h * 0.38f, w * 0.77f, h * 0.40f)
            quadraticTo(w * 0.83f, h * 0.38f, w * 0.77f, h * 0.26f); close()
        }
        drawPath(s, Color(0xFF38BDF8))
    }
    if (angerVein) {
        drawLine(Color(0xFF991B1B), Offset(w * 0.72f, h * 0.24f), Offset(w * 0.82f, h * 0.34f), 5f, StrokeCap.Round)
        drawLine(Color(0xFF991B1B), Offset(w * 0.82f, h * 0.24f), Offset(w * 0.72f, h * 0.34f), 5f, StrokeCap.Round)
    }
    if (sparkles) {
        drawCircle(Color(0xFFFEF08A), w * 0.035f, Offset(w * 0.20f, h * 0.22f))
        drawCircle(Color(0xFFFEF08A), w * 0.045f, Offset(w * 0.82f, h * 0.24f))
    }
    if (zzz) {
        drawLine(Color(0xFF5F3DC4), Offset(w * 0.74f, h * 0.20f), Offset(w * 0.84f, h * 0.20f), 4f, StrokeCap.Round)
        drawLine(Color(0xFF5F3DC4), Offset(w * 0.84f, h * 0.20f), Offset(w * 0.74f, h * 0.30f), 4f, StrokeCap.Round)
        drawLine(Color(0xFF5F3DC4), Offset(w * 0.74f, h * 0.30f), Offset(w * 0.84f, h * 0.30f), 4f, StrokeCap.Round)
    }
    if (questionMark) {
        drawArc(Color(0xFF1971C2), 180f, 240f, false, Offset(w * 0.75f, h * 0.14f), Size(w * 0.12f, h * 0.12f), style = Stroke(5f, cap = StrokeCap.Round))
        drawCircle(Color(0xFF1971C2), 4f, Offset(w * 0.81f, h * 0.31f))
    }
    if (thermometer) {
        rotate(-25f, Offset(w * 0.62f, h * 0.66f)) {
            drawRoundRect(Color.White, Offset(w * 0.52f, h * 0.62f), Size(w * 0.30f, h * 0.07f), CornerRadius(8f, 8f))
            drawRoundRect(Color(0xFFE03131), Offset(w * 0.56f, h * 0.64f), Size(w * 0.18f, h * 0.03f), CornerRadius(4f, 4f))
        }
    }
}

private fun DrawScope.drawMiniStar(c: Offset, r: Float, fill: Color, stroke: Color) {
    val p = Path()
    for (i in 0 until 10) {
        val rad = if (i % 2 == 0) r else r * 0.45f
        val a = (i * 36.0 - 90.0) * PI / 180.0
        val x = c.x + rad * cos(a).toFloat()
        val y = c.y + rad * sin(a).toFloat()
        if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
    }
    p.close()
    drawPath(p, fill)
    drawPath(p, stroke, style = Stroke(2.5f))
}

private fun DrawScope.drawMiniHeart(c: Offset, r: Float, col: Color) {
    val p = Path().apply {
        moveTo(c.x, c.y + r * 0.9f)
        cubicTo(c.x - r * 1.4f, c.y, c.x - r * 0.8f, c.y - r * 1.1f, c.x, c.y - r * 0.3f)
        cubicTo(c.x + r * 0.8f, c.y - r * 1.1f, c.x + r * 1.4f, c.y, c.x, c.y + r * 0.9f)
        close()
    }
    drawPath(p, col)
}

/* ==================== APPEARANCE ==================== */
private fun DrawScope.drawGlasses() {
    val w = size.width; val h = size.height
    drawCircle(Color(0x5574C0FC), w * 0.17f, Offset(w * 0.30f, h * 0.52f))
    drawCircle(Color(0x5574C0FC), w * 0.17f, Offset(w * 0.70f, h * 0.52f))
    drawCircle(Color(0xFF1E293B), w * 0.17f, Offset(w * 0.30f, h * 0.52f), style = Stroke(8f))
    drawCircle(Color(0xFF1E293B), w * 0.17f, Offset(w * 0.70f, h * 0.52f), style = Stroke(8f))
    drawLine(Color(0xFF1E293B), Offset(w * 0.47f, h * 0.50f), Offset(w * 0.53f, h * 0.50f), 7f, StrokeCap.Round)
}

private fun DrawScope.drawMustache() {
    val w = size.width; val h = size.height
    val m = Path().apply {
        moveTo(w * 0.50f, h * 0.48f)
        cubicTo(w * 0.36f, h * 0.34f, w * 0.16f, h * 0.52f, w * 0.14f, h * 0.62f)
        cubicTo(w * 0.28f, h * 0.68f, w * 0.44f, h * 0.62f, w * 0.50f, h * 0.56f)
        cubicTo(w * 0.56f, h * 0.62f, w * 0.72f, h * 0.68f, w * 0.86f, h * 0.62f)
        cubicTo(w * 0.84f, h * 0.52f, w * 0.64f, h * 0.34f, w * 0.50f, h * 0.48f)
        close()
    }
    drawPath(m, Color(0xFF4A2511))
}

private fun DrawScope.drawFaceFeature(hasBeard: Boolean = false, hasFreckles: Boolean = false) {
    val w = size.width; val h = size.height
    drawCircle(Color(0xFFFFD8A8), w * 0.30f, Offset(w * 0.50f, h * 0.50f))
    drawCircle(Color(0xFF1F2937), w * 0.032f, Offset(w * 0.40f, h * 0.44f))
    drawCircle(Color(0xFF1F2937), w * 0.032f, Offset(w * 0.60f, h * 0.44f))
    if (hasBeard) {
        drawArc(Color(0xFF5C3A21), 0f, 180f, true, Offset(w * 0.20f, h * 0.32f), Size(w * 0.60f, h * 0.54f))
        drawArc(Color.White, 15f, 150f, false, Offset(w * 0.40f, h * 0.58f), Size(w * 0.20f, h * 0.08f), style = Stroke(4f, cap = StrokeCap.Round))
    }
    if (hasFreckles) {
        listOf(0.32f to 0.54f, 0.37f to 0.57f, 0.34f to 0.60f, 0.62f to 0.54f, 0.67f to 0.57f, 0.64f to 0.60f).forEach { (xf, yf) ->
            drawCircle(Color(0xFFB45309), w * 0.018f, Offset(w * xf, h * yf))
        }
        drawArc(Color(0xFF1F2937), 20f, 140f, false, Offset(w * 0.40f, h * 0.60f), Size(w * 0.20f, h * 0.10f), style = Stroke(4.5f, cap = StrokeCap.Round))
    }
}

private fun DrawScope.drawHairPortrait(style: String, hairColor: Color) {
    val w = size.width; val h = size.height
    if (style == "ponytail") {
        drawOval(hairColor, Offset(w * 0.66f, h * 0.28f), Size(w * 0.22f, h * 0.44f))
    }
    if (style == "straight") {
        drawRoundRect(hairColor, Offset(w * 0.20f, h * 0.22f), Size(w * 0.60f, h * 0.60f), CornerRadius(40f, 40f))
    }
    drawCircle(Color(0xFFFFD8A8), w * 0.26f, Offset(w * 0.50f, h * 0.52f))
    if (style == "curly") {
        listOf(0.28f to 0.34f, 0.40f to 0.24f, 0.54f to 0.24f, 0.68f to 0.32f, 0.24f to 0.48f, 0.74f to 0.48f).forEach { (xf, yf) ->
            drawCircle(hairColor, w * 0.11f, Offset(w * xf, h * yf))
        }
    } else if (style == "short" || style == "ponytail") {
        drawArc(hairColor, 180f, 180f, true, Offset(w * 0.24f, h * 0.24f), Size(w * 0.52f, h * 0.36f))
    } else if (style == "bald") {
        drawOval(Color(0x77FFFFFF), Offset(w * 0.36f, h * 0.31f), Size(w * 0.14f, h * 0.08f))
    }
    drawCircle(Color(0xFF1F2937), w * 0.03f, Offset(w * 0.41f, h * 0.50f))
    drawCircle(Color(0xFF1F2937), w * 0.03f, Offset(w * 0.59f, h * 0.50f))
    drawArc(Color(0xFF1F2937), 20f, 140f, false, Offset(w * 0.41f, h * 0.56f), Size(w * 0.18f, h * 0.10f), style = Stroke(4.5f, cap = StrokeCap.Round))
}

/* ==================== HOME & FURNITURE 1 ==================== */
private fun DrawScope.drawBed() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF8D5524), Offset(w * 0.14f, h * 0.32f), Size(w * 0.12f, h * 0.48f), CornerRadius(8f, 8f))
    drawRoundRect(Color(0xFF8D5524), Offset(w * 0.14f, h * 0.64f), Size(w * 0.72f, h * 0.16f), CornerRadius(8f, 8f))
    drawRoundRect(Color.White, Offset(w * 0.26f, h * 0.46f), Size(w * 0.18f, h * 0.12f), CornerRadius(10f, 10f))
    drawRoundRect(Color(0xFF339AF0), Offset(w * 0.26f, h * 0.52f), Size(w * 0.60f, h * 0.16f), CornerRadius(10f, 10f))
}

private fun DrawScope.drawChair() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFFA97142), Offset(w * 0.30f, h * 0.20f), Size(w * 0.40f, h * 0.34f), CornerRadius(10f, 10f))
    drawRoundRect(Color(0xFF8D5524), Offset(w * 0.26f, h * 0.52f), Size(w * 0.48f, h * 0.10f), CornerRadius(8f, 8f))
    drawLine(Color(0xFF6B4226), Offset(w * 0.32f, h * 0.62f), Offset(w * 0.32f, h * 0.86f), 10f, StrokeCap.Round)
    drawLine(Color(0xFF6B4226), Offset(w * 0.68f, h * 0.62f), Offset(w * 0.68f, h * 0.86f), 10f, StrokeCap.Round)
}

private fun DrawScope.drawTable() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFFA97142), Offset(w * 0.12f, h * 0.38f), Size(w * 0.76f, h * 0.12f), CornerRadius(8f, 8f))
    drawLine(Color(0xFF6B4226), Offset(w * 0.22f, h * 0.50f), Offset(w * 0.22f, h * 0.84f), 10f, StrokeCap.Round)
    drawLine(Color(0xFF6B4226), Offset(w * 0.78f, h * 0.50f), Offset(w * 0.78f, h * 0.84f), 10f, StrokeCap.Round)
}

private fun DrawScope.drawSofa() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF7950F2), Offset(w * 0.18f, h * 0.34f), Size(w * 0.64f, h * 0.34f), CornerRadius(18f, 18f))
    drawRoundRect(Color(0xFF5F3DC4), Offset(w * 0.12f, h * 0.48f), Size(w * 0.14f, h * 0.28f), CornerRadius(12f, 12f))
    drawRoundRect(Color(0xFF5F3DC4), Offset(w * 0.74f, h * 0.48f), Size(w * 0.14f, h * 0.28f), CornerRadius(12f, 12f))
    drawRoundRect(Color(0xFF9775FA), Offset(w * 0.22f, h * 0.56f), Size(w * 0.56f, h * 0.20f), CornerRadius(10f, 10f))
}

private fun DrawScope.drawDesk() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFFA97142), Offset(w * 0.12f, h * 0.36f), Size(w * 0.76f, h * 0.10f), CornerRadius(6f, 6f))
    drawRoundRect(Color(0xFF8D5524), Offset(w * 0.60f, h * 0.46f), Size(w * 0.24f, h * 0.36f), CornerRadius(6f, 6f))
    drawLine(Color(0xFF6B4226), Offset(w * 0.18f, h * 0.46f), Offset(w * 0.18f, h * 0.82f), 9f, StrokeCap.Round)
    drawCircle(Color(0xFFFFE066), 5f, Offset(w * 0.72f, h * 0.56f))
    drawCircle(Color(0xFFFFE066), 5f, Offset(w * 0.72f, h * 0.70f))
}

private fun DrawScope.drawLamp() {
    val w = size.width; val h = size.height
    val shade = Path().apply { moveTo(w * 0.32f, h * 0.20f); lineTo(w * 0.68f, h * 0.20f); lineTo(w * 0.78f, h * 0.50f); lineTo(w * 0.22f, h * 0.50f); close() }
    drawPath(shade, Color(0xFFFFD43B))
    drawLine(Color(0xFF475569), Offset(w * 0.50f, h * 0.50f), Offset(w * 0.50f, h * 0.80f), 9f)
    drawRoundRect(Color(0xFF334155), Offset(w * 0.32f, h * 0.78f), Size(w * 0.36f, h * 0.09f), CornerRadius(10f, 10f))
}

private fun DrawScope.drawMirror() {
    val w = size.width; val h = size.height
    drawOval(Color(0xFFD97706), Offset(w * 0.24f, h * 0.14f), Size(w * 0.52f, h * 0.72f))
    drawOval(Brush.linearGradient(listOf(Color(0xFFE0F2FE), Color(0xFF7DD3FC))), Offset(w * 0.30f, h * 0.20f), Size(w * 0.40f, h * 0.60f))
    drawLine(Color(0xAAFFFFFF), Offset(w * 0.38f, h * 0.32f), Offset(w * 0.56f, h * 0.50f), 7f, StrokeCap.Round)
}

private fun DrawScope.drawDoor() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF8D5524), Offset(w * 0.26f, h * 0.14f), Size(w * 0.48f, h * 0.72f), CornerRadius(10f, 10f))
    drawRoundRect(Color(0xFFA97142), Offset(w * 0.34f, h * 0.22f), Size(w * 0.32f, h * 0.24f), CornerRadius(6f, 6f))
    drawRoundRect(Color(0xFFA97142), Offset(w * 0.34f, h * 0.54f), Size(w * 0.32f, h * 0.24f), CornerRadius(6f, 6f))
    drawCircle(Color(0xFFFACC15), w * 0.045f, Offset(w * 0.66f, h * 0.52f))
}

private fun DrawScope.drawWindow() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF8D5524), Offset(w * 0.18f, h * 0.18f), Size(w * 0.64f, h * 0.64f), CornerRadius(10f, 10f))
    drawRoundRect(Color(0xFF74C0FC), Offset(w * 0.24f, h * 0.24f), Size(w * 0.52f, h * 0.52f), CornerRadius(6f, 6f))
    drawLine(Color(0xFF8D5524), Offset(w * 0.50f, h * 0.22f), Offset(w * 0.50f, h * 0.78f), 8f)
    drawLine(Color(0xFF8D5524), Offset(w * 0.22f, h * 0.50f), Offset(w * 0.78f, h * 0.50f), 8f)
}

private fun DrawScope.drawBookshelf() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF8D5524), Offset(w * 0.20f, h * 0.14f), Size(w * 0.60f, h * 0.72f), CornerRadius(10f, 10f))
    val cols = listOf(Color(0xFFFF6B6B), Color(0xFF339AF0), Color(0xFF51CF66), Color(0xFFFFD43B))
    for (row in 0..1) {
        val y = h * (0.22f + row * 0.30f)
        for (b in 0..3) {
            drawRoundRect(cols[(row + b) % cols.size], Offset(w * (0.26f + b * 0.12f), y), Size(w * 0.10f, h * 0.22f), CornerRadius(4f, 4f))
        }
        drawRect(Color(0xFF5C3A21), Offset(w * 0.22f, y + h * 0.22f), Size(w * 0.56f, h * 0.05f))
    }
}

private fun DrawScope.drawWardrobe() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFFA97142), Offset(w * 0.20f, h * 0.14f), Size(w * 0.60f, h * 0.72f), CornerRadius(10f, 10f))
    drawLine(Color(0xFF5C3A21), Offset(w * 0.50f, h * 0.16f), Offset(w * 0.50f, h * 0.84f), 5f)
    drawCircle(Color(0xFFFACC15), 6f, Offset(w * 0.43f, h * 0.50f))
    drawCircle(Color(0xFFFACC15), 6f, Offset(w * 0.57f, h * 0.50f))
}

private fun DrawScope.drawCarpet() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFFE03131), Offset(w * 0.14f, h * 0.30f), Size(w * 0.72f, h * 0.44f), CornerRadius(12f, 12f))
    drawRoundRect(Color(0xFFFFD43B), Offset(w * 0.22f, h * 0.38f), Size(w * 0.56f, h * 0.28f), CornerRadius(8f, 8f), style = Stroke(5f))
    drawCircle(Color(0xFFFFD43B), w * 0.08f, Offset(w * 0.50f, h * 0.52f))
}

private fun DrawScope.drawCurtain() {
    val w = size.width; val h = size.height
    drawLine(Color(0xFF475569), Offset(w * 0.12f, h * 0.20f), Offset(w * 0.88f, h * 0.20f), 8f, StrokeCap.Round)
    drawRoundRect(Color(0xFFF06595), Offset(w * 0.16f, h * 0.22f), Size(w * 0.24f, h * 0.62f), CornerRadius(12f, 12f))
    drawRoundRect(Color(0xFFF06595), Offset(w * 0.60f, h * 0.22f), Size(w * 0.24f, h * 0.62f), CornerRadius(12f, 12f))
}

private fun DrawScope.drawPillow() {
    val w = size.width; val h = size.height
    drawRoundRect(Brush.radialGradient(listOf(Color.White, Color(0xFFD0EBFF)), Offset(w * 0.42f, h * 0.44f), w * 0.5f), Offset(w * 0.14f, h * 0.28f), Size(w * 0.72f, h * 0.46f), CornerRadius(32f, 32f))
    drawRoundRect(Color(0xFF74C0FC), Offset(w * 0.14f, h * 0.28f), Size(w * 0.72f, h * 0.46f), CornerRadius(32f, 32f), style = Stroke(4f))
}

private fun DrawScope.drawBlanket() {
    val w = size.width; val h = size.height
    for (i in 0..2) {
        drawRoundRect(if (i % 2 == 0) Color(0xFF7950F2) else Color(0xFFB197FC), Offset(w * 0.16f, h * (0.34f + i * 0.14f)), Size(w * 0.68f, h * 0.18f), CornerRadius(16f, 16f))
    }
}

private fun DrawScope.drawStairs() {
    val w = size.width; val h = size.height
    val p = Path().apply {
        moveTo(w * 0.14f, h * 0.84f); lineTo(w * 0.14f, h * 0.68f); lineTo(w * 0.34f, h * 0.68f)
        lineTo(w * 0.34f, h * 0.50f); lineTo(w * 0.56f, h * 0.50f); lineTo(w * 0.56f, h * 0.32f)
        lineTo(w * 0.86f, h * 0.32f); lineTo(w * 0.86f, h * 0.84f); close()
    }
    drawPath(p, Color(0xFFA97142))
}

private fun DrawScope.drawBalcony() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF74C0FC), Offset(w * 0.26f, h * 0.16f), Size(w * 0.48f, h * 0.44f), CornerRadius(8f, 8f))
    drawRoundRect(Color(0xFF475569), Offset(w * 0.14f, h * 0.56f), Size(w * 0.72f, h * 0.26f), CornerRadius(6f, 6f), style = Stroke(7f))
    for (i in 1..4) drawLine(Color(0xFF475569), Offset(w * (0.14f + i * 0.144f), h * 0.56f), Offset(w * (0.14f + i * 0.144f), h * 0.82f), 5f)
}

private fun DrawScope.drawGarden() {
    val w = size.width; val h = size.height
    drawOval(Color(0xFF40C057), Offset(w * 0.10f, h * 0.62f), Size(w * 0.80f, h * 0.26f))
    drawLine(Color(0xFF2B8A3E), Offset(w * 0.34f, h * 0.70f), Offset(w * 0.34f, h * 0.42f), 7f)
    drawLine(Color(0xFF2B8A3E), Offset(w * 0.64f, h * 0.70f), Offset(w * 0.64f, h * 0.38f), 7f)
    drawCircle(Color(0xFFFF6B6B), w * 0.11f, Offset(w * 0.34f, h * 0.38f))
    drawCircle(Color(0xFFFFD43B), w * 0.05f, Offset(w * 0.34f, h * 0.38f))
    drawCircle(Color(0xFFB197FC), w * 0.12f, Offset(w * 0.64f, h * 0.34f))
    drawCircle(Color(0xFFFFD43B), w * 0.05f, Offset(w * 0.64f, h * 0.34f))
}

/* ==================== APPLIANCES 2 ==================== */
private fun DrawScope.drawFridge() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFFE2E8F0), Offset(w * 0.26f, h * 0.14f), Size(w * 0.48f, h * 0.72f), CornerRadius(14f, 14f))
    drawLine(Color(0xFF94A3B8), Offset(w * 0.26f, h * 0.42f), Offset(w * 0.74f, h * 0.42f), 4f)
    drawLine(Color(0xFF475569), Offset(w * 0.66f, h * 0.24f), Offset(w * 0.66f, h * 0.36f), 6f, StrokeCap.Round)
    drawLine(Color(0xFF475569), Offset(w * 0.66f, h * 0.48f), Offset(w * 0.66f, h * 0.66f), 6f, StrokeCap.Round)
}

private fun DrawScope.drawWasherOrDryer(drumCol: Color, bubbles: Boolean) {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFFE2E8F0), Offset(w * 0.20f, h * 0.16f), Size(w * 0.60f, h * 0.70f), CornerRadius(14f, 14f))
    drawCircle(Color(0xFF475569), w * 0.20f, Offset(w * 0.50f, h * 0.58f))
    drawCircle(drumCol, w * 0.15f, Offset(w * 0.50f, h * 0.58f))
    if (bubbles) {
        drawCircle(Color.White, w * 0.04f, Offset(w * 0.45f, h * 0.54f))
        drawCircle(Color.White, w * 0.03f, Offset(w * 0.55f, h * 0.62f))
    }
    drawCircle(Color(0xFF339AF0), 6f, Offset(w * 0.68f, h * 0.26f))
}

private fun DrawScope.drawMicrowave() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF475569), Offset(w * 0.12f, h * 0.28f), Size(w * 0.76f, h * 0.46f), CornerRadius(14f, 14f))
    drawRoundRect(Color(0xFF1E293B), Offset(w * 0.18f, h * 0.35f), Size(w * 0.46f, h * 0.32f), CornerRadius(8f, 8f))
    drawCircle(Color(0xFF38BDF8), 7f, Offset(w * 0.76f, h * 0.46f))
    drawCircle(Color(0xFFFACC15), 7f, Offset(w * 0.76f, h * 0.60f))
}

private fun DrawScope.drawToaster() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFFD97706), Offset(w * 0.28f, h * 0.22f), Size(w * 0.44f, h * 0.32f), CornerRadius(14f, 14f))
    drawRoundRect(Color(0xFFCBD5E1), Offset(w * 0.16f, h * 0.40f), Size(w * 0.68f, h * 0.42f), CornerRadius(18f, 18f))
    drawRoundRect(Color(0xFF475569), Offset(w * 0.80f, h * 0.52f), Size(w * 0.09f, h * 0.07f), CornerRadius(4f, 4f))
}

private fun DrawScope.drawVacuum() {
    val w = size.width; val h = size.height
    drawArc(Color(0xFFE03131), 180f, 180f, true, Offset(w * 0.18f, h * 0.46f), Size(w * 0.44f, h * 0.44f))
    drawCircle(Color(0xFF1E293B), w * 0.09f, Offset(w * 0.28f, h * 0.74f))
    drawLine(Color(0xFF64748B), Offset(w * 0.54f, h * 0.56f), Offset(w * 0.78f, h * 0.24f), 8f, StrokeCap.Round)
    drawLine(Color(0xFF64748B), Offset(w * 0.78f, h * 0.24f), Offset(w * 0.82f, h * 0.76f), 7f, StrokeCap.Round)
    drawRoundRect(Color(0xFF1E293B), Offset(w * 0.70f, h * 0.74f), Size(w * 0.20f, h * 0.09f), CornerRadius(6f, 6f))
}

private fun DrawScope.drawClothesIron() {
    val w = size.width; val h = size.height
    val body = Path().apply { moveTo(w * 0.14f, h * 0.72f); quadraticTo(w * 0.26f, h * 0.42f, w * 0.78f, h * 0.46f); lineTo(w * 0.82f, h * 0.72f); close() }
    drawPath(body, Color(0xFF339AF0))
    drawLine(Color(0xFF94A3B8), Offset(w * 0.14f, h * 0.74f), Offset(w * 0.82f, h * 0.74f), 9f, StrokeCap.Round)
    drawArc(Color(0xFF1971C2), 180f, 180f, false, Offset(w * 0.36f, h * 0.30f), Size(w * 0.40f, h * 0.30f), style = Stroke(9f))
}

private fun DrawScope.drawFan() {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.42f)
    drawCircle(Color(0xFFCBD5E1), w * 0.28f, c, style = Stroke(5f))
    for (deg in listOf(0f, 120f, 240f)) {
        rotate(deg, c) { drawOval(Color(0xFF38BDF8), Offset(c.x - w * 0.07f, c.y - h * 0.24f), Size(w * 0.14f, h * 0.24f)) }
    }
    drawCircle(Color(0xFF334155), w * 0.06f, c)
    drawLine(Color(0xFF475569), Offset(w * 0.50f, h * 0.68f), Offset(w * 0.50f, h * 0.84f), 8f)
    drawRoundRect(Color(0xFF334155), Offset(w * 0.32f, h * 0.80f), Size(w * 0.36f, h * 0.08f), CornerRadius(8f, 8f))
}

private fun DrawScope.drawHeater() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFFE2E8F0), Offset(w * 0.16f, h * 0.30f), Size(w * 0.68f, h * 0.50f), CornerRadius(14f, 14f))
    for (i in 0..4) drawRoundRect(Color(0xFF94A3B8), Offset(w * (0.24f + i * 0.12f), h * 0.38f), Size(w * 0.06f, h * 0.34f), CornerRadius(6f, 6f))
    for (i in 0..2) drawLine(Color(0xFFF97316), Offset(w * (0.34f + i * 0.16f), h * 0.24f), Offset(w * (0.34f + i * 0.16f), h * 0.14f), 6f, StrokeCap.Round)
}

private fun DrawScope.drawClock() {
    val w = size.width; val h = size.height
    val c = Offset(w * 0.50f, h * 0.52f)
    drawCircle(Color(0xFF339AF0), w * 0.34f, c)
    drawCircle(Color.White, w * 0.28f, c)
    drawLine(Color(0xFF1E293B), c, Offset(c.x, c.y - h * 0.18f), 7f, StrokeCap.Round)
    drawLine(Color(0xFFE03131), c, Offset(c.x + w * 0.14f, c.y + h * 0.06f), 5f, StrokeCap.Round)
    drawCircle(Color(0xFF1E293B), 6f, c)
}

private fun DrawScope.drawBroom() {
    val w = size.width; val h = size.height
    drawLine(Color(0xFFA97142), Offset(w * 0.50f, h * 0.12f), Offset(w * 0.50f, h * 0.58f), 9f, StrokeCap.Round)
    val head = Path().apply { moveTo(w * 0.36f, h * 0.56f); lineTo(w * 0.64f, h * 0.56f); lineTo(w * 0.74f, h * 0.86f); lineTo(w * 0.26f, h * 0.86f); close() }
    drawPath(head, Color(0xFFF59F00))
}

private fun DrawScope.drawBucket() {
    val w = size.width; val h = size.height
    drawArc(Color(0xFF64748B), 180f, 180f, false, Offset(w * 0.28f, h * 0.16f), Size(w * 0.44f, h * 0.34f), style = Stroke(6f))
    val b = Path().apply { moveTo(w * 0.24f, h * 0.34f); lineTo(w * 0.76f, h * 0.34f); lineTo(w * 0.68f, h * 0.84f); lineTo(w * 0.32f, h * 0.84f); close() }
    drawPath(b, Color(0xFF339AF0))
}

private fun DrawScope.drawTowel() {
    val w = size.width; val h = size.height
    drawLine(Color(0xFF64748B), Offset(w * 0.14f, h * 0.24f), Offset(w * 0.86f, h * 0.24f), 8f, StrokeCap.Round)
    drawRoundRect(Color(0xFF20C997), Offset(w * 0.26f, h * 0.24f), Size(w * 0.48f, h * 0.58f), CornerRadius(10f, 10f))
    drawLine(Color.White, Offset(w * 0.28f, h * 0.68f), Offset(w * 0.72f, h * 0.68f), 6f)
}

private fun DrawScope.drawHanger() {
    val w = size.width; val h = size.height
    drawArc(Color(0xFF64748B), 180f, 240f, false, Offset(w * 0.44f, h * 0.20f), Size(w * 0.12f, h * 0.14f), style = Stroke(6f, cap = StrokeCap.Round))
    val tri = Path().apply { moveTo(w * 0.50f, h * 0.36f); lineTo(w * 0.14f, h * 0.68f); lineTo(w * 0.86f, h * 0.68f); close() }
    drawPath(tri, Color(0xFFA97142), style = Stroke(9f, join = StrokeJoin.Round))
}

private fun DrawScope.drawTrashCan() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF475569), Offset(w * 0.22f, h * 0.24f), Size(w * 0.56f, h * 0.09f), CornerRadius(6f, 6f))
    val can = Path().apply { moveTo(w * 0.26f, h * 0.34f); lineTo(w * 0.74f, h * 0.34f); lineTo(w * 0.68f, h * 0.86f); lineTo(w * 0.32f, h * 0.86f); close() }
    drawPath(can, Color(0xFF94A3B8))
}

private fun DrawScope.drawDishwasher() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFFCBD5E1), Offset(w * 0.20f, h * 0.18f), Size(w * 0.60f, h * 0.68f), CornerRadius(12f, 12f))
    drawRect(Color(0xFF475569), Offset(w * 0.20f, h * 0.18f), Size(w * 0.60f, h * 0.14f))
    drawCircle(Color(0xFF38BDF8), w * 0.14f, Offset(w * 0.50f, h * 0.58f))
    drawCircle(Color.White, w * 0.09f, Offset(w * 0.50f, h * 0.58f))
}

private fun DrawScope.drawAirConditioner() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFFF1F5F9), Offset(w * 0.12f, h * 0.24f), Size(w * 0.76f, h * 0.30f), CornerRadius(14f, 14f))
    drawRoundRect(Color(0xFF94A3B8), Offset(w * 0.12f, h * 0.24f), Size(w * 0.76f, h * 0.30f), CornerRadius(14f, 14f), style = Stroke(3f))
    for (i in 0..2) drawLine(Color(0xFF38BDF8), Offset(w * (0.30f + i * 0.20f), h * 0.60f), Offset(w * (0.26f + i * 0.20f), h * 0.78f), 6f, StrokeCap.Round)
}

private fun DrawScope.drawRemote() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF1E293B), Offset(w * 0.34f, h * 0.14f), Size(w * 0.32f, h * 0.72f), CornerRadius(16f, 16f))
    drawCircle(Color(0xFFE03131), w * 0.045f, Offset(w * 0.44f, h * 0.26f))
    for (r in 0..2) for (c in 0..1) drawCircle(Color(0xFF94A3B8), w * 0.032f, Offset(w * (0.43f + c * 0.14f), h * (0.42f + r * 0.14f)))
}

/* ==================== TOOLS & DIY ==================== */
private fun DrawScope.drawHammer() {
    val w = size.width; val h = size.height
    rotate(-35f) {
        drawRoundRect(Color(0xFFA97142), Offset(w * 0.45f, h * 0.34f), Size(w * 0.10f, h * 0.52f), CornerRadius(8f, 8f))
        drawRoundRect(Color(0xFF475569), Offset(w * 0.26f, h * 0.20f), Size(w * 0.48f, h * 0.18f), CornerRadius(8f, 8f))
    }
}

private fun DrawScope.drawScrewdriver() {
    val w = size.width; val h = size.height
    rotate(-35f) {
        drawRoundRect(Color(0xFFE03131), Offset(w * 0.42f, h * 0.50f), Size(w * 0.16f, h * 0.34f), CornerRadius(12f, 12f))
        drawLine(Color(0xFF94A3B8), Offset(w * 0.50f, h * 0.50f), Offset(w * 0.50f, h * 0.16f), 8f, StrokeCap.Round)
    }
}

private fun DrawScope.drawWrench() {
    val w = size.width; val h = size.height
    rotate(-35f) {
        drawLine(Color(0xFF64748B), Offset(w * 0.50f, h * 0.30f), Offset(w * 0.50f, h * 0.80f), 14f, StrokeCap.Round)
        drawArc(Color(0xFF64748B), 130f, 280f, false, Offset(w * 0.36f, h * 0.14f), Size(w * 0.28f, h * 0.28f), style = Stroke(12f, cap = StrokeCap.Round))
    }
}

private fun DrawScope.drawSaw() {
    val w = size.width; val h = size.height
    rotate(-20f) {
        val blade = Path().apply { moveTo(w * 0.34f, h * 0.36f); lineTo(w * 0.86f, h * 0.44f); lineTo(w * 0.86f, h * 0.58f); lineTo(w * 0.34f, h * 0.62f); close() }
        drawPath(blade, Color(0xFFCBD5E1))
        drawRoundRect(Color(0xFFF59F00), Offset(w * 0.14f, h * 0.34f), Size(w * 0.22f, h * 0.32f), CornerRadius(12f, 12f))
    }
}

private fun DrawScope.drawDrill() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFFF59F00), Offset(w * 0.22f, h * 0.28f), Size(w * 0.46f, h * 0.22f), CornerRadius(10f, 10f))
    drawRoundRect(Color(0xFF1E293B), Offset(w * 0.32f, h * 0.48f), Size(w * 0.16f, h * 0.32f), CornerRadius(8f, 8f))
    drawLine(Color(0xFF94A3B8), Offset(w * 0.68f, h * 0.39f), Offset(w * 0.88f, h * 0.39f), 8f, StrokeCap.Round)
}

private fun DrawScope.drawPliers() {
    val w = size.width; val h = size.height
    drawLine(Color(0xFFE03131), Offset(w * 0.46f, h * 0.50f), Offset(w * 0.30f, h * 0.84f), 11f, StrokeCap.Round)
    drawLine(Color(0xFFE03131), Offset(w * 0.54f, h * 0.50f), Offset(w * 0.70f, h * 0.84f), 11f, StrokeCap.Round)
    drawLine(Color(0xFF64748B), Offset(w * 0.50f, h * 0.48f), Offset(w * 0.38f, h * 0.18f), 10f, StrokeCap.Round)
    drawLine(Color(0xFF64748B), Offset(w * 0.50f, h * 0.48f), Offset(w * 0.62f, h * 0.18f), 10f, StrokeCap.Round)
    drawCircle(Color(0xFF1E293B), 7f, Offset(w * 0.50f, h * 0.48f))
}

private fun DrawScope.drawNailOrScrew(threaded: Boolean) {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF64748B), Offset(w * 0.34f, h * 0.18f), Size(w * 0.32f, h * 0.10f), CornerRadius(6f, 6f))
    drawLine(Color(0xFF94A3B8), Offset(w * 0.50f, h * 0.28f), Offset(w * 0.50f, h * 0.84f), 12f, StrokeCap.Round)
    if (threaded) {
        for (i in 0..4) drawLine(Color(0xFF475569), Offset(w * 0.42f, h * (0.38f + i * 0.09f)), Offset(w * 0.58f, h * (0.42f + i * 0.09f)), 4f)
    }
}

private fun DrawScope.drawBolt() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF475569), Offset(w * 0.30f, h * 0.18f), Size(w * 0.40f, h * 0.18f), CornerRadius(8f, 8f))
    drawRoundRect(Color(0xFF94A3B8), Offset(w * 0.41f, h * 0.36f), Size(w * 0.18f, h * 0.48f), CornerRadius(6f, 6f))
}

private fun DrawScope.drawTapeMeasure() {
    val w = size.width; val h = size.height
    drawCircle(Color(0xFFFACC15), w * 0.26f, Offset(w * 0.42f, h * 0.52f))
    drawCircle(Color(0xFF1E293B), w * 0.10f, Offset(w * 0.42f, h * 0.52f))
    drawRoundRect(Color(0xFFFDE047), Offset(w * 0.46f, h * 0.68f), Size(w * 0.40f, h * 0.10f), CornerRadius(4f, 4f))
}

private fun DrawScope.drawLadder() {
    val w = size.width; val h = size.height
    drawLine(Color(0xFFA97142), Offset(w * 0.32f, h * 0.14f), Offset(w * 0.32f, h * 0.86f), 10f, StrokeCap.Round)
    drawLine(Color(0xFFA97142), Offset(w * 0.68f, h * 0.14f), Offset(w * 0.68f, h * 0.86f), 10f, StrokeCap.Round)
    for (i in 0..3) drawLine(Color(0xFFD9A066), Offset(w * 0.32f, h * (0.26f + i * 0.16f)), Offset(w * 0.68f, h * (0.26f + i * 0.16f)), 8f)
}

private fun DrawScope.drawPaintbrush() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFFA97142), Offset(w * 0.44f, h * 0.52f), Size(w * 0.12f, h * 0.34f), CornerRadius(10f, 10f))
    drawRect(Color(0xFF94A3B8), Offset(w * 0.34f, h * 0.42f), Size(w * 0.32f, h * 0.12f))
    drawRoundRect(Color(0xFF339AF0), Offset(w * 0.32f, h * 0.18f), Size(w * 0.36f, h * 0.26f), CornerRadius(8f, 8f))
}

private fun DrawScope.drawPaintRoller() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF40C057), Offset(w * 0.22f, h * 0.20f), Size(w * 0.56f, h * 0.20f), CornerRadius(14f, 14f))
    drawLine(Color(0xFF64748B), Offset(w * 0.78f, h * 0.30f), Offset(w * 0.50f, h * 0.54f), 7f)
    drawRoundRect(Color(0xFFE03131), Offset(w * 0.44f, h * 0.54f), Size(w * 0.12f, h * 0.30f), CornerRadius(10f, 10f))
}

private fun DrawScope.drawGlueBottle() {
    val w = size.width; val h = size.height
    val tip = Path().apply { moveTo(w * 0.44f, h * 0.34f); lineTo(w * 0.50f, h * 0.14f); lineTo(w * 0.56f, h * 0.34f); close() }
    drawPath(tip, Color(0xFFF59F00))
    drawRoundRect(Color.White, Offset(w * 0.30f, h * 0.34f), Size(w * 0.40f, h * 0.52f), CornerRadius(14f, 14f))
    drawRoundRect(Color(0xFF339AF0), Offset(w * 0.34f, h * 0.48f), Size(w * 0.32f, h * 0.22f), CornerRadius(6f, 6f))
}

private fun DrawScope.drawSpiritLevel() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFFFACC15), Offset(w * 0.12f, h * 0.40f), Size(w * 0.76f, h * 0.22f), CornerRadius(10f, 10f))
    drawRoundRect(Color(0xFF8CE99A), Offset(w * 0.40f, h * 0.44f), Size(w * 0.20f, h * 0.14f), CornerRadius(8f, 8f))
    drawCircle(Color.White, 6f, Offset(w * 0.50f, h * 0.51f))
}

private fun DrawScope.drawToolbox() {
    val w = size.width; val h = size.height
    drawArc(Color(0xFF334155), 180f, 180f, false, Offset(w * 0.36f, h * 0.24f), Size(w * 0.28f, h * 0.22f), style = Stroke(8f))
    drawRoundRect(Color(0xFFE03131), Offset(w * 0.16f, h * 0.36f), Size(w * 0.68f, h * 0.46f), CornerRadius(14f, 14f))
    drawRect(Color(0xFFA61E24), Offset(w * 0.16f, h * 0.50f), Size(w * 0.68f, h * 0.06f))
    drawRoundRect(Color(0xFFFFD43B), Offset(w * 0.44f, h * 0.46f), Size(w * 0.12f, h * 0.14f), CornerRadius(4f, 4f))
}

private fun DrawScope.drawFlashlight() {
    val w = size.width; val h = size.height
    val beam = Path().apply { moveTo(w * 0.66f, h * 0.40f); lineTo(w * 0.92f, h * 0.22f); lineTo(w * 0.92f, h * 0.78f); lineTo(w * 0.66f, h * 0.60f); close() }
    drawPath(beam, Color(0x55FDE047))
    drawRoundRect(Color(0xFF334155), Offset(w * 0.14f, h * 0.40f), Size(w * 0.44f, h * 0.20f), CornerRadius(10f, 10f))
    drawRoundRect(Color(0xFFF59F00), Offset(w * 0.54f, h * 0.34f), Size(w * 0.14f, h * 0.32f), CornerRadius(8f, 8f))
}

/* ==================== CLOTHES & ACCESSORIES 1 ==================== */
private fun DrawScope.drawShirt(collar: Boolean, color: Color, longSleeve: Boolean = false, hood: Boolean = false) {
    val w = size.width; val h = size.height
    if (hood) drawArc(color, 180f, 180f, true, Offset(w * 0.34f, h * 0.12f), Size(w * 0.32f, h * 0.26f))
    val p = Path().apply {
        moveTo(w * 0.32f, h * 0.22f); lineTo(w * 0.68f, h * 0.22f)
        lineTo(w * 0.88f, h * (if (longSleeve) 0.64f else 0.44f))
        lineTo(w * 0.74f, h * (if (longSleeve) 0.68f else 0.52f))
        lineTo(w * 0.68f, h * 0.44f); lineTo(w * 0.68f, h * 0.84f)
        lineTo(w * 0.32f, h * 0.84f); lineTo(w * 0.32f, h * 0.44f)
        lineTo(w * 0.26f, h * (if (longSleeve) 0.68f else 0.52f))
        lineTo(w * 0.12f, h * (if (longSleeve) 0.64f else 0.44f)); close()
    }
    drawPath(p, color)
    drawCircle(Color.White, w * 0.08f, Offset(w * 0.50f, h * 0.23f))
    if (collar) {
        drawLine(Color.White, Offset(w * 0.50f, h * 0.32f), Offset(w * 0.50f, h * 0.82f), 4f)
    }
}

private fun DrawScope.drawJacket(color: Color, longCoat: Boolean) {
    val w = size.width; val h = size.height
    val bot = if (longCoat) 0.88f else 0.76f
    drawRoundRect(color, Offset(w * 0.22f, h * 0.20f), Size(w * 0.56f, h * (bot - 0.20f)), CornerRadius(18f, 18f))
    drawLine(Color(0xFF1E293B), Offset(w * 0.50f, h * 0.24f), Offset(w * 0.50f, h * bot), 5f)
}

private fun DrawScope.drawPants(color: Color, shortLen: Boolean, stitches: Boolean = false) {
    val w = size.width; val h = size.height
    val bot = if (shortLen) 0.62f else 0.86f
    val p = Path().apply {
        moveTo(w * 0.26f, h * 0.20f); lineTo(w * 0.74f, h * 0.20f)
        lineTo(w * 0.76f, h * bot); lineTo(w * 0.54f, h * bot)
        lineTo(w * 0.50f, h * 0.46f); lineTo(w * 0.46f, h * bot)
        lineTo(w * 0.24f, h * bot); close()
    }
    drawPath(p, color)
    if (stitches) drawLine(Color(0xFFFACC15), Offset(w * 0.28f, h * 0.26f), Offset(w * 0.72f, h * 0.26f), 4f)
}

private fun DrawScope.drawDress() {
    val w = size.width; val h = size.height
    val p = Path().apply {
        moveTo(w * 0.36f, h * 0.18f); lineTo(w * 0.64f, h * 0.18f)
        lineTo(w * 0.60f, h * 0.44f); lineTo(w * 0.80f, h * 0.86f)
        lineTo(w * 0.20f, h * 0.86f); lineTo(w * 0.40f, h * 0.44f); close()
    }
    drawPath(p, Color(0xFFF06595))
    drawLine(Color(0xFFA61E4D), Offset(w * 0.39f, h * 0.44f), Offset(w * 0.61f, h * 0.44f), 6f)
}

private fun DrawScope.drawSkirt() {
    val w = size.width; val h = size.height
    val p = Path().apply {
        moveTo(w * 0.32f, h * 0.28f); lineTo(w * 0.68f, h * 0.28f)
        lineTo(w * 0.82f, h * 0.82f); lineTo(w * 0.18f, h * 0.82f); close()
    }
    drawPath(p, Color(0xFF9C36B5))
}

private fun DrawScope.drawSocks() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFFFF6B6B), Offset(w * 0.40f, h * 0.18f), Size(w * 0.24f, h * 0.50f), CornerRadius(14f, 14f))
    drawRoundRect(Color(0xFFFF6B6B), Offset(w * 0.26f, h * 0.56f), Size(w * 0.38f, h * 0.22f), CornerRadius(20f, 20f))
    drawRect(Color.White, Offset(w * 0.40f, h * 0.26f), Size(w * 0.24f, h * 0.06f))
}

private fun DrawScope.drawShoe(color: Color, highBoot: Boolean, sneaker: Boolean) {
    val w = size.width; val h = size.height
    if (highBoot) drawRoundRect(color, Offset(w * 0.24f, h * 0.22f), Size(w * 0.28f, h * 0.44f), CornerRadius(10f, 10f))
    drawRoundRect(color, Offset(w * 0.22f, h * 0.52f), Size(w * 0.60f, h * 0.24f), CornerRadius(18f, 18f))
    drawRoundRect(if (sneaker) Color.White else Color(0xFF1E293B), Offset(w * 0.20f, h * 0.72f), Size(w * 0.64f, h * 0.10f), CornerRadius(8f, 8f))
}

private fun DrawScope.drawHat() {
    val w = size.width; val h = size.height
    drawOval(Color(0xFFD97706), Offset(w * 0.10f, h * 0.56f), Size(w * 0.80f, h * 0.20f))
    drawArc(Color(0xFFF59F00), 180f, 180f, true, Offset(w * 0.26f, h * 0.26f), Size(w * 0.48f, h * 0.56f))
    drawRect(Color(0xFFE03131), Offset(w * 0.26f, h * 0.50f), Size(w * 0.48f, h * 0.07f))
}

private fun DrawScope.drawCap() {
    val w = size.width; val h = size.height
    drawArc(Color(0xFF228BE6), 180f, 180f, true, Offset(w * 0.20f, h * 0.30f), Size(w * 0.56f, h * 0.56f))
    drawRoundRect(Color(0xFF1971C2), Offset(w * 0.48f, h * 0.54f), Size(w * 0.40f, h * 0.11f), CornerRadius(12f, 12f))
}

private fun DrawScope.drawScarf() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFFE03131), Offset(w * 0.20f, h * 0.30f), Size(w * 0.60f, h * 0.18f), CornerRadius(16f, 16f))
    drawRoundRect(Color(0xFFC92A2A), Offset(w * 0.54f, h * 0.38f), Size(w * 0.20f, h * 0.44f), CornerRadius(10f, 10f))
    drawRect(Color(0xFFFFD43B), Offset(w * 0.54f, h * 0.64f), Size(w * 0.20f, h * 0.06f))
}

private fun DrawScope.drawGloves() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF339AF0), Offset(w * 0.30f, h * 0.30f), Size(w * 0.38f, h * 0.48f), CornerRadius(24f, 24f))
    drawRoundRect(Color(0xFF339AF0), Offset(w * 0.60f, h * 0.44f), Size(w * 0.20f, h * 0.16f), CornerRadius(14f, 14f))
    drawRoundRect(Color(0xFF1971C2), Offset(w * 0.28f, h * 0.72f), Size(w * 0.42f, h * 0.12f), CornerRadius(8f, 8f))
}

private fun DrawScope.drawBelt() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF6B4226), Offset(w * 0.10f, h * 0.42f), Size(w * 0.80f, h * 0.18f), CornerRadius(10f, 10f))
    drawRoundRect(Color(0xFFFACC15), Offset(w * 0.38f, h * 0.38f), Size(w * 0.24f, h * 0.26f), CornerRadius(8f, 8f), style = Stroke(8f))
}

private fun DrawScope.drawHandbag() {
    val w = size.width; val h = size.height
    drawArc(Color(0xFF9C36B5), 180f, 180f, false, Offset(w * 0.34f, h * 0.18f), Size(w * 0.32f, h * 0.32f), style = Stroke(9f))
    drawRoundRect(Color(0xFFBE4BDB), Offset(w * 0.18f, h * 0.36f), Size(w * 0.64f, h * 0.46f), CornerRadius(18f, 18f))
    drawCircle(Color(0xFFFFD43B), w * 0.05f, Offset(w * 0.50f, h * 0.54f))
}

private fun DrawScope.drawWatch() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF475569), Offset(w * 0.38f, h * 0.12f), Size(w * 0.24f, h * 0.76f), CornerRadius(10f, 10f))
    drawCircle(Color(0xFF1E293B), w * 0.22f, Offset(w * 0.50f, h * 0.50f))
    drawCircle(Color.White, w * 0.17f, Offset(w * 0.50f, h * 0.50f))
    drawLine(Color(0xFF1E293B), Offset(w * 0.50f, h * 0.50f), Offset(w * 0.50f, h * 0.39f), 5f, StrokeCap.Round)
    drawLine(Color(0xFFE03131), Offset(w * 0.50f, h * 0.50f), Offset(w * 0.60f, h * 0.50f), 4f, StrokeCap.Round)
}

/* ==================== FABRICS & PATTERNS 2 ==================== */
private fun DrawScope.drawFabricSwatch(kind: String) {
    val w = size.width; val h = size.height
    val tl = Offset(w * 0.16f, h * 0.16f); val sz = Size(w * 0.68f, h * 0.68f)
    when (kind) {
        "striped" -> {
            drawRoundRect(Color.White, tl, sz, CornerRadius(18f, 18f))
            for (i in 0..3) drawRect(Color(0xFF228BE6), Offset(w * 0.16f, h * (0.22f + i * 0.16f)), Size(w * 0.68f, h * 0.08f))
        }
        "polka_dot" -> {
            drawRoundRect(Color(0xFFF06595), tl, sz, CornerRadius(18f, 18f))
            for (r in 0..2) for (c in 0..2) drawCircle(Color.White, w * 0.055f, Offset(w * (0.28f + c * 0.22f), h * (0.28f + r * 0.22f)))
        }
        "plaid" -> {
            drawRoundRect(Color(0xFFE03131), tl, sz, CornerRadius(18f, 18f))
            for (i in 0..2) {
                drawRect(Color(0x881E293B), Offset(w * (0.26f + i * 0.22f), h * 0.16f), Size(w * 0.08f, h * 0.68f))
                drawRect(Color(0x881E293B), Offset(w * 0.16f, h * (0.26f + i * 0.22f)), Size(w * 0.68f, h * 0.08f))
            }
        }
        "checkered" -> {
            val cell = (w * 0.68f) / 4f
            for (r in 0..3) for (c in 0..3) {
                drawRect(if ((r + c) % 2 == 0) Color(0xFF1E293B) else Color.White, Offset(w * 0.16f + c * cell, h * 0.16f + r * cell), Size(cell, cell))
            }
        }
        "floral" -> {
            drawRoundRect(Color(0xFFD0EBFF), tl, sz, CornerRadius(18f, 18f))
            listOf(0.36f to 0.36f, 0.64f to 0.42f, 0.42f to 0.66f).forEach { (xf, yf) ->
                drawCircle(Color(0xFFF06595), w * 0.10f, Offset(w * xf, h * yf))
                drawCircle(Color(0xFFFFE066), w * 0.04f, Offset(w * xf, h * yf))
            }
        }
        "denim" -> {
            drawRoundRect(Color(0xFF1C7ED6), tl, sz, CornerRadius(18f, 18f))
            drawRoundRect(Color(0xFFFACC15), Offset(w * 0.22f, h * 0.22f), Size(w * 0.56f, h * 0.56f), CornerRadius(12f, 12f), style = Stroke(4f))
        }
        "leather" -> {
            drawRoundRect(Brush.linearGradient(listOf(Color(0xFF8D5524), Color(0xFF4A2511))), tl, sz, CornerRadius(18f, 18f))
            drawOval(Color(0x33FFFFFF), Offset(w * 0.24f, h * 0.24f), Size(w * 0.28f, h * 0.14f))
        }
        "wool" -> {
            drawCircle(Color(0xFFB197FC), w * 0.30f, Offset(w * 0.50f, h * 0.50f))
            for (i in 0..3) drawArc(Color(0xFF5F3DC4), 20f + i * 35f, 140f, false, Offset(w * 0.24f, h * 0.24f), Size(w * 0.52f, h * 0.52f), style = Stroke(5f))
        }
        "cotton" -> {
            listOf(0.36f to 0.48f, 0.64f to 0.48f, 0.50f to 0.34f, 0.50f to 0.56f).forEach { (xf, yf) ->
                drawCircle(Color(0xFFF8F9FA), w * 0.17f, Offset(w * xf, h * yf))
            }
            drawLine(Color(0xFF6B4226), Offset(w * 0.50f, h * 0.68f), Offset(w * 0.50f, h * 0.86f), 8f, StrokeCap.Round)
        }
        else -> {
            drawRoundRect(Brush.linearGradient(listOf(Color(0xFFFDE047), Color(0xFFF472B6), Color(0xFF9333EA))), tl, sz, CornerRadius(24f, 24f))
            drawLine(Color(0x77FFFFFF), Offset(w * 0.24f, h * 0.34f), Offset(w * 0.76f, h * 0.66f), 12f, StrokeCap.Round)
        }
    }
}

/* ==================== BODY PARTS & ORGANS ==================== */
private fun DrawScope.drawEye() {
    val w = size.width; val h = size.height
    val eye = Path().apply {
        moveTo(w * 0.12f, h * 0.50f)
        quadraticTo(w * 0.50f, h * 0.20f, w * 0.88f, h * 0.50f)
        quadraticTo(w * 0.50f, h * 0.80f, w * 0.12f, h * 0.50f); close()
    }
    drawPath(eye, Color.White)
    drawPath(eye, Color(0xFF334155), style = Stroke(5f))
    drawCircle(Color(0xFF228BE6), w * 0.15f, Offset(w * 0.50f, h * 0.50f))
    drawCircle(Color(0xFF0F172A), w * 0.08f, Offset(w * 0.50f, h * 0.50f))
    drawCircle(Color.White, w * 0.032f, Offset(w * 0.45f, h * 0.45f))
}

private fun DrawScope.drawEar() {
    val w = size.width; val h = size.height
    drawArc(Color(0xFFFFD8A8), -110f, 240f, true, Offset(w * 0.24f, h * 0.18f), Size(w * 0.52f, h * 0.64f))
    drawArc(Color(0xFFD9A066), -80f, 190f, false, Offset(w * 0.34f, h * 0.30f), Size(w * 0.32f, h * 0.40f), style = Stroke(7f, cap = StrokeCap.Round))
}

private fun DrawScope.drawNose() {
    val w = size.width; val h = size.height
    val n = Path().apply { moveTo(w * 0.46f, h * 0.20f); lineTo(w * 0.36f, h * 0.66f); quadraticTo(w * 0.50f, h * 0.80f, w * 0.66f, h * 0.66f); lineTo(w * 0.56f, h * 0.20f); close() }
    drawPath(n, Color(0xFFFFD8A8))
    drawArc(Color(0xFFB4692D), 20f, 140f, false, Offset(w * 0.36f, h * 0.56f), Size(w * 0.28f, h * 0.18f), style = Stroke(6f, cap = StrokeCap.Round))
}

private fun DrawScope.drawMouth() {
    val w = size.width; val h = size.height
    val lips = Path().apply {
        moveTo(w * 0.16f, h * 0.52f)
        quadraticTo(w * 0.36f, h * 0.32f, w * 0.50f, h * 0.42f)
        quadraticTo(w * 0.64f, h * 0.32f, w * 0.84f, h * 0.52f)
        quadraticTo(w * 0.50f, h * 0.78f, w * 0.16f, h * 0.52f); close()
    }
    drawPath(lips, Color(0xFFF06595))
    drawLine(Color.White, Offset(w * 0.26f, h * 0.52f), Offset(w * 0.74f, h * 0.52f), 8f, StrokeCap.Round)
}

private fun DrawScope.drawTooth() {
    val w = size.width; val h = size.height
    val t = Path().apply {
        moveTo(w * 0.30f, h * 0.22f); quadraticTo(w * 0.50f, h * 0.30f, w * 0.70f, h * 0.22f)
        cubicTo(w * 0.80f, h * 0.42f, w * 0.72f, h * 0.78f, w * 0.62f, h * 0.84f)
        lineTo(w * 0.50f, h * 0.64f); lineTo(w * 0.38f, h * 0.84f)
        cubicTo(w * 0.28f, h * 0.78f, w * 0.20f, h * 0.42f, w * 0.30f, h * 0.22f); close()
    }
    drawPath(t, Color.White)
    drawPath(t, Color(0xFFCBD5E1), style = Stroke(4f))
}

private fun DrawScope.drawHand() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFFFFD8A8), Offset(w * 0.28f, h * 0.44f), Size(w * 0.42f, h * 0.38f), CornerRadius(18f, 18f))
    for (i in 0..3) drawRoundRect(Color(0xFFFFD8A8), Offset(w * (0.29f + i * 0.105f), h * (0.18f + (i % 2) * 0.04f)), Size(w * 0.085f, h * 0.32f), CornerRadius(12f, 12f))
    drawRoundRect(Color(0xFFFFD8A8), Offset(w * 0.64f, h * 0.48f), Size(w * 0.18f, h * 0.12f), CornerRadius(12f, 12f))
}

private fun DrawScope.drawFoot() {
    val w = size.width; val h = size.height
    drawOval(Color(0xFFFFD8A8), Offset(w * 0.32f, h * 0.30f), Size(w * 0.36f, h * 0.54f))
    for (i in 0..4) drawCircle(Color(0xFFFFD8A8), w * (0.055f - i * 0.006f), Offset(w * (0.34f + i * 0.08f), h * (0.24f + i * 0.015f)))
}

private fun DrawScope.drawHeartOrgan() {
    val w = size.width; val h = size.height
    drawMiniHeart(Offset(w * 0.50f, h * 0.52f), w * 0.34f, Color(0xFFE03131))
    drawCircle(Color(0x55FFFFFF), w * 0.07f, Offset(w * 0.36f, h * 0.40f))
}

private fun DrawScope.drawBrain() {
    val w = size.width; val h = size.height
    drawOval(Color(0xFFFAA2C1), Offset(w * 0.16f, h * 0.24f), Size(w * 0.36f, h * 0.52f))
    drawOval(Color(0xFFF783AC), Offset(w * 0.48f, h * 0.24f), Size(w * 0.36f, h * 0.52f))
    drawLine(Color(0xFFD6336C), Offset(w * 0.50f, h * 0.26f), Offset(w * 0.50f, h * 0.74f), 4f)
    drawArc(Color(0xFFD6336C), 0f, 180f, false, Offset(w * 0.24f, h * 0.38f), Size(w * 0.18f, h * 0.14f), style = Stroke(4f))
    drawArc(Color(0xFFD6336C), 180f, 180f, false, Offset(w * 0.56f, h * 0.44f), Size(w * 0.18f, h * 0.14f), style = Stroke(4f))
}

private fun DrawScope.drawLungs() {
    val w = size.width; val h = size.height
    drawLine(Color(0xFF94A3B8), Offset(w * 0.50f, h * 0.16f), Offset(w * 0.50f, h * 0.44f), 10f, StrokeCap.Round)
    drawOval(Color(0xFFFF8787), Offset(w * 0.16f, h * 0.30f), Size(w * 0.30f, h * 0.52f))
    drawOval(Color(0xFFFF8787), Offset(w * 0.54f, h * 0.30f), Size(w * 0.30f, h * 0.52f))
}

private fun DrawScope.drawStomach() {
    val w = size.width; val h = size.height
    drawArc(Color(0xFFFFA94D), -40f, 250f, false, Offset(w * 0.22f, h * 0.24f), Size(w * 0.56f, h * 0.54f), style = Stroke(w * 0.20f, cap = StrokeCap.Round))
}

private fun DrawScope.drawBone() {
    val w = size.width; val h = size.height
    rotate(-35f) {
        drawRoundRect(Color(0xFFF8F9FA), Offset(w * 0.24f, h * 0.44f), Size(w * 0.52f, h * 0.14f), CornerRadius(8f, 8f))
        listOf(0.22f to 0.44f, 0.22f to 0.58f, 0.78f to 0.44f, 0.78f to 0.58f).forEach { (xf, yf) ->
            drawCircle(Color(0xFFF1F5F9), w * 0.085f, Offset(w * xf, h * yf))
        }
    }
}

private fun DrawScope.drawMuscle() {
    val w = size.width; val h = size.height
    drawArc(Color(0xFFFFA94D), 180f, 180f, true, Offset(w * 0.26f, h * 0.38f), Size(w * 0.48f, h * 0.42f))
    drawRoundRect(Color(0xFFF59F00), Offset(w * 0.18f, h * 0.56f), Size(w * 0.62f, h * 0.20f), CornerRadius(18f, 18f))
    drawCircle(Color(0xFFF59F00), w * 0.11f, Offset(w * 0.76f, h * 0.38f))
}

private fun DrawScope.drawSpine() {
    val w = size.width; val h = size.height
    for (i in 0..5) drawRoundRect(Color(0xFFE2E8F0), Offset(w * 0.38f, h * (0.14f + i * 0.12f)), Size(w * 0.24f, h * 0.085f), CornerRadius(8f, 8f))
}

/* ==================== HYGIENE ==================== */
private fun DrawScope.drawToothbrush() {
    val w = size.width; val h = size.height
    rotate(-35f) {
        drawRoundRect(Color(0xFF339AF0), Offset(w * 0.14f, h * 0.48f), Size(w * 0.72f, h * 0.10f), CornerRadius(10f, 10f))
        drawRoundRect(Color.White, Offset(w * 0.62f, h * 0.34f), Size(w * 0.22f, h * 0.14f), CornerRadius(6f, 6f))
    }
}

private fun DrawScope.drawToothpaste() {
    val w = size.width; val h = size.height
    rotate(-20f) {
        val tube = Path().apply { moveTo(w * 0.16f, h * 0.36f); lineTo(w * 0.72f, h * 0.42f); lineTo(w * 0.72f, h * 0.60f); lineTo(w * 0.16f, h * 0.66f); close() }
        drawPath(tube, Color(0xFF38BDF8))
        drawRoundRect(Color.White, Offset(w * 0.72f, h * 0.45f), Size(w * 0.12f, h * 0.12f), CornerRadius(4f, 4f))
    }
}

private fun DrawScope.drawSoapBar() {
    val w = size.width; val h = size.height
    drawRoundRect(Brush.linearGradient(listOf(Color(0xFFFFC9C9), Color(0xFFF783AC))), Offset(w * 0.18f, h * 0.34f), Size(w * 0.64f, h * 0.38f), CornerRadius(26f, 26f))
    drawCircle(Color(0xAAFFFFFF), w * 0.08f, Offset(w * 0.74f, h * 0.28f))
    drawCircle(Color(0xAAFFFFFF), w * 0.05f, Offset(w * 0.24f, h * 0.28f))
}

private fun DrawScope.drawBottle(top: Color, bottom: Color, pump: Boolean = false, sunIcon: Boolean = false) {
    val w = size.width; val h = size.height
    if (pump) {
        drawLine(Color(0xFF475569), Offset(w * 0.50f, h * 0.28f), Offset(w * 0.50f, h * 0.16f), 8f)
        drawLine(Color(0xFF475569), Offset(w * 0.46f, h * 0.16f), Offset(w * 0.64f, h * 0.16f), 8f, StrokeCap.Round)
    } else {
        drawRoundRect(Color(0xFF475569), Offset(w * 0.40f, h * 0.16f), Size(w * 0.20f, h * 0.12f), CornerRadius(6f, 6f))
    }
    drawRoundRect(Brush.verticalGradient(listOf(top, bottom)), Offset(w * 0.28f, h * 0.28f), Size(w * 0.44f, h * 0.58f), CornerRadius(18f, 18f))
    if (sunIcon) drawCircle(Color(0xFFFEF08A), w * 0.11f, Offset(w * 0.50f, h * 0.56f))
}

private fun DrawScope.drawComb() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF7950F2), Offset(w * 0.14f, h * 0.34f), Size(w * 0.72f, h * 0.12f), CornerRadius(8f, 8f))
    for (i in 0..7) drawLine(Color(0xFF7950F2), Offset(w * (0.19f + i * 0.088f), h * 0.44f), Offset(w * (0.19f + i * 0.088f), h * 0.68f), 6f, StrokeCap.Round)
}

private fun DrawScope.drawHairbrush() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFFF06595), Offset(w * 0.44f, h * 0.56f), Size(w * 0.12f, h * 0.30f), CornerRadius(10f, 10f))
    drawOval(Color(0xFFF06595), Offset(w * 0.28f, h * 0.14f), Size(w * 0.44f, h * 0.46f))
    drawOval(Color(0xFF1E293B), Offset(w * 0.34f, h * 0.20f), Size(w * 0.32f, h * 0.34f))
}

private fun DrawScope.drawRazor() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF339AF0), Offset(w * 0.45f, h * 0.36f), Size(w * 0.10f, h * 0.50f), CornerRadius(8f, 8f))
    drawRoundRect(Color(0xFF475569), Offset(w * 0.28f, h * 0.20f), Size(w * 0.44f, h * 0.16f), CornerRadius(8f, 8f))
}

private fun DrawScope.drawTissueBox() {
    val w = size.width; val h = size.height
    val puff = Path().apply { moveTo(w * 0.42f, h * 0.44f); quadraticTo(w * 0.36f, h * 0.20f, w * 0.56f, h * 0.24f); lineTo(w * 0.58f, h * 0.44f); close() }
    drawPath(puff, Color.White)
    drawRoundRect(Color(0xFF38BDF8), Offset(w * 0.16f, h * 0.44f), Size(w * 0.68f, h * 0.38f), CornerRadius(14f, 14f))
}

private fun DrawScope.drawPerfume() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFFFACC15), Offset(w * 0.40f, h * 0.16f), Size(w * 0.20f, h * 0.16f), CornerRadius(6f, 6f))
    drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFF8BBD0), Color(0xFFEC4899))), Offset(w * 0.24f, h * 0.34f), Size(w * 0.52f, h * 0.50f), CornerRadius(18f, 18f))
}

private fun DrawScope.drawSponge() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFFFFE066), Offset(w * 0.16f, h * 0.30f), Size(w * 0.68f, h * 0.44f), CornerRadius(18f, 18f))
    listOf(0.30f to 0.44f, 0.52f to 0.40f, 0.68f to 0.54f, 0.38f to 0.60f).forEach { (xf, yf) ->
        drawCircle(Color(0xFFD97706).copy(alpha = 0.45f), w * 0.045f, Offset(w * xf, h * yf))
    }
}
