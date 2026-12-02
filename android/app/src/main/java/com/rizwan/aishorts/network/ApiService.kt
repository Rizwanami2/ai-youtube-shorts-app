package com.rizwan.aishorts.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

data class VideoRequest(val topic: String, val language: String = "en")
data class VideoResponse(
    val status: String,
    val topic: String? = null,
    val video_base64: String? = null,
    val message: String? = null
)

interface ApiService {
    @POST("/generate")
    suspend fun generateVideo(@Body request: VideoRequest): Response<VideoResponse>
}
