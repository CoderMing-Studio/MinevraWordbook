package com.minevra.wordbook.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MergeType
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minevra.wordbook.data.DuplicateFormConflict
import com.minevra.wordbook.data.SnapshotDiff
import com.minevra.wordbook.data.WordEntry
import com.minevra.wordbook.data.WordbookSnapshot
import com.minevra.wordbook.data.WordbookStorage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ApprovedMergeAction(
    val keepId: String,
    val mergeId: String
)

/**
 * Interactive one-time Wordbook schema upgrade sheet:
 * - Shows how many words will receive automatic inflections
 * - Lists detected duplicate word-family/form pairs so the user can approve/swap/skip merges
 * - Bumps wordbook schema version once applied so it never prompts repeatedly
 */
@Composable
fun WordbookUpgradeSheet(
    visible: Boolean,
    currentSchemaVersion: Int,
    targetSchemaVersion: Int,
    inflectionUpgradeCount: Int,
    duplicateConflicts: List<DuplicateFormConflict>,
    onApplyUpgrade: (List<ApprovedMergeAction>) -> Unit,
    onSkipForever: () -> Unit,
    onDismiss: () -> Unit
) {
    val c = LocalWordbookColors.current
    val haptic = LocalHapticFeedback.current

    val approvedMap = remember(visible, duplicateConflicts) {
        mutableStateMapOf<String, Boolean>().apply {
            duplicateConflicts.forEach { put(it.id, true) }
        }
    }
    val swappedMap = remember(visible, duplicateConflicts) {
        mutableStateMapOf<String, Boolean>()
    }

    LaunchedEffect(visible, duplicateConflicts) {
        if (visible) {
            approvedMap.clear()
            swappedMap.clear()
            duplicateConflicts.forEach { approvedMap[it.id] = true }
        }
    }

    BackHandler(enabled = visible) { onDismiss() }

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
                    .navigationBarsPadding()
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Wordbook Upgrade",
                                fontFamily = FontFamily.Serif,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Medium,
                                color = c.ink
                            )
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(c.accent.copy(alpha = 0.14f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "v$currentSchemaVersion → v$targetSchemaVersion",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = c.ink
                                )
                            }
                        }
                        Text(
                            text = "One-time upgrade · A safety backup is saved automatically",
                            fontSize = 12.sp,
                            color = c.inkMuted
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
                        .weight(1f, fill = false)
                        .heightIn(max = 480.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Inflections upgrade summary
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(c.bgSoft)
                            .border(1.dp, c.border, RoundedCornerShape(14.dp))
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF1CB0F6).copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoFixHigh,
                                contentDescription = null,
                                tint = Color(0xFF1CB0F6),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Automatic Inflections",
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = c.ink
                            )
                            Text(
                                text = if (inflectionUpgradeCount > 0) {
                                    "$inflectionUpgradeCount ${if (inflectionUpgradeCount == 1) "word" else "words"} will get plural, -s, -ing, -ed, and comparative forms."
                                } else {
                                    "All words already have up-to-date inflections."
                                },
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp,
                                color = c.inkSecondary
                            )
                        }
                    }

                    // Duplicate word family pairs review
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "SAME-FORM DUPLICATES",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.5.sp,
                                letterSpacing = 0.6.sp,
                                color = c.inkMuted
                            )
                            Text(
                                text = "${duplicateConflicts.size} found",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.5.sp,
                                color = c.inkMuted
                            )
                        }

                        if (duplicateConflicts.isEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFF2E9E44).copy(alpha = 0.10f))
                                    .border(1.dp, Color(0xFF2E9E44).copy(alpha = 0.28f), RoundedCornerShape(14.dp))
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF2E9E44),
                                    modifier = Modifier.size(19.dp)
                                )
                                Text(
                                    text = "No duplicate word forms detected in your wordbook.",
                                    fontSize = 13.sp,
                                    color = c.ink
                                )
                            }
                        } else {
                            Text(
                                text = "Choose which pairs to merge. Meanings, examples, synonyms, and tags from both words are combined safely.",
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp,
                                color = c.inkSecondary
                            )

                            duplicateConflicts.forEach { conflict ->
                                val isChecked = approvedMap[conflict.id] ?: true
                                val isSwapped = swappedMap[conflict.id] ?: false
                                val keep = if (isSwapped) conflict.duplicateEntry else conflict.primaryEntry
                                val merge = if (isSwapped) conflict.primaryEntry else conflict.duplicateEntry

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (isChecked) c.bgSoft else c.bg)
                                        .border(
                                            1.dp,
                                            if (isChecked) c.borderStrong else c.border,
                                            RoundedCornerShape(14.dp)
                                        )
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            approvedMap[conflict.id] = !isChecked
                                        }
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = if (isChecked) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                                                contentDescription = null,
                                                tint = if (isChecked) c.accent else c.inkMuted,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Column {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = keep.displayHeadword,
                                                        fontFamily = FontFamily.Serif,
                                                        fontSize = 16.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = Color(0xFF2E9E44)
                                                    )
                                                    Icon(
                                                        imageVector = Icons.Rounded.MergeType,
                                                        contentDescription = null,
                                                        tint = c.inkMuted,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                    Text(
                                                        text = merge.displayHeadword,
                                                        fontFamily = FontFamily.Serif,
                                                        fontSize = 15.sp,
                                                        color = Color(0xFFE05A47)
                                                    )
                                                }
                                                Text(
                                                    text = "Keep \"${keep.displayHeadword}\" · Merge \"${merge.displayHeadword}\"",
                                                    fontSize = 11.5.sp,
                                                    color = c.inkMuted,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }

                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(c.bgElevated)
                                                .border(1.dp, c.border, CircleShape)
                                                .clickable {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    swappedMap[conflict.id] = !isSwapped
                                                }
                                                .padding(horizontal = 9.dp, vertical = 5.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.SwapHoriz,
                                                    contentDescription = "Swap primary",
                                                    tint = c.ink,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = "Swap",
                                                    fontSize = 11.sp,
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

                HorizontalDivider(thickness = 1.dp, color = c.border)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val selectedMergeCount = duplicateConflicts.count { approvedMap[it.id] == true }
                    PrimaryPillButton(
                        text = if (selectedMergeCount > 0) {
                            "Upgrade & Merge ($selectedMergeCount)"
                        } else {
                            "Apply Upgrade to v$targetSchemaVersion"
                        },
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val actions = duplicateConflicts.mapNotNull { conflict ->
                                if (approvedMap[conflict.id] == true) {
                                    val isSwapped = swappedMap[conflict.id] == true
                                    val keep = if (isSwapped) conflict.duplicateEntry else conflict.primaryEntry
                                    val merge = if (isSwapped) conflict.primaryEntry else conflict.duplicateEntry
                                    ApprovedMergeAction(keepId = keep.id, mergeId = merge.id)
                                } else null
                            }
                            onApplyUpgrade(actions)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    SecondaryPillButton(
                        text = "Skip & Don't Ask Again",
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSkipForever()
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

/**
 * Diff comparison screen for restoring a daily Wordbook snapshot:
 * Displays green cards (words that will be restored/added) and red cards (words that will be removed).
 */
@Composable
fun SnapshotDiffRestoreScreen(
    snapshot: WordbookSnapshot,
    currentEntries: List<WordEntry>,
    onConfirmRestore: (WordbookSnapshot) -> Unit,
    onBack: () -> Unit
) {
    val c = LocalWordbookColors.current
    val haptic = LocalHapticFeedback.current
    val diff: SnapshotDiff = remember(snapshot, currentEntries) {
        WordbookStorage.computeSnapshotDiff(currentEntries, snapshot.entries)
    }
    val dateLabel = remember(snapshot.createdAt) {
        SimpleDateFormat("MMM d, yyyy · HH:mm", Locale.US).format(Date(snapshot.createdAt))
    }

    BackHandler(onBack = onBack)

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
                    text = "Compare Version",
                    fontFamily = FontFamily.Serif,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Medium,
                    color = c.ink
                )
                Text(
                    text = "${snapshot.label} · $dateLabel",
                    fontSize = 12.sp,
                    color = c.inkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        HorizontalDivider(thickness = 1.dp, color = c.border)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Summary metrics bar
            item(key = "diff_summary") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DiffStatChip(
                        label = "Will Add",
                        value = "+${diff.willAdd.size}",
                        color = Color(0xFF2E9E44),
                        modifier = Modifier.weight(1f)
                    )
                    DiffStatChip(
                        label = "Will Remove",
                        value = "-${diff.willRemove.size}",
                        color = Color(0xFFE05A47),
                        modifier = Modifier.weight(1f)
                    )
                    DiffStatChip(
                        label = "Changed",
                        value = "~${diff.willModify.size}",
                        color = Color(0xFFFF9F1C),
                        modifier = Modifier.weight(1f)
                    )
                    DiffStatChip(
                        label = "Kept",
                        value = "${diff.unchangedCount}",
                        color = c.inkSecondary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (diff.willAdd.isEmpty() && diff.willRemove.isEmpty() && diff.willModify.isEmpty()) {
                item(key = "diff_identical") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(c.bgElevated)
                            .border(1.dp, c.border, RoundedCornerShape(18.dp))
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF2E9E44),
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = "No Differences",
                            fontFamily = FontFamily.Serif,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Medium,
                            color = c.ink
                        )
                        Text(
                            text = "This backup matches your current wordbook (${snapshot.entries.size} words).",
                            fontSize = 13.sp,
                            color = c.inkMuted
                        )
                    }
                }
            }

            // Green Cards: Words that will come back / be added
            if (diff.willAdd.isNotEmpty()) {
                item(key = "hdr_add") {
                    Text(
                        text = "WILL BE RESTORED / ADDED (${diff.willAdd.size})",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.5.sp,
                        letterSpacing = 0.6.sp,
                        color = Color(0xFF2E9E44),
                        modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                    )
                }
                items(items = diff.willAdd, key = { "add_${it.id}_${it.normalizedKey}" }) { entry ->
                    DiffEntryCard(
                        entry = entry,
                        accent = Color(0xFF2E9E44),
                        badge = "RESTORE",
                        icon = Icons.Rounded.AddCircleOutline
                    )
                }
            }

            // Red Cards: Words currently in wordbook that will be removed
            if (diff.willRemove.isNotEmpty()) {
                item(key = "hdr_remove") {
                    Text(
                        text = "WILL BE REMOVED (${diff.willRemove.size})",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.5.sp,
                        letterSpacing = 0.6.sp,
                        color = Color(0xFFE05A47),
                        modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                    )
                }
                items(items = diff.willRemove, key = { "rem_${it.id}_${it.normalizedKey}" }) { entry ->
                    DiffEntryCard(
                        entry = entry,
                        accent = Color(0xFFE05A47),
                        badge = "REMOVE",
                        icon = Icons.Rounded.RemoveCircleOutline
                    )
                }
            }

            // Modified Cards: Words that exist in both with different content
            if (diff.willModify.isNotEmpty()) {
                item(key = "hdr_mod") {
                    Text(
                        text = "WILL BE REVERTED (${diff.willModify.size})",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.5.sp,
                        letterSpacing = 0.6.sp,
                        color = Color(0xFFFF9F1C),
                        modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                    )
                }
                items(items = diff.willModify, key = { "mod_${it.snapshotEntry.id}_${it.snapshotEntry.normalizedKey}" }) { pair ->
                    DiffEntryCard(
                        entry = pair.snapshotEntry,
                        accent = Color(0xFFFF9F1C),
                        badge = "UPDATED",
                        icon = Icons.Rounded.CompareArrows
                    )
                }
            }

            item(key = "diff_spacer") {
                Spacer(Modifier.height(12.dp))
            }
        }

        HorizontalDivider(thickness = 1.dp, color = c.border)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PrimaryPillButton(
                text = "Switch to This Version (${snapshot.entries.size} words)",
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onConfirmRestore(snapshot)
                },
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "Your current wordbook will be saved as a backup before switching.",
                fontSize = 11.5.sp,
                color = c.inkMuted,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
private fun DiffStatChip(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val c = LocalWordbookColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.11f))
            .border(1.dp, color.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            fontFamily = FontFamily.Monospace,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = label,
            fontSize = 10.5.sp,
            color = c.inkMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DiffEntryCard(
    entry: WordEntry,
    accent: Color,
    badge: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    val c = LocalWordbookColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(15.dp))
            .background(accent.copy(alpha = 0.10f))
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(15.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f).padding(end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Column {
                Text(
                    text = entry.displayHeadword,
                    fontFamily = FontFamily.Serif,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium,
                    color = c.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (entry.primaryMeaning.isNotBlank()) {
                    Text(
                        text = entry.primaryMeaning,
                        fontSize = 12.5.sp,
                        color = c.inkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.18f))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                text = badge,
                fontFamily = FontFamily.Monospace,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                color = accent
            )
        }
    }
}
