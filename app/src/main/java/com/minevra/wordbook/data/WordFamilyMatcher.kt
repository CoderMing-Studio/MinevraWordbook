package com.minevra.wordbook.data

data class DuplicateFormConflict(
    val id: String,
    val primaryEntry: WordEntry,
    val duplicateEntry: WordEntry,
    val matchedForm: String
)

object WordFamilyMatcher {

    private fun splitFormTokens(raw: String): List<String> {
        if (raw.isBlank()) return emptyList()
        return raw.split(',', '/', ';')
            .map { it.trim().lowercase() }
            .filter { it.length >= 2 }
    }

    /**
     * Returns all normalized form keys belonging to an existing WordEntry:
     * headword, word family (noun/verb/adj/adv), inflections (plural/-s/-ing/-ed/-er/-est),
     * and irregular verb forms (v1/v2/v3).
     */
    fun collectEntryFormKeys(
        entry: WordEntry,
        dictionaryEngine: DictionaryEngine? = null
    ): Set<String> {
        val keys = LinkedHashSet<String>()
        val head = entry.normalizedKey
        if (head.isNotEmpty()) keys.add(head)
        val rawWord = entry.word.trim().lowercase()
        if (rawWord.isNotEmpty()) keys.add(rawWord)

        entry.forms?.let { f ->
            keys.addAll(splitFormTokens(f.noun))
            keys.addAll(splitFormTokens(f.verb))
            keys.addAll(splitFormTokens(f.adjective))
            keys.addAll(splitFormTokens(f.adverb))
        }

        entry.inflections?.let { inf ->
            keys.addAll(splitFormTokens(inf.plural))
            keys.addAll(splitFormTokens(inf.thirdPerson))
            keys.addAll(splitFormTokens(inf.presentParticiple))
            keys.addAll(splitFormTokens(inf.pastTense))
            keys.addAll(splitFormTokens(inf.comparative))
            keys.addAll(splitFormTokens(inf.superlative))
        }

        entry.irregular?.let { irr ->
            keys.addAll(splitFormTokens(irr.v1))
            keys.addAll(splitFormTokens(irr.v2))
            keys.addAll(splitFormTokens(irr.v3))
        }

        if (dictionaryEngine != null && entry.type == EntryType.WORD && head.isNotEmpty() && !head.contains(' ')) {
            if (entry.forms == null || !entry.forms.hasAny) {
                val (forms, _) = dictionaryEngine.extractWordForms(head)
                keys.addAll(splitFormTokens(forms.noun))
                keys.addAll(splitFormTokens(forms.verb))
                keys.addAll(splitFormTokens(forms.adjective))
                keys.addAll(splitFormTokens(forms.adverb))
            }
            if (entry.inflections == null || !entry.inflections.hasAny) {
                val inf = dictionaryEngine.extractInflections(head, entry.forms)
                keys.addAll(splitFormTokens(inf.plural))
                keys.addAll(splitFormTokens(inf.thirdPerson))
                keys.addAll(splitFormTokens(inf.presentParticiple))
                keys.addAll(splitFormTokens(inf.pastTense))
                keys.addAll(splitFormTokens(inf.comparative))
                keys.addAll(splitFormTokens(inf.superlative))
            }
        }

        return keys
    }

    /**
     * Collects all normalized forms for a candidate word string using the offline dictionary engine.
     */
    fun collectCandidateFormKeys(
        candidateWord: String,
        dictionaryEngine: DictionaryEngine? = null,
        extraForms: Collection<String> = emptyList()
    ): Set<String> {
        val keys = LinkedHashSet<String>()
        val clean = candidateWord.trim().lowercase()
        if (clean.isEmpty()) return keys
        keys.add(clean)
        for (ef in extraForms) {
            keys.addAll(splitFormTokens(ef))
        }

        if (dictionaryEngine != null && !clean.contains(' ')) {
            val (forms, _) = dictionaryEngine.extractWordForms(clean)
            keys.addAll(splitFormTokens(forms.noun))
            keys.addAll(splitFormTokens(forms.verb))
            keys.addAll(splitFormTokens(forms.adjective))
            keys.addAll(splitFormTokens(forms.adverb))

            val inf = dictionaryEngine.extractInflections(clean, forms)
            keys.addAll(splitFormTokens(inf.plural))
            keys.addAll(splitFormTokens(inf.thirdPerson))
            keys.addAll(splitFormTokens(inf.presentParticiple))
            keys.addAll(splitFormTokens(inf.pastTense))
            keys.addAll(splitFormTokens(inf.comparative))
            keys.addAll(splitFormTokens(inf.superlative))
        }

        // Also include irregular verb matches if clean is any V1/V2/V3
        for (irr in WordData.IRREGULAR_VERBS) {
            val v1 = irr.v1.lowercase()
            val v2s = splitFormTokens(irr.v2)
            val v3s = splitFormTokens(irr.v3)
            if (clean == v1 || clean in v2s || clean in v3s) {
                keys.add(v1)
                keys.addAll(v2s)
                keys.addAll(v3s)
            }
        }

        return keys
    }

