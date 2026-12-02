package com.rizwan.aishorts.data

import android.content.Context
import android.content.SharedPreferences

class AppPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getBackendUrl(): String {
        val raw = prefs.getString(KEY_BACKEND_URL, DEFAULT_BACKEND_URL) ?: DEFAULT_BACKEND_URL
        return normalizeUrl(raw)
    }

    fun setBackendUrl(url: String): String {
        val normalized = normalizeUrl(url)
        prefs.edit().putString(KEY_BACKEND_URL, normalized).apply()
        return normalized
    }

    fun resetBackendUrl(): String {
        prefs.edit().remove(KEY_BACKEND_URL).apply()
        return DEFAULT_BACKEND_URL
    }

    companion object {
        private const val PREFS_NAME = "ai_shorts_prefs"
        private const val KEY_BACKEND_URL = "backend_url"
        const val DEFAULT_BACKEND_URL = "http://10.0.2.2:8000/"

        fun normalizeUrl(input: String): String {
            val trimmed = input.trim()
            if (trimmed.isEmpty()) return DEFAULT_BACKEND_URL
            val withScheme = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
                trimmed
            } else {
                "https://$trimmed"
            }
            return if (withScheme.endsWith("/")) withScheme else "$withScheme/"
        }
    }
}
