package com.hesapmakinesiplus.app.data.local

import com.hesapmakinesiplus.app.data.remote.CurrencyJsonParser
import com.hesapmakinesiplus.app.domain.model.AngleMode
import com.hesapmakinesiplus.app.domain.model.AppLanguage
import com.hesapmakinesiplus.app.domain.model.AppThemeMode
import com.hesapmakinesiplus.app.platform.PreferencesDataSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import platform.Foundation.NSUserDefaults

/**
 * iOS `NSUserDefaults` implementation of [PreferencesDataSource] mirroring the exact keys
 * used by Android's `PreferencesRepository` (`hesap_makinesi_plus_prefs`).
 */
class IosPreferencesDataSource(
    private val defaults: NSUserDefaults = NSUserDefaults.standardUserDefaults
) : PreferencesDataSource {

    private val _language = MutableStateFlow(
        AppLanguage.fromCode(defaults.stringForKey(KEY_LANGUAGE))
    )
    override val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _themeMode = MutableStateFlow(
        AppThemeMode.fromKey(defaults.stringForKey(KEY_THEME))
    )
    override val themeMode: StateFlow<AppThemeMode> = _themeMode.asStateFlow()

    private val _angleMode = MutableStateFlow(
        runCatching {
            AngleMode.valueOf(defaults.stringForKey(KEY_ANGLE_MODE) ?: AngleMode.DEG.name)
        }.getOrDefault(AngleMode.DEG)
    )
    override val angleMode: StateFlow<AngleMode> = _angleMode.asStateFlow()

    private val _hapticsEnabled = MutableStateFlow(
        if (defaults.objectForKey(KEY_HAPTICS) != null) defaults.boolForKey(KEY_HAPTICS) else true
    )
    override val hapticsEnabled: StateFlow<Boolean> = _hapticsEnabled.asStateFlow()

    override fun setLanguage(language: AppLanguage) {
        defaults.setObject(language.code, forKey = KEY_LANGUAGE)
        _language.value = language
    }

    override fun setThemeMode(mode: AppThemeMode) {
        defaults.setObject(mode.key, forKey = KEY_THEME)
        _themeMode.value = mode
    }

    override fun setAngleMode(mode: AngleMode) {
        defaults.setObject(mode.name, forKey = KEY_ANGLE_MODE)
        _angleMode.value = mode
    }

    override fun setHapticsEnabled(enabled: Boolean) {
        defaults.setBool(enabled, forKey = KEY_HAPTICS)
        _hapticsEnabled.value = enabled
    }

    override fun saveCachedRates(rates: Map<String, Double>, timestampMillis: Long) {
        defaults.setObject(CurrencyJsonParser.encodeRatesMap(rates), forKey = KEY_CACHED_RATES)
        defaults.setDouble(timestampMillis.toDouble(), forKey = KEY_CACHED_RATES_TIME)
    }

    override fun loadCachedRates(): Pair<Map<String, Double>, Long>? {
        val raw = defaults.stringForKey(KEY_CACHED_RATES) ?: return null
        val ts = defaults.doubleForKey(KEY_CACHED_RATES_TIME).toLong()
        val decoded = CurrencyJsonParser.decodeRatesMap(raw)
        return if (decoded.isEmpty()) null else decoded to ts
    }

    override fun getLastCurrencyPair(): Pair<String, String> {
        val from = defaults.stringForKey(KEY_CURR_FROM) ?: "USD"
        val to = defaults.stringForKey(KEY_CURR_TO) ?: "TRY"
        return from to to
    }

    override fun saveLastCurrencyPair(from: String, to: String) {
        defaults.setObject(from, forKey = KEY_CURR_FROM)
        defaults.setObject(to, forKey = KEY_CURR_TO)
    }

    companion object {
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
