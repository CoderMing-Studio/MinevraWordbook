package com.minevra.wordbook.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class ImportHistoryItem(
    val id: String,
    val fileName: String,
    val fileType: String,
    val timestamp: Long,
    val addedWords: List<String>,
    val updatedWords: List<String>
)

data class ExampleConflict(
    val existingEntry: WordEntry,
    val incomingExample: String
)

data class ImportPreviewData(
    val fileName: String,
    val fileType: String,
    val updatedTags: List<TagItem>,
    val newEntries: List<WordEntry>,
    val exampleConflicts: List<ExampleConflict>,
    val identicalDuplicates: Int
)

object ImportManager {

    private const val PREF_NAME = "minevra_wordbook_prefs"
    private const val KEY_IMPORT_HISTORY = "import_history_v1"
    private const val MAX_HISTORY = 15

    fun loadHistory(context: Context): List<ImportHistoryItem> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_IMPORT_HISTORY, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = ArrayList<ImportHistoryItem>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    ImportHistoryItem(
                        id = obj.optString("id", "imp_$i"),
                        fileName = obj.optString("fileName", "Imported file"),
                        fileType = obj.optString("fileType", "MD"),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                        addedWords = jsonToStringList(obj.optJSONArray("addedWords")),
                        updatedWords = jsonToStringList(obj.optJSONArray("updatedWords"))
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun recordHistory(
        context: Context,
        fileName: String,
        fileType: String,
        addedWords: List<String>,
        updatedWords: List<String>
    ): List<ImportHistoryItem> {
        val current = loadHistory(context)
        val item = ImportHistoryItem(
            id = "imp_${System.currentTimeMillis()}",
            fileName = fileName,
            fileType = fileType,
            timestamp = System.currentTimeMillis(),
            addedWords = addedWords,
            updatedWords = updatedWords
        )
        val updated = (listOf(item) + current).take(MAX_HISTORY)
        saveHistory(context, updated)
        return updated
    }

    private fun saveHistory(context: Context, items: List<ImportHistoryItem>) {
        val arr = JSONArray()
        for (item in items) {
            arr.put(JSONObject().apply {
                put("id", item.id)
                put("fileName", item.fileName)
                put("fileType", item.fileType)
                put("timestamp", item.timestamp)
                put("addedWords", JSONArray(item.addedWords))
                put("updatedWords", JSONArray(item.updatedWords))
            })
        }
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_IMPORT_HISTORY, arr.toString())
            .apply()
    }

    fun prepareMarkdownPreview(
        fileName: String,
        rawMarkdown: String,
        existingTags: List<TagItem>,
        existingEntries: List<WordEntry>,
        dictionaryEngine: DictionaryEngine
    ): ImportPreviewData {
        // Parse against empty existing entries so we can inspect all incoming items including conflicts
        val parsed = MarkdownCodec.importMarkdown(
            rawMarkdown = rawMarkdown,
            existingTags = existingTags,
            existingEntries = emptyList(),
            dictionaryEngine = dictionaryEngine
        )
        return classifyIncoming(
            fileName = fileName,
            fileType = "MD",
            updatedTags = parsed.updatedTags,
            incomingEntries = parsed.importedEntries,
            existingEntries = existingEntries
        )
    }

    fun prepareJsonPreview(
        fileName: String,
        rawJson: String,
        existingTags: List<TagItem>,
        existingEntries: List<WordEntry>,
        storage: WordbookStorage
    ): ImportPreviewData? {
        val parsed = storage.importBackupJson(rawJson) ?: return null
        val mergedTags = mergeTags(existingTags, parsed.first)
        return classifyIncoming(
            fileName = fileName,
            fileType = "JSON",
            updatedTags = mergedTags,
            incomingEntries = parsed.second,
            existingEntries = existingEntries
        )
    }

    private fun mergeTags(existing: List<TagItem>, incoming: List<TagItem>): List<TagItem> {
        val out = existing.toMutableList()
        val existingIds = existing.map { it.id }.toHashSet()
        for (t in incoming) {
            if (t.id !in existingIds) {
                out.add(t)
                existingIds.add(t.id)
            }
        }
        return out
    }

    private fun classifyIncoming(
        fileName: String,
        fileType: String,
        updatedTags: List<TagItem>,
        incomingEntries: List<WordEntry>,
        existingEntries: List<WordEntry>
    ): ImportPreviewData {
        val existingByKey = existingEntries.associateBy { it.normalizedKey }
        val newEntries = ArrayList<WordEntry>()
        val conflicts = ArrayList<ExampleConflict>()
        val seenNewKeys = HashSet<String>()
        val seenConflictKeys = HashSet<String>()
        var identicalDuplicates = 0

        for (inc in incomingEntries) {
            val key = inc.normalizedKey
            if (key.isEmpty()) continue
            val existing = existingByKey[key]
            if (existing == null) {
                if (seenNewKeys.add(key)) {
                    newEntries.add(inc)
                }
            } else {
                val incEx = inc.example.trim()
                val curEx = existing.example.trim()
                val isDifferentExample = incEx.isNotEmpty() &&
                    !curEx.equals(incEx, ignoreCase = true) &&
                    !curEx.contains(incEx, ignoreCase = true)
                if (isDifferentExample && seenConflictKeys.add(key)) {
                    conflicts.add(ExampleConflict(existingEntry = existing, incomingExample = incEx))
                } else {
                    identicalDuplicates++
                }
            }
        }

        return ImportPreviewData(
            fileName = fileName,
            fileType = fileType,
            updatedTags = updatedTags,
            newEntries = newEntries,
            exampleConflicts = conflicts,
            identicalDuplicates = identicalDuplicates
        )
    }

    private fun jsonToStringList(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        val list = ArrayList<String>(arr.length())
        for (i in 0 until arr.length()) {
            val v = arr.optString(i, "").trim()
            if (v.isNotEmpty()) list.add(v)
        }
        return list
    }
}
