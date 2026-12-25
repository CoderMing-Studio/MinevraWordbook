package com.minevra.wordbook.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TouchApp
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minevra.wordbook.data.LearnProgressStore
import com.minevra.wordbook.data.SoundEffectsManager
import com.minevra.wordbook.data.TagItem
import com.minevra.wordbook.data.WordEntry
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
internal fun WrongWordReviewBadge(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0xFFE05A47).copy(alpha = 0.14f))
            .border(1.dp, Color(0xFFE05A47).copy(alpha = 0.35f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.History,
            contentDescription = null,
            tint = Color(0xFFE05A47),
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = "From Wrong Words",
            fontFamily = FontFamily.Monospace,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFFE05A47)
        )
    }
}

@Composable
fun DynamicCardsScreen(
    entries: List<WordEntry>,
    tags: List<TagItem>,
    knownIds: Set<String>,
    unknownIds: Set<String>,
    onSpeak: (String) -> Unit,
    onMarkKnown: (String) -> Unit,
    onMarkUnknown: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val sessionSize = remember { LearnProgressStore.loadSessionSize(context) }
    var selectedPool by remember { mutableStateOf<List<WordEntry>?>(null) }
    var activeDeck by remember { mutableStateOf<List<WordEntry>?>(null) }
    var activeFromWrongIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var lastBatchIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var activeDeckTitle by remember { mutableStateOf("") }
    var isUnknownOnly by remember { mutableStateOf(false) }

    if (activeDeck == null) {
        DeckPoolPickerScreen(
            title = "Dynamic Cards",
            subtitle = if (sessionSize <= 0) "All words · Balanced mix" else "Up to $sessionSize words · 25% wrong, 75% new",
            entries = entries,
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
                selectedPool = list
                isUnknownOnly = unknownOnly
                activeDeckTitle = title
                activeDeck = result.entries
                activeFromWrongIds = result.fromWrongIds
                lastBatchIds = result.entries.map { it.id }.toSet()
            },
            onBack = onBack
        )
    } else {
        DynamicCardsSession(
            deckTitle = activeDeckTitle,
            initialDeck = activeDeck.orEmpty(),
            fromWrongIds = activeFromWrongIds,
            sessionSize = sessionSize,
            onSpeak = onSpeak,
            onMarkKnown = onMarkKnown,
            onMarkUnknown = onMarkUnknown,
            onRestart = {
                val basePool = selectedPool ?: activeDeck.orEmpty()
                val result = LearnProgressStore.buildBalancedDeck(
                    pool = basePool,
                    knownIds = knownIds,
                    unknownIds = unknownIds,
                    maxCount = sessionSize,
                    excludeIds = lastBatchIds,
                    isUnknownOnlyPool = isUnknownOnly
                )
                activeDeck = result.entries
                activeFromWrongIds = result.fromWrongIds
                lastBatchIds = result.entries.map { it.id }.toSet()
            },
            onBackToPicker = {
                activeDeck = null
                selectedPool = null
                activeFromWrongIds = emptySet()
                lastBatchIds = emptySet()
            }
        )
    }
}

