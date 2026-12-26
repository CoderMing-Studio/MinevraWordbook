package com.minevra.wordbook.ui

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
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VolumeUp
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minevra.wordbook.data.LearnProgressStore
import com.minevra.wordbook.data.PracticeSkill
import com.minevra.wordbook.data.SkillProgressStore
import com.minevra.wordbook.data.SoundEffectsManager
import com.minevra.wordbook.data.TagItem
import com.minevra.wordbook.data.WordData
import com.minevra.wordbook.data.WordEntry
import com.minevra.wordbook.data.WordbookStorage
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import kotlin.random.Random

private fun normalizeSpelling(text: String): String =
    text.trim().lowercase().replace(Regex("[\\s-]+"), "")

private enum class SpellingOutcome { NONE, CORRECT, ALMOST, WRONG }

private fun evaluateSpellingAnswer(typed: String, expected: String): Pair<SpellingOutcome, Boolean> {
    val exp = expected.trim()
    val inp = typed.trim()
    if (inp.equals(exp, ignoreCase = true)) return SpellingOutcome.CORRECT to false
    val normInp = normalizeSpelling(inp)
    val normExp = normalizeSpelling(exp)
    if (normInp == normExp) return SpellingOutcome.CORRECT to true
    val dist = levenshteinDistance(normInp, normExp)
    if (normExp.length >= 3 && dist in 1..2) return SpellingOutcome.ALMOST to false
    return SpellingOutcome.WRONG to false
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LetterBoxInput(
    expected: String,
    slotChars: Map<Int, Char>,
    hintedIndices: Set<Int>,
    outcome: SpellingOutcome
) {
    val c = LocalWordbookColors.current
    val shakeX = remember(expected) { Animatable(0f) }

    LaunchedEffect(outcome) {
        if (outcome == SpellingOutcome.WRONG || outcome == SpellingOutcome.ALMOST) {
            val offsets = listOf(14f, -14f, 10f, -10f, 5f, -5f, 0f)
            for (o in offsets) {
                shakeX.animateTo(o, animationSpec = tween(42))
            }
        } else {
            shakeX.snapTo(0f)
        }
    }

    val editableIndices = remember(expected) {
        expected.indices.filter { expected[it] != ' ' && expected[it] != '-' }
    }
    val nextEmptyIndex = editableIndices.firstOrNull { slotChars[it] == null && it !in hintedIndices }

    // Split expected into word tokens preserving original character indices
    val wordTokens = remember(expected) {
        val tokens = mutableListOf<List<Pair<Int, Char>>>()
        var current = mutableListOf<Pair<Int, Char>>()
        expected.forEachIndexed { idx, ch ->
            if (ch == ' ') {
                if (current.isNotEmpty()) {
                    tokens.add(current)
                    current = mutableListOf()
                }
            } else {
                current.add(idx to ch)
            }
        }
        if (current.isNotEmpty()) tokens.add(current)
        tokens
    }

    val maxTokenLen = remember(wordTokens) { wordTokens.maxOfOrNull { it.size } ?: 1 }
    val boxWidth = when {
        maxTokenLen <= 7 -> 38.dp
        maxTokenLen <= 10 -> 32.dp
        maxTokenLen <= 13 -> 26.dp
        else -> 22.dp
    }
    val boxHeight = if (maxTokenLen <= 10) 46.dp else 40.dp
    val fontSize = when {
        maxTokenLen <= 7 -> 20.sp
        maxTokenLen <= 10 -> 18.sp
        else -> 15.sp
    }

    var letterOrder = 0
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .offset { IntOffset(shakeX.value.roundToInt(), 0) },
        horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        wordTokens.forEach { token ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                token.forEach { (origIdx, expChar) ->
                    if (expChar == '-') {
                        Box(
                            modifier = Modifier
                                .width((boxWidth.value * 0.72f).dp)
                                .height(boxHeight)
                                .clip(RoundedCornerShape(9.dp))
                                .background(c.bgSoft)
                                .border(1.dp, c.border, RoundedCornerShape(9.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "-",
                                fontFamily = FontFamily.Monospace,
                                fontSize = fontSize,
                                fontWeight = FontWeight.Bold,
                                color = c.inkMuted
                            )
                        }
                    } else {
                        val order = letterOrder++
                        val isHinted = origIdx in hintedIndices
                        val isActive = outcome == SpellingOutcome.NONE && origIdx == nextEmptyIndex
                        val displayChar = slotChars[origIdx]?.uppercaseChar()?.toString().orEmpty()

                        val boxScale = remember(expected, origIdx) { Animatable(1f) }
                        LaunchedEffect(outcome) {
                            if (outcome == SpellingOutcome.CORRECT) {
                                delay(order * 38L)
                                boxScale.animateTo(1.18f, animationSpec = tween(90))
                                boxScale.animateTo(
                                    1f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = 520f
                                    )
                                )
                            } else {
                                boxScale.snapTo(1f)
                            }
                        }

                        val bgColor = when (outcome) {
                            SpellingOutcome.CORRECT -> Color(0xFF2E9E44).copy(alpha = 0.16f)
                            SpellingOutcome.ALMOST -> Color(0xFFF59E0B).copy(alpha = 0.18f)
                            SpellingOutcome.WRONG -> Color(0xFFE05A47).copy(alpha = 0.16f)
                            SpellingOutcome.NONE -> when {
                                isHinted -> Color(0xFF9B5DE5).copy(alpha = 0.14f)
                                else -> c.bgElevated
                            }
                        }
                        val borderColor = when (outcome) {
                            SpellingOutcome.CORRECT -> Color(0xFF2E9E44)
                            SpellingOutcome.ALMOST -> Color(0xFFF59E0B)
                            SpellingOutcome.WRONG -> Color(0xFFE05A47)
                            SpellingOutcome.NONE -> when {
                                isHinted -> Color(0xFF9B5DE5)
                                isActive -> c.accent
                                displayChar.isNotEmpty() -> c.borderStrong
                                else -> c.border
                            }
                        }
                        val textColor = when (outcome) {
                            SpellingOutcome.CORRECT -> Color(0xFF2E9E44)
                            SpellingOutcome.ALMOST -> Color(0xFFD97706)
                            SpellingOutcome.WRONG -> Color(0xFFE05A47)
                            SpellingOutcome.NONE -> if (isHinted) Color(0xFF9B5DE5) else c.ink
                        }

                        Box(
                            modifier = Modifier
                                .width(boxWidth)
                                .height(boxHeight)
                                .graphicsLayer {
                                    scaleX = boxScale.value
                                    scaleY = boxScale.value
                                }
                                .clip(RoundedCornerShape(10.dp))
                                .background(bgColor)
                                .border(
                                    width = if (isActive || outcome != SpellingOutcome.NONE || isHinted) 2.dp else 1.2.dp,
                                    color = borderColor,
                                    shape = RoundedCornerShape(10.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = displayChar,
                                fontFamily = FontFamily.Serif,
                                fontSize = fontSize,
                                fontWeight = FontWeight.Bold,
                                color = textColor
                            )
                        }
                    }
                }
            }
        }
    }
}

