package com.minevra.wordbook.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class MarkdownImportResult(
    val updatedTags: List<TagItem>,
    val importedEntries: List<WordEntry>,
    val skippedDuplicates: Int
)

object MarkdownCodec {

    private val TYPE_LINE = Regex("^-\\s*\\*\\*Type:\\*\\*\\s*(.+)$", RegexOption.IGNORE_CASE)
    private val TAGS_LINE = Regex("^-\\s*\\*\\*Tags:\\*\\*\\s*(.+)$", RegexOption.IGNORE_CASE)
    private val FORMS_LINE = Regex("^-\\s*\\*\\*Forms:\\*\\*\\s*(.+)$", RegexOption.IGNORE_CASE)
    private val INFLECTIONS_LINE = Regex("^-\\s*\\*\\*Inflections:\\*\\*\\s*(.+)$", RegexOption.IGNORE_CASE)
    private val PATTERN_LINE = Regex("^-\\s*\\*\\*Pattern:\\*\\*\\s*(.+)$", RegexOption.IGNORE_CASE)
    private val PREP_LINE = Regex("^-\\s*\\*\\*Prepositions?:\\*\\*\\s*(.+)$", RegexOption.IGNORE_CASE)
    private val MEANING_LINE = Regex("^-\\s*\\*\\*Meanings?:\\*\\*\\s*(.*)$", RegexOption.IGNORE_CASE)
    private val SYNONYMS_LINE = Regex("^-\\s*\\*\\*Synonyms:\\*\\*\\s*(.+)$", RegexOption.IGNORE_CASE)
    private val ANTONYMS_LINE = Regex("^-\\s*\\*\\*Antonyms:\\*\\*\\s*(.+)$", RegexOption.IGNORE_CASE)
    private val NUMBERED_PREFIX = Regex("^\\d+\\.\\s+(.+)$")

