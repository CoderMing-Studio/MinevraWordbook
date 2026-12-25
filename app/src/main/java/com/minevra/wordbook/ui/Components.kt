package com.minevra.wordbook.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import android.content.Intent
import android.net.Uri
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NewLabel
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PostAdd
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minevra.wordbook.data.AiBatchMode
import com.minevra.wordbook.data.DictionaryEngine
import com.minevra.wordbook.data.EntryType
import com.minevra.wordbook.data.InstalledAiApp
import com.minevra.wordbook.data.InflectedForms
import com.minevra.wordbook.data.IrregularForms
import com.minevra.wordbook.data.OnlineWordLookup
import com.minevra.wordbook.data.SetupUiState
import com.minevra.wordbook.data.SortMode
import com.minevra.wordbook.data.TagItem
import com.minevra.wordbook.data.WordData
import com.minevra.wordbook.data.WordEntry
import com.minevra.wordbook.data.WordFamilyMatcher
import com.minevra.wordbook.data.WordForms
import kotlinx.coroutines.launch
import java.text.NumberFormat

/* ===================== FIRST-LAUNCH SETUP SCREEN ===================== */

@Composable
fun SetupOverlay(
    state: SetupUiState,
    onRetry: () -> Unit,
    onUseCore: () -> Unit
) {
    val c = LocalWordbookColors.current
    val animatedProgress by animateFloatAsState(
        targetValue = state.progress.coerceIn(0f, 1f),
        animationSpec = FastMotion.fastTween(130),
        label = "setupProgress"
    )

    AnimatedVisibility(
        visible = state.visible,
        enter = fadeIn(FastMotion.fastTween(110)),
        exit = fadeOut(FastMotion.fastTween(160)) + scaleOut(
            targetScale = 0.98f,
            animationSpec = FastMotion.fastTween(160)
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(c.bg)
                .padding(horizontal = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.widthIn(max = 380.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .ambientGlow(c.glowPrimary, cornerRadius = 16.dp, blurRadius = 18.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(c.accent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MenuBook,
                        contentDescription = null,
                        tint = c.accentInk,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(Modifier.height(22.dp))

                Text(
                    text = "Minevra Wordbook",
                    fontFamily = FontFamily.Serif,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Medium,
                    color = c.ink,
                    letterSpacing = (-0.5).sp
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = state.subtitleText,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    color = c.inkSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(28.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(c.bgSoft)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(c.accent)
                    )
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = state.statusText,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.5.sp,
                        color = c.inkMuted
                    )
                    Text(
                        text = state.percentText,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.5.sp,
                        color = c.inkMuted
                    )
                }

                AnimatedVisibility(
                    visible = state.showErrorActions,
                    enter = fadeIn(FastMotion.fastTween()) + expandVertically(FastMotion.snappySpring())
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 22.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PrimaryPillButton(
                            text = "Retry Full Download",
                            onClick = onRetry,
                            modifier = Modifier.fillMaxWidth()
                        )
                        SecondaryPillButton(
                            text = "Continue with Core Offline Dictionary",
                            onClick = onUseCore,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

/* ===================== ENTRY CARD ===================== */

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun WordEntryCard(
    entry: WordEntry,
    tagNames: List<String>,
    hideMeaning: Boolean,
    isMeaningRevealed: Boolean,
    selectionMode: Boolean,
    isSelected: Boolean,
    onSpeak: (String) -> Unit,
    onRevealMeaning: () -> Unit,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalWordbookColors.current
    val haptic = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.982f else 1f,
        animationSpec = FastMotion.snappySpring(),
        label = "cardScale"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isSelected -> c.accent
            pressed -> c.borderStrong
            else -> c.border
        },
        animationSpec = FastMotion.fastTween(100),
        label = "cardBorder"
    )
    val cardBg by animateColorAsState(
        targetValue = if (isSelected) c.bgSoft else c.bgElevated,
        animationSpec = FastMotion.fastTween(100),
        label = "cardBg"
    )

    val headword = entry.displayHeadword
    val shouldMask = hideMeaning && !isMeaningRevealed

    Column(
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .ambientGlow(
                if (isSelected) c.glowPrimary else c.glowSubtle,
                cornerRadius = 16.dp,
                blurRadius = if (isSelected) 14.dp else 10.dp,
                offsetY = 2.dp
            )
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg)
            .border(if (isSelected) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(16.dp))
            .combinedClickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongClick()
                }
            )
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f).padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (selectionMode) {
                    Icon(
                        imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = if (isSelected) "Selected" else "Not selected",
                        tint = if (isSelected) c.accent else c.inkMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = headword,
                    fontFamily = LocalHeadwordFontFamily.current,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Medium,
                    color = c.ink,
                    letterSpacing = (-0.3).sp
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!selectionMode) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(c.bgSoft)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSpeak(headword)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VolumeUp,
                            contentDescription = "Pronounce",
                            tint = c.inkSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                SmallBadge(text = entry.type.badge)
            }
        }

        // Multi-tag pills on card
        if (tagNames.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                tagNames.forEach { tName ->
                    TagMiniBadge(text = tName)
                }
            }
        }

        Spacer(Modifier.height(7.dp))

        if (shouldMask && (entry.allMeanings.isNotEmpty() || entry.example.isNotBlank())) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) c.bgElevated else c.bgSoft)
                    .then(
                        if (!selectionMode) {
                            Modifier.clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onRevealMeaning()
                            }
                        } else {
                            Modifier
                        }
                    )
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Visibility,
                    contentDescription = null,
                    tint = c.inkMuted,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "Meaning hidden · Tap to reveal",
                    fontSize = 12.5.sp,
                    color = c.inkMuted
                )
            }
        } else {
            val meaningsList = entry.allMeanings
            if (meaningsList.isNotEmpty()) {
                val displayMeaning = if (meaningsList.size == 1) {
                    meaningsList.first()
                } else {
                    meaningsList.mapIndexed { idx, m -> "${idx + 1}. $m" }.joinToString("\n")
                }
                Text(
                    text = displayMeaning,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = c.inkSecondary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                Text(
                    text = "Tap to view or add meaning...",
                    fontSize = 13.sp,
                    fontStyle = FontStyle.Italic,
                    color = c.inkMuted
                )
            }

            // Example sentence preview
            if (entry.example.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                ) {
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(c.borderStrong)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = entry.example,
                        fontSize = 13.sp,
                        lineHeight = 18.5.sp,
                        fontStyle = FontStyle.Italic,
                        color = c.inkMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Forms Row
        when (entry.type) {
            EntryType.IRREGULAR -> {
                val ir = entry.irregular
                if (ir != null) {
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FormPill("V1", ir.v1.ifBlank { "—" })
                        FormPill("V2", ir.v2.ifBlank { "—" })
                        FormPill("V3", ir.v3.ifBlank { "—" })
                    }
                }
            }
            EntryType.PHRASAL -> {
                if (entry.phrasalTag.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FormPill("PATTERN", entry.phrasalTag)
                    }
                }
            }
            EntryType.WORD -> {
                val f = entry.forms
                if (f != null && f.hasAny) {
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (f.noun.isNotBlank()) FormPill("N.", f.noun)
                        if (f.verb.isNotBlank()) FormPill("V.", f.verb)
                        if (f.adjective.isNotBlank()) FormPill("ADJ.", f.adjective)
                        if (f.adverb.isNotBlank()) FormPill("ADV.", f.adverb)
                    }
                }
            }
        }

        // Prepositions, Synonyms & Antonyms Rows
        if (entry.prepositions.isNotEmpty() || entry.synonyms.isNotEmpty() || entry.antonyms.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(thickness = 1.dp, color = c.border)
            if (entry.prepositions.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                RelationChipsRow(label = "PREP", items = entry.prepositions)
            }
            if (entry.synonyms.isNotEmpty()) {
                Spacer(Modifier.height(if (entry.prepositions.isNotEmpty()) 6.dp else 8.dp))
                RelationChipsRow(label = "SYN", items = entry.synonyms)
            }
            if (entry.antonyms.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                RelationChipsRow(label = "ANT", items = entry.antonyms)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RelationChipsRow(label: String, items: List<String>) {
    val c = LocalWordbookColors.current
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            color = c.inkMuted,
            modifier = Modifier.padding(top = 4.dp, end = 3.dp)
        )
        items.forEach { item ->
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(c.bg)
                    .border(1.dp, c.border, CircleShape)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = item,
                    fontSize = 12.sp,
                    color = c.inkSecondary
                )
            }
        }
    }
}

