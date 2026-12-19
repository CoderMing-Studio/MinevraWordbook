package com.minevra.wordbook.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.SpaceBar
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex

@Composable
fun ThemeQwertyKeyboard(
    onChar: (Char) -> Unit,
    onBackspace: () -> Unit,
    onSpace: () -> Unit,
    onSubmit: () -> Unit,
    highlightedChars: Set<Char> = emptySet(),
    submitEnabled: Boolean = true,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val c = LocalWordbookColors.current
    val haptic = LocalHapticFeedback.current

    val row1 = listOf('Q', 'W', 'E', 'R', 'T', 'Y', 'U', 'I', 'O', 'P')
    val row2 = listOf('A', 'S', 'D', 'F', 'G', 'H', 'J', 'K', 'L')
    val row3 = listOf('Z', 'X', 'C', 'V', 'B', 'N', 'M')

    val lowerHighlights = remember(highlightedChars) {
        highlightedChars.map { it.lowercaseChar() }.toSet()
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .background(c.bgSoft)
            .border(1.dp, c.border, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .padding(horizontal = 6.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        // Row 1
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            row1.forEach { ch ->
                val lower = ch.lowercaseChar()
                QwertyKey(
                    label = ch.toString(),
                    highlighted = lower in lowerHighlights,
                    enabled = enabled,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onChar(lower)
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Row 2
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            row2.forEach { ch ->
                val lower = ch.lowercaseChar()
                QwertyKey(
                    label = ch.toString(),
                    highlighted = lower in lowerHighlights,
                    enabled = enabled,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onChar(lower)
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Row 3 + Backspace
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            QwertyKey(
                label = "-",
                highlighted = '-' in lowerHighlights,
                enabled = enabled,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onChar('-')
                },
                modifier = Modifier.weight(1.1f)
            )
            row3.forEach { ch ->
                val lower = ch.lowercaseChar()
                QwertyKey(
                    label = ch.toString(),
                    highlighted = lower in lowerHighlights,
                    enabled = enabled,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onChar(lower)
                    },
                    modifier = Modifier.weight(1f)
                )
            }
            QwertyActionBox(
                enabled = enabled,
                bg = c.bgHover,
                border = c.borderStrong,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onBackspace()
                },
                modifier = Modifier.weight(1.45f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Backspace,
                    contentDescription = "Backspace",
                    tint = c.ink,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Row 4: Space + Check/Submit
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            QwertyActionBox(
                enabled = enabled,
                bg = c.bgElevated,
                border = c.border,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSpace()
                },
                modifier = Modifier.weight(2.2f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SpaceBar,
                    contentDescription = "Space",
                    tint = c.inkSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }

            QwertyActionBox(
                enabled = enabled && submitEnabled,
                bg = if (enabled && submitEnabled) c.accent else c.bgHover,
                border = if (enabled && submitEnabled) c.accent else c.border,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSubmit()
                },
                modifier = Modifier.weight(1.2f)
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Check",
                        tint = if (enabled && submitEnabled) c.accentInk else c.inkMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = " Check",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (enabled && submitEnabled) c.accentInk else c.inkMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun QwertyKey(
    label: String,
    highlighted: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalWordbookColors.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 1.14f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 700f),
        label = "keyScale"
    )

    val keyBg = if (highlighted) {
        val tint = if (c.isDark) Color.White.copy(alpha = 0.13f) else Color.Black.copy(alpha = 0.08f)
        tint.compositeOver(c.bgElevated)
    } else {
        c.bgElevated
    }
    val keyBorder = if (highlighted) c.borderStrong else c.border

    Box(
        modifier = modifier
            .zIndex(if (pressed) 4f else 0f)
            .scale(scale)
            .height(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(keyBg)
            .border(1.dp, keyBorder, RoundedCornerShape(10.dp))
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 15.sp,
            fontWeight = if (highlighted) FontWeight.SemiBold else FontWeight.Medium,
            color = c.ink
        )
    }
}

@Composable
private fun QwertyActionBox(
    enabled: Boolean,
    bg: Color,
    border: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 1.07f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 700f),
        label = "actionKeyScale"
    )
    Box(
        modifier = modifier
            .zIndex(if (pressed) 4f else 0f)
            .scale(scale)
            .height(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(10.dp))
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