    fun exportMarkdown(tags: List<TagItem>, entries: List<WordEntry>): String {
        val tagMap = tags.associateBy { it.id }
        val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

        return buildString {
            appendLine("# Minevra Wordbook")
            appendLine()
            appendLine("- **Exported:** $dateStr")
            appendLine("- **Entries:** ${entries.size}")
            appendLine()

            for (entry in entries) {
                appendLine("---")
                appendLine()
                appendLine("## ${entry.displayHeadword}")
                appendLine("- **Type:** ${entry.type.label}")

                val tagLabels = entry.tagIds
                    .mapNotNull { tagMap[it]?.name }
                    .distinct()
                    .ifEmpty { listOf("General") }
                appendLine("- **Tags:** ${tagLabels.joinToString(", ") { "#$it" }}")

                when (entry.type) {
                    EntryType.WORD -> {
                        val f = entry.forms
                        if (f != null && f.hasAny) {
                            val n = f.noun.ifBlank { "—" }
                            val v = f.verb.ifBlank { "—" }
                            val adj = f.adjective.ifBlank { "—" }
                            val adv = f.adverb.ifBlank { "—" }
                            appendLine("- **Forms:** noun: $n | verb: $v | adj: $adj | adv: $adv")
                        }
                        val infl = entry.inflections
                        if (infl != null && infl.hasAny) {
                            val parts = buildList {
                                if (infl.plural.isNotBlank()) add("plural: ${infl.plural}")
                                if (infl.thirdPerson.isNotBlank()) add("3sg: ${infl.thirdPerson}")
                                if (infl.presentParticiple.isNotBlank()) add("-ing: ${infl.presentParticiple}")
                                if (infl.pastTense.isNotBlank()) add("-ed: ${infl.pastTense}")
                                if (infl.comparative.isNotBlank()) add("comp: ${infl.comparative}")
                                if (infl.superlative.isNotBlank()) add("sup: ${infl.superlative}")
                            }
                            if (parts.isNotEmpty()) {
                                appendLine("- **Inflections:** ${parts.joinToString(" | ")}")
                            }
                        }
                    }
                    EntryType.IRREGULAR -> {
                        val ir = entry.irregular
                        if (ir != null) {
                            val v1 = ir.v1.ifBlank { "—" }
                            val v2 = ir.v2.ifBlank { "—" }
                            val v3 = ir.v3.ifBlank { "—" }
                            appendLine("- **Forms:** V1: $v1 | V2: $v2 | V3: $v3")
                        }
                    }
                    EntryType.PHRASAL -> {
                        if (entry.phrasalTag.isNotBlank()) {
                            appendLine("- **Pattern:** ${entry.phrasalTag}")
                        }
                    }
                }

                if (entry.prepositions.isNotEmpty()) {
                    appendLine("- **Prepositions:** ${entry.prepositions.joinToString(", ")}")
                }

                val meanings = entry.allMeanings
                if (meanings.size == 1) {
                    val cleanMeaning = meanings.first().replace("\r\n", "\n").trim()
                    val meaningLines = cleanMeaning.split('\n')
                    appendLine("- **Meaning:** ${meaningLines.first()}")
                    for (extraLine in meaningLines.drop(1)) {
                        appendLine("  $extraLine")
                    }
                } else if (meanings.size > 1) {
                    appendLine("- **Meanings:**")
                    meanings.forEachIndexed { idx, m ->
                        val clean = m.replace("\r\n", "\n").replace("\n", " ").trim()
                        appendLine("  ${idx + 1}. $clean")
                    }
                }

                if (entry.synonyms.isNotEmpty()) {
                    appendLine("- **Synonyms:** ${entry.synonyms.joinToString(", ")}")
                }

                if (entry.antonyms.isNotEmpty()) {
                    appendLine("- **Antonyms:** ${entry.antonyms.joinToString(", ")}")
                }

                if (entry.example.isNotBlank()) {
                    val cleanExample = entry.example.replace("\r\n", "\n").trim()
                    for (exLine in cleanExample.split('\n')) {
                        appendLine("> $exLine")
                    }
                }

                appendLine()
            }
        }
    }

    fun importMarkdown(
        rawMarkdown: String,
        existingTags: List<TagItem>,
        existingEntries: List<WordEntry>,
        dictionaryEngine: DictionaryEngine
    ): MarkdownImportResult {
        val mutableTags = existingTags.toMutableList()
        val tagByLowerName = LinkedHashMap<String, TagItem>()
        for (t in mutableTags) {
            tagByLowerName[t.name.trim().lowercase()] = t
        }

        val seenKeys = existingEntries.map { it.normalizedKey }.toHashSet()
        val imported = ArrayList<WordEntry>()
        var skippedDuplicates = 0
        val baseTime = System.currentTimeMillis()

        var currentHeadword: String? = null
        var currentType: EntryType = EntryType.WORD
        var currentTagNames = ArrayList<String>()
        var currentForms: WordForms? = null
        var currentInflections: InflectedForms? = null
        var currentIrregular: IrregularForms? = null
        var currentPattern = ""
        val currentPrepositions = ArrayList<String>()
        val currentMeanings = ArrayList<String>()
        var readingMeaning = false
        val currentSynonyms = ArrayList<String>()
        val currentAntonyms = ArrayList<String>()
        val currentExampleLines = ArrayList<String>()

        fun resolveTagIds(names: List<String>): List<String> {
            if (names.isEmpty()) return listOf("general")
            val resolved = ArrayList<String>(names.size)
            for (rawName in names) {
                val clean = rawName.trim().removePrefix("#").trim()
                if (clean.isEmpty()) continue
                val lower = clean.lowercase()
                val existing = tagByLowerName[lower]
                if (existing != null) {
                    if (existing.id !in resolved) resolved.add(existing.id)
                } else {
                    val newTag = TagItem(
                        id = "t_${baseTime}_${mutableTags.size}_${(10..99).random()}",
                        name = clean,
                        builtin = false
                    )
                    mutableTags.add(newTag)
                    tagByLowerName[lower] = newTag
                    resolved.add(newTag.id)
                }
            }
            return resolved.ifEmpty { listOf("general") }
        }

        fun flushCurrent() {
            val hw = currentHeadword?.trim().orEmpty()
            if (hw.isEmpty()) return

            val key = when (currentType) {
                EntryType.IRREGULAR -> (currentIrregular?.v1?.takeIf { it.isNotBlank() } ?: hw).trim().lowercase()
                else -> hw.lowercase()
            }

            if (key in seenKeys) {
                skippedDuplicates++
                return
            }
            seenKeys.add(key)

            val resolvedForms = when (currentType) {
                EntryType.WORD -> {
                    val existingForms = currentForms
                    if (existingForms != null && existingForms.hasAny) {
                        existingForms
                    } else {
                        val (autoForms, _) = dictionaryEngine.extractWordForms(hw)
                        autoForms
                    }
                }
                else -> null
            }

            val resolvedIrregular = if (currentType == EntryType.IRREGULAR) {
                currentIrregular ?: IrregularForms(v1 = hw)
            } else {
                null
            }

            val finalMeanings = currentMeanings.map { it.trim() }.filter { it.isNotEmpty() }

            val idx = imported.size
            imported.add(
                WordEntry(
                    id = "e_${baseTime}_${idx}_${(100..999).random()}",
                    type = currentType,
                    tagIds = resolveTagIds(currentTagNames),
                    word = if (currentType == EntryType.IRREGULAR) {
                        resolvedIrregular?.v1?.ifBlank { hw } ?: hw
                    } else {
                        hw
                    },
                    forms = resolvedForms,
                    inflections = if (currentType == EntryType.WORD) (currentInflections?.takeIf { it.hasAny } ?: dictionaryEngine.extractInflections(hw, resolvedForms)) else null,
                    phrasalTag = if (currentType == EntryType.PHRASAL) currentPattern else "",
                    irregular = resolvedIrregular,
                    meaning = finalMeanings.firstOrNull().orEmpty(),
                    meanings = finalMeanings,
                    prepositions = currentPrepositions.distinct(),
                    example = currentExampleLines.joinToString("\n").trim(),
                    synonyms = currentSynonyms.distinct(),
                    antonyms = currentAntonyms.distinct(),
                    updatedAt = baseTime + idx
                )
            )
        }

        val lines = rawMarkdown.replace("\r\n", "\n").replace('\r', '\n').split('\n')
        for (rawLine in lines) {
            val trimmed = rawLine.trim()

            if (trimmed.startsWith("## ") && !trimmed.startsWith("###")) {
                flushCurrent()
                currentHeadword = trimmed.removePrefix("## ").trim()
                currentType = EntryType.WORD
                currentTagNames = ArrayList()
                currentForms = null
                currentInflections = null
                currentIrregular = null
                currentPattern = ""
                currentPrepositions.clear()
                currentMeanings.clear()
                readingMeaning = false
                currentSynonyms.clear()
                currentAntonyms.clear()
                currentExampleLines.clear()
                continue
            }

            if (currentHeadword == null) continue

            if (trimmed == "---") {
                readingMeaning = false
                continue
            }

            if (trimmed.startsWith(">")) {
                readingMeaning = false
                val exText = trimmed.removePrefix(">").trim()
                if (exText.isNotEmpty()) {
                    currentExampleLines.add(exText)
                }
                continue
            }

            val typeMatch = TYPE_LINE.matchEntire(trimmed)
            if (typeMatch != null) {
                readingMeaning = false
                val valLower = typeMatch.groupValues[1].trim().lowercase()
                currentType = when {
                    valLower.contains("phrasal") -> EntryType.PHRASAL
                    valLower.contains("irregular") -> EntryType.IRREGULAR
                    else -> EntryType.WORD
                }
                continue
            }

            val tagsMatch = TAGS_LINE.matchEntire(trimmed)
            if (tagsMatch != null) {
                readingMeaning = false
                val rawTags = tagsMatch.groupValues[1].split(',')
                for (rt in rawTags) {
                    val cleanedTag = rt.trim().removePrefix("#").trim()
                    if (cleanedTag.isNotEmpty() && cleanedTag != "—") {
                        currentTagNames.add(cleanedTag)
                    }
                }
                continue
            }

            val formsMatch = FORMS_LINE.matchEntire(trimmed)
            if (formsMatch != null) {
                readingMeaning = false
                val body = formsMatch.groupValues[1].trim()
                val parts = body.split('|').map { it.trim() }
                val kvMap = LinkedHashMap<String, String>()
                for (p in parts) {
                    val colonIdx = p.indexOf(':')
                    if (colonIdx > 0) {
                        val k = p.substring(0, colonIdx).trim().lowercase()
                        val v = p.substring(colonIdx + 1).trim()
                        kvMap[k] = if (v == "—" || v == "-") "" else v
                    }
                }
                if (kvMap.containsKey("v1") || kvMap.containsKey("v2") || kvMap.containsKey("v3")) {
                    currentIrregular = IrregularForms(
                        v1 = kvMap["v1"].orEmpty(),
                        v2 = kvMap["v2"].orEmpty(),
                        v3 = kvMap["v3"].orEmpty()
                    )
                } else {
                    currentForms = WordForms(
                        noun = kvMap["noun"] ?: kvMap["n"].orEmpty(),
                        verb = kvMap["verb"] ?: kvMap["v"].orEmpty(),
                        adjective = kvMap["adj"] ?: kvMap["adjective"].orEmpty(),
                        adverb = kvMap["adv"] ?: kvMap["adverb"].orEmpty()
                    )
                }
                continue
            }

            val inflMatch = INFLECTIONS_LINE.matchEntire(trimmed)
            if (inflMatch != null) {
                readingMeaning = false
                val body = inflMatch.groupValues[1].trim()
                val parts = body.split('|').map { it.trim() }
                val kvMap = LinkedHashMap<String, String>()
                for (p in parts) {
                    val colonIdx = p.indexOf(':')
                    if (colonIdx > 0) {
                        val k = p.substring(0, colonIdx).trim().lowercase()
                        val v = p.substring(colonIdx + 1).trim()
                        kvMap[k] = if (v == "—" || v == "-") "" else v
                    }
                }
                currentInflections = InflectedForms(
                    plural = kvMap["plural"] ?: kvMap["pl"].orEmpty(),
                    thirdPerson = kvMap["3sg"] ?: kvMap["s"].orEmpty(),
                    presentParticiple = kvMap["-ing"] ?: kvMap["ing"].orEmpty(),
                    pastTense = kvMap["-ed"] ?: kvMap["ed"].orEmpty(),
                    comparative = kvMap["comp"] ?: kvMap["comparative"].orEmpty(),
                    superlative = kvMap["sup"] ?: kvMap["superlative"].orEmpty()
                )
                continue
            }

            val patternMatch = PATTERN_LINE.matchEntire(trimmed)
            if (patternMatch != null) {
                readingMeaning = false
                val pat = patternMatch.groupValues[1].trim()
                currentPattern = if (pat == "—" || pat == "-") "" else pat
                continue
            }

            val prepMatch = PREP_LINE.matchEntire(trimmed)
            if (prepMatch != null) {
                readingMeaning = false
                for (item in prepMatch.groupValues[1].split(',')) {
                    val clean = item.trim().lowercase()
                    if (clean.isNotEmpty() && clean != "—" && clean != "-") {
                        currentPrepositions.add(clean)
                    }
                }
                continue
            }

            val meaningMatch = MEANING_LINE.matchEntire(trimmed)
            if (meaningMatch != null) {
                readingMeaning = true
                val firstLine = meaningMatch.groupValues[1].trim()
                if (firstLine.isNotEmpty() && firstLine != "—") {
                    val numMatch = NUMBERED_PREFIX.matchEntire(firstLine)
                    currentMeanings.add(numMatch?.groupValues?.get(1)?.trim() ?: firstLine)
                }
                continue
            }

            val synonymsMatch = SYNONYMS_LINE.matchEntire(trimmed)
            if (synonymsMatch != null) {
                readingMeaning = false
                for (item in synonymsMatch.groupValues[1].split(',')) {
                    val clean = item.trim().lowercase()
                    if (clean.isNotEmpty() && clean != "—" && clean != "-") {
                        currentSynonyms.add(clean)
                    }
                }
                continue
            }

            val antonymsMatch = ANTONYMS_LINE.matchEntire(trimmed)
            if (antonymsMatch != null) {
                readingMeaning = false
                for (item in antonymsMatch.groupValues[1].split(',')) {
                    val clean = item.trim().lowercase()
                    if (clean.isNotEmpty() && clean != "—" && clean != "-") {
                        currentAntonyms.add(clean)
                    }
                }
                continue
            }

            if (readingMeaning && trimmed.isNotEmpty() && !trimmed.startsWith("- **")) {
                val numMatch = NUMBERED_PREFIX.matchEntire(trimmed)
                if (numMatch != null) {
                    currentMeanings.add(numMatch.groupValues[1].trim())
                } else if (currentMeanings.isNotEmpty()) {
                    currentMeanings[currentMeanings.lastIndex] = currentMeanings.last() + "\n" + trimmed
                } else {
                    currentMeanings.add(trimmed)
                }
            }
        }

        flushCurrent()

        return MarkdownImportResult(
            updatedTags = mutableTags,
            importedEntries = imported,
            skippedDuplicates = skippedDuplicates
        )
    }
}
