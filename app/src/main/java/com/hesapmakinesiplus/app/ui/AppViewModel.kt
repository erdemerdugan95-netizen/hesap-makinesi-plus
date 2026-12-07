package com.hesapmakinesiplus.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hesapmakinesiplus.app.HesapMakinesiApp
import com.hesapmakinesiplus.app.domain.engine.MathErrorType
import com.hesapmakinesiplus.app.domain.engine.MathEvalResult
import com.hesapmakinesiplus.app.domain.engine.MathExpressionEngine
import com.hesapmakinesiplus.app.domain.engine.NumberFormatter
import com.hesapmakinesiplus.app.domain.model.AngleMode
import com.hesapmakinesiplus.app.domain.model.AppLanguage
import com.hesapmakinesiplus.app.domain.model.AppThemeMode
import com.hesapmakinesiplus.app.domain.model.CalculatorMode
import com.hesapmakinesiplus.app.domain.model.ExchangeRatesState
import com.hesapmakinesiplus.app.domain.model.HistoryItem
import com.hesapmakinesiplus.app.ui.components.MainTab
import com.hesapmakinesiplus.app.ui.strings.AppStrings
import com.hesapmakinesiplus.app.ui.strings.stringsFor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ConverterSubScreen {
    HUB,
    CURRENCY,
    UNIT,
    PERCENTAGE,
    DISCOUNT,
    LOAN,
    VAT
}

