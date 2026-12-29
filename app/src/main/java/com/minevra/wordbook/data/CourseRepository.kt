package com.minevra.wordbook.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class CourseSummary(
    val id: String,
    val title: String,
    val subtitle: String,
    val level: String,
    val illustration: String,
    val accentHex: String,
    val wordCount: Int,
    val file: String
)

data class CollocationSpec(
    val prompt: String,
    val correct: List<String>,
    val wrong: List<String>
)

data class WordFormationSpec(
    val root: String,
    val sentence: String,
    val answer: String
)

data class OddOneOutSpec(
    val words: List<String>,
    val odd: String,
    val reason: String
)

data class CourseWord(
    val word: String,
    val partOfSpeech: String,
    val simpleDefinition: String,
    val clozeSentence: String,
    val clozeDistractors: List<String>,
    val collocations: CollocationSpec,
    val wordFormation: WordFormationSpec,
    val oddOneOut: OddOneOutSpec,
    val shades: List<String> = emptyList()
)

data class CourseDetail(
    val id: String,
    val title: String,
    val subtitle: String,
    val level: String,
    val illustration: String,
    val accentHex: String,
    val words: List<CourseWord>
)

object CourseRepository {
    private const val BASE_RAW_URL =
        "https://raw.githubusercontent.com/CoderMing-Studio/minevra-wordbook-vocabularyLists/main/"
    private const val PREF_NAME = "minevra_courses_cache_v1"
    private const val KEY_INDEX_CACHE = "courses_index_json"
    private const val KEY_COMPLETED_UNITS = "completed_units_v1"

    suspend fun fetchCourseIndex(context: Context): Result<List<CourseSummary>> = withContext(Dispatchers.IO) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val raw = runCatching { downloadText("${BASE_RAW_URL}courses/index.json") }.getOrNull()
        val jsonText = if (!raw.isNullOrBlank()) {
            prefs.edit().putString(KEY_INDEX_CACHE, raw).apply()
            raw
        } else {
            prefs.getString(KEY_INDEX_CACHE, null)
        }
        if (jsonText.isNullOrBlank()) {
            return@withContext Result.failure(IllegalStateException("Could not load courses. Check your internet connection."))
        }
        runCatching { parseIndex(jsonText) }
    }

    suspend fun fetchCourseDetail(context: Context, summary: CourseSummary): Result<CourseDetail> =
        withContext(Dispatchers.IO) {
            val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val cacheKey = "course_detail_${summary.id}"
            val raw = runCatching { downloadText("${BASE_RAW_URL}${summary.file}") }.getOrNull()
            val jsonText = if (!raw.isNullOrBlank()) {
                prefs.edit().putString(cacheKey, raw).apply()
                raw
            } else {
                prefs.getString(cacheKey, null)
            }
            if (jsonText.isNullOrBlank()) {
                return@withContext Result.failure(IllegalStateException("Could not load ${summary.title}."))
            }
            runCatching { parseDetail(jsonText) }
        }

    fun getCompletedUnits(context: Context, courseId: String): Set<Int> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val set = prefs.getStringSet("${KEY_COMPLETED_UNITS}_$courseId", emptySet()) ?: emptySet()
        return set.mapNotNull { it.toIntOrNull() }.toSet()
    }

    fun markUnitCompleted(context: Context, courseId: String, unitIndex: Int) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val prev = getCompletedUnits(context, courseId)
        val next = (prev + unitIndex).map { it.toString() }.toSet()
        prefs.edit().putStringSet("${KEY_COMPLETED_UNITS}_$courseId", next).apply()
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

    private fun parseIndex(text: String): List<CourseSummary> {
        val root = JSONObject(text)
        val arr = root.optJSONArray("courses") ?: JSONArray()
        return buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                add(
                    CourseSummary(
                        id = o.optString("id"),
                        title = o.optString("title"),
                        subtitle = o.optString("subtitle"),
                        level = o.optString("level", "B1–B2"),
                        illustration = o.optString("illustration", "sunrise_city"),
                        accentHex = o.optString("accentHex", "#6C63FF"),
                        wordCount = o.optInt("wordCount", 10),
                        file = o.optString("file")
                    )
                )
            }
        }
    }

    private fun parseDetail(text: String): CourseDetail {
        val root = JSONObject(text)
        val arr = root.optJSONArray("words") ?: JSONArray()
        val words = buildList {
            for (i in 0 until arr.length()) {
                val w = arr.optJSONObject(i) ?: continue
                val colObj = w.optJSONObject("collocations") ?: JSONObject()
                val wfObj = w.optJSONObject("wordFormation") ?: JSONObject()
                val oddObj = w.optJSONObject("oddOneOut") ?: JSONObject()
                add(
                    CourseWord(
                        word = w.optString("word").trim(),
                        partOfSpeech = w.optString("partOfSpeech", "word"),
                        simpleDefinition = w.optString("simpleDefinition"),
                        clozeSentence = w.optString("clozeSentence"),
                        clozeDistractors = jsonStringList(w.optJSONArray("clozeDistractors")),
                        collocations = CollocationSpec(
                            prompt = colObj.optString("prompt"),
                            correct = jsonStringList(colObj.optJSONArray("correct")),
                            wrong = jsonStringList(colObj.optJSONArray("wrong"))
                        ),
                        wordFormation = WordFormationSpec(
                            root = wfObj.optString("root"),
                            sentence = wfObj.optString("sentence"),
                            answer = wfObj.optString("answer")
                        ),
                        oddOneOut = OddOneOutSpec(
                            words = jsonStringList(oddObj.optJSONArray("words")),
                            odd = oddObj.optString("odd"),
                            reason = oddObj.optString("reason")
                        ),
                        shades = jsonStringList(w.optJSONArray("shades"))
                    )
                )
            }
        }
        return CourseDetail(
            id = root.optString("id"),
            title = root.optString("title"),
            subtitle = root.optString("subtitle"),
            level = root.optString("level", "B1–B2"),
            illustration = root.optString("illustration", "sunrise_city"),
            accentHex = root.optString("accentHex", "#6C63FF"),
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
