package com.rizwan.aishorts.ui

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.rizwan.aishorts.data.AppPreferences
import com.rizwan.aishorts.network.ImageToVideoRequest
import com.rizwan.aishorts.network.RetrofitClient
import com.rizwan.aishorts.network.VideoRequest
import com.rizwan.aishorts.util.VideoStorageHelper
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.File

private enum class GenerationMode {
    TEXT_TO_VIDEO,
    IMAGE_TO_VIDEO
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateVideoScreen(
    preferences: AppPreferences,
    onBackClick: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var mode by remember { mutableStateOf(GenerationMode.TEXT_TO_VIDEO) }
    var topic by remember { mutableStateOf("") }
    var language by remember { mutableStateOf("en") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var status by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var generatedFile by remember { mutableStateOf<File?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedImageUri = uri
    }

    val saveCurrentVideo: () -> Unit = {
        val file = generatedFile
        if (file != null) {
            scope.launch {
                val result = VideoStorageHelper.saveVideoToDevice(context, file)
                result.onSuccess { location ->
                    isError = false
                    status = "Saved video to $location"
                }.onFailure { err ->
                    isError = true
                    status = "Save failed: ${err.message}"
                }
            }
        }
    }

    val storagePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            saveCurrentVideo()
        } else {
            isError = true
            status = "Storage permission denied. Cannot save to Movies folder."
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create New Short") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Generation Mode",
                style = MaterialTheme.typography.titleSmall
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = mode == GenerationMode.TEXT_TO_VIDEO,
                    onClick = { mode = GenerationMode.TEXT_TO_VIDEO },
                    label = { Text("Text to Video") }
                )
                FilterChip(
                    selected = mode == GenerationMode.IMAGE_TO_VIDEO,
                    onClick = { mode = GenerationMode.IMAGE_TO_VIDEO },
                    label = { Text("Image to Video") }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (mode == GenerationMode.IMAGE_TO_VIDEO) {
                OutlinedButton(
                    onClick = { imagePickerLauncher.launch("image/*") },
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Image, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (selectedImageUri != null) "Image Selected (Change)" else "Select Reference Image"
                    )
                }
                if (selectedImageUri != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = selectedImageUri.toString(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            OutlinedTextField(
                value = topic,
                onValueChange = { topic = it },
                label = {
                    Text(
                        if (mode == GenerationMode.TEXT_TO_VIDEO) {
                            "Video Topic / Idea"
                        } else {
                            "Animation Prompt"
                        }
                    )
                },
                placeholder = {
                    Text(
                        if (mode == GenerationMode.TEXT_TO_VIDEO) {
                            "e.g. 3 mind-blowing space facts with cinematic visuals"
                        } else {
                            "e.g. Slow cinematic zoom with drifting particles"
                        }
                    )
                },
                minLines = 3,
                maxLines = 5,
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            )

            if (mode == GenerationMode.TEXT_TO_VIDEO) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Language",
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("en" to "English", "bn" to "Bengali", "hi" to "Hindi", "es" to "Spanish")
                        .forEach { (code, label) ->
                            FilterChip(
                                selected = language == code,
                                onClick = { language = code },
                                label = { Text(label) }
                            )
                        }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            val canSubmit = !isLoading && topic.isNotBlank() &&
                (mode == GenerationMode.TEXT_TO_VIDEO || selectedImageUri != null)

            Button(
                onClick = {
                    scope.launch {
                        isLoading = true
                        isError = false
                        generatedFile = null
                        status = "Generating video with Gemini Omni..."

                        try {
                            val api = RetrofitClient.create(preferences.getBackendUrl())
                            val response = if (mode == GenerationMode.TEXT_TO_VIDEO) {
                                api.generateVideo(VideoRequest(topic = topic.trim(), language = language))
                            } else {
                                val uri = selectedImageUri!!
                                val encoded = VideoStorageHelper.encodeImageUriToBase64(context, uri)
                                    .getOrThrow()
                                api.generateFromImage(
                                    ImageToVideoRequest(
                                        image_base64 = encoded,
                                        prompt = topic.trim()
                                    )
                                )
                            }

                            val body = response.body()
                            if (response.isSuccessful && body?.status == "success") {
                                val videoBase64 = body.video_base64
                                if (videoBase64.isNullOrBlank()) {
                                    isError = true
                                    status = "Backend succeeded, but returned no video data."
                                } else {
                                    val saved = VideoStorageHelper.saveBase64VideoToCache(
                                        context = context,
                                        base64Data = videoBase64,
                                        topicHint = topic
                                    )
                                    saved.onSuccess { file ->
                                        generatedFile = file
                                        isError = false
                                        status = "Video generated! Ready to download or upload to YouTube."
                                    }.onFailure { err ->
                                        isError = true
                                        status = "Failed to decode video: ${err.message}"
                                    }
                                }
                            } else {
                                isError = true
                                val errBody = response.errorBody()?.string()
                                val detail = parseDetailError(errBody)
                                status = "Error (${response.code()}): ${body?.message ?: detail ?: "Request failed"}"
                            }
                        } catch (e: Exception) {
                            isError = true
                            status = "Connection failed: ${e.message}"
                        } finally {
                            isLoading = false
                        }
                    }
                },
                enabled = canSubmit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Generating...")
                } else {
                    Text("Generate Video")
                }
            }

            if (status.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = status,
                    color = if (isError) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            generatedFile?.let { file ->
                Spacer(modifier = Modifier.height(20.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Short Ready",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${file.name} (${file.length() / 1024} KB)",
                            style = MaterialTheme.typography.bodySmall
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
                                        ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.WRITE_EXTERNAL_STORAGE
                                        ) != PackageManager.PERMISSION_GRANTED
                                    ) {
                                        storagePermissionLauncher.launch(
                                            Manifest.permission.WRITE_EXTERNAL_STORAGE
                                        )
                                    } else {
                                        saveCurrentVideo()
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Download")
                            }

                            Button(
                                onClick = {
                                    try {
                                        VideoStorageHelper.shareToYouTube(context, file, topic)
                                    } catch (e: Exception) {
                                        isError = true
                                        status = "Unable to open YouTube: ${e.message}"
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Upload, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("YouTube")
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun parseDetailError(raw: String?): String? {
    if (raw.isNullOrBlank()) return null
    return try {
        JSONObject(raw).optString("detail").takeIf { it.isNotBlank() } ?: raw
    } catch (_: Exception) {
        raw
    }
}
