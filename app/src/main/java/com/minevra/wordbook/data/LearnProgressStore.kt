package com.minevra.wordbook.data

import android.content.Context

object LearnProgressStore {

    private const val PREF_NAME = "minevra_wordbook_prefs"
    private const val KEY_KNOWN_IDS = "learn_known_ids_v1"
    private const val KEY_UNKNOWN_IDS = "learn_unknown_ids_v1"

    fun loadKnownIds(context: Context): Set<String> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getStringSet(KEY_KNOWN_IDS, emptySet())?.toSet() ?: emptySet()
    }

    fun loadUnknownIds(context: Context): Set<String> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getStringSet(KEY_UNKNOWN_IDS, emptySet())?.toSet() ?: emptySet()
    }

    fun markKnown(context: Context, entryId: String): Pair<Set<String>, Set<String>> {
        val known = loadKnownIds(context) + entryId
        val unknown = loadUnknownIds(context) - entryId
        save(context, known, unknown)
        return known to unknown
    }

    fun markUnknown(context: Context, entryId: String): Pair<Set<String>, Set<String>> {
        val known = loadKnownIds(context) - entryId
        val unknown = loadUnknownIds(context) + entryId
        save(context, known, unknown)
        return known to unknown
    }

    fun clearStatus(context: Context, entryId: String): Pair<Set<String>, Set<String>> {
        val known = loadKnownIds(context) - entryId
        val unknown = loadUnknownIds(context) - entryId
        save(context, known, unknown)
        return known to unknown
    }

    private fun save(context: Context, known: Set<String>, unknown: Set<String>) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putStringSet(KEY_KNOWN_IDS, known)
            .putStringSet(KEY_UNKNOWN_IDS, unknown)
            .apply()
    }
}