/* ===================== LISTENING PRACTICE (MIXED CHOICE + TYPING) ===================== */

private data class ListeningQuestion(
    val entry: WordEntry,
    val isTyping: Boolean,
    val options: List<String>
)

private fun levenshteinDistance(a: String, b: String): Int {
    val s1 = a.lowercase()
    val s2 = b.lowercase()
    val dp = IntArray(s2.length + 1) { it }
    for (i in 1..s1.length) {
        var prev = dp[0]
        dp[0] = i
        for (j in 1..s2.length) {
            val temp = dp[j]
            val cost = if (s1[i - 1] == s2[j - 1]) 0 else 1
            dp[j] = minOf(dp[j] + 1, dp[j - 1] + 1, prev + cost)
            prev = temp
        }
    }
    return dp[s2.length]
}

private fun pickSimilarDistractors(
    correct: String,
    userPool: List<String>
): List<String> {
    val target = correct.trim().lowercase()
    val combined = (userPool + WordData.CORE_WORDS)
        .map { it.trim() }
        .filter { it.isNotEmpty() && !it.equals(target, ignoreCase = true) }
        .distinctBy { it.lowercase() }

    val scored = combined.map { cand ->
        val cLow = cand.lowercase()
        val editDist = levenshteinDistance(target, cLow)
        val sameFirst = if (cLow.firstOrNull() == target.firstOrNull()) 0 else 2
        val sameLast = if (cLow.lastOrNull() == target.lastOrNull()) 0 else 1
        val lenDiff = kotlin.math.abs(cLow.length - target.length)
        val score = editDist * 3 + sameFirst * 2 + sameLast + lenDiff
        cand to score
    }.sortedBy { it.second }

    // Take from the top 8 most similar candidates so it stays varied yet closely similar
    return scored.take(8).map { it.first }.shuffled().take(3)
}

