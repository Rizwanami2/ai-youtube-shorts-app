package com.rizwan.aishorts.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import com.rizwan.aishorts.BuildConfig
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

    suspend fun checkForUpdate(
        currentVersionCode: Int = BuildConfig.VERSION_CODE,
        currentVersionName: String = BuildConfig.VERSION_NAME
    ): UpdateResult = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("https://api.github.com/repos/$repoOwner/$repoName/releases/latest")
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "AIShorts-Android")
                .build()

            client.newCall(request).execute().use { response ->
                if (response.code == 404) {
                    return@withContext UpdateResult.Error("No GitHub Releases published yet.")
                }
                if (!response.isSuccessful) {
                    return@withContext UpdateResult.Error("GitHub API error (${response.code})")
                }

                val body = response.body?.string()
                    ?: return@withContext UpdateResult.Error("Empty response from GitHub")

                val json = JSONObject(body)
                val tagName = json.optString("tag_name", "").trim()
                if (tagName.isEmpty()) {
                    return@withContext UpdateResult.Error("Release tag missing")
                }

                val isNewer = isNewerRelease(
                    tagName = tagName,
                    releaseBody = json.optString("body", ""),
                    currentVersionCode = currentVersionCode,
                    currentVersionName = currentVersionName
                )

                if (!isNewer) {
                    return@withContext UpdateResult.UpToDate
                }

                val assets = json.optJSONArray("assets")
                var apkUrl: String? = null
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val asset = assets.getJSONObject(i)
                        val name = asset.optString("name", "")
                        if (name.endsWith(".apk", ignoreCase = true)) {
                            apkUrl = asset.optString("browser_download_url", "")
                            break
                        }
                    }
                }

                if (apkUrl.isNullOrBlank()) {
                    return@withContext UpdateResult.Error("Release $tagName has no APK asset.")
                }

                UpdateResult.UpdateAvailable(
                    version = tagName,
                    apkUrl = apkUrl,
                    releaseNotes = json.optString("name", tagName)
                )
            }
        } catch (e: Exception) {
            UpdateResult.Error(e.message ?: "Unknown error checking updates")
        }
    }

    fun canRequestPackageInstalls(): Boolean {
        return context.packageManager.canRequestPackageInstalls()
    }

    fun openInstallPermissionSettings() {
        val intent = Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    suspend fun downloadAndInstall(
        apkUrl: String,
        onProgress: (Float) -> Unit = {}
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url(apkUrl)
                .header("User-Agent", "AIShorts-Android")
                .build()

            val file = File(context.cacheDir, "update.apk")

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("Failed to download APK (${response.code})")
                }
                val body = response.body ?: error("Empty APK download body")
                val totalBytes = body.contentLength()

                body.byteStream().use { input ->
                    file.outputStream().use { output ->
                        val buffer = ByteArray(8192)
                        var bytesCopied = 0L
                        var read = input.read(buffer)
                        while (read >= 0) {
                            output.write(buffer, 0, read)
                            bytesCopied += read
                            if (totalBytes > 0) {
                                onProgress((bytesCopied.toFloat() / totalBytes).coerceIn(0f, 1f))
                            }
                            read = input.read(buffer)
                        }
                    }
                }
            }

            onProgress(1f)

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(installIntent)
        }
    }

    private fun isNewerRelease(
        tagName: String,
        releaseBody: String,
        currentVersionCode: Int,
        currentVersionName: String
    ): Boolean {
        val versionCodeMatch = Regex("versionCode\\s*[:=]\\s*(\\d+)", RegexOption.IGNORE_CASE)
            .find(releaseBody)
        val remoteExplicitCode = versionCodeMatch?.groupValues?.getOrNull(1)?.toIntOrNull()
        if (remoteExplicitCode != null) {
            return remoteExplicitCode > currentVersionCode
        }

        val cleanRemote = tagName.removePrefix("v").removePrefix("V").substringBefore("-")
        val cleanCurrent = currentVersionName.removePrefix("v").removePrefix("V").substringBefore("-")

        val remoteParts = cleanRemote.split(".").mapNotNull { it.toIntOrNull() }
        val currentParts = cleanCurrent.split(".").mapNotNull { it.toIntOrNull() }

        if (remoteParts.size == 1 && !cleanRemote.contains(".")) {
            return remoteParts[0] > currentVersionCode
        }

        if (remoteParts.isNotEmpty() && currentParts.isNotEmpty()) {
            val maxLen = maxOf(remoteParts.size, currentParts.size)
            for (i in 0 until maxLen) {
                val r = remoteParts.getOrElse(i) { 0 }
                val c = currentParts.getOrElse(i) { 0 }
                if (r != c) return r > c
            }
            return false
        }

        return false
    }
}

sealed class UpdateResult {
    object UpToDate : UpdateResult()
    data class UpdateAvailable(
        val version: String,
        val apkUrl: String,
        val releaseNotes: String = ""
    ) : UpdateResult()
    data class Error(val message: String) : UpdateResult()
}
