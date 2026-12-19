package com.minevra.wordbook.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.SwapHoriz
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minevra.wordbook.data.DictionaryEngine
import com.minevra.wordbook.data.TagItem
import com.minevra.wordbook.data.WordEntry

private enum class LearnRoute {
    HUB,
    WORD_LIST,
    DYNAMIC_CARDS,
    PRACTISE,
    KNOWN_UNKNOWN
}

@Composable
fun LearnPage(
    entries: List<WordEntry>,
    tags: List<TagItem>,
    knownIds: Set<String>,
    unknownIds: Set<String>,
    dictionaryEngine: DictionaryEngine,
    onSpeak: (String) -> Unit,
    onMarkKnown: (String) -> Unit,
    onMarkUnknown: (String) -> Unit,
    onClearStatus: (String) -> Unit,
    onAddEntries: (List<WordEntry>, String) -> Unit,
    onManualEditWord: (String) -> Unit,
    onSubScreenChanged: (Boolean) -> Unit,
    pagerProgress: Float = 1f,
    onShowToast: (String) -> Unit
) {
    var route by remember { mutableStateOf(LearnRoute.HUB) }

    LaunchedEffect(route) {
        onSubScreenChanged(route != LearnRoute.HUB)
    }

    BackHandler(enabled = route != LearnRoute.HUB) {
        route = LearnRoute.HUB
    }

    AnimatedContent(
        targetState = route,
        transitionSpec = {
            if (targetState != LearnRoute.HUB) {
                (fadeIn(tween(220)) + slideInHorizontally(
                    initialOffsetX = { it / 6 },
                    animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 460f)
                )) togetherWith (fadeOut(tween(160)) + scaleOut(targetScale = 0.97f, animationSpec = tween(160)))
            } else {
                (fadeIn(tween(200)) + scaleIn(initialScale = 0.97f, animationSpec = tween(200))) togetherWith
                    (fadeOut(tween(160)) + slideOutHorizontally(
                        targetOffsetX = { it / 6 },
                        animationSpec = tween(160)
                    ))
            }
        },
        label = "learnRoute"
    ) { currentRoute ->
        when (currentRoute) {
            LearnRoute.HUB -> LearnHubScreen(
                totalWords = entries.size,
                knownCount = entries.count { it.id in knownIds },
                unknownCount = entries.count { it.id in unknownIds },
                onOpenWordList = { route = LearnRoute.WORD_LIST },
                onOpenDynamicCards = { route = LearnRoute.DYNAMIC_CARDS },
                onOpenPractise = { route = LearnRoute.PRACTISE },
                pagerProgress = pagerProgress,
                onOpenKnownUnknown = { route = LearnRoute.KNOWN_UNKNOWN }
            )

            LearnRoute.WORD_LIST -> VocabListsPage(
                existingEntries = entries,
                dictionaryEngine = dictionaryEngine,
                onAddEntries = onAddEntries,
                onManualEditWord = onManualEditWord,
                onShowToast = onShowToast,
                onBackToLearn = { route = LearnRoute.HUB }
            )

            LearnRoute.DYNAMIC_CARDS -> DynamicCardsScreen(
                entries = entries,
                tags = tags,
                knownIds = knownIds,
                unknownIds = unknownIds,
                onSpeak = onSpeak,
                onMarkKnown = onMarkKnown,
                onMarkUnknown = onMarkUnknown,
                onBack = { route = LearnRoute.HUB }
            )

            LearnRoute.PRACTISE -> PractiseScreen(
                entries = entries,
                tags = tags,
                knownIds = knownIds,
                unknownIds = unknownIds,
                onSpeak = onSpeak,
                onMarkKnown = onMarkKnown,
                onMarkUnknown = onMarkUnknown,
                onShowToast = onShowToast,
                onBack = { route = LearnRoute.HUB }
            )

            LearnRoute.KNOWN_UNKNOWN -> KnownUnknownScreen(
                entries = entries,
                knownIds = knownIds,
                unknownIds = unknownIds,
                onSpeak = onSpeak,
                onMarkKnown = onMarkKnown,
                onMarkUnknown = onMarkUnknown,
                onClearStatus = onClearStatus,
                onBack = { route = LearnRoute.HUB }
            )
        }
    }
}

