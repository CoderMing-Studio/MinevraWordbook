package com.minevra.wordbook.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class WordbookSnapshot(
    val id: String,
    val dateKey: String,
    val createdAt: Long,
    val label: String,
    val tags: List<TagItem>,
    val entries: List<WordEntry>
)

data class SnapshotModifiedPair(
    val currentEntry: WordEntry,
    val snapshotEntry: WordEntry
)

data class SnapshotDiff(
    val willAdd: List<WordEntry>,
    val willRemove: List<WordEntry>,
    val willModify: List<SnapshotModifiedPair>,
    val unchangedCount: Int
)

data class TrashedEntry(
    val entry: WordEntry,
    val deletedAt: Long
) {
    val daysRemaining: Int
        get() {
            val thirtyDaysMs = 30L * 24L * 60L * 60L * 1000L
            val expiresAt = deletedAt + thirtyDaysMs
            val leftMs = (expiresAt - System.currentTimeMillis()).coerceAtLeast(0L)
            return ((leftMs + 86_399_999L) / 86_400_000L).toInt().coerceIn(0, 30)
        }
}

class WordbookStorage(context: Context) {

    private val prefs = context.getSharedPreferences("minevra_wordbook_prefs", Context.MODE_PRIVATE)

    companion object {
        const val CURRENT_WORDBOOK_SCHEMA_VERSION = 2
        const val MAX_AUTO_SNAPSHOTS = 5

        private const val KEY_LEGACY_FOLDERS = "folders_json_v1"
        private const val KEY_TAGS = "tags_json_v2"
        private const val KEY_ENTRIES = "entries_json_v1"
        private const val KEY_DARK_THEME = "dark_theme_v1"
        private const val KEY_LETTER_BOXES_ENABLED = "spelling_letter_boxes_v1"

        fun isLetterBoxesEnabled(context: Context): Boolean =
            context.getSharedPreferences("minevra_wordbook_prefs", Context.MODE_PRIVATE)
                .getBoolean(KEY_LETTER_BOXES_ENABLED, true)

        fun setLetterBoxesEnabled(context: Context, enabled: Boolean) {
            context.getSharedPreferences("minevra_wordbook_prefs", Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_LETTER_BOXES_ENABLED, enabled)
                .apply()
        }
        private const val KEY_THEME_ID = "theme_id_v1"
        private const val KEY_FONT_ID = "font_id_v1"
        private const val KEY_HEADWORD_FONT_ID = "headword_font_id_v1"
        private const val KEY_FONT_SIZE_STEP = "font_size_step_v1"
        private const val KEY_GLOW_ENABLED = "glow_enabled_v1"
        private const val KEY_SNOW_ENABLED = "snow_enabled_v1"
        private const val KEY_TRASH = "trash_json_v1"
        private const val KEY_WORDBOOK_SCHEMA_VERSION = "wordbook_schema_version_v1"
        private const val KEY_AUTO_SNAPSHOTS = "wordbook_auto_snapshots_v1"
        private const val KEY_LAST_SNAPSHOT_DAY = "wordbook_last_snapshot_day_v1"
        private const val THIRTY_DAYS_MS = 30L * 24L * 60L * 60L * 1000L

        fun computeSnapshotDiff(
            currentEntries: List<WordEntry>,
            snapshotEntries: List<WordEntry>
        ): SnapshotDiff {
            val currentByKey = currentEntries.associateBy { it.normalizedKey }
            val snapshotByKey = snapshotEntries.associateBy { it.normalizedKey }

            val willAdd = ArrayList<WordEntry>()
            val willModify = ArrayList<SnapshotModifiedPair>()
            var unchanged = 0

            for (snap in snapshotEntries) {
                val cur = currentByKey[snap.normalizedKey]
                if (cur == null) {
                    willAdd.add(snap)
                } else if (isEntryChanged(cur, snap)) {
                    willModify.add(SnapshotModifiedPair(currentEntry = cur, snapshotEntry = snap))
                } else {
                    unchanged++
                }
            }

            val willRemove = currentEntries.filter { it.normalizedKey !in snapshotByKey }

            return SnapshotDiff(
                willAdd = willAdd,
                willRemove = willRemove,
                willModify = willModify,
                unchangedCount = unchanged
            )
        }

        private fun isEntryChanged(a: WordEntry, b: WordEntry): Boolean {
            return a.type != b.type ||
                a.allMeanings != b.allMeanings ||
                a.tagIds.toSet() != b.tagIds.toSet() ||
                a.example.trim() != b.example.trim() ||
                a.synonyms.toSet() != b.synonyms.toSet() ||
                a.antonyms.toSet() != b.antonyms.toSet() ||
                a.forms != b.forms ||
                a.inflections != b.inflections ||
                a.irregular != b.irregular
        }
    }

