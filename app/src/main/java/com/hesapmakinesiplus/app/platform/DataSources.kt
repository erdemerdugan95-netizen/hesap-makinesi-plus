package com.hesapmakinesiplus.app.platform

import com.hesapmakinesiplus.app.data.local.HistoryDatabaseHelper
import com.hesapmakinesiplus.app.data.local.PreferencesRepository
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

/**
 * Android adapter delegating directly to the existing SQLiteOpenHelper database
 * (`hesap_makinesi_plus.db`, v1) so upgrades preserve 100% of user calculation history.
 */
class AndroidHistoryDataSource(
    private val helper: HistoryDatabaseHelper
) : HistoryDataSource {
    override val history: StateFlow<List<HistoryItem>> get() = helper.history

    override suspend fun insert(expression: String, result: String, mode: CalculatorMode) =
        helper.insert(expression, result, mode)

    override suspend fun deleteById(id: Long) = helper.deleteById(id)

    override suspend fun clearAll() = helper.clearAll()
}

/**
 * Android adapter delegating directly to SharedPreferences (`hesap_makinesi_plus_prefs`)
 * so upgrades preserve 100% of existing user preferences and cached currency rates.
 */
class AndroidPreferencesDataSource(
    private val repository: PreferencesRepository
) : PreferencesDataSource {
    override val language: StateFlow<AppLanguage> get() = repository.language
    override val themeMode: StateFlow<AppThemeMode> get() = repository.themeMode
    override val angleMode: StateFlow<AngleMode> get() = repository.angleMode
    override val hapticsEnabled: StateFlow<Boolean> get() = repository.hapticsEnabled

    override fun setLanguage(language: AppLanguage) = repository.setLanguage(language)
    override fun setThemeMode(mode: AppThemeMode) = repository.setThemeMode(mode)
    override fun setAngleMode(mode: AngleMode) = repository.setAngleMode(mode)
    override fun setHapticsEnabled(enabled: Boolean) = repository.setHapticsEnabled(enabled)

    override fun saveCachedRates(rates: Map<String, Double>, timestampMillis: Long) =
        repository.saveCachedRates(rates, timestampMillis)

    override fun loadCachedRates(): Pair<Map<String, Double>, Long>? =
        repository.loadCachedRates()

    override fun getLastCurrencyPair(): Pair<String, String> =
        repository.getLastCurrencyPair()

    override fun saveLastCurrencyPair(from: String, to: String) =
        repository.saveLastCurrencyPair(from, to)
}
