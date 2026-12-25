package com.minevra.wordbook.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minevra.wordbook.data.LearnProgressStore
import com.minevra.wordbook.data.SoundEffectsManager
import com.minevra.wordbook.data.TagItem
import com.minevra.wordbook.data.WordData
import com.minevra.wordbook.data.WordEntry
import com.minevra.wordbook.data.WordForms
import kotlin.math.roundToInt
import kotlin.random.Random

private enum class PractiseRoute {
    HUB,
    DYNAMIC_CARDS,
    FILLING_BLANKS,
    CORRECT_FORMS,
    LISTENING,
    SPELLING
}

@Composable
fun PractiseScreen(
    entries: List<WordEntry>,
    tags: List<TagItem>,
    knownIds: Set<String> = emptySet(),
    unknownIds: Set<String>,
    onSpeak: (String) -> Unit,
    onSpeakWithRate: (String, Float) -> Unit = { t, _ -> onSpeak(t) },
    onMarkKnown: (String) -> Unit = {},
    onMarkUnknown: (String) -> Unit = {},
    onShowToast: (String) -> Unit,
    onBack: () -> Unit
) {
    var route by remember { mutableStateOf(PractiseRoute.HUB) }

    BackHandler(enabled = route != PractiseRoute.HUB) {
        route = PractiseRoute.HUB
    }

    AnimatedContent(
        targetState = route,
        transitionSpec = {
            if (targetState != PractiseRoute.HUB) {
                (fadeIn(tween(200)) + slideInHorizontally(initialOffsetX = { it / 6 })) togetherWith
                    fadeOut(tween(140))
            } else {
                fadeIn(tween(180)) togetherWith
                    (fadeOut(tween(150)) + slideOutHorizontally(targetOffsetX = { it / 6 }))
            }
        },
        label = "practiseRoute"
    ) { current ->
        when (current) {
            PractiseRoute.HUB -> PractiseHubScreen(
                entries = entries,
                onOpenDynamicCards = { route = PractiseRoute.DYNAMIC_CARDS },
                onOpenFillingBlanks = { route = PractiseRoute.FILLING_BLANKS },
                onOpenCorrectForms = { route = PractiseRoute.CORRECT_FORMS },
                onOpenListening = { route = PractiseRoute.LISTENING },
                onOpenSpelling = { route = PractiseRoute.SPELLING },
                onBack = onBack
            )

            PractiseRoute.DYNAMIC_CARDS -> DynamicCardsScreen(
                entries = entries,
                tags = tags,
                knownIds = knownIds,
                unknownIds = unknownIds,
                onSpeak = onSpeak,
                onMarkKnown = onMarkKnown,
                onMarkUnknown = onMarkUnknown,
                onBack = { route = PractiseRoute.HUB }
            )

            PractiseRoute.FILLING_BLANKS -> FillingBlanksFlow(
                allEntries = entries,
                tags = tags,
                knownIds = knownIds,
                unknownIds = unknownIds,
                onSpeak = onSpeak,
                onMarkKnown = onMarkKnown,
                onMarkUnknown = onMarkUnknown,
                onBack = { route = PractiseRoute.HUB }
            )

            PractiseRoute.CORRECT_FORMS -> CorrectFormsFlow(
                allEntries = entries,
                tags = tags,
                knownIds = knownIds,
                unknownIds = unknownIds,
                onSpeak = onSpeak,
                onMarkKnown = onMarkKnown,
                onMarkUnknown = onMarkUnknown,
                onBack = { route = PractiseRoute.HUB }
            )

            PractiseRoute.LISTENING -> ListeningPracticeFlow(
                allEntries = entries,
                tags = tags,
                knownIds = knownIds,
                unknownIds = unknownIds,
                onSpeakWithRate = onSpeakWithRate,
                onMarkKnown = onMarkKnown,
                onMarkUnknown = onMarkUnknown,
                onBack = { route = PractiseRoute.HUB }
            )

            PractiseRoute.SPELLING -> SpellingPracticeFlow(
                allEntries = entries,
                tags = tags,
                knownIds = knownIds,
                unknownIds = unknownIds,
                onSpeak = onSpeak,
                onMarkKnown = onMarkKnown,
                onMarkUnknown = onMarkUnknown,
                onBack = { route = PractiseRoute.HUB }
            )
        }
    }
}

/* ===================== SHARED DYNAMIC FEEDBACK PANEL ===================== */

