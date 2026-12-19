// Clean DictionaryEngine (verified escapes)
package com.minevra.wordbook.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.text.NumberFormat
import java.util.Locale

class DictionaryEngine(private val context: Context) {

    companion object {
        private const val DICT_FILE_NAME = "minevra_words_alpha_v1.txt"
        private val DICT_URLS = listOf(
            "https://raw.githubusercontent.com/dwyl/english-words/master/words_alpha.txt",
            "https://cdn.jsdelivr.net/gh/dwyl/english-words@master/words_alpha.txt"
        )
        private val ALPHA_REGEX = Regex("^[a-z]+$")
        private val WORD_REGEX = Regex("^[a-z-]+$")
        private val NOUN_SUFFIX = Regex("(tion|sion|ment|ness|ity|ance|ence|ship|hood|ism|ist|acy|dom|ure)$")
        private val VERB_SUFFIX = Regex("(ize|ise|ify|ate|en)$")
        private val ADJ_SUFFIX = Regex("(able|ible|ful|less|ous|ive|ic|al|ant|ent|ary|ory)$")

        private val STRIP_RULES: List<Pair<Regex, String>> = listOf(
            Regex("iness$") to "y",
            Regex("ily$") to "y",
            Regex("ically$") to "ic",
            Regex("ably$") to "able",
            Regex("ibly$") to "ible",
            Regex("ation$") to "ate",
            Regex("ation$") to "",
            Regex("ition$") to "",
            Regex("ition$") to "e",
            Regex("tion$") to "te",
            Regex("tion$") to "t",
            Regex("sion$") to "de",
            Regex("sion$") to "d",
            Regex("sion$") to "s",
            Regex("ment$") to "",
            Regex("ness$") to "",
            Regex("ity$") to "",
            Regex("ity$") to "e",
            Regex("ance$") to "",
            Regex("ence$") to "",
            Regex("ance$") to "ant",
            Regex("ence$") to "ent",
            Regex("able$") to "",
            Regex("able$") to "e",
            Regex("ible$") to "",
            Regex("ible$") to "e",
            Regex("ful$") to "",
            Regex("less$") to "",
            Regex("ous$") to "",
            Regex("ous$") to "e",
            Regex("ious$") to "y",
            Regex("ive$") to "",
            Regex("ive$") to "e",
            Regex("al$") to "",
            Regex("al$") to "e",
            Regex("ic$") to "",
            Regex("ic$") to "y",
            Regex("ize$") to "",
            Regex("ise$") to "",
            Regex("ify$") to "",
            Regex("ly$") to "",
            Regex("ing$") to "",
            Regex("ing$") to "e",
            Regex("ed$") to "",
            Regex("ed$") to "e",
            Regex("er$") to "",
            Regex("or$") to "",
            Regex("y$") to ""
        )

        private val CORE_SET: HashSet<String> by lazy { HashSet(WordData.CORE_WORDS) }

        private val IRREGULAR_PLURALS: Map<String, String> = mapOf(
            "child" to "children", "person" to "people", "man" to "men", "woman" to "women",
            "tooth" to "teeth", "foot" to "feet", "mouse" to "mice", "goose" to "geese",
            "ox" to "oxen", "leaf" to "leaves", "life" to "lives", "knife" to "knives",
            "wife" to "wives", "wolf" to "wolves", "shelf" to "shelves", "half" to "halves",
            "analysis" to "analyses", "crisis" to "crises", "thesis" to "theses",
            "phenomenon" to "phenomena", "criterion" to "criteria", "datum" to "data",
            "medium" to "media", "focus" to "focuses", "index" to "indices",
            "appendix" to "appendices", "sheep" to "sheep", "deer" to "deer", "fish" to "fish"
        )

        private val IRREGULAR_ADJ: Map<String, Pair<String, String>> = mapOf(
            "good" to ("better" to "best"),
            "well" to ("better" to "best"),
            "bad" to ("worse" to "worst"),
            "far" to ("farther" to "farthest"),
            "little" to ("less" to "least"),
            "much" to ("more" to "most"),
            "many" to ("more" to "most"),
            "old" to ("older" to "oldest")
        )

        private val IRREGULAR_VERB_MAP: Map<String, IrregularVerbItem> by lazy {
            WordData.IRREGULAR_VERBS.associateBy { it.v1.lowercase() }
        }
    }

