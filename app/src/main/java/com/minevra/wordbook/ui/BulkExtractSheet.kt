package com.minevra.wordbook.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.FindInPage
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minevra.wordbook.data.DictionaryEngine
import com.minevra.wordbook.data.ExtractedWordCandidate
import com.minevra.wordbook.data.TagItem
import com.minevra.wordbook.data.TextWordExtractor
import com.minevra.wordbook.data.WordEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BulkExtractSheet(
    visible: Boolean,
    prefillText: String?,
    activeTagId: String,
    tags: List<TagItem>,
    existingEntries: List<WordEntry>,
    dictionaryEngine: DictionaryEngine,
    dictWordCount: Int,
    onDismiss: () -> Unit,
    onAddEntries: (List<WordEntry>) -> Unit,
    onShowToast: (String) -> Unit
) {
    val c = LocalWordbookColors.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    var inputText by remember { mutableStateOf("") }
    var skipStopWords by remember { mutableStateOf(true) }
    var dictionaryOnly by remember { mutableStateOf(dictionaryEngine.isFullDictionary) }
    var candidates by remember { mutableStateOf<List<ExtractedWordCandidate>>(emptyList()) }
    var hasExtracted by remember { mutableStateOf(false) }
    var isProcessing by remember { mutableStateOf(false) }
    var visibleLimit by remember { mutableIntStateOf(160) }

    val selectedWords = remember { mutableStateListOf<String>() }
    val selectedTagIds = remember { mutableStateListOf<String>() }

    fun runExtraction(text: String, skipCommon: Boolean, dictOnly: Boolean, preserveSelection: Boolean = false) {
        if (text.isBlank()) {
            candidates = emptyList()
            selectedWords.clear()
            hasExtracted = false
            return
        }
        isProcessing = true
        scope.launch {
            val extracted = withContext(Dispatchers.Default) {
                TextWordExtractor.extractCandidates(
                    rawText = text,
                    existingEntries = existingEntries,
                    dictionaryEngine = dictionaryEngine,
                    skipStopWords = skipCommon,
                    dictionaryOnly = dictOnly
                )
            }
            candidates = extracted
            hasExtracted = true
            visibleLimit = 160
            if (preserveSelection) {
                val validNew = extracted.filter { !it.alreadySaved }.map { it.word }.toSet()
                selectedWords.retainAll { it in validNew }
            } else {
                selectedWords.clear()
            }
            isProcessing = false
        }
    }

    // Reset & optionally auto-extract when opened
    LaunchedEffect(visible, prefillText) {
        if (visible) {
            selectedTagIds.clear()
            selectedTagIds.add(if (activeTagId != "all") activeTagId else "general")
            selectedWords.clear()
            candidates = emptyList()
            hasExtracted = false
            visibleLimit = 160
            dictionaryOnly = dictionaryEngine.isFullDictionary

            if (!prefillText.isNullOrBlank()) {
                inputText = prefillText
                runExtraction(prefillText, skipStopWords, dictionaryEngine.isFullDictionary, preserveSelection = false)
            } else {
                inputText = ""
            }
        }
    }

    // Re-extract if dictionary finished hydrating while prefilled sheet is open
    LaunchedEffect(dictWordCount) {
        if (visible && hasExtracted && inputText.isNotBlank()) {
            val useDict = dictionaryEngine.isFullDictionary
            dictionaryOnly = useDict
            runExtraction(inputText, skipStopWords, useDict, preserveSelection = true)
        }
    }

    // Native SAF .txt file loader
    val txtFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val content = try {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                } catch (_: Exception) {
                    null
                }
                withContext(Dispatchers.Main) {
                    if (!content.isNullOrBlank()) {
                        inputText = content.take(80_000)
                        runExtraction(inputText, skipStopWords, dictionaryOnly, preserveSelection = false)
                        showToastSafe(onShowToast, "Text file loaded")
                    } else {
                        showToastSafe(onShowToast, "Could not read text file")
                    }
                }
            }
        }
    }

    val newCandidates = remember(candidates) { candidates.filter { !it.alreadySaved } }
    val savedCount = candidates.size - newCandidates.size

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
                // Drag Handle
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
                        .padding(start = 20.dp, end = 12.dp, top = 4.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = "Extract Words",
                            fontFamily = FontFamily.Serif,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Medium,
                            color = c.ink
                        )
                        Text(
                            text = "Paste text or load a .txt file, then pick words to save",
                            fontSize = 12.sp,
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

                // Scrollable Body
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .heightIn(max = 560.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Text Input Box
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        BulkFieldHeader("SOURCE TEXT", if (inputText.isNotEmpty()) "${inputText.length} chars" else null)
                        WarmInputField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            placeholder = "Paste an article, paragraph, or reading passage here...",
                            singleLine = false,
                            minHeight = if (hasExtracted) 76.dp else 118.dp
                        )
                    }

                    // Quick Action Row: Paste | Load .txt | Extract
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BulkMiniAction(
                            label = "Paste",
                            icon = Icons.Rounded.ContentPaste,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                val clip = clipboard.getText()?.text?.trim().orEmpty()
                                if (clip.isNotEmpty()) {
                                    inputText = clip.take(80_000)
                                    runExtraction(inputText, skipStopWords, dictionaryOnly, preserveSelection = false)
                                } else {
                                    onShowToast("Clipboard is empty")
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        BulkMiniAction(
                            label = "Load .txt",
                            icon = Icons.Rounded.UploadFile,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                txtFileLauncher.launch(arrayOf("text/plain", "text/*"))
                            },
                            modifier = Modifier.weight(1f)
                        )
                        Row(
                            modifier = Modifier
                                .weight(1.1f)
                                .height(40.dp)
                                .clip(CircleShape)
                                .background(c.accent)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    if (inputText.isBlank()) {
                                        onShowToast("Paste or load text first")
                                    } else {
                                        runExtraction(inputText, skipStopWords, dictionaryOnly, preserveSelection = false)
                                    }
                                }
                                .padding(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FindInPage,
                                contentDescription = null,
                                tint = c.accentInk,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "Extract",
                                color = c.accentInk,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    // Filter Options
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        SelectablePill(
                            text = "Skip common words",
                            selected = skipStopWords,
                            showCheckmark = skipStopWords,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                skipStopWords = !skipStopWords
                                if (hasExtracted) {
                                    runExtraction(inputText, skipStopWords, dictionaryOnly, preserveSelection = true)
                                }
                            }
                        )
                        SelectablePill(
                            text = "Dictionary only",
                            selected = dictionaryOnly,
                            showCheckmark = dictionaryOnly,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                dictionaryOnly = !dictionaryOnly
                                if (hasExtracted) {
                                    runExtraction(inputText, skipStopWords, dictionaryOnly, preserveSelection = true)
                                }
                            }
                        )
                    }

                    // Target Tags Selector
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        BulkFieldHeader("ASSIGN TAGS", "Applied to added words")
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

                    // Extracted Words Area
                    if (hasExtracted) {
                        HorizontalDivider(thickness = 1.dp, color = c.border)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${newCandidates.size} new · $savedCount already saved",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = c.inkMuted
                            )
                            if (newCandidates.isNotEmpty()) {
                                val allSelected = selectedWords.size == newCandidates.size
                                Row(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(c.bgSoft)
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            selectedWords.clear()
                                            if (!allSelected) {
                                                selectedWords.addAll(newCandidates.map { it.word })
                                            }
                                        }
                                        .padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SelectAll,
                                        contentDescription = null,
                                        tint = c.ink,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = if (allSelected) "Clear" else "Select All",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = c.ink
                                    )
                                }
                            }
                        }

                        if (candidates.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(c.bgSoft)
                                    .padding(14.dp)
                            ) {
                                Text(
                                    text = "No matching English words found with the current filters. Try turning off \"Dictionary only\" or \"Skip common words\".",
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp,
                                    color = c.inkSecondary
                                )
                            }
                        } else {
                            val shown = candidates.take(visibleLimit)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                                verticalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                shown.forEach { cand ->
                                    if (cand.alreadySaved) {
                                        val matchedRef = cand.matchedExistingWord
                                            ?.takeIf { !it.equals(cand.word, ignoreCase = true) }
                                        Row(
                                            modifier = Modifier
                                                .alpha(0.55f)
                                                .clip(CircleShape)
                                                .background(c.bgSoft)
                                                .border(1.dp, c.border, CircleShape)
                                                .padding(horizontal = 11.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Text(
                                                text = cand.word,
                                                fontSize = 13.sp,
                                                color = c.inkMuted
                                            )
                                            Text(
                                                text = if (matchedRef != null) "saved · $matchedRef" else "saved",
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 9.5.sp,
                                                color = c.inkMuted
                                            )
                                        }
                                    } else {
                                        val isPicked = cand.word in selectedWords
                                        val chipBg by animateColorAsState(
                                            targetValue = if (isPicked) c.accent else c.bg,
                                            animationSpec = FastMotion.fastTween(100),
                                            label = "extChipBg"
                                        )
                                        val chipFg by animateColorAsState(
                                            targetValue = if (isPicked) c.accentInk else c.ink,
                                            animationSpec = FastMotion.fastTween(100),
                                            label = "extChipFg"
                                        )
                                        Row(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(chipBg)
                                                .border(1.dp, if (isPicked) c.accent else c.border, CircleShape)
                                                .clickable {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    if (isPicked) selectedWords.remove(cand.word)
                                                    else selectedWords.add(cand.word)
                                                }
                                                .padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            if (isPicked) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = chipFg,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                            }
                                            Text(
                                                text = cand.word,
                                                fontSize = 13.sp,
                                                fontWeight = if (isPicked) FontWeight.Medium else FontWeight.Normal,
                                                color = chipFg
                                            )
                                            if (cand.frequency > 1) {
                                                Text(
                                                    text = "×${cand.frequency}",
                                                    fontFamily = FontFamily.Monospace,
                                                    fontSize = 10.sp,
                                                    color = chipFg.copy(alpha = 0.65f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (candidates.size > visibleLimit) {
                                SecondaryPillButton(
                                    text = "Show more (${candidates.size - visibleLimit} remaining)",
                                    onClick = { visibleLimit += 140 },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(thickness = 1.dp, color = c.border)

                // Footer: Add Selected Words
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val count = selectedWords.size
                    val enabled = count > 0 && !isProcessing
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (enabled) 1f else 0.45f)
                            .then(
                                if (enabled) Modifier.ambientGlow(c.glowPrimary, cornerRadius = 99.dp, blurRadius = 12.dp, offsetY = 2.dp)
                                else Modifier
                            )
                            .clip(CircleShape)
                            .background(c.accent)
                            .clickable(enabled = enabled) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                isProcessing = true
                                val wordsCopy = selectedWords.toList()
                                val tagsCopy = selectedTagIds.toList()
                                scope.launch {
                                    val newEntries = withContext(Dispatchers.Default) {
                                        TextWordExtractor.buildEntriesFromSelection(
                                            selectedWords = wordsCopy,
                                            tagIds = tagsCopy,
                                            existingEntries = existingEntries,
                                            dictionaryEngine = dictionaryEngine
                                        )
                                    }
                                    isProcessing = false
                                    onAddEntries(newEntries)
                                }
                            }
                            .padding(vertical = 13.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when {
                                isProcessing -> "Detecting word forms..."
                                count == 0 -> "Select words to add"
                                count == 1 -> "Add 1 Word to Wordbook"
                                else -> "Add $count Words to Wordbook"
                            },
                            color = c.accentInk,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BulkMiniAction(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalWordbookColors.current
    Row(
        modifier = modifier
            .height(40.dp)
            .clip(CircleShape)
            .background(c.bgSoft)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = c.inkSecondary,
            modifier = Modifier.size(15.dp)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            color = c.ink,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
private fun BulkFieldHeader(title: String, hint: String? = null) {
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

private fun showToastSafe(cb: (String) -> Unit, msg: String) {
    cb(msg)
}
