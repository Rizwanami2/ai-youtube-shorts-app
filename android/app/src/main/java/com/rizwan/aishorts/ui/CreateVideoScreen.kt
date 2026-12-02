package com.rizwan.aishorts.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rizwan.aishorts.network.ApiService
import com.rizwan.aishorts.network.VideoRequest
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

@Composable
fun CreateVideoScreen() {
    var topic by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val retrofit = remember {
        Retrofit.Builder()
            .baseUrl("https://your-backend-url.com/") // Change this to your deployed backend
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    val api = remember { retrofit.create(ApiService::class.java) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Create AI Short", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = topic,
            onValueChange = { topic = it },
            label = { Text("Video Topic / Idea") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                scope.launch {
                    isLoading = true
                    status = "Generating with Gemini Omni..."
                    try {
                        val response = api.generateVideo(VideoRequest(topic))
                        if (response.isSuccessful && response.body()?.status == "success") {
                            status = "Video generated! Ready for YouTube upload."
                        } else {
                            status = "Error: ${response.body()?.message ?: response.code()}"
                        }
                    } catch (e: Exception) {
                        status = "Failed: ${e.message}"
                    }
                    isLoading = false
                }
            },
            enabled = !isLoading && topic.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isLoading) "Generating..." else "Generate Video")
        }

        Spacer(modifier = Modifier.height(16.dp))
        if (status.isNotEmpty()) {
            Text(status)
        }
    }
}
