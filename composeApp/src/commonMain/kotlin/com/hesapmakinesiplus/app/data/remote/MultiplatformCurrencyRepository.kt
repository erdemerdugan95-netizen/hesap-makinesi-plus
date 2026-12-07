package com.hesapmakinesiplus.app.data.remote

import com.hesapmakinesiplus.app.domain.model.CurrencyCatalog
import com.hesapmakinesiplus.app.domain.model.ExchangeRatesState
import com.hesapmakinesiplus.app.platform.PreferencesDataSource
import com.hesapmakinesiplus.app.platform.currentTimeMillis
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Shared multiplatform exchange-rate repository backed by offline [PreferencesDataSource] caching
 * and an injected suspend HTTP text fetcher (e.g., Ktor `Darwin` engine on iOS).
 */
class MultiplatformCurrencyRepository(
    private val preferences: PreferencesDataSource,
    private val fetchUrl: suspend (String) -> String?,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.Default
) {
    private val ioScope = CoroutineScope(SupervisorJob() + ioDispatcher)

    private val _state = MutableStateFlow(
        ExchangeRatesState(
            baseCode = "USD",
            rates = CurrencyCatalog.DEFAULT_RATES_USD,
            lastUpdatedMillis = 0L,
            isOfflineCache = true
        )
    )
    val state: StateFlow<ExchangeRatesState> = _state.asStateFlow()

    init {
        ioScope.launch {
            val cached = preferences.loadCachedRates()
            if (cached != null && _state.value.isOfflineCache && _state.value.lastUpdatedMillis == 0L) {
                _state.value = ExchangeRatesState(
                    baseCode = "USD",
                    rates = cached.first,
                    lastUpdatedMillis = cached.second,
                    isOfflineCache = true
                )
            }
        }
    }

    suspend fun refreshRates(): Boolean {
        _state.value = _state.value.copy(isLoading = true, errorMessage = null)
        return withContext(ioDispatcher) {
            val fetched = fetchOpenErApi() ?: fetchFrankfurter()
            if (fetched != null) {
                val now = currentTimeMillis()
                val merged = CurrencyCatalog.DEFAULT_RATES_USD.toMutableMap().apply { putAll(fetched) }
                preferences.saveCachedRates(merged, now)
                _state.value = ExchangeRatesState(
                    baseCode = "USD",
                    rates = merged,
                    lastUpdatedMillis = now,
                    isOfflineCache = false,
                    isLoading = false,
                    errorMessage = null
                )
                true
            } else {
                _state.value = _state.value.copy(
                    isLoading = false,
                    isOfflineCache = true,
                    errorMessage = "OFFLINE"
                )
                false
            }
        }
    }

    fun convert(amount: Double, fromCode: String, toCode: String): Double {
        val rates = _state.value.rates
        val fromRate = rates[fromCode] ?: 1.0
        val toRate = rates[toCode] ?: 1.0
        if (fromRate <= 0.0) return 0.0
        val usdAmount = amount / fromRate
        return usdAmount * toRate
    }

    private suspend fun fetchOpenErApi(): Map<String, Double>? {
        val body = runCatching { fetchUrl("https://open.er-api.com/v6/latest/USD") }.getOrNull() ?: return null
        return CurrencyJsonParser.extractRatesFromApiResponse(body, requireSuccessResult = true)
    }

    private suspend fun fetchFrankfurter(): Map<String, Double>? {
        val body = runCatching { fetchUrl("https://api.frankfurter.app/latest?from=USD") }.getOrNull() ?: return null
        val parsed = CurrencyJsonParser.extractRatesFromApiResponse(body, requireSuccessResult = false) ?: return null
        return parsed.toMutableMap().apply { put("USD", 1.0) }
    }
}