private fun buildListeningQuestions(
    selected: List<WordEntry>,
    allEntries: List<WordEntry>
): List<ListeningQuestion> {
    val pool = allEntries.map { it.displayHeadword.trim() }.filter { it.isNotEmpty() }.distinct()
    return selected.mapIndexed { idx, entry ->
        val correct = entry.displayHeadword.trim()
        val isTyping = idx % 2 == 1
        val distractors = pickSimilarDistractors(correct, pool)
        ListeningQuestion(
            entry = entry,
            isTyping = isTyping,
            options = (distractors + correct).shuffled()
        )
    }
}

@Composable
fun ListeningPracticeFlow(
    allEntries: List<WordEntry>,
    tags: List<TagItem>,
    onSpeakWithRate: (String, Float) -> Unit,
    onResult: (String, Boolean, Int) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val sessionSize = remember { LearnProgressStore.loadSessionSize(context) }

    fun buildBatch(excludeIds: Set<String> = emptySet()): Triple<List<ListeningQuestion>, Set<String>, Set<String>> {
        val knownIds = SkillProgressStore.loadKnownIds(context, PracticeSkill.LISTENING)
        val unknownIds = SkillProgressStore.loadUnknownIds(context, PracticeSkill.LISTENING)
        val result = LearnProgressStore.buildBalancedDeck(
            pool = allEntries,
            knownIds = knownIds,
            unknownIds = unknownIds,
            maxCount = sessionSize,
            excludeIds = excludeIds,
            isUnknownOnlyPool = false
        )
        return Triple(
            buildListeningQuestions(result.entries, allEntries),
            result.fromWrongIds,
            result.entries.map { it.id }.toSet()
        )
    }

    val initial = remember(allEntries) { buildBatch() }
    var activeQuestions by remember(allEntries) { mutableStateOf(initial.first) }
    var activeFromWrongIds by remember(allEntries) { mutableStateOf(initial.second) }
    var lastBatchIds by remember(allEntries) { mutableStateOf(initial.third) }

    ListeningSessionScreen(
        deckTitle = "Listening",
        sessionSize = sessionSize,
        questions = activeQuestions,
        fromWrongIds = activeFromWrongIds,
        onSpeakWithRate = onSpeakWithRate,
        onResult = onResult,
        onRestart = {
            val next = buildBatch(excludeIds = lastBatchIds)
            activeQuestions = next.first
            activeFromWrongIds = next.second
            lastBatchIds = next.third
        },
        onBackToPicker = onBack
    )
}

