package com.minevra.wordbook.data

import android.content.Context

data class UserProfile(
    val name: String = "Learner",
    val iconId: String = "book",
    val onboardingDone: Boolean = false
)

data class ChangelogEntry(
    val version: String,
    val date: String,
    val highlights: List<String>
)

object AppMetadata {
    const val APP_FULL_NAME = "Minevra Wordbook"
    const val DEVELOPER = "CoderMing"
    const val WEBSITE_URL = "https://www.coderming.com/"
    const val GITHUB_REPO_URL = "https://github.com/CoderMing-Studio/MinevraWordbook"
    const val GITHUB_ISSUES_URL = "https://github.com/CoderMing-Studio/MinevraWordbook/issues"
    const val CURRENT_VERSION = "1.5.0"

    val CHANGELOG: List<ChangelogEntry> = listOf(
        ChangelogEntry(
            version = "1.5.0",
            date = "December 2026",
            highlights = listOf(
                "Replaced Word Lists with the brand-new interactive Learn Courses hub featuring 5 sections, 24 richly illustrated horizontal category banners, 127 complete topics, and ~2,500 curated words from A0 to C2.",
                "Added 600+ handcrafted, colorful filled vector word illustrations with dedicated visual drills (Picture → Word, Word → 2×2 Picture Grid, and Picture → Spell) and spoiler-free Intro cards.",
                "Upgraded lessons to introduce all 5 words first and then smart-shuffle active exercises (Contextual Cloze, Reverse Definition, Collocation Matching, Word Formation, and Odd One Out / Shades of Meaning) with zero back-to-back word repeats.",
                "Words already in your Wordbook are highlighted in green (and still practiced), while new words appear in purple and are automatically added & enriched into your Wordbook when you finish a lesson.",
                "Upgraded answer sound effects to preloaded zero-latency SoundPool audio so correct and wrong chimes never drop out during practice or TTS playback.",
                "Eliminated card/question load jitter and post-render re-alignment jumps across Dynamic Cards, Filling Blanks, and Correct Forms."
            )
        ),
        ChangelogEntry(
            version = "1.4.3",
            date = "December 2026",
            highlights = listOf(
                "Added per-letter Spelling & Listening typing boxes with automatic spaces and pre-filled hyphens—plus a toggle in Settings → Preferences to switch back to classic free-text mode anytime.",
                "Added animated answer feedback on letter boxes: green sequential wave bounce on correct answers, yellow shake on 1–2 letter typos ('Almost!'), and red shake on wrong answers.",
                "Added 'Almost!' (yellow) evaluation for 1–2 letter typos: awards reduced XP (+5 XP), preserves your combo streak, and still adds the word to Review.",
                "Upgraded Hints with a per-word limit (up to 3 random letter reveals) and a -3 XP deduction per hint used.",
                "Added scaling Combo XP across all practice modes: +10 → +12 → +15 → +20 → +30 XP as your streak grows."
            )
        ),
        ChangelogEntry(
            version = "1.4.2",
            date = "December 2026",
            highlights = listOf(
                "Smaller, finer snowflakes that gently swirl and react as you move your finger across the screen.",
                "Automatic Winter Night + Snow default theme during winter months (Dec–Feb) for new users who haven't chosen a custom theme.",
                "Separated Mastery tracking into 4 independent skills: Vocabulary, Forms, Listening, and Spelling—so passing Listening or Spelling won't mark a word as known in Vocabulary.",
                "Clearer Listening audio with automatic high-quality offline en-US voice selection, simple Slow & Normal buttons, and a 'Hear in Sentence' button when an example exists.",
                "Spacing & hyphen tolerance in Spelling and Listening typing (e.g., 'mega city' is automatically accepted and corrected to 'megacity').",
                "Removed deck selection screen from practice modes so drills launch immediately, with a cleaner 'Next Words' flow at the end.",
                "Fixed Check Answers and Keyboard layout jump after tapping Next Word, and highlighted target words in purple inside practice example sentences."
            )
        ),
        ChangelogEntry(
            version = "1.4.1",
            date = "December 2026",
            highlights = listOf(
                "Redesigned snow accumulation into lush, pillowy snow drifts that hug rounded card & dock corners (removing flat white lines) with cleaner snowfall.",
                "Fixed + New Word floating dock alignment when a Snow theme is active.",
                "Fixed correct/wrong practice sound effects by routing audio through the Media/Game stream so chimes play reliably even when ringtone is muted."
            )
        ),
        ChangelogEntry(
            version = "1.4.0",
            date = "December 2026",
            highlights = listOf(
                "Added two dynamic snow themes (Frost Snow & Winter Night) with full-app snowfall, snowflake theme icons, and finger-swipeable snow accumulation on menus and docks.",
                "Added animated fiery Daily Streak celebration screen (auto-opens when your daily streak extends and accessible anytime from the Learn flame badge) plus live in-session combo streak badges.",
                "Added pleasant correct/wrong sound effects across all practice modes with a toggle in Settings → Preferences.",
                "Upgraded session decks to a balanced 1/4 wrong-words & 3/4 new-words mix with a 'From Wrong Words' review badge and dynamic Next Words button.",
                "Fixed Dynamic Cards expand/collapse stutter for smooth 60fps transitions.",
                "Added full word-family, inflection, and irregular form duplicate detection across New Word, Bulk Extract, and Vocabulary Lists.",
                "Added Wordbook format versioning with a one-time interactive Upgrade & Duplicate Merge sheet (fixing recurring inflection banners).",
                "Added automatic daily Wordbook backups (up to 5 snapshots) with a green/red diff comparison screen before restoring.",
                "Reorganized Settings: cleaned up Preferences, moved Offline Dictionary & Tags to Data, and added a dedicated Tags management screen."
            )
        ),
        ChangelogEntry(
            version = "1.3.1",
            date = "December 2026",
            highlights = listOf(
                "Removed Burgundy theme and Learn background glow for a cleaner, calmer look.",
                "Added separate Serif Headword Font selector and animated collapsible font pickers in Appearance.",
                "Added smooth horizontal morph transition between Minevra Wordbook and Minevra Learn headers.",
                "Updated daily streak to require 10 reviewed words per day and added optional one-tap Word Improvements for existing entries.",
                "Upgraded QWERTY keyboard with spring scale-up key press feedback and subtle letter highlights for the active word.",
                "Upgraded Listening mode with speed controls (0.7x–1.2x), similar-word choices, and animated +10 XP popups."
            )
        ),
        ChangelogEntry(
            version = "1.3.0",
            date = "December 2026",
            highlights = listOf(
                "Added 5 themes: Pure White, Warm Paper, Dark, Coral Pink, and Burgundy (moved theme selection to Settings → Appearance).",
                "Added accessibility font size slider (-1, Default, +1, +2) and bundled offline fonts (Default, Lato, Noto Sans, Noto Serif, Mono).",
                "Added 30-day Trash Bin under Settings → Data with restore and permanent delete.",
                "Added smooth theme-matched glow transition when swiping into the Learn page.",
                "Upgraded DictionaryEngine to prioritize common forms and auto-generate editable inflections (plural, -s, -ing, -ed, -er/-est).",
                "Added SM-2 Spaced Repetition (SRS), XP points, daily streak, 7-day statistics chart, and customizable session sizes.",
                "Consolidated all 5 practice modes under Practise including new Listening (mixed) and Spelling modes with a themed QWERTY keyboard.",
                "Redesigned Learn page with a bento dashboard, Today's Review (SRS) card, and daily study reminder notifications."
            )
        ),
        ChangelogEntry(
            version = "1.2.2",
            date = "December 2026",
            highlights = listOf(
                "Placed the 2-dot page indicator below the New Word dock and anchored the dock inside Wordbook so it slides smoothly with the page.",
                "Replaced gray press ripple on Dynamic Cards with a subtle spring scale-up animation.",
                "Fixed tap-to-reveal expand/collapse consistency on Dynamic Cards."
            )
        ),
        ChangelogEntry(
            version = "1.2.1",
            date = "December 2026",
            highlights = listOf(
                "Docked the New Word bar inside Wordbook so it slides smoothly with the page.",
                "Moved the 2-dot page indicator below the dock with a stationary liquid-glide transition.",
                "Upgraded Learn page with a blue-purple glowing background and a liquid-glass cursive header.",
                "Added smart 20-word Dynamic Cards sessions prioritizing unknown and unseen words with smooth card entrance animations.",
                "Added dynamic green/red feedback panels and fluid spring animations to Filling Blanks and Correct Forms."
            )
        ),
        ChangelogEntry(
            version = "1.2.0",
            date = "December 2026",
            highlights = listOf(
                "Added swipe-to-open Learn page with vibrant animated cards and frosted LEARN header.",
                "Moved Vocabulary Lists inside the Learn page while keeping Wordbook unchanged.",
                "Added Dynamic Cards with tap-to-reveal details, swipe right (Known) / left (Unknown), and Known & Unknown tracker.",
                "Added Practise modes: Filling Blanks with smart distractors and drag-and-drop Correct Forms matching."
            )
        ),
        ChangelogEntry(
            version = "1.1.0",
            date = "December 2026",
            highlights = listOf(
                "Added Prepositions field, multiple meanings, and multi-form support (e.g. satisfied, satisfying).",
                "Added one-tap online dictionary auto-fill and Search Web button in word preview.",
                "Added Import Center with recent uploads history, pre-import preview, and selective example updates.",
                "Added categorized GitHub Vocabulary Lists page with 2-dot switcher above the floating dock.",
                "Redesigned Settings, Support, About, and first-launch Profile setup screens."
            )
        ),
        ChangelogEntry(
            version = "1.0.0",
            date = "November 2026",
            highlights = listOf(
                "Initial native Jetpack Compose release of Minevra Wordbook.",
                "370,000+ offline English dictionary with automatic word-form detection.",
                "Multi-tag filtering, AI prompt launcher, bulk text extraction, and Markdown/JSON backup."
            )
        )
    )
}

object UserProfileStore {
    private const val PREF_NAME = "minevra_wordbook_prefs"
    private const val KEY_USER_NAME = "user_name_v1"
    private const val KEY_USER_ICON = "user_icon_v1"
    private const val KEY_ONBOARDING_DONE = "profile_onboarding_done_v1"

    fun load(context: Context): UserProfile {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return UserProfile(
            name = prefs.getString(KEY_USER_NAME, "Learner").orEmpty().ifBlank { "Learner" },
            iconId = prefs.getString(KEY_USER_ICON, "book").orEmpty().ifBlank { "book" },
            onboardingDone = prefs.getBoolean(KEY_ONBOARDING_DONE, false)
        )
    }

    fun save(context: Context, profile: UserProfile) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_USER_NAME, profile.name.trim().ifBlank { "Learner" })
            .putString(KEY_USER_ICON, profile.iconId)
            .putBoolean(KEY_ONBOARDING_DONE, profile.onboardingDone)
            .apply()
    }
}