    /**
     * Builds a lookup map from every known form key to the owning WordEntry.
     * Exact headwords take priority over derived forms.
     */
    fun buildFormIndex(
        entries: List<WordEntry>,
        dictionaryEngine: DictionaryEngine? = null
    ): Map<String, WordEntry> {
        val index = LinkedHashMap<String, WordEntry>(entries.size * 4)
        // Pass 1: exact headwords always win
        for (entry in entries) {
            val head = entry.normalizedKey
            if (head.isNotEmpty() && head !in index) {
                index[head] = entry
            }
        }
        // Pass 2: all word family, inflection, and irregular forms
        for (entry in entries) {
            for (k in collectEntryFormKeys(entry, dictionaryEngine)) {
                if (k !in index) {
                    index[k] = entry
                }
            }
        }
        return index
    }

    /**
     * Finds an existing WordEntry that matches [candidateWord] either directly
     * or via any word family / inflection / irregular form in either direction.
     */
    fun findMatchingEntry(
        candidateWord: String,
        existingEntries: List<WordEntry>,
        dictionaryEngine: DictionaryEngine? = null,
        excludeId: String? = null,
        extraCandidateForms: Collection<String> = emptyList()
    ): WordEntry? {
        val clean = candidateWord.trim().lowercase()
        if (clean.isEmpty() && extraCandidateForms.isEmpty()) return null

        val filtered = if (excludeId == null) existingEntries else existingEntries.filter { it.id != excludeId }
        if (filtered.isEmpty()) return null

        // Fast exact headword check first
        if (clean.isNotEmpty()) {
            filtered.firstOrNull { it.normalizedKey == clean }?.let { return it }
        }

        val formIndex = buildFormIndex(filtered, dictionaryEngine)
        if (clean.isNotEmpty()) {
            formIndex[clean]?.let { return it }
        }

        val candidateKeys = collectCandidateFormKeys(clean, dictionaryEngine, extraCandidateForms)
        for (ck in candidateKeys) {
            formIndex[ck]?.let { return it }
        }
        return null
    }

    /**
     * Scans existing entries and finds pairs that belong to the same word family / inflections / irregular forms.
     * Used during the one-time Wordbook upgrade so users can review & confirm merging duplicate-form entries.
     */
    fun findDuplicateFormConflicts(
        entries: List<WordEntry>,
        dictionaryEngine: DictionaryEngine
    ): List<DuplicateFormConflict> {
        if (entries.size < 2) return emptyList()

        // Sort so richer / shorter base words are preferred as primary
        val scoredOrder = entries.sortedWith(
            compareByDescending<WordEntry> { it.allMeanings.size }
                .thenByDescending { if (it.example.isNotBlank()) 1 else 0 }
                .thenBy { it.displayHeadword.length }
                .thenBy { it.updatedAt }
        )

        val ownerByForm = LinkedHashMap<String, WordEntry>()
        val conflicts = ArrayList<DuplicateFormConflict>()
        val consumedDuplicateIds = HashSet<String>()

        for (entry in scoredOrder) {
            val keys = collectEntryFormKeys(entry, dictionaryEngine)
            var matchedOwner: WordEntry? = null
            var matchedForm = ""

            // Prefer matching via entry's own headword first
            val head = entry.normalizedKey
            val directOwner = ownerByForm[head]
            if (directOwner != null && directOwner.id != entry.id && directOwner.id !in consumedDuplicateIds) {
                matchedOwner = directOwner
                matchedForm = head
            } else {
                for (k in keys) {
                    val owner = ownerByForm[k]
                    if (owner != null && owner.id != entry.id && owner.id !in consumedDuplicateIds) {
                        matchedOwner = owner
                        matchedForm = k
                        break
                    }
                }
            }

            if (matchedOwner != null) {
                consumedDuplicateIds.add(entry.id)
                conflicts.add(
                    DuplicateFormConflict(
                        id = "${matchedOwner.id}__${entry.id}",
                        primaryEntry = matchedOwner,
                        duplicateEntry = entry,
                        matchedForm = matchedForm
                    )
                )
            } else {
                for (k in keys) {
                    if (k !in ownerByForm) {
                        ownerByForm[k] = entry
                    }
                }
            }
        }
        return conflicts
    }

