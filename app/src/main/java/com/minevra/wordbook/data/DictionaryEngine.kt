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

        fun pickFirst(list: List<String>): String = list.firstOrNull { has(it) } ?: ""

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
}
