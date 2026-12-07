package com.hesapmakinesiplus.app.platform

import com.hesapmakinesiplus.app.domain.model.AngleMode
import com.hesapmakinesiplus.app.domain.model.AppLanguage
import com.hesapmakinesiplus.app.domain.model.AppThemeMode
import com.hesapmakinesiplus.app.domain.model.CalculatorMode
import com.hesapmakinesiplus.app.domain.model.HistoryItem
import kotlinx.coroutines.flow.StateFlow

/**
 * Multiplatform storage contract for calculation history.
 */
interface HistoryDataSource {
    val history: StateFlow<List<HistoryItem>>
    suspend fun insert(expression: String, result: String, mode: CalculatorMode)
    suspend fun deleteById(id: Long)
    suspend fun clearAll()
}

/**
 * Multiplatform storage contract for user settings and offline currency rate cache.
 */
interface PreferencesDataSource {
    val language: StateFlow<AppLanguage>
    val themeMode: StateFlow<AppThemeMode>
    val angleMode: StateFlow<AngleMode>
    val hapticsEnabled: StateFlow<Boolean>
    fun setLanguage(language: AppLanguage)
    fun setThemeMode(mode: AppThemeMode)
    fun setAngleMode(mode: AngleMode)
    fun setHapticsEnabled(enabled: Boolean)
    fun saveCachedRates(rates: Map<String, Double>, timestampMillis: Long)
    fun loadCachedRates(): Pair<Map<String, Double>, Long>?
    fun getLastCurrencyPair(): Pair<String, String>
    fun saveLastCurrencyPair(from: String, to: String)
}