data class CalculatorUiState(
    val rawExpression: String = "",
    val lastExpression: String = "",
    val displayResult: String = "0",
    val previewResult: String = "",
    val justEvaluated: Boolean = false,
    val errorType: MathErrorType? = null,
    val isScientific: Boolean = false,
    val isInverseTrig: Boolean = false
)

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as HesapMakinesiApp
    private val prefs = app.preferencesRepository
    private val historyDb = app.historyDatabase
    val currencyRepo = app.currencyRepository

    val language: StateFlow<AppLanguage> = prefs.language
    val themeMode: StateFlow<AppThemeMode> = prefs.themeMode
    val angleMode: StateFlow<AngleMode> = prefs.angleMode
    val hapticsEnabled: StateFlow<Boolean> = prefs.hapticsEnabled
    val historyItems: StateFlow<List<HistoryItem>> = historyDb.history
    val exchangeRates: StateFlow<ExchangeRatesState> = currencyRepo.state

    private val _currentTab = MutableStateFlow(MainTab.CALCULATOR)
    val currentTab: StateFlow<MainTab> = _currentTab.asStateFlow()

    private val _converterSubScreen = MutableStateFlow(ConverterSubScreen.HUB)
    val converterSubScreen: StateFlow<ConverterSubScreen> = _converterSubScreen.asStateFlow()

    private val _calcState = MutableStateFlow(CalculatorUiState())
    val calcState: StateFlow<CalculatorUiState> = _calcState.asStateFlow()

    init {
        // Refresh currency rates quietly in background on launch; fails gracefully offline
        viewModelScope.launch {
            currencyRepo.refreshRates()
        }
    }

    fun selectTab(tab: MainTab) {
        _currentTab.value = tab
    }

    fun openConverterTool(tool: ConverterSubScreen) {
        _converterSubScreen.value = tool
    }

    fun backToConvertersHub() {
        _converterSubScreen.value = ConverterSubScreen.HUB
    }

    fun setLanguage(lang: AppLanguage) {
        prefs.setLanguage(lang)
        reformatCurrentDisplay()
    }

    fun setThemeMode(mode: AppThemeMode) {
        prefs.setThemeMode(mode)
    }

    fun toggleAngleMode() {
        val next = if (angleMode.value == AngleMode.DEG) AngleMode.RAD else AngleMode.DEG
        prefs.setAngleMode(next)
        recomputeLivePreview(_calcState.value.rawExpression)
    }

    fun setHapticsEnabled(enabled: Boolean) {
        prefs.setHapticsEnabled(enabled)
    }

    fun toggleScientificMode() {
        _calcState.update { it.copy(isScientific = !it.isScientific) }
    }

    fun toggleInverseTrig() {
        _calcState.update { it.copy(isInverseTrig = !it.isInverseTrig) }
    }

    fun onDigit(digit: String) {
        _calcState.update { state ->
            val base = if (state.justEvaluated || state.errorType != null) "" else state.rawExpression
            val nextRaw = if (base == "0" && digit != "0") digit else if (base == "0" && digit == "0") "0" else base + digit
            buildUpdatedState(
                rawExpression = nextRaw,
                lastExpression = if (state.justEvaluated) "" else state.lastExpression,
                justEvaluated = false,
                isScientific = state.isScientific,
                isInverseTrig = state.isInverseTrig
            )
        }
    }

    fun onDecimal() {
        _calcState.update { state ->
            val base = if (state.justEvaluated || state.errorType != null) "0" else state.rawExpression.ifEmpty { "0" }
            // Check current number token for existing decimal point
            val lastOpIndex = base.indexOfLast { it in charArrayOf('+', '-', '×', '÷', '*', '/', '(', '^') }
            val currentToken = base.substring(lastOpIndex + 1)
            if (currentToken.contains('.') || currentToken.contains(',')) {
                return@update state
            }
            val nextRaw = if (currentToken.isEmpty()) "${base}0." else "$base."
            buildUpdatedState(
                rawExpression = nextRaw,
                lastExpression = if (state.justEvaluated) "" else state.lastExpression,
                justEvaluated = false,
                isScientific = state.isScientific,
                isInverseTrig = state.isInverseTrig
            )
        }
    }

    fun onOperator(op: String) {
        _calcState.update { state ->
            if (state.errorType != null) return@update state
            val base = if (state.justEvaluated) {
                state.rawExpression.ifEmpty { "0" }
            } else {
                state.rawExpression
            }

            if (base.isEmpty()) {
                return@update if (op == "-") {
                    buildUpdatedState("-", "", false, state.isScientific, state.isInverseTrig)
                } else {
                    state
                }
            }

            val lastChar = base.last()
            val binaryOps = setOf('+', '-', '×', '÷', '^')
            val nextRaw = when {
                lastChar in binaryOps -> {
                    if (op == "-" && lastChar != '-') {
                        base + op
                    } else if (base.length >= 2 && base[base.length - 2] in binaryOps && lastChar == '-') {
                        base.dropLast(2) + op
                    } else {
                        base.dropLast(1) + op
                    }
                }
                lastChar == '(' && op != "-" -> base
                else -> base + op
            }

            buildUpdatedState(
                rawExpression = nextRaw,
                lastExpression = if (state.justEvaluated) "" else state.lastExpression,
                justEvaluated = false,
                isScientific = state.isScientific,
                isInverseTrig = state.isInverseTrig
            )
        }
    }

    fun onPercent() {
        _calcState.update { state ->
            if (state.errorType != null) return@update state
            val base = state.rawExpression
            if (base.isEmpty()) return@update state
            val last = base.last()
            if (last.isDigit() || last == ')' || last == 'π' || last == 'e' || last == '!') {
                buildUpdatedState(
                    rawExpression = "$base%",
                    lastExpression = if (state.justEvaluated) "" else state.lastExpression,
                    justEvaluated = false,
                    isScientific = state.isScientific,
                    isInverseTrig = state.isInverseTrig
                )
            } else {
                state
            }
        }
    }

    fun onScientificToken(token: String) {
        _calcState.update { state ->
            val base = if (state.justEvaluated || state.errorType != null) "" else state.rawExpression
            val nextRaw = when (token) {
                "x2" -> if (base.isEmpty()) "0^2" else "$base^2"
                "x3" -> if (base.isEmpty()) "0^3" else "$base^3"
                "xy" -> if (base.isEmpty()) "0^" else "$base^"
                "1/x" -> if (base.isEmpty()) "1÷" else "1÷($base)"
                "!" -> if (base.isEmpty()) "0!" else "$base!"
                else -> base + token
            }
            buildUpdatedState(
                rawExpression = nextRaw,
                lastExpression = if (state.justEvaluated) "" else state.lastExpression,
                justEvaluated = false,
                isScientific = state.isScientific,
                isInverseTrig = state.isInverseTrig
            )
        }
    }

    fun onBackspace() {
        _calcState.update { state ->
            if (state.errorType != null || state.justEvaluated) {
                return@update CalculatorUiState(
                    isScientific = state.isScientific,
                    isInverseTrig = state.isInverseTrig
                )
            }
            val raw = state.rawExpression
            if (raw.isEmpty()) return@update state
            // Remove whole function name if trailing e.g. "sin("
            val funcSuffixes = listOf("asin(", "acos(", "atan(", "sqrt(", "cbrt(", "sin(", "cos(", "tan(", "log(", "ln(", "abs(")
            val matchedSuffix = funcSuffixes.firstOrNull { raw.endsWith(it) }
            val nextRaw = if (matchedSuffix != null) {
                raw.dropLast(matchedSuffix.length)
            } else {
                raw.dropLast(1)
            }
            buildUpdatedState(
                rawExpression = nextRaw,
                lastExpression = state.lastExpression,
                justEvaluated = false,
                isScientific = state.isScientific,
                isInverseTrig = state.isInverseTrig
            )
        }
    }

    fun onClear() {
        _calcState.update { state ->
            CalculatorUiState(
                isScientific = state.isScientific,
                isInverseTrig = state.isInverseTrig
            )
        }
    }

    fun onEquals() {
        val state = _calcState.value
        val raw = state.rawExpression
        if (raw.isEmpty() || state.errorType != null) return

        val trimmedRaw = raw.trimEnd('+', '-', '×', '÷', '^')
        if (trimmedRaw.isEmpty()) return

        val lang = language.value
        when (val eval = MathExpressionEngine.evaluate(trimmedRaw, angleMode.value, autoCloseParentheses = true)) {
            is MathEvalResult.Success -> {
                val formattedExpr = NumberFormatter.formatExpressionForDisplay(trimmedRaw, lang)
                val formattedRes = NumberFormatter.formatNumber(eval.value, lang)
                val rawPlain = NumberFormatter.cleanDouble(eval.value).let {
                    if (it % 1.0 == 0.0 && kotlin.math.abs(it) < 1e12) it.toLong().toString() else it.toString()
                }
                val mode = if (state.isScientific) CalculatorMode.SCIENTIFIC else CalculatorMode.STANDARD

                // Save to persistent SQLite history if it's an actual calculation (not just pressing = on "5")
                if (trimmedRaw != rawPlain) {
                    viewModelScope.launch {
                        historyDb.insert(
                            expression = formattedExpr,
                            result = formattedRes,
                            mode = mode
                        )
                    }
                }

                _calcState.value = CalculatorUiState(
                    rawExpression = rawPlain,
                    lastExpression = formattedExpr,
                    displayResult = formattedRes,
                    previewResult = "",
                    justEvaluated = true,
                    errorType = null,
                    isScientific = state.isScientific,
                    isInverseTrig = state.isInverseTrig
                )
            }
            is MathEvalResult.Error -> {
                val formattedExpr = NumberFormatter.formatExpressionForDisplay(trimmedRaw, lang)
                _calcState.value = state.copy(
                    lastExpression = formattedExpr,
                    displayResult = errorText(eval.type, stringsFor(lang)),
                    previewResult = "",
                    errorType = eval.type,
                    justEvaluated = true
                )
            }
        }
    }

    fun loadFromHistory(item: HistoryItem) {
        val lang = language.value
        val parsed = NumberFormatter.parseFormattedNumber(item.result, lang)
            ?: NumberFormatter.parseInput(item.result)
        val rawPlain = if (parsed != null) {
            if (parsed % 1.0 == 0.0 && kotlin.math.abs(parsed) < 1e12) parsed.toLong().toString() else parsed.toString()
        } else {
            "0"
        }
        _calcState.update { state ->
            CalculatorUiState(
                rawExpression = rawPlain,
                lastExpression = item.expression,
                displayResult = parsed?.let { NumberFormatter.formatNumber(it, lang) } ?: item.result,
                previewResult = "",
                justEvaluated = true,
                isScientific = item.mode == CalculatorMode.SCIENTIFIC || state.isScientific,
                isInverseTrig = state.isInverseTrig
            )
        }
        _currentTab.value = MainTab.CALCULATOR
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch {
            historyDb.deleteById(id)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            historyDb.clearAll()
        }
    }

    fun refreshCurrencies() {
        viewModelScope.launch {
            currencyRepo.refreshRates()
        }
    }

    fun getLastCurrencyPair(): Pair<String, String> = prefs.getLastCurrencyPair()

    fun saveCurrencyPair(from: String, to: String) {
        prefs.saveLastCurrencyPair(from, to)
    }

    private fun reformatCurrentDisplay() {
        val state = _calcState.value
        val lang = language.value
        if (state.errorType != null) {
            _calcState.value = state.copy(displayResult = errorText(state.errorType, stringsFor(lang)))
            return
        }
        if (state.justEvaluated && state.rawExpression.isNotEmpty()) {
            val v = state.rawExpression.toDoubleOrNull()
            if (v != null) {
                _calcState.value = state.copy(displayResult = NumberFormatter.formatNumber(v, lang))
            }
        } else {
            _calcState.value = buildUpdatedState(
                rawExpression = state.rawExpression,
                lastExpression = state.lastExpression,
                justEvaluated = state.justEvaluated,
                isScientific = state.isScientific,
                isInverseTrig = state.isInverseTrig
            )
        }
    }

    private fun recomputeLivePreview(raw: String) {
        val state = _calcState.value
        if (!state.justEvaluated) {
            _calcState.value = buildUpdatedState(
                rawExpression = raw,
                lastExpression = state.lastExpression,
                justEvaluated = false,
                isScientific = state.isScientific,
                isInverseTrig = state.isInverseTrig
            )
        }
    }

    private fun buildUpdatedState(
        rawExpression: String,
        lastExpression: String,
        justEvaluated: Boolean,
        isScientific: Boolean,
        isInverseTrig: Boolean
    ): CalculatorUiState {
        val lang = language.value
        val display = if (rawExpression.isEmpty()) {
            "0"
        } else {
            NumberFormatter.formatExpressionForDisplay(rawExpression, lang)
        }

        val trimmed = rawExpression.trimEnd('+', '-', '×', '÷', '^')
        val isPlainLiteral = trimmed.toDoubleOrNull() != null
        val preview = if (rawExpression.isNotEmpty() && trimmed.isNotEmpty() && !isPlainLiteral) {
            when (val eval = MathExpressionEngine.evaluate(trimmed, angleMode.value, autoCloseParentheses = true)) {
                is MathEvalResult.Success -> NumberFormatter.formatNumber(eval.value, lang)
                else -> ""
            }
        } else ""

        return CalculatorUiState(
            rawExpression = rawExpression,
            lastExpression = lastExpression,
            displayResult = display,
            previewResult = preview,
            justEvaluated = justEvaluated,
            errorType = null,
            isScientific = isScientific,
            isInverseTrig = isInverseTrig
        )
    }

    private fun errorText(type: MathErrorType, strings: AppStrings): String = when (type) {
        MathErrorType.DIVISION_BY_ZERO -> strings.errDivZero
        MathErrorType.DOMAIN_ERROR -> strings.errDomain
        MathErrorType.SYNTAX_ERROR -> strings.errSyntax
        MathErrorType.OVERFLOW -> strings.errOverflow
    }
}
