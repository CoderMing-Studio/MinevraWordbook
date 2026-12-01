package com.minevra.wordbook.data

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build

object AiLauncher {

    private val KNOWN_PACKAGES: List<Pair<String, String>> = listOf(
        "com.google.android.apps.bard" to "Gemini",
        "com.anthropic.claude" to "Claude",
        "com.openai.chatgpt" to "ChatGPT",
        "ai.x.grok" to "Grok",
        "ai.mistral.vibe" to "Vibe by Mistral",
        "ai.mistral.chat" to "Mistral",
        "ai.mistral.android" to "Mistral",
        "ai.perplexity.app.android" to "Perplexity",
        "com.deepseek.chat" to "DeepSeek",
        "com.microsoft.copilot" to "Copilot",
        "ai.qwenlm.chat.android" to "Qwen",
        "com.poe.android" to "Poe"
    )

    private val KNOWN_PRIORITY: Map<String, Int> =
        KNOWN_PACKAGES.mapIndexed { index, pair -> pair.first to index }.toMap()

    private val LABEL_MATCHERS: List<Regex> = listOf(
        Regex("\\bgemini\\b", RegexOption.IGNORE_CASE),
        Regex("\\bclaude\\b", RegexOption.IGNORE_CASE),
        Regex("\\bchatgpt\\b", RegexOption.IGNORE_CASE),
        Regex("\\bgrok\\b", RegexOption.IGNORE_CASE),
        Regex("\\bmistral\\b", RegexOption.IGNORE_CASE),
        Regex("\\ble chat\\b", RegexOption.IGNORE_CASE),
        Regex("\\bvibe\\b", RegexOption.IGNORE_CASE),
        Regex("\\bperplexity\\b", RegexOption.IGNORE_CASE),
        Regex("\\bdeepseek\\b", RegexOption.IGNORE_CASE),
        Regex("\\bcopilot\\b", RegexOption.IGNORE_CASE),
        Regex("\\bqwen\\b", RegexOption.IGNORE_CASE),
        Regex("\\bpoe\\b", RegexOption.IGNORE_CASE),
        Regex("\\bkimi\\b", RegexOption.IGNORE_CASE),
        Regex("\\bpocketpal\\b", RegexOption.IGNORE_CASE)
    )

    private val EXCLUDED_KEYWORDS: List<String> = listOf(
        "viber", "vibe music", "vibrat", "wallpaper", "launcher"
    )

    fun detectInstalledAiApps(context: Context): List<InstalledAiApp> {
        val pm = context.packageManager
        val ownPackage = context.packageName

        // 1. Collect packages that accept ACTION_SEND text/plain
        val shareIntent = Intent(Intent.ACTION_SEND).apply { type = "text/plain" }
        val sharePackages = queryActivitiesCompat(pm, shareIntent)
            .mapNotNull { it.activityInfo?.packageName }
            .toSet()

        // 2. Scan launchable apps + known AI packages
        val discovered = LinkedHashMap<String, InstalledAiApp>()

        val mainIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val launcherInfos = queryActivitiesCompat(pm, mainIntent)
        for (ri in launcherInfos) {
            val pkg = ri.activityInfo?.packageName ?: continue
            if (pkg == ownPackage) continue
            val label = ri.loadLabel(pm)?.toString()?.trim().orEmpty()
            val lowerLabel = label.lowercase()
            val lowerPkg = pkg.lowercase()

            if (EXCLUDED_KEYWORDS.any { lowerLabel.contains(it) || lowerPkg.contains(it) }) {
                continue
            }

            val isKnown = KNOWN_PRIORITY.containsKey(pkg)
            val matchesLabel = LABEL_MATCHERS.any { it.containsMatchIn(label) }
            val matchesPkg = lowerPkg.contains("mistral") ||
                lowerPkg.contains("openai") ||
                lowerPkg.contains("anthropic") ||
                lowerPkg.contains("perplexity") ||
                lowerPkg.contains("deepseek") ||
                lowerPkg.contains("grok") ||
                lowerPkg.contains("qwen")

            if (isKnown || matchesLabel || matchesPkg) {
                val cleanName = label.ifBlank {
                    KNOWN_PACKAGES.firstOrNull { it.first == pkg }?.second ?: pkg
                }
                if (!discovered.containsKey(pkg)) {
                    discovered[pkg] = InstalledAiApp(
                        packageName = pkg,
                        displayName = cleanName,
                        supportsDirectShare = pkg in sharePackages
                    )
                }
            }
        }

        // 3. Fallback check for explicitly listed known packages
        for ((pkg, fallbackName) in KNOWN_PACKAGES) {
            if (discovered.containsKey(pkg)) continue
            val launch = pm.getLaunchIntentForPackage(pkg)
            if (launch != null) {
                val appLabel = try {
                    val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        pm.getApplicationInfo(pkg, PackageManager.ApplicationInfoFlags.of(0))
                    } else {
                        @Suppress("DEPRECATION")
                        pm.getApplicationInfo(pkg, 0)
                    }
                    pm.getApplicationLabel(info)?.toString()?.trim().orEmpty()
                } catch (_: Exception) {
                    ""
                }
                discovered[pkg] = InstalledAiApp(
                    packageName = pkg,
                    displayName = appLabel.ifBlank { fallbackName },
                    supportsDirectShare = pkg in sharePackages
                )
            }
        }