    @Volatile
    private var sortedWords: List<String> = WordData.CORE_WORDS

    @Volatile
    private var wordSet: HashSet<String> = HashSet(WordData.CORE_WORDS)

    @Volatile
    var isFullDictionary: Boolean = false
        private set

    val wordCount: Int
        get() = sortedWords.size

    fun containsWord(word: String): Boolean = wordSet.contains(word.trim().lowercase())

    private val dictFile: File
        get() = File(context.filesDir, DICT_FILE_NAME)

    fun hasCachedDictionary(): Boolean = dictFile.exists() && dictFile.length() > 1000L

    suspend fun loadCachedDictionary(): Boolean = withContext(Dispatchers.IO) {
        if (!hasCachedDictionary()) return@withContext false
        try {
            val lines = dictFile.readLines(Charsets.UTF_8).filter { it.isNotEmpty() }
            if (lines.size < 100) return@withContext false
            sortedWords = lines
            wordSet = HashSet(lines)
            isFullDictionary = lines.size > 50_000
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun saveCoreDictionary() = withContext(Dispatchers.IO) {
        val core = WordData.CORE_WORDS
        try {
            dictFile.writeText(core.joinToString("\n"), Charsets.UTF_8)
        } catch (_: Exception) {
        }
        sortedWords = core
        wordSet = HashSet(core)
        isFullDictionary = false
    }

    suspend fun downloadFullDictionary(
        onProgress: (Float, String, String) -> Unit
    ): Boolean = withContext(Dispatchers.IO) {
        withContext(Dispatchers.Main) {
            onProgress(0.04f, "Downloading dictionary...", "4%")
        }

        for (urlStr in DICT_URLS) {
            var conn: HttpURLConnection? = null
            try {
                val url = URL(urlStr)
                conn = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 15_000
                    readTimeout = 30_000
                    requestMethod = "GET"
                    setRequestProperty("User-Agent", "MinevraWordbook/1.0")
                }
                if (conn.responseCode !in 200..299) {
                    conn.disconnect()
                    continue
                }

                val expectedBytes = conn.contentLengthLong.takeIf { it > 0L } ?: 4_234_917L
                val rawBytes = ByteArrayOutputStream(expectedBytes.toInt().coerceAtMost(6_000_000))
                val buffer = ByteArray(16_384)
                var received = 0L
                var lastPct = 4

                BufferedInputStream(conn.inputStream).use { input ->
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        rawBytes.write(buffer, 0, read)
                        received += read
                        val pct = ((received.toFloat() / expectedBytes.toFloat()) * 84f).toInt().coerceIn(6, 88)
                        if (pct != lastPct) {
                            lastPct = pct
                            val mb = String.format(Locale.US, "%.1f", received / 1_048_576f)
                            withContext(Dispatchers.Main) {
                                onProgress(pct / 100f, "Downloading ($mb MB)...", "$pct%")
                            }
                        }
                    }
                }

                withContext(Dispatchers.Main) {
                    onProgress(0.92f, "Indexing 370,000+ words offline...", "92%")
                }

                val rawText = rawBytes.toString(Charsets.UTF_8.name())
                val cleaned = rawText
                    .replace("\r", "")
                    .split('\n')
                    .asSequence()
                    .map { it.trim().lowercase() }
                    .filter { it.length >= 2 && ALPHA_REGEX.matches(it) }
                    .toMutableList()
                    .apply { sort() }

                val tempFile = File(context.filesDir, "$DICT_FILE_NAME.tmp")
                tempFile.writeText(cleaned.joinToString("\n"), Charsets.UTF_8)
                if (dictFile.exists()) dictFile.delete()
                tempFile.renameTo(dictFile)

                sortedWords = cleaned
                wordSet = HashSet(cleaned)
                isFullDictionary = cleaned.size > 50_000

                withContext(Dispatchers.Main) {
                    onProgress(
                        1f,
                        "${NumberFormat.getIntegerInstance().format(cleaned.size)} words ready offline",
                        "100%"
                    )
                }
                return@withContext true
            } catch (_: Exception) {
                // Try next mirror
            } finally {
                conn?.disconnect()
            }
        }
        false
    }