@Composable
private fun ListeningSessionScreen(
    deckTitle: String,
    sessionSize: Int,
    questions: List<ListeningQuestion>,
    fromWrongIds: Set<String>,
    onSpeakWithRate: (String, Float) -> Unit,
    onResult: (String, Boolean, Int) -> Unit,
    onRestart: () -> Unit,
    onBackToPicker: () -> Unit
) {
    val c = LocalWordbookColors.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val letterBoxesEnabled = remember { WordbookStorage.isLetterBoxesEnabled(context) }

    var currentIndex by remember(questions) { mutableIntStateOf(0) }
    var score by remember(questions) { mutableIntStateOf(0) }
    var comboCount by remember(questions) { mutableIntStateOf(0) }
    var speechRate by remember { mutableStateOf(0.82f) }
    var typedInput by remember(questions, currentIndex) { mutableStateOf("") }
    var slotChars by remember(questions, currentIndex) { mutableStateOf<Map<Int, Char>>(emptyMap()) }
    var hintedIndices by remember(questions, currentIndex) { mutableStateOf<Set<Int>>(emptySet()) }
    var hintsUsed by remember(questions, currentIndex) { mutableIntStateOf(0) }
    var pickedOption by remember(questions, currentIndex) { mutableStateOf<String?>(null) }
    var checked by remember(questions, currentIndex) { mutableStateOf(false) }
    var outcome by remember(questions, currentIndex) { mutableStateOf(SpellingOutcome.NONE) }
    var lastEarnedXp by remember(questions, currentIndex) { mutableIntStateOf(0) }
    var spacingCorrected by remember(questions, currentIndex) { mutableStateOf(false) }

    val currentQ = questions.getOrNull(currentIndex)

    LaunchedEffect(currentIndex, questions) {
        if (currentQ != null) {
            onSpeakWithRate(currentQ.entry.displayHeadword, speechRate)
        }
    }

    val targetProgress = if (questions.isEmpty()) 0f else currentIndex.toFloat() / questions.size.toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 360f),
        label = "listenProgress"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Header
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
                    text = "Score: $score",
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
                    .background(Brush.horizontalGradient(listOf(Color(0xFF3A86FF), Color(0xFF58CC02))))
            )
        }

        if (currentQ == null) {
            PracticeCompleteCard(
                title = "Listening Complete!",
                summary = "You got $score out of ${questions.size} words right.",
                sessionSize = sessionSize,
                onRestart = onRestart
            )
        } else {
            val expected = currentQ.entry.displayHeadword.trim()
            val editableIndices = remember(expected) {
                expected.indices.filter { expected[it] != ' ' && expected[it] != '-' }
            }
            val maxHints = remember(editableIndices) {
                minOf(3, (editableIndices.size / 2).coerceAtLeast(1))
            }
            val hintsLeft = (maxHints - hintsUsed).coerceAtLeast(0)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (currentQ.isTyping) "LISTEN & TYPE THE WORD" else "LISTEN & CHOOSE THE WORD",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        letterSpacing = 0.6.sp,
                        color = c.inkMuted
                    )
                    if (currentQ.isTyping && !checked) {
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (hintsLeft > 0) c.bgSoft else c.bgSoft.copy(alpha = 0.45f))
                                .clickable(enabled = hintsLeft > 0) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    val candidates = editableIndices.filter { idx ->
                                        idx !in hintedIndices && !slotChars[idx]?.equals(expected[idx], ignoreCase = true).let { it == true }
                                    }.ifEmpty { editableIndices.filter { it !in hintedIndices } }
                                    if (candidates.isNotEmpty()) {
                                        val pick = candidates.random()
                                        hintedIndices = hintedIndices + pick
                                        slotChars = slotChars + (pick to expected[pick])
                                        hintsUsed++
                                        if (!letterBoxesEnabled) {
                                            typedInput = expected.indices.map { i ->
                                                when {
                                                    expected[i] == ' ' -> ' '
                                                    expected[i] == '-' -> '-'
                                                    i in hintedIndices -> expected[i]
                                                    else -> typedInput.getOrNull(i) ?: '_'
                                                }
                                            }.joinToString("").trimEnd('_')
                                        }
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = "Hint",
                                tint = if (hintsLeft > 0) Color(0xFF9B5DE5) else c.inkMuted,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Hint ($hintsLeft)",
                                fontSize = 12.sp,
                                color = if (hintsLeft > 0) c.inkSecondary else c.inkMuted
                            )
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FieryComboBadge(comboCount = comboCount)
                    if (currentQ.entry.id in fromWrongIds) {
                        WrongWordReviewBadge()
                    }
                }

                // Clear Audio Replay Card + Slow / Normal Selector + Hear in Sentence
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(c.bgElevated)
                        .border(1.dp, c.border, RoundedCornerShape(22.dp))
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .ambientGlow(c.glowPrimary, cornerRadius = 99.dp, blurRadius = 18.dp)
                            .clip(CircleShape)
                            .background(c.accent)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSpeakWithRate(currentQ.entry.displayHeadword, speechRate)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VolumeUp,
                            contentDescription = "Play audio",
                            tint = c.accentInk,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Text(
                        text = "Tap to listen again",
                        fontSize = 12.5.sp,
                        color = c.inkMuted
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(0.60f to "Slow", 0.82f to "Normal").forEach { (r, lbl) ->
                            val active = kotlin.math.abs(speechRate - r) < 0.05f
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (active) c.accent else c.bgSoft)
                                    .border(1.dp, if (active) c.accent else c.border, CircleShape)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        speechRate = r
                                        onSpeakWithRate(currentQ.entry.displayHeadword, r)
                                    }
                                    .padding(horizontal = 16.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = lbl,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (active) c.accentInk else c.inkSecondary
                                )
                            }
                        }
                    }
                    if (currentQ.entry.example.isNotBlank()) {
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(c.bgSoft)
                                .border(1.dp, c.border, CircleShape)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSpeakWithRate(currentQ.entry.example, speechRate)
                                }
                                .padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VolumeUp,
                                contentDescription = "Hear in Sentence",
                                tint = c.inkSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Hear in Sentence",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = c.inkSecondary
                            )
                        }
                    }
                }

                if (currentQ.isTyping) {
                    if (letterBoxesEnabled) {
                        LetterBoxInput(
                            expected = expected,
                            slotChars = slotChars,
                            hintedIndices = hintedIndices,
                            outcome = outcome
                        )
                    } else {
                        val borderCol by animateColorAsState(
                            targetValue = when (outcome) {
                                SpellingOutcome.NONE -> c.borderStrong
                                SpellingOutcome.CORRECT -> Color(0xFF2E9E44)
                                SpellingOutcome.ALMOST -> Color(0xFFF59E0B)
                                SpellingOutcome.WRONG -> Color(0xFFE05A47)
                            },
                            label = "listenInputBorder"
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(c.bgElevated)
                                .border(2.dp, borderCol, RoundedCornerShape(18.dp))
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = typedInput.ifEmpty { "Tap keys below..." },
                                fontFamily = FontFamily.Serif,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (typedInput.isEmpty()) c.inkMuted else c.ink,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        currentQ.options.forEach { opt ->
                            val isPicked = pickedOption == opt
                            val isRight = opt.equals(expected, ignoreCase = true)
                            val bg by animateColorAsState(
                                targetValue = when {
                                    !checked -> c.bgElevated
                                    isRight -> Color(0xFF2E9E44).copy(alpha = 0.16f)
                                    isPicked -> Color(0xFFE05A47).copy(alpha = 0.16f)
                                    else -> c.bgSoft
                                },
                                label = "lOptBg"
                            )
                            val brd by animateColorAsState(
                                targetValue = when {
                                    !checked -> c.border
                                    isRight -> Color(0xFF2E9E44)
                                    isPicked -> Color(0xFFE05A47)
                                    else -> c.border
                                },
                                label = "lOptBrd"
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(bg)
                                    .border(if (checked && (isRight || isPicked)) 2.dp else 1.dp, brd, RoundedCornerShape(16.dp))
                                    .clickable(enabled = !checked) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        pickedOption = opt
                                        val ok = isRight
                                        outcome = if (ok) SpellingOutcome.CORRECT else SpellingOutcome.WRONG
                                        checked = true
                                        if (ok) {
                                            SoundEffectsManager.playCorrect(context)
                                            score++
                                            comboCount++
                                            val xp = LearnProgressStore.comboXpForStreak(comboCount)
                                            lastEarnedXp = xp
                                            onResult(currentQ.entry.id, true, xp)
                                        } else {
                                            SoundEffectsManager.playWrong(context)
                                            comboCount = 0
                                            lastEarnedXp = 0
                                            onResult(currentQ.entry.id, false, 0)
                                        }
                                    }
                                    .padding(horizontal = 18.dp, vertical = 15.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = opt,
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = c.ink
                                )
                            }
                        }
                    }
                }
            }

            if (checked) {
                AnswerFeedbackActionPanel(
                    isCorrect = outcome == SpellingOutcome.CORRECT,
                    isAlmost = outcome == SpellingOutcome.ALMOST,
                    headline = when (outcome) {
                        SpellingOutcome.CORRECT -> "Correct! +$lastEarnedXp XP"
                        SpellingOutcome.ALMOST -> "Almost! +$lastEarnedXp XP"
                        else -> "Not quite"
                    },
                    detail = when {
                        outcome == SpellingOutcome.CORRECT && spacingCorrected -> "Auto-corrected spacing: $expected"
                        outcome == SpellingOutcome.CORRECT -> currentQ.entry.primaryMeaning.ifBlank { expected }
                        outcome == SpellingOutcome.ALMOST -> "Close! Correct spelling: $expected (added to review)"
                        else -> "Answer: $expected"
                    },
                    buttonText = if (currentIndex == questions.lastIndex) "Finish" else "Next Word",
                    onButtonClick = { currentIndex++ }
                )
            } else if (currentQ.isTyping) {
                val canSubmit = if (letterBoxesEnabled) {
                    editableIndices.any { slotChars[it] != null }
                } else {
                    typedInput.trim().isNotEmpty()
                }
                ThemeQwertyKeyboard(
                    highlightedChars = expected.lowercase().toSet(),
                    onChar = { ch ->
                        if (letterBoxesEnabled) {
                            val nextIdx = editableIndices.firstOrNull { slotChars[it] == null && it !in hintedIndices }
                            if (nextIdx != null) slotChars = slotChars + (nextIdx to ch)
                        } else {
                            if (typedInput.length < 32) typedInput += ch
                        }
                    },
                    onBackspace = {
                        if (letterBoxesEnabled) {
                            val lastIdx = editableIndices.lastOrNull { slotChars[it] != null && it !in hintedIndices }
                            if (lastIdx != null) slotChars = slotChars - lastIdx
                        } else {
                            if (typedInput.isNotEmpty()) typedInput = typedInput.dropLast(1)
                        }
                    },
                    onSpace = {
                        if (!letterBoxesEnabled && typedInput.isNotEmpty() && !typedInput.endsWith(' ')) {
                            typedInput += ' '
                        }
                    },
                    submitEnabled = canSubmit,
                    onSubmit = {
                        val submitted = if (letterBoxesEnabled) {
                            expected.indices.map { i ->
                                when (val ec = expected[i]) {
                                    ' ', '-' -> ec
                                    else -> slotChars[i] ?: ' '
                                }
                            }.joinToString("")
                        } else {
                            typedInput
                        }
                        val (evalOutcome, spaced) = evaluateSpellingAnswer(submitted, expected)
                        outcome = evalOutcome
                        spacingCorrected = spaced
                        checked = true
                        when (evalOutcome) {
                            SpellingOutcome.CORRECT -> {
                                SoundEffectsManager.playCorrect(context)
                                score++
                                comboCount++
                                val baseXp = LearnProgressStore.comboXpForStreak(comboCount)
                                val xp = (baseXp - hintsUsed * 3).coerceAtLeast(1)
                                lastEarnedXp = xp
                                onResult(currentQ.entry.id, true, xp)
                            }
                            SpellingOutcome.ALMOST -> {
                                SoundEffectsManager.playWrong(context)
                                val xp = (5 - hintsUsed * 2).coerceAtLeast(1)
                                lastEarnedXp = xp
                                // Combo preserved, but added to review (isCorrect = false)
                                onResult(currentQ.entry.id, false, xp)
                            }
                            else -> {
                                SoundEffectsManager.playWrong(context)
                                comboCount = 0
                                lastEarnedXp = 0
                                onResult(currentQ.entry.id, false, 0)
                            }
                        }
                    }
                )
            }
        }
    }
}

