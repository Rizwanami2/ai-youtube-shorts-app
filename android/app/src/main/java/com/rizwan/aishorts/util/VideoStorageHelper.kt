package com.rizwan.aishorts.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object VideoStorageHelper {

    suspend fun saveBase64VideoToCache(
        context: Context,
        base64Data: String,
        topicHint: String = "short"
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanBase64 = base64Data.substringAfter("base64,", base64Data).trim()
            val videoBytes = Base64.decode(cleanBase64, Base64.DEFAULT)
            require(videoBytes.isNotEmpty()) { "Decoded video data is empty." }

            val videoDir = File(context.cacheDir, "generated_videos").apply { mkdirs() }
            val safeName = topicHint
                .lowercase(Locale.US)
                .replace(Regex("[^a-z0-9]+"), "_")
                .trim('_')
                .take(24)
                .ifEmpty { "ai_short" }
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val outFile = File(videoDir, "${safeName}_$timestamp.mp4")
            outFile.writeBytes(videoBytes)
            outFile
        }
    }

    suspend fun saveVideoToDevice(
        context: Context,
        sourceFile: File
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            require(sourceFile.exists()) { "Generated video file not found." }
            val fileName = sourceFile.name

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Video.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                    put(
                        MediaStore.Video.Media.RELATIVE_PATH,
                        "${Environment.DIRECTORY_MOVIES}/AIShorts"
                    )
                    put(MediaStore.Video.Media.IS_PENDING, 1)
                }

                val resolver = context.contentResolver
                val collection = MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                val itemUri = resolver.insert(collection, values)
                    ?: error("Failed to create MediaStore entry for video.")

                resolver.openOutputStream(itemUri)?.use { output ->
                    sourceFile.inputStream().use { input -> input.copyTo(output) }
                } ?: error("Failed to open output stream for video.")

                values.clear()
                values.put(MediaStore.Video.Media.IS_PENDING, 0)
                resolver.update(itemUri, values, null, null)

                "Movies/AIShorts/$fileName"
            } else {
                @Suppress("DEPRECATION")
                val moviesDir = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES),
                    "AIShorts"
                ).apply { mkdirs() }
                val destFile = File(moviesDir, fileName)
                sourceFile.copyTo(destFile, overwrite = true)
                destFile.absolutePath
            }
        }
    }

    fun shareToYouTube(context: Context, videoFile: File, title: String) {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            videoFile
        )

        val baseIntent = Intent(Intent.ACTION_SEND).apply {
            type = "video/mp4"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title.ifBlank { "AI Short" })
            putExtra(Intent.EXTRA_TEXT, "${title.ifBlank { "AI Short" }} #Shorts")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val youtubePackage = "com.google.android.youtube"
        val youtubeIntent = Intent(baseIntent).apply {
            setPackage(youtubePackage)
        }

        val resolvedYoutube = youtubeIntent.resolveActivity(context.packageManager)
        val launchIntent = if (resolvedYoutube != null) {
            youtubeIntent
        } else {
            Intent.createChooser(baseIntent, "Upload Short to YouTube")
        }
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(launchIntent)
    }

    suspend fun encodeImageUriToBase64(context: Context, uri: Uri): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: error("Unable to read selected image.")

                val bitmap = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size)
                    ?: error("Unsupported image format.")

                val maxDimension = 1080
                val scale = minOf(
                    maxDimension.toFloat() / bitmap.width,
                    maxDimension.toFloat() / bitmap.height,
                    1f
                )
                val targetWidth = (bitmap.width * scale).toInt().coerceAtLeast(1)
                val targetHeight = (bitmap.height * scale).toInt().coerceAtLeast(1)

                val resized = if (scale < 1f) {
                    Bitmap.createScaledBitmap(bitmap, targetWidth, targetHeight, true)
                } else {
                    bitmap
                }

                val outStream = ByteArrayOutputStream()
                resized.compress(Bitmap.CompressFormat.JPEG, 85, outStream)
                if (resized !== bitmap) resized.recycle()
                bitmap.recycle()

                Base64.encodeToString(outStream.toByteArray(), Base64.NO_WRAP)
            }
        }
}
