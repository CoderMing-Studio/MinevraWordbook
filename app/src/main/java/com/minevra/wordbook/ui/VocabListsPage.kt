package com.minevra.wordbook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minevra.wordbook.data.DictionaryEngine
import com.minevra.wordbook.data.EntryType
import com.minevra.wordbook.data.OnlineWordLookup
import com.minevra.wordbook.data.RemoteVocabList
import com.minevra.wordbook.data.VocabListRepository
import com.minevra.wordbook.data.WordEntry
import com.minevra.wordbook.data.WordFamilyMatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun VocabListsPage(
    existingEntries: List<WordEntry>,
    dictionaryEngine: DictionaryEngine,
    onAddEntries: (List<WordEntry>, String) -> Unit,
    onManualEditWord: (String) -> Unit,
    onShowToast: (String) -> Unit,
    onBackToLearn: (() -> Unit)? = null
) {
    val c = LocalWordbookColors.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var lists by remember { mutableStateOf<List<RemoteVocabList>>(emptyList()) }
    var isLoadingLists by remember { mutableStateOf(false) }
    var listsError by remember { mutableStateOf<String?>(null) }

    var activeList by remember { mutableStateOf<RemoteVocabList?>(null) }
    var words by remember { mutableStateOf<List<String>>(emptyList()) }
    var isLoadingWords by remember { mutableStateOf(false) }
    var wordsError by remember { mutableStateOf<String?>(null) }

    val selectedWords = remember { mutableStateListOf<String>() }
    var isImportingOnline by remember { mutableStateOf(false) }
    var importProgressText by remember { mutableStateOf("") }

    var savedMatchByWord by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    LaunchedEffect(words, existingEntries) {
        if (words.isEmpty() || existingEntries.isEmpty()) {
            savedMatchByWord = emptyMap()
            return@LaunchedEffect
        }
        savedMatchByWord = withContext(Dispatchers.Default) {
            val formIndex = WordFamilyMatcher.buildFormIndex(existingEntries, dictionaryEngine)
            val result = HashMap<String, String>()
            for (rawWord in words) {
                val clean = rawWord.trim().lowercase()
                if (clean.isEmpty()) continue
                var matched = formIndex[clean]
                if (matched == null) {
                    val candForms = WordFamilyMatcher.collectCandidateFormKeys(clean, dictionaryEngine)
                    for (cf in candForms) {
                        val found = formIndex[cf]
                        if (found != null) {
                            matched = found
                            break
                        }
                    }
                }
                if (matched != null) {
                    result[clean] = matched.displayHeadword
                }
            }
            result
        }
        selectedWords.retainAll { it.trim().lowercase() !in savedMatchByWord }
    }

    fun loadLists(force: Boolean) {
        isLoadingLists = true
        listsError = null
        scope.launch {
            val res = VocabListRepository.fetchLists(context, forceRefresh = force)
            isLoadingLists = false
            res.onSuccess { fetched ->
                lists = fetched
                if (fetched.isEmpty()) {
                    listsError = "No .txt lists found in Lists/ folder."
                }
            }.onFailure { err ->
                listsError = err.message ?: "Could not load lists"
            }
        }
    }

    fun openList(target: RemoteVocabList, force: Boolean = false) {
        activeList = target
        selectedWords.clear()
        isLoadingWords = true
        wordsError = null
        scope.launch {
            val res = VocabListRepository.fetchWords(context, target, forceRefresh = force)
            isLoadingWords = false
            res.onSuccess { fetched ->
                words = fetched
            }.onFailure { err ->
                wordsError = err.message ?: "Could not load words"
            }
        }
    }

    LaunchedEffect(Unit) {
        loadLists(force = false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .statusBarsPadding()
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 14.dp, top = 12.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f).padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (activeList != null || onBackToLearn != null) {
                    SmallIconButton(
                        icon = Icons.Rounded.ArrowBack,
                        contentDescription = "Back",
                        onClick = {
                            if (!isImportingOnline) {
                                if (activeList != null) {
                                    activeList = null
                                    selectedWords.clear()
                                } else {
                                    onBackToLearn?.invoke()
                                }
                            }
                        }
                    )
                }
                Text(
                    text = activeList?.title ?: "Vocabulary Lists",
                    fontFamily = FontFamily.Serif,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Medium,
                    color = c.ink,
                    letterSpacing = (-0.4).sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                val badgeCount = if (activeList != null) words.size else lists.size
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(c.bgSoft)
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = badgeCount.toString(),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = c.inkMuted
                    )
                }
            }

            SmallIconButton(
                icon = Icons.Rounded.Refresh,
                contentDescription = "Refresh",
                onClick = {
                    if (!isImportingOnline) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val cur = activeList
                        if (cur != null) openList(cur, force = true)
                        else loadLists(force = true)
                    }
                }
            )
        }

        HorizontalDivider(thickness = 1.dp, color = c.border)

        val currentList = activeList
        if (currentList == null) {
            // Category Lists Index
            when {
                isLoadingLists -> {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(32.dp),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Text(
                            text = "Loading lists from GitHub...",
                            fontSize = 14.sp,
                            color = c.inkMuted
                        )
                    }
                }
                listsError != null -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = listsError.orEmpty(),
                            fontSize = 14.sp,
                            color = c.inkSecondary,
                            textAlign = TextAlign.Center
                        )
                        SecondaryPillButton(
                            text = "Retry",
                            icon = Icons.Rounded.Refresh,
                            onClick = { loadLists(force = true) }
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 110.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(items = lists, key = { it.fileName }) { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .ambientGlow(c.glowSubtle, cornerRadius = 16.dp, blurRadius = 10.dp, offsetY = 2.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(c.bgElevated)
                                    .border(1.dp, c.border, RoundedCornerShape(16.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        openList(item)
                                    }
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(11.dp))
                                            .background(c.bgSoft),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LibraryBooks,
                                            contentDescription = null,
                                            tint = c.inkSecondary,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.title,
                                            fontFamily = FontFamily.Serif,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = c.ink,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = item.fileName,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 11.sp,
                                            color = c.inkMuted
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = c.inkMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Inside a Selected Vocabulary List
            val unsavedWords = remember(words, savedMatchByWord) {
                words.filter { it.trim().lowercase() !in savedMatchByWord }
            }

            if (words.isNotEmpty() && !isLoadingWords) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isImportingOnline) importProgressText else "${selectedWords.size} selected · ${unsavedWords.size} new",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = c.inkMuted
                    )
                    if (unsavedWords.isNotEmpty() && !isImportingOnline) {
                        val allPicked = selectedWords.size == unsavedWords.size
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(c.bgSoft)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedWords.clear()
                                    if (!allPicked) selectedWords.addAll(unsavedWords)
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
                                text = if (allPicked) "Clear" else "Select All",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = c.ink
                            )
                        }
                    }
                }
            }

            // Action Bar when words are selected
            if (selectedWords.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 18.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1.3f)
                            .alpha(if (isImportingOnline) 0.6f else 1f)
                            .clip(CircleShape)
                            .background(c.accent)
                            .clickable(enabled = !isImportingOnline) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                val targets = selectedWords.toList()
                                isImportingOnline = true
                                scope.launch {
                                    val built = ArrayList<WordEntry>(targets.size)
                                    val baseTime = System.currentTimeMillis()
                                    targets.forEachIndexed { idx, w ->
                                        importProgressText = "Fetching ${idx + 1}/${targets.size}: $w"
                                        val online = OnlineWordLookup.fetch(w).getOrNull()
                                        val (forms, inflections) = withContext(Dispatchers.Default) {
                                            val f = dictionaryEngine.extractWordForms(w).first
                                            f to dictionaryEngine.extractInflections(w, f)
                                        }
                                        built.add(
                                            WordEntry(
                                                id = "e_${baseTime}_${idx}_${(100..999).random()}",
                                                type = EntryType.WORD,
                                                tagIds = listOf("general"),
                                                word = w,
                                                forms = forms,
                                                inflections = inflections.takeIf { it.hasAny },
                                                meaning = online?.meanings?.firstOrNull().orEmpty(),
                                                meanings = online?.meanings.orEmpty(),
                                                example = online?.example.orEmpty(),
                                                synonyms = online?.synonyms.orEmpty(),
                                                antonyms = online?.antonyms.orEmpty(),
                                                updatedAt = baseTime + idx
                                            )
                                        )
                                    }
                                    isImportingOnline = false
                                    importProgressText = ""
                                    selectedWords.clear()
                                    onAddEntries(built, currentList.title)
                                }
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloudDownload,
                            contentDescription = null,
                            tint = c.accentInk,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isImportingOnline) "Fetching..." else "Add + Online (${selectedWords.size})",
                            color = c.accentInk,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                    }

                    SecondaryPillButton(
                        text = "Quick Add",
                        onClick = {
                            if (!isImportingOnline) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                val targets = selectedWords.toList()
                                val baseTime = System.currentTimeMillis()
                                scope.launch {
                                    val built = withContext(Dispatchers.Default) {
                                        targets.mapIndexed { idx, w ->
                                            val forms = dictionaryEngine.extractWordForms(w).first
                                            val inflections = dictionaryEngine.extractInflections(w, forms)
                                            WordEntry(
                                                id = "e_${baseTime}_${idx}_${(100..999).random()}",
                                                type = EntryType.WORD,
                                                tagIds = listOf("general"),
                                                word = w,
                                                forms = forms,
                                                inflections = inflections.takeIf { it.hasAny },
                                                updatedAt = baseTime + idx
                                            )
                                        }
                                    }
                                    selectedWords.clear()
                                    onAddEntries(built, currentList.title)
                                }
                            }
                        },
                        modifier = Modifier.weight(0.9f)
                    )
                }
            }

            when {
                isLoadingWords -> {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(32.dp),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Text(text = "Loading words...", fontSize = 14.sp, color = c.inkMuted)
                    }
                }
                wordsError != null -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(text = wordsError.orEmpty(), fontSize = 14.sp, color = c.inkSecondary)
                        SecondaryPillButton(
                            text = "Retry",
                            icon = Icons.Rounded.Refresh,
                            onClick = { openList(currentList, force = true) }
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 110.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(items = words, key = { it }) { word ->
                            val matchedExisting = savedMatchByWord[word.trim().lowercase()]
                            val isSaved = matchedExisting != null
                            val matchedRef = matchedExisting?.takeIf { !it.equals(word.trim(), ignoreCase = true) }
                            val isPicked = word in selectedWords

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .alpha(if (isSaved) 0.6f else 1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isPicked) c.bgSoft else c.bgElevated)
                                    .border(
                                        if (isPicked) 1.5.dp else 1.dp,
                                        if (isPicked) c.accent else c.border,
                                        RoundedCornerShape(14.dp)
                                    )
                                    .clickable(enabled = !isSaved && !isImportingOnline) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        if (isPicked) selectedWords.remove(word)
                                        else selectedWords.add(word)
                                    }
                                    .padding(horizontal = 14.dp, vertical = 11.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (!isSaved) {
                                        Icon(
                                            imageVector = if (isPicked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                            contentDescription = null,
                                            tint = if (isPicked) c.accent else c.inkMuted,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                    Text(
                                        text = word,
                                        fontFamily = FontFamily.Serif,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = c.ink
                                    )
                                }

                                if (isSaved) {
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(c.bgSoft)
                                            .padding(horizontal = 9.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = if (matchedRef != null) "saved · $matchedRef" else "saved",
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 10.sp,
                                            color = c.inkMuted
                                        )
                                    }
                                } else {
                                    SmallIconButton(
                                        icon = Icons.Rounded.Edit,
                                        contentDescription = "Edit and add manually",
                                        onClick = {
                                            if (!isImportingOnline) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onManualEditWord(word)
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
    }
}