@Composable
private fun SmallBadge(text: String) {
    val c = LocalWordbookColors.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(c.bgSoft)
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(
            text = text.uppercase(),
            fontFamily = FontFamily.Monospace,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.4.sp,
            color = c.inkSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TagMiniBadge(text: String) {
    val c = LocalWordbookColors.current
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(c.bg)
            .border(1.dp, c.border, CircleShape)
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = "#$text",
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            color = c.inkMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FormPill(
    tag: String,
    value: String,
    onClick: (() -> Unit)? = null
) {
    val c = LocalWordbookColors.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(c.bgSoft)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 9.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = tag,
            fontFamily = FontFamily.Monospace,
            fontSize = 9.5.sp,
            color = c.inkMuted
        )
        Text(
            text = value,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Medium,
            color = c.ink
        )
    }
}

/* ===================== ENTRY VIEW BOTTOM SHEET (READ MODE) ===================== */

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EntryViewSheet(
    visible: Boolean,
    entry: WordEntry?,
    tagNames: List<String>,
    onSpeak: (String) -> Unit,
    onAiClick: (WordEntry) -> Unit,
    onEdit: (WordEntry) -> Unit,
    onDismiss: () -> Unit
) {
    val c = LocalWordbookColors.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(FastMotion.fastTween(100)),
            exit = fadeOut(FastMotion.fastTween(90))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(c.scrim)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
            )
        }

        AnimatedVisibility(
            visible = visible && entry != null,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = FastMotion.snappySpring()
            ),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = FastMotion.fastTween(120)
            ),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            val current = entry ?: return@AnimatedVisibility
            val headword = current.displayHeadword

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
                    .navigationBarsPadding()
                    .ambientGlow(c.glowPrimary, cornerRadius = 24.dp, blurRadius = 26.dp, offsetY = (-2).dp)
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .background(c.bgElevated)
                    .border(
                        BorderStroke(1.dp, c.border),
                        RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                    )
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 10.dp, bottom = 4.dp)
                        .width(38.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(c.borderStrong)
                        .align(Alignment.CenterHorizontally)
                )

                // Top Header Bar: Type Label + [Speak] [AI] [Edit] [Close]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 12.dp, top = 2.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SmallBadge(text = current.type.label)

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SmallIconButton(
                            icon = Icons.Rounded.VolumeUp,
                            contentDescription = "Pronounce",
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSpeak(headword)
                            }
                        )
                        SmallIconButton(
                            icon = Icons.Rounded.Public,
                            contentDescription = "Search Web",
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                try {
                                    val url = "https://www.google.com/search?q=" + Uri.encode(headword)
                                    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                    context.startActivity(browserIntent)
                                } catch (_: Exception) {
                                }
                            }
                        )
                        SmallIconButton(
                            icon = Icons.Rounded.AutoAwesome,
                            contentDescription = "Ask AI",
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onAiClick(current)
                            }
                        )
                        SmallIconButton(
                            icon = Icons.Rounded.Edit,
                            contentDescription = "Edit Entry",
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onEdit(current)
                            }
                        )
                        SmallIconButton(
                            icon = Icons.Rounded.Close,
                            contentDescription = "Close",
                            onClick = onDismiss
                        )
                    }
                }

                HorizontalDivider(thickness = 1.dp, color = c.border)

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .heightIn(max = 560.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 22.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = headword,
                            fontFamily = LocalHeadwordFontFamily.current,
                            fontSize = 29.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 34.sp,
                            color = c.ink,
                            letterSpacing = (-0.5).sp,
                            modifier = Modifier.clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSpeak(headword)
                            }
                        )
                        if (tagNames.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                tagNames.forEach { tName ->
                                    TagMiniBadge(text = tName)
                                }
                            }
                        }
                    }

                    when (current.type) {
                        EntryType.WORD -> {
                            val f = current.forms
                            if (f != null && f.hasAny) {
                                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                    FieldHeader("WORD FORMS", "Tap to listen")
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        WordForms.splitValues(f.noun).forEach { v -> FormPill("NOUN", v) { onSpeak(v) } }
                                        WordForms.splitValues(f.verb).forEach { v -> FormPill("VERB", v) { onSpeak(v) } }
                                        WordForms.splitValues(f.adjective).forEach { v -> FormPill("ADJ", v) { onSpeak(v) } }
                                        WordForms.splitValues(f.adverb).forEach { v -> FormPill("ADV", v) { onSpeak(v) } }
                                    }
                                }
                            }
                            val infl = current.inflections
                            if (infl != null && infl.hasAny) {
                                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                    FieldHeader("INFLECTIONS", "Tap to listen")
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (infl.plural.isNotBlank()) FormPill("PLURAL", infl.plural) { onSpeak(infl.plural) }
                                        if (infl.thirdPerson.isNotBlank()) FormPill("3SG", infl.thirdPerson) { onSpeak(infl.thirdPerson) }
                                        if (infl.presentParticiple.isNotBlank()) FormPill("-ING", infl.presentParticiple) { onSpeak(infl.presentParticiple) }
                                        if (infl.pastTense.isNotBlank()) FormPill("-ED", infl.pastTense) { onSpeak(infl.pastTense) }
                                        if (infl.comparative.isNotBlank()) FormPill("COMP", infl.comparative) { onSpeak(infl.comparative) }
                                        if (infl.superlative.isNotBlank()) FormPill("SUP", infl.superlative) { onSpeak(infl.superlative) }
                                    }
                                }
                            }
                        }
                        EntryType.IRREGULAR -> {
                            val ir = current.irregular
                            if (ir != null) {
                                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                    FieldHeader("VERB FORMS", "Tap to listen")
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        IrregularViewBox("V1 BASE", ir.v1, Modifier.weight(1f)) {
                                            if (ir.v1.isNotBlank()) onSpeak(ir.v1)
                                        }
                                        IrregularViewBox("V2 PAST", ir.v2, Modifier.weight(1f)) {
                                            if (ir.v2.isNotBlank()) onSpeak(ir.v2.substringBefore("/").trim())
                                        }
                                        IrregularViewBox("V3 PART.", ir.v3, Modifier.weight(1f)) {
                                            if (ir.v3.isNotBlank()) onSpeak(ir.v3)
                                        }
                                    }
                                }
                            }
                        }
                        EntryType.PHRASAL -> {
                            if (current.phrasalTag.isNotBlank()) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    FieldHeader("PATTERN")
                                    FormPill("USAGE", current.phrasalTag)
                                }
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val meaningsList = current.allMeanings
                        FieldHeader(if (meaningsList.size > 1) "MEANINGS" else "MEANING")
                        if (meaningsList.size == 1) {
                            Text(
                                text = meaningsList.first(),
                                fontSize = 15.5.sp,
                                lineHeight = 23.sp,
                                color = c.ink
                            )
                        } else if (meaningsList.size > 1) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                meaningsList.forEachIndexed { idx, m ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Text(
                                            text = "${idx + 1}.",
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = c.inkMuted,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                        Text(
                                            text = m,
                                            fontSize = 15.sp,
                                            lineHeight = 22.sp,
                                            color = c.ink,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = "No meaning added yet. Tap the pencil icon above to write your own definition.",
                                fontSize = 14.sp,
                                fontStyle = FontStyle.Italic,
                                color = c.inkMuted
                            )
                        }
                    }

                    if (current.prepositions.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            FieldHeader("PREPOSITIONS", "Tap to listen")
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                current.prepositions.forEach { prep ->
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(c.bg)
                                            .border(1.dp, c.border, CircleShape)
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onSpeak(prep)
                                            }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(text = prep, fontSize = 13.5.sp, color = c.ink)
                                    }
                                }
                            }
                        }
                    }

                    if (current.example.isNotBlank()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            FieldHeader("EXAMPLE")
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(c.bgSoft)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSpeak(current.example)
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                                    .height(IntrinsicSize.Min),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(2.5.dp)
                                        .fillMaxHeight()
                                        .clip(CircleShape)
                                        .background(c.inkMuted)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = current.example,
                                    fontSize = 14.5.sp,
                                    lineHeight = 21.sp,
                                    fontStyle = FontStyle.Italic,
                                    color = c.inkSecondary,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Rounded.VolumeUp,
                                    contentDescription = "Read example",
                                    tint = c.inkMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    if (current.synonyms.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            FieldHeader("SYNONYMS", "Tap to listen")
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                current.synonyms.forEach { syn ->
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(c.bg)
                                            .border(1.dp, c.border, CircleShape)
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onSpeak(syn)
                                            }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(text = syn, fontSize = 13.5.sp, color = c.ink)
                                    }
                                }
                            }
                        }
                    }

                    if (current.antonyms.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            FieldHeader("ANTONYMS", "Tap to listen")
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                current.antonyms.forEach { ant ->
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(c.bg)
                                            .border(1.dp, c.border, CircleShape)
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onSpeak(ant)
                                            }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(text = ant, fontSize = 13.5.sp, color = c.ink)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                }
            }
        }
    }
}

@Composable
private fun IrregularViewBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val c = LocalWordbookColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(c.bgSoft)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            fontSize = 9.5.sp,
            color = c.inkMuted
        )
        Text(
            text = value.ifBlank { "—" },
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = c.ink
        )
    }
}

/* ===================== FLOATING DOCK & MULTI-SELECT DOCK ===================== */

