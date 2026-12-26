package com.minevra.wordbook.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class SrsCardState(
    val entryId: String,
    val repetitions: Int = 0,
    val intervalDays: Int = 0,
    val easeFactor: Double = 2.5,
    val nextReviewAt: Long = 0L,
    val lastReviewedAt: Long = 0L,
    val correctCount: Int = 0,
    val wrongCount: Int = 0
) {
    fun isDue(now: Long = System.currentTimeMillis()): Boolean =
        nextReviewAt <= now
}

data class DailyActivity(
    val dateKey: String,
    val dayLabel: String,
    val xp: Int,
    val reviews: Int
)

data class LearnStatsSnapshot(
    val totalXp: Int = 0,
    val todayXp: Int = 0,
    val dailyXpGoal: Int = 50,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val todayReviews: Int = 0,
    val totalReviews: Int = 0,
    val sessionSize: Int = 20, // 10, 15, 20, 30, or 0 (All)
    val weeklyActivity: List<DailyActivity> = emptyList()
)

object LearnProgressStore {

    private const val PREF_NAME = "minevra_wordbook_prefs"
    private const val KEY_KNOWN_IDS = "learn_known_ids_v1"
    private const val KEY_UNKNOWN_IDS = "learn_unknown_ids_v1"
    private const val KEY_SRS_MAP = "learn_srs_map_v1"
    private const val KEY_TOTAL_XP = "learn_total_xp_v1"
    private const val KEY_STREAK_CURRENT = "learn_streak_current_v1"
    private const val KEY_STREAK_BEST = "learn_streak_best_v1"
    private const val KEY_LAST_ACTIVE_DAY = "learn_last_active_day_v1"
    private const val KEY_DAILY_GOAL = "learn_daily_xp_goal_v1"
    private const val KEY_SESSION_SIZE = "learn_session_size_v1"
    private const val KEY_DAILY_LOG = "learn_daily_log_v1"
    private const val KEY_TOTAL_REVIEWS = "learn_total_reviews_v1"
    private const val KEY_LAST_CELEBRATED_STREAK_DAY = "learn_last_celebrated_streak_day_v1"

    private const val DAY_MS = 24L * 60L * 60L * 1000L

