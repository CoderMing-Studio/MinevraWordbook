package com.minevra.wordbook.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minevra.wordbook.data.CourseCategory
import com.minevra.wordbook.data.CourseDetail
import com.minevra.wordbook.data.CourseRepository
import com.minevra.wordbook.data.CourseSection
import com.minevra.wordbook.data.CourseTopicSummary
import com.minevra.wordbook.data.CourseWord
import com.minevra.wordbook.data.DictionaryEngine
import com.minevra.wordbook.data.EntryType
import com.minevra.wordbook.data.LearnProgressStore
import com.minevra.wordbook.data.OnlineWordLookup
import com.minevra.wordbook.data.SoundEffectsManager
import com.minevra.wordbook.data.WordEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val COLOR_NEW_WORD = Color(0xFF9B5DE5)
private val COLOR_IN_WORDBOOK = Color(0xFF2E9E44)

private sealed interface LessonStep {
    val word: CourseWord

    data class Intro(override val word: CourseWord, val isInWordbook: Boolean) : LessonStep
    data class VisualToWord(override val word: CourseWord, val options: List<String>) : LessonStep
    data class WordToVisual(override val word: CourseWord, val visualOptions: List<CourseWord>) : LessonStep
    data class VisualToSpell(override val word: CourseWord) : LessonStep
    data class ContextualClozeChoice(override val word: CourseWord, val options: List<String>) : LessonStep
    data class ReverseDefinition(override val word: CourseWord, val options: List<String>) : LessonStep
    data class CollocationMatch(override val word: CourseWord, val options: List<String>) : LessonStep
    data class WordFormationType(override val word: CourseWord) : LessonStep
    data class OddOneOut(override val word: CourseWord, val options: List<String>) : LessonStep
    data class ShadesOrder(override val word: CourseWord, val shuffled: List<String>) : LessonStep
    data class ContextualClozeType(override val word: CourseWord) : LessonStep
}

private fun buildLessonSteps(
    unitWords: List<CourseWord>,
    allTopicWords: List<CourseWord>,
    savedWordKeys: Set<String>
): List<LessonStep> {
    val steps = mutableListOf<LessonStep>()
    val allHeadwords = allTopicWords.map { it.word }.distinct()
    val visualPool = allTopicWords.filter { WordIllustrationRegistry.hasIllustration(it.visualKey) }

    // Phase 1: Intro cards (NO example sentence so zero spoilers for subsequent drills!)
    unitWords.forEach { w ->
        steps.add(LessonStep.Intro(w, isInWordbook = w.word.lowercase() in savedWordKeys))
    }

    // Phase 2: Visual + 5-method active learning drills
    val drills = mutableListOf<LessonStep>()
    unitWords.forEachIndexed { idx, w ->
        val hasArt = WordIllustrationRegistry.hasIllustration(w.visualKey)

        if (hasArt) {
            // Picture -> Word choice
            val distractors = allHeadwords
                .filter { !it.equals(w.word, ignoreCase = true) }
                .shuffled()
                .take(3)
            if (distractors.size >= 2) {
                drills.add(LessonStep.VisualToWord(w, (distractors + w.word).shuffled()))
            }

            // Word -> 2x2 Picture Grid (when at least 4 illustrated words exist in topic)
            val otherVisuals = visualPool
                .filter { !it.word.equals(w.word, ignoreCase = true) }
                .shuffled()
                .take(3)
            if (otherVisuals.size == 3) {
                drills.add(LessonStep.WordToVisual(w, (otherVisuals + w).shuffled()))
            }

            // Picture -> Spell on 2 words per unit for active recall
            if (idx == 0 || idx == unitWords.lastIndex) {
                drills.add(LessonStep.VisualToSpell(w))
            }
        }

        // 1. Contextual Cloze (multiple choice)
        if (w.clozeSentence.contains("___") && w.clozeDistractors.size >= 2) {
            val clozeOpts = (w.clozeDistractors.take(2) + w.word).distinct().shuffled()
            drills.add(LessonStep.ContextualClozeChoice(w, clozeOpts))
        }

        // 2. Reverse Definition (for non-visualOnly words so pure picture topics stay visual!)
        if (!w.visualOnly && w.simpleDefinition.isNotBlank()) {
            val defDistractors = allHeadwords
                .filter { !it.equals(w.word, ignoreCase = true) }
                .shuffled()
                .take(3)
            if (defDistractors.size >= 2) {
                drills.add(LessonStep.ReverseDefinition(w, (defDistractors + w.word).shuffled()))
            }
        }

        // 3. Collocation Matching
        if (w.collocations.correct.isNotEmpty() && w.collocations.wrong.isNotEmpty()) {
            val colOpts = (w.collocations.correct + w.collocations.wrong).distinct().shuffled()
            drills.add(LessonStep.CollocationMatch(w, colOpts))
        }

        // 4. Word Formation
        if (w.wordFormation.answer.isNotBlank() && w.wordFormation.sentence.contains("___")) {
            drills.add(LessonStep.WordFormationType(w))
        }

        // 5. Odd One Out & Shades of Meaning
        if (w.oddOneOut.words.size >= 3 && w.oddOneOut.odd.isNotBlank()) {
            drills.add(LessonStep.OddOneOut(w, w.oddOneOut.words.shuffled()))
        }
        if (w.shades.size >= 3) {
            drills.add(LessonStep.ShadesOrder(w, w.shades.shuffled()))
        }

        // Active Recall Contextual Cloze typing on non-visual words
        if (!hasArt && w.clozeSentence.contains("___") && (idx == 0 || idx == unitWords.lastIndex)) {
            drills.add(LessonStep.ContextualClozeType(w))
        }
    }

    // Smart shuffle: keep recognition drills slightly ahead of active typing drills,
    // shuffle both pools, and avoid showing the exact same word back-to-back.
    fun smartShuffle(items: List<LessonStep>): List<LessonStep> {
        val pool = items.shuffled().toMutableList()
        val result = ArrayList<LessonStep>(pool.size)
        while (pool.isNotEmpty()) {
            val prevWord = result.lastOrNull()?.word?.word
            val nextIdx = pool.indexOfFirst { !it.word.word.equals(prevWord, ignoreCase = true) }
            val pickIdx = if (nextIdx >= 0) nextIdx else 0
            result.add(pool.removeAt(pickIdx))
        }
        return result
    }

    val (typingDrills, recognitionDrills) = drills.partition {
        it is LessonStep.VisualToSpell || it is LessonStep.WordFormationType || it is LessonStep.ContextualClozeType
    }

    // Mix most recognition drills first, then weave typing drills into the second half
    val shuffledRec = smartShuffle(recognitionDrills)
    val splitPoint = (shuffledRec.size / 2).coerceAtLeast(1)
    val firstHalf = shuffledRec.take(splitPoint)
    val secondHalf = smartShuffle(shuffledRec.drop(splitPoint) + typingDrills)

    steps.addAll(firstHalf)
    steps.addAll(secondHalf)
    return steps
}

