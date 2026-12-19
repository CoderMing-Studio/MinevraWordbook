package com.minevra.wordbook.widget

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minevra.wordbook.ui.LocalWordbookColors
import com.minevra.wordbook.ui.AppThemeOption
import com.minevra.wordbook.ui.MinevraWordbookTheme
import com.minevra.wordbook.ui.PrimaryPillButton

class WidgetConfigActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED)

        val widgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        setContent {
            var isDark by remember { mutableStateOf(WidgetPrefs.isDark(this, widgetId)) }
            var showMeaning by remember { mutableStateOf(WidgetPrefs.showMeaning(this, widgetId)) }

            MinevraWordbookTheme(themeOption = if (isDark) AppThemeOption.DARK else AppThemeOption.WARM_PAPER, glowEnabled = true) {
                val c = LocalWordbookColors.current
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(c.bg)
                        .statusBarsPadding()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Customize Widget",
                        fontFamily = FontFamily.Serif,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Medium,
                        color = c.ink
                    )
                    Text(
                        text = "Pick the look and content for your home screen widget.",
                        fontSize = 13.5.sp,
                        color = c.inkSecondary
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(c.bgElevated)
                            .border(1.dp, c.border, RoundedCornerShape(18.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Dark Style", fontSize = 15.sp, fontWeight = FontWeight.Medium, color = c.ink)
                                Text("Warm monochrome dark surface", fontSize = 12.sp, color = c.inkMuted)
                            }
                            Switch(
                                checked = isDark,
                                onCheckedChange = { isDark = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = c.accentInk,
                                    checkedTrackColor = c.accent
                                )
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Show Meaning", fontSize = 15.sp, fontWeight = FontWeight.Medium, color = c.ink)
                                Text("Hide to quiz yourself on the home screen", fontSize = 12.sp, color = c.inkMuted)
                            }
                            Switch(
                                checked = showMeaning,
                                onCheckedChange = { showMeaning = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = c.accentInk,
                                    checkedTrackColor = c.accent
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    PrimaryPillButton(
                        text = "Add Widget",
                        onClick = {
                            WidgetPrefs.save(this@WidgetConfigActivity, widgetId, isDark, showMeaning)
                            val mgr = AppWidgetManager.getInstance(this@WidgetConfigActivity)
                            val providerInfo = mgr.getAppWidgetInfo(widgetId)
                            if (providerInfo?.provider?.className?.contains("Stats") == true) {
                                WordbookStatsWidgetProvider.updateWidget(this@WidgetConfigActivity, mgr, widgetId)
                            } else {
                                WordOfDayWidgetProvider.updateWidget(this@WidgetConfigActivity, mgr, widgetId)
                            }
                            val resultValue = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                            setResult(RESULT_OK, resultValue)
                            finish()
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
