package com.hesapmakinesiplus.app.domain.model

import com.hesapmakinesiplus.app.platform.currentTimeMillis

enum class AppLanguage(val code: String) {
    TURKISH("tr"),
    ENGLISH("en"),
    ARABIC("ar");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: TURKISH
    }
}

enum class AppThemeMode(val key: String) {
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromKey(key: String?): AppThemeMode =
            entries.firstOrNull { it.key == key } ?: LIGHT
    }
}

enum class AngleMode {
    DEG,
    RAD
}

enum class CalculatorMode {
    STANDARD,
    SCIENTIFIC
}

data class HistoryItem(
    val id: Long = 0L,
    val expression: String,
    val result: String,
    val mode: CalculatorMode = CalculatorMode.STANDARD,
    val timestampMillis: Long = currentTimeMillis()
)

data class CurrencyInfo(
    val code: String,
    val nameTr: String,
    val nameEn: String,
    val nameAr: String,
    val symbol: String,
    val flag: String
) {
    fun localizedName(language: AppLanguage): String = when (language) {
        AppLanguage.TURKISH -> nameTr
        AppLanguage.ENGLISH -> nameEn
        AppLanguage.ARABIC -> nameAr
    }
}

data class ExchangeRatesState(
    val baseCode: String = "USD",
    val rates: Map<String, Double> = emptyMap(),
    val lastUpdatedMillis: Long = 0L,
    val isOfflineCache: Boolean = true,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

enum class UnitCategory {
    LENGTH,
    WEIGHT,
    AREA,
    VOLUME,
    TEMPERATURE,
    SPEED,
    DATA,
    TIME
}

data class UnitDef(
    val id: String,
    val symbol: String,
    val nameTr: String,
    val nameEn: String,
    val nameAr: String,
    val category: UnitCategory,
    /** Factor to multiply by to get the category's base unit (unused for temperature). */
    val toBaseFactor: Double = 1.0
) {
    fun localizedName(language: AppLanguage): String = when (language) {
        AppLanguage.TURKISH -> nameTr
        AppLanguage.ENGLISH -> nameEn
        AppLanguage.ARABIC -> nameAr
    }
}

enum class PercentageMode {
    PERCENT_OF,       // X'in %Y'si
    WHAT_PERCENT,     // X, Y'nin % kaçı
    PERCENT_CHANGE,   // X'ten Y'ye % değişim
    ADD_SUB_PERCENT   // X'e %Y ekle / çıkar
}

data class PercentageResult(
    val primaryValue: Double,
    val secondaryValue: Double? = null
)

data class DiscountResult(
    val originalPrice: Double,
    val finalPrice: Double,
    val totalSavings: Double,
    val effectiveDiscountPercent: Double,
    val vatAmount: Double = 0.0
)

enum class VatDirection {
    EXCLUDED_TO_INCLUDED,
    INCLUDED_TO_EXCLUDED
}

data class VatResult(
    val netAmount: Double,
    val vatAmount: Double,
    val grossAmount: Double,
    val ratePercent: Double
)

data class AmortizationRow(
    val month: Int,
    val payment: Double,
    val principalPart: Double,
    val interestPart: Double,
    val taxPart: Double,
    val remainingBalance: Double
)

data class LoanResult(
    val monthlyPayment: Double,
    val totalPayment: Double,
    val totalInterest: Double,
    val totalTax: Double,
    val effectiveMonthlyRatePercent: Double,
    val schedule: List<AmortizationRow>
)