    fun loadDarkTheme(defaultDark: Boolean): Boolean =
        if (prefs.contains(KEY_DARK_THEME)) prefs.getBoolean(KEY_DARK_THEME, defaultDark) else defaultDark

    fun saveDarkTheme(isDark: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_THEME, isDark).apply()
    }

    fun loadThemeId(defaultDark: Boolean): String {
        val saved = prefs.getString(KEY_THEME_ID, null)
        if (!saved.isNullOrBlank()) return saved
        if (prefs.contains(KEY_DARK_THEME)) {
            return if (loadDarkTheme(defaultDark)) "dark" else "warm_paper"
        }
        val month = java.util.Calendar.getInstance().get(java.util.Calendar.MONTH)
        val isWinter = month == java.util.Calendar.DECEMBER ||
            month == java.util.Calendar.JANUARY ||
            month == java.util.Calendar.FEBRUARY
        if (isWinter) return "winter_night"
        return if (defaultDark) "dark" else "warm_paper"
    }

    fun saveThemeId(themeId: String, isDark: Boolean) {
        prefs.edit()
            .putString(KEY_THEME_ID, themeId)
            .putBoolean(KEY_DARK_THEME, isDark)
            .apply()
    }

    fun loadFontId(): String = prefs.getString(KEY_FONT_ID, "default").orEmpty().ifBlank { "default" }

    fun saveFontId(fontId: String) {
        prefs.edit().putString(KEY_FONT_ID, fontId).apply()
    }

    fun loadHeadwordFontId(): String =
        prefs.getString(KEY_HEADWORD_FONT_ID, "default_serif").orEmpty().ifBlank { "default_serif" }

    fun saveHeadwordFontId(fontId: String) {
        prefs.edit().putString(KEY_HEADWORD_FONT_ID, fontId).apply()
    }

    fun loadFontSizeStep(): Int = prefs.getInt(KEY_FONT_SIZE_STEP, 0).coerceIn(-1, 2)

    fun saveFontSizeStep(step: Int) {
        prefs.edit().putInt(KEY_FONT_SIZE_STEP, step.coerceIn(-1, 2)).apply()
    }

    fun loadGlowEnabled(): Boolean = prefs.getBoolean(KEY_GLOW_ENABLED, true)

    fun saveGlowEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_GLOW_ENABLED, enabled).apply()
    }

    fun loadSnowEnabled(defaultValue: Boolean): Boolean =
        if (prefs.contains(KEY_SNOW_ENABLED)) prefs.getBoolean(KEY_SNOW_ENABLED, defaultValue) else defaultValue

    fun saveSnowEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SNOW_ENABLED, enabled).apply()
    }

    fun loadLetterBoxesEnabled(): Boolean = prefs.getBoolean(KEY_LETTER_BOXES_ENABLED, true)

    fun saveLetterBoxesEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_LETTER_BOXES_ENABLED, enabled).apply()
    }

    fun loadWordbookSchemaVersion(hasExistingEntries: Boolean): Int {
        if (!prefs.contains(KEY_WORDBOOK_SCHEMA_VERSION)) {
            return if (hasExistingEntries) 1 else CURRENT_WORDBOOK_SCHEMA_VERSION
        }
        return prefs.getInt(KEY_WORDBOOK_SCHEMA_VERSION, 1)
    }

    fun saveWordbookSchemaVersion(version: Int) {
        prefs.edit().putInt(KEY_WORDBOOK_SCHEMA_VERSION, version).apply()
    }

    private fun todayDateKey(now: Long = System.currentTimeMillis()): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(now))

    private fun formatSnapshotLabel(now: Long, prefix: String): String {
        val fmt = SimpleDateFormat("MMM d · HH:mm", Locale.US).format(Date(now))
        return "$prefix ($fmt)"
    }

    fun loadSnapshots(): List<WordbookSnapshot> {
        val raw = prefs.getString(KEY_AUTO_SNAPSHOTS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = ArrayList<WordbookSnapshot>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val id = obj.optString("id", "").trim()
                if (id.isEmpty()) continue
                val dateKey = obj.optString("dateKey", "")
                val createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                val label = obj.optString("label", dateKey.ifBlank { "Backup" })
                val tagsArr = obj.optJSONArray("tags")
                val snapTags = if (tagsArr != null && tagsArr.length() > 0) {
                    val tList = ArrayList<TagItem>(tagsArr.length())
                    for (j in 0 until tagsArr.length()) {
                        val tObj = tagsArr.getJSONObject(j)
                        tList.add(
                            TagItem(
                                id = tObj.getString("id"),
                                name = tObj.getString("name"),
                                builtin = tObj.optBoolean("builtin", false)
                            )
                        )
                    }
                    tList
                } else {
                    WordData.DEFAULT_TAGS
                }
                val entriesArr = obj.optJSONArray("entries") ?: JSONArray()
                val snapEntries = parseEntriesJson(entriesArr)
                list.add(
                    WordbookSnapshot(
                        id = id,
                        dateKey = dateKey,
                        createdAt = createdAt,
                        label = label,
                        tags = snapTags,
                        entries = snapEntries
                    )
                )
            }
            list.sortedByDescending { it.createdAt }.take(MAX_AUTO_SNAPSHOTS)
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveSnapshots(snapshots: List<WordbookSnapshot>) {
        val trimmed = snapshots.sortedByDescending { it.createdAt }.take(MAX_AUTO_SNAPSHOTS)
        val arr = JSONArray()
        for (snap in trimmed) {
            arr.put(JSONObject().apply {
                put("id", snap.id)
                put("dateKey", snap.dateKey)
                put("createdAt", snap.createdAt)
                put("label", snap.label)
                put("tags", tagsToJson(snap.tags))
                put("entries", entriesToJson(snap.entries))
            })
        }
        prefs.edit().putString(KEY_AUTO_SNAPSHOTS, arr.toString()).apply()
    }

    /**
     * Takes a daily automatic snapshot on the first app launch of the day (max 5 snapshots).
     */
    fun ensureDailySnapshot(tags: List<TagItem>, entries: List<WordEntry>): List<WordbookSnapshot> {
        val existing = loadSnapshots()
        if (entries.isEmpty()) return existing
        val now = System.currentTimeMillis()
        val today = todayDateKey(now)
        val lastDay = prefs.getString(KEY_LAST_SNAPSHOT_DAY, null)
        if (lastDay == today && existing.any { it.dateKey == today }) {
            return existing
        }
        val newSnap = WordbookSnapshot(
            id = "snap_${today}_$now",
            dateKey = today,
            createdAt = now,
            label = formatSnapshotLabel(now, "Daily Auto-Backup"),
            tags = tags,
            entries = entries
        )
        val updated = (listOf(newSnap) + existing.filterNot { it.dateKey == today && it.label.startsWith("Daily") })
            .sortedByDescending { it.createdAt }
            .take(MAX_AUTO_SNAPSHOTS)
        saveSnapshots(updated)
        prefs.edit().putString(KEY_LAST_SNAPSHOT_DAY, today).apply()
        return updated
    }

    /**
     * Saves an immediate safety snapshot (e.g. before upgrading or restoring a backup), capped at 5.
     */
    fun saveNamedSnapshot(
        prefix: String,
        tags: List<TagItem>,
        entries: List<WordEntry>
    ): List<WordbookSnapshot> {
        val existing = loadSnapshots()
        val now = System.currentTimeMillis()
        val today = todayDateKey(now)
        val newSnap = WordbookSnapshot(
            id = "snap_${now}_${(100..999).random()}",
            dateKey = today,
            createdAt = now,
            label = formatSnapshotLabel(now, prefix),
            tags = tags,
            entries = entries
        )
        val updated = (listOf(newSnap) + existing)
            .sortedByDescending { it.createdAt }
            .take(MAX_AUTO_SNAPSHOTS)
        saveSnapshots(updated)
        return updated
    }

    fun deleteSnapshot(snapshotId: String): List<WordbookSnapshot> {
        val updated = loadSnapshots().filterNot { it.id == snapshotId }
        saveSnapshots(updated)
        return updated
    }

    fun loadTrash(): List<TrashedEntry> {
        val raw = prefs.getString(KEY_TRASH, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val now = System.currentTimeMillis()
            val list = ArrayList<TrashedEntry>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val deletedAt = obj.optLong("deletedAt", now)
                if (now - deletedAt > THIRTY_DAYS_MS) continue
                val entryObj = obj.optJSONObject("entry") ?: continue
                val parsed = parseEntriesJson(JSONArray().put(entryObj)).firstOrNull() ?: continue
                list.add(TrashedEntry(entry = parsed, deletedAt = deletedAt))
            }
            if (list.size != arr.length()) {
                saveTrash(list)
            }
            list.sortedByDescending { it.deletedAt }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveTrash(items: List<TrashedEntry>) {
        val now = System.currentTimeMillis()
        val arr = JSONArray()
        for (item in items) {
            if (now - item.deletedAt > THIRTY_DAYS_MS) continue
            val entryArr = entriesToJson(listOf(item.entry))
            if (entryArr.length() == 0) continue
            arr.put(JSONObject().apply {
                put("deletedAt", item.deletedAt)
                put("entry", entryArr.getJSONObject(0))
            })
        }
        prefs.edit().putString(KEY_TRASH, arr.toString()).apply()
    }

    fun loadTags(): List<TagItem> {
        val raw = prefs.getString(KEY_TAGS, null)
            ?: prefs.getString(KEY_LEGACY_FOLDERS, null)
            ?: return WordData.DEFAULT_TAGS
        return try {
            val arr = JSONArray(raw)
            val list = ArrayList<TagItem>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    TagItem(
                        id = obj.getString("id"),
                        name = obj.getString("name"),
                        builtin = obj.optBoolean("builtin", false)
                    )
                )
            }
            if (list.isEmpty()) WordData.DEFAULT_TAGS else list
        } catch (_: Exception) {
            WordData.DEFAULT_TAGS
        }
    }

    fun saveTags(tags: List<TagItem>) {
        prefs.edit().putString(KEY_TAGS, tagsToJson(tags).toString()).apply()
    }

    fun loadEntries(): List<WordEntry> {
        val raw = prefs.getString(KEY_ENTRIES, null) ?: return emptyList()
        return try {
            parseEntriesJson(JSONArray(raw))
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveEntries(entries: List<WordEntry>) {
        prefs.edit().putString(KEY_ENTRIES, entriesToJson(entries).toString()).apply()
    }

    fun exportBackupJson(tags: List<TagItem>, entries: List<WordEntry>): String {
        val root = JSONObject().apply {
            put("app", "Minevra Wordbook")
            put("version", 3)
            put("exportedAt", System.currentTimeMillis())
            put("tags", tagsToJson(tags))
            put("entries", entriesToJson(entries))
        }
        return root.toString(2)
    }

    fun importBackupJson(raw: String): Pair<List<TagItem>, List<WordEntry>>? {
        return try {
            val root = JSONObject(raw)
            val tagsArr = root.optJSONArray("tags") ?: root.optJSONArray("folders")
            val entriesArr = root.optJSONArray("entries") ?: return null

            val tags = if (tagsArr != null && tagsArr.length() > 0) {
                val list = ArrayList<TagItem>(tagsArr.length())
                for (i in 0 until tagsArr.length()) {
                    val obj = tagsArr.getJSONObject(i)
                    list.add(
                        TagItem(
                            id = obj.getString("id"),
                            name = obj.getString("name"),
                            builtin = obj.optBoolean("builtin", false)
                        )
                    )
                }
                list
            } else {
                WordData.DEFAULT_TAGS
            }

            val entries = parseEntriesJson(entriesArr)
            tags to entries
        } catch (_: Exception) {
            null
        }
    }

    private fun tagsToJson(tags: List<TagItem>): JSONArray = JSONArray().apply {
        for (t in tags) {
            put(JSONObject().apply {
                put("id", t.id)
                put("name", t.name)
                put("builtin", t.builtin)
            })
        }
    }

    private fun entriesToJson(entries: List<WordEntry>): JSONArray = JSONArray().apply {
        for (e in entries) {
            val resolvedMeanings = e.allMeanings
            put(JSONObject().apply {
                put("id", e.id)
                put("type", e.type.key)
                put("tagIds", JSONArray(e.tagIds.ifEmpty { listOf("general") }))
                put("word", e.word)
                if (e.forms != null) {
                    put("forms", JSONObject().apply {
                        put("n", e.forms.noun)
                        put("v", e.forms.verb)
                        put("adj", e.forms.adjective)
                        put("adv", e.forms.adverb)
                    })
                }
                if (e.inflections != null && e.inflections.hasAny) {
                    put("inflections", JSONObject().apply {
                        put("pl", e.inflections.plural)
                        put("s", e.inflections.thirdPerson)
                        put("ing", e.inflections.presentParticiple)
                        put("ed", e.inflections.pastTense)
                        put("comp", e.inflections.comparative)
                        put("sup", e.inflections.superlative)
                    })
                }
                put("phrasalTag", e.phrasalTag)
                if (e.irregular != null) {
                    put("irreg", JSONObject().apply {
                        put("v1", e.irregular.v1)
                        put("v2", e.irregular.v2)
                        put("v3", e.irregular.v3)
                    })
                }
                put("meaning", resolvedMeanings.firstOrNull().orEmpty())
                put("meanings", JSONArray(resolvedMeanings))
                put("prepositions", JSONArray(e.prepositions))
                put("example", e.example)
                put("synonyms", JSONArray(e.synonyms))
                put("antonyms", JSONArray(e.antonyms))
                put("updatedAt", e.updatedAt)
            })
        }
    }

    private fun parseEntriesJson(arr: JSONArray): List<WordEntry> {
        val list = ArrayList<WordEntry>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)

            val tagIds = ArrayList<String>()
            val tagArr = obj.optJSONArray("tagIds")
            if (tagArr != null) {
                for (j in 0 until tagArr.length()) {
                    val tid = tagArr.optString(j, "").trim()
                    if (tid.isNotEmpty() && tid !in tagIds) tagIds.add(tid)
                }
            }
            if (tagIds.isEmpty()) {
                val legacyFolder = obj.optString("folderId", "general").trim()
                tagIds.add(if (legacyFolder.isNotEmpty()) legacyFolder else "general")
            }

            val formsObj = obj.optJSONObject("forms")
            val forms = formsObj?.let {
                WordForms(
                    noun = it.optString("n", ""),
                    verb = it.optString("v", ""),
                    adjective = it.optString("adj", ""),
                    adverb = it.optString("adv", "")
                )
            }
            val inflObj = obj.optJSONObject("inflections")
            val inflections = inflObj?.let {
                InflectedForms(
                    plural = it.optString("pl", ""),
                    thirdPerson = it.optString("s", ""),
                    presentParticiple = it.optString("ing", ""),
                    pastTense = it.optString("ed", ""),
                    comparative = it.optString("comp", ""),
                    superlative = it.optString("sup", "")
                )
            }
            val irregObj = obj.optJSONObject("irreg")
            val irreg = irregObj?.let {
                IrregularForms(
                    v1 = it.optString("v1", ""),
                    v2 = it.optString("v2", ""),
                    v3 = it.optString("v3", "")
                )
            }
            val legacyMeaning = obj.optString("meaning", "").trim()
            val meaningsArr = parseStringArray(obj.optJSONArray("meanings"))
            val resolvedMeanings = if (meaningsArr.isNotEmpty()) {
                meaningsArr
            } else if (legacyMeaning.isNotEmpty()) {
                listOf(legacyMeaning)
            } else {
                emptyList()
            }
            val preps = parseStringArray(obj.optJSONArray("prepositions"))
            val syns = parseStringArray(obj.optJSONArray("synonyms"))
            val ants = parseStringArray(obj.optJSONArray("antonyms"))

            list.add(
                WordEntry(
                    id = obj.getString("id"),
                    type = EntryType.fromKey(obj.optString("type", "word")),
                    tagIds = tagIds,
                    word = obj.optString("word", ""),
                    forms = forms,
                    inflections = inflections,
                    phrasalTag = obj.optString("phrasalTag", ""),
                    irregular = irreg,
                    meaning = resolvedMeanings.firstOrNull().orEmpty(),
                    meanings = resolvedMeanings,
                    prepositions = preps,
                    example = obj.optString("example", ""),
                    synonyms = syns,
                    antonyms = ants,
                    updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
                )
            )
        }
        return list
    }

    private fun parseStringArray(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        val list = ArrayList<String>(arr.length())
        for (i in 0 until arr.length()) {
            val s = arr.optString(i, "").trim()
            if (s.isNotEmpty()) list.add(s)
        }
        return list
    }
}
