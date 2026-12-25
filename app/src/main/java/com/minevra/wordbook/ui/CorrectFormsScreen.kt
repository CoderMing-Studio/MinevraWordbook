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
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.minevra.wordbook.data.LearnProgressStore
import com.minevra.wordbook.data.SoundEffectsManager
import com.minevra.wordbook.data.TagItem
import com.minevra.wordbook.data.WordEntry
import kotlin.math.roundToInt

private data class FormSlotSpec(
    val posKey: String,
    val label: String,
    val expectedValue: String,
    val accentColor: Color
)

private data class DraggableFormChip(
    val id: String,
    val text: String
)

private data class CorrectFormsQuestion(
    val entry: WordEntry,
    val slots: List<FormSlotSpec>,
    val chips: List<DraggableFormChip>
)

private fun hasAtLeastTwoForms(entry: WordEntry): Boolean {
    val f = entry.forms ?: return false
    return listOf(f.noun, f.verb, f.adjective, f.adverb).count { it.isNotBlank() } >= 2
}

private fun buildCorrectFormsQuestion(entry: WordEntry): CorrectFormsQuestion? {
    val f = entry.forms ?: return null
    val slots = buildList {
        if (f.noun.isNotBlank()) {
            add(FormSlotSpec("noun", "NOUN", f.noun.trim(), Color(0xFF1CB0F6)))
        }
        if (f.verb.isNotBlank()) {
            add(FormSlotSpec("verb", "VERB", f.verb.trim(), Color(0xFF58CC02)))
        }
        if (f.adjective.isNotBlank()) {
            add(FormSlotSpec("adj", "ADJ", f.adjective.trim(), Color(0xFFCE82FF)))
        }
        if (f.adverb.isNotBlank()) {
            add(FormSlotSpec("adv", "ADV", f.adverb.trim(), Color(0xFFFF9F1C)))
        }
    }
    if (slots.size < 2) return null

    val chips = slots.mapIndexed { idx, slot ->
        DraggableFormChip(
            id = "${entry.id}_chip_$idx",
            text = slot.expectedValue
        )
    }.shuffled()

    return CorrectFormsQuestion(
        entry = entry,
        slots = slots,
        chips = chips
    )
}

