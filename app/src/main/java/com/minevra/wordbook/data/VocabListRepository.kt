package com.minevra.wordbook.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class RemoteVocabList(
    val fileName: String,
    val title: String,
    val downloadUrl: String
)

object VocabListRepository {

    private const val API_URL =
        "https://api.github.com/repos/CoderMing-Studio/minevra-wordbook-vocabularyLists/contents/Lists"
    private const val CACHE_INDEX_FILE = "vocab_lists_index_v1.json"

    fun formatListTitle(fileName: String): String {
        val base = fileName.removeSuffix(".txt").removeSuffix(".TXT")
        return base
            .replace('_', ' ')
            .replace('-', ' ')
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotEmpty() }
            .joinToString(" ") { part ->
                part.replaceFirstChar { ch -> ch.uppercase() }
            }
            .ifBlank { fileName }
    }

    suspend fun fetchLists(context: Context, forceRefresh: Boolean = false): Result<List<RemoteVocabList>> =
        withContext(Dispatchers.IO) {
            val cacheFile = File(context.filesDir, CACHE_INDEX_FILE)
            if (!forceRefresh && cacheFile.exists()) {
                val cached = parseIndexJson(cacheFile.readText(Charsets.UTF_8))
                if (cached.isNotEmpty()) {
                    return@withContext Result.success(cached)
                }
            }

            var conn: HttpURLConnection? = null
            try {
                val url = URL(API_URL)
                conn = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 12_000
                    readTimeout = 15_000
                    requestMethod = "GET"
                    setRequestProperty("User-Agent", "MinevraWordbook/1.1")
                    setRequestProperty("Accept", "application/vnd.github.v3+json")
                }
                val code = conn.responseCode
                if (code !in 200..299) {
                    if (cacheFile.exists()) {
                        val cached = parseIndexJson(cacheFile.readText(Charsets.UTF_8))
                        if (cached.isNotEmpty()) return@withContext Result.success(cached)
                    }
                    return@withContext Result.failure(Exception("GitHub returned HTTP $code"))
                }
                val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                val parsed = parseIndexJson(body)
                try {
                    cacheFile.writeText(body, Charsets.UTF_8)
                } catch (_: Exception) {
                }
                Result.success(parsed)
            } catch (e: Exception) {
                if (cacheFile.exists()) {
                    val cached = parseIndexJson(cacheFile.readText(Charsets.UTF_8))
                    if (cached.isNotEmpty()) return@withContext Result.success(cached)
                }
                Result.failure(Exception("Could not load lists from GitHub"))
            } finally {
                conn?.disconnect()
            }
        }

    suspend fun fetchWords(
        context: Context,
        list: RemoteVocabList,
        forceRefresh: Boolean = false
    ): Result<List<String>> = withContext(Dispatchers.IO) {
        val safeName = list.fileName.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val cacheFile = File(context.filesDir, "vocab_list_$safeName")

        if (!forceRefresh && cacheFile.exists()) {
            val cached = parseWords(cacheFile.readText(Charsets.UTF_8))
            if (cached.isNotEmpty()) return@withContext Result.success(cached)
        }

        var conn: HttpURLConnection? = null
        try {
            val url = URL(list.downloadUrl)
            conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 12_000
                readTimeout = 15_000
                requestMethod = "GET"
                setRequestProperty("User-Agent", "MinevraWordbook/1.1")
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                if (cacheFile.exists()) {
                    val cached = parseWords(cacheFile.readText(Charsets.UTF_8))
                    if (cached.isNotEmpty()) return@withContext Result.success(cached)
                }
                return@withContext Result.failure(Exception("Could not download ${list.fileName} ($code)"))
            }
            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val words = parseWords(body)
            try {
                cacheFile.writeText(body, Charsets.UTF_8)
            } catch (_: Exception) {
            }
            Result.success(words)
        } catch (_: Exception) {
            if (cacheFile.exists()) {
                val cached = parseWords(cacheFile.readText(Charsets.UTF_8))
                if (cached.isNotEmpty()) return@withContext Result.success(cached)
            }
            Result.failure(Exception("Could not download ${list.fileName}"))
        } finally {
            conn?.disconnect()
        }
    }

    private fun parseIndexJson(raw: String): List<RemoteVocabList> {
        return try {
            val arr = JSONArray(raw)
            val result = ArrayList<RemoteVocabList>()
            for (i in 0 until arr.length()) {
                val obj: JSONObject = arr.optJSONObject(i) ?: continue
                val type = obj.optString("type", "")
                val name = obj.optString("name", "")
                val dl = obj.optString("download_url", "")
                if (type == "file" && name.endsWith(".txt", ignoreCase = true) && dl.isNotBlank()) {
                    result.add(
                        RemoteVocabList(
                            fileName = name,
                            title = formatListTitle(name),
                            downloadUrl = dl
                        )
                    )
                }
            }
            result.sortedBy { it.title.lowercase() }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseWords(raw: String): List<String> {
        val out = LinkedHashSet<String>()
        raw.replace("\r\n", "\n").replace('\r', '\n').split('\n').forEach { line ->
            val trimmed = line.trim()
            if (trimmed.isNotEmpty() && !trimmed.startsWith("#")) {
                out.add(trimmed)
            }
        }
        return out.toList()
    }
}