@Composable
internal fun AnswerFeedbackActionPanel(
    isCorrect: Boolean,
    headline: String,
    detail: String? = null,
    buttonText: String,
    onButtonClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val btnScale by animateFloatAsState(
        targetValue = if (pressed) 0.965f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 540f),
        label = "fbBtnScale"
    )

    val topColor = if (isCorrect) Color(0xFF58CC02) else Color(0xFFFF595E)
    val bottomColor = if (isCorrect) Color(0xFF46A302) else Color(0xFFD62828)
    val depthColor = if (isCorrect) Color(0xFF367D00) else Color(0xFFA4161A)
    val tintColor = if (isCorrect) Color(0xFF2E9E44) else Color(0xFFE05A47)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .background(tintColor.copy(alpha = 0.13f))
            .border(
                width = 1.dp,
                color = tintColor.copy(alpha = 0.30f),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            )
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                contentDescription = null,
                tint = tintColor,
                modifier = Modifier.size(24.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = headline,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = tintColor
                )
                if (!detail.isNullOrBlank()) {
                    Text(
                        text = detail,
                        fontSize = 13.sp,
                        color = tintColor.copy(alpha = 0.88f)
                    )
                }
            }
        }

        // 3D Duolingo-style vibrant Green/Red Action Button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .scale(btnScale)
                .clickable(interactionSource = interaction, indication = null) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onButtonClick()
                }
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(y = 4.dp)
                    .clip(CircleShape)
                    .background(depthColor)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = if (pressed) 3.dp else 0.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(topColor, bottomColor)))
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = buttonText,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun PractiseHubScreen(
    entries: List<WordEntry>,
    onOpenDynamicCards: () -> Unit,
    onOpenFillingBlanks: () -> Unit,
    onOpenCorrectForms: () -> Unit,
    onOpenListening: () -> Unit,
    onOpenSpelling: () -> Unit,
    onBack: () -> Unit
) {
    val c = LocalWordbookColors.current
    val haptic = LocalHapticFeedback.current

    val withExampleCount = remember(entries) { entries.count { it.example.isNotBlank() } }
    val multiFormCount = remember(entries) {
        entries.count { e ->
            val f = e.forms ?: return@count false
            listOf(f.noun, f.verb, f.adjective, f.adverb).count { it.isNotBlank() } >= 2
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 18.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SmallIconButton(
                icon = Icons.Rounded.ArrowBack,
                contentDescription = "Back",
                onClick = onBack
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Practise",
                    fontFamily = FontFamily.Serif,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Medium,
                    color = c.ink
                )
                Text(
                    text = "Choose an interactive drill",
                    fontSize = 12.5.sp,
                    color = c.inkMuted
                )
            }
        }

        HorizontalDivider(thickness = 1.dp, color = c.border)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            PractiseModeCard(
                title = "Dynamic Cards",
                subtitle = "Swipe cards right (known) or left (unknown) with tap-to-reveal details",
                badge = "${entries.size} READY",
                icon = Icons.Rounded.Style,
                topColor = Color(0xFF1CB0F6),
                bottomColor = Color(0xFF0096C7),
                depthColor = Color(0xFF0077B6),
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOpenDynamicCards()
                }
            )

            PractiseModeCard(
                title = "Filling Blanks",
                subtitle = "Complete real example sentences by picking the right word from 2 choices",
                badge = "$withExampleCount READY",
                icon = Icons.Rounded.EditNote,
                topColor = Color(0xFF00B4D8),
                bottomColor = Color(0xFF0077B6),
                depthColor = Color(0xFF023E8A),
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOpenFillingBlanks()
                }
            )

            PractiseModeCard(
                title = "Correct Forms",
                subtitle = "Drag & drop noun, verb, adjective, and adverb forms into their matching slots",
                badge = "$multiFormCount READY",
                icon = Icons.Rounded.DragIndicator,
                topColor = Color(0xFFFF758F),
                bottomColor = Color(0xFFE63946),
                depthColor = Color(0xFFB51724),
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOpenCorrectForms()
                }
            )

            PractiseModeCard(
                title = "Listening",
                subtitle = "Hear pronunciation offline and choose or spell the word (mixed mode)",
                badge = "${entries.size} READY",
                icon = Icons.Rounded.Headphones,
                topColor = Color(0xFF58CC02),
                bottomColor = Color(0xFF38B000),
                depthColor = Color(0xFF2B8A00),
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOpenListening()
                }
            )

            PractiseModeCard(
                title = "Spelling",
                subtitle = "See the meaning and type the word using the theme-matched QWERTY keyboard",
                badge = "${entries.count { it.primaryMeaning.isNotBlank() }} READY",
                icon = Icons.Rounded.Keyboard,
                topColor = Color(0xFFFFB703),
                bottomColor = Color(0xFFFB8500),
                depthColor = Color(0xFFD66A00),
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOpenSpelling()
                }
            )
        }
    }
}

