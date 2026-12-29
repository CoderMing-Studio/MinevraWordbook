package com.minevra.wordbook.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class CourseSection(
    val id: String,
    val title: String,
    val categories: List<CourseCategory>
)

data class CourseCategory(
    val id: String,
    val title: String,
    val subtitle: String,
    val illustration: String,
    val accentHex: String,
    val topics: List<CourseTopicSummary>
)

data class CourseTopicSummary(
    val id: String,
    val title: String,
    val level: String,
    val wordCount: Int,
    val visualMode: Boolean,
    val ready: Boolean,
    val file: String
)

data class CollocationSpec(
    val prompt: String = "",
    val correct: List<String> = emptyList(),
    val wrong: List<String> = emptyList()
)

data class WordFormationSpec(
    val root: String = "",
    val sentence: String = "",
    val answer: String = ""
)

data class OddOneOutSpec(
    val words: List<String> = emptyList(),
    val odd: String = "",
    val reason: String = ""
)

data class CourseWord(
    val word: String,
    val partOfSpeech: String,
    val simpleDefinition: String,
    val visualKey: String = "",
    val visualOnly: Boolean = false,
    val clozeSentence: String = "",
    val clozeDistractors: List<String> = emptyList(),
    val collocations: CollocationSpec = CollocationSpec(),
    val wordFormation: WordFormationSpec = WordFormationSpec(),
    val oddOneOut: OddOneOutSpec = OddOneOutSpec(),
    val shades: List<String> = emptyList()
)

data class CourseDetail(
    val id: String,
    val title: String,
    val subtitle: String,
    val level: String,
    val illustration: String,
    val visualMode: Boolean = false,
    val words: List<CourseWord>
)

object CourseRepository {
    private const val BASE_RAW_URL =
        "https://raw.githubusercontent.com/CoderMing-Studio/minevra-wordbook-vocabularyLists/main/"
    private const val PREF_NAME = "minevra_courses_cache_v2"
    private const val KEY_CATALOG_CACHE = "courses_catalog_json_v2"
    private const val KEY_COMPLETED_UNITS = "completed_units_v2"

