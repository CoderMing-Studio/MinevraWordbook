package com.minevra.wordbook.ui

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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minevra.wordbook.data.ImportHistoryItem
import com.minevra.wordbook.data.ImportPreviewData
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ImportCenterSheet(
    visible: Boolean,
    history: List<ImportHistoryItem>,
    previewData: ImportPreviewData?,
    onPickMarkdown: () -> Unit,
    onPickJson: () -> Unit,
    onClearPreview: () -> Unit,
    onConfirmImport: (selectedNewIds: Set<String>, selectedConflictEntryIds: Set<String>) -> Unit,
    onDismiss: () -> Unit
) {
    val c = LocalWordbookColors.current
    val haptic = LocalHapticFeedback.current

    var viewingHistoryItem by remember { mutableStateOf<ImportHistoryItem?>(null) }
    val selectedNewIds = remember { mutableStateListOf<String>() }
    val selectedConflictIds = remember { mutableStateListOf<String>() }

    LaunchedEffect(previewData) {
        selectedNewIds.clear()
        selectedConflictIds.clear()
        if (previewData != null) {
            selectedNewIds.addAll(previewData.newEntries.map { it.id })
            selectedConflictIds.addAll(previewData.exampleConflicts.map { it.existingEntry.id })
            viewingHistoryItem = null
        }
    }

    LaunchedEffect(visible) {
        if (!visible) {
            viewingHistoryItem = null
        }
    }

    val dateFormatter = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()) }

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

                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 12.dp, top = 4.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (previewData != null || viewingHistoryItem != null) {
                            SmallIconButton(
                                icon = Icons.Rounded.ArrowBack,
                                contentDescription = "Back",
                                onClick = {
                                    if (previewData != null) onClearPreview()
                                    else viewingHistoryItem = null
                                }
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when {
                                    previewData != null -> "Import Preview"
                                    viewingHistoryItem != null -> viewingHistoryItem!!.fileName
                                    else -> "Import & History"
                                },
                                fontFamily = FontFamily.Serif,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Medium,
                                color = c.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = when {
                                    previewData != null -> "${previewData.fileName} (${previewData.fileType})"
                                    viewingHistoryItem != null -> dateFormatter.format(Date(viewingHistoryItem!!.timestamp))
                                    else -> "Preview before importing & review recent uploads"
                                },
                                fontSize = 12.sp,
                                color = c.inkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    SmallIconButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = "Close",
                        onClick = onDismiss
                    )
                }

                HorizontalDivider(thickness = 1.dp, color = c.border)

                // Body
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .heightIn(max = 540.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when {
                        previewData != null -> {
                            // Summary strip
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(c.bgSoft)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "+${previewData.newEntries.size} new",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = c.ink
                                )
                                Text(
                                    text = "${previewData.exampleConflicts.size} example updates",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.5.sp,
                                    color = c.inkSecondary
                                )
                                Text(
                                    text = "${previewData.identicalDuplicates} skipped",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.5.sp,
                                    color = c.inkMuted
                                )
                            }

                            // New entries preview
                            if (previewData.newEntries.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "NEW WORDS (${selectedNewIds.size}/${previewData.newEntries.size})",
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 10.5.sp,
                                            letterSpacing = 0.5.sp,
                                            color = c.inkMuted
                                        )
                                        val allPicked = selectedNewIds.size == previewData.newEntries.size
                                        Text(
                                            text = if (allPicked) "Deselect all" else "Select all",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = c.ink,
                                            modifier = Modifier.clickable {
                                                selectedNewIds.clear()
                                                if (!allPicked) {
                                                    selectedNewIds.addAll(previewData.newEntries.map { it.id })
                                                }
                                            }
                                        )
                                    }
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        previewData.newEntries.forEach { entry ->
                                            val picked = entry.id in selectedNewIds
                                            Row(
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(if (picked) c.accent else c.bg)
                                                    .border(1.dp, if (picked) c.accent else c.border, CircleShape)
                                                    .clickable {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        if (picked) selectedNewIds.remove(entry.id)
                                                        else selectedNewIds.add(entry.id)
                                                    }
                                                    .padding(horizontal = 11.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Text(
                                                    text = entry.displayHeadword,
                                                    fontSize = 13.sp,
                                                    color = if (picked) c.accentInk else c.ink
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Example conflicts (existing words with different examples)
                            if (previewData.exampleConflicts.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "EXISTING WORDS WITH NEW EXAMPLES (${selectedConflictIds.size}/${previewData.exampleConflicts.size})",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.5.sp,
                                        letterSpacing = 0.5.sp,
                                        color = c.inkMuted
                                    )
                                    previewData.exampleConflicts.forEach { conflict ->
                                        val isPicked = conflict.existingEntry.id in selectedConflictIds
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(if (isPicked) c.bgSoft else c.bg)
                                                .border(
                                                    if (isPicked) 1.5.dp else 1.dp,
                                                    if (isPicked) c.accent else c.border,
                                                    RoundedCornerShape(14.dp)
                                                )
                                                .clickable {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    if (isPicked) selectedConflictIds.remove(conflict.existingEntry.id)
                                                    else selectedConflictIds.add(conflict.existingEntry.id)
                                                }
                                                .padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = conflict.existingEntry.displayHeadword,
                                                    fontFamily = FontFamily.Serif,
                                                    fontSize = 17.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = c.ink
                                                )
                                                Icon(
                                                    imageVector = if (isPicked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                                    contentDescription = null,
                                                    tint = if (isPicked) c.accent else c.inkMuted,
                                                    modifier = Modifier.size(19.dp)
                                                )
                                            }
                                            if (conflict.existingEntry.example.isNotBlank()) {
                                                Text(
                                                    text = "Current: ${conflict.existingEntry.example}",
                                                    fontSize = 12.sp,
                                                    color = c.inkMuted,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Text(
                                                text = "New: ${conflict.incomingExample}",
                                                fontSize = 12.5.sp,
                                                fontStyle = FontStyle.Italic,
                                                color = c.ink,
                                                maxLines = 3,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }

                            if (previewData.newEntries.isEmpty() && previewData.exampleConflicts.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(c.bgSoft)
                                        .padding(14.dp)
                                ) {
                                    Text(
                                        text = "All words in this file are already up to date in your wordbook.",
                                        fontSize = 13.5.sp,
                                        color = c.inkSecondary
                                    )
                                }
                            }
                        }

                        viewingHistoryItem != null -> {
                            val item = viewingHistoryItem!!
                            if (item.addedWords.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "ADDED WORDS (${item.addedWords.size})",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.5.sp,
                                        letterSpacing = 0.5.sp,
                                        color = c.inkMuted
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        item.addedWords.forEach { w ->
                                            Box(
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(c.bgSoft)
                                                    .border(1.dp, c.border, CircleShape)
                                                    .padding(horizontal = 11.dp, vertical = 5.dp)
                                            ) {
                                                Text(text = w, fontSize = 13.sp, color = c.ink)
                                            }
                                        }
                                    }
                                }
                            }
                            if (item.updatedWords.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "UPDATED EXAMPLES (${item.updatedWords.size})",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.5.sp,
                                        letterSpacing = 0.5.sp,
                                        color = c.inkMuted
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        item.updatedWords.forEach { w ->
                                            Box(
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(c.bg)
                                                    .border(1.dp, c.border, CircleShape)
                                                    .padding(horizontal = 11.dp, vertical = 5.dp)
                                            ) {
                                                Text(text = w, fontSize = 13.sp, color = c.inkSecondary)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        else -> {
                            // Main Import Center view
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SecondaryPillButton(
                                    text = "Markdown (.md)",
                                    icon = Icons.Rounded.Description,
                                    onClick = onPickMarkdown,
                                    modifier = Modifier.weight(1f)
                                )
                                SecondaryPillButton(
                                    text = "Backup (.json)",
                                    icon = Icons.Rounded.Upload,
                                    onClick = onPickJson,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            HorizontalDivider(thickness = 1.dp, color = c.border)

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.History,
                                    contentDescription = null,
                                    tint = c.inkMuted,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "RECENT IMPORTS",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.5.sp,
                                    letterSpacing = 0.5.sp,
                                    color = c.inkMuted
                                )
                            }

                            if (history.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(c.bgSoft)
                                        .padding(14.dp)
                                ) {
                                    Text(
                                        text = "No recent imports yet. Pick a .md or .json file above to preview and import words.",
                                        fontSize = 13.sp,
                                        lineHeight = 19.sp,
                                        color = c.inkSecondary
                                    )
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    history.forEach { item ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(c.bgSoft)
                                                .border(1.dp, c.border, RoundedCornerShape(14.dp))
                                                .clickable {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    viewingHistoryItem = item
                                                }
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                                Text(
                                                    text = item.fileName,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = c.ink,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${dateFormatter.format(Date(item.timestamp))} · +${item.addedWords.size} added" +
                                                        if (item.updatedWords.isNotEmpty()) " · ${item.updatedWords.size} updated" else "",
                                                    fontFamily = FontFamily.Monospace,
                                                    fontSize = 10.5.sp,
                                                    color = c.inkMuted
                                                )
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(c.bgElevated)
                                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                                            ) {
                                                Text(
                                                    text = item.fileType,
                                                    fontFamily = FontFamily.Monospace,
                                                    fontSize = 10.sp,
                                                    color = c.inkSecondary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Footer when in Preview mode
                if (previewData != null) {
                    HorizontalDivider(thickness = 1.dp, color = c.border)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val totalActions = selectedNewIds.size + selectedConflictIds.size
                        PrimaryPillButton(
                            text = if (totalActions == 0) "Nothing Selected" else "Confirm & Import ($totalActions)",
                            onClick = {
                                if (totalActions > 0) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onConfirmImport(selectedNewIds.toSet(), selectedConflictIds.toSet())
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