@Composable
private fun PractiseModeCard(
    title: String,
    subtitle: String,
    badge: String,
    icon: ImageVector,
    topColor: Color,
    bottomColor: Color,
    depthColor: Color,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.965f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 520f),
        label = "pracCardScale"
    )
    val pressOffsetY by animateFloatAsState(
        targetValue = if (pressed) 4f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 620f),
        label = "pracCardPressY"
    )

    SnowCapSurface(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale),
        horizontalInset = 18.dp,
        maxSnowHeight = 11.dp,
        topOverlapOffset = (-5).dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(interactionSource = interaction, indication = null, onClick = onClick)
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(y = 5.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(depthColor)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = pressOffsetY.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(topColor, bottomColor)))
                    .padding(horizontal = 18.dp, vertical = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Color.White.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.16f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = badge,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Text(
                    text = title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = subtitle,
                    fontSize = 12.5.sp,
                    lineHeight = 17.5.sp,
                    color = Color.White.copy(alpha = 0.90f)
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.9f),
                modifier = Modifier.size(24.dp)
            )
        }
    }
    }
}

/* ===================== FILLING BLANKS ===================== */

private data class FillBlankQuestion(
    val entry: WordEntry,
    val sentenceBefore: String,
    val sentenceAfter: String,
    val correctAnswer: String,
    val options: List<String>,
    val fullSentence: String
)

private fun buildFillBlankQuestion(
    entry: WordEntry,
    allEntries: List<WordEntry>
): FillBlankQuestion? {
    val firstExampleLine = entry.example
        .replace("\r\n", "\n")
        .split('\n')
        .firstOrNull { it.isNotBlank() }
        ?.trim()
        ?: return null

    val candidates = LinkedHashSet<String>()
    val headword = entry.displayHeadword.trim()
    if (headword.isNotEmpty()) candidates.add(headword)
    entry.forms?.let { f ->
        WordForms.splitValues(f.noun).forEach { candidates.add(it) }
        WordForms.splitValues(f.verb).forEach { candidates.add(it) }
        WordForms.splitValues(f.adjective).forEach { candidates.add(it) }
        WordForms.splitValues(f.adverb).forEach { candidates.add(it) }
    }
    entry.irregular?.let { ir ->
        if (ir.v1.isNotBlank()) candidates.add(ir.v1.trim())
        ir.v2.split("/").map { it.trim() }.filter { it.isNotEmpty() }.forEach { candidates.add(it) }
        if (ir.v3.isNotBlank()) candidates.add(ir.v3.trim())
    }

    var matchResult: MatchResult? = null
    for (cand in candidates.sortedByDescending { it.length }) {
        val escaped = Regex.escape(cand)
        val regex = Regex("\\b${escaped}(?:s|es|ed|d|ing)?\\b", RegexOption.IGNORE_CASE)
        val found = regex.find(firstExampleLine)
        if (found != null) {
            matchResult = found
            break
        }
    }

    val matched = matchResult ?: return null
    val correctWord = matched.value
    val before = firstExampleLine.substring(0, matched.range.first)
    val after = firstExampleLine.substring(matched.range.last + 1)

    val otherForms = LinkedHashSet<String>()
    entry.forms?.let { f ->
        (WordForms.splitValues(f.noun) +
            WordForms.splitValues(f.verb) +
            WordForms.splitValues(f.adjective) +
            WordForms.splitValues(f.adverb))
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.equals(correctWord, ignoreCase = true) }
            .forEach { otherForms.add(it) }
    }
    entry.irregular?.let { ir ->
        listOf(ir.v1, ir.v2.substringBefore("/"), ir.v3)
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.equals(correctWord, ignoreCase = true) }
            .forEach { otherForms.add(it) }
    }

    val randomPool = allEntries
        .map { it.displayHeadword.trim() }
        .filter { it.isNotEmpty() && !it.equals(correctWord, ignoreCase = true) }
        .distinct()

    val useOtherForm = otherForms.isNotEmpty() && Random.nextBoolean()
    val distractor = if (useOtherForm) {
        otherForms.random()
    } else if (randomPool.isNotEmpty()) {
        randomPool.random()
    } else {
        WordData.CORE_WORDS.firstOrNull { !it.equals(correctWord, ignoreCase = true) } ?: "example"
    }

    val options = listOf(correctWord, distractor).shuffled()
    return FillBlankQuestion(
        entry = entry,
        sentenceBefore = before,
        sentenceAfter = after,
        correctAnswer = correctWord,
        options = options,
        fullSentence = firstExampleLine
    )
}

