package com.hesapmakinesiplus.app.data.remote

import com.hesapmakinesiplus.app.data.local.PreferencesRepository
import com.hesapmakinesiplus.app.domain.model.CurrencyInfo
import com.hesapmakinesiplus.app.domain.model.ExchangeRatesState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

class CurrencyRepository(private val preferences: PreferencesRepository) {

    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _state = MutableStateFlow(
        ExchangeRatesState(
            baseCode = "USD",
            rates = DEFAULT_RATES_USD,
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
        return withContext(Dispatchers.IO) {
            val fetched = fetchFromOpenErApi() ?: fetchFromFrankfurter()
            if (fetched != null) {
                val now = System.currentTimeMillis()
                val merged = DEFAULT_RATES_USD.toMutableMap().apply { putAll(fetched) }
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

    private fun fetchFromOpenErApi(): Map<String, Double>? {
        return try {
            val url = URL("https://open.er-api.com/v6/latest/USD")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 8000
                requestMethod = "GET"
                setRequestProperty("Accept", "application/json")
            }
            if (conn.responseCode !in 200..299) {
                conn.disconnect()
                return null
            }
            val body = BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
            conn.disconnect()
            val json = JSONObject(body)
            if (json.optString("result") != "success") return null
            val ratesObj = json.getJSONObject("rates")
            parseRatesJson(ratesObj)
        } catch (_: Exception) {
            null
        }
    }

    private fun fetchFromFrankfurter(): Map<String, Double>? {
        return try {
            val url = URL("https://api.frankfurter.app/latest?from=USD")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 8000
                requestMethod = "GET"
                setRequestProperty("Accept", "application/json")
            }
            if (conn.responseCode !in 200..299) {
                conn.disconnect()
                return null
            }
            val body = BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
            conn.disconnect()
            val json = JSONObject(body)
            val ratesObj = json.getJSONObject("rates")
            val map = parseRatesJson(ratesObj).toMutableMap()
            map["USD"] = 1.0
            map
        } catch (_: Exception) {
            null
        }
    }

    private fun parseRatesJson(obj: JSONObject): Map<String, Double> {
        val result = mutableMapOf<String, Double>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val code = keys.next()
            val v = obj.optDouble(code, Double.NaN)
            if (!v.isNaN() && v > 0.0) {
                result[code] = v
            }
        }
        return result
    }

    companion object {
        val SUPPORTED_CURRENCIES = listOf(
            CurrencyInfo("TRY", "Türk Lirası", "Turkish Lira", "الليرة التركية", "₺", "🇹🇷"),
            CurrencyInfo("USD", "ABD Doları", "US Dollar", "الدولار الأمريكي", "$", "🇺🇸"),
            CurrencyInfo("EUR", "Euro", "Euro", "اليورو", "€", "🇪🇺"),
            CurrencyInfo("GBP", "İngiliz Sterlini", "British Pound", "الجنيه الإسترليني", "£", "🇬🇧"),
            CurrencyInfo("CHF", "İsviçre Frangı", "Swiss Franc", "الفرنك السويسري", "CHF", "🇨🇭"),
            CurrencyInfo("JPY", "Japon Yeni", "Japanese Yen", "الين الياباني", "¥", "🇯🇵"),
            CurrencyInfo("SAR", "Suudi Riyali", "Saudi Riyal", "الريال السعودي", "﷼", "🇸🇦"),
            CurrencyInfo("AED", "BAE Dirhemi", "UAE Dirham", "الدرهم الإماراتي", "د.إ", "🇦🇪"),
            CurrencyInfo("CAD", "Kanada Doları", "Canadian Dollar", "الدولار الكندي", "C$", "🇨🇦"),
            CurrencyInfo("AUD", "Avustralya Doları", "Australian Dollar", "الدولار الأسترالي", "A$", "🇦🇺"),
            CurrencyInfo("CNY", "Çin Yuanı", "Chinese Yuan", "اليوان الصيني", "¥", "🇨🇳"),
            CurrencyInfo("RUB", "Rus Rublesi", "Russian Ruble", "الروبل الروسي", "₽", "🇷🇺"),
            CurrencyInfo("AZN", "Azerbaycan Manatı", "Azerbaijani Manat", "المانات الأذربيجاني", "₼", "🇦🇿"),
            CurrencyInfo("QAR", "Katar Riyali", "Qatari Riyal", "الريال القطري", "﷼", "🇶🇦"),
            CurrencyInfo("KWD", "Kuveyt Dinarı", "Kuwaiti Dinar", "الدينار الكويتي", "د.ك", "🇰🇼"),
            CurrencyInfo("SEK", "İsveç Kronu", "Swedish Krona", "الكرونة السويدية", "kr", "🇸🇪"),
            CurrencyInfo("NOK", "Norveç Kronu", "Norwegian Krone", "الكرونة النرويجية", "kr", "🇳🇴"),
            CurrencyInfo("DKK", "Danimarka Kronu", "Danish Krone", "الكرونة الدنماركية", "kr", "🇩🇰"),
            CurrencyInfo("PLN", "Polonya Zlotisi", "Polish Zloty", "الزلوتي البولندي", "zł", "🇵🇱"),
            CurrencyInfo("BGN", "Bulgar Levası", "Bulgarian Lev", "الليف البلغاري", "лв", "🇧🇬"),
            CurrencyInfo("RON", "Rumen Leyi", "Romanian Leu", "الليو الروماني", "lei", "🇷🇴"),
            CurrencyInfo("INR", "Hint Rupisi", "Indian Rupee", "الروبية الهندية", "₹", "🇮🇳"),
            CurrencyInfo("KRW", "Güney Kore Wonu", "South Korean Won", "الوون الكوري الجنوبي", "₩", "🇰🇷"),
            CurrencyInfo("BRL", "Brezilya Reali", "Brazilian Real", "الريال البرازيلي", "R$", "🇧🇷")
        )

        // Built-in fallback rates (base USD) so currency conversion works even before first network call
        private val DEFAULT_RATES_USD = mapOf(
            "USD" to 1.0,
            "TRY" to 35.20,
            "EUR" to 0.92,
            "GBP" to 0.79,
            "CHF" to 0.88,
            "JPY" to 154.0,
            "SAR" to 3.75,
            "AED" to 3.6725,
            "CAD" to 1.40,
            "AUD" to 1.54,
            "CNY" to 7.25,
            "RUB" to 99.0,
            "AZN" to 1.70,
            "QAR" to 3.64,
            "KWD" to 0.307,
            "SEK" to 10.95,
            "NOK" to 11.05,
            "DKK" to 6.87,
            "PLN" to 4.05,
            "BGN" to 1.80,
            "RON" to 4.58,
            "INR" to 84.5,
            "KRW" to 1400.0,
            "BRL" to 5.85
        )
    }
}
