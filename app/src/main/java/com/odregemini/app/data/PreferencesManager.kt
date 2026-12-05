package com.odregemini.app.data

import android.content.Context
import com.odregemini.app.model.GeminiModelOption
import com.odregemini.app.model.ThemeMode

class PreferencesManager(context: Context) {
    private val prefs = context.getSharedPreferences("odre_gemini_prefs", Context.MODE_PRIVATE)

    var apiKey: String
        get() = prefs.getString(KEY_API_KEY, "") ?: ""
        set(value) = prefs.edit().putString(KEY_API_KEY, value.trim()).apply()

    var selectedModelId: String
        get() = prefs.getString(KEY_MODEL, GeminiModelOption.GEMINI_2_5_FLASH.id)
            ?: GeminiModelOption.GEMINI_2_5_FLASH.id
        set(value) = prefs.edit().putString(KEY_MODEL, value).apply()

    var systemInstruction: String
        get() = prefs.getString(
            KEY_SYSTEM_PROMPT,
            "Kamu adalah Gemini, asisten AI dari Google yang ramah, akurat, dan membantu. Jawab dalam bahasa yang digunakan pengguna."
        ) ?: ""
        set(value) = prefs.edit().putString(KEY_SYSTEM_PROMPT, value).apply()

    var themeMode: ThemeMode
        get() = runCatching {
            ThemeMode.valueOf(prefs.getString(KEY_THEME, ThemeMode.DARK.name) ?: ThemeMode.DARK.name)
        }.getOrDefault(ThemeMode.DARK)
        set(value) = prefs.edit().putString(KEY_THEME, value.name).apply()

    var temperature: Float
        get() = prefs.getFloat(KEY_TEMP, 0.7f)
        set(value) = prefs.edit().putFloat(KEY_TEMP, value.coerceIn(0f, 2f)).apply()

    companion object {
        private const val KEY_API_KEY = "gemini_api_key"
        private const val KEY_MODEL = "selected_model"
        private const val KEY_SYSTEM_PROMPT = "system_prompt"
        private const val KEY_THEME = "theme_mode"
        private const val KEY_TEMP = "temperature"
    }
}