/* ===================== SPELLING PRACTICE (CUSTOM QWERTY KEYBOARD) ===================== */

@Composable
fun SpellingPracticeFlow(
    allEntries: List<WordEntry>,
    tags: List<TagItem>,
    onSpeak: (String) -> Unit,
    onResult: (String, Boolean, Int) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val sessionSize = remember { LearnProgressStore.loadSessionSize(context) }
    val eligible = remember(allEntries) { allEntries.filter { it.primaryMeaning.isNotBlank() } }

    fun buildBatch(excludeIds: Set<String> = emptySet()): Triple<List<WordEntry>, Set<String>, Set<String>> {
        val knownIds = SkillProgressStore.loadKnownIds(context, PracticeSkill.SPELLING)
        val unknownIds = SkillProgressStore.loadUnknownIds(context, PracticeSkill.SPELLING)
        val result = LearnProgressStore.buildBalancedDeck(
            pool = eligible,
            knownIds = knownIds,
            unknownIds = unknownIds,
            maxCount = sessionSize,
            excludeIds = excludeIds,
            isUnknownOnlyPool = false
        )
        return Triple(
            result.entries,
            result.fromWrongIds,
            result.entries.map { it.id }.toSet()
        )
    }

    val initial = remember(eligible) { buildBatch() }
    var activeWords by remember(eligible) { mutableStateOf(initial.first) }
    var activeFromWrongIds by remember(eligible) { mutableStateOf(initial.second) }
    var lastBatchIds by remember(eligible) { mutableStateOf(initial.third) }

    SpellingSessionScreen(
        deckTitle = "Spelling",
        sessionSize = sessionSize,
        words = activeWords,
        fromWrongIds = activeFromWrongIds,
        onSpeak = onSpeak,
        onResult = onResult,
        onRestart = {
            val next = buildBatch(excludeIds = lastBatchIds)
            activeWords = next.first
            activeFromWrongIds = next.second
            lastBatchIds = next.third
        },
        onBackToPicker = onBack
    )
}

