package com.minevra.wordbook.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minevra.wordbook.data.LearnStatsSnapshot
import com.minevra.wordbook.data.SoundEffectsManager
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Animated fiery combo badge displayed inside practice sessions whenever
 * the user gets 2 or more consecutive correct answers.
 */
@Composable
fun FieryComboBadge(
    comboCount: Int,
    modifier: Modifier = Modifier
) {
    val popScale = remember { Animatable(1f) }
    LaunchedEffect(comboCount) {
        if (comboCount >= 2) {
            popScale.snapTo(0.72f)
            popScale.animateTo(
                targetValue = 1.14f,
                animationSpec = spring(dampingRatio = 0.45f, stiffness = 650f)
            )
            popScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.65f, stiffness = 480f)
            )
        }
    }

    AnimatedVisibility(
        visible = comboCount >= 2,
        enter = fadeIn(tween(150)) + scaleIn(initialScale = 0.65f, animationSpec = spring(dampingRatio = 0.55f, stiffness = 550f)),
        exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.75f),
        modifier = modifier
    ) {
        val label = when {
            comboCount >= 10 -> "${comboCount}x UNSTOPPABLE!"
            comboCount >= 5 -> "${comboCount}x ON FIRE!"
            comboCount >= 3 -> "${comboCount}x STREAK!"
            else -> "${comboCount}x COMBO"
        }
        val gradColors = when {
            comboCount >= 8 -> listOf(Color(0xFFFF1E00), Color(0xFFFF6D00), Color(0xFFFFC400))
            comboCount >= 5 -> listOf(Color(0xFFFF4500), Color(0xFFFF8C00))
            else -> listOf(Color(0xFFFF7B00), Color(0xFFFFA800))
        }

        Row(
            modifier = Modifier
                .scale(popScale.value)
                .clip(CircleShape)
                .background(Brush.horizontalGradient(gradColors))
                .border(1.dp, Color(0xFFFFE57F).copy(alpha = 0.65f), CircleShape)
                .padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.LocalFireDepartment,
                contentDescription = null,
                tint = Color(0xFFFFF8DC),
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.5.sp,
                color = Color.White
            )
        }
    }
}

private class EmberSpark(
    var xNorm: Float,
    var yNorm: Float,
    var vx: Float,
    var vy: Float,
    var radiusDp: Float,
    var life: Float,
    val phase: Float
)

/**
 * Full-screen animated fiery streak celebration and showcase screen.
 * Opens automatically once per day when the daily streak extends (10 words/day),
 * and can also be opened anytime by tapping the flame streak pill on Learn.
 */
