package com.rizwan.aishorts.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rizwan.aishorts.update.UpdateChecker
import com.rizwan.aishorts.update.UpdateResult
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(updateChecker: UpdateChecker, currentVersionCode: Int) {
    val scope = rememberCoroutineScope()
    var updateStatus by remember { mutableStateOf("") }
    var isChecking by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                scope.launch {
                    isChecking = true
                    updateStatus = "Checking..."
                    when (val result = updateChecker.checkForUpdate(currentVersionCode)) {
                        is UpdateResult.UpdateAvailable -> {
                            updateStatus = "New version ${result.version} found!"
                            updateChecker.downloadAndInstall(result.apkUrl)
                        }
                        UpdateResult.UpToDate -> updateStatus = "You are up to date"
                        is UpdateResult.Error -> updateStatus = "Error: ${result.message}"
                    }
                    isChecking = false
                }
            },
            enabled = !isChecking
        ) {
            Text(if (isChecking) "Checking..." else "Check for Update")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (updateStatus.isNotEmpty()) {
            Text(updateStatus)
        }
    }
}
