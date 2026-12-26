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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minevra.wordbook.data.DictionaryEngine
import com.minevra.wordbook.data.LearnProgressStore
import com.minevra.wordbook.data.LearnStatsSnapshot
import com.minevra.wordbook.data.PracticeSkill
import com.minevra.wordbook.data.SkillProgressStore
import com.minevra.wordbook.data.TagItem
import com.minevra.wordbook.data.WordEntry

private enum class LearnRoute {
    HUB,
    SRS_REVIEW,
    WORD_LIST,
    PRACTISE,
    KNOWN_UNKNOWN,
    STATS
}

@Composable
fun LearnPage(
    entries: List<WordEntry>,
    tags: List<TagItem>,
    knownIds: Set<String>,
    unknownIds: Set<String>,
    learnStats: LearnStatsSnapshot = LearnStatsSnapshot(),
    dictionaryEngine: DictionaryEngine,
    onSpeak: (String) -> Unit,
    onSpeakWithRate: (String, Float) -> Unit = { t, _ -> onSpeak(t) },
    onMarkKnown: (String) -> Unit,
    onMarkUnknown: (String) -> Unit,
    onClearStatus: (String) -> Unit,
    onRecordSkillResult: (String, PracticeSkill, Boolean, Int) -> Unit = { _, _, _, _ -> },
    onAddEntries: (List<WordEntry>, String) -> Unit,
    onManualEditWord: (String) -> Unit,
    onSubScreenChanged: (Boolean) -> Unit,
    onOpenStreakScreen: () -> Unit = {},
    pagerProgress: Float = 1f,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    var route by remember { mutableStateOf(LearnRoute.HUB) }

    val dueEntries = remember(entries, knownIds, unknownIds, learnStats.totalReviews) {
        LearnProgressStore.getDueEntries(context, entries)
    }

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
                dueCount = dueEntries.size,
                knownCount = entries.count { it.id in knownIds },
                unknownCount = entries.count { it.id in unknownIds },
                stats = learnStats,
                pagerProgress = pagerProgress,
                onStartSrsReview = {
                    if (dueEntries.isEmpty()) onShowToast("All caught up for today!")
                    else route = LearnRoute.SRS_REVIEW
                },
                onOpenPractise = { route = LearnRoute.PRACTISE },
                onOpenWordList = { route = LearnRoute.WORD_LIST },
                onOpenKnownUnknown = { route = LearnRoute.KNOWN_UNKNOWN },
                onOpenStats = { route = LearnRoute.STATS },
                onOpenStreak = onOpenStreakScreen
            )

            LearnRoute.SRS_REVIEW -> DynamicCardsScreen(
                entries = dueEntries,
                tags = tags,
                knownIds = knownIds,
                unknownIds = unknownIds,
                onSpeak = onSpeak,
                onMarkKnown = onMarkKnown,
                onMarkUnknown = onMarkUnknown,
                onBack = { route = LearnRoute.HUB }
            )

            LearnRoute.WORD_LIST -> VocabListsPage(
                existingEntries = entries,
                dictionaryEngine = dictionaryEngine,
                onAddEntries = onAddEntries,
                onManualEditWord = onManualEditWord,
                onShowToast = onShowToast,
                onBackToLearn = { route = LearnRoute.HUB }
            )

            LearnRoute.PRACTISE -> PractiseScreen(
                entries = entries,
                tags = tags,
                knownIds = knownIds,
                unknownIds = unknownIds,
                onSpeak = onSpeak,
                onSpeakWithRate = onSpeakWithRate,
                onMarkKnown = onMarkKnown,
                onMarkUnknown = onMarkUnknown,
                onRecordSkillResult = onRecordSkillResult,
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

            LearnRoute.STATS -> LearnStatsScreen(
                totalWords = entries.size,
                knownCount = entries.count { it.id in knownIds },
                unknownCount = entries.count { it.id in unknownIds },
                dueCount = dueEntries.size,
                stats = learnStats,
                onBack = { route = LearnRoute.HUB }
            )
        }
    }
}

