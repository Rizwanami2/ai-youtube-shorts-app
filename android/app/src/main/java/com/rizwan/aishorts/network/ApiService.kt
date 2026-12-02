package com.rizwan.aishorts.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

data class HealthResponse(
    val message: String,
    val gemini: String,
    val model: String? = null
)

data class VideoRequest(
    val topic: String,
    val language: String = "en"
)

data class ImageToVideoRequest(
    val image_base64: String,
    val prompt: String
)

data class VideoResponse(
    val status: String,
    val topic: String? = null,
    val video_base64: String? = null,
    val mime_type: String? = "video/mp4",
    val message: String? = null
)

interface ApiService {
    @GET("/")
    suspend fun checkHealth(): Response<HealthResponse>

    @POST("/generate")
    suspend fun generateVideo(@Body request: VideoRequest): Response<VideoResponse>

    @POST("/generate-from-image")
    suspend fun generateFromImage(@Body request: ImageToVideoRequest): Response<VideoResponse>
}

object RetrofitClient {
    fun create(baseUrl: String): ApiService {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }

        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(180, TimeUnit.SECONDS)
            .writeTimeout(120, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()

        val normalized = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"

        return Retrofit.Builder()
            .baseUrl(normalized)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
