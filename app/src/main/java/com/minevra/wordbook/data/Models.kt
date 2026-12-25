package com.minevra.wordbook.data

enum class EntryType(val key: String, val label: String, val badge: String) {
    WORD("word", "Word", "WORD"),
    PHRASAL("phrasal", "Phrasal Verb", "PHRASAL"),
    IRREGULAR("irregular", "Irregular Verb", "IRREGULAR");

    companion object {
        fun fromKey(key: String?): EntryType =
            entries.firstOrNull { it.key == key } ?: WORD
    }
}

enum class SortMode(val label: String, val subtitle: String) {
    NEWEST("Newest First", "Recently added or updated on top"),
    ALPHA_ASC("A to Z", "Alphabetical ascending"),
    ALPHA_DESC("Z to A", "Alphabetical descending"),
    SHUFFLE("Shuffle", "Randomized order for active review")
}

enum class AiBatchMode(val title: String, val description: String) {
    WORD_BY_WORD(
        "Word-by-Word Breakdown",
        "Get meanings, word forms, synonyms, antonyms, collocations, and examples for each word."
    ),
    PARAGRAPH(
        "Unified Context Paragraph",
        "Write one natural English paragraph using all selected words together in context."
    )
}

data class InstalledAiApp(
    val packageName: String,
    val displayName: String,
    val supportsDirectShare: Boolean
)

data class ExtractedWordCandidate(
    val word: String,
    val frequency: Int,
    val alreadySaved: Boolean,
    val inDictionary: Boolean,
    val matchedExistingWord: String? = null
)

data class IncomingTextRequest(
    val id: Long,
    val text: String,
    val isBulk: Boolean
)

data class WordForms(
    val noun: String = "",
    val verb: String = "",
    val adjective: String = "",
    val adverb: String = ""
) {
    val hasAny: Boolean
        get() = noun.isNotBlank() || verb.isNotBlank() || adjective.isNotBlank() || adverb.isNotBlank()

    companion object {
        fun splitValues(raw: String): List<String> =
            raw.split(',').map { it.trim() }.filter { it.isNotEmpty() }
    }
}

data class InflectedForms(
    val plural: String = "",
    val thirdPerson: String = "",
    val presentParticiple: String = "",
    val pastTense: String = "",
    val comparative: String = "",
    val superlative: String = ""
) {
    val hasAny: Boolean
        get() = plural.isNotBlank() ||
            thirdPerson.isNotBlank() ||
            presentParticiple.isNotBlank() ||
            pastTense.isNotBlank() ||
            comparative.isNotBlank() ||
            superlative.isNotBlank()
}

data class IrregularForms(
    val v1: String = "",
    val v2: String = "",
    val v3: String = ""
)

data class TagItem(
    val id: String,
    val name: String,
    val builtin: Boolean = false
)

data class WordEntry(
    val id: String,
    val type: EntryType = EntryType.WORD,
    val tagIds: List<String> = listOf("general"),
    val word: String,
    val forms: WordForms? = null,
    val inflections: InflectedForms? = null,
    val phrasalTag: String = "",
    val irregular: IrregularForms? = null,
    val meaning: String = "",
    val meanings: List<String> = emptyList(),
    val prepositions: List<String> = emptyList(),
    val example: String = "",
    val synonyms: List<String> = emptyList(),
    val antonyms: List<String> = emptyList(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val displayHeadword: String
        get() = if (type == EntryType.IRREGULAR && irregular != null) {
            irregular.v1.ifBlank { word }
        } else {
            word
        }

    val normalizedKey: String
        get() = displayHeadword.trim().lowercase()

    val allMeanings: List<String>
        get() = when {
            meanings.isNotEmpty() -> meanings.map { it.trim() }.filter { it.isNotEmpty() }
            meaning.isNotBlank() -> listOf(meaning.trim())
            else -> emptyList()
        }

    val primaryMeaning: String
        get() = allMeanings.firstOrNull().orEmpty()
}

data class PhrasalVerbItem(
    val phrase: String,
    val pattern: String
)

data class IrregularVerbItem(
    val v1: String,
    val v2: String,
    val v3: String
)

data class SetupUiState(
    val visible: Boolean = true,
    val progress: Float = 0f,
    val statusText: String = "Connecting...",
    val percentText: String = "0%",
    val subtitleText: String = "Downloading the full 370,000+ word English dictionary for instant offline suggestions and word-form detection. This happens only once.",
    val showErrorActions: Boolean = false
)
