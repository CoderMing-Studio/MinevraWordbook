package com.minevra.wordbook.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.pow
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
    val alpha: Float
)

/**
 * Clean, subtle 60fps full-screen snowfall overlay rendered over all screens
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
        List(44) {
            val depth = rng.nextFloat() // 0 = far, 1 = close
            SnowFlake(
                xNorm = rng.nextFloat(),
                yNorm = rng.nextFloat(),
                radiusDp = 1.0f + depth * 1.6f,
                speedNorm = 0.035f + depth * 0.075f,
                swayAmpNorm = 0.005f + rng.nextFloat() * 0.012f,
                swayFreq = 0.6f + rng.nextFloat() * 1.2f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                alpha = 0.30f + depth * 0.50f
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
        val tick = frameTick
        if (tick < 0) return@Canvas

        val w = size.width
        val h = size.height
        val flakeFill = if (isDarkSnowTheme) Color(0xFFEAF3FF) else Color(0xFFFFFFFF)
        val haloColor = if (isDarkSnowTheme) Color(0xFF93C5FD) else Color(0xFF60A5FA)

        for (f in flakes) {
            val sway = sin(elapsedSec * f.swayFreq + f.phase) * f.swayAmpNorm
            val cx = ((f.xNorm + sway + 1f) % 1f) * w
            val cy = f.yNorm * h
            val r = f.radiusDp.dp.toPx()

            if (!isDarkSnowTheme) {
                drawCircle(
                    color = haloColor.copy(alpha = f.alpha * 0.25f),
                    radius = r * 1.45f,
                    center = Offset(cx, cy)
                )
            }
            drawCircle(
                color = flakeFill.copy(alpha = f.alpha),
                radius = r,
                center = Offset(cx, cy)
            )
        }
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
 * a soft, pillowy Claude-style snow drift gradually accumulates along its top rounded edge
 * and can be pushed/swept away by dragging a finger across it.
 *
 * Uses matchParentSize() so it NEVER alters the wrapped child's size or alignment.
 */