    suspend fun fetchCatalog(context: Context): Result<List<CourseSection>> = withContext(Dispatchers.IO) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val raw = runCatching { downloadText("${BASE_RAW_URL}courses/catalog.json") }.getOrNull()
        val jsonText = if (!raw.isNullOrBlank()) {
            prefs.edit().putString(KEY_CATALOG_CACHE, raw).apply()
            raw
        } else {
            prefs.getString(KEY_CATALOG_CACHE, null)
        }
        if (jsonText.isNullOrBlank()) {
            return@withContext Result.failure(IllegalStateException("Could not load courses. Check your internet connection."))
        }
        runCatching { parseCatalog(jsonText) }
    }

    suspend fun fetchTopicDetail(
        context: Context,
        topic: CourseTopicSummary,
        categoryIllustration: String
    ): Result<CourseDetail> = withContext(Dispatchers.IO) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val cacheKey = "topic_detail_${topic.id}"
        val raw = runCatching { downloadText("${BASE_RAW_URL}${topic.file}") }.getOrNull()
        val jsonText = if (!raw.isNullOrBlank()) {
            prefs.edit().putString(cacheKey, raw).apply()
            raw
        } else {
            prefs.getString(cacheKey, null)
        }
        if (jsonText.isNullOrBlank()) {
            return@withContext Result.failure(IllegalStateException("Could not load ${topic.title}."))
        }
        runCatching { parseTopicDetail(jsonText, topic, categoryIllustration) }
    }

    fun getCompletedUnits(context: Context, topicId: String): Set<Int> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val set = prefs.getStringSet("${KEY_COMPLETED_UNITS}_$topicId", emptySet()) ?: emptySet()
        return set.mapNotNull { it.toIntOrNull() }.toSet()
    }

    fun markUnitCompleted(context: Context, topicId: String, unitIndex: Int) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val prev = getCompletedUnits(context, topicId)
        val next = (prev + unitIndex).map { it.toString() }.toSet()
        prefs.edit().putStringSet("${KEY_COMPLETED_UNITS}_$topicId", next).apply()
    }

    private fun downloadText(urlString: String): String {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            connectTimeout = 9000
            readTimeout = 9000
            requestMethod = "GET"
            setRequestProperty("Accept", "application/json")
        }
        return try {
            if (conn.responseCode !in 200..299) {
                throw IllegalStateException("HTTP ${conn.responseCode}")
            }
            conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun parseCatalog(text: String): List<CourseSection> {
        val root = JSONObject(text)
        val secArr = root.optJSONArray("sections") ?: JSONArray()
        return buildList {
            for (i in 0 until secArr.length()) {
                val sObj = secArr.optJSONObject(i) ?: continue
                val catArr = sObj.optJSONArray("categories") ?: JSONArray()
                val cats = buildList {
                    for (j in 0 until catArr.length()) {
                        val cObj = catArr.optJSONObject(j) ?: continue
                        val topArr = cObj.optJSONArray("topics") ?: JSONArray()
                        val topics = buildList {
                            for (k in 0 until topArr.length()) {
                                val tObj = topArr.optJSONObject(k) ?: continue
                                add(
                                    CourseTopicSummary(
                                        id = tObj.optString("id"),
                                        title = tObj.optString("title"),
                                        level = tObj.optString("level", "A1–B1"),
                                        wordCount = tObj.optInt("wordCount", 0),
                                        visualMode = tObj.optBoolean("visualMode", false),
                                        ready = tObj.optBoolean("ready", false),
                                        file = tObj.optString("file")
                                    )
                                )
                            }
                        }
                        add(
                            CourseCategory(
                                id = cObj.optString("id"),
                                title = cObj.optString("title"),
                                subtitle = cObj.optString("subtitle"),
                                illustration = cObj.optString("illustration", "sunrise_city"),
                                accentHex = cObj.optString("accentHex", "#6C63FF"),
                                topics = topics
                            )
                        )
                    }
                }
                add(
                    CourseSection(
                        id = sObj.optString("id"),
                        title = sObj.optString("title"),
                        categories = cats
                    )
                )
            }
        }
    }

    private fun parseTopicDetail(
        text: String,
        topic: CourseTopicSummary,
        categoryIllustration: String
    ): CourseDetail {
        val root = JSONObject(text)
        val defaultVisual = root.optBoolean("visualMode", topic.visualMode)
        val arr = root.optJSONArray("words") ?: JSONArray()
        val words = buildList {
            for (i in 0 until arr.length()) {
                val w = arr.optJSONObject(i) ?: continue
                val wordStr = w.optString("word").trim()
                val colObj = w.optJSONObject("collocations")
                val wfObj = w.optJSONObject("wordFormation")
                val oddObj = w.optJSONObject("oddOneOut")
                val explicitVisualKey = w.optString("visualKey", "").trim()
                val visualKey = explicitVisualKey.ifBlank { if (defaultVisual) wordStr else "" }
                add(
                    CourseWord(
                        word = wordStr,
                        partOfSpeech = w.optString("partOfSpeech", "word"),
                        simpleDefinition = w.optString("simpleDefinition"),
                        visualKey = visualKey,
                        visualOnly = w.optBoolean("visualOnly", defaultVisual),
                        clozeSentence = w.optString("clozeSentence"),
                        clozeDistractors = jsonStringList(w.optJSONArray("clozeDistractors")),
                        collocations = if (colObj != null) CollocationSpec(
                            prompt = colObj.optString("prompt"),
                            correct = jsonStringList(colObj.optJSONArray("correct")),
                            wrong = jsonStringList(colObj.optJSONArray("wrong"))
                        ) else CollocationSpec(),
                        wordFormation = if (wfObj != null) WordFormationSpec(
                            root = wfObj.optString("root"),
                            sentence = wfObj.optString("sentence"),
                            answer = wfObj.optString("answer")
                        ) else WordFormationSpec(),
                        oddOneOut = if (oddObj != null) OddOneOutSpec(
                            words = jsonStringList(oddObj.optJSONArray("words")),
                            odd = oddObj.optString("odd"),
                            reason = oddObj.optString("reason")
                        ) else OddOneOutSpec(),
                        shades = jsonStringList(w.optJSONArray("shades"))
                    )
                )
            }
        }
        return CourseDetail(
            id = root.optString("id", topic.id),
            title = root.optString("title", topic.title),
            subtitle = root.optString("subtitle"),
            level = root.optString("level", topic.level),
            illustration = root.optString("illustration", categoryIllustration).ifBlank { categoryIllustration },
            visualMode = defaultVisual,
            words = words
        )
    }

    private fun jsonStringList(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val s = arr.optString(i).trim()
                if (s.isNotEmpty()) add(s)
            }
        }
    }
}
