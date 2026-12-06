package com.minevra.wordbook.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.view.View
import android.widget.RemoteViews
import com.minevra.wordbook.MainActivity
import com.minevra.wordbook.R
import com.minevra.wordbook.data.WordbookStorage

class WordOfDayWidgetProvider : AppWidgetProvider() {

    companion object {
        const val ACTION_NEXT_WORD = "com.minevra.wordbook.widget.ACTION_NEXT_WORD"

        fun updateWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val storage = WordbookStorage(context)
            val entries = storage.loadEntries()
            val dark = WidgetPrefs.isDark(context, widgetId)
            val showMeaning = WidgetPrefs.showMeaning(context, widgetId)

            val views = RemoteViews(context.packageName, R.layout.widget_word_of_day)
            views.setInt(
                R.id.widget_root,
                "setBackgroundResource",
                if (dark) R.drawable.widget_bg_dark else R.drawable.widget_bg_light
            )

            val ink = if (dark) Color.parseColor("#F2F0E9") else Color.parseColor("#1D1C1A")
            val secondary = if (dark) Color.parseColor("#B5B1A6") else Color.parseColor("#5B5850")
            val muted = if (dark) Color.parseColor("#7F7B72") else Color.parseColor("#8C887D")

            views.setTextColor(R.id.widget_label, muted)
            views.setTextColor(R.id.widget_next_btn, secondary)
            views.setTextColor(R.id.widget_word, ink)
            views.setTextColor(R.id.widget_meaning, secondary)

            if (entries.isEmpty()) {
                views.setTextViewText(R.id.widget_word, "Minevra Wordbook")
                views.setTextViewText(R.id.widget_meaning, "Add your first word to start reviewing here.")
                views.setViewVisibility(R.id.widget_meaning, View.VISIBLE)
            } else {
                val picked = entries.random()
                views.setTextViewText(R.id.widget_word, picked.displayHeadword)
                if (showMeaning) {
                    val m = picked.primaryMeaning.ifBlank { "Tap to view details" }
                    views.setTextViewText(R.id.widget_meaning, m)
                    views.setViewVisibility(R.id.widget_meaning, View.VISIBLE)
                } else {
                    views.setViewVisibility(R.id.widget_meaning, View.GONE)
                }
            }

            // Open app on root click
            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openPending = PendingIntent.getActivity(
                context,
                widgetId,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, openPending)

            // Cycle to next random word
            val nextIntent = Intent(context, WordOfDayWidgetProvider::class.java).apply {
                action = ACTION_NEXT_WORD
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
            }
            val nextPending = PendingIntent.getBroadcast(
                context,
                widgetId + 10000,
                nextIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_next_btn, nextPending)

            manager.updateAppWidget(widgetId, views)
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) {
            updateWidget(context, appWidgetManager, id)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_NEXT_WORD) {
            val id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
            if (id != AppWidgetManager.INVALID_APPWIDGET_ID) {
                updateWidget(context, AppWidgetManager.getInstance(context), id)
            }
        }
    }
}
