package com.rizwan.aishorts.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rizwan.aishorts.BuildConfig
import com.rizwan.aishorts.data.AppPreferences
import com.rizwan.aishorts.network.RetrofitClient
import com.rizwan.aishorts.update.UpdateChecker
import com.rizwan.aishorts.update.UpdateResult
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    preferences: AppPreferences,
    updateChecker: UpdateChecker,
    onBackClick: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var backendUrlInput by remember { mutableStateOf(preferences.getBackendUrl()) }
    var backendStatus by remember { mutableStateOf("") }
    var isTestingConnection by remember { mutableStateOf(false) }

    var updateStatus by remember { mutableStateOf("") }
    var isCheckingUpdate by remember { mutableStateOf(false) }
    var isDownloadingApk by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableFloatStateOf(0f) }
    var needsInstallPermission by remember { mutableStateOf(false) }
    var pendingApkUrl by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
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
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Backend Server Configuration",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Set your deployed FastAPI backend URL (or http://10.0.2.2:8000/ for Android Emulator).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = backendUrlInput,
                        onValueChange = { backendUrlInput = it },
                        label = { Text("Backend URL") },
                        placeholder = { Text("https://your-backend-url.com/") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val saved = preferences.setBackendUrl(backendUrlInput)
                                backendUrlInput = saved
                                backendStatus = "Saved URL: $saved"
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Save URL")
                        }

                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    isTestingConnection = true
                                    val saved = preferences.setBackendUrl(backendUrlInput)
                                    backendUrlInput = saved
                                    backendStatus = "Testing connection..."
                                    try {
                                        val response = RetrofitClient.create(saved).checkHealth()
                                        backendStatus = if (response.isSuccessful) {
                                            "Connected: ${response.body()?.message ?: "OK"}"
                                        } else {
                                            "Server returned HTTP ${response.code()}"
                                        }
                                    } catch (e: Exception) {
                                        backendStatus = "Failed: ${e.message}"
                                    } finally {
                                        isTestingConnection = false
                                    }
                                }
                            },
                            enabled = !isTestingConnection,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (isTestingConnection) "Testing..." else "Test")
                        }
                    }

                    TextButton(
                        onClick = {
                            backendUrlInput = preferences.resetBackendUrl()
                            backendStatus = "Reset to default: $backendUrlInput"
                        }
                    ) {
                        Text("Reset to Default")
                    }

                    if (backendStatus.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = backendStatus,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            HorizontalDivider()

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "App Updates",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    val displayVersion = if (BuildConfig.VERSION_NAME.startsWith("v", ignoreCase = true)) {
                        BuildConfig.VERSION_NAME
                    } else {
                        "v${BuildConfig.VERSION_NAME}"
                    }
                    Text(
                        text = "Current version: $displayVersion (code ${BuildConfig.VERSION_CODE})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            scope.launch {
                                isCheckingUpdate = true
                                needsInstallPermission = false
                                updateStatus = "Checking GitHub Releases..."

                                when (val result = updateChecker.checkForUpdate()) {
                                    is UpdateResult.UpdateAvailable -> {
                                        pendingApkUrl = result.apkUrl
                                        if (!updateChecker.canRequestPackageInstalls()) {
                                            needsInstallPermission = true
                                            updateStatus = "Update ${result.version} found! Grant 'Install unknown apps' permission to install."
                                        } else {
                                            updateStatus = "Downloading ${result.version}..."
                                            isDownloadingApk = true
                                            downloadProgress = 0f
                                            val dlResult = updateChecker.downloadAndInstall(result.apkUrl) { progress ->
                                                downloadProgress = progress
                                            }
                                            isDownloadingApk = false
                                            updateStatus = dlResult.fold(
                                                onSuccess = { "Update downloaded. Complete installation in prompt." },
                                                onFailure = { "Download failed: ${it.message}" }
                                            )
                                        }
                                    }

                                    UpdateResult.UpToDate -> {
                                        updateStatus = "You are up to date."
                                    }

                                    is UpdateResult.Error -> {
                                        updateStatus = "Update check failed: ${result.message}"
                                    }
                                }
                                isCheckingUpdate = false
                            }
                        },
                        enabled = !isCheckingUpdate && !isDownloadingApk,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            when {
                                isCheckingUpdate -> "Checking..."
                                isDownloadingApk -> "Downloading..."
                                else -> "Check for Update"
                            }
                        )
                    }

                    if (isDownloadingApk) {
                        Spacer(modifier = Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { downloadProgress },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (needsInstallPermission) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { updateChecker.openInstallPermissionSettings() },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Grant Permission")
                            }
                            Button(
                                onClick = {
                                    val apkUrl = pendingApkUrl ?: return@Button
                                    if (!updateChecker.canRequestPackageInstalls()) {
                                        updateStatus = "Please grant install permission first."
                                        return@Button
                                    }
                                    scope.launch {
                                        needsInstallPermission = false
                                        isDownloadingApk = true
                                        downloadProgress = 0f
                                        updateStatus = "Downloading update..."
                                        val dlResult = updateChecker.downloadAndInstall(apkUrl) { progress ->
                                            downloadProgress = progress
                                        }
                                        isDownloadingApk = false
                                        updateStatus = dlResult.fold(
                                            onSuccess = { "Update downloaded. Complete installation in prompt." },
                                            onFailure = { "Download failed: ${it.message}" }
                                        )
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Install Now")
                            }
                        }
                    }

                    if (updateStatus.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = updateStatus,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}