@Composable
private fun LearnHubScreen(
    totalWords: Int,
    knownCount: Int,
    unknownCount: Int,
    onOpenWordList: () -> Unit,
    onOpenDynamicCards: () -> Unit,
    onOpenPractise: () -> Unit,
    pagerProgress: Float = 1f,
    onOpenKnownUnknown: () -> Unit
) {
    val c = LocalWordbookColors.current
    val haptic = LocalHapticFeedback.current

    // Rich blue-indigo-purple glowing background
    val baseVerticalGradient = if (c.isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF16133A),
                Color(0xFF1A1742),
                Color(0xFF131324),
                c.bg
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFE0E7FF),
                Color(0xFFEDE9FE),
                Color(0xFFF5F3FF),
                c.bg
            )
        )
    }

    val topBlueGlow = Brush.radialGradient(
        colors = listOf(
            if (c.isDark) Color(0xFF3B82F6).copy(alpha = 0.42f) else Color(0xFF60A5FA).copy(alpha = 0.40f),
            Color.Transparent
        ),
        center = Offset(220f, 160f),
        radius = 760f
    )

    val topPurpleGlow = Brush.radialGradient(
        colors = listOf(
            if (c.isDark) Color(0xFF9333EA).copy(alpha = 0.44f) else Color(0xFFA855F7).copy(alpha = 0.34f),
            Color.Transparent
        ),
        center = Offset(880f, 340f),
        radius = 820f
    )

    val midIndigoGlow = Brush.radialGradient(
        colors = listOf(
            if (c.isDark) Color(0xFF4F46E5).copy(alpha = 0.28f) else Color(0xFF818CF8).copy(alpha = 0.24f),
            Color.Transparent
        ),
        center = Offset(520f, 1100f),
        radius = 900f
    )

    val targetGlowAlpha = if (pagerProgress > 0.72f) 1f else 0f
    val glowAlpha by animateFloatAsState(
        targetValue = targetGlowAlpha,
        animationSpec = tween(durationMillis = 260),
        label = "learnGlowAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .alpha(glowAlpha)
                .background(baseVerticalGradient)
                .background(topBlueGlow)
                .background(topPurpleGlow)
                .background(midIndigoGlow)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 104.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Liquid Glass Handwriting "Learn" Header (high readability)
            Box(
                modifier = Modifier
                    .padding(top = 6.dp, bottom = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                // Soft blue-purple halo behind the liquid glass capsule
                Box(
                    modifier = Modifier
                        .width(220.dp)
                        .height(74.dp)
                        .blur(26.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF3B82F6).copy(alpha = if (c.isDark) 0.55f else 0.38f),
                                    Color(0xFF9333EA).copy(alpha = if (c.isDark) 0.55f else 0.38f)
                                )
                            )
                        )
                )

                // Liquid glass translucent pill surface with specular border
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(32.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = if (c.isDark) {
                                    listOf(
                                        Color.White.copy(alpha = 0.18f),
                                        Color(0xFF818CF8).copy(alpha = 0.10f),
                                        Color.White.copy(alpha = 0.06f)
                                    )
                                } else {
                                    listOf(
                                        Color.White.copy(alpha = 0.72f),
                                        Color(0xFFE0E7FF).copy(alpha = 0.48f),
                                        Color.White.copy(alpha = 0.56f)
                                    )
                                }
                            )
                        )
                        .border(
                            width = 1.4.dp,
                            brush = Brush.verticalGradient(
                                colors = if (c.isDark) {
                                    listOf(
                                        Color.White.copy(alpha = 0.45f),
                                        Color(0xFFC084FC).copy(alpha = 0.22f),
                                        Color.White.copy(alpha = 0.12f)
                                    )
                                } else {
                                    listOf(
                                        Color.White.copy(alpha = 0.95f),
                                        Color(0xFF818CF8).copy(alpha = 0.38f),
                                        Color.White.copy(alpha = 0.65f)
                                    )
                                }
                            ),
                            shape = RoundedCornerShape(32.dp)
                        )
                        .padding(horizontal = 36.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Subtle glass depth glow under handwriting text
                    Text(
                        text = "Learn",
                        style = TextStyle(
                            fontFamily = FontFamily.Cursive,
                            fontSize = 54.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp
                        ),
                        color = if (c.isDark) Color(0xFF60A5FA).copy(alpha = 0.55f) else Color(0xFF4F46E5).copy(alpha = 0.26f),
                        modifier = Modifier.blur(8.dp)
                    )
                    // High-readability liquid glass translucent handwriting text
                    Text(
                        text = "Learn",
                        style = TextStyle(
                            fontFamily = FontFamily.Cursive,
                            fontSize = 54.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp,
                            brush = Brush.linearGradient(
                                colors = if (c.isDark) {
                                    listOf(
                                        Color.White.copy(alpha = 0.94f),
                                        Color(0xFFE0E7FF).copy(alpha = 0.84f),
                                        Color(0xFFF3E8FF).copy(alpha = 0.90f)
                                    )
                                } else {
                                    listOf(
                                        Color(0xFF1E1B4B).copy(alpha = 0.90f),
                                        Color(0xFF3730A3).copy(alpha = 0.84f),
                                        Color(0xFF581C87).copy(alpha = 0.88f)
                                    )
                                }
                            )
                        )
                    )
                }
            }

            DuolingoActionCard(
                title = "Word List",
                subtitle = "Browse curated GitHub vocabulary lists & add words",
                badgeText = "EXPLORE",
                icon = Icons.Rounded.LibraryBooks,
                topColor = Color(0xFF58CC02),
                bottomColor = Color(0xFF46A302),
                depthColor = Color(0xFF3A8700),
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOpenWordList()
                }
            )

            DuolingoActionCard(
                title = "Dynamic Cards",
                subtitle = "Smart 20-word sessions · Swipe right (known) or left",
                badgeText = "$totalWords WORDS",
                icon = Icons.Rounded.Style,
                topColor = Color(0xFF1CB0F6),
                bottomColor = Color(0xFF0096C7),
                depthColor = Color(0xFF0077B6),
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOpenDynamicCards()
                }
            )

            DuolingoActionCard(
                title = "Practise",
                subtitle = "Dynamic Cards, Blanks, Forms, Listening & Spelling",
                badgeText = "5 MODES",
                icon = Icons.Rounded.FitnessCenter,
                topColor = Color(0xFFCE82FF),
                bottomColor = Color(0xFF9B5DE5),
                depthColor = Color(0xFF7B2CBF),
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOpenPractise()
                }
            )

            DuolingoActionCard(
                title = "Known & Unknown",
                subtitle = "$knownCount known · $unknownCount need review",
                badgeText = "PROGRESS",
                icon = Icons.Rounded.CheckCircle,
                topColor = Color(0xFFFFB703),
                bottomColor = Color(0xFFFB8500),
                depthColor = Color(0xFFD66A00),
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOpenKnownUnknown()
                }
            )
        }
        }
    }
}