@Composable
fun FieryStreakScreen(
    visible: Boolean,
    stats: LearnStatsSnapshot,
    justExtended: Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    BackHandler(enabled = visible) { onDismiss() }

    val numberScale = remember { Animatable(0.55f) }
    LaunchedEffect(visible, stats.currentStreak, justExtended) {
        if (visible) {
            if (justExtended) {
                SoundEffectsManager.playCelebration(context)
            }
            numberScale.snapTo(0.55f)
            numberScale.animateTo(
                targetValue = 1.12f,
                animationSpec = spring(dampingRatio = 0.50f, stiffness = 420f)
            )
            numberScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.68f, stiffness = 360f)
            )
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(240)) + scaleIn(initialScale = 0.94f, animationSpec = spring(dampingRatio = 0.80f, stiffness = 380f)),
        exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.96f, animationSpec = tween(180))
    ) {
        val sparks = remember {
            val rng = Random(9182)
            List(38) {
                EmberSpark(
                    xNorm = 0.25f + rng.nextFloat() * 0.50f,
                    yNorm = 0.35f + rng.nextFloat() * 0.55f,
                    vx = (rng.nextFloat() - 0.5f) * 0.08f,
                    vy = -(0.12f + rng.nextFloat() * 0.26f),
                    radiusDp = 1.8f + rng.nextFloat() * 3.2f,
                    life = rng.nextFloat(),
                    phase = rng.nextFloat() * (2f * PI.toFloat())
                )
            }
        }
        var elapsed by remember { mutableStateOf(0f) }
        var tick by remember { mutableIntStateOf(0) }

        LaunchedEffect(visible) {
            var lastNanos = 0L
            while (visible) {
                withFrameNanos { now ->
                    if (lastNanos != 0L) {
                        val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                        elapsed += dt
                        for (s in sparks) {
                            s.yNorm += s.vy * dt
                            s.xNorm += (s.vx + sin(elapsed * 2.8f + s.phase) * 0.03f) * dt
                            s.life -= dt * 0.48f
                            if (s.life <= 0f || s.yNorm < 0.04f) {
                                s.xNorm = 0.32f + Random.nextFloat() * 0.36f
                                s.yNorm = 0.52f + Random.nextFloat() * 0.14f
                                s.vy = -(0.14f + Random.nextFloat() * 0.28f)
                                s.vx = (Random.nextFloat() - 0.5f) * 0.09f
                                s.life = 0.85f + Random.nextFloat() * 0.3f
                            }
                        }
                        tick++
                    }
                    lastNanos = now
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF1A0A04),
                            Color(0xFF2E1005),
                            Color(0xFF140703)
                        )
                    )
                )
        ) {
            // Ambient fiery ember particles across the screen
            Canvas(modifier = Modifier.fillMaxSize()) {
                val frame = tick
                if (frame < 0) return@Canvas
                val w = size.width
                val h = size.height

                // Warm radial furnace glow behind flame center
                val glowCenter = Offset(w * 0.5f, h * 0.36f)
                val pulse = 1f + 0.07f * sin(elapsed * 4.2f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFF6B00).copy(alpha = 0.34f),
                            Color(0xFFFF2E00).copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = glowCenter,
                        radius = w * 0.58f * pulse
                    ),
                    radius = w * 0.58f * pulse,
                    center = glowCenter
                )

                // Rising glowing sparks & embers
                for (s in sparks) {
                    val a = s.life.coerceIn(0f, 1f)
                    val cx = s.xNorm * w
                    val cy = s.yNorm * h
                    val r = s.radiusDp.dp.toPx()
                    val sparkCol = if (a > 0.55f) Color(0xFFFFD54F) else Color(0xFFFF5722)
                    drawCircle(
                        color = Color(0xFFFF6D00).copy(alpha = a * 0.32f),
                        radius = r * 2.2f,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = sparkCol.copy(alpha = a * 0.92f),
                        radius = r,
                        center = Offset(cx, cy)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Close Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFFFF6B00).copy(alpha = 0.18f))
                            .border(1.dp, Color(0xFFFF9F1C).copy(alpha = 0.35f), CircleShape)
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = if (justExtended) "STREAK EXTENDED" else "DAILY STREAK",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = Color(0xFFFFC15E)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.10f))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDismiss()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = Color(0xFFFFE5C4),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(Modifier.weight(0.6f))

                // Custom Animated Multi-Layer Fiery Flame Emblem
                AnimatedFlameEmblem(
                    elapsed = elapsed,
                    isLit = stats.currentStreak > 0 || justExtended,
                    modifier = Modifier.size(168.dp)
                )

                Spacer(Modifier.height(10.dp))

                // Big Pop-In Streak Number
                Text(
                    text = "${stats.currentStreak}",
                    fontFamily = FontFamily.Serif,
                    fontSize = 68.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFFF4DC),
                    modifier = Modifier.scale(numberScale.value)
                )

                Text(
                    text = if (stats.currentStreak == 1) "DAY STREAK" else "DAYS STREAK",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.6.sp,
                    color = Color(0xFFFF9F1C)
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    text = when {
                        justExtended -> "You're on fire! You completed today's 10-word goal and kept your flame alive."
                        stats.todayReviews >= 10 -> "Today's flame is blazing! Come back tomorrow to keep your streak growing."
                        else -> "Review ${10 - stats.todayReviews} more ${if (10 - stats.todayReviews == 1) "word" else "words"} today to ignite today's streak."
                    },
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = Color(0xFFFFE0C2).copy(alpha = 0.85f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 10.dp)
                )

                Spacer(Modifier.height(24.dp))

                // 7-Day Flame Calendar Strip
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color.White.copy(alpha = 0.07f))
                        .border(1.dp, Color(0xFFFF8C00).copy(alpha = 0.25f), RoundedCornerShape(22.dp))
                        .padding(horizontal = 14.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        stats.weeklyActivity.forEachIndexed { idx, day ->
                            val isToday = idx == stats.weeklyActivity.lastIndex
                            val completed = day.reviews >= 10
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                completed -> Brush.verticalGradient(
                                                    listOf(Color(0xFFFFB703), Color(0xFFFF4500))
                                                )
                                                else -> Brush.verticalGradient(
                                                    listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.04f))
                                                )
                                            }
                                        )
                                        .border(
                                            width = if (isToday) 1.5.dp else 1.dp,
                                            color = when {
                                                completed -> Color(0xFFFFE082)
                                                isToday -> Color(0xFFFF9F1C).copy(alpha = 0.7f)
                                                else -> Color.White.copy(alpha = 0.12f)
                                            },
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = if (completed) Color.White else Color.White.copy(alpha = 0.25f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = day.dayLabel,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.5.sp,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isToday) Color(0xFFFFC15E) else Color(0xFFFFE0C2).copy(alpha = 0.65f)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${stats.bestStreak}d",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFD54F)
                            )
                            Text(
                                text = "Best Streak",
                                fontSize = 11.sp,
                                color = Color(0xFFFFE0C2).copy(alpha = 0.65f)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${stats.todayReviews} / 10",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFF9F1C)
                            )
                            Text(
                                text = "Today's Words",
                                fontSize = 11.sp,
                                color = Color(0xFFFFE0C2).copy(alpha = 0.65f)
                            )
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                // Fiery CTA Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFFF4500), Color(0xFFFF7B00), Color(0xFFFFB703))
                            )
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDismiss()
                        }
                        .padding(vertical = 15.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (justExtended) "Keep Going!" else "Continue Learning",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun AnimatedFlameEmblem(
    elapsed: Float,
    isLit: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val base = h * 0.88f

        val sway1 = sin(elapsed * 5.2f) * w * 0.045f
        val sway2 = sin(elapsed * 7.8f + 1.1f) * w * 0.032f
        val stretch = 1f + 0.055f * sin(elapsed * 6.4f)

        val outerColors = if (isLit) {
            listOf(Color(0xFFFFD000), Color(0xFFFF6B00), Color(0xFFD92600))
        } else {
            listOf(Color(0xFF9CA3AF), Color(0xFF6B7280), Color(0xFF374151))
        }
        val midColors = if (isLit) {
            listOf(Color(0xFFFFF59D), Color(0xFFFFA000), Color(0xFFFF4500))
        } else {
            listOf(Color(0xFFD1D5DB), Color(0xFF9CA3AF), Color(0xFF4B5563))
        }
        val coreColor = if (isLit) Color(0xFFFFFDE7) else Color(0xFFE5E7EB)

        // Outer flame silhouette
        val outerPath = Path().apply {
            moveTo(cx, base)
            cubicTo(
                cx - w * 0.44f, base - h * 0.06f,
                cx - w * 0.36f, base - h * 0.52f,
                cx + sway1, base - h * 0.82f * stretch
            )
            cubicTo(
                cx + w * 0.10f + sway2, base - h * 0.56f,
                cx + w * 0.42f, base - h * 0.44f,
                cx + w * 0.36f, base - h * 0.14f
            )
            cubicTo(
                cx + w * 0.32f, base - h * 0.02f,
                cx + w * 0.16f, base,
                cx, base
            )
            close()
        }
        drawPath(
            path = outerPath,
            brush = Brush.verticalGradient(
                colors = outerColors,
                startY = base - h * 0.84f,
                endY = base
            )
        )

        // Mid vibrant flame layer
        val midPath = Path().apply {
            moveTo(cx, base - h * 0.03f)
            cubicTo(
                cx - w * 0.28f, base - h * 0.08f,
                cx - w * 0.24f, base - h * 0.40f,
                cx - sway2 * 0.8f, base - h * 0.62f * stretch
            )
            cubicTo(
                cx + w * 0.18f, base - h * 0.42f,
                cx + w * 0.28f, base - h * 0.14f,
                cx, base - h * 0.03f
            )
            close()
        }
        drawPath(
            path = midPath,
            brush = Brush.verticalGradient(
                colors = midColors,
                startY = base - h * 0.64f,
                endY = base
            )
        )

        // Bright white-gold inner core
        val corePath = Path().apply {
            moveTo(cx, base - h * 0.06f)
            cubicTo(
                cx - w * 0.14f, base - h * 0.10f,
                cx - w * 0.12f, base - h * 0.28f,
                cx + sway2 * 0.4f, base - h * 0.38f
            )
            cubicTo(
                cx + w * 0.12f, base - h * 0.26f,
                cx + w * 0.14f, base - h * 0.10f,
                cx, base - h * 0.06f
            )
            close()
        }
        drawPath(
            path = corePath,
            color = coreColor.copy(alpha = 0.92f)
        )
    }
}