@Composable
fun SnowCapSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    maxSnowHeight: Dp = 15.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val isSnow = LocalIsSnowTheme.current
    val c = LocalWordbookColors.current

    if (!isSnow) {
        Box(modifier = modifier, contentAlignment = Alignment.Center, content = content)
        return
    }

    val haptic = LocalHapticFeedback.current
    val columnCount = 30
    // Smooth, pillowy target drift profile (full across the top, gently rounded at the ends)
    val targetProfile = remember {
        val seed = Random.nextInt(1000)
        FloatArray(columnCount) { i ->
            val u = i.toFloat() / (columnCount - 1).toFloat()
            // Broad flat-ish plateau with soft rounded shoulders like real settled snow
            val edgeTaper = sin(u * PI).toFloat().coerceIn(0f, 1f).pow(0.38f)
            val gentleWave = 0.86f + 0.14f * sin(u * 2.8f * PI + seed * 0.4f).toFloat()
            (edgeTaper * gentleWave).coerceIn(0.05f, 1f)
        }
    }
    // Start with a lush visible coat (~75%) and accumulate smoothly to 100%
    val snowHeights = remember {
        FloatArray(columnCount) { i -> targetProfile[i] * 0.78f }
    }
    val sprayParticles = remember { ArrayList<SnowSprayParticle>(40) }
    var boxWidthPx by remember { mutableStateOf(0f) }
    var frameTick by remember { mutableIntStateOf(0) }
    var lastHapticTime by remember { mutableStateOf(0L) }

    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    var anyChanged = false
                    for (i in 0 until columnCount) {
                        val target = targetProfile[i]
                        if (snowHeights[i] < target) {
                            snowHeights[i] = (snowHeights[i] + dt * 0.075f * (0.6f + 0.4f * target))
                                .coerceAtMost(target)
                            anyChanged = true
                        }
                    }
                    // Gentle neighbor smoothing so drifts stay pillowy
                    for (i in 1 until columnCount - 1) {
                        val avg = (snowHeights[i - 1] + snowHeights[i] * 2f + snowHeights[i + 1]) * 0.25f
                        snowHeights[i] += (avg - snowHeights[i]) * (dt * 2.4f).coerceAtMost(0.25f)
                    }

                    if (sprayParticles.isNotEmpty()) {
                        anyChanged = true
                        val iter = sprayParticles.iterator()
                        while (iter.hasNext()) {
                            val p = iter.next()
                            p.x += p.vx * dt
                            p.y += p.vy * dt
                            p.vy += 440f * dt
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

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        content()

        // Overlay matched strictly to parent bounds — never expands wrap-content docks!
        Canvas(
            modifier = Modifier
                .matchParentSize()
                .onSizeChanged { boxWidthPx = it.width.toFloat() }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { change, dragAmount ->
                        if (boxWidthPx <= 1f) return@detectHorizontalDragGestures
                        // Only sweep when dragging near the top snow drift area
                        val maxTouchY = maxSnowHeight.toPx() + 26.dp.toPx()
                        if (change.position.y > maxTouchY) return@detectHorizontalDragGestures

                        val touchX = change.position.x.coerceIn(0f, boxWidthPx)
                        val normX = touchX / boxWidthPx
                        val centerIdx = (normX * (columnCount - 1)).toInt()
                        val brushRadius = 3
                        val dir = if (dragAmount >= 0f) 1 else -1

                        var sweptAmount = 0f
                        for (i in (centerIdx - brushRadius).coerceAtLeast(0)..(centerIdx + brushRadius).coerceAtMost(columnCount - 1)) {
                            val dist = abs(i - centerIdx).toFloat() / (brushRadius + 1).toFloat()
                            val strength = (1f - dist) * (abs(dragAmount) / 14f).coerceIn(0.30f, 1f)
                            val before = snowHeights[i]
                            val removed = (before * strength * 0.88f).coerceAtMost(before)
                            snowHeights[i] = (before - removed).coerceAtLeast(0f)
                            sweptAmount += removed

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
                            val spawnCount = (sweptAmount * 9f).toInt().coerceIn(2, 7)
                            val baseSpeed = (dragAmount * 14f).coerceIn(-360f, 360f)
                            repeat(spawnCount) {
                                if (sprayParticles.size < 45) {
                                    sprayParticles.add(
                                        SnowSprayParticle(
                                            x = touchX + Random.nextFloat() * 14f - 7f,
                                            y = -2f,
                                            vx = baseSpeed + (Random.nextFloat() - 0.5f) * 130f,
                                            vy = -(60f + Random.nextFloat() * 130f),
                                            radius = 2.0f + Random.nextFloat() * 2.8f,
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
            if (w <= 4f) return@Canvas

            var maxCurrent = 0f
            for (v in snowHeights) if (v > maxCurrent) maxCurrent = v

            if (maxCurrent > 0.02f) {
                val maxH = maxSnowHeight.toPx()
                val cr = cornerRadius.toPx().coerceAtMost(w * 0.25f)
                val insetX = (cr * 0.18f).coerceAtLeast(2.dp.toPx())
                val usableW = (w - insetX * 2f).coerceAtLeast(1f)
                val stepX = usableW / (columnCount - 1).toFloat()

                // Curved underside that hugs the rounded top corners of the card/dock (Claude-style)
                fun bottomYAt(x: Float): Float {
                    val leftDist = x - insetX
                    val rightDist = (w - insetX) - x
                    val cornerZone = cr * 0.72f
                    val drop = when {
                        leftDist < cornerZone -> {
                            val t = 1f - (leftDist / cornerZone).coerceIn(0f, 1f)
                            t * t * (cr * 0.42f)
                        }
                        rightDist < cornerZone -> {
                            val t = 1f - (rightDist / cornerZone).coerceIn(0f, 1f)
                            t * t * (cr * 0.42f)
                        }
                        else -> 0f
                    }
                    return 2.5.dp.toPx() + drop
                }

                val snowPath = Path().apply {
                    val firstX = insetX
                    val firstBottomY = bottomYAt(firstX)
                    moveTo(firstX, firstBottomY)

                    // Smooth pillowy top edge
                    for (i in 0 until columnCount) {
                        val x = insetX + i * stepX
                        val topY = bottomYAt(x) - (snowHeights[i] * maxH) - 1.dp.toPx()
                        if (i == 0) {
                            lineTo(x, topY)
                        } else {
                            val prevX = insetX + (i - 1) * stepX
                            val prevTopY = bottomYAt(prevX) - (snowHeights[i - 1] * maxH) - 1.dp.toPx()
                            val midX = (prevX + x) * 0.5f
                            val midY = (prevTopY + topY) * 0.5f
                            quadraticTo(prevX, prevTopY, midX, midY)
                        }
                    }

                    val lastX = w - insetX
                    val lastTopY = bottomYAt(lastX) - (snowHeights[columnCount - 1] * maxH) - 1.dp.toPx()
                    lineTo(lastX, lastTopY)

                    // Follow the rounded top-edge underside back to start
                    for (i in columnCount - 1 downTo 0) {
                        val x = insetX + i * stepX
                        lineTo(x, bottomYAt(x))
                    }
                    close()
                }

                // Soft ice-blue shading under the snow on light themes for depth
                if (!c.isDark) {
                    drawPath(
                        path = snowPath,
                        color = Color(0xFFB3D4F0).copy(alpha = 0.55f)
                    )
                }

                // Crisp pillowy snow blanket
                drawPath(
                    path = snowPath,
                    color = if (c.isDark) Color(0xFFEAF1F8) else Color(0xFFFFFFFF)
                )
            }

            // Swept snow spray particles
            for (p in sprayParticles) {
                val a = p.life.coerceIn(0f, 1f)
                drawCircle(
                    color = Color.White.copy(alpha = a),
                    radius = p.radius,
                    center = Offset(p.x, p.y)
                )
            }
        }
    }
}