@Composable
private fun DuolingoActionCard(
    title: String,
    subtitle: String,
    badgeText: String,
    icon: ImageVector,
    topColor: Color,
    bottomColor: Color,
    depthColor: Color,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 520f),
        label = "duoCardScale"
    )
    val pressOffsetY by animateFloatAsState(
        targetValue = if (pressed) 4f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 620f),
        label = "duoCardPressY"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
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
                .background(
                    Brush.linearGradient(
                        colors = listOf(topColor, bottomColor)
                    )
                )
                .padding(horizontal = 18.dp, vertical = 18.dp),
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

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.16f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = badgeText,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.95f)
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
                    lineHeight = 17.sp,
                    color = Color.White.copy(alpha = 0.90f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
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

@Composable
private fun KnownUnknownScreen(
    entries: List<WordEntry>,
    knownIds: Set<String>,
    unknownIds: Set<String>,
    onSpeak: (String) -> Unit,
    onMarkKnown: (String) -> Unit,
    onMarkUnknown: (String) -> Unit,
    onClearStatus: (String) -> Unit,
    onBack: () -> Unit
) {
    val c = LocalWordbookColors.current
    val haptic = LocalHapticFeedback.current
    var selectedTab by remember { mutableIntStateOf(0) }

    val knownEntries = remember(entries, knownIds) {
        entries.filter { it.id in knownIds }
    }
    val unknownEntries = remember(entries, unknownIds) {
        entries.filter { it.id in unknownIds }
    }
    val shownEntries = if (selectedTab == 0) knownEntries else unknownEntries

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .statusBarsPadding()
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
                    text = "Known & Unknown",
                    fontFamily = FontFamily.Serif,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Medium,
                    color = c.ink
                )
                Text(
                    text = "${knownEntries.size} known · ${unknownEntries.size} unknown",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = c.inkMuted
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(c.bgSoft)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StatusTabButton(
                label = "Known (${knownEntries.size})",
                icon = Icons.Rounded.CheckCircle,
                selected = selectedTab == 0,
                activeColor = Color(0xFF2E9E44),
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    selectedTab = 0
                },
                modifier = Modifier.weight(1f)
            )
            StatusTabButton(
                label = "Unknown (${unknownEntries.size})",
                icon = Icons.Rounded.HelpOutline,
                selected = selectedTab == 1,
                activeColor = Color(0xFFE05A47),
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    selectedTab = 1
                },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(6.dp))
        HorizontalDivider(thickness = 1.dp, color = c.border)

        if (shownEntries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 28.dp, vertical = 56.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (selectedTab == 0) "No known words yet" else "No unknown words yet",
                        fontFamily = FontFamily.Serif,
                        fontSize = 20.sp,
                        color = c.ink
                    )
                    Text(
                        text = "Swipe cards in Dynamic Cards to track which words you know and which need more practice.",
                        fontSize = 13.5.sp,
                        lineHeight = 20.sp,
                        color = c.inkMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(items = shownEntries, key = { it.id }) { entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(c.bgElevated)
                            .border(1.dp, c.border, RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f).padding(end = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = entry.displayHeadword,
                                fontFamily = FontFamily.Serif,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Medium,
                                color = c.ink
                            )
                            if (entry.primaryMeaning.isNotBlank()) {
                                Text(
                                    text = entry.primaryMeaning,
                                    fontSize = 13.sp,
                                    color = c.inkSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SmallIconButton(
                                icon = Icons.Rounded.VolumeUp,
                                contentDescription = "Pronounce",
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSpeak(entry.displayHeadword)
                                }
                            )
                            SmallIconButton(
                                icon = Icons.Rounded.SwapHoriz,
                                contentDescription = if (selectedTab == 0) "Move to Unknown" else "Move to Known",
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    if (selectedTab == 0) onMarkUnknown(entry.id)
                                    else onMarkKnown(entry.id)
                                }
                            )
                            SmallIconButton(
                                icon = Icons.Rounded.Close,
                                contentDescription = "Remove from list",
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onClearStatus(entry.id)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusTabButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalWordbookColors.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) activeColor else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) Color.White else c.inkSecondary,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) Color.White else c.inkSecondary,
            maxLines = 1
        )
    }
}
