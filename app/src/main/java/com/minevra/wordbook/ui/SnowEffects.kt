package com.minevra.wordbook.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.platform.LocalDensity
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
    var vxNorm: Float = 0f,
    var vyNorm: Float = 0f,
    val radiusDp: Float,
    val speedNorm: Float,
    val swayAmpNorm: Float,
    val swayFreq: Float,
    val phase: Float,
    val alpha: Float
)

/**
 * Wraps the entire app root so falling snowflakes render over all screens when enabled.
 * Attaches the non-consuming PointerEventPass.Initial listener to the PARENT Box
 * (never to the top Canvas sibling), so finger movement gently pushes and swirls
 * nearby snowflakes while ALL taps, buttons, dialogs, and scrolls pass through 100%.
 */
@Composable
fun FullScreenSnowfallContainer(
    enabled: Boolean,
    isDarkSnowTheme: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    if (!enabled) {
        Box(modifier = modifier.fillMaxSize(), content = content)
        return
    }

    val flakes = remember {
        val rng = Random(4207)
        List(48) {
            val depth = rng.nextFloat() // 0 = far, 1 = close
            SnowFlake(
                xNorm = rng.nextFloat(),
                yNorm = rng.nextFloat(),
                radiusDp = 0.72f + depth * 1.10f,
                speedNorm = 0.032f + depth * 0.068f,
                swayAmpNorm = 0.004f + rng.nextFloat() * 0.010f,
                swayFreq = 0.6f + rng.nextFloat() * 1.1f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                alpha = 0.28f + depth * 0.52f
            )
        }
    }

    var frameTick by remember { mutableIntStateOf(0) }
    var elapsedSec by remember { mutableStateOf(0f) }
    var overlayW by remember { mutableStateOf(1f) }
    var overlayH by remember { mutableStateOf(1f) }

    LaunchedEffect(enabled) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    elapsedSec += dt
                    for (f in flakes) {
                        f.xNorm = (f.xNorm + f.vxNorm * dt + 1f) % 1f
                        f.yNorm += (f.speedNorm + f.vyNorm) * dt
                        // Smooth air drag back to natural fall
                        f.vxNorm *= 0.92f
                        f.vyNorm *= 0.92f
                        if (f.yNorm > 1.04f) {
                            f.yNorm = -0.04f
                            f.xNorm = (f.xNorm + 0.37f) % 1f
                            f.vxNorm = 0f
                            f.vyNorm = 0f
                        } else if (f.yNorm < -0.08f) {
                            f.yNorm = -0.04f
                        }
                    }
                    frameTick++
                }
                lastNanos = now
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { sz ->
                overlayW = sz.width.toFloat().coerceAtLeast(1f)
                overlayH = sz.height.toFloat().coerceAtLeast(1f)
            }
            .pointerInput(enabled) {
                awaitPointerEventScope {
                    var lastPos: Offset? = null
                    while (true) {
                        val event = awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial)
                        val active = event.changes.firstOrNull { it.pressed }
                        if (active == null) {
                            lastPos = null
                            continue
                        }
                        val pos = active.position
                        val prev = lastPos
                        if (prev != null) {
                            val dx = pos.x - prev.x
                            val dy = pos.y - prev.y
                            if (abs(dx) > 0.5f || abs(dy) > 0.5f) {
                                val touchXNorm = pos.x / overlayW
                                val touchYNorm = pos.y / overlayH
                                val velX = (dx / overlayW) * 10.5f
                                val velY = (dy / overlayH) * 6.5f
                                for (f in flakes) {
                                    val distX = f.xNorm - touchXNorm
                                    val distY = f.yNorm - touchYNorm
                                    val distSq = distX * distX + distY * distY
                                    val localInfluence = if (distSq < 0.08f) {
                                        (1f - distSq / 0.08f) * 1.15f
                                    } else {
                                        0.16f
                                    }
                                    f.vxNorm = (f.vxNorm + velX * localInfluence).coerceIn(-0.65f, 0.65f)
                                    f.vyNorm = (f.vyNorm + velY * localInfluence * 0.5f).coerceIn(-0.35f, 0.45f)
                                }
                            }
                        }
                        lastPos = pos
                    }
                }
            }
    ) {
        content()

        // Touch-transparent Canvas on top (NO pointerInput!)
        Canvas(modifier = Modifier.fillMaxSize()) {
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
                        color = haloColor.copy(alpha = f.alpha * 0.22f),
                        radius = r * 1.4f,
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
 * Wraps any menu surface (dock, card, tile) so that when Snow Effects are enabled,
 * a soft, pillowy Claude-style snow drift gradually accumulates along its top rounded edge.
 *
 * - Single tap OR horizontal swipe on the top snow strip immediately clears snow with spray.
 * - The snow Canvas is strictly sized to the top drift strip only (measured from child width),
 *   so it NEVER blocks clicks or touches on Settings rows, buttons, or card content underneath.
 */
@Composable
fun SnowCapSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    maxSnowHeight: Dp = 14.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val isSnow = LocalIsSnowTheme.current
    val c = LocalWordbookColors.current

    if (!isSnow) {
        Box(modifier = modifier, contentAlignment = Alignment.Center, content = content)
        return
    }

    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val columnCount = 30
    val targetProfile = remember {
        val seed = Random.nextInt(1000)
        FloatArray(columnCount) { i ->
            val u = i.toFloat() / (columnCount - 1).toFloat()
            val edgeTaper = sin(u * PI).toFloat().coerceIn(0f, 1f).pow(0.38f)
            val gentleWave = 0.86f + 0.14f * sin(u * 2.8f * PI + seed * 0.4f).toFloat()
            (edgeTaper * gentleWave).coerceIn(0.05f, 1f)
        }
    }
    val snowHeights = remember {
        FloatArray(columnCount) { i -> targetProfile[i] * 0.78f }
    }
    val sprayParticles = remember { ArrayList<SnowSprayParticle>(40) }
    var contentWidthPx by remember { mutableIntStateOf(0) }
    var frameTick by remember { mutableIntStateOf(0) }
    var lastHapticTime by remember { mutableStateOf(0L) }

    fun clearSnowAt(touchX: Float, dragDeltaX: Float, brushRadius: Int) {
        val w = contentWidthPx.toFloat()
        if (w <= 1f) return
        val clampedX = touchX.coerceIn(0f, w)
        val normX = clampedX / w
        val centerIdx = (normX * (columnCount - 1)).toInt()
        val dir = if (dragDeltaX >= 0f) 1 else -1

        var sweptAmount = 0f
        for (i in (centerIdx - brushRadius).coerceAtLeast(0)..(centerIdx + brushRadius).coerceAtMost(columnCount - 1)) {
            val dist = abs(i - centerIdx).toFloat() / (brushRadius + 1).toFloat()
            val strength = (1f - dist * 0.7f).coerceIn(0.35f, 1f)
            val before = snowHeights[i]
            val removed = (before * strength * 0.92f).coerceAtMost(before)
            snowHeights[i] = (before - removed).coerceAtLeast(0f)
            sweptAmount += removed

            if (abs(dragDeltaX) > 2f && removed > 0.04f) {
                val nextIdx = i + dir * 2
                if (nextIdx in 0 until columnCount) {
                    snowHeights[nextIdx] = (snowHeights[nextIdx] + removed * 0.12f).coerceAtMost(1.15f)
                }
            }
        }

        if (sweptAmount > 0.03f) {
            val nowMs = System.currentTimeMillis()
            if (nowMs - lastHapticTime > 85L) {
                lastHapticTime = nowMs
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            val spawnCount = (sweptAmount * 9f).toInt().coerceIn(3, 8)
            val baseSpeed = (dragDeltaX * 14f).coerceIn(-340f, 340f)
            repeat(spawnCount) {
                if (sprayParticles.size < 45) {
                    sprayParticles.add(
                        SnowSprayParticle(
                            x = clampedX + Random.nextFloat() * 18f - 9f,
                            y = with(density) { maxSnowHeight.toPx() * 0.75f },
                            vx = baseSpeed + (Random.nextFloat() - 0.5f) * 160f,
                            vy = -(55f + Random.nextFloat() * 135f),
                            radius = 2.0f + Random.nextFloat() * 2.8f,
                            life = 0.75f + Random.nextFloat() * 0.35f
                        )
                    )
                }
            }
            frameTick++
        }
    }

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
        // Measure child width without altering its layout or intercepting its touches
        Box(
            modifier = Modifier.onSizeChanged { contentWidthPx = it.width },
            contentAlignment = Alignment.Center,
            content = content
        )

        if (contentWidthPx > 0) {
            val stripWidthDp = with(density) { contentWidthPx.toDp() }
            val stripHeightDp = maxSnowHeight + 10.dp

            // Thin interactive strip strictly along the top snow drift — NEVER covers card rows!
            Canvas(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .width(stripWidthDp)
                    .height(stripHeightDp)
                    .offset(y = -(maxSnowHeight * 0.72f))
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            // Single tap immediately clears snow around the tapped spot
                            clearSnowAt(down.position.x, dragDeltaX = 0f, brushRadius = 4)
                            var prevX = down.position.x
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) break
                                val dx = change.position.x - prevX
                                if (abs(dx) > 1.5f) {
                                    clearSnowAt(change.position.x, dragDeltaX = dx, brushRadius = 3)
                                    prevX = change.position.x
                                    change.consume()
                                }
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
                    val baseLineY = maxH + 2.dp.toPx()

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
                        return baseLineY + drop
                    }

                    val snowPath = Path().apply {
                        val firstX = insetX
                        moveTo(firstX, bottomYAt(firstX))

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

                        for (i in columnCount - 1 downTo 0) {
                            val x = insetX + i * stepX
                            lineTo(x, bottomYAt(x))
                        }
                        close()
                    }

                    if (!c.isDark) {
                        drawPath(
                            path = snowPath,
                            color = Color(0xFFB3D4F0).copy(alpha = 0.55f)
                        )
                    }
                    drawPath(
                        path = snowPath,
                        color = if (c.isDark) Color(0xFFEAF1F8) else Color(0xFFFFFFFF)
                    )
                }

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
}
