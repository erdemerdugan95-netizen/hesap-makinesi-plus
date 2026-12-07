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

    private val SCI_UPPER_THRESHOLD = BigDecimal("1E16")
    private val SCI_LOWER_THRESHOLD = BigDecimal("1E-8")
    private val ZERO_SNAP_THRESHOLD = BigDecimal("1E-13")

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
        return formatBigDecimal(BigDecimal.valueOf(cleaned), language, maxFractionDigits)
    }

    /**
     * Formats an arbitrary-precision [BigDecimal] preserving up to 16 integer digits before
     * switching to scientific notation, avoiding unnecessary 13-digit rounding.
     */
    fun formatBigDecimal(
        value: BigDecimal,
        language: AppLanguage = AppLanguage.TURKISH,
        maxFractionDigits: Int = 10
    ): String {
        val cleaned = cleanBigDecimal(value)
        if (cleaned.compareTo(BigDecimal.ZERO) == 0) return "0"

        val absBd = cleaned.abs()
        val symbols = if (language == AppLanguage.TURKISH) trSymbols else enSymbols
        if (absBd >= SCI_UPPER_THRESHOLD || (absBd > BigDecimal.ZERO && absBd < SCI_LOWER_THRESHOLD)) {
            val pattern = "0." + "#".repeat(8) + "E0"
            return DecimalFormat(pattern, symbols).format(cleaned)
        }

        val scaled = cleaned
            .setScale(maxFractionDigits, RoundingMode.HALF_UP)
            .stripTrailingZeros()
        val df = DecimalFormat("#,##0." + "#".repeat(maxFractionDigits), symbols).apply {
            isGroupingUsed = true
        }
        return df.format(scaled)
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
        val bd = BigDecimal(value, MathContext(15, RoundingMode.HALF_UP))
        val rounded = bd.toDouble()
        return if (rounded == -0.0) 0.0 else rounded
    }

    fun cleanBigDecimal(value: BigDecimal): BigDecimal {
        if (value.abs() < ZERO_SNAP_THRESHOLD) return BigDecimal.ZERO
        val rounded = if (value.precision() > 28) {
            value.round(MathContext(28, RoundingMode.HALF_UP))
        } else {
            value
        }
        val stripped = rounded.stripTrailingZeros()
        return if (stripped.compareTo(BigDecimal.ZERO) == 0) BigDecimal.ZERO else stripped
    }

    /**
     * Parses a user-entered string from a text field (e.g., "3.5", "3,5", "1.234,56", "1,234.56").
     */
    fun parseInput(raw: String): Double? =
        parseBigDecimalInput(raw)?.toDouble()?.takeIf { !it.isNaN() && !it.isInfinite() }

    fun parseBigDecimalInput(raw: String): BigDecimal? {
        val trimmed = raw.trim().replace(" ", "")
        if (trimmed.isEmpty()) return null
        val normalized = when {
            trimmed.contains(',') && trimmed.contains('.') -> {
                val lastComma = trimmed.lastIndexOf(',')
                val lastDot = trimmed.lastIndexOf('.')
                if (lastComma > lastDot) {
                    trimmed.replace(".", "").replace(',', '.')
                } else {
                    trimmed.replace(",", "")
                }
            }
            trimmed.contains(',') -> trimmed.replace(',', '.')
            else -> trimmed
        }
        return normalized.toBigDecimalOrNull()
    }

    /**
     * Parses a number previously formatted by [formatNumber] for the given [language].
     */
    fun parseFormattedNumber(raw: String, language: AppLanguage): Double? =
        parseFormattedBigDecimal(raw, language)?.toDouble()?.takeIf { !it.isNaN() && !it.isInfinite() }

    fun parseFormattedBigDecimal(raw: String, language: AppLanguage): BigDecimal? {
        val trimmed = raw.trim().replace(" ", "")
        if (trimmed.isEmpty()) return null
        val normalized = if (language == AppLanguage.TURKISH) {
            trimmed.replace(".", "").replace(',', '.')
        } else {
            trimmed.replace(",", "")
        }
        return normalized.toBigDecimalOrNull()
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
                    // Include scientific exponent token (e.g. 1.0E12, 2.5E-6) in the number token
                    if (i < rawExpression.length && (rawExpression[i] == 'E' || rawExpression[i] == 'e')) {
                        val expChar = rawExpression[i]
                        val next1 = rawExpression.getOrNull(i + 1)
                        val next2 = rawExpression.getOrNull(i + 2)
                        val isSciExp = when {
                            next1 != null && next1.isDigit() -> true
                            expChar == 'E' && (next1 == '+' || next1 == '-') && next2 != null && next2.isDigit() -> true
                            else -> false
                        }
                        if (isSciExp) {
                            i++
                            if (i < rawExpression.length && (rawExpression[i] == '+' || rawExpression[i] == '-')) {
                                i++
                            }
                            while (i < rawExpression.length && rawExpression[i].isDigit()) {
                                i++
                            }
                        }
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
        val expIdx = token.indexOfFirst { it == 'E' || it == 'e' }
        val mantissa = if (expIdx >= 0) token.substring(0, expIdx) else token
        val expSuffix = if (expIdx >= 0) "E" + token.substring(expIdx + 1) else ""

        val normalized = mantissa.replace(',', '.')
        val dotIndex = normalized.indexOf('.')
        val intPart = if (dotIndex >= 0) normalized.substring(0, dotIndex) else normalized
        val fracPart = if (dotIndex >= 0) normalized.substring(dotIndex + 1) else null

        val groupedInt = if (intPart.length > 3) {
            intPart.reversed().chunked(3).joinToString(grpSep.toString()).reversed()
        } else {
            intPart
        }
        val formattedMantissa = if (fracPart != null) "$groupedInt$decSep$fracPart" else groupedInt
        return formattedMantissa + expSuffix
    }
}