    private fun todayKey(now: Long = System.currentTimeMillis()): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(now))

    private fun dayKeyOffset(daysAgo: Int): Pair<String, String> {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        val key = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
        val label = SimpleDateFormat("EEE", Locale.US).format(cal.time).take(2)
        return key to label
    }

    fun loadKnownIds(context: Context): Set<String> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getStringSet(KEY_KNOWN_IDS, emptySet())?.toSet() ?: emptySet()
    }

    fun loadUnknownIds(context: Context): Set<String> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getStringSet(KEY_UNKNOWN_IDS, emptySet())?.toSet() ?: emptySet()
    }

    fun loadSessionSize(context: Context): Int {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(KEY_SESSION_SIZE, 20)
    }

    fun saveSessionSize(context: Context, size: Int) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_SESSION_SIZE, size)
            .apply()
    }

    fun loadDailyXpGoal(context: Context): Int {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(KEY_DAILY_GOAL, 50).coerceIn(10, 500)
    }

    fun saveDailyXpGoal(context: Context, goal: Int) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_DAILY_GOAL, goal.coerceIn(10, 500))
            .apply()
    }

    fun loadSrsMap(context: Context): Map<String, SrsCardState> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_SRS_MAP, null) ?: return emptyMap()
        return try {
            val arr = JSONArray(raw)
            val map = LinkedHashMap<String, SrsCardState>(arr.length())
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val id = o.optString("id", "").trim()
                if (id.isEmpty()) continue
                map[id] = SrsCardState(
                    entryId = id,
                    repetitions = o.optInt("rep", 0),
                    intervalDays = o.optInt("int", 0),
                    easeFactor = o.optDouble("ef", 2.5),
                    nextReviewAt = o.optLong("next", 0L),
                    lastReviewedAt = o.optLong("last", 0L),
                    correctCount = o.optInt("ok", 0),
                    wrongCount = o.optInt("err", 0)
                )
            }
            map
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun saveSrsMap(context: Context, map: Map<String, SrsCardState>) {
        val arr = JSONArray()
        for (s in map.values) {
            arr.put(JSONObject().apply {
                put("id", s.entryId)
                put("rep", s.repetitions)
                put("int", s.intervalDays)
                put("ef", s.easeFactor)
                put("next", s.nextReviewAt)
                put("last", s.lastReviewedAt)
                put("ok", s.correctCount)
                put("err", s.wrongCount)
            })
        }
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SRS_MAP, arr.toString())
            .apply()
    }

    fun getDueEntries(context: Context, entries: List<WordEntry>, now: Long = System.currentTimeMillis()): List<WordEntry> {
        val srs = loadSrsMap(context)
        val unknown = loadUnknownIds(context)
        return entries.filter { e ->
            val st = srs[e.id]
            when {
                e.id in unknown -> true
                st == null -> true
                else -> st.isDue(now)
            }
        }.sortedWith(
            compareBy<WordEntry>(
                { if (it.id in unknown) 0 else 1 },
                { srs[it.id]?.nextReviewAt ?: Long.MAX_VALUE }
            )
        )
    }

    fun recordReview(
        context: Context,
        entryId: String,
        isCorrect: Boolean,
        xpDelta: Int = if (isCorrect) 10 else 2
    ): Pair<Set<String>, Set<String>> {
        val outcome = recordReviewWithOutcome(context, entryId, isCorrect, xpDelta)
        return outcome.knownIds to outcome.unknownIds
    }

    fun recordReviewWithOutcome(
        context: Context,
        entryId: String,
        isCorrect: Boolean,
        xpDelta: Int = if (isCorrect) 10 else 2
    ): ReviewOutcome {
        val now = System.currentTimeMillis()
        val known = if (isCorrect) loadKnownIds(context) + entryId else loadKnownIds(context) - entryId
        val unknown = if (isCorrect) loadUnknownIds(context) - entryId else loadUnknownIds(context) + entryId
        saveKnownUnknown(context, known, unknown)

        // Update SM-2 SRS card state
        val srs = loadSrsMap(context).toMutableMap()
        val prev = srs[entryId] ?: SrsCardState(entryId = entryId)
        val nextState = if (isCorrect) {
            val newRep = prev.repetitions + 1
            val newInterval = when (newRep) {
                1 -> 1
                2 -> 3
                else -> (prev.intervalDays.coerceAtLeast(3) * prev.easeFactor).toInt().coerceIn(4, 180)
            }
            val newEf = (prev.easeFactor + 0.1).coerceIn(1.3, 3.0)
            prev.copy(
                repetitions = newRep,
                intervalDays = newInterval,
                easeFactor = newEf,
                nextReviewAt = now + newInterval * DAY_MS,
                lastReviewedAt = now,
                correctCount = prev.correctCount + 1
            )
        } else {
            val newEf = (prev.easeFactor - 0.2).coerceIn(1.3, 3.0)
            prev.copy(
                repetitions = 0,
                intervalDays = 0,
                easeFactor = newEf,
                nextReviewAt = now,
                lastReviewedAt = now,
                wrongCount = prev.wrongCount + 1
            )
        }
        srs[entryId] = nextState
        saveSrsMap(context, srs)

        // Update XP, Streak & Daily Activity Log
        val (justExtended, streakDays) = awardActivity(context, xpDelta = xpDelta, reviewDelta = 1, now = now)
        return ReviewOutcome(
            knownIds = known,
            unknownIds = unknown,
            streakJustExtended = justExtended,
            newStreakDays = streakDays
        )
    }

    fun comboXpForStreak(comboCount: Int): Int = when {
        comboCount <= 1 -> 10
        comboCount == 2 -> 12
        comboCount == 3 -> 15
        comboCount == 4 -> 20
        else -> 30
    }

    fun awardBonusXp(context: Context, bonusXp: Int) {
        if (bonusXp <= 0) return
        awardActivity(context, xpDelta = bonusXp, reviewDelta = 0)
    }

    fun recordActivityOnly(context: Context, xpDelta: Int, reviewDelta: Int): Pair<Boolean, Int> =
        awardActivity(context, xpDelta = xpDelta, reviewDelta = reviewDelta)

    private fun awardActivity(
        context: Context,
        xpDelta: Int,
        reviewDelta: Int,
        now: Long = System.currentTimeMillis()
    ): Pair<Boolean, Int> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val today = todayKey(now)
        val yesterday = dayKeyOffset(1).first
        val lastActive = prefs.getString(KEY_LAST_ACTIVE_DAY, null)
        val lastCelebrated = prefs.getString(KEY_LAST_CELEBRATED_STREAK_DAY, null)

        val totalXp = prefs.getInt(KEY_TOTAL_XP, 0) + xpDelta
        val totalReviews = prefs.getInt(KEY_TOTAL_REVIEWS, 0) + reviewDelta

        val logObj = try {
            JSONObject(prefs.getString(KEY_DAILY_LOG, "{}") ?: "{}")
        } catch (_: Exception) {
            JSONObject()
        }
        val dayObj = logObj.optJSONObject(today) ?: JSONObject()
        val newTodayReviews = dayObj.optInt("rev", 0) + reviewDelta
        dayObj.put("xp", dayObj.optInt("xp", 0) + xpDelta)
        dayObj.put("rev", newTodayReviews)
        logObj.put(today, dayObj)

        var streak = prefs.getInt(KEY_STREAK_CURRENT, 0)
        var best = prefs.getInt(KEY_STREAK_BEST, 0)
        var updatedLastActive = lastActive
        var streakJustExtended = false
        if (newTodayReviews >= 10 && lastActive != today) {
            streak = if (lastActive == yesterday) streak + 1 else 1
            if (streak > best) best = streak
            updatedLastActive = today
            if (lastCelebrated != today) {
                streakJustExtended = true
            }
        }

        val editor = prefs.edit()
            .putInt(KEY_TOTAL_XP, totalXp)
            .putInt(KEY_TOTAL_REVIEWS, totalReviews)
            .putInt(KEY_STREAK_CURRENT, streak)
            .putInt(KEY_STREAK_BEST, best)
            .putString(KEY_DAILY_LOG, logObj.toString())
        if (updatedLastActive != null) {
            editor.putString(KEY_LAST_ACTIVE_DAY, updatedLastActive)
        }
        if (streakJustExtended) {
            editor.putString(KEY_LAST_CELEBRATED_STREAK_DAY, today)
        }
        editor.apply()
        return streakJustExtended to streak
    }

    fun loadStats(context: Context): LearnStatsSnapshot {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val today = todayKey()
        val yesterday = dayKeyOffset(1).first
        val lastActive = prefs.getString(KEY_LAST_ACTIVE_DAY, null)

        val storedStreak = prefs.getInt(KEY_STREAK_CURRENT, 0)
        val activeStreak = if (lastActive == today || lastActive == yesterday) storedStreak else 0
        val bestStreak = prefs.getInt(KEY_STREAK_BEST, 0).coerceAtLeast(activeStreak)

        val logObj = try {
            JSONObject(prefs.getString(KEY_DAILY_LOG, "{}") ?: "{}")
        } catch (_: Exception) {
            JSONObject()
        }

        val weekly = (6 downTo 0).map { daysAgo ->
            val (key, label) = dayKeyOffset(daysAgo)
            val dObj = logObj.optJSONObject(key)
            DailyActivity(
                dateKey = key,
                dayLabel = label,
                xp = dObj?.optInt("xp", 0) ?: 0,
                reviews = dObj?.optInt("rev", 0) ?: 0
            )
        }

        val todayEntry = weekly.lastOrNull()
        return LearnStatsSnapshot(
            totalXp = prefs.getInt(KEY_TOTAL_XP, 0),
            todayXp = todayEntry?.xp ?: 0,
            dailyXpGoal = loadDailyXpGoal(context),
            currentStreak = activeStreak,
            bestStreak = bestStreak,
            todayReviews = todayEntry?.reviews ?: 0,
            totalReviews = prefs.getInt(KEY_TOTAL_REVIEWS, 0),
            sessionSize = loadSessionSize(context),
            weeklyActivity = weekly
        )
    }

    fun markKnown(context: Context, entryId: String): Pair<Set<String>, Set<String>> =
        recordReview(context, entryId, isCorrect = true)

    fun markUnknown(context: Context, entryId: String): Pair<Set<String>, Set<String>> =
        recordReview(context, entryId, isCorrect = false)

    fun markKnownWithOutcome(context: Context, entryId: String): ReviewOutcome =
        recordReviewWithOutcome(context, entryId, isCorrect = true)

    fun markUnknownWithOutcome(context: Context, entryId: String): ReviewOutcome =
        recordReviewWithOutcome(context, entryId, isCorrect = false)

    fun clearStatus(context: Context, entryId: String): Pair<Set<String>, Set<String>> {
        val known = loadKnownIds(context) - entryId
        val unknown = loadUnknownIds(context) - entryId
        saveKnownUnknown(context, known, unknown)
        return known to unknown
    }

    private fun saveKnownUnknown(context: Context, known: Set<String>, unknown: Set<String>) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putStringSet(KEY_KNOWN_IDS, known)
            .putStringSet(KEY_UNKNOWN_IDS, unknown)
            .apply()
    }

    /**
     * Builds a balanced session deck:
     * - Up to 1/4 from previously wrong/unknown words
     * - Remaining 3/4 from unseen words first, then known words (only falling back to more wrong words if needed)
     * - Avoids immediately repeating words from [excludeIds] whenever fresh words are available
     * - Returns both the shuffled session list and the set of IDs drawn from the wrong-words pool
     */
    fun buildBalancedDeck(
        pool: List<WordEntry>,
        knownIds: Set<String>,
        unknownIds: Set<String>,
        maxCount: Int,
        excludeIds: Set<String> = emptySet(),
        isUnknownOnlyPool: Boolean = false
    ): BalancedDeckResult {
        if (pool.isEmpty()) return BalancedDeckResult(emptyList(), emptySet())
        val limit = if (maxCount <= 0) pool.size else minOf(maxCount, pool.size)

        fun pickFreshFirst(source: List<WordEntry>, count: Int): List<WordEntry> {
            if (count <= 0 || source.isEmpty()) return emptyList()
            val fresh = source.filter { it.id !in excludeIds }.shuffled()
            if (fresh.size >= count) return fresh.take(count)
            val recent = source.filter { it.id in excludeIds }.shuffled()
            return (fresh + recent).take(count)
        }

        if (isUnknownOnlyPool) {
            val picked = pickFreshFirst(pool, limit)
            return BalancedDeckResult(
                entries = picked,
                fromWrongIds = picked.map { it.id }.toSet()
            )
        }

        val wrongPool = pool.filter { it.id in unknownIds }
        val unseenPool = pool.filter { it.id !in unknownIds && it.id !in knownIds }
        val knownPool = pool.filter { it.id in knownIds }

        val wrongQuota = when {
            limit >= 4 -> limit / 4
            limit >= 2 -> 1
            else -> 0
        }

        val pickedWrong = pickFreshFirst(wrongPool, wrongQuota)
        val pickedIds = pickedWrong.mapTo(HashSet()) { it.id }

        val needAfterWrong = (limit - pickedWrong.size).coerceAtLeast(0)
        val pickedUnseen = pickFreshFirst(unseenPool, needAfterWrong)
        pickedUnseen.forEach { pickedIds.add(it.id) }

        val needAfterUnseen = (limit - pickedIds.size).coerceAtLeast(0)
        val pickedKnown = pickFreshFirst(knownPool, needAfterUnseen)
        pickedKnown.forEach { pickedIds.add(it.id) }

        val needFinal = (limit - pickedIds.size).coerceAtLeast(0)
        val remainingWrong = wrongPool.filter { it.id !in pickedIds }
        val extraWrong = pickFreshFirst(remainingWrong, needFinal)

        val wrongChosenIds = (pickedWrong + extraWrong).mapTo(HashSet()) { it.id }
        val combined = (pickedWrong + extraWrong + pickedUnseen + pickedKnown).shuffled()

        return BalancedDeckResult(
            entries = combined,
            fromWrongIds = wrongChosenIds
        )
    }
}