@Composable
private fun LearnHubScreen(
    totalWords: Int,
    dueCount: Int,
    knownCount: Int,
    unknownCount: Int,
    stats: LearnStatsSnapshot,
    pagerProgress: Float = 1f,
    onStartSrsReview: () -> Unit,
    onOpenPractise: () -> Unit,
    onOpenWordList: () -> Unit,
    onOpenKnownUnknown: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenStreak: () -> Unit = {}
) {
    val c = LocalWordbookColors.current
    val haptic = LocalHapticFeedback.current

    val goalProgress = (stats.todayXp.toFloat() / stats.dailyXpGoal.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val animatedGoal by animateFloatAsState(
        targetValue = goalProgress,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 360f),
        label = "dailyGoalProgress"
    )
    val morphOffset = ((1f - pagerProgress.coerceIn(0f, 1f)) * 28f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Row: "Minevra Learn" matching "Minevra Wordbook" with horizontal swipe morph
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f).padding(end = 6.dp)
                ) {
                    Text(
                        text = "Minevra",
                        fontFamily = LocalHeadwordFontFamily.current,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Medium,
                        color = c.ink,
                        letterSpacing = (-0.4).sp,
                        maxLines = 1
                    )
                    Text(
                        text = "Learn",
                        fontFamily = LocalHeadwordFontFamily.current,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Medium,
                        color = c.accent,
                        letterSpacing = (-0.4).sp,
                        maxLines = 1,
                        modifier = Modifier
                            .alpha(pagerProgress.coerceIn(0.25f, 1f))
                            .padding(start = morphOffset.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatBadgePill(
                        icon = Icons.Rounded.LocalFireDepartment,
                        text = "${stats.currentStreak}d",
                        tint = Color(0xFFFF7B00),
                        onClick = onOpenStreak
                    )
                    StatBadgePill(
                        icon = Icons.Rounded.Bolt,
                        text = "${stats.totalXp} XP",
                        tint = Color(0xFF58CC02),
                        onClick = onOpenStats
                    )
                }
            }

            // Hero Dashboard Card: Daily XP Goal + Today's SRS Review CTA
            SnowCapSurface(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                maxSnowHeight = 14.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .ambientGlow(c.glowPrimary, cornerRadius = 24.dp, blurRadius = 20.dp, offsetY = 4.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(c.bgElevated.copy(alpha = 0.94f))
                        .border(1.dp, c.border, RoundedCornerShape(24.dp))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "DAILY GOAL",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                letterSpacing = 0.6.sp,
                                color = c.inkMuted
                            )
                            Text(
                                text = "${stats.todayXp} / ${stats.dailyXpGoal} XP today",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = c.ink
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0xFF58CC02).copy(alpha = 0.14f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${(goalProgress * 100).toInt()}%",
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
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(c.bgSoft)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedGoal)
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(Brush.horizontalGradient(listOf(Color(0xFF3B82F6), Color(0xFF58CC02))))
                        )
                    }

                    // Today's SRS Review Primary CTA
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.linearGradient(listOf(Color(0xFF4F46E5), Color(0xFF7C3AED))))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onStartSrsReview()
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.20f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Today's Review",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = if (dueCount > 0) "$dueCount words ready for review"
                                    else "All caught up! Great job",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.88f)
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Start review",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Bento Grid Row 1: Practise (5 modes) + Word Lists
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BentoLearnTile(
                    title = "Practise",
                    subtitle = "5 interactive modes",
                    badge = "ALL DRILLS",
                    icon = Icons.Rounded.FitnessCenter,
                    accent = Color(0xFF9B5DE5),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenPractise()
                    },
                    modifier = Modifier.weight(1f)
                )
                BentoLearnTile(
                    title = "Word Lists",
                    subtitle = "Curated GitHub sets",
                    badge = "EXPLORE",
                    icon = Icons.Rounded.LibraryBooks,
                    accent = Color(0xFF58CC02),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenWordList()
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            // Bento Grid Row 2: Known & Unknown + Stats & Insights
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BentoLearnTile(
                    title = "Mastery",
                    subtitle = "$knownCount known · $unknownCount review",
                    badge = "$totalWords TOTAL",
                    icon = Icons.Rounded.CheckCircle,
                    accent = Color(0xFF1CB0F6),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenKnownUnknown()
                    },
                    modifier = Modifier.weight(1f)
                )
                BentoLearnTile(
                    title = "Statistics",
                    subtitle = "7-day chart & streak",
                    badge = "INSIGHTS",
                    icon = Icons.Rounded.BarChart,
                    accent = Color(0xFFFF9F1C),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenStats()
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun StatBadgePill(
    icon: ImageVector,
    text: String,
    tint: Color,
    onClick: () -> Unit
) {
    val c = LocalWordbookColors.current
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(c.bgElevated.copy(alpha = 0.92f))
            .border(1.dp, c.border, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = text,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = c.ink
        )
    }
}

