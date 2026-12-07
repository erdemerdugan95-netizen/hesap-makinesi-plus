package com.hesapmakinesiplus.app.domain.engine

import com.hesapmakinesiplus.app.domain.model.AppLanguage

expect object NumberFormatter {
    fun decimalSeparator(language: AppLanguage): Char
    fun groupingSeparator(language: AppLanguage): Char
    fun formatNumber(
        value: Double,
        language: AppLanguage = AppLanguage.TURKISH,
        maxFractionDigits: Int = 10
    ): String

    fun formatCurrency(
        value: Double,
        language: AppLanguage = AppLanguage.TURKISH,
        fractionDigits: Int = 2
    ): String

    fun parseInput(raw: String): Double?
}
