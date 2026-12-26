package com.minevra.wordbook.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minevra.wordbook.data.AiBatchMode
import com.minevra.wordbook.data.AiLauncher
import com.minevra.wordbook.data.DictionaryEngine
import android.provider.OpenableColumns
import com.minevra.wordbook.data.ImportHistoryItem
import com.minevra.wordbook.data.ImportManager
import com.minevra.wordbook.data.ImportPreviewData
import com.minevra.wordbook.data.IncomingTextRequest
import com.minevra.wordbook.data.InstalledAiApp
import com.minevra.wordbook.data.MarkdownCodec
import com.minevra.wordbook.data.SetupUiState
import com.minevra.wordbook.data.SortMode
import com.minevra.wordbook.data.TagItem
import com.minevra.wordbook.data.TtsManager
import com.minevra.wordbook.data.AppUpdateInfo
import com.minevra.wordbook.data.UpdateChecker
import com.minevra.wordbook.data.UserProfileStore
import com.minevra.wordbook.widget.WidgetPrefs
import com.minevra.wordbook.data.WordEntry
import com.minevra.wordbook.data.DuplicateFormConflict
import com.minevra.wordbook.data.LearnProgressStore
import com.minevra.wordbook.data.PracticeSkill
import com.minevra.wordbook.data.ReminderScheduler
import com.minevra.wordbook.data.SkillProgressStore
import com.minevra.wordbook.data.SoundEffectsManager
import com.minevra.wordbook.data.TrashedEntry
import com.minevra.wordbook.data.WordFamilyMatcher
import com.minevra.wordbook.data.WordbookSnapshot
import com.minevra.wordbook.data.WordbookStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