    fun searchPrefix(
        prefix: String,
        limit: Int = 8,
        exclude: Set<String> = emptySet()
    ): List<String> {
        val p = prefix.trim().lowercase()
        if (p.isEmpty()) return emptyList()
        val list = sortedWords
        var lo = 0
        var hi = list.size
        while (lo < hi) {
            val mid = (lo + hi) ushr 1
            if (list[mid] < p) lo = mid + 1 else hi = mid
        }
        val out = ArrayList<String>(limit)
        var i = lo
        while (i < list.size && out.size < limit) {
            val w = list[i]
            if (!w.startsWith(p)) break
            if (w !in exclude) out.add(w)
            i++
        }
        return out
    }

    fun extractWordForms(rawWord: String): Pair<WordForms, Boolean> {
        val w = rawWord.trim().lowercase()
        if (w.isEmpty() || !WORD_REGEX.matches(w)) {
            return WordForms() to false
        }

        // 1. Direct curated word family lookup
        WordData.FAMILY_INDEX[w]?.let { fam ->
            return fam to true
        }

        // 2. Morphological derivation verified against the offline dictionary
        val set = wordSet
        fun has(c: String): Boolean = c.length >= 2 && set.contains(c)

        val stems = LinkedHashSet<String>()
        stems.add(w)
        for ((regex, rep) in STRIP_RULES) {
            if (regex.containsMatchIn(w)) {
                val cand = regex.replace(w, rep)
                if (cand.length >= 3) {
                    stems.add(cand)
                    if (!cand.endsWith("e")) stems.add(cand + "e")
                    if (cand.endsWith("e")) stems.add(cand.dropLast(1))
                }
            }
        }

        val nounCands = ArrayList<String>()
        val verbCands = ArrayList<String>()
        val adjCands = ArrayList<String>()
        val advCands = ArrayList<String>()

        if (NOUN_SUFFIX.containsMatchIn(w)) nounCands.add(w)
        if (VERB_SUFFIX.containsMatchIn(w)) verbCands.add(w)
        if (ADJ_SUFFIX.containsMatchIn(w)) adjCands.add(w)
        if (w.endsWith("ly") && w.length > 4) advCands.add(w)

        for (s in stems) {
            val noE = if (s.endsWith("e")) s.dropLast(1) else s
            val yToI = if (s.endsWith("y")) s.dropLast(1) + "i" else s

            nounCands.addAll(
                listOf(
                    noE + "ation", noE + "tion", noE + "sion", s + "ment",
                    yToI + "ness", noE + "ity", noE + "ance", noE + "ence",
                    noE + "er", noE + "or", s + "cy", s + "ism"
                )
            )
            verbCands.addAll(
                listOf(s, noE + "e", noE + "ize", noE + "ify", noE + "ate", s + "en")
            )
            adjCands.addAll(
                listOf(
                    noE + "ive", noE + "able", noE + "ible", yToI + "ful",
                    s + "less", noE + "ous", noE + "ious", noE + "al",
                    noE + "ic", noE + "ant", noE + "ent", s + "y"
                )
            )
            if (s.endsWith("y") && s.length > 3) advCands.add(s.dropLast(1) + "ily")
            if (s.endsWith("le") && s.length > 3) advCands.add(s.dropLast(1) + "y")
            if (s.endsWith("ic")) advCands.add(s + "ally")
            advCands.add(s + "ly")
        }

        fun pickFirst(list: List<String>): String {
            val valid = list.distinct().filter { has(it) }
            if (valid.isEmpty()) return ""
            // Prioritize: 1) exact input word if present, 2) common CORE_WORDS, 3) shorter/cleaner standard form
            return valid.minWithOrNull(
                compareBy<String>(
                    { if (it == w) 0 else 1 },
                    { if (it in CORE_SET) 0 else 1 },
                    { if (it in WordData.FAMILY_INDEX) 0 else 1 },
                    { it.length }
                )
            ) ?: valid.first()
        }

        var finalN = pickFirst(nounCands)
        val finalAdj = pickFirst(adjCands)
        if (finalAdj.isNotEmpty()) {
            val derivedAdv = when {
                finalAdj.endsWith("ic") -> finalAdj + "ally"
                finalAdj.endsWith("le") -> finalAdj.dropLast(1) + "y"
                finalAdj.endsWith("y") -> finalAdj.dropLast(1) + "ily"
                else -> finalAdj + "ly"
            }
            advCands.add(0, derivedAdv)
        }

        var finalV = pickFirst(verbCands.filter { c ->
            c != finalN || has(c + "ing") || has(c.removeSuffix("e") + "ing")
        })
        if (finalV.isEmpty()) finalV = pickFirst(verbCands)
        val finalAdv = pickFirst(advCands.filter { it != finalAdj })

        if (finalN.isEmpty() && finalV.isEmpty() && finalAdj.isEmpty() && finalAdv.isEmpty() && has(w)) {
            if (has(w + "ing") || has(w.removeSuffix("e") + "ing")) finalV = w else finalN = w
        }

        val forms = WordForms(finalN, finalV, finalAdj, finalAdv)
        return forms to forms.hasAny
    }

