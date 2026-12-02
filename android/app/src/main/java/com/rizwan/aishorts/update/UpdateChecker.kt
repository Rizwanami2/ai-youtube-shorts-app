package com.rizwan.aishorts.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File

class UpdateChecker(private val context: Context) {

    private val client = OkHttpClient()
    private val repoOwner = "Rizwanami2"
    private val repoName = "ai-youtube-shorts-app"

    suspend fun checkForUpdate(currentVersionCode: Int): UpdateResult = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("https://api.github.com/repos/$repoOwner/$repoName/releases/latest")
                .build()

            val response = client.newCall(request).execute()
            val body = response.body?.string() ?: return@withContext UpdateResult.Error("No response")

            val json = JSONObject(body)
            val tagName = json.getString("tag_name") // e.g. v1.0.1
            val versionCode = tagName.removePrefix("v").replace(".", "").toIntOrNull() ?: 0

            if (versionCode > currentVersionCode) {
                val assets = json.getJSONArray("assets")
                val apkUrl = assets.getJSONObject(0).getString("browser_download_url")
                UpdateResult.UpdateAvailable(tagName, apkUrl)
            } else {
                UpdateResult.UpToDate
            }
        } catch (e: Exception) {
            UpdateResult.Error(e.message ?: "Unknown error")
        }
    }

    suspend fun downloadAndInstall(apkUrl: String) = withContext(Dispatchers.IO) {
        val request = Request.Builder().url(apkUrl).build()
        val response = client.newCall(request).execute()
        val file = File(context.cacheDir, "update.apk")

        response.body?.byteStream()?.use { input ->
            file.outputStream().use { output ->
                input.copyTo(output)
            }
        }

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}

sealed class UpdateResult {
    object UpToDate : UpdateResult()
    data class UpdateAvailable(val version: String, val apkUrl: String) : UpdateResult()
    data class Error(val message: String) : UpdateResult()
}
