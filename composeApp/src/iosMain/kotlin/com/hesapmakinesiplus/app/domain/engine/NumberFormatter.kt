package com.hesapmakinesiplus.app.domain.engine

import com.hesapmakinesiplus.app.domain.model.AppLanguage
import com.hesapmakinesiplus.app.platform.IosNumberFormatterDelegate

actual object NumberFormatter {
    actual fun decimalSeparator(language: AppLanguage): Char =
        IosNumberFormatterDelegate.decimalSeparator(language)

    actual fun groupingSeparator(language: AppLanguage): Char =
        IosNumberFormatterDelegate.groupingSeparator(language)

    actual fun formatNumber(
        value: Double,
        language: AppLanguage,
        maxFractionDigits: Int
    ): String = IosNumberFormatterDelegate.formatNumber(value, language, maxFractionDigits)

    actual fun formatCurrency(
        value: Double,
        language: AppLanguage,
        fractionDigits: Int
    ): String = IosNumberFormatterDelegate.formatCurrency(value, language, fractionDigits)

    actual fun parseInput(raw: String): Double? =
        IosNumberFormatterDelegate.parseInput(raw)
}
