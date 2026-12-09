package com.finis.zenith.net

import com.finis.zenith.AppConfig
import com.finis.zenith.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.CacheControl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class UpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val changelog: String,
    val downloadUrl: String,
    val forceUpdate: Boolean
)

object UpdateChecker {
    private val client = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .build()

    suspend fun check(): UpdateInfo? = withContext(Dispatchers.IO) {
        try {
            if (AppConfig.GITHUB_USER.contains("neznai1002-oss")) return@withContext null
            val request = Request.Builder()
                .url(AppConfig.UPDATE_URL)
                .cacheControl(CacheControl.FORCE_NETWORK)
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext null
                val raw = response.body?.string() ?: return@withContext null
                val json = JSONObject(raw)
                val remoteCode = json.optInt("versionCode", 0)
                if (remoteCode <= BuildConfig.VERSION_CODE) return@withContext null
                UpdateInfo(
                    versionCode = remoteCode,
                    versionName = json.optString("versionName", "2.1"),
                    changelog = json.optString("changelog", "Улучшения стабильности и интерфейса."),
                    downloadUrl = json.optString("downloadUrl", AppConfig.RELEASES_URL),
                    forceUpdate = json.optBoolean("forceUpdate", false)
                )
            }
        } catch (_: Exception) {
            null
        }
    }
}