data class BalancedDeckResult(
    val entries: List<WordEntry>,
    val fromWrongIds: Set<String>
)

data class ReviewOutcome(
    val knownIds: Set<String>,
    val unknownIds: Set<String>,
    val streakJustExtended: Boolean,
    val newStreakDays: Int
)

enum class PracticeSkill(val key: String, val label: String) {
    VOCAB("vocab", "Vocabulary"),
    FORMS("forms", "Forms"),
    LISTENING("listening", "Listening"),
    SPELLING("spelling", "Spelling")
}

object SkillProgressStore {
    private const val PREF_NAME = "minevra_wordbook_prefs"

    private fun knownKey(skill: PracticeSkill): String = "learn_skill_known_${skill.key}_v1"
    private fun unknownKey(skill: PracticeSkill): String = "learn_skill_unknown_${skill.key}_v1"

    fun loadKnownIds(context: Context, skill: PracticeSkill): Set<String> {
        if (skill == PracticeSkill.VOCAB) return LearnProgressStore.loadKnownIds(context)
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getStringSet(knownKey(skill), emptySet())?.toSet() ?: emptySet()
    }

    fun loadUnknownIds(context: Context, skill: PracticeSkill): Set<String> {
        if (skill == PracticeSkill.VOCAB) return LearnProgressStore.loadUnknownIds(context)
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getStringSet(unknownKey(skill), emptySet())?.toSet() ?: emptySet()
    }