@Composable
fun WordbookApp(
    themeOption: AppThemeOption,
    onSelectTheme: (AppThemeOption) -> Unit,
    fontOption: AppFontOption,
    onSelectFont: (AppFontOption) -> Unit,
    headwordFontOption: HeadwordFontOption,
    onSelectHeadwordFont: (HeadwordFontOption) -> Unit,
    fontSizeStep: Int,
    onSelectFontSizeStep: (Int) -> Unit,
    glowEnabled: Boolean,
    onToggleGlow: (Boolean) -> Unit,
    snowEnabled: Boolean = false,
    onToggleSnow: (Boolean) -> Unit = {},
    storage: WordbookStorage,
    dictionaryEngine: DictionaryEngine,
    ttsManager: TtsManager,
    incomingTextRequest: IncomingTextRequest? = null,
    onConsumeIncomingText: () -> Unit = {}
) {
    val c = LocalWordbookColors.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var tags by remember { mutableStateOf(storage.loadTags()) }
    var entries by remember { mutableStateOf(storage.loadEntries()) }
    var trashEntries by remember { mutableStateOf(storage.loadTrash()) }
    var snapshots by remember { mutableStateOf(storage.loadSnapshots()) }
    var wordbookSchemaVersion by remember { mutableIntStateOf(storage.loadWordbookSchemaVersion(entries.isNotEmpty())) }
    var showUpgradeSheet by remember { mutableStateOf(false) }
    var upgradeInflectionCount by remember { mutableIntStateOf(0) }
    var upgradeConflicts by remember { mutableStateOf<List<DuplicateFormConflict>>(emptyList()) }
    var upgradeScanReady by remember { mutableStateOf(false) }
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 2 })
    val activePage = pagerState.currentPage
    var learnSubScreenOpen by remember { mutableStateOf(false) }
    var knownWordIds by remember { mutableStateOf(LearnProgressStore.loadKnownIds(context)) }
    var unknownWordIds by remember { mutableStateOf(LearnProgressStore.loadUnknownIds(context)) }
    var learnStats by remember { mutableStateOf(LearnProgressStore.loadStats(context)) }
    var showFieryStreakScreen by remember { mutableStateOf(false) }
    var streakJustExtended by remember { mutableStateOf(false) }
    var dismissedUpgradeBanner by remember { mutableStateOf(false) }
    var reminderSettings by remember { mutableStateOf(ReminderScheduler.load(context)) }
    var soundEffectsEnabled by remember { mutableStateOf(SoundEffectsManager.isEnabled(context)) }
    var activeTagId by remember { mutableStateOf("all") }
    var searchQuery by remember { mutableStateOf("") }

    // Phase 2 study & sorting state
    var hideMeanings by remember { mutableStateOf(false) }
    var revealedMeaningIds by remember { mutableStateOf(setOf<String>()) }
    var sortMode by remember { mutableStateOf(SortMode.NEWEST) }
    var shuffleSeed by remember { mutableIntStateOf(1) }
    var showSortDialog by remember { mutableStateOf(false) }

    // Phase 2 multi-select state
    var selectedEntryIds by remember { mutableStateOf(setOf<String>()) }
    val selectionMode = selectedEntryIds.isNotEmpty()
    var showBatchTagDialog by remember { mutableStateOf(false) }

    // Phase 2 AI prompt & app picker state
    var aiBatchTargets by remember { mutableStateOf<List<WordEntry>>(emptyList()) }
    var aiBatchContextLabel by remember { mutableStateOf<String?>(null) }
    var showAiBatchModeDialog by remember { mutableStateOf(false) }

    var pendingAiPrompt by remember { mutableStateOf<String?>(null) }
    var pendingAiSubtitle by remember { mutableStateOf("") }
    var detectedAiApps by remember { mutableStateOf<List<InstalledAiApp>>(emptyList()) }

    var setupState by remember {
        mutableStateOf(
            if (dictionaryEngine.hasCachedDictionary()) SetupUiState(visible = false)
            else SetupUiState(visible = true)
        )
    }
    var dictWordCount by remember { mutableIntStateOf(dictionaryEngine.wordCount) }
    var dictIsFull by remember { mutableStateOf(dictionaryEngine.isFullDictionary) }

    var viewingEntry by remember { mutableStateOf<WordEntry?>(null) }
    var showEntrySheet by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<WordEntry?>(null) }
    var entryPrefillText by remember { mutableStateOf<String?>(null) }

    // Phase 3 bulk text extraction state
    var showBulkExtractSheet by remember { mutableStateOf(false) }
    var bulkExtractPrefill by remember { mutableStateOf<String?>(null) }

    var showTagDialog by remember { mutableStateOf(false) }
    var editingTag by remember { mutableStateOf<TagItem?>(null) }

    var userProfile by remember { mutableStateOf(UserProfileStore.load(context)) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var availableUpdate by remember { mutableStateOf<AppUpdateInfo?>(null) }
    var showWhatsNew by remember { mutableStateOf(false) }
    var showImportCenter by remember { mutableStateOf(false) }
    var importHistory by remember { mutableStateOf(ImportManager.loadHistory(context)) }
    var importPreview by remember { mutableStateOf<ImportPreviewData?>(null) }

    var toastMessage by remember { mutableStateOf<String?>(null) }
    var toastNonce by remember { mutableIntStateOf(0) }
    var xpPopupAmount by remember { mutableIntStateOf(0) }
    var xpPopupNonce by remember { mutableIntStateOf(0) }

    fun showToast(msg: String) {
        toastMessage = msg
        toastNonce++
    }

    fun speakText(text: String) {
        val ok = ttsManager.speak(text)
        if (!ok) {
            showToast("Offline speech engine is initializing...")
        }
    }

    fun speakTextWithRate(text: String, rate: Float) {
        val ok = ttsManager.speak(text, rate)
        if (!ok) {
            showToast("Offline speech engine is initializing...")
        }
    }

    fun openAiAppPicker(prompt: String, subtitle: String) {
        detectedAiApps = AiLauncher.detectInstalledAiApps(context)
        pendingAiSubtitle = subtitle
        pendingAiPrompt = prompt
    }

    fun triggerBatchAi(targets: List<WordEntry>, contextLabel: String?) {
        if (targets.isEmpty()) {
            showToast("No words to send to AI")
            return
        }
        if (targets.size == 1 && contextLabel == null) {
            val single = targets.first()
            openAiAppPicker(
                prompt = AiLauncher.buildSingleWordPrompt(single),
                subtitle = "Word: \"${single.displayHeadword}\""
            )
            return
        }
        aiBatchTargets = targets
        aiBatchContextLabel = contextLabel
        showAiBatchModeDialog = true
    }

    LaunchedEffect(toastNonce) {
        if (toastMessage != null) {
            delay(1800)
            toastMessage = null
        }
    }

    LaunchedEffect(xpPopupNonce) {
        if (xpPopupAmount > 0) {
            delay(1100)
            xpPopupAmount = 0
        }
    }

    fun startFullDownload() {
        setupState = SetupUiState(
            visible = true,
            progress = 0.04f,
            statusText = "Connecting...",
            percentText = "4%",
            showErrorActions = false
        )
        scope.launch {
            val ok = dictionaryEngine.downloadFullDictionary { progress, status, pct ->
                setupState = setupState.copy(
                    progress = progress,
                    statusText = status,
                    percentText = pct,
                    showErrorActions = false
                )
            }
            if (ok) {
                dictWordCount = dictionaryEngine.wordCount
                dictIsFull = dictionaryEngine.isFullDictionary
                delay(220)
                setupState = setupState.copy(visible = false)
                val fmt = NumberFormat.getIntegerInstance().format(dictWordCount)
                showToast("$fmt words saved offline")
            } else {
                setupState = setupState.copy(
                    statusText = "No internet connection detected",
                    percentText = "Offline",
                    subtitleText = "Connect to the internet once to download the offline English dictionary, or start now with the core dictionary.",
                    showErrorActions = true
                )
            }
        }
    }

    // Check for GitHub Releases update & post-update What's New dialog
    LaunchedEffect(Unit) {
        if (UpdateChecker.shouldShowWhatsNew(context)) {
            showWhatsNew = true
        } else {
            UpdateChecker.ensureVersionInitialized(context)
        }
        val update = UpdateChecker.checkLatestRelease()
        if (update != null) {
            availableUpdate = update
        }
    }

    // Boot offline dictionary once
    LaunchedEffect(Unit) {
        val loaded = dictionaryEngine.loadCachedDictionary()
        if (loaded) {
            dictWordCount = dictionaryEngine.wordCount
            dictIsFull = dictionaryEngine.isFullDictionary
            setupState = setupState.copy(visible = false)
        } else {
            startFullDownload()
        }
    }

    // Take an automatic daily snapshot on first launch of the day (max 5 snapshots)
    LaunchedEffect(Unit) {
        if (entries.isNotEmpty()) {
            val updatedSnaps = withContext(Dispatchers.IO) {
                storage.ensureDailySnapshot(tags, entries)
            }
            snapshots = updatedSnaps
        }
    }

    fun runUpgradeScan(openSheetAfter: Boolean = false) {
        scope.launch {
            val (inflCount, conflicts) = withContext(Dispatchers.Default) {
                val count = entries.count { e ->
                    e.type == com.minevra.wordbook.data.EntryType.WORD &&
                        (e.inflections == null || !e.inflections.hasAny) &&
                        dictionaryEngine.extractInflections(e.word, e.forms).hasAny
                }
                val dupPairs = WordFamilyMatcher.findDuplicateFormConflicts(entries, dictionaryEngine)
                count to dupPairs
            }
            upgradeInflectionCount = inflCount
            upgradeConflicts = conflicts
            upgradeScanReady = true
            if (openSheetAfter) {
                showUpgradeSheet = true
            } else if (wordbookSchemaVersion < WordbookStorage.CURRENT_WORDBOOK_SCHEMA_VERSION &&
                inflCount == 0 && conflicts.isEmpty()
            ) {
                // Nothing to migrate; bump schema version silently so banner never shows unnecessarily
                wordbookSchemaVersion = WordbookStorage.CURRENT_WORDBOOK_SCHEMA_VERSION
                storage.saveWordbookSchemaVersion(wordbookSchemaVersion)
            }
        }
    }

    LaunchedEffect(wordbookSchemaVersion, dictWordCount) {
        if (wordbookSchemaVersion < WordbookStorage.CURRENT_WORDBOOK_SCHEMA_VERSION &&
            entries.isNotEmpty() && dictWordCount > 0 && !upgradeScanReady
        ) {
            runUpgradeScan(openSheetAfter = false)
        }
    }

    // Handle incoming PROCESS_TEXT / Share intents from external apps
    LaunchedEffect(incomingTextRequest?.id) {
        val req = incomingTextRequest ?: return@LaunchedEffect
        viewingEntry = null
        showImportCenter = false
        showSettingsDialog = false
        showSortDialog = false
        showTagDialog = false
        selectedEntryIds = emptySet()

        if (req.isBulk) {
            showEntrySheet = false
            bulkExtractPrefill = req.text
            showBulkExtractSheet = true
        } else {
            showBulkExtractSheet = false
            editingEntry = null
            entryPrefillText = req.text
            showEntrySheet = true
        }
        onConsumeIncomingText()
    }

    // Native SAF Backup Export & Import
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val ok = try {
                    val json = storage.exportBackupJson(tags, entries)
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    }
                    true
                } catch (_: Exception) {
                    false
                }
                withContext(Dispatchers.Main) {
                    showToast(if (ok) "Backup exported" else "Export failed")
                }
            }
        }
    }

    fun resolveFileName(uri: android.net.Uri, fallback: String): String {
        return try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
            } ?: fallback
        } catch (_: Exception) {
            fallback
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val fileName = resolveFileName(uri, "backup.json")
            scope.launch(Dispatchers.IO) {
                val preview = try {
                    val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    if (raw != null) {
                        ImportManager.prepareJsonPreview(
                            fileName = fileName,
                            rawJson = raw,
                            existingTags = tags,
                            existingEntries = entries,
                            storage = storage
                        )
                    } else null
                } catch (_: Exception) {
                    null
                }
                withContext(Dispatchers.Main) {
                    if (preview != null) {
                        importPreview = preview
                        showImportCenter = true
                    } else {
                        showToast("Invalid backup file")
                    }
                }
            }
        }
    }

    // Native SAF Markdown (.md) Export & Import
    val exportMarkdownLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/markdown")
    ) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val ok = try {
                    val md = MarkdownCodec.exportMarkdown(tags, entries)
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(md.toByteArray(Charsets.UTF_8))
                    }
                    true
                } catch (_: Exception) {
                    false
                }
                withContext(Dispatchers.Main) {
                    showToast(if (ok) "Markdown (.md) exported" else "Markdown export failed")
                }
            }
        }
    }

    val importMarkdownLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val fileName = resolveFileName(uri, "wordbook.md")
            scope.launch(Dispatchers.IO) {
                val preview = try {
                    val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    if (raw != null) {
                        ImportManager.prepareMarkdownPreview(
                            fileName = fileName,
                            rawMarkdown = raw,
                            existingTags = tags,
                            existingEntries = entries,
                            dictionaryEngine = dictionaryEngine
                        )
                    } else null
                } catch (_: Exception) {
                    null
                }
                withContext(Dispatchers.Main) {
                    if (preview != null) {
                        importPreview = preview
                        showImportCenter = true
                    } else {
                        showToast("Could not read Markdown file")
                    }
                }
            }
        }
    }

    // Native Android Back Navigation
    val anyOverlayOpen = pendingAiPrompt != null ||
        showAiBatchModeDialog ||
        showBatchTagDialog ||
        showSortDialog ||
        showBulkExtractSheet ||
        viewingEntry != null ||
        showEntrySheet ||
        showTagDialog ||
        showImportCenter ||
        showSettingsDialog

    BackHandler(enabled = anyOverlayOpen || selectionMode || activePage == 1 || searchQuery.isNotEmpty() || activeTagId != "all") {
        when {
            pendingAiPrompt != null -> pendingAiPrompt = null
            showAiBatchModeDialog -> showAiBatchModeDialog = false
            showBatchTagDialog -> showBatchTagDialog = false
            showSortDialog -> showSortDialog = false
            showBulkExtractSheet -> {
                showBulkExtractSheet = false
                bulkExtractPrefill = null
            }
            showEntrySheet -> {
                showEntrySheet = false
                entryPrefillText = null
            }
            viewingEntry != null -> viewingEntry = null
            showTagDialog -> showTagDialog = false
            showImportCenter -> {
                if (importPreview != null) importPreview = null
                else showImportCenter = false
            }
            showSettingsDialog -> showSettingsDialog = false
            selectionMode -> selectedEntryIds = emptySet()
            activePage == 1 -> scope.launch { pagerState.animateScrollToPage(0) }
            searchQuery.isNotEmpty() -> searchQuery = ""
            activeTagId != "all" -> activeTagId = "all"
        }
    }

    val tagMap = remember(tags) { tags.associateBy { it.id } }

    fun tagNameOf(id: String): String = tagMap[id]?.name ?: "General"

    fun tagNamesOf(ids: List<String>): List<String> =
        ids.mapNotNull { tagMap[it]?.name }.distinct()

    val tagCounts by remember(entries, tags) {
        derivedStateOf {
            val map = HashMap<String, Int>()
            map["all"] = entries.size
            for (e in entries) {
                val uniqueTags = e.tagIds.ifEmpty { listOf("general") }.distinct()
                for (tid in uniqueTags) {
                    map[tid] = (map[tid] ?: 0) + 1
                }
            }
            map
        }
    }

    val filteredEntries by remember(entries, activeTagId, searchQuery, tagMap, sortMode, shuffleSeed) {
        derivedStateOf {
            val q = searchQuery.trim().lowercase()
            val base = entries.filter { e ->
                val eTags = e.tagIds.ifEmpty { listOf("general") }
                val tagOk = activeTagId == "all" || activeTagId in eTags
                if (!tagOk) return@filter false
                if (q.isEmpty()) return@filter true
                val hay = buildString {
                    append(e.word).append(' ')
                    e.allMeanings.forEach { append(it).append(' ') }
                    e.prepositions.forEach { append(it).append(' ') }
                    append(e.example).append(' ')
                    e.forms?.let {
                        append(it.noun).append(' ').append(it.verb).append(' ')
                        append(it.adjective).append(' ').append(it.adverb).append(' ')
                    }
                    e.irregular?.let {
                        append(it.v1).append(' ').append(it.v2).append(' ').append(it.v3).append(' ')
                    }
                    append(e.phrasalTag).append(' ')
                    e.synonyms.forEach { append(it).append(' ') }
                    e.antonyms.forEach { append(it).append(' ') }
                    eTags.forEach { tid -> tagMap[tid]?.name?.let { append(it).append(' ') } }
                }.lowercase()
                hay.contains(q)
            }

            when (sortMode) {
                SortMode.NEWEST -> base.sortedByDescending { it.updatedAt }
                SortMode.ALPHA_ASC -> base.sortedBy { it.normalizedKey }
                SortMode.ALPHA_DESC -> base.sortedByDescending { it.normalizedKey }
                SortMode.SHUFFLE -> base.shuffled(Random(shuffleSeed))
            }
        }
    }

    val selectedEntries by remember(entries, selectedEntryIds) {
        derivedStateOf { entries.filter { it.id in selectedEntryIds } }
    }

    val listState = rememberLazyListState()
    val isScrolled by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 8 }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
    ) {
        HorizontalPager(
            state = pagerState,
            userScrollEnabled = !selectionMode && !learnSubScreenOpen,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            if (page == 1) {
                val learnPagerProgress = (pagerState.currentPage + pagerState.currentPageOffsetFraction).coerceIn(0f, 1f)
                LearnPage(
                    entries = entries,
                    tags = tags,
                    knownIds = knownWordIds,
                    unknownIds = unknownWordIds,
                    learnStats = learnStats,
                    dictionaryEngine = dictionaryEngine,
                    onSpeak = ::speakText,
                    onSpeakWithRate = ::speakTextWithRate,
                    onMarkKnown = { id ->
                        val outcome = LearnProgressStore.markKnownWithOutcome(context, id)
                        knownWordIds = outcome.knownIds
                        unknownWordIds = outcome.unknownIds
                        learnStats = LearnProgressStore.loadStats(context)
                        WidgetPrefs.refreshAllWidgets(context)
                        xpPopupAmount = 10
                        xpPopupNonce++
                        if (outcome.streakJustExtended) {
                            streakJustExtended = true
                            showFieryStreakScreen = true
                        }
                    },
                    onMarkUnknown = { id ->
                        val outcome = LearnProgressStore.markUnknownWithOutcome(context, id)
                        knownWordIds = outcome.knownIds
                        unknownWordIds = outcome.unknownIds
                        learnStats = LearnProgressStore.loadStats(context)
                        WidgetPrefs.refreshAllWidgets(context)
                        if (outcome.streakJustExtended) {
                            streakJustExtended = true
                            showFieryStreakScreen = true
                        }
                    },
                    onClearStatus = { id ->
                        val (k, u) = LearnProgressStore.clearStatus(context, id)
                        knownWordIds = k
                        unknownWordIds = u
                    },
                    onRecordSkillResult = { id, skill, isCorrect, xpDelta ->
                        val outcome = SkillProgressStore.recordSkillResult(
                            context = context,
                            entryId = id,
                            skill = skill,
                            isCorrect = isCorrect,
                            xpDelta = xpDelta
                        )
                        if (skill == PracticeSkill.VOCAB) {
                            knownWordIds = outcome.knownIds
                            unknownWordIds = outcome.unknownIds
                        }
                        learnStats = LearnProgressStore.loadStats(context)
                        WidgetPrefs.refreshAllWidgets(context)
                        if (xpDelta > 0) {
                            xpPopupAmount = xpDelta
                            xpPopupNonce++
                        }
                        if (outcome.streakJustExtended) {
                            streakJustExtended = true
                            showFieryStreakScreen = true
                        }
                    },
                    onAddEntries = { newItems, listTitle ->
                        val formIndex = WordFamilyMatcher.buildFormIndex(entries, dictionaryEngine)
                        val seenForms = formIndex.keys.toHashSet()
                        val filteredNew = ArrayList<WordEntry>()
                        for (item in newItems) {
                            val candForms = WordFamilyMatcher.collectEntryFormKeys(item, dictionaryEngine)
                            if (item.normalizedKey !in seenForms && candForms.none { it in seenForms }) {
                                filteredNew.add(item)
                                seenForms.add(item.normalizedKey)
                                seenForms.addAll(candForms)
                            }
                        }
                        if (filteredNew.isNotEmpty()) {
                            entries = filteredNew + entries
                            storage.saveEntries(entries)
                            WidgetPrefs.refreshAllWidgets(context)
                            showToast("Added ${filteredNew.size} words from $listTitle")
                        } else {
                            showToast("Selected words (or their forms) are already saved")
                        }
                    },
                    onManualEditWord = { word ->
                        viewingEntry = null
                        editingEntry = null
                        entryPrefillText = word
                        showEntrySheet = true
                    },
                    onSubScreenChanged = { open -> learnSubScreenOpen = open },
                    onOpenStreakScreen = {
                        learnStats = LearnProgressStore.loadStats(context)
                        streakJustExtended = false
                        showFieryStreakScreen = true
                    },
                    pagerProgress = learnPagerProgress,
                    onShowToast = ::showToast
                )
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Top Bar + Search + Tag Strip
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(c.bg)
                    .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 10.dp)
            ) {
                if (selectionMode) {
                    // Selection Mode Top Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SmallIconButton(
                                icon = Icons.Rounded.Close,
                                contentDescription = "Exit selection",
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedEntryIds = emptySet()
                                }
                            )
                            Text(
                                text = "${selectedEntryIds.size} selected",
                                fontFamily = FontFamily.Serif,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Medium,
                                color = c.ink
                            )
                        }

                        val visibleIds = filteredEntries.map { it.id }.toSet()
                        val allVisibleSelected = visibleIds.isNotEmpty() && visibleIds.all { it in selectedEntryIds }
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(c.bgSoft)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedEntryIds = if (allVisibleSelected) {
                                        selectedEntryIds - visibleIds
                                    } else {
                                        selectedEntryIds + visibleIds
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SelectAll,
                                contentDescription = null,
                                tint = c.ink,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (allVisibleSelected) "Deselect" else "Select All",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = c.ink
                            )
                        }
                    }
                } else {
                    // Standard Top Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f).padding(end = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            val swipeProgress = (pagerState.currentPage + pagerState.currentPageOffsetFraction).coerceIn(0f, 1f)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.weight(1f, fill = false)
                            ) {
                                Text(
                                    text = "Minevra",
                                    fontFamily = LocalHeadwordFontFamily.current,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = c.ink,
                                    letterSpacing = (-0.4).sp,
                                    maxLines = 1
                                )
                                Text(
                                    text = "Wordbook",
                                    fontFamily = LocalHeadwordFontFamily.current,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = c.ink,
                                    letterSpacing = (-0.4).sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .alpha((1f - swipeProgress * 0.75f).coerceIn(0.25f, 1f))
                                        .offset(x = (-swipeProgress * 18f).dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(c.bgSoft)
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = entries.size.toString(),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    color = c.inkMuted
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            SmallIconButton(
                                icon = if (hideMeanings) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (hideMeanings) "Show meanings" else "Hide meanings",
                                active = hideMeanings,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    hideMeanings = !hideMeanings
                                    revealedMeaningIds = emptySet()
                                    showToast(if (hideMeanings) "Meanings hidden" else "Meanings visible")
                                }
                            )
                            SmallIconButton(
                                icon = if (sortMode == SortMode.SHUFFLE) Icons.Rounded.Shuffle else Icons.Rounded.SwapVert,
                                contentDescription = "Sort and shuffle",
                                subtleActive = sortMode != SortMode.NEWEST,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    showSortDialog = true
                                }
                            )
                            SmallIconButton(
                                icon = Icons.Rounded.Settings,
                                contentDescription = "Settings",
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    showSettingsDialog = true
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(11.dp))

                // Search Bar
                BasicTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    cursorBrush = SolidColor(c.accent),
                    textStyle = TextStyle(color = c.ink, fontSize = 14.5.sp),
                    decorationBox = { inner ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp)
                                .ambientGlow(c.glowSubtle, cornerRadius = 15.dp, blurRadius = 10.dp, offsetY = 1.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(c.bgElevated)
                                .border(1.dp, c.border, RoundedCornerShape(15.dp))
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = c.inkMuted,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Search words, meanings, examples, tags...",
                                        color = c.inkMuted,
                                        fontSize = 14.sp,
                                        maxLines = 1
                                    )
                                }
                                inner()
                            }
                            if (searchQuery.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .clickable { searchQuery = "" },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear",
                                        tint = c.inkMuted,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                    }
                )

                Spacer(Modifier.height(11.dp))

                // Tag Filter Chips Strip (active tag exposes AI button for Tag-based AI study)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    SelectablePill(
                        text = "All",
                        selected = activeTagId == "all",
                        count = tagCounts["all"] ?: 0,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            activeTagId = "all"
                        }
                    )
                    tags.forEach { tag ->
                        val isActive = activeTagId == tag.id
                        val countForTag = tagCounts[tag.id] ?: 0
                        SelectablePill(
                            text = tag.name,
                            selected = isActive,
                            count = countForTag,
                            showAiIcon = isActive && countForTag > 0 && !selectionMode,
                            onAiClick = {
                                val tagEntries = entries.filter { tag.id in it.tagIds }
                                triggerBatchAi(tagEntries, "#${tag.name}")
                            },
                            showEditIcon = !tag.builtin && isActive && !selectionMode,
                            onEditClick = {
                                editingTag = tag
                                showTagDialog = true
                            },
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                activeTagId = tag.id
                            }
                        )
                    }
                }
            }

            if (isScrolled) {
                HorizontalDivider(thickness = 1.dp, color = c.border)
            }

            // Entry List or Empty State
            if (filteredEntries.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 28.dp, vertical = 56.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(c.bgSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MenuBook,
                                contentDescription = null,
                                tint = c.inkSecondary,
                                modifier = Modifier.size(23.dp)
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = when {
                                searchQuery.isNotBlank() -> "No matching entries"
                                activeTagId != "all" -> "No words tagged #${tagNameOf(activeTagId)}"
                                else -> "Your wordbook is empty"
                            },
                            fontFamily = FontFamily.Serif,
                            fontSize = 20.sp,
                            color = c.ink
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = when {
                                searchQuery.isNotBlank() -> "Nothing found for \"$searchQuery\"."
                                activeTagId != "all" -> "Tap + New Word below to save your first entry with this tag."
                                else -> "Tap + New Word below to capture English words, phrasal verbs, or irregular verbs with tags."
                            },
                            fontSize = 13.5.sp,
                            lineHeight = 20.sp,
                            color = c.inkMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 18.dp,
                        end = 18.dp,
                        top = 8.dp,
                        bottom = 144.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    val needsSchemaUpgrade = wordbookSchemaVersion < WordbookStorage.CURRENT_WORDBOOK_SCHEMA_VERSION &&
                        upgradeScanReady &&
                        (upgradeInflectionCount > 0 || upgradeConflicts.isNotEmpty())
                    if (!dismissedUpgradeBanner && needsSchemaUpgrade && searchQuery.isBlank() && activeTagId == "all" && !selectionMode) {
                        item(key = "word_improvements_banner") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(c.bgElevated)
                                    .border(1.dp, c.borderStrong, RoundedCornerShape(16.dp))
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Wordbook Upgrade (v$wordbookSchemaVersion → v${WordbookStorage.CURRENT_WORDBOOK_SCHEMA_VERSION})",
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = c.ink
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Dismiss",
                                        tint = c.inkMuted,
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clickable { dismissedUpgradeBanner = true }
                                    )
                                }
                                val summaryParts = buildList {
                                    if (upgradeInflectionCount > 0) {
                                        add("$upgradeInflectionCount ${if (upgradeInflectionCount == 1) "word" else "words"} with new inflections")
                                    }
                                    if (upgradeConflicts.isNotEmpty()) {
                                        add("${upgradeConflicts.size} same-form ${if (upgradeConflicts.size == 1) "duplicate" else "duplicates"} to review")
                                    }
                                }.joinToString(" and ")
                                Text(
                                    text = "One-time wordbook update ready: $summaryParts.",
                                    fontSize = 12.5.sp,
                                    lineHeight = 18.sp,
                                    color = c.inkSecondary
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    PrimaryPillButton(
                                        text = "Review & Upgrade",
                                        onClick = { showUpgradeSheet = true },
                                        verticalPadding = 8.dp,
                                        horizontalPadding = 16.dp
                                    )
                                    SecondaryPillButton(
                                        text = "Later",
                                        onClick = { dismissedUpgradeBanner = true }
                                    )
                                }
                            }
                        }
                    }

                    items(items = filteredEntries, key = { it.id }) { entry ->
                        val visibleTagNames = if (activeTagId == "all") {
                            tagNamesOf(entry.tagIds)
                        } else {
                            tagNamesOf(entry.tagIds.filter { it != activeTagId })
                        }
                        val isSelected = entry.id in selectedEntryIds
                        WordEntryCard(
                            entry = entry,
                            tagNames = visibleTagNames,
                            hideMeaning = hideMeanings,
                            isMeaningRevealed = entry.id in revealedMeaningIds,
                            selectionMode = selectionMode,
                            isSelected = isSelected,
                            onSpeak = ::speakText,
                            onRevealMeaning = {
                                revealedMeaningIds = revealedMeaningIds + entry.id
                            },
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (selectionMode) {
                                    selectedEntryIds = if (isSelected) {
                                        selectedEntryIds - entry.id
                                    } else {
                                        selectedEntryIds + entry.id
                                    }
                                } else {
                                    viewingEntry = entry
                                }
                            },
                            onLongClick = {
                                selectedEntryIds = if (isSelected) {
                                    selectedEntryIds - entry.id
                                } else {
                                    selectedEntryIds + entry.id
                                }
                            },
                            modifier = Modifier.animateItem(
                                fadeInSpec = FastMotion.fastTween(120),
                                placementSpec = FastMotion.snappySpring(),
                                fadeOutSpec = FastMotion.fastTween(90)
                            )
                        )
                    }
                }
            }
            }

                    // FloatingDock anchored inside Wordbook page so it slides smoothly with the page
                    AnimatedVisibility(
                        visible = !selectionMode,
                        enter = fadeIn(FastMotion.fastTween(120)) + slideInVertically(
                            initialOffsetY = { it / 2 },
                            animationSpec = FastMotion.snappySpring()
                        ),
                        exit = fadeOut(FastMotion.fastTween(90)) + slideOutVertically(
                            targetOffsetY = { it / 2 },
                            animationSpec = FastMotion.fastTween(90)
                        ),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 36.dp)
                    ) {
                        FloatingDock(
                            onNewWord = {
                                viewingEntry = null
                                editingEntry = null
                                entryPrefillText = null
                                showEntrySheet = true
                            },
                            onBulkExtract = {
                                viewingEntry = null
                                bulkExtractPrefill = null
                                showBulkExtractSheet = true
                            },
                            onNewTag = {
                                editingTag = null
                                showTagDialog = true
                            }
                        )
                    }
                }
            }
        }

        // Fixed 2-Dot Page Indicator below FloatingDock (stays stationary; inner dot smoothly glides & fills)
        AnimatedVisibility(
            visible = !selectionMode && !learnSubScreenOpen,
            enter = fadeIn(FastMotion.fastTween(120)),
            exit = fadeOut(FastMotion.fastTween(90)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 14.dp)
        ) {
            val rawProgress = (pagerState.currentPage + pagerState.currentPageOffsetFraction).coerceIn(0f, 1f)
            val dotSize = 9.dp
            val dotSpacing = 11.dp
            val step = dotSize + dotSpacing // 20.dp
            val head = (rawProgress * 2f).coerceIn(0f, 1f)
            val tail = ((rawProgress - 0.5f) * 2f).coerceIn(0f, 1f)
            val indicatorOffset = step * tail
            val indicatorWidth = dotSize + step * (head - tail)

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(c.bgElevated.copy(alpha = 0.92f))
                    .border(1.dp, c.border, CircleShape)
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        scope.launch { pagerState.animateScrollToPage(if (activePage == 0) 1 else 0) }
                    }
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(dotSpacing),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(dotSize)
                            .clip(CircleShape)
                            .background(c.bgSoft)
                            .border(1.2.dp, c.borderStrong, CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .size(dotSize)
                            .clip(CircleShape)
                            .background(c.bgSoft)
                            .border(1.2.dp, c.borderStrong, CircleShape)
                    )
                }

                Box(
                    modifier = Modifier
                        .offset(x = indicatorOffset)
                        .width(indicatorWidth)
                        .height(dotSize)
                        .clip(CircleShape)
                        .background(c.accent)
                )
            }
        }

        AnimatedVisibility(
            visible = selectionMode,
            enter = fadeIn(FastMotion.fastTween(100)) + slideInVertically(
                initialOffsetY = { it / 2 },
                animationSpec = FastMotion.snappySpring()
            ),
            exit = fadeOut(FastMotion.fastTween(80)) + slideOutVertically(
                targetOffsetY = { it / 2 },
                animationSpec = FastMotion.fastTween(90)
            ),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            MultiSelectDock(
                onBatchTags = { showBatchTagDialog = true },
                onBatchAi = {
                    triggerBatchAi(selectedEntries, null)
                },
                onBatchDelete = {
                    val now = System.currentTimeMillis()
                    val removed = entries.filter { it.id in selectedEntryIds }
                    val count = removed.size
                    entries = entries.filterNot { it.id in selectedEntryIds }
                    trashEntries = removed.map { TrashedEntry(it, now) } + trashEntries
                    storage.saveEntries(entries)
                    storage.saveTrash(trashEntries)
                    WidgetPrefs.refreshAllWidgets(context)
                    selectedEntryIds = emptySet()
                    showToast("Moved $count ${if (count == 1) "entry" else "entries"} to Trash")
                }
            )
        }

        // View Bottom Sheet (Read-first mode with Speak, AI, and Edit)
        EntryViewSheet(
            visible = viewingEntry != null,
            entry = viewingEntry,
            tagNames = viewingEntry?.let { tagNamesOf(it.tagIds) } ?: emptyList(),
            onSpeak = ::speakText,
            onAiClick = { target ->
                openAiAppPicker(
                    prompt = AiLauncher.buildSingleWordPrompt(target),
                    subtitle = "Word: \"${target.displayHeadword}\""
                )
            },
            onEdit = { target ->
                viewingEntry = null
                editingEntry = target
                entryPrefillText = null
                showEntrySheet = true
            },
            onDismiss = { viewingEntry = null }
        )

        // Add / Edit Bottom Sheet
        EntryBottomSheet(
            visible = showEntrySheet,
            editingEntry = editingEntry,
            prefillText = entryPrefillText,
            dictWordCount = dictWordCount,
            activeTagId = activeTagId,
            tags = tags,
            existingEntries = entries,
            dictionaryEngine = dictionaryEngine,
            onDismiss = {
                showEntrySheet = false
                entryPrefillText = null
            },
            onOpenExisting = { existing ->
                showEntrySheet = false
                entryPrefillText = null
                viewingEntry = existing
            },
            onSave = { saved ->
                val idx = entries.indexOfFirst { it.id == saved.id }
                entries = if (idx >= 0) {
                    entries.toMutableList().apply { this[idx] = saved }
                } else {
                    listOf(saved) + entries
                }
                storage.saveEntries(entries)
                WidgetPrefs.refreshAllWidgets(context)
                showEntrySheet = false
                entryPrefillText = null
                showToast(if (idx >= 0) "Entry updated" else "Saved to wordbook")
            },
            onDelete = { id ->
                val target = entries.firstOrNull { it.id == id }
                entries = entries.filterNot { it.id == id }
                if (target != null) {
                    trashEntries = listOf(TrashedEntry(target, System.currentTimeMillis())) + trashEntries
                    storage.saveTrash(trashEntries)
                }
                storage.saveEntries(entries)
                WidgetPrefs.refreshAllWidgets(context)
                showEntrySheet = false
                entryPrefillText = null
                viewingEntry = null
                showToast("Moved to Trash (30 days)")
            },
            onShowToast = ::showToast
        )

        // Bulk Text Word Extractor Bottom Sheet
        BulkExtractSheet(
            visible = showBulkExtractSheet,
            prefillText = bulkExtractPrefill,
            activeTagId = activeTagId,
            tags = tags,
            existingEntries = entries,
            dictionaryEngine = dictionaryEngine,
            dictWordCount = dictWordCount,
            onDismiss = {
                showBulkExtractSheet = false
                bulkExtractPrefill = null
            },
            onAddEntries = { newItems ->
                if (newItems.isNotEmpty()) {
                    val existingSet = entries.map { it.normalizedKey }.toHashSet()
                    val filteredNew = newItems.filter { it.normalizedKey !in existingSet }
                    if (filteredNew.isNotEmpty()) {
                        entries = filteredNew + entries
                        storage.saveEntries(entries)
                        showToast(
                            if (filteredNew.size == 1) "Added 1 word with forms"
                            else "Added ${filteredNew.size} words with forms"
                        )
                    } else {
                        showToast("All selected words are already saved")
                    }
                }
                showBulkExtractSheet = false
                bulkExtractPrefill = null
            },
            onShowToast = ::showToast
        )

        // Sort & Shuffle Dialog
        SortModalDialog(
            visible = showSortDialog,
            currentMode = sortMode,
            onSelect = { chosen ->
                sortMode = chosen
                if (chosen == SortMode.SHUFFLE) {
                    shuffleSeed++
                }
                showSortDialog = false
                showToast(
                    when (chosen) {
                        SortMode.NEWEST -> "Sorted by newest"
                        SortMode.ALPHA_ASC -> "Sorted A to Z"
                        SortMode.ALPHA_DESC -> "Sorted Z to A"
                        SortMode.SHUFFLE -> "List shuffled"
                    }
                )
            },
            onDismiss = { showSortDialog = false }
        )

        // Batch Tag Edit Dialog
        BatchTagModalDialog(
            visible = showBatchTagDialog,
            selectedEntries = selectedEntries,
            tags = tags,
            onApply = { toAdd, toRemove ->
                if (toAdd.isNotEmpty() || toRemove.isNotEmpty()) {
                    entries = entries.map { e ->
                        if (e.id !in selectedEntryIds) e
                        else {
                            val updated = (e.tagIds.toSet() + toAdd - toRemove)
                                .toList()
                                .ifEmpty { listOf("general") }
                            e.copy(tagIds = updated)
                        }
                    }
                    storage.saveEntries(entries)
                    showToast("Updated tags for ${selectedEntryIds.size} entries")
                }
                showBatchTagDialog = false
                selectedEntryIds = emptySet()
            },
            onDismiss = { showBatchTagDialog = false }
        )

        // AI Batch Mode Dialog (Word-by-Word vs Unified Paragraph)
        AiBatchModeDialog(
            visible = showAiBatchModeDialog,
            wordCount = aiBatchTargets.size,
            contextLabel = aiBatchContextLabel,
            onChooseMode = { mode ->
                showAiBatchModeDialog = false
                val prompt = when (mode) {
                    AiBatchMode.WORD_BY_WORD -> AiLauncher.buildBatchBreakdownPrompt(aiBatchTargets, aiBatchContextLabel)
                    AiBatchMode.PARAGRAPH -> AiLauncher.buildBatchParagraphPrompt(aiBatchTargets, aiBatchContextLabel)
                }
                val label = aiBatchContextLabel?.let { "$it · " } ?: ""
                openAiAppPicker(
                    prompt = prompt,
                    subtitle = "$label${aiBatchTargets.size} words · ${mode.title}"
                )
            },
            onDismiss = { showAiBatchModeDialog = false }
        )

        // AI App Picker Bottom Sheet
        AiAppPickerSheet(
            visible = pendingAiPrompt != null,
            subtitle = pendingAiSubtitle,
            installedApps = detectedAiApps,
            onPickApp = { app ->
                val prompt = pendingAiPrompt ?: return@AiAppPickerSheet
                pendingAiPrompt = null
                selectedEntryIds = emptySet()
                val msg = AiLauncher.launchAiApp(context, app, prompt)
                showToast(msg)
            },
            onCopyOnly = {
                val prompt = pendingAiPrompt ?: return@AiAppPickerSheet
                AiLauncher.copyToClipboard(context, prompt)
                pendingAiPrompt = null
                selectedEntryIds = emptySet()
                showToast("English prompt copied to clipboard")
            },
            onSystemShare = {
                val prompt = pendingAiPrompt ?: return@AiAppPickerSheet
                pendingAiPrompt = null
                selectedEntryIds = emptySet()
                AiLauncher.openSystemShare(context, prompt)
            },
            onDismiss = { pendingAiPrompt = null }
        )

        // Tag Create / Edit Dialog
        TagModalDialog(
            visible = showTagDialog,
            editingTag = editingTag,
            onDismiss = { showTagDialog = false },
            onConfirm = { newName ->
                val current = editingTag
                if (current != null) {
                    tags = tags.map { if (it.id == current.id) it.copy(name = newName) else it }
                    storage.saveTags(tags)
                    showTagDialog = false
                    showToast("Tag renamed")
                } else {
                    val newId = "t_${System.currentTimeMillis()}"
                    tags = tags + TagItem(id = newId, name = newName, builtin = false)
                    storage.saveTags(tags)
                    activeTagId = newId
                    showTagDialog = false
                    showToast("Tag \"$newName\" created")
                }
            },
            onDelete = { tagId ->
                entries = entries.map { e ->
                    val remaining = e.tagIds.filterNot { it == tagId }
                    e.copy(tagIds = remaining.ifEmpty { listOf("general") })
                }
                tags = tags.filterNot { it.id == tagId }
                if (activeTagId == tagId) activeTagId = "all"
                storage.saveTags(tags)
                storage.saveEntries(entries)
                showTagDialog = false
                showToast("Tag removed")
            }
        )

        // Full-Page Settings, Support, About & Changelog
        SettingsFullScreen(
            visible = showSettingsDialog,
            userProfile = userProfile,
            onUpdateProfile = { updated ->
                userProfile = updated
                UserProfileStore.save(context, updated)
            },
            themeOption = themeOption,
            onSelectTheme = onSelectTheme,
            fontOption = fontOption,
            onSelectFont = onSelectFont,
            headwordFontOption = headwordFontOption,
            onSelectHeadwordFont = onSelectHeadwordFont,
            fontSizeStep = fontSizeStep,
            onSelectFontSizeStep = onSelectFontSizeStep,
            glowEnabled = glowEnabled,
            onToggleGlow = onToggleGlow,
            snowEnabled = snowEnabled,
            onToggleSnow = onToggleSnow,
            wordCount = dictWordCount,
            isFullDict = dictIsFull,
            savedEntriesCount = entries.size,
            tagsCount = tags.size,
            trashEntries = trashEntries,
            onRestoreTrashEntry = { id ->
                val item = trashEntries.firstOrNull { it.entry.id == id }
                if (item != null) {
                    trashEntries = trashEntries.filterNot { it.entry.id == id }
                    entries = listOf(item.entry) + entries
                    storage.saveTrash(trashEntries)
                    storage.saveEntries(entries)
                    WidgetPrefs.refreshAllWidgets(context)
                    showToast("Restored \"${item.entry.displayHeadword}\"")
                }
            },
            onDeleteTrashForever = { id ->
                trashEntries = trashEntries.filterNot { it.entry.id == id }
                storage.saveTrash(trashEntries)
                showToast("Deleted permanently")
            },
            onEmptyTrash = {
                trashEntries = emptyList()
                storage.saveTrash(trashEntries)
                showToast("Trash emptied")
            },
            sessionSize = learnStats.sessionSize,
            onSelectSessionSize = { sz ->
                LearnProgressStore.saveSessionSize(context, sz)
                learnStats = LearnProgressStore.loadStats(context)
                showToast(if (sz == 0) "Session size: All words" else "Session size: $sz words")
            },
            dailyXpGoal = learnStats.dailyXpGoal,
            onSelectDailyXpGoal = { goal ->
                LearnProgressStore.saveDailyXpGoal(context, goal)
                learnStats = LearnProgressStore.loadStats(context)
                WidgetPrefs.refreshAllWidgets(context)
                showToast("Daily goal: $goal XP")
            },
            soundEffectsEnabled = soundEffectsEnabled,
            onToggleSoundEffects = { enabled ->
                soundEffectsEnabled = enabled
                SoundEffectsManager.setEnabled(context, enabled)
                if (enabled) SoundEffectsManager.playCorrect(context)
                showToast(if (enabled) "Sound effects enabled" else "Sound effects muted")
            },
            reminderSettings = reminderSettings,
            onUpdateReminder = { next ->
                reminderSettings = next
                ReminderScheduler.saveAndSchedule(context, next)
                showToast(if (next.enabled) "Reminder set for ${next.formattedTime}" else "Daily reminder disabled")
            },
            snapshots = snapshots,
            currentEntries = entries,
            tags = tags,
            wordbookSchemaVersion = wordbookSchemaVersion,
            onSelectTagFilter = { tagId ->
                activeTagId = tagId
                showSettingsDialog = false
            },
            onCreateTag = { newName ->
                val newId = "t_${System.currentTimeMillis()}"
                tags = tags + TagItem(id = newId, name = newName, builtin = false)
                storage.saveTags(tags)
                showToast("Tag \"$newName\" created")
            },
            onRenameTag = { tagId, newName ->
                tags = tags.map { if (it.id == tagId) it.copy(name = newName) else it }
                storage.saveTags(tags)
                showToast("Tag renamed")
            },
            onDeleteTag = { tagId ->
                entries = entries.map { e ->
                    val remaining = e.tagIds.filterNot { it == tagId }
                    e.copy(tagIds = remaining.ifEmpty { listOf("general") })
                }
                tags = tags.filterNot { it.id == tagId }
                if (activeTagId == tagId) activeTagId = "all"
                storage.saveTags(tags)
                storage.saveEntries(entries)
                showToast("Tag removed")
            },
            onRestoreSnapshot = { chosen ->
                val safety = storage.saveNamedSnapshot("Before Restore", tags, entries)
                tags = chosen.tags.ifEmpty { com.minevra.wordbook.data.WordData.DEFAULT_TAGS }
                entries = chosen.entries
                activeTagId = "all"
                selectedEntryIds = emptySet()
                storage.saveTags(tags)
                storage.saveEntries(entries)
                snapshots = safety
                WidgetPrefs.refreshAllWidgets(context)
                showToast("Switched to \"${chosen.label}\" (${chosen.entries.size} words)")
            },
            onCreateManualSnapshot = {
                snapshots = storage.saveNamedSnapshot("Manual Backup", tags, entries)
                showToast("Snapshot saved (${snapshots.size}/5)")
            },
            onDeleteSnapshot = { snapId ->
                snapshots = storage.deleteSnapshot(snapId)
                showToast("Snapshot removed")
            },
            onOpenWordbookUpgrade = {
                runUpgradeScan(openSheetAfter = true)
            },
            onRedownloadDict = {
                showSettingsDialog = false
                startFullDownload()
            },
            onOpenImportCenter = {
                showSettingsDialog = false
                importPreview = null
                showImportCenter = true
            },
            onExportBackup = {
                val stamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                exportLauncher.launch("minevra-wordbook-backup-$stamp.json")
            },
            onExportMarkdown = {
                if (entries.isEmpty()) {
                    showToast("No entries to export")
                } else {
                    val stamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                    exportMarkdownLauncher.launch("minevra-wordbook-$stamp.md")
                }
            },
            onShowToast = ::showToast,
            onDismiss = { showSettingsDialog = false }
        )

        WordbookUpgradeSheet(
            visible = showUpgradeSheet,
            currentSchemaVersion = wordbookSchemaVersion,
            targetSchemaVersion = WordbookStorage.CURRENT_WORDBOOK_SCHEMA_VERSION,
            inflectionUpgradeCount = upgradeInflectionCount,
            duplicateConflicts = upgradeConflicts,
            onApplyUpgrade = { approvedMerges ->
                scope.launch {
                    val safety = withContext(Dispatchers.IO) {
                        storage.saveNamedSnapshot("Pre-Upgrade", tags, entries)
                    }
                    snapshots = safety

                    val (finalEntries, mergedCount, inflUpdatedCount) = withContext(Dispatchers.Default) {
                        var updatedInfl = 0
                        val byId = LinkedHashMap<String, WordEntry>(entries.size)
                        for (e in entries) {
                            val next = if (e.type == com.minevra.wordbook.data.EntryType.WORD &&
                                (e.inflections == null || !e.inflections.hasAny)
                            ) {
                                val infl = dictionaryEngine.extractInflections(e.word, e.forms)
                                if (infl.hasAny) {
                                    updatedInfl++
                                    e.copy(inflections = infl)
                                } else e
                            } else e
                            byId[next.id] = next
                        }

                        var merged = 0
                        for (action in approvedMerges) {
                            val keep = byId[action.keepId]
                            val dup = byId[action.mergeId]
                            if (keep != null && dup != null && keep.id != dup.id) {
                                byId[keep.id] = WordFamilyMatcher.mergeEntries(keep, dup)
                                byId.remove(dup.id)
                                merged++
                            }
                        }
                        Triple(byId.values.toList(), merged, updatedInfl)
                    }

                    entries = finalEntries
                    storage.saveEntries(entries)
                    wordbookSchemaVersion = WordbookStorage.CURRENT_WORDBOOK_SCHEMA_VERSION
                    storage.saveWordbookSchemaVersion(wordbookSchemaVersion)
                    dismissedUpgradeBanner = true
                    showUpgradeSheet = false
                    upgradeInflectionCount = 0
                    upgradeConflicts = emptyList()
                    WidgetPrefs.refreshAllWidgets(context)

                    val msg = buildList {
                        if (inflUpdatedCount > 0) add("$inflUpdatedCount inflections updated")
                        if (mergedCount > 0) add("$mergedCount duplicates merged")
                    }.joinToString(" · ").ifEmpty { "Wordbook upgraded to v$wordbookSchemaVersion" }
                    showToast(msg)
                }
            },
            onSkipForever = {
                wordbookSchemaVersion = WordbookStorage.CURRENT_WORDBOOK_SCHEMA_VERSION
                storage.saveWordbookSchemaVersion(wordbookSchemaVersion)
                dismissedUpgradeBanner = true
                showUpgradeSheet = false
                showToast("Marked wordbook up to date (v$wordbookSchemaVersion)")
            },
            onDismiss = { showUpgradeSheet = false }
        )

        // Import Center, Recent Uploads & Conflict Resolution Sheet
        ImportCenterSheet(
            visible = showImportCenter,
            history = importHistory,
            previewData = importPreview,
            onPickMarkdown = {
                importMarkdownLauncher.launch(arrayOf("text/markdown", "text/plain", "text/*", "*/*"))
            },
            onPickJson = {
                importLauncher.launch(arrayOf("application/json", "*/*"))
            },
            onClearPreview = { importPreview = null },
            onConfirmImport = { selectedNewIds, selectedConflictIds ->
                val data = importPreview ?: return@ImportCenterSheet
                val chosenNew = data.newEntries.filter { it.id in selectedNewIds }
                val conflictMap = data.exampleConflicts
                    .filter { it.existingEntry.id in selectedConflictIds }
                    .associateBy { it.existingEntry.id }

                val updatedExisting = entries.map { e ->
                    val conflict = conflictMap[e.id]
                    if (conflict != null) {
                        val mergedExample = if (e.example.isBlank()) {
                            conflict.incomingExample
                        } else {
                            e.example.trim() + "\n" + conflict.incomingExample
                        }
                        e.copy(example = mergedExample, updatedAt = System.currentTimeMillis())
                    } else {
                        e
                    }
                }

                tags = data.updatedTags
                entries = chosenNew + updatedExisting
                storage.saveTags(tags)
                storage.saveEntries(entries)

                importHistory = ImportManager.recordHistory(
                    context = context,
                    fileName = data.fileName,
                    fileType = data.fileType,
                    addedWords = chosenNew.map { it.displayHeadword },
                    updatedWords = conflictMap.values.map { it.existingEntry.displayHeadword }
                )

                importPreview = null
                showImportCenter = false
                showToast("Imported ${chosenNew.size} new, updated ${conflictMap.size}")
            },
            onDismiss = {
                importPreview = null
                showImportCenter = false
            }
        )

        // Animated Floating +XP Popup
        AnimatedVisibility(
            visible = xpPopupAmount > 0,
            enter = fadeIn(FastMotion.fastTween(140)) + slideInVertically(
                initialOffsetY = { it / 2 },
                animationSpec = FastMotion.snappySpring()
            ),
            exit = fadeOut(FastMotion.fastTween(220)) + slideOutVertically(
                targetOffsetY = { -it },
                animationSpec = FastMotion.fastTween(220)
            ),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 64.dp)
        ) {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(androidx.compose.ui.graphics.Color(0xFF58CC02))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = androidx.compose.ui.graphics.Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "+$xpPopupAmount XP",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = androidx.compose.ui.graphics.Color.White
                )
            }
        }

        // Snappy Toast Pill
        AnimatedVisibility(
            visible = toastMessage != null,
            enter = fadeIn(FastMotion.fastTween(90)) + slideInVertically(
                initialOffsetY = { it / 2 },
                animationSpec = FastMotion.snappySpring()
            ),
            exit = fadeOut(FastMotion.fastTween(90)) + slideOutVertically(
                targetOffsetY = { it / 2 },
                animationSpec = FastMotion.fastTween(90)
            ),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 86.dp)
        ) {
            Box(
                modifier = Modifier
                    .ambientGlow(c.glowPrimary, cornerRadius = 99.dp, blurRadius = 14.dp)
                    .clip(CircleShape)
                    .background(c.accent)
                    .padding(horizontal = 16.dp, vertical = 9.dp)
            ) {
                Text(
                    text = toastMessage.orEmpty(),
                    color = c.accentInk,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // First-launch one-time dictionary setup overlay
        SetupOverlay(
            state = setupState,
            onRetry = ::startFullDownload,
            onUseCore = {
                scope.launch {
                    dictionaryEngine.saveCoreDictionary()
                    dictWordCount = dictionaryEngine.wordCount
                    dictIsFull = dictionaryEngine.isFullDictionary
                    setupState = setupState.copy(visible = false)
                    showToast("Core offline dictionary ready")
                }
            }
        )

        // Auto-Update Dialog (GitHub Releases)
        UpdateAvailableDialog(
            updateInfo = availableUpdate,
            onDismiss = { availableUpdate = null }
        )

        // Post-Update What's New Dialog
        WhatsNewDialog(
            visible = showWhatsNew,
            onDismiss = {
                UpdateChecker.markCurrentVersionSeen(context)
                showWhatsNew = false
            }
        )

        // Fiery Daily Streak Celebration & Showcase Screen
        FieryStreakScreen(
            visible = showFieryStreakScreen,
            stats = learnStats,
            justExtended = streakJustExtended,
            onDismiss = { showFieryStreakScreen = false }
        )

        // First-launch Profile Name & Icon Setup
        ProfileSetupOverlay(
            visible = !setupState.visible && !userProfile.onboardingDone,
            initialProfile = userProfile,
            isFirstLaunch = true,
            onSave = { updated ->
                userProfile = updated
                UserProfileStore.save(context, updated)
                showToast("Welcome, ${updated.name}!")
            }
        )
    }
}
