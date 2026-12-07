package com.hesapmakinesiplus.app.ui

import com.hesapmakinesiplus.app.domain.engine.MathErrorType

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
