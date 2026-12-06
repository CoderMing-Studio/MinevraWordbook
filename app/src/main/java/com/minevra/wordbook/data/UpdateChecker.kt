package com.minevra.wordbook.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class AppUpdateInfo(
    val latestVersion: String,
    val releaseNotes: String,
    val directApkUrl: String,
    val releasePageUrl: String
)

object UpdateChecker {

    private const val LATEST_RELEASE_API =
        "https://api.github.com/repos/CoderMing-Studio/MinevraWordbook/releases/latest"
    private const val PREF_NAME = "minevra_wordbook_prefs"
    private const val KEY_LAST_SEEN_VERSION = "last_seen_app_version_v1"

    fun shouldShowWhatsNew(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val lastSeen = prefs.getString(KEY_LAST_SEEN_VERSION, null)
        return lastSeen != null && lastSeen != AppMetadata.CURRENT_VERSION
    }

    fun markCurrentVersionSeen(context: Context) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LAST_SEEN_VERSION, AppMetadata.CURRENT_VERSION)
            .apply()
    }

    fun ensureVersionInitialized(context: Context) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        if (!prefs.contains(KEY_LAST_SEEN_VERSION)) {
            prefs.edit().putString(KEY_LAST_SEEN_VERSION, AppMetadata.CURRENT_VERSION).apply()
        }
    }

    suspend fun checkLatestRelease(): AppUpdateInfo? = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            val url = URL(LATEST_RELEASE_API)
            conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 8_000
                readTimeout = 10_000
                requestMethod = "GET"
                setRequestProperty("User-Agent", "MinevraWordbook/${AppMetadata.CURRENT_VERSION}")
                setRequestProperty("Accept", "application/vnd.github.v3+json")
            }
            if (conn.responseCode !in 200..299) return@withContext null

            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val json = JSONObject(body)
            val tagName = json.optString("tag_name", "").trim()
            val latest = tagName.removePrefix("v").removePrefix("V").trim()
            if (latest.isEmpty() || !isNewerVersion(latest, AppMetadata.CURRENT_VERSION)) {
                return@withContext null
            }

            val htmlUrl = json.optString("html_url", AppMetadata.GITHUB_REPO_URL + "/releases/latest")
            var apkUrl = ""
            val assets = json.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val name = asset.optString("name", "")
                    val dl = asset.optString("browser_download_url", "")
                    if (name.endsWith(".apk", ignoreCase = true) && dl.isNotBlank()) {
                        apkUrl = dl
                        break
                    }
                }
            }

            val notes = json.optString("body", "").trim()
                .ifBlank { "A new version of Minevra Wordbook is available." }

            AppUpdateInfo(
                latestVersion = latest,
                releaseNotes = notes,
                directApkUrl = apkUrl.ifBlank { htmlUrl },
                releasePageUrl = htmlUrl
            )
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    fun isNewerVersion(remote: String, current: String): Boolean {
        val rParts = remote.split('.', '-').mapNotNull { it.toIntOrNull() }
        val cParts = current.split('.', '-').mapNotNull { it.toIntOrNull() }
        val maxLen = maxOf(rParts.size, cParts.size)
        for (i in 0 until maxLen) {
            val r = rParts.getOrElse(i) { 0 }
            val c = cParts.getOrElse(i) { 0 }
            if (r > c) return true
            if (r < c) return false
        }
        return false
    }
}