    fun recordSkillResult(
        context: Context,
        entryId: String,
        skill: PracticeSkill,
        isCorrect: Boolean,
        xpDelta: Int = if (isCorrect) 10 else 2
    ): ReviewOutcome {
        if (skill == PracticeSkill.VOCAB) {
            return LearnProgressStore.recordReviewWithOutcome(context, entryId, isCorrect, xpDelta = xpDelta)
        }
        // Update ONLY this skill's known/unknown sets (do NOT overwrite Vocabulary known/unknown!)
        val prevKnown = loadKnownIds(context, skill)
        val prevUnknown = loadUnknownIds(context, skill)
        val nextKnown = if (isCorrect) prevKnown + entryId else prevKnown - entryId
        val nextUnknown = if (isCorrect) prevUnknown - entryId else prevUnknown + entryId
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putStringSet(knownKey(skill), nextKnown)
            .putStringSet(unknownKey(skill), nextUnknown)
            .apply()

        // Still award XP, daily review count, and daily streak progress
        val (justExtended, streakDays) = LearnProgressStore.recordActivityOnly(
            context = context,
            xpDelta = xpDelta,
            reviewDelta = 1
        )
        return ReviewOutcome(
            knownIds = LearnProgressStore.loadKnownIds(context),
            unknownIds = LearnProgressStore.loadUnknownIds(context),
            streakJustExtended = justExtended,
            newStreakDays = streakDays
        )
    }

    fun clearSkillStatus(context: Context, entryId: String, skill: PracticeSkill) {
        if (skill == PracticeSkill.VOCAB) {
            LearnProgressStore.clearStatus(context, entryId)
            return
        }
        val nextKnown = loadKnownIds(context, skill) - entryId
        val nextUnknown = loadUnknownIds(context, skill) - entryId
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putStringSet(knownKey(skill), nextKnown)
            .putStringSet(unknownKey(skill), nextUnknown)
            .apply()
    }
}

