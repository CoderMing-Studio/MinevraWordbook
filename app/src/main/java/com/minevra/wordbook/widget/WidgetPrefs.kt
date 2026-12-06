package com.minevra.wordbook.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent

object WidgetPrefs {
    private const val PREFS = "minevra_widget_prefs"

    fun isDark(context: Context, widgetId: Int): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean("dark_$widgetId", true)

    fun showMeaning(context: Context, widgetId: Int): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean("meaning_$widgetId", true)

    fun save(context: Context, widgetId: Int, dark: Boolean, showMeaning: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean("dark_$widgetId", dark)
            .putBoolean("meaning_$widgetId", showMeaning)
            .apply()
    }

    fun refreshAllWidgets(context: Context) {
        val mgr = AppWidgetManager.getInstance(context)
        val wordIds = mgr.getAppWidgetIds(ComponentName(context, WordOfDayWidgetProvider::class.java))
        if (wordIds.isNotEmpty()) {
            val intent = Intent(context, WordOfDayWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, wordIds)
            }
            context.sendBroadcast(intent)
        }
        val statsIds = mgr.getAppWidgetIds(ComponentName(context, WordbookStatsWidgetProvider::class.java))
        if (statsIds.isNotEmpty()) {
            val intent = Intent(context, WordbookStatsWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, statsIds)
            }
            context.sendBroadcast(intent)
        }
    }
}