@Composable
fun FloatingDock(
    onNewWord: () -> Unit,
    onBulkExtract: () -> Unit,
    onNewTag: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalWordbookColors.current
    val haptic = LocalHapticFeedback.current

    val wordInteraction = remember { MutableInteractionSource() }
    val wordPressed by wordInteraction.collectIsPressedAsState()
    val wordScale by animateFloatAsState(
        targetValue = if (wordPressed) 0.94f else 1f,
        animationSpec = FastMotion.snappySpring(),
        label = "fabWordScale"
    )

    val bulkInteraction = remember { MutableInteractionSource() }
    val bulkPressed by bulkInteraction.collectIsPressedAsState()
    val bulkScale by animateFloatAsState(
        targetValue = if (bulkPressed) 0.91f else 1f,
        animationSpec = FastMotion.snappySpring(),
        label = "fabBulkScale"
    )

    val tagInteraction = remember { MutableInteractionSource() }
    val tagPressed by tagInteraction.collectIsPressedAsState()
    val tagScale by animateFloatAsState(
        targetValue = if (tagPressed) 0.91f else 1f,
        animationSpec = FastMotion.snappySpring(),
        label = "fabTagScale"
    )

    SnowCapSurface(
        modifier = modifier
            .navigationBarsPadding()
            .padding(bottom = 18.dp),
        horizontalInset = 22.dp,
        maxSnowHeight = 13.dp,
        topOverlapOffset = (-7).dp
    ) {
        Row(
            modifier = Modifier
                .ambientGlow(c.glowPrimary, cornerRadius = 99.dp, blurRadius = 22.dp, offsetY = 5.dp)
                .clip(CircleShape)
                .background(c.bgElevated.copy(alpha = 0.95f))
                .border(1.dp, c.border, CircleShape)
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .scale(wordScale)
                    .height(46.dp)
                    .ambientGlow(c.glowPrimary, cornerRadius = 99.dp, blurRadius = 10.dp, offsetY = 1.dp)
                    .clip(CircleShape)
                    .background(c.accent)
                    .clickable(interactionSource = wordInteraction, indication = null) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onNewWord()
                    }
                    .padding(start = 17.dp, end = 21.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    tint = c.accentInk,
                    modifier = Modifier.size(19.dp)
                )
                Text(
                    text = "New Word",
                    color = c.accentInk,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Box(
                modifier = Modifier
                    .scale(bulkScale)
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(if (bulkPressed) c.bgHover else c.bgSoft)
                    .clickable(interactionSource = bulkInteraction, indication = null) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onBulkExtract()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PostAdd,
                    contentDescription = "Extract Words from Text",
                    tint = c.ink,
                    modifier = Modifier.size(20.dp)
                )
            }

            Box(
                modifier = Modifier
                    .scale(tagScale)
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(if (tagPressed) c.bgHover else c.bgSoft)
                    .clickable(interactionSource = tagInteraction, indication = null) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onNewTag()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.NewLabel,
                    contentDescription = "New Tag",
                    tint = c.ink,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun MultiSelectDock(
    onBatchTags: () -> Unit,
    onBatchAi: () -> Unit,
    onBatchDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalWordbookColors.current
    val haptic = LocalHapticFeedback.current

    Row(
        modifier = modifier
            .navigationBarsPadding()
            .padding(bottom = 18.dp)
            .ambientGlow(c.glowPrimary, cornerRadius = 99.dp, blurRadius = 22.dp, offsetY = 5.dp)
            .clip(CircleShape)
            .background(c.bgElevated.copy(alpha = 0.96f))
            .border(1.dp, c.border, CircleShape)
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .height(44.dp)
                .clip(CircleShape)
                .background(c.bgSoft)
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onBatchTags()
                }
                .padding(horizontal = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Label,
                contentDescription = "Assign Tags",
                tint = c.ink,
                modifier = Modifier.size(17.dp)
            )
            Text(
                text = "Tags",
                color = c.ink,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Row(
            modifier = Modifier
                .height(44.dp)
                .ambientGlow(c.glowPrimary, cornerRadius = 99.dp, blurRadius = 10.dp, offsetY = 1.dp)
                .clip(CircleShape)
                .background(c.accent)
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onBatchAi()
                }
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = "Ask AI",
                tint = c.accentInk,
                modifier = Modifier.size(17.dp)
            )
            Text(
                text = "Ask AI",
                color = c.accentInk,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(c.dangerBg)
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onBatchDelete()
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Delete,
                contentDescription = "Delete selected",
                tint = c.danger,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

/* ===================== SORT & SHUFFLE DIALOG ===================== */

@Composable
fun SortModalDialog(
    visible: Boolean,
    currentMode: SortMode,
    onSelect: (SortMode) -> Unit,
    onDismiss: () -> Unit
) {
    val c = LocalWordbookColors.current
    val haptic = LocalHapticFeedback.current

    CenteredModalShell(visible = visible, onDismiss = onDismiss) {
        Text(
            text = "Sort & Shuffle",
            fontFamily = FontFamily.Serif,
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            color = c.ink
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Choose how entries are ordered in the list.",
            fontSize = 13.sp,
            color = c.inkSecondary
        )
        Spacer(Modifier.height(14.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SortMode.entries.forEach { mode ->
                val isSelected = currentMode == mode
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isSelected) c.accent else c.bgSoft)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(mode)
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (mode == SortMode.SHUFFLE && isSelected) "Shuffle Again" else mode.label,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isSelected) c.accentInk else c.ink
                        )
                        Text(
                            text = mode.subtitle,
                            fontSize = 11.5.sp,
                            color = if (isSelected) c.accentInk.copy(alpha = 0.72f) else c.inkMuted
                        )
                    }
                    Icon(
                        imageVector = if (mode == SortMode.SHUFFLE) Icons.Rounded.Shuffle else if (isSelected) Icons.Rounded.Check else Icons.Rounded.SwapVert,
                        contentDescription = null,
                        tint = if (isSelected) c.accentInk else c.inkMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

/* ===================== BATCH TAG ASSIGNMENT DIALOG ===================== */

@Composable
fun BatchTagModalDialog(
    visible: Boolean,
    selectedEntries: List<WordEntry>,
    tags: List<TagItem>,
    onApply: (tagsToAdd: Set<String>, tagsToRemove: Set<String>) -> Unit,
    onDismiss: () -> Unit
) {
    val c = LocalWordbookColors.current
    val haptic = LocalHapticFeedback.current
    // Map<tagId, Boolean>: true = add to all, false = remove from all; absent = untouched
    val pendingChanges = remember { mutableStateMapOf<String, Boolean>() }

    LaunchedEffect(visible, selectedEntries) {
        if (visible) pendingChanges.clear()
    }

    val total = selectedEntries.size

    CenteredModalShell(visible = visible, onDismiss = onDismiss) {
        Text(
            text = "Edit Tags ($total words)",
            fontFamily = FontFamily.Serif,
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            color = c.ink
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Tap any tag to assign it to all selected words or remove it.",
            fontSize = 13.sp,
            lineHeight = 18.5.sp,
            color = c.inkSecondary
        )
        Spacer(Modifier.height(14.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 320.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            tags.forEach { tag ->
                val presentCount = selectedEntries.count { tag.id in it.tagIds }
                val pending = pendingChanges[tag.id]
                val effectiveSelected = when (pending) {
                    true -> true
                    false -> false
                    null -> presentCount == total && total > 0
                }
                val statusLabel = when (pending) {
                    true -> "Will add to all"
                    false -> "Will remove"
                    null -> when {
                        presentCount == total && total > 0 -> "On all ($total)"
                        presentCount > 0 -> "On $presentCount of $total"
                        else -> "Not assigned"
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(13.dp))
                        .background(if (effectiveSelected) c.accent else c.bgSoft)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val nextVal = !effectiveSelected
                            pendingChanges[tag.id] = nextVal
                        }
                        .padding(horizontal = 13.dp, vertical = 11.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "#${tag.name}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (effectiveSelected) c.accentInk else c.ink
                        )
                        Text(
                            text = statusLabel,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.5.sp,
                            color = if (effectiveSelected) c.accentInk.copy(alpha = 0.72f) else c.inkMuted
                        )
                    }
                    Icon(
                        imageVector = if (effectiveSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (effectiveSelected) c.accentInk else c.inkMuted,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onDismiss)
                    .padding(horizontal = 14.dp, vertical = 9.dp)
            ) {
                Text("Cancel", color = c.inkSecondary, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
            }
            Spacer(Modifier.width(6.dp))
            PrimaryPillButton(
                text = "Apply",
                onClick = {
                    val toAdd = pendingChanges.filterValues { it }.keys.toSet()
                    val toRemove = pendingChanges.filterValues { !it }.keys.toSet()
                    onApply(toAdd, toRemove)
                },
                verticalPadding = 10.dp,
                horizontalPadding = 22.dp
            )
        }
    }
}

/* ===================== AI BATCH MODE PICKER DIALOG ===================== */

@Composable
fun AiBatchModeDialog(
    visible: Boolean,
    wordCount: Int,
    contextLabel: String?,
    onChooseMode: (AiBatchMode) -> Unit,
    onDismiss: () -> Unit
) {
    val c = LocalWordbookColors.current
    val haptic = LocalHapticFeedback.current

    CenteredModalShell(visible = visible, onDismiss = onDismiss) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = c.ink,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "Ask AI ($wordCount words)",
                fontFamily = FontFamily.Serif,
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                color = c.ink
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (!contextLabel.isNullOrBlank()) {
                "Choose how you want AI to study $contextLabel:"
            } else {
                "Choose how you want AI to work with these selected words:"
            },
            fontSize = 13.5.sp,
            lineHeight = 19.sp,
            color = c.inkSecondary
        )
        Spacer(Modifier.height(14.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            AiBatchMode.entries.forEach { mode ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(15.dp))
                        .background(c.bgSoft)
                        .border(1.dp, c.border, RoundedCornerShape(15.dp))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onChooseMode(mode)
                        }
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(c.bgElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (mode == AiBatchMode.WORD_BY_WORD) Icons.Rounded.MenuBook else Icons.Rounded.Description,
                            contentDescription = null,
                            tint = c.ink,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = mode.title,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = c.ink
                        )
                        Text(
                            text = mode.description,
                            fontSize = 12.5.sp,
                            lineHeight = 17.5.sp,
                            color = c.inkSecondary
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onDismiss)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text("Cancel", color = c.inkSecondary, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

/* ===================== AI APP PICKER BOTTOM SHEET ===================== */

@Composable
fun AiAppPickerSheet(
    visible: Boolean,
    subtitle: String,
    installedApps: List<InstalledAiApp>,
    onPickApp: (InstalledAiApp) -> Unit,
    onCopyOnly: () -> Unit,
    onSystemShare: () -> Unit,
    onDismiss: () -> Unit
) {
    val c = LocalWordbookColors.current
    val haptic = LocalHapticFeedback.current

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(FastMotion.fastTween(100)),
            exit = fadeOut(FastMotion.fastTween(90))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(c.scrim)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
            )
        }

        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = FastMotion.snappySpring()
            ),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = FastMotion.fastTween(120)
            ),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
                    .navigationBarsPadding()
                    .ambientGlow(c.glowPrimary, cornerRadius = 24.dp, blurRadius = 26.dp, offsetY = (-2).dp)
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .background(c.bgElevated)
                    .border(
                        BorderStroke(1.dp, c.border),
                        RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                    )
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 10.dp, bottom = 4.dp)
                        .width(38.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(c.borderStrong)
                        .align(Alignment.CenterHorizontally)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 12.dp, top = 4.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = "Open in AI App",
                            fontFamily = FontFamily.Serif,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Medium,
                            color = c.ink
                        )
                        Text(
                            text = subtitle,
                            fontSize = 12.5.sp,
                            color = c.inkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    SmallIconButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = "Close",
                        onClick = onDismiss
                    )
                }

                HorizontalDivider(thickness = 1.dp, color = c.border)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (installedApps.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(c.bgSoft)
                                .padding(14.dp)
                        ) {
                            Text(
                                text = "No AI apps were detected automatically on this device. You can copy the English prompt or send it via Share below.",
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = c.inkSecondary
                            )
                        }
                    } else {
                        FieldHeader("INSTALLED AI APPS", "Prompt also copied")
                        installedApps.forEach { app ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(c.bgSoft)
                                    .border(1.dp, c.border, RoundedCornerShape(14.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onPickApp(app)
                                    }
                                    .padding(horizontal = 14.dp, vertical = 13.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(c.accent),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = app.displayName.take(1).uppercase(),
                                            fontFamily = FontFamily.Serif,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = c.accentInk
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = app.displayName,
                                            fontSize = 14.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = c.ink
                                        )
                                        Text(
                                            text = if (app.supportsDirectShare) "Direct send + clipboard" else "Opens app + clipboard",
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 10.5.sp,
                                            color = c.inkMuted
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Rounded.OpenInNew,
                                    contentDescription = null,
                                    tint = c.inkSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SecondaryPillButton(
                            text = "Copy Prompt",
                            icon = Icons.Rounded.ContentCopy,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onCopyOnly()
                            },
                            modifier = Modifier.weight(1f)
                        )
                        SecondaryPillButton(
                            text = "Share...",
                            icon = Icons.Rounded.Share,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSystemShare()
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

/* ===================== ADD / EDIT ENTRY BOTTOM SHEET ===================== */

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EntryBottomSheet(
    visible: Boolean,
    editingEntry: WordEntry?,
    prefillText: String?,
    dictWordCount: Int,
    activeTagId: String,
    tags: List<TagItem>,
    existingEntries: List<WordEntry>,
    dictionaryEngine: DictionaryEngine,
    onDismiss: () -> Unit,
    onOpenExisting: (WordEntry) -> Unit,
    onSave: (WordEntry) -> Unit,
    onDelete: (String) -> Unit,
    onShowToast: (String) -> Unit
) {
    val c = LocalWordbookColors.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    var isFetchingOnline by remember { mutableStateOf(false) }

    var entryType by remember { mutableStateOf(EntryType.WORD) }
    val selectedTagIds = remember { mutableStateListOf<String>() }
    var wordText by remember { mutableStateOf("") }
    var formNoun by remember { mutableStateOf("") }
    var formVerb by remember { mutableStateOf("") }
    var formAdj by remember { mutableStateOf("") }
    var formAdv by remember { mutableStateOf("") }
    var wordFormHint by remember { mutableStateOf("Auto-detects forms offline") }

    var inflPlural by remember { mutableStateOf("") }
    var inflThirdPerson by remember { mutableStateOf("") }
    var inflIng by remember { mutableStateOf("") }
    var inflPast by remember { mutableStateOf("") }
    var inflComp by remember { mutableStateOf("") }
    var inflSup by remember { mutableStateOf("") }
    var showInflectionEditor by remember { mutableStateOf(false) }

    var phrasalText by remember { mutableStateOf("") }
    var phrasalTag by remember { mutableStateOf("") }

    var irregV1 by remember { mutableStateOf("") }
    var irregV2 by remember { mutableStateOf("") }
    var irregV3 by remember { mutableStateOf("") }

    val meaningInputs = remember { mutableStateListOf("") }
    var prepInput by remember { mutableStateOf("") }
    val prepositions = remember { mutableStateListOf<String>() }
    var exampleText by remember { mutableStateOf("") }

    var synInput by remember { mutableStateOf("") }
    val synonyms = remember { mutableStateListOf<String>() }

    var antInput by remember { mutableStateOf("") }
    val antonyms = remember { mutableStateListOf<String>() }

    var wordSugs by remember { mutableStateOf<List<String>>(emptyList()) }
    var phrasalSugs by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var irregSugs by remember { mutableStateOf<List<Triple<String, String, String>>>(emptyList()) }
    var synSugs by remember { mutableStateOf<List<String>>(emptyList()) }
    var antSugs by remember { mutableStateOf<List<String>>(emptyList()) }

    LaunchedEffect(visible, editingEntry, prefillText) {
        if (visible) {
            wordSugs = emptyList()
            phrasalSugs = emptyList()
            irregSugs = emptyList()
            synSugs = emptyList()
            antSugs = emptyList()
            prepInput = ""
            synInput = ""
            antInput = ""
            prepositions.clear()
            synonyms.clear()
            antonyms.clear()
            meaningInputs.clear()
            selectedTagIds.clear()

            if (editingEntry != null) {
                entryType = editingEntry.type
                selectedTagIds.addAll(editingEntry.tagIds.ifEmpty { listOf("general") })
                wordText = if (editingEntry.type == EntryType.WORD) editingEntry.word else ""
                formNoun = editingEntry.forms?.noun ?: ""
                formVerb = editingEntry.forms?.verb ?: ""
                formAdj = editingEntry.forms?.adjective ?: ""
                formAdv = editingEntry.forms?.adverb ?: ""
                wordFormHint = "Auto-detects forms offline"
                val existingInfl = editingEntry.inflections ?: if (editingEntry.type == EntryType.WORD) {
                    dictionaryEngine.extractInflections(editingEntry.word, editingEntry.forms)
                } else null
                inflPlural = existingInfl?.plural ?: ""
                inflThirdPerson = existingInfl?.thirdPerson ?: ""
                inflIng = existingInfl?.presentParticiple ?: ""
                inflPast = existingInfl?.pastTense ?: ""
                inflComp = existingInfl?.comparative ?: ""
                inflSup = existingInfl?.superlative ?: ""
                showInflectionEditor = false

                phrasalText = if (editingEntry.type == EntryType.PHRASAL) editingEntry.word else ""
                phrasalTag = editingEntry.phrasalTag

                irregV1 = editingEntry.irregular?.v1 ?: ""
                irregV2 = editingEntry.irregular?.v2 ?: ""
                irregV3 = editingEntry.irregular?.v3 ?: ""

                val existingMeanings = editingEntry.allMeanings
                if (existingMeanings.isNotEmpty()) meaningInputs.addAll(existingMeanings) else meaningInputs.add("")
                prepositions.addAll(editingEntry.prepositions)
                exampleText = editingEntry.example
                synonyms.addAll(editingEntry.synonyms)
                antonyms.addAll(editingEntry.antonyms)
            } else {
                wordText = ""
                formNoun = ""
                formVerb = ""
                formAdj = ""
                formAdv = ""
                wordFormHint = "Auto-detects forms offline"
                inflPlural = ""
                inflThirdPerson = ""
                inflIng = ""
                inflPast = ""
                inflComp = ""
                inflSup = ""
                showInflectionEditor = false
                phrasalText = ""
                phrasalTag = ""
                irregV1 = ""
                irregV2 = ""
                irregV3 = ""
                meaningInputs.add("")
                exampleText = ""

                val rawPrefill = prefillText?.trim().orEmpty()
                if (rawPrefill.isNotEmpty()) {
                    val lower = rawPrefill.lowercase()
                    val irregMatch = WordData.IRREGULAR_VERBS.firstOrNull { iv ->
                        iv.v1 == lower || iv.v2.split("/").any { it.trim() == lower } || iv.v3 == lower
                    }
                    val phrasalMatch = WordData.PHRASAL_VERBS.firstOrNull { it.phrase == lower }

                    when {
                        phrasalMatch != null || lower.contains(' ') -> {
                            entryType = EntryType.PHRASAL
                            phrasalText = rawPrefill
                            phrasalTag = phrasalMatch?.pattern.orEmpty()
                            val tag = if (activeTagId != "all") activeTagId
                                else if (tags.any { it.id == "phrasal" }) "phrasal" else "general"
                            selectedTagIds.add(tag)
                        }
                        irregMatch != null -> {
                            entryType = EntryType.IRREGULAR
                            irregV1 = irregMatch.v1
                            irregV2 = irregMatch.v2
                            irregV3 = irregMatch.v3
                            val tag = if (activeTagId != "all") activeTagId
                                else if (tags.any { it.id == "irregular" }) "irregular" else "general"
                            selectedTagIds.add(tag)
                        }
                        else -> {
                            entryType = EntryType.WORD
                            wordText = rawPrefill
                            val (forms, matched) = dictionaryEngine.extractWordForms(rawPrefill)
                            formNoun = forms.noun
                            formVerb = forms.verb
                            formAdj = forms.adjective
                            formAdv = forms.adverb
                            val autoInfl = dictionaryEngine.extractInflections(rawPrefill, forms)
                            inflPlural = autoInfl.plural
                            inflThirdPerson = autoInfl.thirdPerson
                            inflIng = autoInfl.presentParticiple
                            inflPast = autoInfl.pastTense
                            inflComp = autoInfl.comparative
                            inflSup = autoInfl.superlative
                            wordFormHint = if (matched) "Forms detected (editable)" else "Enter forms manually if needed"
                            selectedTagIds.add(if (activeTagId != "all") activeTagId else "general")
                        }
                    }
                } else {
                    val initialTag = if (activeTagId != "all") activeTagId else "general"
                    selectedTagIds.add(initialTag)
                    entryType = when (activeTagId) {
                        "phrasal" -> EntryType.PHRASAL
                        "irregular" -> EntryType.IRREGULAR
                        else -> EntryType.WORD
                    }
                }
            }
        }
    }

    // Re-extract forms if dictionary finishes loading right after cold PROCESS_TEXT launch
    LaunchedEffect(dictWordCount) {
        if (visible && editingEntry == null && entryType == EntryType.WORD && wordText.trim().length >= 2) {
            if (formNoun.isEmpty() && formVerb.isEmpty() && formAdj.isEmpty() && formAdv.isEmpty()) {
                val (forms, matched) = dictionaryEngine.extractWordForms(wordText.trim())
                formNoun = forms.noun
                formVerb = forms.verb
                formAdj = forms.adjective
                formAdv = forms.adverb
                if (matched) wordFormHint = "Forms detected (editable)"
            }
        }
    }

    val candidateKey = when (entryType) {
        EntryType.WORD -> wordText.trim().lowercase()
        EntryType.PHRASAL -> phrasalText.trim().lowercase()
        EntryType.IRREGULAR -> irregV1.trim().ifEmpty { irregV2.trim().ifEmpty { irregV3.trim() } }.lowercase()
    }
    val extraCandidateForms = when (entryType) {
        EntryType.WORD -> listOf(
            formNoun, formVerb, formAdj, formAdv,
            inflPlural, inflThirdPerson, inflIng, inflPast, inflComp, inflSup
        )
        EntryType.IRREGULAR -> listOf(irregV1, irregV2, irregV3)
        EntryType.PHRASAL -> emptyList()
    }
    val duplicateEntry = remember(
        candidateKey,
        extraCandidateForms,
        existingEntries,
        editingEntry
    ) {
        if (candidateKey.isEmpty() && extraCandidateForms.all { it.isBlank() }) null
        else WordFamilyMatcher.findMatchingEntry(
            candidateWord = candidateKey,
            existingEntries = existingEntries,
            dictionaryEngine = dictionaryEngine,
            excludeId = editingEntry?.id,
            extraCandidateForms = extraCandidateForms
        )
    }

    fun applyForms(word: String) {
        val (forms, matched) = dictionaryEngine.extractWordForms(word)
        formNoun = forms.noun
        formVerb = forms.verb
        formAdj = forms.adjective
        formAdv = forms.adverb
        val infl = dictionaryEngine.extractInflections(word, forms)
        inflPlural = infl.plural
        inflThirdPerson = infl.thirdPerson
        inflIng = infl.presentParticiple
        inflPast = infl.pastTense
        inflComp = infl.comparative
        inflSup = infl.superlative
        wordFormHint = if (matched) "Forms detected (editable)" else "Enter forms manually if needed"
    }

    fun addPreposition(raw: String) {
        val clean = raw.trim().lowercase()
        if (clean.isNotEmpty() && clean !in prepositions) {
            prepositions.add(clean)
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        prepInput = ""
    }

    fun addSynonym(raw: String) {
        val clean = raw.trim().lowercase()
        if (clean.isNotEmpty() && clean !in synonyms) {
            synonyms.add(clean)
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        synInput = ""
        synSugs = emptyList()
    }

    fun addAntonym(raw: String) {
        val clean = raw.trim().lowercase()
        if (clean.isNotEmpty() && clean !in antonyms) {
            antonyms.add(clean)
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        antInput = ""
        antSugs = emptyList()
    }

    fun lookupIrregular(query: String) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            irregSugs = emptyList()
            return
        }
        val exact = WordData.IRREGULAR_VERBS.firstOrNull { iv ->
            iv.v1 == q || iv.v2.split("/").any { it.trim() == q } || iv.v3 == q
        }
        if (exact != null) {
            irregV1 = exact.v1
            irregV2 = exact.v2
            irregV3 = exact.v3
        }
        val matches = WordData.IRREGULAR_VERBS
            .filter { it.v1.startsWith(q) || it.v2.startsWith(q) || it.v3.startsWith(q) }
            .take(6)
            .map { Triple(it.v1, it.v2, it.v3) }
        irregSugs = if (exact != null && matches.size == 1) emptyList() else matches
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(FastMotion.fastTween(110)),
            exit = fadeOut(FastMotion.fastTween(100))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(c.scrim)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
            )
        }

        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = FastMotion.snappySpring()
            ),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = FastMotion.fastTween(130)
            ),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
                    .imePadding()
                    .navigationBarsPadding()
                    .ambientGlow(c.glowPrimary, cornerRadius = 24.dp, blurRadius = 26.dp, offsetY = (-2).dp)
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .background(c.bgElevated)
                    .border(
                        BorderStroke(1.dp, c.border),
                        RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                    )
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 10.dp, bottom = 4.dp)
                        .width(38.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(c.borderStrong)
                        .align(Alignment.CenterHorizontally)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 12.dp, top = 4.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (editingEntry != null) "Edit Entry" else "New Entry",
                        fontFamily = FontFamily.Serif,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                        color = c.ink
                    )
                    SmallIconButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = "Close",
                        onClick = onDismiss
                    )
                }

                HorizontalDivider(thickness = 1.dp, color = c.border)

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .heightIn(max = 560.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(13.dp))
                            .background(c.bgSoft)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        EntryType.entries.forEach { type ->
                            val selected = entryType == type
                            val segBg by animateColorAsState(
                                targetValue = if (selected) c.bgElevated else Color.Transparent,
                                animationSpec = FastMotion.fastTween(110),
                                label = "segBg"
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(segBg)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        entryType = type
                                        wordSugs = emptyList()
                                        phrasalSugs = emptyList()
                                        irregSugs = emptyList()
                                        if (editingEntry == null && activeTagId == "all" && selectedTagIds.size <= 1) {
                                            val currentOnly = selectedTagIds.firstOrNull()
                                            if (currentOnly in listOf(null, "general", "phrasal", "irregular")) {
                                                selectedTagIds.clear()
                                                val autoTag = when {
                                                    type == EntryType.PHRASAL && tags.any { it.id == "phrasal" } -> "phrasal"
                                                    type == EntryType.IRREGULAR && tags.any { it.id == "irregular" } -> "irregular"
                                                    else -> "general"
                                                }
                                                selectedTagIds.add(autoTag)
                                            }
                                        }
                                    }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = type.label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (selected) c.ink else c.inkSecondary,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FieldHeader("TAGS", "Select one or more")
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            tags.forEach { tag ->
                                val selected = tag.id in selectedTagIds
                                SelectablePill(
                                    text = tag.name,
                                    selected = selected,
                                    showCheckmark = selected,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        if (selected) {
                                            if (selectedTagIds.size > 1) {
                                                selectedTagIds.remove(tag.id)
                                            } else {
                                                onShowToast("At least one tag is required")
                                            }
                                        } else {
                                            selectedTagIds.add(tag.id)
                                        }
                                    }
                                )
                            }
                        }
                    }

                    when (entryType) {
                        EntryType.WORD -> {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                FieldHeader("WORD", wordFormHint)
                                WarmInputField(
                                    value = wordText,
                                    onValueChange = { next ->
                                        wordText = next
                                        val trimmed = next.trim()
                                        if (trimmed.length >= 2) {
                                            applyForms(trimmed)
                                            val matches = dictionaryEngine.searchPrefix(trimmed, 6)
                                            wordSugs = if (matches.size == 1 && matches[0] == trimmed.lowercase()) {
                                                emptyList()
                                            } else {
                                                matches
                                            }
                                        } else {
                                            formNoun = ""
                                            formVerb = ""
                                            formAdj = ""
                                            formAdv = ""
                                            inflPlural = ""
                                            inflThirdPerson = ""
                                            inflIng = ""
                                            inflPast = ""
                                            inflComp = ""
                                            inflSup = ""
                                            wordFormHint = "Auto-detects forms offline"
                                            wordSugs = emptyList()
                                        }
                                    },
                                    placeholder = "e.g. resilient, clarify, decide...",
                                    isSerifHeadword = true
                                )
                                SuggestionsList(
                                    items = wordSugs.map { it to "word" },
                                    onPick = { picked, _ ->
                                        wordText = picked
                                        wordSugs = emptyList()
                                        applyForms(picked)
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                )
                            }

                            DuplicateBanner(
                                duplicate = duplicateEntry,
                                onOpen = { dup -> onOpenExisting(dup) }
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                FieldHeader("WORD FORMS", "Use commas for multiple (e.g. satisfied, satisfying)")
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    MiniFormField("NOUN", formNoun, { formNoun = it }, Modifier.weight(1f))
                                    MiniFormField("VERB", formVerb, { formVerb = it }, Modifier.weight(1f))
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    MiniFormField("ADJECTIVE", formAdj, { formAdj = it }, Modifier.weight(1f))
                                    MiniFormField("ADVERB", formAdv, { formAdv = it }, Modifier.weight(1f))
                                }
                            }

                            val hasAnyInfl = inflPlural.isNotBlank() || inflThirdPerson.isNotBlank() ||
                                inflIng.isNotBlank() || inflPast.isNotBlank() ||
                                inflComp.isNotBlank() || inflSup.isNotBlank()
                            if (hasAnyInfl || showInflectionEditor || wordText.trim().length >= 2) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "INFLECTIONS (AUTO)",
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 10.5.sp,
                                            letterSpacing = 0.5.sp,
                                            color = c.inkMuted
                                        )
                                        Text(
                                            text = if (showInflectionEditor) "Done" else "Edit",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = c.ink,
                                            modifier = Modifier.clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                showInflectionEditor = !showInflectionEditor
                                            }
                                        )
                                    }
                                    if (!showInflectionEditor) {
                                        if (hasAnyInfl) {
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                if (inflPlural.isNotBlank()) FormPill("PL", inflPlural)
                                                if (inflThirdPerson.isNotBlank()) FormPill("3SG", inflThirdPerson)
                                                if (inflIng.isNotBlank()) FormPill("-ING", inflIng)
                                                if (inflPast.isNotBlank()) FormPill("-ED", inflPast)
                                                if (inflComp.isNotBlank()) FormPill("COMP", inflComp)
                                                if (inflSup.isNotBlank()) FormPill("SUP", inflSup)
                                            }
                                        }
                                    } else {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            MiniFormField("PLURAL", inflPlural, { inflPlural = it }, Modifier.weight(1f))
                                            MiniFormField("3SG (-S)", inflThirdPerson, { inflThirdPerson = it }, Modifier.weight(1f))
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            MiniFormField("-ING", inflIng, { inflIng = it }, Modifier.weight(1f))
                                            MiniFormField("PAST (-ED)", inflPast, { inflPast = it }, Modifier.weight(1f))
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            MiniFormField("COMP (-ER)", inflComp, { inflComp = it }, Modifier.weight(1f))
                                            MiniFormField("SUP (-EST)", inflSup, { inflSup = it }, Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }

                        EntryType.PHRASAL -> {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                FieldHeader("PHRASAL VERB", "200+ built-in suggestions")
                                WarmInputField(
                                    value = phrasalText,
                                    onValueChange = { next ->
                                        phrasalText = next
                                        val q = next.trim().lowercase()
                                        phrasalSugs = if (q.isEmpty()) {
                                            emptyList()
                                        } else {
                                            WordData.PHRASAL_VERBS
                                                .filter { it.phrase.startsWith(q) || it.phrase.contains(" $q") }
                                                .take(7)
                                                .map { it.phrase to it.pattern }
                                        }
                                    },
                                    placeholder = "e.g. carry out, put off, come across...",
                                    isSerifHeadword = true
                                )
                                SuggestionsList(
                                    items = phrasalSugs,
                                    onPick = { pv, pattern ->
                                        phrasalText = pv
                                        phrasalTag = pattern
                                        phrasalSugs = emptyList()
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                )
                            }

                            DuplicateBanner(
                                duplicate = duplicateEntry,
                                onOpen = { dup -> onOpenExisting(dup) }
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                FieldHeader("PATTERN (OPTIONAL)")
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("Separable", "Inseparable", "3-Part").forEach { tag ->
                                        SelectablePill(
                                            text = tag,
                                            selected = phrasalTag == tag,
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                phrasalTag = if (phrasalTag == tag) "" else tag
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        EntryType.IRREGULAR -> {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                FieldHeader("IRREGULAR VERB FORMS", "Type V1, V2, or V3 to auto-fill")
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    MiniFormField(
                                        label = "V1 (BASE)",
                                        value = irregV1,
                                        onValueChange = { irregV1 = it; lookupIrregular(it) },
                                        modifier = Modifier.weight(1f),
                                        placeholder = "write"
                                    )
                                    MiniFormField(
                                        label = "V2 (PAST)",
                                        value = irregV2,
                                        onValueChange = { irregV2 = it; lookupIrregular(it) },
                                        modifier = Modifier.weight(1f),
                                        placeholder = "wrote"
                                    )
                                    MiniFormField(
                                        label = "V3 (PART.)",
                                        value = irregV3,
                                        onValueChange = { irregV3 = it; lookupIrregular(it) },
                                        modifier = Modifier.weight(1f),
                                        placeholder = "written"
                                    )
                                }
                                SuggestionsList(
                                    items = irregSugs.map { (a, b, d) -> "$a -> $b -> $d" to "V1-V3" },
                                    onPick = { label, _ ->
                                        val parts = label.split(" -> ")
                                        if (parts.size == 3) {
                                            irregV1 = parts[0]
                                            irregV2 = parts[1]
                                            irregV3 = parts[2]
                                            irregSugs = emptyList()
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                    }
                                )
                            }

                            DuplicateBanner(
                                duplicate = duplicateEntry,
                                onOpen = { dup -> onOpenExisting(dup) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(c.bgSoft)
                            .border(1.dp, c.border, RoundedCornerShape(12.dp))
                            .clickable(enabled = !isFetchingOnline) {
                                val targetWord = when (entryType) {
                                    EntryType.WORD -> wordText.trim()
                                    EntryType.PHRASAL -> phrasalText.trim()
                                    EntryType.IRREGULAR -> irregV1.trim().ifEmpty { irregV2.trim().ifEmpty { irregV3.trim() } }
                                }
                                if (targetWord.isEmpty()) {
                                    onShowToast("Enter a word first")
                                    return@clickable
                                }
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                isFetchingOnline = true
                                scope.launch {
                                    val result = OnlineWordLookup.fetch(targetWord)
                                    isFetchingOnline = false
                                    result.onSuccess { data ->
                                        if (data.meanings.isNotEmpty()) {
                                            val hasExisting = meaningInputs.any { it.isNotBlank() }
                                            if (!hasExisting) {
                                                meaningInputs.clear()
                                                meaningInputs.addAll(data.meanings)
                                            } else {
                                                val existingSet = meaningInputs.map { it.trim().lowercase() }.toSet()
                                                data.meanings.forEach { m ->
                                                    if (m.trim().lowercase() !in existingSet) {
                                                        meaningInputs.add(m)
                                                    }
                                                }
                                            }
                                        }
                                        if (data.example.isNotBlank() && exampleText.isBlank()) {
                                            exampleText = data.example
                                        }
                                        data.synonyms.forEach { s ->
                                            if (s !in synonyms) synonyms.add(s)
                                        }
                                        data.antonyms.forEach { a ->
                                            if (a !in antonyms) antonyms.add(a)
                                        }
                                        onShowToast("Fetched details for $targetWord")
                                    }.onFailure { err ->
                                        onShowToast(err.message ?: "Online lookup failed")
                                    }
                                }
                            }
                            .padding(horizontal = 13.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloudDownload,
                            contentDescription = null,
                            tint = c.ink,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = if (isFetchingOnline) "Fetching from online dictionary..." else "Auto-fill Meaning, Example & Syn/Ant Online",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = c.ink
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FieldHeader("MEANINGS", "Add one or more definitions")
                        meaningInputs.forEachIndexed { idx, mVal ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                WarmInputField(
                                    value = mVal,
                                    onValueChange = { meaningInputs[idx] = it },
                                    placeholder = if (idx == 0) "Write your own meaning or nuance..." else "Additional meaning #${idx + 1}...",
                                    singleLine = false,
                                    minHeight = if (idx == 0) 68.dp else 54.dp,
                                    modifier = Modifier.weight(1f)
                                )
                                if (meaningInputs.size > 1) {
                                    SmallIconButton(
                                        icon = Icons.Rounded.Close,
                                        contentDescription = "Remove meaning",
                                        onClick = {
                                            meaningInputs.removeAt(idx)
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                    )
                                }
                            }
                        }
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(c.bgSoft)
                                .clickable {
                                    meaningInputs.add("")
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = c.inkSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Add another meaning",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = c.inkSecondary
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FieldHeader("PREPOSITIONS", "Comma or Done to add (e.g. in, with, on)")
                        WarmInputField(
                            value = prepInput,
                            onValueChange = { raw ->
                                if (raw.contains(",")) {
                                    raw.split(",").forEach { addPreposition(it) }
                                } else {
                                    prepInput = raw
                                }
                            },
                            placeholder = "e.g. in, on, with, interested in...",
                            imeAction = ImeAction.Done,
                            onImeAction = { addPreposition(prepInput) }
                        )
                        RemovableChipList(
                            items = prepositions,
                            onRemove = { index ->
                                prepositions.removeAt(index)
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FieldHeader("EXAMPLE", "Optional sentence")
                        WarmInputField(
                            value = exampleText,
                            onValueChange = { exampleText = it },
                            placeholder = "Write an example sentence in context...",
                            singleLine = false,
                            minHeight = 60.dp
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FieldHeader("SYNONYMS", "Offline dictionary suggestions")
                        WarmInputField(
                            value = synInput,
                            onValueChange = { raw ->
                                if (raw.contains(",")) {
                                    raw.split(",").forEach { addSynonym(it) }
                                } else {
                                    synInput = raw
                                    val q = raw.trim().lowercase()
                                    if (q.isEmpty()) {
                                        synSugs = emptyList()
                                    } else {
                                        val exclude = HashSet<String>(synonyms)
                                        if (candidateKey.isNotEmpty()) exclude.add(candidateKey)
                                        synSugs = dictionaryEngine.searchPrefix(q, 8, exclude)
                                    }
                                }
                            },
                            placeholder = "Type to add a synonym...",
                            imeAction = ImeAction.Done,
                            onImeAction = { addSynonym(synInput) }
                        )
                        SuggestionsList(
                            items = synSugs.map { it to "+ add" },
                            onPick = { picked, _ -> addSynonym(picked) }
                        )
                        RemovableChipList(
                            items = synonyms,
                            onRemove = { index ->
                                synonyms.removeAt(index)
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FieldHeader("ANTONYMS", "Offline dictionary suggestions")
                        WarmInputField(
                            value = antInput,
                            onValueChange = { raw ->
                                if (raw.contains(",")) {
                                    raw.split(",").forEach { addAntonym(it) }
                                } else {
                                    antInput = raw
                                    val q = raw.trim().lowercase()
                                    if (q.isEmpty()) {
                                        antSugs = emptyList()
                                    } else {
                                        val exclude = HashSet<String>(antonyms)
                                        if (candidateKey.isNotEmpty()) exclude.add(candidateKey)
                                        antSugs = dictionaryEngine.searchPrefix(q, 8, exclude)
                                    }
                                }
                            },
                            placeholder = "Type to add an antonym...",
                            imeAction = ImeAction.Done,
                            onImeAction = { addAntonym(antInput) }
                        )
                        SuggestionsList(
                            items = antSugs.map { it to "+ add" },
                            onPick = { picked, _ -> addAntonym(picked) }
                        )
                        RemovableChipList(
                            items = antonyms,
                            onRemove = { index ->
                                antonyms.removeAt(index)
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        )
                    }
                }

                HorizontalDivider(thickness = 1.dp, color = c.border)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (editingEntry != null) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(c.dangerBg)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onDelete(editingEntry.id)
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = "Delete",
                                color = c.danger,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    PrimaryPillButton(
                        text = when {
                            duplicateEntry != null -> "Already in Wordbook"
                            editingEntry != null -> "Update Entry"
                            else -> "Save to Wordbook"
                        },
                        onClick = {
                            if (prepInput.isNotBlank()) addPreposition(prepInput)
                            if (synInput.isNotBlank()) addSynonym(synInput)
                            if (antInput.isNotBlank()) addAntonym(antInput)

                            if (duplicateEntry != null) {
                                onShowToast("Already in wordbook as \"${duplicateEntry.displayHeadword}\"")
                                return@PrimaryPillButton
                            }

                            val finalWord: String
                            var forms: WordForms? = null
                            var inflections: InflectedForms? = null
                            var irreg: IrregularForms? = null
                            var pTag = ""

                            when (entryType) {
                                EntryType.WORD -> {
                                    finalWord = wordText.trim()
                                    if (finalWord.isEmpty()) {
                                        onShowToast("Please enter a word")
                                        return@PrimaryPillButton
                                    }
                                    forms = WordForms(
                                        noun = formNoun.trim(),
                                        verb = formVerb.trim(),
                                        adjective = formAdj.trim(),
                                        adverb = formAdv.trim()
                                    )
                                    inflections = InflectedForms(
                                        plural = inflPlural.trim(),
                                        thirdPerson = inflThirdPerson.trim(),
                                        presentParticiple = inflIng.trim(),
                                        pastTense = inflPast.trim(),
                                        comparative = inflComp.trim(),
                                        superlative = inflSup.trim()
                                    ).takeIf { it.hasAny }
                                }
                                EntryType.PHRASAL -> {
                                    finalWord = phrasalText.trim()
                                    if (finalWord.isEmpty()) {
                                        onShowToast("Please enter a phrasal verb")
                                        return@PrimaryPillButton
                                    }
                                    pTag = phrasalTag
                                }
                                EntryType.IRREGULAR -> {
                                    val v1 = irregV1.trim()
                                    val v2 = irregV2.trim()
                                    val v3 = irregV3.trim()
                                    if (v1.isEmpty() && v2.isEmpty() && v3.isEmpty()) {
                                        onShowToast("Please enter at least one verb form")
                                        return@PrimaryPillButton
                                    }
                                    finalWord = v1.ifEmpty { v2.ifEmpty { v3 } }
                                    irreg = IrregularForms(v1, v2, v3)
                                }
                            }

                            val finalTags = selectedTagIds.distinct().ifEmpty { listOf("general") }

                            val record = WordEntry(
                                id = editingEntry?.id ?: "e_${System.currentTimeMillis()}_${(100..999).random()}",
                                type = entryType,
                                tagIds = finalTags,
                                word = finalWord,
                                forms = forms,
                                inflections = inflections,
                                phrasalTag = pTag,
                                irregular = irreg,
                                meaning = meaningInputs.map { it.trim() }.firstOrNull { it.isNotEmpty() }.orEmpty(),
                                meanings = meaningInputs.map { it.trim() }.filter { it.isNotEmpty() },
                                prepositions = prepositions.toList(),
                                example = exampleText.trim(),
                                synonyms = synonyms.toList(),
                                antonyms = antonyms.toList(),
                                updatedAt = System.currentTimeMillis()
                            )
                            onSave(record)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .alpha(if (duplicateEntry != null) 0.45f else 1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun DuplicateBanner(
    duplicate: WordEntry?,
    onOpen: (WordEntry) -> Unit
) {
    val c = LocalWordbookColors.current
    AnimatedVisibility(
        visible = duplicate != null,
        enter = fadeIn(FastMotion.fastTween(100)) + expandVertically(FastMotion.snappySpring()),
        exit = fadeOut(FastMotion.fastTween(80)) + shrinkVertically(FastMotion.fastTween(90))
    ) {
        val dup = duplicate ?: return@AnimatedVisibility
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(c.dangerBg)
                .border(1.dp, c.danger.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Already in wordbook as \"${dup.displayHeadword}\" (same word or form).",
                color = c.danger,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            )
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(c.bgElevated)
                    .clickable { onOpen(dup) }
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "View",
                    color = c.ink,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RemovableChipList(
    items: List<String>,
    onRemove: (Int) -> Unit
) {
    val c = LocalWordbookColors.current
    if (items.isNotEmpty()) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(top = 4.dp)
        ) {
            items.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(c.bgSoft)
                        .border(1.dp, c.border, CircleShape)
                        .padding(start = 11.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(text = item, fontSize = 13.sp, color = c.ink)
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .clickable { onRemove(index) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Remove",
                            tint = c.inkMuted,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }
    }
}

/* ===================== TAG CREATE / EDIT DIALOG ===================== */

@Composable
fun TagModalDialog(
    visible: Boolean,
    editingTag: TagItem?,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    val c = LocalWordbookColors.current
    var name by remember { mutableStateOf("") }

    LaunchedEffect(visible, editingTag) {
        if (visible) name = editingTag?.name ?: ""
    }

    CenteredModalShell(visible = visible, onDismiss = onDismiss) {
        Text(
            text = if (editingTag != null) "Edit Tag" else "New Tag",
            fontFamily = FontFamily.Serif,
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            color = c.ink
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (editingTag != null) {
                "Rename this custom tag or delete it (words keep their other tags or fall back to General)."
            } else {
                "Create a tag to organize words. Each word can belong to multiple tags."
            },
            fontSize = 13.5.sp,
            lineHeight = 19.sp,
            color = c.inkSecondary
        )
        Spacer(Modifier.height(14.dp))
        WarmInputField(
            value = name,
            onValueChange = { if (it.length <= 28) name = it },
            placeholder = "Tag name (e.g. Academic, IELTS, Daily)...",
            imeAction = ImeAction.Done,
            onImeAction = { if (name.isNotBlank()) onConfirm(name.trim()) }
        )
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
            if (editingTag != null) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(c.dangerBg)
                        .clickable { onDelete(editingTag.id) }
                        .padding(horizontal = 13.dp, vertical = 9.dp)
                ) {
                    Text("Delete", color = c.danger, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
                Spacer(Modifier.weight(1f))
            }
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onDismiss)
                    .padding(horizontal = 14.dp, vertical = 9.dp)
            ) {
                Text("Cancel", color = c.inkSecondary, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
            }
            Spacer(Modifier.width(6.dp))
            PrimaryPillButton(
                text = if (editingTag != null) "Save" else "Create",
                onClick = { if (name.isNotBlank()) onConfirm(name.trim()) },
                verticalPadding = 10.dp,
                horizontalPadding = 20.dp
            )
        }
    }
}

/* ===================== SETTINGS & GLOW DIALOG ===================== */

@Composable
fun SettingsModalDialog(
    visible: Boolean,
    wordCount: Int,
    isFullDict: Boolean,
    savedEntriesCount: Int,
    tagsCount: Int,
    glowEnabled: Boolean,
    onToggleGlow: (Boolean) -> Unit,
    onRedownloadDict: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onExportMarkdown: () -> Unit,
    onImportMarkdown: () -> Unit,
    onDismiss: () -> Unit
) {
    val c = LocalWordbookColors.current
    val haptic = LocalHapticFeedback.current
    val formattedCount = remember(wordCount) {
        NumberFormat.getIntegerInstance().format(wordCount)
    }

    CenteredModalShell(visible = visible, onDismiss = onDismiss) {
        Text(
            text = "Minevra Wordbook",
            fontFamily = FontFamily.Serif,
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            color = c.ink
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Native offline English vocabulary notebook.",
            fontSize = 13.5.sp,
            color = c.inkSecondary
        )
        Spacer(Modifier.height(14.dp))

        InfoStatRow("Offline Dictionary", "$formattedCount (${if (isFullDict) "Full" else "Core"})")
        HorizontalDivider(thickness = 1.dp, color = c.border)
        InfoStatRow("Saved Entries", savedEntriesCount.toString())
        HorizontalDivider(thickness = 1.dp, color = c.border)
        InfoStatRow("Tags", tagsCount.toString())
        HorizontalDivider(thickness = 1.dp, color = c.border)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = "Glow Effects",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = c.ink
                )
                Text(
                    text = "Soft ambient lighting on buttons & cards",
                    fontSize = 11.5.sp,
                    color = c.inkMuted
                )
            }
            Switch(
                checked = glowEnabled,
                onCheckedChange = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleGlow(it)
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = c.accentInk,
                    checkedTrackColor = c.accent,
                    uncheckedThumbColor = c.inkMuted,
                    uncheckedTrackColor = c.bgSoft,
                    uncheckedBorderColor = c.borderStrong
                )
            )
        }

        Spacer(Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 290.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SecondaryPillButton(
                text = "Refresh Offline Dictionary",
                icon = Icons.Rounded.Refresh,
                onClick = onRedownloadDict,
                modifier = Modifier.fillMaxWidth()
            )
            SecondaryPillButton(
                text = "Export Backup (JSON)",
                icon = Icons.Rounded.Download,
                onClick = onExportBackup,
                modifier = Modifier.fillMaxWidth()
            )
            SecondaryPillButton(
                text = "Import Backup (JSON)",
                icon = Icons.Rounded.Upload,
                onClick = onImportBackup,
                modifier = Modifier.fillMaxWidth()
            )
            SecondaryPillButton(
                text = "Export Markdown (.md)",
                icon = Icons.Rounded.Description,
                onClick = onExportMarkdown,
                modifier = Modifier.fillMaxWidth()
            )
            SecondaryPillButton(
                text = "Import Markdown (.md)",
                icon = Icons.Rounded.Upload,
                onClick = onImportMarkdown,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(14.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            PrimaryPillButton(
                text = "Done",
                onClick = onDismiss,
                verticalPadding = 9.dp,
                horizontalPadding = 22.dp
            )
        }
    }
}

/* ===================== SHARED PRIMITIVES ===================== */

@Composable
private fun CenteredModalShell(
    visible: Boolean,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    val c = LocalWordbookColors.current
    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(FastMotion.fastTween(100)),
            exit = fadeOut(FastMotion.fastTween(90))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(c.scrim)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
            )
        }

        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(FastMotion.fastTween(100)) + scaleIn(
                initialScale = 0.94f,
                animationSpec = FastMotion.snappySpring()
            ),
            exit = fadeOut(FastMotion.fastTween(90)) + scaleOut(
                targetScale = 0.95f,
                animationSpec = FastMotion.fastTween(90)
            ),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 390.dp)
                    .ambientGlow(c.glowPrimary, cornerRadius = 24.dp, blurRadius = 24.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(c.bgElevated)
                    .border(1.dp, c.border, RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
private fun InfoStatRow(label: String, value: String) {
    val c = LocalWordbookColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 13.5.sp, color = c.ink)
        Text(
            text = value,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            color = c.inkSecondary
        )
    }
}

@Composable
private fun FieldHeader(title: String, hint: String? = null) {
    val c = LocalWordbookColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.5.sp,
            letterSpacing = 0.5.sp,
            color = c.inkMuted
        )
        if (!hint.isNullOrBlank()) {
            Text(
                text = hint,
                fontSize = 11.5.sp,
                color = c.inkMuted
            )
        }
    }
}

@Composable
private fun MiniFormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "—"
) {
    val c = LocalWordbookColors.current
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            letterSpacing = 0.4.sp,
            color = c.inkMuted
        )
        WarmInputField(
            value = value,
            onValueChange = onValueChange,
            placeholder = placeholder,
            fontSize = 13.5.sp,
            verticalPadding = 9.dp,
            horizontalPadding = 10.dp,
            cornerRadius = 10.dp
        )
    }
}

@Composable
fun WarmInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    isSerifHeadword: Boolean = false,
    singleLine: Boolean = true,
    minHeight: Dp = 0.dp,
    fontSize: androidx.compose.ui.unit.TextUnit = if (isSerifHeadword) 20.sp else 14.5.sp,
    verticalPadding: Dp = 11.dp,
    horizontalPadding: Dp = 13.dp,
    cornerRadius: Dp = 12.dp,
    imeAction: ImeAction = if (singleLine) ImeAction.Next else ImeAction.Default,
    onImeAction: (() -> Unit)? = null
) {
    val c = LocalWordbookColors.current
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = singleLine,
        cursorBrush = SolidColor(c.accent),
        textStyle = TextStyle(
            color = c.ink,
            fontSize = fontSize,
            fontFamily = if (isSerifHeadword) FontFamily.Serif else FontFamily.SansSerif,
            lineHeight = if (isSerifHeadword) 24.sp else 21.sp
        ),
        keyboardOptions = KeyboardOptions(imeAction = imeAction),
        keyboardActions = KeyboardActions(
            onDone = { onImeAction?.invoke() },
            onSearch = { onImeAction?.invoke() }
        ),
        decorationBox = { innerTextField ->
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .heightIn(min = minHeight)
                    .clip(RoundedCornerShape(cornerRadius))
                    .background(c.bg)
                    .border(1.dp, c.border, RoundedCornerShape(cornerRadius))
                    .padding(horizontal = horizontalPadding, vertical = verticalPadding),
                contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        color = c.inkMuted,
                        fontSize = fontSize,
                        fontFamily = if (isSerifHeadword) FontFamily.Serif else FontFamily.SansSerif,
                        maxLines = if (singleLine) 1 else 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                innerTextField()
            }
        }
    )
}

@Composable
private fun SuggestionsList(
    items: List<Pair<String, String>>,
    onPick: (String, String) -> Unit
) {
    val c = LocalWordbookColors.current
    AnimatedVisibility(
        visible = items.isNotEmpty(),
        enter = fadeIn(FastMotion.fastTween(90)) + expandVertically(FastMotion.snappySpring()),
        exit = fadeOut(FastMotion.fastTween(80)) + shrinkVertically(FastMotion.fastTween(90))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(c.bgElevated)
                .border(1.dp, c.borderStrong, RoundedCornerShape(12.dp))
        ) {
            items.forEachIndexed { idx, (label, sub) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPick(label, sub) }
                        .padding(horizontal = 13.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = label,
                        fontSize = 14.sp,
                        color = c.ink,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = sub,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = c.inkMuted
                    )
                }
                if (idx < items.lastIndex) {
                    HorizontalDivider(thickness = 1.dp, color = c.border)
                }
            }
        }
    }
}

@Composable
fun SelectablePill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    count: Int? = null,
    showCheckmark: Boolean = false,
    showAiIcon: Boolean = false,
    onAiClick: (() -> Unit)? = null,
    showEditIcon: Boolean = false,
    onEditClick: (() -> Unit)? = null
) {
    val c = LocalWordbookColors.current
    val bg by animateColorAsState(
        targetValue = if (selected) c.accent else c.bgElevated,
        animationSpec = FastMotion.fastTween(110),
        label = "pillBg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) c.accentInk else c.inkSecondary,
        animationSpec = FastMotion.fastTween(110),
        label = "pillFg"
    )

    Row(
        modifier = Modifier
            .then(
                if (selected) Modifier.ambientGlow(c.glowPrimary, cornerRadius = 99.dp, blurRadius = 10.dp, offsetY = 1.dp)
                else Modifier
            )
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, if (selected) c.accent else c.border, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (showCheckmark) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(13.dp)
            )
        }
        Text(
            text = text,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = fg
        )
        if (count != null) {
            Text(
                text = count.toString(),
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = fg.copy(alpha = 0.72f)
            )
        }
        if (showAiIcon && onAiClick != null) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = "Ask AI about tag",
                tint = fg.copy(alpha = 0.9f),
                modifier = Modifier
                    .size(14.dp)
                    .clickable(onClick = onAiClick)
            )
        }
        if (showEditIcon && onEditClick != null) {
            Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = "Edit tag",
                tint = fg.copy(alpha = 0.8f),
                modifier = Modifier
                    .size(14.dp)
                    .clickable(onClick = onEditClick)
            )
        }
    }
}