@Composable
private fun BentoLearnTile(
    title: String,
    subtitle: String,
    badge: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalWordbookColors.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 520f),
        label = "bentoScale"
    )

    SnowCapSurface(
        modifier = modifier.scale(scale),
        cornerRadius = 22.dp,
        maxSnowHeight = 12.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .ambientGlow(c.glowSubtle, cornerRadius = 22.dp, blurRadius = 14.dp, offsetY = 3.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(c.bgElevated.copy(alpha = 0.95f))
                .border(1.dp, c.border, RoundedCornerShape(22.dp))
                .clickable(interactionSource = interaction, indication = null, onClick = onClick)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = c.inkMuted,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = badge,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    color = accent
                )
                Text(
                    text = title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = c.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = c.inkSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/* ===================== STATS & WEEKLY CHART SCREEN ===================== */

@Composable
private fun LearnStatsScreen(
    totalWords: Int,
    knownCount: Int,
    unknownCount: Int,
    dueCount: Int,
    stats: LearnStatsSnapshot,
    onBack: () -> Unit
) {
    val c = LocalWordbookColors.current
    val unseenCount = (totalWords - knownCount - unknownCount).coerceAtLeast(0)
    val maxDayXp = (stats.weeklyActivity.maxOfOrNull { it.xp } ?: 0).coerceAtLeast(stats.dailyXpGoal).coerceAtLeast(20)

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
            Column {
                Text(
                    text = "Statistics",
                    fontFamily = FontFamily.Serif,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Medium,
                    color = c.ink
                )
                Text(
                    text = "Streak, XP & mastery overview",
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
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top 2x2 Summary Metrics
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricBox("Current Streak", "${stats.currentStreak} days", Color(0xFFFF7B00), Modifier.weight(1f))
                MetricBox("Best Streak", "${stats.bestStreak} days", Color(0xFF9B5DE5), Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricBox("Total XP", "${stats.totalXp} XP", Color(0xFF58CC02), Modifier.weight(1f))
                MetricBox("Due Today", "$dueCount words", Color(0xFF1CB0F6), Modifier.weight(1f))
            }

            // 7-Day XP Activity Bar Chart
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(c.bgElevated)
                    .border(1.dp, c.border, RoundedCornerShape(20.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "LAST 7 DAYS (XP)",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.5.sp,
                    letterSpacing = 0.6.sp,
                    color = c.inkMuted
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    stats.weeklyActivity.forEach { day ->
                        val ratio = (day.xp.toFloat() / maxDayXp.toFloat()).coerceIn(0f, 1f)
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            Text(
                                text = if (day.xp > 0) "${day.xp}" else "",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.5.sp,
                                color = c.inkMuted
                            )
                            Spacer(Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .width(22.dp)
                                    .height((ratio * 84f).coerceAtLeast(6f).dp)
                                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                    .background(if (day.xp >= stats.dailyXpGoal) Color(0xFF58CC02) else c.accent)
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = day.dayLabel,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.5.sp,
                                color = c.inkSecondary
                            )
                        }
                    }
                }
            }

            // Mastery Ratio Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(c.bgElevated)
                    .border(1.dp, c.border, RoundedCornerShape(20.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "VOCABULARY MASTERY",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.5.sp,
                    letterSpacing = 0.6.sp,
                    color = c.inkMuted
                )
                val safeTotal = totalWords.coerceAtLeast(1).toFloat()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(c.bgSoft)
                ) {
                    if (knownCount > 0) {
                        Box(
                            modifier = Modifier
                                .weight(knownCount / safeTotal)
                                .height(10.dp)
                                .background(Color(0xFF2E9E44))
                        )
                    }
                    if (unknownCount > 0) {
                        Box(
                            modifier = Modifier
                                .weight(unknownCount / safeTotal)
                                .height(10.dp)
                                .background(Color(0xFFE05A47))
                        )
                    }
                    if (unseenCount > 0) {
                        Box(
                            modifier = Modifier
                                .weight(unseenCount / safeTotal)
                                .height(10.dp)
                                .background(c.borderStrong)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Known: $knownCount", fontSize = 12.sp, color = Color(0xFF2E9E44), fontWeight = FontWeight.Medium)
                    Text("Review: $unknownCount", fontSize = 12.sp, color = Color(0xFFE05A47), fontWeight = FontWeight.Medium)
                    Text("Unseen: $unseenCount", fontSize = 12.sp, color = c.inkMuted)
                }
            }
        }
    }
}

@Composable
private fun MetricBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val c = LocalWordbookColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(c.bgElevated)
            .border(1.dp, c.border, RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label.uppercase(),
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            color = c.inkMuted
        )
        Text(
            text = value,
            fontFamily = FontFamily.Serif,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = accent
        )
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
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var selectedSkill by remember { mutableStateOf(PracticeSkill.VOCAB) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var refreshNonce by remember { mutableIntStateOf(0) }

    val activeKnownIds = remember(selectedSkill, knownIds, refreshNonce) {
        if (selectedSkill == PracticeSkill.VOCAB) knownIds
        else SkillProgressStore.loadKnownIds(context, selectedSkill)
    }
    val activeUnknownIds = remember(selectedSkill, unknownIds, refreshNonce) {
        if (selectedSkill == PracticeSkill.VOCAB) unknownIds
        else SkillProgressStore.loadUnknownIds(context, selectedSkill)
    }

    val knownEntries = remember(entries, activeKnownIds) {
        entries.filter { it.id in activeKnownIds }
    }
    val unknownEntries = remember(entries, activeUnknownIds) {
        entries.filter { it.id in activeUnknownIds }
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
                .padding(start = 12.dp, end = 18.dp, top = 10.dp, bottom = 8.dp),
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
                    text = "Mastery",
                    fontFamily = FontFamily.Serif,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Medium,
                    color = c.ink
                )
                Text(
                    text = "${selectedSkill.label} · ${knownEntries.size} known · ${unknownEntries.size} review",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = c.inkMuted
                )
            }
        }

        // 4-category skill selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PracticeSkill.entries.forEach { skill ->
                val active = skill == selectedSkill
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (active) c.accent else c.bgSoft)
                        .border(1.dp, if (active) c.accent else c.border, CircleShape)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedSkill = skill
                        }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = skill.label,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (active) c.accentInk else c.inkSecondary
                    )
                }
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
                label = "Review (${unknownEntries.size})",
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
                        text = if (selectedTab == 0) "No known ${selectedSkill.label.lowercase()} words yet"
                        else "No ${selectedSkill.label.lowercase()} review words yet",
                        fontFamily = FontFamily.Serif,
                        fontSize = 20.sp,
                        color = c.ink,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Practice ${selectedSkill.label.lowercase()} drills to track your mastery separately from other skills.",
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
                items(items = shownEntries, key = { "${selectedSkill.name}_${it.id}" }) { entry ->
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
                                contentDescription = if (selectedTab == 0) "Move to Review" else "Move to Known",
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    if (selectedSkill == PracticeSkill.VOCAB) {
                                        if (selectedTab == 0) onMarkUnknown(entry.id)
                                        else onMarkKnown(entry.id)
                                    } else {
                                        SkillProgressStore.recordSkillResult(
                                            context = context,
                                            entryId = entry.id,
                                            skill = selectedSkill,
                                            isCorrect = selectedTab != 0
                                        )
                                        refreshNonce++
                                    }
                                }
                            )
                            SmallIconButton(
                                icon = Icons.Rounded.Close,
                                contentDescription = "Remove from list",
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    if (selectedSkill == PracticeSkill.VOCAB) {
                                        onClearStatus(entry.id)
                                    } else {
                                        SkillProgressStore.clearSkillStatus(context, entry.id, selectedSkill)
                                        refreshNonce++
                                    }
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