@Composable
private fun FillingBlanksFlow(
    allEntries: List<WordEntry>,
    tags: List<TagItem>,
    knownIds: Set<String> = emptySet(),
    unknownIds: Set<String>,
    onSpeak: (String) -> Unit,
    onMarkKnown: (String) -> Unit,
    onMarkUnknown: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val sessionSize = remember { LearnProgressStore.loadSessionSize(context) }
    val entriesWithExamples = remember(allEntries) {
        allEntries.filter { it.example.isNotBlank() }
    }

    var activeTitle by remember { mutableStateOf<String?>(null) }
    var activePool by remember { mutableStateOf<List<WordEntry>>(emptyList()) }
    var activeQuestions by remember { mutableStateOf<List<FillBlankQuestion>>(emptyList()) }
    var activeFromWrongIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var lastBatchIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var isUnknownOnly by remember { mutableStateOf(false) }

    if (activeTitle == null) {
        DeckPoolPickerScreen(
            title = "Filling Blanks",
            subtitle = "Only words with example sentences are shown",
            entries = entriesWithExamples,
            tags = tags,
            unknownIds = unknownIds,
            onSelectDeck = { title, selectedEntries ->
                val unknownOnly = title == "Unknown Words"
                val result = LearnProgressStore.buildBalancedDeck(
                    pool = selectedEntries,
                    knownIds = knownIds,
                    unknownIds = unknownIds,
                    maxCount = sessionSize,
                    isUnknownOnlyPool = unknownOnly
                )
                val built = result.entries.mapNotNull { buildFillBlankQuestion(it, allEntries) }
                activeTitle = title
                activePool = selectedEntries
                isUnknownOnly = unknownOnly
                activeQuestions = built
                activeFromWrongIds = result.fromWrongIds
                lastBatchIds = built.map { it.entry.id }.toSet()
            },
            onBack = onBack
        )
    } else {
        FillingBlanksSession(
            deckTitle = activeTitle.orEmpty(),
            questions = activeQuestions,
            fromWrongIds = activeFromWrongIds,
            onSpeak = onSpeak,
            onMarkKnown = onMarkKnown,
            onMarkUnknown = onMarkUnknown,
            onRestart = {
                val result = LearnProgressStore.buildBalancedDeck(
                    pool = activePool,
                    knownIds = knownIds,
                    unknownIds = unknownIds,
                    maxCount = sessionSize,
                    excludeIds = lastBatchIds,
                    isUnknownOnlyPool = isUnknownOnly
                )
                val built = result.entries.mapNotNull { buildFillBlankQuestion(it, allEntries) }
                activeQuestions = built
                activeFromWrongIds = result.fromWrongIds
                lastBatchIds = built.map { it.entry.id }.toSet()
            },
            onBackToPicker = {
                activeTitle = null
                activeQuestions = emptyList()
                activeFromWrongIds = emptySet()
                lastBatchIds = emptySet()
            }
        )
    }
}

