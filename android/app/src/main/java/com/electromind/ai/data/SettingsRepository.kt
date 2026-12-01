package com.electromind.ai.data

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AppSettings(
    val languageCode: String = "ar",
    val contextTokens: Int = 1536,
    val cpuThreads: Int = 4,
    val temperature: Float = 0.35f,
    val useKnowledgeBaseGrounding: Boolean = true,
    val batteryThermalGuard: Boolean = true
)

class SettingsRepository(context: Context) {
    private val prefs = context.getSharedPreferences("electromind_settings", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun load(): AppSettings {
        val defaultLang = prefs.getString(KEY_LANG, null) ?: detectInitialLanguage()
        return AppSettings(
            languageCode = defaultLang,
            contextTokens = prefs.getInt(KEY_CTX, 1536),
            cpuThreads = prefs.getInt(KEY_THREADS, 4),
            temperature = prefs.getFloat(KEY_TEMP, 0.35f),
            useKnowledgeBaseGrounding = prefs.getBoolean(KEY_KB_RAG, true),
            batteryThermalGuard = prefs.getBoolean(KEY_THERMAL_GUARD, true)
        )
    }

    private fun detectInitialLanguage(): String {
        val locales = AppCompatDelegate.getApplicationLocales()
        if (!locales.isEmpty) {
            val tag = locales[0]?.language
            if (tag == "ar" || tag == "en") return tag
        }
        return "ar"
    }

    fun applyPersistedLocaleOnStartup() {
        val lang = _settings.value.languageCode
        val current = AppCompatDelegate.getApplicationLocales()
        if (current.isEmpty || current[0]?.language != lang) {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(lang))
        }
    }

    fun setLanguage(langCode: String) {
        val normalized = if (langCode == "en") "en" else "ar"
        prefs.edit().putString(KEY_LANG, normalized).apply()
        _settings.value = _settings.value.copy(languageCode = normalized)
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(normalized))
    }

    fun setContextTokens(tokens: Int) {
        val clamped = tokens.coerceIn(512, 2048)
        prefs.edit().putInt(KEY_CTX, clamped).apply()
        _settings.value = _settings.value.copy(contextTokens = clamped)
    }

    fun setCpuThreads(threads: Int) {
        val clamped = threads.coerceIn(1, 6)
        prefs.edit().putInt(KEY_THREADS, clamped).apply()
        _settings.value = _settings.value.copy(cpuThreads = clamped)
    }

    fun setTemperature(temp: Float) {
        val clamped = temp.coerceIn(0.1f, 1.0f)
        prefs.edit().putFloat(KEY_TEMP, clamped).apply()
        _settings.value = _settings.value.copy(temperature = clamped)
    }

    fun setKnowledgeBaseGrounding(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_KB_RAG, enabled).apply()
        _settings.value = _settings.value.copy(useKnowledgeBaseGrounding = enabled)
    }

    fun setBatteryThermalGuard(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_THERMAL_GUARD, enabled).apply()
        _settings.value = _settings.value.copy(batteryThermalGuard = enabled)
    }

    companion object {
        private const val KEY_LANG = "lang"
        private const val KEY_CTX = "ctx_tokens"
        private const val KEY_THREADS = "cpu_threads"
        private const val KEY_TEMP = "temperature"
        private const val KEY_KB_RAG = "kb_rag"
        private const val KEY_THERMAL_GUARD = "thermal_guard"
    }
}
