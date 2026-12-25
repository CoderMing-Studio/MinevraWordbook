package com.minevra.wordbook.data

object TextWordExtractor {

    private val WORD_TOKEN_REGEX = Regex("[A-Za-z]+(?:-[A-Za-z]+)?")
    private val EDGE_TRIM_REGEX = Regex("^[^A-Za-z]+|[^A-Za-z]+$")
    private val MULTI_SPACE_REGEX = Regex("\\s+")

    private val STOP_WORDS: Set<String> = setOf(
        "the", "and", "for", "that", "this", "with", "you", "your", "from", "have",
        "has", "had", "was", "were", "are", "not", "but", "they", "their", "them",
        "there", "these", "those", "which", "when", "where", "what", "who", "whom",
        "whose", "why", "how", "will", "would", "could", "should", "shall", "might",
        "must", "can", "cannot", "about", "above", "after", "again", "against", "all",
        "also", "any", "because", "been", "before", "being", "below", "between", "both",
        "into", "its", "itself", "just", "more", "most", "much", "nor", "now", "off",
        "once", "one", "two", "three", "only", "other", "our", "ours", "out", "over",
        "own", "same", "she", "her", "hers", "him", "his", "himself", "herself", "some",
        "such", "than", "then", "through", "too", "under", "until", "very", "while",
        "did", "does", "doing", "done", "each", "few", "here", "may", "many", "still",
        "even", "well", "way", "get", "got", "make", "made", "take", "took", "come",
        "came", "see", "saw", "know", "knew", "think", "thought", "say", "said", "like",
        "time", "just", "don", "doesn", "didn", "won", "wouldn", "couldn", "shouldn",
        "isn", "aren", "wasn", "weren", "haven", "hasn", "hadn", "let", "yet", "per",
        "etc", "via", "http", "https", "www", "com", "org", "net"
    )

    fun cleanIncomingSnippet(raw: String): String {
        val collapsed = raw.trim().replace(MULTI_SPACE_REGEX, " ")
        return collapsed.replace(EDGE_TRIM_REGEX, "").trim()
    }

    fun isBulkText(raw: String): Boolean {
        val trimmed = raw.trim()
        if (trimmed.contains('\n')) return true
        val cleaned = cleanIncomingSnippet(trimmed)
        if (cleaned.length > 42) return true
        val words = cleaned.split(' ').filter { it.isNotBlank() }
        return words.size >= 4
    }

    fun extractCandidates(
        rawText: String,
        existingEntries: List<WordEntry>,
        dictionaryEngine: DictionaryEngine,
        skipStopWords: Boolean = true,
        dictionaryOnly: Boolean = true
    ): List<ExtractedWordCandidate> {
        if (rawText.isBlank()) return emptyList()

        val formIndex = WordFamilyMatcher.buildFormIndex(existingEntries, dictionaryEngine)

        val counts = LinkedHashMap<String, Int>()
        for (match in WORD_TOKEN_REGEX.findAll(rawText)) {
            val token = match.value.lowercase().trim('-')
            if (token.length < 3 || token.length > 32) continue
            if (skipStopWords && token in STOP_WORDS) continue
            counts[token] = (counts[token] ?: 0) + 1
        }

        val candidates = ArrayList<ExtractedWordCandidate>(counts.size)
        for ((word, freq) in counts) {
            val inDict = dictionaryEngine.containsWord(word) ||
                (word.contains('-') && word.split('-').all { part ->
                    part.length >= 2 && dictionaryEngine.containsWord(part)
                })
            if (dictionaryOnly && !inDict) continue

            var matchedEntry = formIndex[word]
            if (matchedEntry == null) {
                val candForms = WordFamilyMatcher.collectCandidateFormKeys(word, dictionaryEngine)
                for (cf in candForms) {
                    val found = formIndex[cf]
                    if (found != null) {
                        matchedEntry = found
                        break
                    }
                }
            }

            candidates.add(
                ExtractedWordCandidate(
                    word = word,
                    frequency = freq,
                    alreadySaved = matchedEntry != null,
                    inDictionary = inDict,
                    matchedExistingWord = matchedEntry?.displayHeadword
                )
            )
        }

        // Unsaved words first (preserving reading appearance order), already-saved at the end
        return candidates.sortedBy { it.alreadySaved }
    }

    fun buildEntriesFromSelection(
        selectedWords: List<String>,
        tagIds: List<String>,
        existingEntries: List<WordEntry>,
        dictionaryEngine: DictionaryEngine
    ): List<WordEntry> {
        val cleanTags = tagIds.distinct().ifEmpty { listOf("general") }
        val baseTime = System.currentTimeMillis()
        val seenForms = WordFamilyMatcher.buildFormIndex(existingEntries, dictionaryEngine).keys.toHashSet()
        val result = ArrayList<WordEntry>(selectedWords.size)

        selectedWords.forEachIndexed { idx, raw ->
            val clean = raw.trim().lowercase()
            if (clean.isEmpty()) return@forEachIndexed
            val candForms = WordFamilyMatcher.collectCandidateFormKeys(clean, dictionaryEngine)
            if (clean in seenForms || candForms.any { it in seenForms }) return@forEachIndexed
            seenForms.add(clean)
            seenForms.addAll(candForms)

            val (forms, _) = dictionaryEngine.extractWordForms(clean)
            val inflections = dictionaryEngine.extractInflections(clean, forms)
            result.add(
                WordEntry(
                    id = "e_${baseTime}_${idx}_${(100..999).random()}",
                    type = EntryType.WORD,
                    tagIds = cleanTags,
                    word = clean,
                    forms = forms,
                    inflections = inflections.takeIf { it.hasAny },
                    meaning = "",
                    example = "",
                    synonyms = emptyList(),
                    antonyms = emptyList(),
                    updatedAt = baseTime + idx
                )
            )
        }
        return result
    }
}