@Composable
fun SmallIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    active: Boolean = false,
    subtleActive: Boolean = false
) {
    val c = LocalWordbookColors.current
    val bg by animateColorAsState(
        targetValue = when {
            active -> c.accent
            subtleActive -> c.bgSoft
            else -> Color.Transparent
        },
        animationSpec = FastMotion.fastTween(100),
        label = "iconBtnBg"
    )
    val tint by animateColorAsState(
        targetValue = when {
            active -> c.accentInk
            subtleActive -> c.ink
            else -> c.inkSecondary
        },
        animationSpec = FastMotion.fastTween(100),
        label = "iconBtnTint"
    )
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
fun PrimaryPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    verticalPadding: Dp = 13.dp,
    horizontalPadding: Dp = 18.dp
) {
    val c = LocalWordbookColors.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.965f else 1f,
        animationSpec = FastMotion.snappySpring(),
        label = "btnScale"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .ambientGlow(c.glowPrimary, cornerRadius = 99.dp, blurRadius = 12.dp, offsetY = 2.dp)
            .clip(CircleShape)
            .background(c.accent)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = horizontalPadding, vertical = verticalPadding),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = c.accentInk,
            fontSize = 14.5.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun SecondaryPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    val c = LocalWordbookColors.current
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(c.bgSoft)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = c.inkSecondary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(7.dp))
        }
        Text(
            text = text,
            color = c.ink,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