        return discovered.values.sortedWith(
            compareBy<InstalledAiApp> { KNOWN_PRIORITY[it.packageName] ?: 999 }
                .thenBy { it.displayName.lowercase() }
        )
    }

    fun copyToClipboard(context: Context, prompt: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        cm.setPrimaryClip(ClipData.newPlainText("Minevra Wordbook Prompt", prompt))
    }

    fun launchAiApp(context: Context, app: InstalledAiApp, prompt: String): String {
        // Always copy first so the user can paste effortlessly even if the app ignores EXTRA_TEXT
        copyToClipboard(context, prompt)

        if (app.supportsDirectShare) {
            try {
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, prompt)
                    setPackage(app.packageName)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(sendIntent)
                return "Prompt copied & sent to ${app.displayName}"
            } catch (_: Exception) {
                // Fall through to launch intent
            }
        }

        return try {
            val launchIntent = context.packageManager.getLaunchIntentForPackage(app.packageName)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launchIntent)
                "Prompt copied — paste in ${app.displayName}"
            } else {
                "Prompt copied to clipboard"
            }
        } catch (_: Exception) {
            "Prompt copied to clipboard"
        }
    }

    fun openSystemShare(context: Context, prompt: String) {
        copyToClipboard(context, prompt)
        try {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, prompt)
            }
            val chooser = Intent.createChooser(sendIntent, "Send prompt to AI app").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (_: Exception) {
        }
    }

    fun buildSingleWordPrompt(entry: WordEntry): String {
        val headword = entry.displayHeadword
        return when (entry.type) {
            EntryType.WORD -> buildString {
                appendLine("Act as an expert English lexicographer and language coach. Respond strictly in clear, natural English.")
                appendLine()
                appendLine("Give me a complete, practical study guide for the English word: \"$headword\"")
                appendLine()
                appendLine("Include:")
                appendLine("1. Core Meaning & Nuance (plain, precise explanation + register/tone: formal, neutral, or informal)")
                appendLine("2. Word Family (Noun, Verb, Adjective, Adverb forms — mark any that do not exist)")
                appendLine("3. Synonyms (5–7 strong synonyms with brief nuance differences)")
                appendLine("4. Antonyms (3–5 accurate opposites)")
                appendLine("5. Common Collocations & Phrases (natural word pairings native speakers use)")
                appendLine("6. Example Sentences (4 natural sentences across everyday and academic/professional contexts)")
                append("7. Common Mistakes & Memory Tip (preposition traps, easily confused words, and a quick way to remember it)")
            }

            EntryType.PHRASAL -> buildString {
                appendLine("Act as an expert English lexicographer and language coach. Respond strictly in clear, natural English.")
                appendLine()
                appendLine("Give me a complete, practical study guide for the English phrasal verb: \"$headword\"")
                appendLine()
                appendLine("Include:")
                appendLine("1. All Common Meanings (ordered from most frequent to less common, with register/tone)")
                appendLine("2. Grammar Pattern (separable, inseparable, or 3-part — show exact object placement with pronouns)")
                appendLine("3. Single-Word Equivalents & Synonyms (formal and informal alternatives)")
                appendLine("4. Antonyms or Opposite Expressions")
                appendLine("5. Example Sentences (4 natural sentences showing how native speakers actually use it)")
                append("6. Common Mistakes & Similar Phrasal Verbs Not to Confuse It With")
            }

            EntryType.IRREGULAR -> buildString {
                val formsSummary = entry.irregular?.let { ir ->
                    listOf(ir.v1, ir.v2, ir.v3).filter { it.isNotBlank() }.joinToString(" / ")
                }.orEmpty().ifBlank { headword }
                appendLine("Act as an expert English lexicographer and language coach. Respond strictly in clear, natural English.")
                appendLine()
                appendLine("Give me a complete, practical study guide for the English irregular verb: \"$formsSummary\"")
                appendLine()
                appendLine("Include:")
                appendLine("1. Exact Verb Forms (V1 Base, V2 Past Simple, V3 Past Participle, plus pronunciation notes if tricky)")
                appendLine("2. Core Meanings & Nuances (literal and figurative uses)")
                appendLine("3. Synonyms & Antonyms")
                appendLine("4. Common Collocations, Idioms & Phrasal Verbs built with this verb")
                appendLine("5. Example Sentences (one natural sentence for V1, one for V2, and one for V3)")
                append("6. Common Learner Mistakes to Avoid")
            }
        }
    }

    fun buildBatchBreakdownPrompt(entries: List<WordEntry>, contextLabel: String? = null): String {
        val listBlock = entries.mapIndexed { idx, e ->
            val extra = when {
                e.type == EntryType.IRREGULAR && e.irregular != null -> {
                    val f = listOf(e.irregular.v1, e.irregular.v2, e.irregular.v3).filter { it.isNotBlank() }.joinToString(" / ")
                    " [irregular verb: $f]"
                }
                e.type == EntryType.PHRASAL -> " [phrasal verb]"
                else -> ""
            }
            "${idx + 1}. ${e.displayHeadword}$extra"
        }.joinToString("\n")

        return buildString {
            appendLine("Act as an expert English vocabulary coach. Respond strictly in clear, natural English.")
            appendLine()
            if (!contextLabel.isNullOrBlank()) {
                appendLine("Here is my vocabulary set ($contextLabel):")
            } else {
                appendLine("Here are my selected English vocabulary items:")
            }
            appendLine(listBlock)
            appendLine()
            appendLine("For EACH item above, provide a clean, structured breakdown:")
            appendLine("- Meaning & register/nuance")
            appendLine("- Word forms (noun / verb / adjective / adverb, or V1–V2–V3 / separable pattern)")
            appendLine("- Key synonyms & antonyms")
            appendLine("- 1–2 common collocations")
            appendLine("- 1 natural example sentence")
            append("Keep each entry crisp, accurate, and easy to review.")
        }
    }

    fun buildBatchParagraphPrompt(entries: List<WordEntry>, contextLabel: String? = null): String {
        val wordsLine = entries.joinToString(", ") { it.displayHeadword }
        return buildString {
            appendLine("Act as an expert English writer and vocabulary coach. Respond strictly in natural, engaging English.")
            appendLine()
            if (!contextLabel.isNullOrBlank()) {
                appendLine("Target vocabulary ($contextLabel): $wordsLine")
            } else {
                appendLine("Target vocabulary: $wordsLine")
            }
            appendLine()
            appendLine("Tasks:")
            appendLine("1. Write one cohesive, natural, well-flowing English paragraph (or short story) that smoothly incorporates EVERY target word or expression above in an authentic context.")
            appendLine("2. Bold each target word/expression where it appears in the paragraph (you may inflect verbs/nouns naturally for grammar).")
            append("3. Below the paragraph, add a brief 1-line contextual gloss for each target item explaining its exact role in the story.")
        }
    }

    private fun queryActivitiesCompat(pm: PackageManager, intent: Intent) =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }
}
