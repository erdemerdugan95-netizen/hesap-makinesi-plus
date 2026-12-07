package com.hesapmakinesiplus.app.domain.engine

import com.hesapmakinesiplus.app.domain.model.AppLanguage
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs

object NumberFormatter {

    private val trSymbols = DecimalFormatSymbols(Locale.forLanguageTag("tr-TR")).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }

    private val enSymbols = DecimalFormatSymbols(Locale.US).apply {
        groupingSeparator = ','
        decimalSeparator = '.'
    }

    fun decimalSeparator(language: AppLanguage): Char =
        if (language == AppLanguage.TURKISH) ',' else '.'

    fun groupingSeparator(language: AppLanguage): Char =
        if (language == AppLanguage.TURKISH) '.' else ','

    /**
     * Cleans IEEE-754 floating point artifacts (e.g., 0.1 + 0.2 = 0.30000000000000004 -> 0.3)
     * and formats with locale thousand separators.
     */
    fun formatNumber(
        value: Double,
        language: AppLanguage = AppLanguage.TURKISH,
        maxFractionDigits: Int = 10
    ): String {
        if (value.isNaN() || value.isInfinite()) return "Error"
        val cleaned = cleanDouble(value)
        if (cleaned == 0.0) return "0"

        val absVal = abs(cleaned)
        if (absVal >= 1e12 || (absVal > 0 && absVal < 1e-8)) {
            val sciSymbols = if (language == AppLanguage.TURKISH) trSymbols else enSymbols
            val pattern = "0." + "#".repeat(6) + "E0"
            return DecimalFormat(pattern, sciSymbols).format(cleaned)
        }

        val bd = BigDecimal.valueOf(cleaned)
            .setScale(maxFractionDigits, RoundingMode.HALF_UP)
            .stripTrailingZeros()

        val symbols = if (language == AppLanguage.TURKISH) trSymbols else enSymbols
        val df = DecimalFormat("#,##0." + "#".repeat(maxFractionDigits), symbols).apply {
            isGroupingUsed = true
        }
        return df.format(bd)
    }

    fun formatCurrency(
        value: Double,
        language: AppLanguage = AppLanguage.TURKISH,
        fractionDigits: Int = 2
    ): String {
        if (value.isNaN() || value.isInfinite()) return "0"
        val cleaned = cleanDouble(value)
        val symbols = if (language == AppLanguage.TURKISH) trSymbols else enSymbols
        val pattern = if (fractionDigits > 0) "#,##0." + "0".repeat(fractionDigits) else "#,##0"
        return DecimalFormat(pattern, symbols).format(cleaned)
    }

    fun cleanDouble(value: Double): Double {
        if (value.isNaN() || value.isInfinite()) return value
        if (abs(value) < 1e-13) return 0.0
        val bd = BigDecimal(value, MathContext(13, RoundingMode.HALF_UP))
        val rounded = bd.toDouble()
        return if (rounded == -0.0) 0.0 else rounded
    }

    /**
     * Parses a user-entered string from a text field (e.g., "3.5", "3,5", "1.234,56", "1,234.56").
     */
    fun parseInput(raw: String): Double? {
        val trimmed = raw.trim().replace(" ", "")
        if (trimmed.isEmpty()) return null
        val normalized = when {
            trimmed.contains(',') && trimmed.contains('.') -> {
                val lastComma = trimmed.lastIndexOf(',')
                val lastDot = trimmed.lastIndexOf('.')
                if (lastComma > lastDot) {
                    // 1.234,56 -> 1234.56
                    trimmed.replace(".", "").replace(',', '.')
                } else {
                    // 1,234.56 -> 1234.56
                    trimmed.replace(",", "")
                }
            }
            trimmed.contains(',') -> trimmed.replace(',', '.')
            else -> trimmed
        }
        return normalized.toDoubleOrNull()
    }

    /**
     * Parses a number previously formatted by [formatNumber] for the given [language].
     */
    fun parseFormattedNumber(raw: String, language: AppLanguage): Double? {
        val trimmed = raw.trim().replace(" ", "")
        if (trimmed.isEmpty()) return null
        val normalized = if (language == AppLanguage.TURKISH) {
            trimmed.replace(".", "").replace(',', '.')
        } else {
            trimmed.replace(",", "")
        }
        return normalized.toDoubleOrNull()
    }

    /**
     * Formats an active calculator expression string with clean spacing and localized thousand separators
     * while preserving incomplete numbers (like "12," or "0,0").
     */
    fun formatExpressionForDisplay(
        rawExpression: String,
        language: AppLanguage
    ): String {
        if (rawExpression.isEmpty()) return ""
        val decSep = decimalSeparator(language)
        val grpSep = groupingSeparator(language)

        val sb = StringBuilder()
        var i = 0
        while (i < rawExpression.length) {
            val ch = rawExpression[i]
            when {
                ch.isDigit() -> {
                    val start = i
                    while (i < rawExpression.length && (rawExpression[i].isDigit() || rawExpression[i] == '.' || rawExpression[i] == ',')) {
                        i++
                    }
                    val numToken = rawExpression.substring(start, i)
                    sb.append(formatNumberToken(numToken, decSep, grpSep))
                }
                ch == '+' || ch == '-' || ch == '×' || ch == '÷' -> {
                    // Check if unary minus
                    val prevNonSpace = sb.toString().trimEnd().lastOrNull()
                    val isUnary = ch == '-' && (prevNonSpace == null || prevNonSpace in listOf('(', '+', '-', '×', '÷', '^'))
                    if (isUnary) {
                        sb.append('-')
                    } else {
                        if (sb.isNotEmpty() && sb.last() != ' ') sb.append(' ')
                        sb.append(ch).append(' ')
                    }
                    i++
                }
                ch == '*' -> {
                    if (sb.isNotEmpty() && sb.last() != ' ') sb.append(' ')
                    sb.append('×').append(' ')
                    i++
                }
                ch == '/' -> {
                    if (sb.isNotEmpty() && sb.last() != ' ') sb.append(' ')
                    sb.append('÷').append(' ')
                    i++
                }
                else -> {
                    sb.append(ch)
                    i++
                }
            }
        }
        return sb.toString().trim()
    }

    private fun formatNumberToken(token: String, decSep: Char, grpSep: Char): String {
        val normalized = token.replace(',', '.')
        val dotIndex = normalized.indexOf('.')
        val intPart = if (dotIndex >= 0) normalized.substring(0, dotIndex) else normalized
        val fracPart = if (dotIndex >= 0) normalized.substring(dotIndex + 1) else null

        val groupedInt = if (intPart.length > 3) {
            intPart.reversed().chunked(3).joinToString(grpSep.toString()).reversed()
        } else {
            intPart
        }
        return if (fracPart != null) "$groupedInt$decSep$fracPart" else groupedInt
    }
}
