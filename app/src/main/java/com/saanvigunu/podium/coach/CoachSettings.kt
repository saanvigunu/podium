package com.saanvigunu.podium.coach

import android.content.Context

data class CoachConfig(val baseUrl: String, val apiKey: String, val model: String) {
    val isConfigured: Boolean
        get() = apiKey.isNotBlank()
}

object CoachSettings {
    private const val PREFS = "coach_settings"
    private const val KEY_BASE_URL = "base_url"
    private const val KEY_API_KEY = "api_key"
    private const val KEY_MODEL = "model"
    const val DEFAULT_BASE_URL = "https://api.openai.com/v1"
    const val DEFAULT_MODEL = "gpt-4o-mini"

    fun load(context: Context): CoachConfig {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return CoachConfig(
            baseUrl = p.getString(KEY_BASE_URL, DEFAULT_BASE_URL) ?: DEFAULT_BASE_URL,
            apiKey = p.getString(KEY_API_KEY, "") ?: "",
            model = p.getString(KEY_MODEL, DEFAULT_MODEL) ?: DEFAULT_MODEL
        )
    }

    fun save(context: Context, config: CoachConfig) {
        context
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_BASE_URL, config.baseUrl.trim())
            .putString(KEY_API_KEY, config.apiKey.trim())
            .putString(KEY_MODEL, config.model.trim())
            .apply()
    }
}