@Composable
private fun FillingBlanksSession(
    deckTitle: String,
    questions: List<FillBlankQuestion>,
    fromWrongIds: Set<String>,
    onSpeak: (String) -> Unit,
    onMarkKnown: (String) -> Unit,
    onMarkUnknown: (String) -> Unit,
    onRestart: () -> Unit,
    onBackToPicker: () -> Unit
) {
    val c = LocalWordbookColors.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var currentIndex by remember(questions) { mutableIntStateOf(0) }
    var selectedOption by remember(questions, currentIndex) { mutableStateOf<String?>(null) }
    var correctCount by remember(questions) { mutableIntStateOf(0) }
    var comboCount by remember(questions) { mutableIntStateOf(0) }

    val cardScale = remember { Animatable(1f) }
    val shakeX = remember { Animatable(0f) }

    val currentQ = questions.getOrNull(currentIndex)
    val answered = selectedOption != null
    val isCorrect = currentQ != null && selectedOption == currentQ.correctAnswer

    // Dynamic reaction animations when user answers
    LaunchedEffect(selectedOption) {
        if (selectedOption != null) {
            if (isCorrect) {
                cardScale.snapTo(1f)
                cardScale.animateTo(1.035f, spring(dampingRatio = 0.55f, stiffness = 700f))
                cardScale.animateTo(1f, spring(dampingRatio = 0.70f, stiffness = 500f))
            } else {
                shakeX.snapTo(0f)
                for (delta in listOf(-18f, 18f, -12f, 12f, -6f, 0f)) {
                    shakeX.animateTo(delta, tween(42))
                }
            }
        }
    }

    val targetProgress = if (questions.isEmpty()) 0f else currentIndex.toFloat() / questions.size.toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 360f),
        label = "fbProgress"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 18.dp, top = 10.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SmallIconButton(
                    icon = Icons.Rounded.ArrowBack,
                    contentDescription = "Back",
                    onClick = onBackToPicker
                )
                Column {
                    Text(
                        text = deckTitle,
                        fontFamily = FontFamily.Serif,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Medium,
                        color = c.ink
                    )
                    Text(
                        text = "${currentIndex.coerceAtMost(questions.size)} / ${questions.size}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = c.inkMuted
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0xFF2E9E44).copy(alpha = 0.14f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "Score: $correctCount",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E9E44)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 4.dp)
                .height(6.dp)
                .clip(CircleShape)
                .background(c.bgSoft)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(Brush.horizontalGradient(listOf(Color(0xFF00B4D8), Color(0xFF58CC02))))
            )
        }

        if (questions.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(28.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "No matching example sentences",
                        fontFamily = FontFamily.Serif,
                        fontSize = 20.sp,
                        color = c.ink,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Make sure your example sentences include the word itself so a blank can be created.",
                        fontSize = 13.5.sp,
                        color = c.inkMuted,
                        textAlign = TextAlign.Center
                    )
                    SecondaryPillButton(text = "Back", onClick = onBackToPicker)
                }
            }
        } else if (currentQ == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(c.bgElevated)
                        .border(1.dp, c.border, RoundedCornerShape(24.dp))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF58CC02).copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF58CC02),
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Text(
                        text = "Practice Complete!",
                        fontFamily = FontFamily.Serif,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Medium,
                        color = c.ink
                    )
                    Text(
                        text = "You answered $correctCount out of ${questions.size} sentences correctly.",
                        fontSize = 14.sp,
                        color = c.inkSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    PrimaryPillButton(
                        text = "Practice Again",
                        onClick = onRestart,
                        modifier = Modifier.fillMaxWidth()
                    )
                    SecondaryPillButton(
                        text = "Choose Another Deck",
                        icon = Icons.Rounded.Refresh,
                        onClick = onBackToPicker,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else {
            AnimatedContent(
                targetState = currentIndex,
                transitionSpec = {
                    (fadeIn(tween(220)) + slideInHorizontally(
                        initialOffsetX = { it / 5 },
                        animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f)
                    ) + scaleIn(initialScale = 0.96f, animationSpec = tween(220))) togetherWith
                        (fadeOut(tween(140)) + slideOutHorizontally(targetOffsetX = { -it / 5 }))
                },
                modifier = Modifier.weight(1f),
                label = "fbQuestionAnim"
            ) { qIndex ->
                val q = questions.getOrNull(qIndex) ?: return@AnimatedContent
                val qAnswered = selectedOption != null
                val qCorrect = selectedOption == q.correctAnswer

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "COMPLETE THE SENTENCE",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            letterSpacing = 0.6.sp,
                            color = c.inkMuted
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FieryComboBadge(comboCount = comboCount)
                            if (q.entry.id in fromWrongIds) {
                                WrongWordReviewBadge()
                            }
                        }
                    }

                    val sentenceBorder by animateColorAsState(
                        targetValue = when {
                            !qAnswered -> c.border
                            qCorrect -> Color(0xFF2E9E44)
                            else -> Color(0xFFE05A47)
                        },
                        animationSpec = tween(180),
                        label = "sentenceBorder"
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset { IntOffset(shakeX.value.roundToInt(), 0) }
                            .graphicsLayer {
                                scaleX = cardScale.value
                                scaleY = cardScale.value
                            }
                            .ambientGlow(c.glowSubtle, cornerRadius = 22.dp, blurRadius = 16.dp, offsetY = 3.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(c.bgElevated)
                            .border(if (qAnswered) 2.dp else 1.dp, sentenceBorder, RoundedCornerShape(22.dp))
                            .padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        val blankDisplay = if (qAnswered) q.correctAnswer else "________"
                        val blankColor = when {
                            !qAnswered -> Color(0xFF0096C7)
                            qCorrect -> Color(0xFF2E9E44)
                            else -> Color(0xFFE05A47)
                        }
                        val annotated = buildAnnotatedString {
                            append(q.sentenceBefore)
                            withStyle(
                                SpanStyle(
                                    color = blankColor,
                                    fontWeight = FontWeight.Bold
                                )
                            ) {
                                append(blankDisplay)
                            }
                            append(q.sentenceAfter)
                        }
                        Text(
                            text = annotated,
                            fontFamily = FontFamily.Serif,
                            fontSize = 21.sp,
                            lineHeight = 31.sp,
                            color = c.ink
                        )

                        if (q.entry.primaryMeaning.isNotBlank()) {
                            HorizontalDivider(thickness = 1.dp, color = c.border)
                            Text(
                                text = "Hint: ${q.entry.primaryMeaning}",
                                fontSize = 13.sp,
                                color = c.inkMuted
                            )
                        }

                        if (qAnswered) {
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(c.bgSoft)
                                    .clickable { onSpeak(q.fullSentence) }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VolumeUp,
                                    contentDescription = "Listen",
                                    tint = c.inkSecondary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Listen sentence",
                                    fontSize = 12.sp,
                                    color = c.inkSecondary
                                )
                            }
                        }
                    }

                    // 2 Choice Options
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        q.options.forEach { option ->
                            val isPicked = selectedOption == option
                            val isRightOption = option == q.correctAnswer

                            val targetBg by animateColorAsState(
                                targetValue = when {
                                    !qAnswered -> c.bgElevated
                                    isRightOption -> Color(0xFF2E9E44).copy(alpha = 0.16f)
                                    isPicked -> Color(0xFFE05A47).copy(alpha = 0.16f)
                                    else -> c.bgSoft
                                },
                                animationSpec = tween(160),
                                label = "optBg"
                            )
                            val targetBorder by animateColorAsState(
                                targetValue = when {
                                    !qAnswered -> c.border
                                    isRightOption -> Color(0xFF2E9E44)
                                    isPicked -> Color(0xFFE05A47)
                                    else -> c.border
                                },
                                animationSpec = tween(160),
                                label = "optBorder"
                            )
                            val optScale by animateFloatAsState(
                                targetValue = if (qAnswered && isPicked) 1.02f else 1f,
                                animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
                                label = "optScale"
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .scale(optScale)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(targetBg)
                                    .border(if (qAnswered && (isRightOption || isPicked)) 2.dp else 1.dp, targetBorder, RoundedCornerShape(18.dp))
                                    .clickable(enabled = !qAnswered) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedOption = option
                                        if (option == q.correctAnswer) {
                                            SoundEffectsManager.playCorrect(context)
                                            correctCount++
                                            comboCount++
                                            onMarkKnown(q.entry.id)
                                        } else {
                                            SoundEffectsManager.playWrong(context)
                                            comboCount = 0
                                            onMarkUnknown(q.entry.id)
                                        }
                                    }
                                    .padding(horizontal = 20.dp, vertical = 18.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = option,
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = c.ink
                                )
                            }
                        }
                    }
                }
            }

            // Dynamic Green (correct) / Red (wrong) slide-up Next Button panel
            AnimatedVisibility(
                visible = answered,
                enter = fadeIn(tween(160)) + slideInVertically(
                    initialOffsetY = { it / 2 },
                    animationSpec = spring(dampingRatio = 0.80f, stiffness = 460f)
                ),
                exit = fadeOut(tween(100)) + slideOutVertically(targetOffsetY = { it / 2 })
            ) {
                AnswerFeedbackActionPanel(
                    isCorrect = isCorrect,
                    headline = if (isCorrect) "Correct!" else "Not quite",
                    detail = if (isCorrect) "Great sentence completion" else "Correct word: ${currentQ.correctAnswer}",
                    buttonText = if (currentIndex == questions.lastIndex) "Finish" else "Next Sentence",
                    onButtonClick = { currentIndex++ }
                )
            }
        }
    }
}
