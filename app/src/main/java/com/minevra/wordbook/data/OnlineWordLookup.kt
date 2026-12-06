package com.minevra.wordbook.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class OnlineWordResult(
    val meanings: List<String>,
    val example: String,
    val synonyms: List<String>,
    val antonyms: List<String>
)

object OnlineWordLookup {

    suspend fun fetch(rawWord: String): Result<OnlineWordResult> = withContext(Dispatchers.IO) {
        val clean = rawWord.trim().lowercase()
        if (clean.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Enter a word first"))
        }

        var conn: HttpURLConnection? = null
        try {
            val encoded = URLEncoder.encode(clean, "UTF-8").replace("+", "%20")
            val url = URL("https://api.dictionaryapi.dev/api/v2/entries/en/$encoded")
            conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 12_000
                requestMethod = "GET"
                setRequestProperty("User-Agent", "MinevraWordbook/1.1")
                setRequestProperty("Accept", "application/json")
            }

            val code = conn.responseCode
            if (code == 404) {
                return@withContext Result.failure(Exception("No online entry found for \"$clean\""))
            }
            if (code !in 200..299) {
                return@withContext Result.failure(Exception("Dictionary server error ($code)"))
            }

            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val root = JSONArray(body)

            val meanings = LinkedHashSet<String>()
            val examples = LinkedHashSet<String>()
            val synonyms = LinkedHashSet<String>()
            val antonyms = LinkedHashSet<String>()

            for (i in 0 until root.length()) {
                val entryObj = root.optJSONObject(i) ?: continue
                val meaningsArr = entryObj.optJSONArray("meanings") ?: continue
                for (j in 0 until meaningsArr.length()) {
                    val mObj = meaningsArr.optJSONObject(j) ?: continue
                    val pos = mObj.optString("partOfSpeech", "").trim()

                    collectStringArray(mObj.optJSONArray("synonyms"), synonyms, clean, 10)
                    collectStringArray(mObj.optJSONArray("antonyms"), antonyms, clean, 8)

                    val defsArr = mObj.optJSONArray("definitions") ?: continue
                    for (k in 0 until defsArr.length()) {
                        val dObj = defsArr.optJSONObject(k) ?: continue
                        val defText = dObj.optString("definition", "").trim()
                        if (defText.isNotEmpty() && meanings.size < 4) {
                            val formatted = if (pos.isNotEmpty()) "($pos) $defText" else defText
                            meanings.add(formatted)
                        }
                        val exText = dObj.optString("example", "").trim()
                        if (exText.isNotEmpty() && examples.size < 2) {
                            examples.add(exText)
                        }
                        collectStringArray(dObj.optJSONArray("synonyms"), synonyms, clean, 10)
                        collectStringArray(dObj.optJSONArray("antonyms"), antonyms, clean, 8)
                    }
                }
            }

            if (meanings.isEmpty() && examples.isEmpty() && synonyms.isEmpty() && antonyms.isEmpty()) {
                return@withContext Result.failure(Exception("No useful data returned for \"$clean\""))
            }

            Result.success(
                OnlineWordResult(
                    meanings = meanings.toList(),
                    example = examples.joinToString("\n"),
                    synonyms = synonyms.take(8),
                    antonyms = antonyms.take(6)
                )
            )
        } catch (e: Exception) {
            Result.failure(Exception("Could not reach online dictionary"))
        } finally {
            conn?.disconnect()
        }
    }

    private fun collectStringArray(
        arr: JSONArray?,
        target: LinkedHashSet<String>,
        excludeWord: String,
        limit: Int
    ) {
        if (arr == null || target.size >= limit) return
        for (i in 0 until arr.length()) {
            if (target.size >= limit) break
            val item = arr.optString(i, "").trim().lowercase()
            if (item.isNotEmpty() && item != excludeWord) {
                target.add(item)
            }
        }
    }
}
