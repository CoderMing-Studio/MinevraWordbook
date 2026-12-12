package com.minevra.wordbook.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minevra.wordbook.data.TagItem
import com.minevra.wordbook.data.WordData
import com.minevra.wordbook.data.WordEntry
import com.minevra.wordbook.data.WordForms
import kotlin.random.Random

private enum class PractiseRoute {
    HUB,
    FILLING_BLANKS,
    CORRECT_FORMS
}

@Composable
fun PractiseScreen(
    entries: List<WordEntry>,
    tags: List<TagItem>,
    unknownIds: Set<String>,
    onSpeak: (String) -> Unit,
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
            fadeIn(FastMotion.fastTween(130)) togetherWith fadeOut(FastMotion.fastTween(100))
        },
        label = "practiseRoute"
    ) { current ->
        when (current) {
            PractiseRoute.HUB -> PractiseHubScreen(
                entries = entries,
                onOpenFillingBlanks = { route = PractiseRoute.FILLING_BLANKS },
                onOpenCorrectForms = { route = PractiseRoute.CORRECT_FORMS },
                onBack = onBack
            )

            PractiseRoute.FILLING_BLANKS -> FillingBlanksFlow(
                allEntries = entries,
                tags = tags,
                unknownIds = unknownIds,
                onSpeak = onSpeak,
                onBack = { route = PractiseRoute.HUB }
            )

            PractiseRoute.CORRECT_FORMS -> CorrectFormsFlow(
                allEntries = entries,
                tags = tags,
                unknownIds = unknownIds,
                onSpeak = onSpeak,
                onBack = { route = PractiseRoute.HUB }
            )
        }
    }
}

@Composable
private fun PractiseHubScreen(
    entries: List<WordEntry>,
    onOpenFillingBlanks: () -> Unit,
    onOpenCorrectForms: () -> Unit,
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
        animationSpec = FastMotion.snappySpring(),
        label = "pracCardScale"
    )
    val pressOffsetY = if (pressed) 4.dp else 0.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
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
                .offset(y = pressOffsetY)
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

    // Candidate targets to blank out: headword + any saved forms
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

    // Try matching any candidate (including simple inflections like -s, -ed, -ing)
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

    // Collect distinct other forms of the same word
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

    // Collect random words from user's wordbook (fallback to CORE_WORDS)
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
    unknownIds: Set<String>,
    onSpeak: (String) -> Unit,
    onBack: () -> Unit
) {
    val entriesWithExamples = remember(allEntries) {
        allEntries.filter { it.example.isNotBlank() }
    }

    var activeTitle by remember { mutableStateOf<String?>(null) }
    var activeQuestions by remember { mutableStateOf<List<FillBlankQuestion>>(emptyList()) }

    if (activeTitle == null) {
        DeckPoolPickerScreen(
            title = "Filling Blanks",
            subtitle = "Only words with example sentences are shown",
            entries = entriesWithExamples,
            tags = tags,
            unknownIds = unknownIds,
            onSelectDeck = { title, selectedEntries ->
                val built = selectedEntries
                    .shuffled()
                    .mapNotNull { buildFillBlankQuestion(it, allEntries) }
                activeTitle = title
                activeQuestions = built
            },
            onBack = onBack
        )
    } else {
        FillingBlanksSession(
            deckTitle = activeTitle.orEmpty(),
            questions = activeQuestions,
            onSpeak = onSpeak,
            onRestart = { activeQuestions = activeQuestions.shuffled() },
            onBackToPicker = {
                activeTitle = null
                activeQuestions = emptyList()
            }
        )
    }
}

@Composable
private fun FillingBlanksSession(
    deckTitle: String,
    questions: List<FillBlankQuestion>,
    onSpeak: (String) -> Unit,
    onRestart: () -> Unit,
    onBackToPicker: () -> Unit
) {
    val c = LocalWordbookColors.current
    val haptic = LocalHapticFeedback.current

    var currentIndex by remember(questions) { mutableIntStateOf(0) }
    var selectedOption by remember(questions, currentIndex) { mutableStateOf<String?>(null) }
    var correctCount by remember(questions) { mutableIntStateOf(0) }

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

        val progress = if (questions.isEmpty()) 0f else currentIndex.toFloat() / questions.size.toFloat()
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
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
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
        } else {
            val currentQ = questions.getOrNull(currentIndex)
            if (currentQ == null) {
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
                val answered = selectedOption != null
                val isCorrect = selectedOption == currentQ.correctAnswer

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Text(
                        text = "COMPLETE THE SENTENCE",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        letterSpacing = 0.6.sp,
                        color = c.inkMuted
                    )

                    // Sentence Card
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .ambientGlow(c.glowSubtle, cornerRadius = 22.dp, blurRadius = 16.dp, offsetY = 3.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(c.bgElevated)
                            .border(1.dp, c.border, RoundedCornerShape(22.dp))
                            .padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        val blankDisplay = if (answered) currentQ.correctAnswer else "________"
                        val blankColor = when {
                            !answered -> Color(0xFF0096C7)
                            isCorrect -> Color(0xFF2E9E44)
                            else -> Color(0xFFE05A47)
                        }
                        val annotated = buildAnnotatedString {
                            append(currentQ.sentenceBefore)
                            withStyle(
                                SpanStyle(
                                    color = blankColor,
                                    fontWeight = FontWeight.Bold
                                )
                            ) {
                                append(blankDisplay)
                            }
                            append(currentQ.sentenceAfter)
                        }
                        Text(
                            text = annotated,
                            fontFamily = FontFamily.Serif,
                            fontSize = 21.sp,
                            lineHeight = 31.sp,
                            color = c.ink
                        )

                        if (currentQ.entry.primaryMeaning.isNotBlank()) {
                            HorizontalDivider(thickness = 1.dp, color = c.border)
                            Text(
                                text = "Hint: ${currentQ.entry.primaryMeaning}",
                                fontSize = 13.sp,
                                color = c.inkMuted
                            )
                        }

                        if (answered) {
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(c.bgSoft)
                                    .clickable { onSpeak(currentQ.fullSentence) }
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
                        currentQ.options.forEach { option ->
                            val isPicked = selectedOption == option
                            val isRightOption = option == currentQ.correctAnswer

                            val targetBg by animateColorAsState(
                                targetValue = when {
                                    !answered -> c.bgElevated
                                    isRightOption -> Color(0xFF2E9E44).copy(alpha = 0.16f)
                                    isPicked -> Color(0xFFE05A47).copy(alpha = 0.16f)
                                    else -> c.bgSoft
                                },
                                animationSpec = FastMotion.fastTween(120),
                                label = "optBg"
                            )
                            val targetBorder by animateColorAsState(
                                targetValue = when {
                                    !answered -> c.border
                                    isRightOption -> Color(0xFF2E9E44)
                                    isPicked -> Color(0xFFE05A47)
                                    else -> c.border
                                },
                                animationSpec = FastMotion.fastTween(120),
                                label = "optBorder"
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(targetBg)
                                    .border(if (answered && (isRightOption || isPicked)) 2.dp else 1.dp, targetBorder, RoundedCornerShape(18.dp))
                                    .clickable(enabled = !answered) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedOption = option
                                        if (option == currentQ.correctAnswer) {
                                            correctCount++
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

                // Bottom Next Button
                AnimatedVisibility(visible = answered) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                    ) {
                        PrimaryPillButton(
                            text = if (currentIndex == questions.lastIndex) "Finish" else "Next Sentence",
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                currentIndex++
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
