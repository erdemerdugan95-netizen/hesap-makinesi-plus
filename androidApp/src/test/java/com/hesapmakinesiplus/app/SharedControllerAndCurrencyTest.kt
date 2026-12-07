package com.hesapmakinesiplus.app

import com.hesapmakinesiplus.app.data.remote.CurrencyJsonParser
import com.hesapmakinesiplus.app.data.remote.MultiplatformCurrencyRepository
import com.hesapmakinesiplus.app.domain.model.AngleMode
import com.hesapmakinesiplus.app.domain.model.AppLanguage
import com.hesapmakinesiplus.app.domain.model.AppThemeMode
import com.hesapmakinesiplus.app.domain.model.CalculatorMode
import com.hesapmakinesiplus.app.domain.model.HistoryItem
import com.hesapmakinesiplus.app.platform.BignumPlatformDecimalFactory
import com.hesapmakinesiplus.app.platform.HistoryDataSource
import com.hesapmakinesiplus.app.platform.PreferencesDataSource
import com.hesapmakinesiplus.app.ui.SharedAppController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SharedControllerAndCurrencyTest {

    private class InMemoryPreferences : PreferencesDataSource {
        private val _language = MutableStateFlow(AppLanguage.TURKISH)
        private val _theme = MutableStateFlow(AppThemeMode.LIGHT)
        private val _angle = MutableStateFlow(AngleMode.DEG)
        private val _haptics = MutableStateFlow(true)
        private var cachedRates: Pair<Map<String, Double>, Long>? = null
        private var currencyPair = "USD" to "TRY"

        override val language: StateFlow<AppLanguage> = _language.asStateFlow()
        override val themeMode: StateFlow<AppThemeMode> = _theme.asStateFlow()
        override val angleMode: StateFlow<AngleMode> = _angle.asStateFlow()
        override val hapticsEnabled: StateFlow<Boolean> = _haptics.asStateFlow()

        override fun setLanguage(language: AppLanguage) { _language.value = language }
        override fun setThemeMode(mode: AppThemeMode) { _theme.value = mode }
        override fun setAngleMode(mode: AngleMode) { _angle.value = mode }
        override fun setHapticsEnabled(enabled: Boolean) { _haptics.value = enabled }
        override fun saveCachedRates(rates: Map<String, Double>, timestampMillis: Long) {
            cachedRates = rates to timestampMillis
        }
        override fun loadCachedRates(): Pair<Map<String, Double>, Long>? = cachedRates
        override fun getLastCurrencyPair(): Pair<String, String> = currencyPair
        override fun saveLastCurrencyPair(from: String, to: String) { currencyPair = from to to }
    }

    private class InMemoryHistory : HistoryDataSource {
        private val _history = MutableStateFlow<List<HistoryItem>>(emptyList())
        override val history: StateFlow<List<HistoryItem>> = _history.asStateFlow()
        private var nextId = 1L

        override suspend fun insert(expression: String, result: String, mode: CalculatorMode) {
            val item = HistoryItem(id = nextId++, expression = expression, result = result, mode = mode)
            _history.value = listOf(item) + _history.value
        }

        override suspend fun deleteById(id: Long) {
            _history.value = _history.value.filterNot { it.id == id }
        }

        override suspend fun clearAll() {
            _history.value = emptyList()
        }
    }

    @Test
    fun currencyJsonParser_andMultiplatformRepo_parseAndConvertCorrectly() = kotlinx.coroutines.runBlocking {
        val raw = mapOf("USD" to 1.0, "TRY" to 35.5, "EUR" to 0.9)
        val encoded = CurrencyJsonParser.encodeRatesMap(raw)
        val decoded = CurrencyJsonParser.decodeRatesMap(encoded)
        assertEquals(35.5, decoded["TRY"]!!, 1e-6)

        val prefs = InMemoryPreferences()
        val repo = MultiplatformCurrencyRepository(
            preferences = prefs,
            fetchUrl = { url ->
                if (url.contains("open.er-api.com")) {
                    """{"result":"success","rates":{"USD":1,"TRY":36.0,"EUR":0.9}}"""
                } else null
            }
        )
        assertTrue(repo.refreshRates())
        assertFalse(repo.state.value.isOfflineCache)
        assertNotNull(prefs.loadCachedRates())
        assertEquals(400.0, repo.convert(10.0, "EUR", "TRY"), 1e-6)
    }

    @Test
    fun sharedAppController_calculatesPersistsHistoryAndSwitchesArabicRtlFormatting() = kotlinx.coroutines.runBlocking {
        val prefs = InMemoryPreferences()
        val history = InMemoryHistory()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        val repo = MultiplatformCurrencyRepository(prefs, fetchUrl = { null })
        val controller = SharedAppController(prefs, history, repo, scope, BignumPlatformDecimalFactory)

        // Turkish formatting check: 1234.5 + 0.5 = 1.235
        "1234".forEach { controller.onDigit(it.toString()) }
        controller.onDecimal()
        controller.onDigit("5")
        controller.onOperator("+")
        controller.onDigit("0")
        controller.onDecimal()
        controller.onDigit("5")
        controller.onEquals()

        assertEquals("1.235", controller.calcState.value.displayResult)
        delay(50)
        assertEquals(1, history.history.value.size)

        // Language switch to Arabic keeps comma grouping and updates theme/haptics cleanly
        controller.setLanguage(AppLanguage.ARABIC)
        controller.setThemeMode(AppThemeMode.DARK)
        controller.setHapticsEnabled(false)
        assertEquals(AppLanguage.ARABIC, controller.language.value)
        assertEquals("1,235", controller.calcState.value.displayResult)
        assertEquals(AppThemeMode.DARK, controller.themeMode.value)
        assertFalse(controller.hapticsEnabled.value)
    }
}
