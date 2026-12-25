package com.minevra.wordbook.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private class SnowFlake(
    var xNorm: Float,
    var yNorm: Float,
    val radiusDp: Float,
    val speedNorm: Float,
    val swayAmpNorm: Float,
    val swayFreq: Float,
    val phase: Float,
    val alpha: Float,
    val isCrystal: Boolean
)

/**
 * Lightweight 60fps full-screen snowfall overlay rendered over all screens
 * whenever a dynamic Snow theme (Frost Snow or Winter Night) is active.
 * Does not intercept touch events.
 */
@Composable
fun FullScreenSnowfallOverlay(
    enabled: Boolean,
    isDarkSnowTheme: Boolean,
    modifier: Modifier = Modifier
) {
    if (!enabled) return

    val flakes = remember {
        val rng = Random(4207)
        List(58) { idx ->
            val depth = rng.nextFloat() // 0 = far, 1 = close
            SnowFlake(
                xNorm = rng.nextFloat(),
                yNorm = rng.nextFloat(),
                radiusDp = 1.6f + depth * 3.0f,
                speedNorm = 0.045f + depth * 0.095f,
                swayAmpNorm = 0.006f + rng.nextFloat() * 0.016f,
                swayFreq = 0.7f + rng.nextFloat() * 1.4f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                alpha = 0.42f + depth * 0.50f,
                isCrystal = idx % 5 == 0 && depth > 0.45f
            )
        }
    }

    var frameTick by remember { mutableIntStateOf(0) }
    var elapsedSec by remember { mutableStateOf(0f) }

    LaunchedEffect(enabled) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    elapsedSec += dt
                    for (f in flakes) {
                        f.yNorm += f.speedNorm * dt
                        if (f.yNorm > 1.04f) {
                            f.yNorm = -0.04f
                            f.xNorm = (f.xNorm + 0.37f) % 1f
                        }
                    }
                    frameTick++
                }
                lastNanos = now
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        // Read frameTick so Compose redraws smoothly each frame
        val tick = frameTick
        if (tick < 0) return@Canvas

        val w = size.width
        val h = size.height
        val flakeFill = if (isDarkSnowTheme) Color(0xFFF3F9FF) else Color(0xFFFFFFFF)
        val haloColor = if (isDarkSnowTheme) Color(0xFF93C5FD) else Color(0xFF60A5FA)

        for (f in flakes) {
            val sway = sin(elapsedSec * f.swayFreq + f.phase) * f.swayAmpNorm
            val cx = ((f.xNorm + sway + 1f) % 1f) * w
            val cy = f.yNorm * h
            val r = f.radiusDp.dp.toPx()

            // Soft icy halo so white snow reads crisply on both light and dark surfaces
            drawCircle(
                color = haloColor.copy(alpha = f.alpha * if (isDarkSnowTheme) 0.22f else 0.32f),
                radius = r * 1.65f,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = flakeFill.copy(alpha = f.alpha),
                radius = r,
                center = Offset(cx, cy)
            )

            if (f.isCrystal) {
                drawTinyCrystal(
                    center = Offset(cx, cy),
                    armLen = r * 1.6f,
                    color = flakeFill.copy(alpha = f.alpha * 0.85f),
                    strokePx = (r * 0.32f).coerceAtLeast(1f)
                )
            }
        }
    }
}

private fun DrawScope.drawTinyCrystal(
    center: Offset,
    armLen: Float,
    color: Color,
    strokePx: Float
) {
    for (i in 0 until 3) {
        val angle = (i * 60.0) * PI / 180.0
        val dx = (cos(angle) * armLen).toFloat()
        val dy = (sin(angle) * armLen).toFloat()
        drawLine(
            color = color,
            start = Offset(center.x - dx, center.y - dy),
            end = Offset(center.x + dx, center.y + dy),
            strokeWidth = strokePx,
            cap = StrokeCap.Round
        )
    }
}

private class SnowSprayParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var radius: Float,
    var life: Float
)

/**
 * Wraps any menu surface (dock, card, tile) so that when a dynamic Snow theme is active,
 * soft snow gradually accumulates along its top edge and can be pushed/swept away by dragging a finger across it.
 */