@Composable
fun CorrectFormsFlow(
    allEntries: List<WordEntry>,
    tags: List<TagItem>,
    knownIds: Set<String> = emptySet(),
    unknownIds: Set<String>,
    onSpeak: (String) -> Unit,
    onMarkKnown: (String) -> Unit = {},
    onMarkUnknown: (String) -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val sessionSize = remember { LearnProgressStore.loadSessionSize(context) }
    val eligibleEntries = remember(allEntries) {
        allEntries.filter { hasAtLeastTwoForms(it) }
    }

    var activeTitle by remember { mutableStateOf<String?>(null) }
    var activePool by remember { mutableStateOf<List<WordEntry>>(emptyList()) }
    var activeQuestions by remember { mutableStateOf<List<CorrectFormsQuestion>>(emptyList()) }
    var activeFromWrongIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var lastBatchIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var isUnknownOnly by remember { mutableStateOf(false) }

    if (activeTitle == null) {
        DeckPoolPickerScreen(
            title = "Correct Forms",
            subtitle = "Only words with at least 2 forms are shown",
            entries = eligibleEntries,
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
                val built = result.entries.mapNotNull { buildCorrectFormsQuestion(it) }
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
        CorrectFormsSession(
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
                val built = result.entries.mapNotNull { buildCorrectFormsQuestion(it) }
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CorrectFormsSession(
    deckTitle: String,
    questions: List<CorrectFormsQuestion>,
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
    var perfectCount by remember(questions) { mutableIntStateOf(0) }
    var comboCount by remember(questions) { mutableIntStateOf(0) }

    val currentQ = questions.getOrNull(currentIndex)

    val placedBySlot = remember(questions, currentIndex) { mutableStateMapOf<String, DraggableFormChip>() }
    var checked by remember(questions, currentIndex) { mutableStateOf(false) }
    var lastCheckAllCorrect by remember(questions, currentIndex) { mutableStateOf(false) }

    val tableScale = remember { Animatable(1f) }
    val tableShakeX = remember { Animatable(0f) }

    LaunchedEffect(checked) {
        if (checked) {
            if (lastCheckAllCorrect) {
                tableScale.snapTo(1f)
                tableScale.animateTo(1.03f, spring(dampingRatio = 0.55f, stiffness = 700f))
                tableScale.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = 500f))
            } else {
                tableShakeX.snapTo(0f)
                for (delta in listOf(-18f, 18f, -12f, 12f, -6f, 0f)) {
                    tableShakeX.animateTo(delta, tween(42))
                }
            }
        }
    }

    var rootOrigin by remember { mutableStateOf(Offset.Zero) }
    val slotBounds = remember(questions, currentIndex) { mutableStateMapOf<String, Rect>() }
    var draggingChip by remember(questions, currentIndex) { mutableStateOf<DraggableFormChip?>(null) }
    var dragPointerRoot by remember { mutableStateOf(Offset.Zero) }

    val hoveredSlotKey: String? = remember(draggingChip, dragPointerRoot, slotBounds.size) {
        if (draggingChip == null) null
        else slotBounds.entries.firstOrNull { (_, rect) -> rect.contains(dragPointerRoot) }?.key
    }

    val targetProgress = if (questions.isEmpty()) 0f else currentIndex.toFloat() / questions.size.toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 360f),
        label = "cfProgress"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .onGloballyPositioned { coords ->
                rootOrigin = coords.positionInRoot()
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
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
                        text = "Perfect: $perfectCount",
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
                        .background(Brush.horizontalGradient(listOf(Color(0xFFFF758F), Color(0xFF58CC02))))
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
                            text = "No multi-form words found",
                            fontFamily = FontFamily.Serif,
                            fontSize = 20.sp,
                            color = c.ink,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Add words that have at least 2 forms (noun, verb, adjective, or adverb) to practice matching.",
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
                            text = "Forms Mastered!",
                            fontFamily = FontFamily.Serif,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Medium,
                            color = c.ink
                        )
                        Text(
                            text = "You matched all forms perfectly on $perfectCount out of ${questions.size} words.",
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
                val allFilled = placedBySlot.size == currentQ.slots.size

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
                    label = "cfQuestionAnim"
                ) { qIndex ->
                    val q = questions.getOrNull(qIndex) ?: return@AnimatedContent
                    val placedIds = placedBySlot.values.map { it.id }.toSet()
                    val unplacedChips = q.chips.filter { it.id !in placedIds }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FieryComboBadge(comboCount = comboCount)
                                    if (q.entry.id in fromWrongIds) {
                                        WrongWordReviewBadge()
                                    }
                                }
                                Text(
                                    text = "DRAG EACH FORM TO ITS SLOT",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.5.sp,
                                    letterSpacing = 0.6.sp,
                                    color = c.inkMuted
                                )
                                if (q.entry.primaryMeaning.isNotBlank()) {
                                    Text(
                                        text = q.entry.primaryMeaning,
                                        fontSize = 14.sp,
                                        lineHeight = 19.sp,
                                        color = c.inkSecondary
                                    )
                                }
                            }
                            SmallIconButton(
                                icon = Icons.Rounded.VolumeUp,
                                contentDescription = "Pronounce word",
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSpeak(q.entry.displayHeadword)
                                }
                            )
                        }

                        // Matching Table Card with dynamic bounce/shake
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .offset { IntOffset(tableShakeX.value.roundToInt(), 0) }
                                .graphicsLayer {
                                    scaleX = tableScale.value
                                    scaleY = tableScale.value
                                }
                                .ambientGlow(c.glowSubtle, cornerRadius = 22.dp, blurRadius = 14.dp, offsetY = 3.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(c.bgElevated)
                                .border(1.dp, c.border, RoundedCornerShape(22.dp))
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            q.slots.forEach { slot ->
                                val placed = placedBySlot[slot.posKey]
                                val isHovered = hoveredSlotKey == slot.posKey
                                val isSlotCorrect = checked && placed != null &&
                                    placed.text.equals(slot.expectedValue, ignoreCase = true)
                                val isSlotWrong = checked && !isSlotCorrect

                                val slotBg by animateColorAsState(
                                    targetValue = when {
                                        isSlotCorrect -> Color(0xFF2E9E44).copy(alpha = 0.14f)
                                        isSlotWrong -> Color(0xFFE05A47).copy(alpha = 0.14f)
                                        isHovered -> slot.accentColor.copy(alpha = 0.16f)
                                        placed != null -> c.bgSoft
                                        else -> c.bg
                                    },
                                    animationSpec = tween(150),
                                    label = "slotBg"
                                )
                                val slotBorder by animateColorAsState(
                                    targetValue = when {
                                        isSlotCorrect -> Color(0xFF2E9E44)
                                        isSlotWrong -> Color(0xFFE05A47)
                                        isHovered -> slot.accentColor
                                        placed != null -> c.borderStrong
                                        else -> c.border
                                    },
                                    animationSpec = tween(150),
                                    label = "slotBorder"
                                )

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .onGloballyPositioned { coords ->
                                                slotBounds[slot.posKey] = coords.boundsInRoot()
                                            }
                                            .clip(RoundedCornerShape(15.dp))
                                            .background(slotBg)
                                            .border(
                                                width = if (isHovered || checked) 1.8.dp else 1.dp,
                                                color = slotBorder,
                                                shape = RoundedCornerShape(15.dp)
                                            )
                                            .clickable(enabled = !checked && placed != null) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                placedBySlot.remove(slot.posKey)
                                            }
                                            .padding(horizontal = 12.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(64.dp)
                                                .clip(RoundedCornerShape(9.dp))
                                                .background(slot.accentColor.copy(alpha = 0.18f))
                                                .padding(vertical = 6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = slot.label,
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = slot.accentColor
                                            )
                                        }

                                        Box(modifier = Modifier.weight(1f)) {
                                            if (placed != null) {
                                                Text(
                                                    text = placed.text,
                                                    fontFamily = FontFamily.Serif,
                                                    fontSize = 18.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = c.ink
                                                )
                                            } else {
                                                Text(
                                                    text = if (isHovered) "Drop here" else "Drop form here...",
                                                    fontSize = 13.5.sp,
                                                    color = if (isHovered) slot.accentColor else c.inkMuted
                                                )
                                            }
                                        }

                                        when {
                                            isSlotCorrect -> Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = "Correct",
                                                tint = Color(0xFF2E9E44),
                                                modifier = Modifier.size(19.dp)
                                            )
                                            isSlotWrong -> Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Wrong",
                                                tint = Color(0xFFE05A47),
                                                modifier = Modifier.size(19.dp)
                                            )
                                            placed != null -> Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Remove",
                                                tint = c.inkMuted,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }

                                    if (isSlotWrong) {
                                        Text(
                                            text = "Correct: ${slot.expectedValue}",
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 11.sp,
                                            color = Color(0xFF2E9E44),
                                            modifier = Modifier.padding(start = 10.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (!checked) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "WORD FORMS (DRAG OR TAP)",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.5.sp,
                                    letterSpacing = 0.6.sp,
                                    color = c.inkMuted
                                )

                                if (unplacedChips.isEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(c.bgSoft)
                                            .padding(14.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "All forms placed! Tap a slot to remove, or check your answers below.",
                                            fontSize = 12.5.sp,
                                            color = c.inkMuted,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                } else {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        unplacedChips.forEach { chip ->
                                            var chipRootPos by remember(chip.id) { mutableStateOf(Offset.Zero) }
                                            val isBeingDragged = draggingChip?.id == chip.id

                                            Row(
                                                modifier = Modifier
                                                    .alpha(if (isBeingDragged) 0f else 1f)
                                                    .onGloballyPositioned { coords ->
                                                        chipRootPos = coords.positionInRoot()
                                                    }
                                                    .pointerInput(chip.id, checked) {
                                                        if (checked) return@pointerInput
                                                        detectDragGestures(
                                                            onDragStart = { localStart ->
                                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                draggingChip = chip
                                                                dragPointerRoot = chipRootPos + localStart
                                                            },
                                                            onDrag = { change, dragAmount ->
                                                                change.consume()
                                                                dragPointerRoot += dragAmount
                                                            },
                                                            onDragEnd = {
                                                                val droppedSlot = slotBounds.entries
                                                                    .firstOrNull { (_, rect) -> rect.contains(dragPointerRoot) }
                                                                    ?.key
                                                                if (droppedSlot != null) {
                                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                    placedBySlot[droppedSlot] = chip
                                                                }
                                                                draggingChip = null
                                                            },
                                                            onDragCancel = {
                                                                draggingChip = null
                                                            }
                                                        )
                                                    }
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(c.bgElevated)
                                                    .border(1.5.dp, c.borderStrong, RoundedCornerShape(14.dp))
                                                    .clickable(enabled = !checked) {
                                                        val firstEmpty = q.slots
                                                            .firstOrNull { it.posKey !in placedBySlot }
                                                            ?.posKey
                                                        if (firstEmpty != null) {
                                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            placedBySlot[firstEmpty] = chip
                                                        }
                                                    }
                                                    .padding(horizontal = 14.dp, vertical = 11.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.DragIndicator,
                                                    contentDescription = null,
                                                    tint = c.inkMuted,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = chip.text,
                                                    fontFamily = FontFamily.Serif,
                                                    fontSize = 17.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = c.ink
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom Check Button OR Dynamic Green/Red Feedback Panel
                if (!checked) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                            .alpha(if (allFilled) 1f else 0.45f)
                    ) {
                        PrimaryPillButton(
                            text = "Check Answers",
                            onClick = {
                                if (allFilled) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    val allRight = currentQ.slots.all { slot ->
                                        placedBySlot[slot.posKey]?.text.equals(slot.expectedValue, ignoreCase = true)
                                    }
                                    lastCheckAllCorrect = allRight
                                    if (allRight) {
                                        SoundEffectsManager.playCorrect(context)
                                        perfectCount++
                                        comboCount++
                                        onMarkKnown(currentQ.entry.id)
                                    } else {
                                        SoundEffectsManager.playWrong(context)
                                        comboCount = 0
                                        onMarkUnknown(currentQ.entry.id)
                                    }
                                    checked = true
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                AnimatedVisibility(
                    visible = checked,
                    enter = fadeIn(tween(160)) + slideInVertically(
                        initialOffsetY = { it / 2 },
                        animationSpec = spring(dampingRatio = 0.80f, stiffness = 460f)
                    ),
                    exit = fadeOut(tween(100)) + slideOutVertically(targetOffsetY = { it / 2 })
                ) {
                    AnswerFeedbackActionPanel(
                        isCorrect = lastCheckAllCorrect,
                        headline = if (lastCheckAllCorrect) "Perfect match!" else "Not quite",
                        detail = if (lastCheckAllCorrect) "All word forms matched correctly" else "Check the correct forms highlighted above",
                        buttonText = if (currentIndex == questions.lastIndex) "Finish" else "Next Word",
                        onButtonClick = { currentIndex++ }
                    )
                }
            }
        }

        // Floating Drag Overlay Chip
        val activeDrag = draggingChip
        if (activeDrag != null) {
            val localPos = dragPointerRoot - rootOrigin
            Row(
                modifier = Modifier
                    .zIndex(10f)
                    .offset {
                        IntOffset(
                            (localPos.x - 110f).roundToInt(),
                            (localPos.y - 44f).roundToInt()
                        )
                    }
                    .ambientGlow(c.glowPrimary, cornerRadius = 14.dp, blurRadius = 18.dp, offsetY = 4.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.accent)
                    .padding(horizontal = 16.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.DragIndicator,
                    contentDescription = null,
                    tint = c.accentInk.copy(alpha = 0.8f),
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = activeDrag.text,
                    fontFamily = FontFamily.Serif,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium,
                    color = c.accentInk
                )
            }
        }
    }
}