    fun extractInflections(rawWord: String, forms: WordForms? = null): InflectedForms {
        val w = rawWord.trim().lowercase()
        if (w.isEmpty() || !WORD_REGEX.matches(w)) return InflectedForms()

        val set = wordSet
        fun has(c: String): Boolean = c.length >= 2 && set.contains(c)
        fun firstWord(raw: String?): String =
            raw.orEmpty().split(',').firstOrNull()?.trim()?.lowercase().orEmpty()

        val resolvedForms = forms ?: extractWordForms(w).first
        val nounBase = firstWord(resolvedForms.noun).ifEmpty { if (firstWord(resolvedForms.verb).isEmpty() && firstWord(resolvedForms.adjective).isEmpty()) w else "" }
        val verbBase = firstWord(resolvedForms.verb).ifEmpty {
            if (IRREGULAR_VERB_MAP.containsKey(w) || has(w + "ing") || (w.endsWith("e") && has(w.dropLast(1) + "ing"))) w else ""
        }
        val adjBase = firstWord(resolvedForms.adjective).ifEmpty {
            if (IRREGULAR_ADJ.containsKey(w)) w else ""
        }

        val plural = if (nounBase.isNotEmpty()) derivePlural(nounBase, ::has) else ""
        val thirdPerson = if (verbBase.isNotEmpty()) deriveThirdPerson(verbBase, ::has) else ""
        val presentParticiple = if (verbBase.isNotEmpty()) derivePresentParticiple(verbBase, ::has) else ""
        val pastTense = if (verbBase.isNotEmpty()) derivePastTense(verbBase, ::has) else ""
        val (comp, sup) = if (adjBase.isNotEmpty()) deriveAdjectiveDegrees(adjBase, ::has) else ("" to "")

        return InflectedForms(
            plural = plural,
            thirdPerson = thirdPerson,
            presentParticiple = presentParticiple,
            pastTense = pastTense,
            comparative = comp,
            superlative = sup
        )
    }

    private fun isConsonant(ch: Char): Boolean = ch in 'a'..'z' && ch !in "aeiou"

    private fun shouldDoubleFinalConsonant(w: String): Boolean {
        if (w.length < 3) return false
        val last = w.last()
        if (!isConsonant(last) || last in "wxy") return false
        val prev = w[w.length - 2]
        val prev2 = w[w.length - 3]
        return prev in "aeiou" && isConsonant(prev2) && w.length <= 6
    }