@Composable
fun LearnCoursesPage(
    existingEntries: List<WordEntry>,
    dictionaryEngine: DictionaryEngine,
    onSpeak: (String) -> Unit,
    onAddEntries: (List<WordEntry>, String) -> Unit,
    onShowToast: (String) -> Unit,
    onBack: () -> Unit
) {
    val c = LocalWordbookColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val savedWordKeys = remember(existingEntries) {
        existingEntries.map { it.displayHeadword.trim().lowercase() }.toSet()
    }

    var sections by remember { mutableStateOf<List<CourseSection>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var selectedCategory by remember { mutableStateOf<CourseCategory?>(null) }
    var selectedTopic by remember { mutableStateOf<CourseDetail?>(null) }
    var loadingTopicId by remember { mutableStateOf<String?>(null) }
    var activeUnitIndex by remember { mutableStateOf<Int?>(null) }
    var progressRefreshNonce by remember { mutableIntStateOf(0) }

    fun loadCatalog() {
        scope.launch {
            isLoading = true
            errorMessage = null
            val res = CourseRepository.fetchCatalog(context)
            res.onSuccess { sections = it }
                .onFailure { errorMessage = it.message ?: "Failed to load courses" }
            isLoading = false
        }
    }

    LaunchedEffect(Unit) { loadCatalog() }

    BackHandler(enabled = activeUnitIndex != null || selectedTopic != null || selectedCategory != null) {
        when {
            activeUnitIndex != null -> activeUnitIndex = null
            selectedTopic != null -> selectedTopic = null
            selectedCategory != null -> selectedCategory = null
        }
    }

    val currentTopic = selectedTopic
    val currentUnitIdx = activeUnitIndex
    if (currentTopic != null && currentUnitIdx != null) {
        val units = remember(currentTopic) { currentTopic.words.chunked(5) }
        val unitWords = units.getOrElse(currentUnitIdx) { emptyList() }
        CourseLessonSession(
            course = currentTopic,
            unitIndex = currentUnitIdx,
            unitWords = unitWords,
            savedWordKeys = savedWordKeys,
            dictionaryEngine = dictionaryEngine,
            onSpeak = onSpeak,
            onAddEntries = onAddEntries,
            onCompleteUnit = {
                CourseRepository.markUnitCompleted(context, currentTopic.id, currentUnitIdx)
                progressRefreshNonce++
                activeUnitIndex = null
            },
            onBack = { activeUnitIndex = null }
        )
        return
    }

    if (currentTopic != null) {
        CourseUnitsScreen(
            course = currentTopic,
            savedWordKeys = savedWordKeys,
            completedUnits = remember(currentTopic.id, progressRefreshNonce) {
                CourseRepository.getCompletedUnits(context, currentTopic.id)
            },
            onStartUnit = { idx -> activeUnitIndex = idx },
            onBack = { selectedTopic = null }
        )
        return
    }

    val currentCategory = selectedCategory
    if (currentCategory != null) {
        CategoryTopicsScreen(
            category = currentCategory,
            loadingTopicId = loadingTopicId,
            progressRefreshNonce = progressRefreshNonce,
            onSelectTopic = { topicSummary ->
                if (!topicSummary.ready) {
                    onShowToast("Coming soon in the next content update!")
                } else {
                    loadingTopicId = topicSummary.id
                    scope.launch {
                        val res = CourseRepository.fetchTopicDetail(context, topicSummary, currentCategory.illustration)
                        loadingTopicId = null
                        res.onSuccess { selectedTopic = it }
                            .onFailure { onShowToast(it.message ?: "Could not open topic") }
                    }
                }
            },
            onBack = { selectedCategory = null }
        )
        return
    }

    // Level 1: Main Illustrated Categories grouped by Sections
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
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SmallIconButton(
                    icon = Icons.Rounded.ArrowBack,
                    contentDescription = "Back",
                    onClick = onBack
                )
                Column {
                    Text(
                        text = "Learn",
                        fontFamily = FontFamily.Serif,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Medium,
                        color = c.ink
                    )
                    Text(
                        text = "Interactive vocabulary courses",
                        fontSize = 12.sp,
                        color = c.inkMuted
                    )
                }
            }
            SmallIconButton(
                icon = Icons.Rounded.Refresh,
                contentDescription = "Refresh",
                onClick = { loadCatalog() }
            )
        }

        HorizontalDivider(thickness = 1.dp, color = c.border)

        when {
            isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = c.accent)
                }
            }
            errorMessage != null -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = errorMessage.orEmpty(),
                        fontSize = 14.sp,
                        color = c.inkSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(14.dp))
                    PrimaryPillButton(text = "Retry", onClick = { loadCatalog() })
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    sections.forEach { section ->
                        item(key = "sec_${section.id}") {
                            Text(
                                text = section.title.uppercase(),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.7.sp,
                                color = c.inkMuted,
                                modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                            )
                        }
                        items(section.categories, key = { it.id }) { cat ->
                            val readyCount = cat.topics.count { it.ready }
                            val totalTopics = cat.topics.size
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .ambientGlow(c.glowSubtle, cornerRadius = 22.dp, blurRadius = 16.dp, offsetY = 4.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(c.bgElevated)
                                    .border(1.dp, c.border, RoundedCornerShape(22.dp))
                                    .clickable { selectedCategory = cat }
                            ) {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    CourseCoverIllustration(
                                        illustrationKey = cat.illustration,
                                        height = 144.dp
                                    )
                                    if (readyCount == 0) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(12.dp)
                                                .clip(CircleShape)
                                                .background(Color.Black.copy(alpha = 0.52f))
                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "SOON",
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 13.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = cat.title,
                                            fontFamily = FontFamily.Serif,
                                            fontSize = 19.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = c.ink
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.ChevronRight,
                                            contentDescription = null,
                                            tint = c.inkMuted,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Text(
                                        text = cat.subtitle,
                                        fontSize = 12.5.sp,
                                        lineHeight = 17.sp,
                                        color = c.inkSecondary
                                    )
                                    Text(
                                        text = if (readyCount > 0) "$readyCount/$totalTopics topics available"
                                        else "$totalTopics topics · coming soon",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.5.sp,
                                        color = if (readyCount > 0) COLOR_IN_WORDBOOK else c.inkMuted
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

/* ==================== LEVEL 2: CATEGORY -> TOPICS ==================== */

@Composable
private fun CategoryTopicsScreen(
    category: CourseCategory,
    loadingTopicId: String?,
    progressRefreshNonce: Int,
    onSelectTopic: (CourseTopicSummary) -> Unit,
    onBack: () -> Unit
) {
    val c = LocalWordbookColors.current
    val context = LocalContext.current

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
                    text = category.title,
                    fontFamily = FontFamily.Serif,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Medium,
                    color = c.ink
                )
                Text(
                    text = "${category.topics.size} topics",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = c.inkMuted
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                ) {
                    CourseCoverIllustration(illustrationKey = category.illustration, height = 140.dp)
                }
            }

            items(category.topics, key = { it.id }) { topic ->
                val completed = remember(topic.id, progressRefreshNonce) {
                    CourseRepository.getCompletedUnits(context, topic.id)
                }
                val totalUnits = ((topic.wordCount + 4) / 5).coerceAtLeast(1)
                val isOpening = loadingTopicId == topic.id

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(if (topic.ready) 1f else 0.55f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(c.bgElevated)
                        .border(1.dp, c.border, RoundedCornerShape(18.dp))
                        .clickable(enabled = !isOpening) { onSelectTopic(topic) }
                        .padding(horizontal = 16.dp, vertical = 15.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f).padding(end = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(COLOR_NEW_WORD.copy(alpha = 0.14f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = topic.level,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = COLOR_NEW_WORD
                                )
                            }
                            if (topic.visualMode) {
                                Row(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(COLOR_IN_WORDBOOK.copy(alpha = 0.14f))
                                        .padding(horizontal = 7.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Image,
                                        contentDescription = null,
                                        tint = COLOR_IN_WORDBOOK,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = "VISUAL",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = COLOR_IN_WORDBOOK
                                    )
                                }
                            }
                        }
                        Text(
                            text = topic.title,
                            fontFamily = FontFamily.Serif,
                            fontSize = 17.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = c.ink
                        )
                        Text(
                            text = if (topic.ready) {
                                "${topic.wordCount} words · ${completed.size}/$totalUnits lessons"
                            } else {
                                "Coming soon"
                            },
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = c.inkMuted
                        )
                    }

                    if (isOpening) {
                        CircularProgressIndicator(
                            color = c.accent,
                            strokeWidth = 2.2.dp,
                            modifier = Modifier.size(22.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = c.inkMuted,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

/* ==================== LEVEL 3: TOPIC -> 5-WORD LESSONS ==================== */

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CourseUnitsScreen(
    course: CourseDetail,
    savedWordKeys: Set<String>,
    completedUnits: Set<Int>,
    onStartUnit: (Int) -> Unit,
    onBack: () -> Unit
) {
    val c = LocalWordbookColors.current
    val units = remember(course) { course.words.chunked(5) }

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
                    text = course.title,
                    fontFamily = FontFamily.Serif,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = c.ink
                )
                Text(
                    text = "${course.words.size} words · ${course.level}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = c.inkMuted
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                ) {
                    CourseCoverIllustration(illustrationKey = course.illustration, height = 136.dp)
                }
            }

            items(units.indices.toList(), key = { it }) { unitIdx ->
                val words = units[unitIdx]
                val done = unitIdx in completedUnits

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(c.bgElevated)
                        .border(1.dp, if (done) COLOR_IN_WORDBOOK.copy(alpha = 0.5f) else c.border, RoundedCornerShape(20.dp))
                        .clickable { onStartUnit(unitIdx) }
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Lesson ${unitIdx + 1}",
                            fontFamily = FontFamily.Serif,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (done) COLOR_IN_WORDBOOK else c.ink
                        )
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (done) COLOR_IN_WORDBOOK.copy(alpha = 0.16f) else c.accent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.PlayArrow,
                                contentDescription = "Start",
                                tint = if (done) COLOR_IN_WORDBOOK else c.accentInk,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        words.forEach { cw ->
                            val inWb = cw.word.lowercase() in savedWordKeys
                            val chipColor = if (inWb) COLOR_IN_WORDBOOK else COLOR_NEW_WORD
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(chipColor.copy(alpha = 0.14f))
                                    .border(1.dp, chipColor.copy(alpha = 0.35f), CircleShape)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = cw.word,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = chipColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/* ==================== LEVEL 4: INTERACTIVE LESSON SESSION ==================== */

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CourseLessonSession(
    course: CourseDetail,
    unitIndex: Int,
    unitWords: List<CourseWord>,
    savedWordKeys: Set<String>,
    dictionaryEngine: DictionaryEngine,
    onSpeak: (String) -> Unit,
    onAddEntries: (List<WordEntry>, String) -> Unit,
    onCompleteUnit: () -> Unit,
    onBack: () -> Unit
) {
    val c = LocalWordbookColors.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val steps = remember(course.id, unitIndex) {
        buildLessonSteps(unitWords, course.words, savedWordKeys)
    }

    var stepIndex by remember(steps) { mutableIntStateOf(0) }
    var checked by remember(steps, stepIndex) { mutableStateOf(false) }
    var isCorrect by remember(steps, stepIndex) { mutableStateOf(false) }
    var pickedOption by remember(steps, stepIndex) { mutableStateOf<String?>(null) }
    var selectedCollocations by remember(steps, stepIndex) { mutableStateOf<Set<String>>(emptySet()) }
    var typedAnswer by remember(steps, stepIndex) { mutableStateOf("") }
    val orderedShades = remember(steps, stepIndex) { mutableStateListOf<String>() }

    var isAutoAdding by remember { mutableStateOf(false) }
    var autoAddedCount by remember { mutableIntStateOf(0) }
    var autoAddDone by remember { mutableStateOf(false) }

    val currentStep = steps.getOrNull(stepIndex)

    // Auto-add newly learned words to Wordbook when lesson finishes
    LaunchedEffect(currentStep == null) {
        if (currentStep == null && !autoAddDone) {
            autoAddDone = true
            val newWords = unitWords.filter { it.word.lowercase() !in savedWordKeys }
            if (newWords.isNotEmpty()) {
                isAutoAdding = true
                scope.launch {
                    val built = ArrayList<WordEntry>(newWords.size)
                    val baseTime = System.currentTimeMillis()
                    newWords.forEachIndexed { idx, cw ->
                        val online = OnlineWordLookup.fetch(cw.word).getOrNull()
                        val (forms, inflections) = withContext(Dispatchers.Default) {
                            val f = dictionaryEngine.extractWordForms(cw.word).first
                            f to dictionaryEngine.extractInflections(cw.word, f)
                        }
                        val meanings = online?.meanings?.takeIf { it.isNotEmpty() }
                            ?: listOf(cw.simpleDefinition).filter { it.isNotBlank() }
                        val example = online?.example?.takeIf { it.isNotBlank() }
                            ?: cw.clozeSentence.replace("___", cw.word).takeIf { it.isNotBlank() }.orEmpty()
                        built.add(
                            WordEntry(
                                id = "e_${baseTime}_${idx}_${(100..999).random()}",
                                type = EntryType.WORD,
                                tagIds = listOf("general"),
                                word = cw.word,
                                forms = forms,
                                inflections = inflections.takeIf { it.hasAny },
                                meaning = meanings.firstOrNull().orEmpty(),
                                meanings = meanings,
                                example = example,
                                synonyms = online?.synonyms.orEmpty(),
                                antonyms = online?.antonyms.orEmpty(),
                                updatedAt = baseTime + idx
                            )
                        )
                    }
                    autoAddedCount = built.size
                    onAddEntries(built, course.title)
                    isAutoAdding = false
                }
            }
        }
    }

    val targetProgress = if (steps.isEmpty()) 1f else stepIndex.toFloat() / steps.size.toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 360f),
        label = "lessonProg"
    )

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
                .padding(start = 12.dp, end = 18.dp, top = 10.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SmallIconButton(
                    icon = Icons.Rounded.ArrowBack,
                    contentDescription = "Back",
                    onClick = onBack
                )
                Column {
                    Text(
                        text = "${course.title} · Lesson ${unitIndex + 1}",
                        fontFamily = FontFamily.Serif,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Medium,
                        color = c.ink
                    )
                    Text(
                        text = "${stepIndex.coerceAtMost(steps.size)} / ${steps.size}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = c.inkMuted
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 4.dp)
                .height(6.dp)
                .clip(CircleShape)
                .background(c.bgSoft)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(Brush.horizontalGradient(listOf(COLOR_NEW_WORD, COLOR_IN_WORDBOOK)))
            )
        }

        if (currentStep == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(c.bgElevated)
                        .border(1.dp, c.border, RoundedCornerShape(24.dp))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(COLOR_IN_WORDBOOK.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = COLOR_IN_WORDBOOK,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Text(
                        text = "Lesson ${unitIndex + 1} Complete!",
                        fontFamily = FontFamily.Serif,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Medium,
                        color = c.ink
                    )
                    if (isAutoAdding) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(
                                color = COLOR_NEW_WORD,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Saving new words & fetching details...",
                                fontSize = 13.5.sp,
                                color = c.inkSecondary
                            )
                        }
                    } else {
                        Text(
                            text = if (autoAddedCount > 0) {
                                "$autoAddedCount new words were automatically added to your Wordbook!"
                            } else {
                                "All words from this lesson are already in your Wordbook."
                            },
                            fontSize = 14.sp,
                            color = c.inkSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    PrimaryPillButton(
                        text = "Continue",
                        onClick = onCompleteUnit,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else {
            val isTypingStep = currentStep is LessonStep.WordFormationType ||
                currentStep is LessonStep.ContextualClozeType ||
                currentStep is LessonStep.VisualToSpell
            val wordHighlightColor = if (currentStep.word.word.lowercase() in savedWordKeys) COLOR_IN_WORDBOOK else COLOR_NEW_WORD

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (currentStep) {
                    is LessonStep.Intro -> {
                        val badgeColor = if (currentStep.isInWordbook) COLOR_IN_WORDBOOK else COLOR_NEW_WORD
                        val hasArt = WordIllustrationRegistry.hasIllustration(currentStep.word.visualKey)

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(c.bgElevated)
                                .border(1.5.dp, badgeColor.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
                                .padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            if (hasArt) {
                                Box(
                                    modifier = Modifier
                                        .size(168.dp)
                                        .clip(RoundedCornerShape(22.dp))
                                        .background(c.bgSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    WordIllustrationCanvas(
                                        visualKey = currentStep.word.visualKey,
                                        size = 148.dp
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = currentStep.word.word,
                                        fontFamily = FontFamily.Serif,
                                        fontSize = 30.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = badgeColor
                                    )
                                    Text(
                                        text = currentStep.word.partOfSpeech,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 12.sp,
                                        color = c.inkMuted
                                    )
                                }
                                SmallIconButton(
                                    icon = Icons.Rounded.VolumeUp,
                                    contentDescription = "Pronounce",
                                    onClick = { onSpeak(currentStep.word.word) }
                                )
                            }

                            // Show definition ONLY for non-visualOnly words; NEVER show example sentence here!
                            if (!hasArt || (!currentStep.word.visualOnly && currentStep.word.simpleDefinition.isNotBlank())) {
                                HorizontalDivider(thickness = 1.dp, color = c.border)
                                Text(
                                    text = currentStep.word.simpleDefinition,
                                    fontSize = 16.sp,
                                    lineHeight = 23.sp,
                                    color = c.ink,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    is LessonStep.VisualToWord -> {
                        StepLabel("LOOK & CHOOSE THE WORD")
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .background(c.bgElevated)
                                .border(1.dp, c.border, RoundedCornerShape(22.dp))
                                .padding(vertical = 18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            WordIllustrationCanvas(
                                visualKey = currentStep.word.visualKey,
                                size = 152.dp
                            )
                        }
                        ChoiceOptionList(
                            options = currentStep.options,
                            correctAnswer = currentStep.word.word,
                            picked = pickedOption,
                            checked = checked,
                            onPick = { opt ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                pickedOption = opt
                                val ok = opt.equals(currentStep.word.word, ignoreCase = true)
                                isCorrect = ok
                                checked = true
                                if (ok) {
                                    SoundEffectsManager.playCorrect(context)
                                    LearnProgressStore.awardBonusXp(context, 10)
                                } else {
                                    SoundEffectsManager.playWrong(context)
                                }
                            }
                        )
                    }

                    is LessonStep.WordToVisual -> {
                        StepLabel("TAP THE MATCHING PICTURE")
                        PromptCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = currentStep.word.word,
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = wordHighlightColor
                                )
                                SmallIconButton(
                                    icon = Icons.Rounded.VolumeUp,
                                    contentDescription = "Pronounce",
                                    onClick = { onSpeak(currentStep.word.word) }
                                )
                            }
                        }

                        // 2x2 Visual Card Grid
                        val rows = currentStep.visualOptions.chunked(2)
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            rows.forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    rowItems.forEach { optWord ->
                                        val isPicked = pickedOption == optWord.word
                                        val isRight = optWord.word.equals(currentStep.word.word, ignoreCase = true)
                                        val bg by animateColorAsState(
                                            targetValue = when {
                                                !checked -> c.bgElevated
                                                isRight -> COLOR_IN_WORDBOOK.copy(alpha = 0.16f)
                                                isPicked -> Color(0xFFE05A47).copy(alpha = 0.16f)
                                                else -> c.bgSoft
                                            },
                                            animationSpec = tween(150),
                                            label = "visGridBg"
                                        )
                                        val brd by animateColorAsState(
                                            targetValue = when {
                                                !checked -> c.border
                                                isRight -> COLOR_IN_WORDBOOK
                                                isPicked -> Color(0xFFE05A47)
                                                else -> c.border
                                            },
                                            animationSpec = tween(150),
                                            label = "visGridBrd"
                                        )
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(142.dp)
                                                .clip(RoundedCornerShape(20.dp))
                                                .background(bg)
                                                .border(
                                                    if (checked && (isRight || isPicked)) 2.dp else 1.dp,
                                                    brd,
                                                    RoundedCornerShape(20.dp)
                                                )
                                                .clickable(enabled = !checked) {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    pickedOption = optWord.word
                                                    val ok = isRight
                                                    isCorrect = ok
                                                    checked = true
                                                    if (ok) {
                                                        SoundEffectsManager.playCorrect(context)
                                                        LearnProgressStore.awardBonusXp(context, 10)
                                                    } else {
                                                        SoundEffectsManager.playWrong(context)
                                                    }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            WordIllustrationCanvas(
                                                visualKey = optWord.visualKey,
                                                size = 112.dp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    is LessonStep.VisualToSpell -> {
                        StepLabel("LOOK & SPELL THE WORD")
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .background(c.bgElevated)
                                .border(1.dp, c.border, RoundedCornerShape(22.dp))
                                .padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            WordIllustrationCanvas(
                                visualKey = currentStep.word.visualKey,
                                size = 144.dp
                            )
                        }
                        TypedBox(typedAnswer = typedAnswer, checked = checked, isCorrect = isCorrect)
                    }

                    is LessonStep.ContextualClozeChoice -> {
                        StepLabel("CONTEXTUAL CLOZE")
                        val parts = currentStep.word.clozeSentence.split("___", limit = 2)
                        val blankText = if (checked) currentStep.word.word else "________"
                        PromptCard {
                            Text(
                                text = buildAnnotatedString {
                                    append(parts.getOrElse(0) { "" })
                                    withStyle(SpanStyle(color = wordHighlightColor, fontWeight = FontWeight.Bold)) {
                                        append(blankText)
                                    }
                                    append(parts.getOrElse(1) { "" })
                                },
                                fontFamily = FontFamily.Serif,
                                fontSize = 20.sp,
                                lineHeight = 29.sp,
                                color = c.ink
                            )
                        }
                        ChoiceOptionList(
                            options = currentStep.options,
                            correctAnswer = currentStep.word.word,
                            picked = pickedOption,
                            checked = checked,
                            onPick = { opt ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                pickedOption = opt
                                val ok = opt.equals(currentStep.word.word, ignoreCase = true)
                                isCorrect = ok
                                checked = true
                                if (ok) {
                                    SoundEffectsManager.playCorrect(context)
                                    LearnProgressStore.awardBonusXp(context, 10)
                                } else {
                                    SoundEffectsManager.playWrong(context)
                                }
                            }
                        )
                    }

                    is LessonStep.ReverseDefinition -> {
                        StepLabel("REVERSE DEFINITION")
                        PromptCard {
                            Text(
                                text = "Which word matches this meaning?",
                                fontSize = 12.sp,
                                color = c.inkMuted
                            )
                            Text(
                                text = currentStep.word.simpleDefinition,
                                fontFamily = FontFamily.Serif,
                                fontSize = 20.sp,
                                lineHeight = 28.sp,
                                color = c.ink
                            )
                        }
                        ChoiceOptionList(
                            options = currentStep.options,
                            correctAnswer = currentStep.word.word,
                            picked = pickedOption,
                            checked = checked,
                            onPick = { opt ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                pickedOption = opt
                                val ok = opt.equals(currentStep.word.word, ignoreCase = true)
                                isCorrect = ok
                                checked = true
                                if (ok) {
                                    SoundEffectsManager.playCorrect(context)
                                    LearnProgressStore.awardBonusXp(context, 10)
                                } else {
                                    SoundEffectsManager.playWrong(context)
                                }
                            }
                        )
                    }

                    is LessonStep.CollocationMatch -> {
                        StepLabel("COLLOCATION MATCHING")
                        PromptCard {
                            Text(
                                text = currentStep.word.collocations.prompt.ifBlank {
                                    "Select the natural partners for '${currentStep.word.word}'"
                                },
                                fontSize = 14.sp,
                                color = c.inkSecondary
                            )
                            Text(
                                text = currentStep.word.word,
                                fontFamily = FontFamily.Serif,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = wordHighlightColor
                            )
                            Text(
                                text = "Select ${currentStep.word.collocations.correct.size} natural partners",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = c.inkMuted
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            currentStep.options.forEach { partner ->
                                val isSelected = partner in selectedCollocations
                                val isRightPartner = currentStep.word.collocations.correct.any { it.equals(partner, ignoreCase = true) }
                                val bg = when {
                                    !checked && isSelected -> wordHighlightColor.copy(alpha = 0.18f)
                                    !checked -> c.bgElevated
                                    isRightPartner -> COLOR_IN_WORDBOOK.copy(alpha = 0.18f)
                                    isSelected -> Color(0xFFE05A47).copy(alpha = 0.18f)
                                    else -> c.bgSoft
                                }
                                val brd = when {
                                    !checked && isSelected -> wordHighlightColor
                                    !checked -> c.border
                                    isRightPartner -> COLOR_IN_WORDBOOK
                                    isSelected -> Color(0xFFE05A47)
                                    else -> c.border
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(bg)
                                        .border(1.5.dp, brd, RoundedCornerShape(14.dp))
                                        .clickable(enabled = !checked) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            selectedCollocations = if (isSelected) selectedCollocations - partner
                                            else selectedCollocations + partner
                                        }
                                        .padding(horizontal = 16.dp, vertical = 12.dp)
                                ) {
                                    Text(
                                        text = partner,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = c.ink
                                    )
                                }
                            }
                        }
                    }

                    is LessonStep.WordFormationType -> {
                        StepLabel("WORD FORMATION")
                        val wf = currentStep.word.wordFormation
                        val parts = wf.sentence.split("___", limit = 2)
                        PromptCard {
                            Text(
                                text = buildAnnotatedString {
                                    append(parts.getOrElse(0) { "" })
                                    withStyle(SpanStyle(color = wordHighlightColor, fontWeight = FontWeight.Bold)) {
                                        append(if (checked) wf.answer else "________")
                                    }
                                    append(parts.getOrElse(1) { "" })
                                },
                                fontFamily = FontFamily.Serif,
                                fontSize = 19.sp,
                                lineHeight = 28.sp,
                                color = c.ink
                            )
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(wordHighlightColor.copy(alpha = 0.14f))
                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "ROOT: ${wf.root}",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = wordHighlightColor
                                )
                            }
                        }
                        TypedBox(typedAnswer = typedAnswer, checked = checked, isCorrect = isCorrect)
                    }

                    is LessonStep.OddOneOut -> {
                        StepLabel("ODD ONE OUT")
                        PromptCard {
                            Text(
                                text = "Which word does NOT belong with the others?",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = c.ink
                            )
                        }
                        ChoiceOptionList(
                            options = currentStep.options,
                            correctAnswer = currentStep.word.oddOneOut.odd,
                            picked = pickedOption,
                            checked = checked,
                            onPick = { opt ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                pickedOption = opt
                                val ok = opt.equals(currentStep.word.oddOneOut.odd, ignoreCase = true)
                                isCorrect = ok
                                checked = true
                                if (ok) {
                                    SoundEffectsManager.playCorrect(context)
                                    LearnProgressStore.awardBonusXp(context, 10)
                                } else {
                                    SoundEffectsManager.playWrong(context)
                                }
                            }
                        )
                    }

                    is LessonStep.ShadesOrder -> {
                        StepLabel("SHADES OF MEANING (MILD → STRONG)")
                        PromptCard {
                            Text(
                                text = "Tap words in order from mildest to strongest:",
                                fontSize = 15.sp,
                                color = c.inkSecondary
                            )
                            Text(
                                text = if (orderedShades.isEmpty()) "Tap below to build the scale..."
                                else orderedShades.joinToString("  →  "),
                                fontFamily = FontFamily.Serif,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = wordHighlightColor
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            currentStep.shuffled.forEach { w ->
                                val alreadyPicked = w in orderedShades
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (alreadyPicked) c.bgSoft else c.bgElevated)
                                        .border(1.5.dp, if (alreadyPicked) wordHighlightColor else c.border, RoundedCornerShape(14.dp))
                                        .clickable(enabled = !checked) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            if (alreadyPicked) orderedShades.remove(w) else orderedShades.add(w)
                                        }
                                        .padding(horizontal = 16.dp, vertical = 12.dp)
                                ) {
                                    Text(
                                        text = w,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (alreadyPicked) c.inkMuted else c.ink
                                    )
                                }
                            }
                        }
                    }

                    is LessonStep.ContextualClozeType -> {
                        StepLabel("ACTIVE RECALL · TYPE THE WORD")
                        val parts = currentStep.word.clozeSentence.split("___", limit = 2)
                        val firstHint = "${currentStep.word.word.firstOrNull()?.uppercaseChar() ?: ""}..."
                        PromptCard {
                            Text(
                                text = buildAnnotatedString {
                                    append(parts.getOrElse(0) { "" })
                                    withStyle(SpanStyle(color = wordHighlightColor, fontWeight = FontWeight.Bold)) {
                                        append(if (checked) currentStep.word.word else firstHint)
                                    }
                                    append(parts.getOrElse(1) { "" })
                                },
                                fontFamily = FontFamily.Serif,
                                fontSize = 19.sp,
                                lineHeight = 28.sp,
                                color = c.ink
                            )
                        }
                        TypedBox(typedAnswer = typedAnswer, checked = checked, isCorrect = isCorrect)
                    }
                }
            }

            // Bottom Action Area
            when {
                currentStep is LessonStep.Intro -> {
                    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp)) {
                        PrimaryPillButton(
                            text = "Got it",
                            onClick = { stepIndex++ },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                checked -> {
                    val detailText = when (currentStep) {
                        is LessonStep.OddOneOut -> currentStep.word.oddOneOut.reason
                        is LessonStep.ShadesOrder -> "Order: ${currentStep.word.shades.joinToString(" → ")}"
                        is LessonStep.WordFormationType -> "Answer: ${currentStep.word.wordFormation.answer}"
                        is LessonStep.CollocationMatch -> "Partners: ${currentStep.word.collocations.correct.joinToString(", ")}"
                        else -> "Word: ${currentStep.word.word}"
                    }
                    AnswerFeedbackActionPanel(
                        isCorrect = isCorrect,
                        headline = if (isCorrect) "Correct! +10 XP" else "Not quite",
                        detail = detailText,
                        buttonText = if (stepIndex == steps.lastIndex) "Finish Lesson" else "Continue",
                        onButtonClick = { stepIndex++ }
                    )
                }
                currentStep is LessonStep.CollocationMatch -> {
                    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp)) {
                        PrimaryPillButton(
                            text = "Check Partners",
                            onClick = {
                                if (selectedCollocations.isNotEmpty()) {
                                    val expectedSet = currentStep.word.collocations.correct.map { it.lowercase() }.toSet()
                                    val pickedSet = selectedCollocations.map { it.lowercase() }.toSet()
                                    val ok = pickedSet == expectedSet
                                    isCorrect = ok
                                    checked = true
                                    if (ok) {
                                        SoundEffectsManager.playCorrect(context)
                                        LearnProgressStore.awardBonusXp(context, 10)
                                    } else {
                                        SoundEffectsManager.playWrong(context)
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                currentStep is LessonStep.ShadesOrder -> {
                    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp)) {
                        PrimaryPillButton(
                            text = "Check Order",
                            onClick = {
                                if (orderedShades.size == currentStep.word.shades.size) {
                                    val ok = orderedShades.toList() == currentStep.word.shades
                                    isCorrect = ok
                                    checked = true
                                    if (ok) {
                                        SoundEffectsManager.playCorrect(context)
                                        LearnProgressStore.awardBonusXp(context, 10)
                                    } else {
                                        SoundEffectsManager.playWrong(context)
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                isTypingStep -> {
                    val expectedStr = when (currentStep) {
                        is LessonStep.WordFormationType -> currentStep.word.wordFormation.answer.trim()
                        is LessonStep.ContextualClozeType -> currentStep.word.word.trim()
                        is LessonStep.VisualToSpell -> currentStep.word.word.trim()
                        else -> ""
                    }
                    ThemeQwertyKeyboard(
                        highlightedChars = expectedStr.lowercase().toSet(),
                        onChar = { ch -> if (typedAnswer.length < 32) typedAnswer += ch },
                        onBackspace = { if (typedAnswer.isNotEmpty()) typedAnswer = typedAnswer.dropLast(1) },
                        onSpace = { if (typedAnswer.isNotEmpty() && !typedAnswer.endsWith(' ')) typedAnswer += ' ' },
                        submitEnabled = typedAnswer.trim().isNotEmpty(),
                        onSubmit = {
                            val normTyped = typedAnswer.trim().lowercase().replace(Regex("[\\s-]+"), "")
                            val normExp = expectedStr.lowercase().replace(Regex("[\\s-]+"), "")
                            val ok = typedAnswer.trim().equals(expectedStr, ignoreCase = true) || normTyped == normExp
                            isCorrect = ok
                            checked = true
                            if (ok) {
                                SoundEffectsManager.playCorrect(context)
                                LearnProgressStore.awardBonusXp(context, 10)
                            } else {
                                SoundEffectsManager.playWrong(context)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun StepLabel(text: String) {
    val c = LocalWordbookColors.current
    Text(
        text = text,
        fontFamily = FontFamily.Monospace,
        fontSize = 11.sp,
        letterSpacing = 0.6.sp,
        color = c.inkMuted
    )
}

@Composable
private fun PromptCard(content: @Composable () -> Unit) {
    val c = LocalWordbookColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(c.bgElevated)
            .border(1.dp, c.border, RoundedCornerShape(20.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        content()
    }
}

@Composable
private fun TypedBox(typedAnswer: String, checked: Boolean, isCorrect: Boolean) {
    val c = LocalWordbookColors.current
    val borderCol by animateColorAsState(
        targetValue = when {
            !checked -> c.borderStrong
            isCorrect -> COLOR_IN_WORDBOOK
            else -> Color(0xFFE05A47)
        },
        label = "lessonTypedBorder"
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(c.bgElevated)
            .border(2.dp, borderCol, RoundedCornerShape(18.dp))
            .padding(horizontal = 20.dp, vertical = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = typedAnswer.ifEmpty { "Type with keyboard below..." },
            fontFamily = FontFamily.Serif,
            fontSize = 23.sp,
            fontWeight = FontWeight.Medium,
            color = if (typedAnswer.isEmpty()) c.inkMuted else c.ink,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ChoiceOptionList(
    options: List<String>,
    correctAnswer: String,
    picked: String?,
    checked: Boolean,
    onPick: (String) -> Unit
) {
    val c = LocalWordbookColors.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        options.forEach { opt ->
            val isPicked = picked == opt
            val isRight = opt.equals(correctAnswer, ignoreCase = true)
            val bg by animateColorAsState(
                targetValue = when {
                    !checked -> c.bgElevated
                    isRight -> COLOR_IN_WORDBOOK.copy(alpha = 0.16f)
                    isPicked -> Color(0xFFE05A47).copy(alpha = 0.16f)
                    else -> c.bgSoft
                },
                animationSpec = tween(150),
                label = "cOptBg"
            )
            val brd by animateColorAsState(
                targetValue = when {
                    !checked -> c.border
                    isRight -> COLOR_IN_WORDBOOK
                    isPicked -> Color(0xFFE05A47)
                    else -> c.border
                },
                animationSpec = tween(150),
                label = "cOptBrd"
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(bg)
                    .border(if (checked && (isRight || isPicked)) 2.dp else 1.dp, brd, RoundedCornerShape(16.dp))
                    .clickable(enabled = !checked) { onPick(opt) }
                    .padding(horizontal = 18.dp, vertical = 15.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = opt,
                    fontFamily = FontFamily.Serif,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Medium,
                    color = c.ink
                )
            }
        }
    }
}
