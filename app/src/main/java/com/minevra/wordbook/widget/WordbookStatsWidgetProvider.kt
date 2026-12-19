package com.minevra.wordbook.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.RemoteViews
import com.minevra.wordbook.MainActivity
import com.minevra.wordbook.R
import com.minevra.wordbook.data.LearnProgressStore
import com.minevra.wordbook.data.WordbookStorage

class WordbookStatsWidgetProvider : AppWidgetProvider() {

    companion object {
        fun updateWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val storage = WordbookStorage(context)
            val entriesCount = storage.loadEntries().size
            val tagsCount = storage.loadTags().size
            val dark = WidgetPrefs.isDark(context, widgetId)

            val views = RemoteViews(context.packageName, R.layout.widget_wordbook_stats)
            views.setInt(
                R.id.stats_widget_root,
                "setBackgroundResource",
                if (dark) R.drawable.widget_bg_dark else R.drawable.widget_bg_light
            )

            val ink = if (dark) Color.parseColor("#F2F0E9") else Color.parseColor("#1D1C1A")
            val secondary = if (dark) Color.parseColor("#B5B1A6") else Color.parseColor("#5B5850")
            val muted = if (dark) Color.parseColor("#7F7B72") else Color.parseColor("#8C887D")

            views.setTextColor(R.id.stats_widget_title, muted)
            views.setTextColor(R.id.stats_widget_count, ink)
            views.setTextColor(R.id.stats_widget_sub, secondary)

            views.setTextViewText(R.id.stats_widget_count, "$entriesCount words")
            val stats = LearnProgressStore.loadStats(context)
            views.setTextViewText(
                R.id.stats_widget_sub,
                "🔥 ${stats.currentStreak}d · ${stats.todayXp}/${stats.dailyXpGoal} XP · $tagsCount tags"
            )

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openPending = PendingIntent.getActivity(
                context,
                widgetId + 20000,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.stats_widget_root, openPending)

            manager.updateAppWidget(widgetId, views)
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) {
            updateWidget(context, appWidgetManager, id)
        }
    }
}