    private fun derivePlural(noun: String, has: (String) -> Boolean): String {
        IRREGULAR_PLURALS[noun]?.let { return it }
        if (noun.endsWith("ness") || noun.endsWith("ity") || noun.endsWith("ism")) {
            val cand = if (noun.endsWith("y")) noun.dropLast(1) + "ies" else noun + "s"
            return if (has(cand)) cand else ""
        }
        val cands = buildList {
            if (noun.endsWith("y") && noun.length >= 3 && isConsonant(noun[noun.length - 2])) {
                add(noun.dropLast(1) + "ies")
            }
            if (noun.endsWith("s") || noun.endsWith("x") || noun.endsWith("z") || noun.endsWith("ch") || noun.endsWith("sh")) {
                add(noun + "es")
            }
            if (noun.endsWith("o") && noun.length >= 3 && isConsonant(noun[noun.length - 2])) {
                add(noun + "es")
            }
            add(noun + "s")
        }
        return cands.firstOrNull { has(it) } ?: cands.firstOrNull().orEmpty()
    }

    private fun deriveThirdPerson(verb: String, has: (String) -> Boolean): String {
        if (verb == "be") return "is"
        if (verb == "have") return "has"
        if (verb == "do") return "does"
        if (verb == "go") return "goes"
        val cands = buildList {
            if (verb.endsWith("y") && verb.length >= 3 && isConsonant(verb[verb.length - 2])) {
                add(verb.dropLast(1) + "ies")
            }
            if (verb.endsWith("s") || verb.endsWith("x") || verb.endsWith("z") || verb.endsWith("ch") || verb.endsWith("sh") || verb.endsWith("o")) {
                add(verb + "es")
            }
            add(verb + "s")
        }
        return cands.firstOrNull { has(it) } ?: cands.firstOrNull().orEmpty()
    }

    private fun derivePresentParticiple(verb: String, has: (String) -> Boolean): String {
        if (verb == "be") return "being"
        val cands = buildList {
            if (verb.endsWith("ie") && verb.length >= 3) {
                add(verb.dropLast(2) + "ying")
            }
            if (verb.endsWith("e") && !verb.endsWith("ee") && !verb.endsWith("ye") && !verb.endsWith("oe") && verb.length >= 3) {
                add(verb.dropLast(1) + "ing")
            }
            if (shouldDoubleFinalConsonant(verb)) {
                add(verb + verb.last() + "ing")
            }
            add(verb + "ing")
        }
        return cands.firstOrNull { has(it) } ?: cands.firstOrNull().orEmpty()
    }

    private fun derivePastTense(verb: String, has: (String) -> Boolean): String {
        IRREGULAR_VERB_MAP[verb]?.let { iv ->
            return iv.v2.substringBefore("/").trim()
        }
        val cands = buildList {
            if (verb.endsWith("e")) {
                add(verb + "d")
            }
            if (verb.endsWith("y") && verb.length >= 3 && isConsonant(verb[verb.length - 2])) {
                add(verb.dropLast(1) + "ied")
            }
            if (shouldDoubleFinalConsonant(verb)) {
                add(verb + verb.last() + "ed")
            }
            add(verb + "ed")
        }
        return cands.firstOrNull { has(it) } ?: cands.firstOrNull().orEmpty()
    }

    private fun deriveAdjectiveDegrees(adj: String, has: (String) -> Boolean): Pair<String, String> {
        IRREGULAR_ADJ[adj]?.let { return it }
        // Only generate -er / -est for short adjectives or dictionary-verified forms
        val compCands = buildList {
            if (adj.endsWith("e")) add(adj + "r")
            if (adj.endsWith("y") && adj.length >= 3 && isConsonant(adj[adj.length - 2])) {
                add(adj.dropLast(1) + "ier")
            }
            if (shouldDoubleFinalConsonant(adj)) add(adj + adj.last() + "er")
            add(adj + "er")
        }
        val supCands = buildList {
            if (adj.endsWith("e")) add(adj + "st")
            if (adj.endsWith("y") && adj.length >= 3 && isConsonant(adj[adj.length - 2])) {
                add(adj.dropLast(1) + "iest")
            }
            if (shouldDoubleFinalConsonant(adj)) add(adj + adj.last() + "est")
            add(adj + "est")
        }
        val comp = compCands.firstOrNull { has(it) }.orEmpty()
        val sup = supCands.firstOrNull { has(it) }.orEmpty()
        return comp to sup
    }
}