    /**
     * Safely merges [secondary] into [primary], preserving meanings, tags, examples,
     * synonyms, antonyms, prepositions, word forms, and inflections.
     */
    fun mergeEntries(primary: WordEntry, secondary: WordEntry): WordEntry {
        val mergedMeanings = LinkedHashMap<String, String>()
        for (m in primary.allMeanings + secondary.allMeanings) {
            val clean = m.trim()
            if (clean.isNotEmpty()) {
                mergedMeanings.putIfAbsent(clean.lowercase(), clean)
            }
        }
        val finalMeanings = mergedMeanings.values.toList()

        val mergedTags = (primary.tagIds + secondary.tagIds).distinct().ifEmpty { listOf("general") }
        val mergedPreps = (primary.prepositions + secondary.prepositions).distinctBy { it.lowercase() }
        val mergedSyns = (primary.synonyms + secondary.synonyms).distinctBy { it.lowercase() }
        val mergedAnts = (primary.antonyms + secondary.antonyms).distinctBy { it.lowercase() }

        val mergedExample = when {
            primary.example.isNotBlank() && secondary.example.isNotBlank() &&
                !primary.example.trim().equals(secondary.example.trim(), ignoreCase = true) ->
                "${primary.example.trim()}\n${secondary.example.trim()}"
            primary.example.isNotBlank() -> primary.example.trim()
            else -> secondary.example.trim()
        }

        val pf = primary.forms
        val sf = secondary.forms
        val mergedForms = if (pf != null || sf != null) {
            WordForms(
                noun = pf?.noun?.ifBlank { sf?.noun.orEmpty() } ?: sf?.noun.orEmpty(),
                verb = pf?.verb?.ifBlank { sf?.verb.orEmpty() } ?: sf?.verb.orEmpty(),
                adjective = pf?.adjective?.ifBlank { sf?.adjective.orEmpty() } ?: sf?.adjective.orEmpty(),
                adverb = pf?.adverb?.ifBlank { sf?.adverb.orEmpty() } ?: sf?.adverb.orEmpty()
            ).takeIf { it.hasAny }
        } else null

        val pi = primary.inflections
        val si = secondary.inflections
        val mergedInflections = if (pi != null || si != null) {
            InflectedForms(
                plural = pi?.plural?.ifBlank { si?.plural.orEmpty() } ?: si?.plural.orEmpty(),
                thirdPerson = pi?.thirdPerson?.ifBlank { si?.thirdPerson.orEmpty() } ?: si?.thirdPerson.orEmpty(),
                presentParticiple = pi?.presentParticiple?.ifBlank { si?.presentParticiple.orEmpty() } ?: si?.presentParticiple.orEmpty(),
                pastTense = pi?.pastTense?.ifBlank { si?.pastTense.orEmpty() } ?: si?.pastTense.orEmpty(),
                comparative = pi?.comparative?.ifBlank { si?.comparative.orEmpty() } ?: si?.comparative.orEmpty(),
                superlative = pi?.superlative?.ifBlank { si?.superlative.orEmpty() } ?: si?.superlative.orEmpty()
            ).takeIf { it.hasAny }
        } else null

        return primary.copy(
            tagIds = mergedTags,
            forms = mergedForms ?: primary.forms,
            inflections = mergedInflections ?: primary.inflections,
            meaning = finalMeanings.firstOrNull().orEmpty(),
            meanings = finalMeanings,
            prepositions = mergedPreps,
            example = mergedExample,
            synonyms = mergedSyns,
            antonyms = mergedAnts,
            updatedAt = System.currentTimeMillis()
        )
    }
}
