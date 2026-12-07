package com.hesapmakinesiplus.app.data.local

import android.content.Context
import android.content.SharedPreferences
import com.hesapmakinesiplus.app.domain.model.AngleMode
import com.hesapmakinesiplus.app.domain.model.AppLanguage
import com.hesapmakinesiplus.app.domain.model.AppThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject

class PreferencesRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _language = MutableStateFlow(
        AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE, AppLanguage.TURKISH.code))
    )
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _themeMode = MutableStateFlow(
        AppThemeMode.fromKey(prefs.getString(KEY_THEME, AppThemeMode.LIGHT.key))
    )
    val themeMode: StateFlow<AppThemeMode> = _themeMode.asStateFlow()

    private val _angleMode = MutableStateFlow(
        runCatching {
            AngleMode.valueOf(prefs.getString(KEY_ANGLE_MODE, AngleMode.DEG.name) ?: AngleMode.DEG.name)
        }.getOrDefault(AngleMode.DEG)
    )
    val angleMode: StateFlow<AngleMode> = _angleMode.asStateFlow()

    private val _hapticsEnabled = MutableStateFlow(
        prefs.getBoolean(KEY_HAPTICS, true)
    )
    val hapticsEnabled: StateFlow<Boolean> = _hapticsEnabled.asStateFlow()

    fun setLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
        _language.value = language
    }

    fun setThemeMode(mode: AppThemeMode) {
        prefs.edit().putString(KEY_THEME, mode.key).apply()
        _themeMode.value = mode
    }

    fun setAngleMode(mode: AngleMode) {
        prefs.edit().putString(KEY_ANGLE_MODE, mode.name).apply()
        _angleMode.value = mode
    }

    fun setHapticsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HAPTICS, enabled).apply()
        _hapticsEnabled.value = enabled
    }

    fun saveCachedRates(rates: Map<String, Double>, timestampMillis: Long) {
        val json = JSONObject()
        rates.forEach { (k, v) -> json.put(k, v) }
        prefs.edit()
            .putString(KEY_CACHED_RATES, json.toString())
            .putLong(KEY_CACHED_RATES_TIME, timestampMillis)
            .apply()
    }

    fun loadCachedRates(): Pair<Map<String, Double>, Long>? {
        val raw = prefs.getString(KEY_CACHED_RATES, null) ?: return null
        val ts = prefs.getLong(KEY_CACHED_RATES_TIME, 0L)
        return try {
            val json = JSONObject(raw)
            val map = mutableMapOf<String, Double>()
            val keys = json.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                map[key] = json.getDouble(key)
            }
            if (map.isEmpty()) null else map to ts
        } catch (_: Exception) {
            null
        }
    }

    fun getLastCurrencyPair(): Pair<String, String> {
        val from = prefs.getString(KEY_CURR_FROM, "USD") ?: "USD"
        val to = prefs.getString(KEY_CURR_TO, "TRY") ?: "TRY"
        return from to to
    }

    fun saveLastCurrencyPair(from: String, to: String) {
        prefs.edit()
            .putString(KEY_CURR_FROM, from)
            .putString(KEY_CURR_TO, to)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "hesap_makinesi_plus_prefs"
        private const val KEY_LANGUAGE = "language"
        private const val KEY_THEME = "theme_mode"
        private const val KEY_ANGLE_MODE = "angle_mode"
        private const val KEY_HAPTICS = "haptics_enabled"
        private const val KEY_CACHED_RATES = "cached_currency_rates"
        private const val KEY_CACHED_RATES_TIME = "cached_currency_rates_time"
        private const val KEY_CURR_FROM = "currency_from"
        private const val KEY_CURR_TO = "currency_to"
    }
}
