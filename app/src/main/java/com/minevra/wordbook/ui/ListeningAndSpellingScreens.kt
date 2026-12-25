package com.minevra.wordbook.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minevra.wordbook.data.LearnProgressStore
import com.minevra.wordbook.data.SoundEffectsManager
import com.minevra.wordbook.data.TagItem
import com.minevra.wordbook.data.WordData
import com.minevra.wordbook.data.WordEntry
import kotlin.random.Random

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
    knownIds: Set<String> = emptySet(),
    unknownIds: Set<String>,
    onSpeakWithRate: (String, Float) -> Unit,
    onMarkKnown: (String) -> Unit,
    onMarkUnknown: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val sessionSize = remember { LearnProgressStore.loadSessionSize(context) }

    var activeTitle by remember { mutableStateOf<String?>(null) }
    var activePool by remember { mutableStateOf<List<WordEntry>>(emptyList()) }
    var activeQuestions by remember { mutableStateOf<List<ListeningQuestion>>(emptyList()) }
    var activeFromWrongIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var lastBatchIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var isUnknownOnly by remember { mutableStateOf(false) }

    if (activeTitle == null) {
        DeckPoolPickerScreen(
            title = "Listening",
            subtitle = "Mixed mode: listen & choose + listen & type",
            entries = allEntries,
            tags = tags,
            unknownIds = unknownIds,
            onSelectDeck = { title, list ->
                val unknownOnly = title == "Unknown Words"
                val result = LearnProgressStore.buildBalancedDeck(
                    pool = list,
                    knownIds = knownIds,
                    unknownIds = unknownIds,
                    maxCount = sessionSize,
                    isUnknownOnlyPool = unknownOnly
                )
                activeTitle = title
                activePool = list
                isUnknownOnly = unknownOnly
                activeQuestions = buildListeningQuestions(result.entries, allEntries)
                activeFromWrongIds = result.fromWrongIds
                lastBatchIds = result.entries.map { it.id }.toSet()
            },
            onBack = onBack
        )
    } else {
        ListeningSessionScreen(
            deckTitle = activeTitle.orEmpty(),
            questions = activeQuestions,
            fromWrongIds = activeFromWrongIds,
            onSpeakWithRate = onSpeakWithRate,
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
                activeQuestions = buildListeningQuestions(result.entries, allEntries)
                activeFromWrongIds = result.fromWrongIds
                lastBatchIds = result.entries.map { it.id }.toSet()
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
private fun ListeningSessionScreen(
    deckTitle: String,
    questions: List<ListeningQuestion>,
    fromWrongIds: Set<String>,
    onSpeakWithRate: (String, Float) -> Unit,
    onMarkKnown: (String) -> Unit,
    onMarkUnknown: (String) -> Unit,
    onRestart: () -> Unit,
    onBackToPicker: () -> Unit
) {
    val c = LocalWordbookColors.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var currentIndex by remember(questions) { mutableIntStateOf(0) }
    var score by remember(questions) { mutableIntStateOf(0) }
    var comboCount by remember(questions) { mutableIntStateOf(0) }
    var speechRate by remember { mutableStateOf(0.95f) }
    var typedInput by remember(questions, currentIndex) { mutableStateOf("") }
    var pickedOption by remember(questions, currentIndex) { mutableStateOf<String?>(null) }
    var checked by remember(questions, currentIndex) { mutableStateOf(false) }
    var isCorrect by remember(questions, currentIndex) { mutableStateOf(false) }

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
                onRestart = onRestart,
                onBackToPicker = onBackToPicker
            )
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = if (currentQ.isTyping) "LISTEN & TYPE THE WORD" else "LISTEN & CHOOSE THE WORD",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    letterSpacing = 0.6.sp,
                    color = c.inkMuted
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FieryComboBadge(comboCount = comboCount)
                    if (currentQ.entry.id in fromWrongIds) {
                        WrongWordReviewBadge()
                    }
                }

                // Clear Audio Replay Card + Speed Selector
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(0.70f to "0.7x", 0.90f to "0.9x", 1.0f to "1.0x", 1.2f to "1.2x").forEach { (r, lbl) ->
                            val active = kotlin.math.abs(speechRate - r) < 0.04f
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
                                    .padding(horizontal = 11.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = lbl,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (active) c.accentInk else c.inkSecondary
                                )
                            }
                        }
                    }
                }

                if (currentQ.isTyping) {
                    // Typed display box
                    val borderCol by animateColorAsState(
                        targetValue = when {
                            !checked -> c.borderStrong
                            isCorrect -> Color(0xFF2E9E44)
                            else -> Color(0xFFE05A47)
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
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        currentQ.options.forEach { opt ->
                            val isPicked = pickedOption == opt
                            val isRight = opt.equals(currentQ.entry.displayHeadword.trim(), ignoreCase = true)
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
                                        isCorrect = ok
                                        checked = true
                                        if (ok) {
                                            SoundEffectsManager.playCorrect(context)
                                            score++
                                            comboCount++
                                            onMarkKnown(currentQ.entry.id)
                                        } else {
                                            SoundEffectsManager.playWrong(context)
                                            comboCount = 0
                                            onMarkUnknown(currentQ.entry.id)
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

            if (currentQ.isTyping && !checked) {
                ThemeQwertyKeyboard(
                    highlightedChars = currentQ.entry.displayHeadword.lowercase().toSet(),
                    onChar = { ch -> if (typedInput.length < 32) typedInput += ch },
                    onBackspace = { if (typedInput.isNotEmpty()) typedInput = typedInput.dropLast(1) },
                    onSpace = { if (typedInput.isNotEmpty() && !typedInput.endsWith(' ')) typedInput += ' ' },
                    submitEnabled = typedInput.trim().isNotEmpty(),
                    onSubmit = {
                        val ok = typedInput.trim().equals(currentQ.entry.displayHeadword.trim(), ignoreCase = true)
                        isCorrect = ok
                        checked = true
                        if (ok) {
                            SoundEffectsManager.playCorrect(context)
                            score++
                            comboCount++
                            onMarkKnown(currentQ.entry.id)
                        } else {
                            SoundEffectsManager.playWrong(context)
                            comboCount = 0
                            onMarkUnknown(currentQ.entry.id)
                        }
                    }
                )
            }

            AnimatedVisibility(
                visible = checked,
                enter = fadeIn(tween(150)) + slideInVertically(initialOffsetY = { it / 2 }),
                exit = fadeOut(tween(100)) + slideOutVertically(targetOffsetY = { it / 2 })
            ) {
                AnswerFeedbackActionPanel(
                    isCorrect = isCorrect,
                    headline = if (isCorrect) "Correct! +10 XP" else "Not quite",
                    detail = if (isCorrect) currentQ.entry.primaryMeaning.ifBlank { currentQ.entry.displayHeadword }
                    else "Answer: ${currentQ.entry.displayHeadword}",
                    buttonText = if (currentIndex == questions.lastIndex) "Finish" else "Next Word",
                    onButtonClick = { currentIndex++ }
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
    knownIds: Set<String> = emptySet(),
    unknownIds: Set<String>,
    onSpeak: (String) -> Unit,
    onMarkKnown: (String) -> Unit,
    onMarkUnknown: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val sessionSize = remember { LearnProgressStore.loadSessionSize(context) }
    val eligible = remember(allEntries) { allEntries.filter { it.primaryMeaning.isNotBlank() } }

    var activeTitle by remember { mutableStateOf<String?>(null) }
    var activePool by remember { mutableStateOf<List<WordEntry>>(emptyList()) }
    var activeWords by remember { mutableStateOf<List<WordEntry>>(emptyList()) }
    var activeFromWrongIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var lastBatchIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var isUnknownOnly by remember { mutableStateOf(false) }

    if (activeTitle == null) {
        DeckPoolPickerScreen(
            title = "Spelling",
            subtitle = "See the meaning and spell the word",
            entries = eligible,
            tags = tags,
            unknownIds = unknownIds,
            onSelectDeck = { title, list ->
                val unknownOnly = title == "Unknown Words"
                val result = LearnProgressStore.buildBalancedDeck(
                    pool = list,
                    knownIds = knownIds,
                    unknownIds = unknownIds,
                    maxCount = sessionSize,
                    isUnknownOnlyPool = unknownOnly
                )
                activeTitle = title
                activePool = list
                isUnknownOnly = unknownOnly
                activeWords = result.entries
                activeFromWrongIds = result.fromWrongIds
                lastBatchIds = result.entries.map { it.id }.toSet()
            },
            onBack = onBack
        )
    } else {
        SpellingSessionScreen(
            deckTitle = activeTitle.orEmpty(),
            words = activeWords,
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
                activeWords = result.entries
                activeFromWrongIds = result.fromWrongIds
                lastBatchIds = result.entries.map { it.id }.toSet()
            },
            onBackToPicker = {
                activeTitle = null
                activeWords = emptyList()
                activeFromWrongIds = emptySet()
                lastBatchIds = emptySet()
            }
        )
    }
}

@Composable
private fun SpellingSessionScreen(
    deckTitle: String,
    words: List<WordEntry>,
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

    var currentIndex by remember(words) { mutableIntStateOf(0) }
    var score by remember(words) { mutableIntStateOf(0) }
    var comboCount by remember(words) { mutableIntStateOf(0) }
    var typedInput by remember(words, currentIndex) { mutableStateOf("") }
    var checked by remember(words, currentIndex) { mutableStateOf(false) }
    var isCorrect by remember(words, currentIndex) { mutableStateOf(false) }
    var revealedHintCount by remember(words, currentIndex) { mutableIntStateOf(0) }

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
                onRestart = onRestart,
                onBackToPicker = onBackToPicker
            )
        } else {
            val expected = currentWord.displayHeadword.trim()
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
                        text = "SPELL THE WORD (${expected.length} LETTERS)",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.5.sp,
                        letterSpacing = 0.6.sp,
                        color = c.inkMuted
                    )
                    if (!checked) {
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(c.bgSoft)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    if (revealedHintCount < expected.length) {
                                        revealedHintCount++
                                        typedInput = expected.take(revealedHintCount)
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = "Hint",
                                tint = c.inkSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(text = "Hint", fontSize = 12.sp, color = c.inkSecondary)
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

                // Input Box
                val borderCol by animateColorAsState(
                    targetValue = when {
                        !checked -> c.borderStrong
                        isCorrect -> Color(0xFF2E9E44)
                        else -> Color(0xFFE05A47)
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

            if (!checked) {
                ThemeQwertyKeyboard(
                    highlightedChars = expected.lowercase().toSet(),
                    onChar = { ch -> if (typedInput.length < 32) typedInput += ch },
                    onBackspace = { if (typedInput.isNotEmpty()) typedInput = typedInput.dropLast(1) },
                    onSpace = { if (typedInput.isNotEmpty() && !typedInput.endsWith(' ')) typedInput += ' ' },
                    submitEnabled = typedInput.trim().isNotEmpty(),
                    onSubmit = {
                        val ok = typedInput.trim().equals(expected, ignoreCase = true)
                        isCorrect = ok
                        checked = true
                        if (ok) {
                            SoundEffectsManager.playCorrect(context)
                            score++
                            comboCount++
                            onMarkKnown(currentWord.id)
                        } else {
                            SoundEffectsManager.playWrong(context)
                            comboCount = 0
                            onMarkUnknown(currentWord.id)
                        }
                    }
                )
            }

            AnimatedVisibility(
                visible = checked,
                enter = fadeIn(tween(150)) + slideInVertically(initialOffsetY = { it / 2 }),
                exit = fadeOut(tween(100)) + slideOutVertically(targetOffsetY = { it / 2 })
            ) {
                AnswerFeedbackActionPanel(
                    isCorrect = isCorrect,
                    headline = if (isCorrect) "Correct! +10 XP" else "Not quite",
                    detail = if (isCorrect) "Spelled $expected perfectly" else "Correct spelling: $expected",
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
    onRestart: () -> Unit,
    onBackToPicker: () -> Unit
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
}