@Composable
private fun SpellingSessionScreen(
    deckTitle: String,
    sessionSize: Int,
    words: List<WordEntry>,
    fromWrongIds: Set<String>,
    onSpeak: (String) -> Unit,
    onResult: (String, Boolean, Int) -> Unit,
    onRestart: () -> Unit,
    onBackToPicker: () -> Unit
) {
    val c = LocalWordbookColors.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val letterBoxesEnabled = remember { WordbookStorage.isLetterBoxesEnabled(context) }

    var currentIndex by remember(words) { mutableIntStateOf(0) }
    var score by remember(words) { mutableIntStateOf(0) }
    var comboCount by remember(words) { mutableIntStateOf(0) }
    var typedInput by remember(words, currentIndex) { mutableStateOf("") }
    var slotChars by remember(words, currentIndex) { mutableStateOf<Map<Int, Char>>(emptyMap()) }
    var hintedIndices by remember(words, currentIndex) { mutableStateOf<Set<Int>>(emptySet()) }
    var hintsUsed by remember(words, currentIndex) { mutableIntStateOf(0) }
    var checked by remember(words, currentIndex) { mutableStateOf(false) }
    var outcome by remember(words, currentIndex) { mutableStateOf(SpellingOutcome.NONE) }
    var lastEarnedXp by remember(words, currentIndex) { mutableIntStateOf(0) }
    var spacingCorrected by remember(words, currentIndex) { mutableStateOf(false) }

    val currentWord = words.getOrNull(currentIndex)
    val targetProgress = if (words.isEmpty()) 0f else currentIndex.toFloat() / words.size.toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 360f),
        label = "spellProgress"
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
                        text = "${currentIndex.coerceAtMost(words.size)} / ${words.size}",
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
                    text = "Score: $score",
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
                    .background(Brush.horizontalGradient(listOf(Color(0xFFFF9F1C), Color(0xFF58CC02))))
            )
        }

        if (currentWord == null) {
            PracticeCompleteCard(
                title = "Spelling Complete!",
                summary = "You spelled $score out of ${words.size} words correctly.",
                sessionSize = sessionSize,
                onRestart = onRestart
            )
        } else {
            val expected = currentWord.displayHeadword.trim()
            val editableIndices = remember(expected) {
                expected.indices.filter { expected[it] != ' ' && expected[it] != '-' }
            }
            val maxHints = remember(editableIndices) {
                minOf(3, (editableIndices.size / 2).coerceAtLeast(1))
            }
            val hintsLeft = (maxHints - hintsUsed).coerceAtLeast(0)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SPELL THE WORD (${editableIndices.size} LETTERS)",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.5.sp,
                        letterSpacing = 0.6.sp,
                        color = c.inkMuted
                    )
                    if (!checked) {
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (hintsLeft > 0) c.bgSoft else c.bgSoft.copy(alpha = 0.45f))
                                .clickable(enabled = hintsLeft > 0) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    val candidates = editableIndices.filter { idx ->
                                        idx !in hintedIndices && !slotChars[idx]?.equals(expected[idx], ignoreCase = true).let { it == true }
                                    }.ifEmpty { editableIndices.filter { it !in hintedIndices } }
                                    if (candidates.isNotEmpty()) {
                                        val pick = candidates.random()
                                        hintedIndices = hintedIndices + pick
                                        slotChars = slotChars + (pick to expected[pick])
                                        hintsUsed++
                                        if (!letterBoxesEnabled) {
                                            typedInput = expected.indices.map { i ->
                                                when {
                                                    expected[i] == ' ' -> ' '
                                                    expected[i] == '-' -> '-'
                                                    i in hintedIndices -> expected[i]
                                                    else -> typedInput.getOrNull(i) ?: '_'
                                                }
                                            }.joinToString("").trimEnd('_')
                                        }
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = "Hint",
                                tint = if (hintsLeft > 0) Color(0xFF9B5DE5) else c.inkMuted,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Hint ($hintsLeft)",
                                fontSize = 12.sp,
                                color = if (hintsLeft > 0) c.inkSecondary else c.inkMuted
                            )
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FieryComboBadge(comboCount = comboCount)
                    if (currentWord.id in fromWrongIds) {
                        WrongWordReviewBadge()
                    }
                }

                // Meaning Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(c.bgElevated)
                        .border(1.dp, c.border, RoundedCornerShape(20.dp))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = currentWord.primaryMeaning,
                        fontSize = 17.sp,
                        lineHeight = 24.sp,
                        color = c.ink
                    )
                    if (checked) {
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(c.bgSoft)
                                .clickable { onSpeak(expected) }
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VolumeUp,
                                contentDescription = "Listen",
                                tint = c.inkSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(text = "Pronounce", fontSize = 12.sp, color = c.inkSecondary)
                        }
                    }
                }

                // Input Area (Letter Boxes or Classic Text Box)
                if (letterBoxesEnabled) {
                    LetterBoxInput(
                        expected = expected,
                        slotChars = slotChars,
                        hintedIndices = hintedIndices,
                        outcome = outcome
                    )
                } else {
                    val borderCol by animateColorAsState(
                        targetValue = when (outcome) {
                            SpellingOutcome.NONE -> c.borderStrong
                            SpellingOutcome.CORRECT -> Color(0xFF2E9E44)
                            SpellingOutcome.ALMOST -> Color(0xFFF59E0B)
                            SpellingOutcome.WRONG -> Color(0xFFE05A47)
                        },
                        label = "spellInputBorder"
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(c.bgElevated)
                            .border(2.dp, borderCol, RoundedCornerShape(18.dp))
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = typedInput.ifEmpty { "Type with keyboard below..." },
                            fontFamily = FontFamily.Serif,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (typedInput.isEmpty()) c.inkMuted else c.ink,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            if (!checked) {
                val canSubmit = if (letterBoxesEnabled) {
                    editableIndices.any { slotChars[it] != null }
                } else {
                    typedInput.trim().isNotEmpty()
                }
                ThemeQwertyKeyboard(
                    highlightedChars = expected.lowercase().toSet(),
                    onChar = { ch ->
                        if (letterBoxesEnabled) {
                            val nextIdx = editableIndices.firstOrNull { slotChars[it] == null && it !in hintedIndices }
                            if (nextIdx != null) slotChars = slotChars + (nextIdx to ch)
                        } else {
                            if (typedInput.length < 32) typedInput += ch
                        }
                    },
                    onBackspace = {
                        if (letterBoxesEnabled) {
                            val lastIdx = editableIndices.lastOrNull { slotChars[it] != null && it !in hintedIndices }
                            if (lastIdx != null) slotChars = slotChars - lastIdx
                        } else {
                            if (typedInput.isNotEmpty()) typedInput = typedInput.dropLast(1)
                        }
                    },
                    onSpace = {
                        if (!letterBoxesEnabled && typedInput.isNotEmpty() && !typedInput.endsWith(' ')) {
                            typedInput += ' '
                        }
                    },
                    submitEnabled = canSubmit,
                    onSubmit = {
                        val submitted = if (letterBoxesEnabled) {
                            expected.indices.map { i ->
                                when (val ec = expected[i]) {
                                    ' ', '-' -> ec
                                    else -> slotChars[i] ?: ' '
                                }
                            }.joinToString("")
                        } else {
                            typedInput
                        }
                        val (evalOutcome, spaced) = evaluateSpellingAnswer(submitted, expected)
                        outcome = evalOutcome
                        spacingCorrected = spaced
                        checked = true
                        when (evalOutcome) {
                            SpellingOutcome.CORRECT -> {
                                SoundEffectsManager.playCorrect(context)
                                score++
                                comboCount++
                                val baseXp = LearnProgressStore.comboXpForStreak(comboCount)
                                val xp = (baseXp - hintsUsed * 3).coerceAtLeast(1)
                                lastEarnedXp = xp
                                onResult(currentWord.id, true, xp)
                            }
                            SpellingOutcome.ALMOST -> {
                                SoundEffectsManager.playWrong(context)
                                val xp = (5 - hintsUsed * 2).coerceAtLeast(1)
                                lastEarnedXp = xp
                                onResult(currentWord.id, false, xp)
                            }
                            else -> {
                                SoundEffectsManager.playWrong(context)
                                comboCount = 0
                                lastEarnedXp = 0
                                onResult(currentWord.id, false, 0)
                            }
                        }
                    }
                )
            } else {
                AnswerFeedbackActionPanel(
                    isCorrect = outcome == SpellingOutcome.CORRECT,
                    isAlmost = outcome == SpellingOutcome.ALMOST,
                    headline = when (outcome) {
                        SpellingOutcome.CORRECT -> "Correct! +$lastEarnedXp XP"
                        SpellingOutcome.ALMOST -> "Almost! +$lastEarnedXp XP"
                        else -> "Not quite"
                    },
                    detail = when {
                        outcome == SpellingOutcome.CORRECT && spacingCorrected -> "Auto-corrected spacing: $expected"
                        outcome == SpellingOutcome.CORRECT -> "Spelled $expected perfectly"
                        outcome == SpellingOutcome.ALMOST -> "Close! Correct spelling: $expected (added to review)"
                        else -> "Correct spelling: $expected"
                    },
                    buttonText = if (currentIndex == words.lastIndex) "Finish" else "Next Word",
                    onButtonClick = { currentIndex++ }
                )
            }
        }
    }
}

@Composable
private fun PracticeCompleteCard(
    title: String,
    summary: String,
    sessionSize: Int = 0,
    onRestart: () -> Unit
) {
    val c = LocalWordbookColors.current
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
                text = title,
                fontFamily = FontFamily.Serif,
                fontSize = 24.sp,
                fontWeight = FontWeight.Medium,
                color = c.ink
            )
            Text(
                text = summary,
                fontSize = 14.sp,
                color = c.inkSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            PrimaryPillButton(
                text = if (sessionSize > 0) "Next $sessionSize Words" else "Next Words",
                onClick = onRestart,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