@Composable
fun SnowCapSurface(
    modifier: Modifier = Modifier,
    horizontalInset: Dp = 10.dp,
    maxSnowHeight: Dp = 12.dp,
    topOverlapOffset: Dp = (-6).dp,
    content: @Composable BoxScope.() -> Unit
) {
    val isSnow = LocalIsSnowTheme.current
    val c = LocalWordbookColors.current

    if (!isSnow) {
        Box(modifier = modifier, content = content)
        return
    }

    val haptic = LocalHapticFeedback.current
    val columnCount = 26
    // Organic target silhouette (gentle mounds, tapered edges)
    val targetProfile = remember {
        val seed = Random.nextInt(1000)
        FloatArray(columnCount) { i ->
            val u = i.toFloat() / (columnCount - 1).toFloat()
            val edgeTaper = sin(u * PI).toFloat().coerceIn(0f, 1f)
            val mound = 0.65f + 0.35f * sin(u * 3.6f * PI + seed * 0.3f).toFloat()
            (edgeTaper * mound).coerceIn(0.08f, 1f)
        }
    }
    // Start with a nice visible initial coat (~65%) and build smoothly to 100%
    val snowHeights = remember {
        FloatArray(columnCount) { i -> targetProfile[i] * 0.68f }
    }
    val sprayParticles = remember { ArrayList<SnowSprayParticle>(40) }
    var canvasWidthPx by remember { mutableStateOf(0f) }
    var frameTick by remember { mutableIntStateOf(0) }
    var lastHapticTime by remember { mutableStateOf(0L) }

    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    // Gradually accumulate snow back toward targetProfile (~14 seconds to full)
                    var anyChanged = false
                    for (i in 0 until columnCount) {
                        val target = targetProfile[i]
                        if (snowHeights[i] < target) {
                            snowHeights[i] = (snowHeights[i] + dt * 0.072f * (0.6f + 0.4f * target))
                                .coerceAtMost(target)
                            anyChanged = true
                        }
                    }
                    // Smooth slight neighbor relaxation so drifts always look soft and natural
                    for (i in 1 until columnCount - 1) {
                        val avg = (snowHeights[i - 1] + snowHeights[i] * 2f + snowHeights[i + 1]) * 0.25f
                        snowHeights[i] += (avg - snowHeights[i]) * (dt * 2.2f).coerceAtMost(0.25f)
                    }

                    // Update flung spray particles
                    if (sprayParticles.isNotEmpty()) {
                        anyChanged = true
                        val iter = sprayParticles.iterator()
                        while (iter.hasNext()) {
                            val p = iter.next()
                            p.x += p.vx * dt
                            p.y += p.vy * dt
                            p.vy += 460f * dt // gravity
                            p.vx *= 0.96f
                            p.life -= dt * 1.9f
                            if (p.life <= 0f) iter.remove()
                        }
                    }

                    if (anyChanged) {
                        frameTick++
                    }
                }
                lastNanos = now
            }
        }
    }

    Box(modifier = modifier) {
        content()

        // Interactive snow cap strip along top edge — horizontal drag sweeps snow off with particle spray!
        Canvas(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = horizontalInset)
                .offset(y = topOverlapOffset)
                .height(maxSnowHeight + 14.dp)
                .onSizeChanged { canvasWidthPx = it.width.toFloat() }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { change, dragAmount ->
                        if (canvasWidthPx <= 1f) return@detectHorizontalDragGestures
                        val touchX = change.position.x.coerceIn(0f, canvasWidthPx)
                        val normX = touchX / canvasWidthPx
                        val centerIdx = (normX * (columnCount - 1)).toInt()
                        val brushRadius = 3
                        val dir = if (dragAmount >= 0f) 1 else -1

                        var sweptAmount = 0f
                        for (i in (centerIdx - brushRadius).coerceAtLeast(0)..(centerIdx + brushRadius).coerceAtMost(columnCount - 1)) {
                            val dist = abs(i - centerIdx).toFloat() / (brushRadius + 1).toFloat()
                            val strength = (1f - dist) * (abs(dragAmount) / 14f).coerceIn(0.28f, 1f)
                            val before = snowHeights[i]
                            val removed = (before * strength * 0.88f).coerceAtMost(before)
                            snowHeights[i] = (before - removed).coerceAtLeast(0f)
                            sweptAmount += removed

                            // Push a tiny fraction forward like real snow plowing
                            val nextIdx = i + dir * 2
                            if (nextIdx in 0 until columnCount && removed > 0.04f) {
                                snowHeights[nextIdx] = (snowHeights[nextIdx] + removed * 0.14f).coerceAtMost(1.15f)
                            }
                        }

                        if (sweptAmount > 0.04f) {
                            change.consume()
                            val nowMs = System.currentTimeMillis()
                            if (nowMs - lastHapticTime > 95L) {
                                lastHapticTime = nowMs
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            // Spawn snow spray particles flying in swipe direction
                            val spawnCount = (sweptAmount * 9f).toInt().coerceIn(2, 7)
                            val baseSpeed = (dragAmount * 14f).coerceIn(-380f, 380f)
                            repeat(spawnCount) {
                                if (sprayParticles.size < 45) {
                                    sprayParticles.add(
                                        SnowSprayParticle(
                                            x = touchX + Random.nextFloat() * 16f - 8f,
                                            y = maxSnowHeight.toPx() * 0.7f,
                                            vx = baseSpeed + (Random.nextFloat() - 0.5f) * 140f,
                                            vy = -(65f + Random.nextFloat() * 145f),
                                            radius = 2.2f + Random.nextFloat() * 3.2f,
                                            life = 0.75f + Random.nextFloat() * 0.35f
                                        )
                                    )
                                }
                            }
                            frameTick++
                        }
                    }
                }
        ) {
            val tick = frameTick
            if (tick < 0) return@Canvas

            val w = size.width
            val maxH = maxSnowHeight.toPx()
            val baseY = maxH + 4.dp.toPx()

            var maxCurrent = 0f
            for (v in snowHeights) if (v > maxCurrent) maxCurrent = v

            if (maxCurrent > 0.02f) {
                val stepX = w / (columnCount - 1).toFloat()
                val path = Path().apply {
                    moveTo(0f, baseY)
                    for (i in 0 until columnCount) {
                        val x = i * stepX
                        val y = baseY - (snowHeights[i] * maxH)
                        if (i == 0) {
                            lineTo(x, y)
                        } else {
                            val prevX = (i - 1) * stepX
                            val prevY = baseY - (snowHeights[i - 1] * maxH)
                            val midX = (prevX + x) * 0.5f
                            val midY = (prevY + y) * 0.5f
                            quadraticTo(prevX, prevY, midX, midY)
                        }
                    }
                    val lastY = baseY - (snowHeights[columnCount - 1] * maxH)
                    lineTo(w, lastY)
                    lineTo(w, baseY + 2.dp.toPx())
                    // Soft organic dripping underside
                    for (i in columnCount - 1 downTo 0) {
                        val x = i * stepX
                        val drip = if (snowHeights[i] > 0.15f) (snowHeights[i] * 2.8f).dp.toPx() else 0f
                        lineTo(x, baseY + drip)
                    }
                    close()
                }

                // Subtle icy blue under-shadow so white snow stands out cleanly on light cards too
                drawPath(
                    path = path,
                    color = if (c.isDark) Color(0xFF7CC4FA).copy(alpha = 0.25f) else Color(0xFF93C5FD).copy(alpha = 0.45f)
                )

                // Crisp white snow body slightly offset upward
                val topPath = Path().apply {
                    moveTo(0f, baseY - 0.8f)
                    for (i in 0 until columnCount) {
                        val x = i * stepX
                        val y = (baseY - (snowHeights[i] * maxH)) - 1.2f
                        if (i == 0) {
                            lineTo(x, y)
                        } else {
                            val prevX = (i - 1) * stepX
                            val prevY = (baseY - (snowHeights[i - 1] * maxH)) - 1.2f
                            val midX = (prevX + x) * 0.5f
                            val midY = (prevY + y) * 0.5f
                            quadraticTo(prevX, prevY, midX, midY)
                        }
                    }
                    val lastY = (baseY - (snowHeights[columnCount - 1] * maxH)) - 1.2f
                    lineTo(w, lastY)
                    lineTo(w, baseY)
                    close()
                }
                drawPath(
                    path = topPath,
                    color = if (c.isDark) Color(0xFFF1F7FF) else Color(0xFFFFFFFF)
                )
            }

            // Draw swept snow spray particles
            for (p in sprayParticles) {
                val a = p.life.coerceIn(0f, 1f)
                drawCircle(
                    color = Color(0xFF93C5FD).copy(alpha = a * 0.40f),
                    radius = p.radius * 1.45f,
                    center = Offset(p.x, p.y)
                )
                drawCircle(
                    color = Color.White.copy(alpha = a),
                    radius = p.radius,
                    center = Offset(p.x, p.y)
                )
            }
        }
    }
}