@Composable
fun DeckPoolPickerScreen(
    title: String,
    subtitle: String,
    entries: List<WordEntry>,
    tags: List<TagItem>,
    unknownIds: Set<String>,
    onSelectDeck: (String, List<WordEntry>) -> Unit,
    onBack: () -> Unit
) {
    val c = LocalWordbookColors.current
    val haptic = LocalHapticFeedback.current
    val unknownEntries = remember(entries, unknownIds) { entries.filter { it.id in unknownIds } }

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
                    text = title,
                    fontFamily = FontFamily.Serif,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Medium,
                    color = c.ink
                )
                Text(
                    text = subtitle,
                    fontSize = 12.5.sp,
                    color = c.inkMuted
                )
            }
        }

        HorizontalDivider(thickness = 1.dp, color = c.border)

        if (entries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 28.dp, vertical = 56.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Text(
                    text = "No words available yet. Add some words to your Wordbook first.",
                    fontSize = 14.sp,
                    color = c.inkMuted,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item(key = "pool_all") {
                    PoolOptionCard(
                        title = "All Words",
                        count = entries.size,
                        accentColor = Color(0xFF1CB0F6),
                        icon = Icons.Rounded.Layers,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectDeck("All Words", entries)
                        }
                    )
                }

                if (unknownEntries.isNotEmpty()) {
                    item(key = "pool_unknown") {
                        PoolOptionCard(
                            title = "Unknown Words",
                            count = unknownEntries.size,
                            accentColor = Color(0xFFE05A47),
                            icon = Icons.Rounded.HelpOutline,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectDeck("Unknown Words", unknownEntries)
                            }
                        )
                    }
                }

                item(key = "pool_tags_header") {
                    Text(
                        text = "BY TAG",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.5.sp,
                        letterSpacing = 0.6.sp,
                        color = c.inkMuted,
                        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp, start = 4.dp)
                    )
                }

                items(items = tags, key = { it.id }) { tag ->
                    val tagEntries = remember(entries, tag.id) {
                        entries.filter { tag.id in it.tagIds }
                    }
                    if (tagEntries.isNotEmpty()) {
                        PoolOptionCard(
                            title = "#${tag.name}",
                            count = tagEntries.size,
                            accentColor = Color(0xFF58CC02),
                            icon = Icons.Rounded.Label,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectDeck("#${tag.name}", tagEntries)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PoolOptionCard(
    title: String,
    count: Int,
    accentColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    val c = LocalWordbookColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .ambientGlow(c.glowSubtle, cornerRadius = 16.dp, blurRadius = 10.dp, offsetY = 2.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(c.bgElevated)
            .border(1.dp, c.border, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    fontFamily = FontFamily.Serif,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = c.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$count ${if (count == 1) "word" else "words"}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = c.inkMuted
                )
            }
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = c.inkMuted,
            modifier = Modifier.size(20.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DynamicCardsSession(
    deckTitle: String,
    initialDeck: List<WordEntry>,
    fromWrongIds: Set<String>,
    sessionSize: Int,
    onSpeak: (String) -> Unit,
    onMarkKnown: (String) -> Unit,
    onMarkUnknown: (String) -> Unit,
    onRestart: () -> Unit,
    onBackToPicker: () -> Unit
) {
    val c = LocalWordbookColors.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var currentIndex by remember(initialDeck) { mutableIntStateOf(0) }
    var isExpanded by remember(initialDeck, currentIndex) { mutableStateOf(false) }
    var sessionKnown by remember(initialDeck) { mutableIntStateOf(0) }
    var sessionUnknown by remember(initialDeck) { mutableIntStateOf(0) }
    var comboCount by remember(initialDeck) { mutableIntStateOf(0) }
    var isSwipingOut by remember(initialDeck) { mutableStateOf(false) }

    val offsetX = remember { Animatable(0f) }
    val offsetY = remember { Animatable(0f) }
    val enterScale = remember { Animatable(0.90f) }
    val enterAlpha = remember { Animatable(0f) }
    val enterOffsetY = remember { Animatable(36f) }
    val swipeThreshold = 230f

    val currentEntry = initialDeck.getOrNull(currentIndex)
    val nextEntry = initialDeck.getOrNull(currentIndex + 1)

    // Smooth animated entrance every time a new word loads
    LaunchedEffect(currentEntry?.id, currentIndex) {
        if (currentEntry != null) {
            offsetX.snapTo(0f)
            offsetY.snapTo(0f)
            enterScale.snapTo(0.90f)
            enterAlpha.snapTo(0f)
            enterOffsetY.snapTo(34f)
            launch {
                enterScale.animateTo(
                    1f,
                    spring(dampingRatio = 0.80f, stiffness = 420f)
                )
            }
            launch {
                enterAlpha.animateTo(1f, tween(210))
            }
            launch {
                enterOffsetY.animateTo(
                    0f,
                    spring(dampingRatio = 0.82f, stiffness = 420f)
                )
            }
        }
    }

    fun commitSwipe(isKnown: Boolean) {
        if (isSwipingOut) return
        val current = initialDeck.getOrNull(currentIndex) ?: return
        isSwipingOut = true
        if (isKnown) SoundEffectsManager.playCorrect(context) else SoundEffectsManager.playWrong(context)
        scope.launch {
            val targetX = if (isKnown) 1150f else -1150f
            offsetX.animateTo(targetX, animationSpec = tween(210))
            if (isKnown) {
                onMarkKnown(current.id)
                sessionKnown++
                comboCount++
            } else {
                onMarkUnknown(current.id)
                sessionUnknown++
                comboCount = 0
            }
            isExpanded = false
            currentIndex++
            isSwipingOut = false
        }
    }

    val targetProgress = if (initialDeck.isEmpty()) 0f else currentIndex.toFloat() / initialDeck.size.toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 360f),
        label = "dynProgress"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Bar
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
                        text = "${currentIndex.coerceAtMost(initialDeck.size)} / ${initialDeck.size}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = c.inkMuted
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xFF2E9E44).copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "✓ $sessionKnown",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E9E44)
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xFFE05A47).copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "✕ $sessionUnknown",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFE05A47)
                    )
                }
            }
        }

        // Smooth Animated Progress Bar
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
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF1CB0F6), Color(0xFF58CC02))
                        )
                    )
            )
        }

        if (comboCount >= 2 && currentEntry != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                FieryComboBadge(comboCount = comboCount)
            }
        }

        if (currentEntry == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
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
                        text = "Session Complete!",
                        fontFamily = FontFamily.Serif,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Medium,
                        color = c.ink
                    )
                    Text(
                        text = "You reviewed ${initialDeck.size} words: $sessionKnown known and $sessionUnknown marked for review.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = c.inkSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    PrimaryPillButton(
                        text = if (sessionSize <= 0) "Next Words" else "Next $sessionSize Words",
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onRestart()
                        },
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
            val dragRatio = (offsetX.value / swipeThreshold).coerceIn(-1f, 1f)
            val dragAbs = abs(dragRatio)
            val isFromWrong = currentEntry.id in fromWrongIds

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                // Subtle stacked preview of the next card behind the active card
                if (nextEntry != null) {
                    val backScale = 0.92f + 0.06f * dragAbs
                    val backAlpha = 0.45f + 0.40f * dragAbs
                    val backOffsetY = (18f * (1f - dragAbs)).dp
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .offset(y = backOffsetY)
                            .graphicsLayer {
                                scaleX = backScale
                                scaleY = backScale
                                alpha = backAlpha
                            }
                            .clip(RoundedCornerShape(26.dp))
                            .background(c.bgElevated)
                            .border(1.dp, c.border, RoundedCornerShape(26.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = nextEntry.displayHeadword,
                            fontFamily = FontFamily.Serif,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Medium,
                            color = c.ink.copy(alpha = 0.55f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                    }
                }

                // Active Swipeable Card with smooth GPU-backed motion and zero-stutter size animation
                val cardBorderColor = when {
                    dragRatio > 0.16f -> Color(0xFF2E9E44).copy(alpha = dragAbs)
                    dragRatio < -0.16f -> Color(0xFFE05A47).copy(alpha = dragAbs)
                    else -> c.border
                }
                val cardInteraction = remember(currentEntry.id) { MutableInteractionSource() }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset {
                            IntOffset(
                                offsetX.value.roundToInt(),
                                (offsetY.value + enterOffsetY.value).roundToInt()
                            )
                        }
                        .graphicsLayer {
                            scaleX = enterScale.value
                            scaleY = enterScale.value
                            alpha = enterAlpha.value
                            rotationZ = (offsetX.value / 28f).coerceIn(-14f, 14f)
                            shadowElevation = if (c.isDark) 18f else 14f
                            shape = RoundedCornerShape(26.dp)
                            clip = true
                        }
                        .pointerInput(currentEntry.id) {
                            detectDragGestures(
                                onDragEnd = {
                                    when {
                                        offsetX.value > swipeThreshold -> {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            commitSwipe(isKnown = true)
                                        }
                                        offsetX.value < -swipeThreshold -> {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            commitSwipe(isKnown = false)
                                        }
                                        else -> {
                                            scope.launch {
                                                offsetX.animateTo(
                                                    0f,
                                                    spring(dampingRatio = 0.72f, stiffness = 420f)
                                                )
                                            }
                                            scope.launch {
                                                offsetY.animateTo(
                                                    0f,
                                                    spring(dampingRatio = 0.72f, stiffness = 420f)
                                                )
                                            }
                                        }
                                    }
                                },
                                onDragCancel = {
                                    scope.launch { offsetX.animateTo(0f, spring(dampingRatio = 0.75f, stiffness = 420f)) }
                                    scope.launch { offsetY.animateTo(0f, spring(dampingRatio = 0.75f, stiffness = 420f)) }
                                },
                                onDrag = { change, dragAmount ->
                                    if (!isSwipingOut) {
                                        change.consume()
                                        scope.launch {
                                            offsetX.snapTo(offsetX.value + dragAmount.x)
                                            offsetY.snapTo((offsetY.value + dragAmount.y * 0.25f).coerceIn(-60f, 60f))
                                        }
                                    }
                                }
                            )
                        }
                        .background(c.bgElevated)
                        .border(2.dp, cardBorderColor, RoundedCornerShape(26.dp))
                        .clickable(
                            interactionSource = cardInteraction,
                            indication = null
                        ) {
                            if (!isSwipingOut && abs(offsetX.value) < 18f) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                isExpanded = !isExpanded
                            }
                        }
                        .animateContentSize(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = 420f
                            )
                        )
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .alpha(if (dragRatio < -0.15f) dragAbs else 0f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFE05A47))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "UNKNOWN",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        SmallIconButton(
                            icon = Icons.Rounded.VolumeUp,
                            contentDescription = "Pronounce",
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSpeak(currentEntry.displayHeadword)
                            }
                        )

                        Box(
                            modifier = Modifier
                                .alpha(if (dragRatio > 0.15f) dragAbs else 0f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF2E9E44))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "KNOWN",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    if (isFromWrong) {
                        WrongWordReviewBadge()
                    } else {
                        Spacer(Modifier.height(4.dp))
                    }

                    Text(
                        text = currentEntry.displayHeadword,
                        fontFamily = FontFamily.Serif,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Medium,
                        color = c.ink,
                        textAlign = TextAlign.Center
                    )

                    if (!isExpanded) {
                        Row(
                            modifier = Modifier
                                .padding(top = 6.dp, bottom = 6.dp)
                                .clip(CircleShape)
                                .background(c.bgSoft)
                                .padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TouchApp,
                                contentDescription = null,
                                tint = c.inkMuted,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Tap card to reveal meaning, synonyms & example",
                                fontSize = 12.sp,
                                color = c.inkMuted
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 360.dp)
                                .verticalScroll(rememberScrollState())
                                .padding(top = 6.dp, bottom = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            HorizontalDivider(thickness = 1.dp, color = c.border)

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "MEANING",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.5.sp,
                                    color = c.inkMuted
                                )
                                val meanings = currentEntry.allMeanings
                                if (meanings.isEmpty()) {
                                    Text(
                                        text = "No meaning saved",
                                        fontSize = 14.sp,
                                        fontStyle = FontStyle.Italic,
                                        color = c.inkMuted
                                    )
                                } else {
                                    meanings.forEachIndexed { idx, m ->
                                        Text(
                                            text = if (meanings.size > 1) "${idx + 1}. $m" else m,
                                            fontSize = 15.sp,
                                            lineHeight = 22.sp,
                                            color = c.ink
                                        )
                                    }
                                }
                            }

                            if (currentEntry.synonyms.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "SYNONYMS",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.sp,
                                        letterSpacing = 0.5.sp,
                                        color = c.inkMuted
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        currentEntry.synonyms.forEach { syn ->
                                            Box(
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(c.bgSoft)
                                                    .border(1.dp, c.border, CircleShape)
                                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                            ) {
                                                Text(text = syn, fontSize = 13.sp, color = c.inkSecondary)
                                            }
                                        }
                                    }
                                }
                            }

                            if (currentEntry.example.isNotBlank()) {
                                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Text(
                                        text = "EXAMPLE",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.sp,
                                        letterSpacing = 0.5.sp,
                                        color = c.inkMuted
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(c.bgSoft)
                                            .padding(12.dp)
                                    ) {
                                        Text(
                                            text = currentEntry.example,
                                            fontSize = 14.sp,
                                            lineHeight = 20.sp,
                                            fontStyle = FontStyle.Italic,
                                            color = c.inkSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Swipe Action Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, bottom = 22.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(Color(0xFFE05A47).copy(alpha = 0.14f))
                        .border(1.5.dp, Color(0xFFE05A47).copy(alpha = 0.45f), CircleShape)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            commitSwipe(isKnown = false)
                        }
                        .padding(vertical = 14.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        tint = Color(0xFFE05A47),
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Unknown",
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFE05A47)
                    )
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(Color(0xFF2E9E44).copy(alpha = 0.14f))
                        .border(1.5.dp, Color(0xFF2E9E44).copy(alpha = 0.45f), CircleShape)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            commitSwipe(isKnown = true)
                        }
                        .padding(vertical = 14.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color(0xFF2E9E44),
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Known",
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF2E9E44)
                    )
                }
            }
        }
    }
}
