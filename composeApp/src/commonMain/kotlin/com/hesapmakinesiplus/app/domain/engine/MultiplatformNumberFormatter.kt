package com.hesapmakinesiplus.app.domain.engine

import com.hesapmakinesiplus.app.domain.model.AppLanguage
import com.hesapmakinesiplus.app.platform.BignumPlatformDecimal
import com.hesapmakinesiplus.app.platform.BignumPlatformDecimalFactory
import com.hesapmakinesiplus.app.platform.PlatformDecimal
import com.hesapmakinesiplus.app.platform.PlatformDecimalFactory
import com.ionspin.kotlin.bignum.decimal.DecimalMode
import com.ionspin.kotlin.bignum.decimal.RoundingMode as BignumRoundingMode
import kotlin.math.abs

/**
 * Pure Kotlin Multiplatform number formatter using [PlatformDecimal] / `bignum 0.4.0`
 * (zero `java.math` or `java.text` dependencies), preserving Android's localization rules
 * (TR: `.` grouping / `,` decimal; EN & AR: `,` grouping / `.` decimal), 28-digit cleaning,
 * `1E-13` zero snapping, and `1E16` / `1E-8` scientific notation thresholds.
 */
class MultiplatformNumberFormatter(
    private val decimalFactory: PlatformDecimalFactory = BignumPlatformDecimalFactory
) {
    private val sciUpper = decimalFactory.fromString("1E16")!!
    private val sciLower = decimalFactory.fromString("1E-8")!!
    private val zeroSnap = decimalFactory.fromString("1E-13")!!

    fun decimalSeparator(language: AppLanguage): Char =
        if (language == AppLanguage.TURKISH) ',' else '.'

    fun groupingSeparator(language: AppLanguage): Char =
        if (language == AppLanguage.TURKISH) '.' else ','

    fun formatDecimal(
        value: PlatformDecimal,
        language: AppLanguage = AppLanguage.TURKISH,
        maxFractionDigits: Int = 10
    ): String {
        val cleanedStr = value.toCleanedPlainString()
        if (cleanedStr == "0") return "0"
        val cleaned = decimalFactory.fromString(cleanedStr) ?: return "0"
        if (cleaned.isZero() || cleaned.abs() < zeroSnap) return "0"

        val decSep = decimalSeparator(language)
        val grpSep = groupingSeparator(language)
        val absVal = cleaned.abs()

        if (absVal >= sciUpper || (absVal > decimalFactory.zero && absVal < sciLower)) {
            return formatScientific(cleanedStr, decSep)
        }

        val roundedStr = roundToFractionDigits(cleaned, cleanedStr, maxFractionDigits)
        if (roundedStr == "0" || roundedStr == "-0") return "0"
        return formatPlainWithGrouping(roundedStr, decSep, grpSep)
    }

    fun formatNumber(
        value: Double,
        language: AppLanguage = AppLanguage.TURKISH,
        maxFractionDigits: Int = 10
    ): String {
        if (value.isNaN() || value.isInfinite()) return "Error"
        val cleaned = cleanDouble(value)
        if (cleaned == 0.0) return "0"
        val dec = decimalFactory.fromDouble(cleaned)
        return formatDecimal(dec, language, maxFractionDigits)
    }

    fun formatCurrency(
        value: Double,
        language: AppLanguage = AppLanguage.TURKISH,
        fractionDigits: Int = 2
    ): String {
        if (value.isNaN() || value.isInfinite()) return "0"
        val cleaned = cleanDouble(value)
        val dec = decimalFactory.fromDouble(cleaned)
        val decSep = decimalSeparator(language)
        val grpSep = groupingSeparator(language)
        val rounded = roundFixedScale(dec, fractionDigits)
        return formatPlainWithGrouping(rounded, decSep, grpSep)
    }

    fun parseInput(raw: String): Double? =
        parseDecimalInput(raw)?.toDouble()?.takeIf { !it.isNaN() && !it.isInfinite() }

    fun parseDecimalInput(raw: String): PlatformDecimal? {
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
        return decimalFactory.fromString(normalized)
    }

    fun parseFormattedDecimal(raw: String, language: AppLanguage): PlatformDecimal? {
        val trimmed = raw.trim().replace(" ", "")
        if (trimmed.isEmpty()) return null
        val normalized = if (language == AppLanguage.TURKISH) {
            trimmed.replace(".", "").replace(',', '.')
        } else {
            trimmed.replace(",", "")
        }
        return decimalFactory.fromString(normalized)
    }

    fun formatExpressionForDisplay(rawExpression: String, language: AppLanguage): String {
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
                    sb.append(formatNumberToken(rawExpression.substring(start, i), decSep, grpSep))
                }
                ch == '+' || ch == '-' || ch == '×' || ch == '÷' -> {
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

    private fun cleanDouble(value: Double): Double {
        if (value.isNaN() || value.isInfinite()) return value
        if (abs(value) < 1e-13) return 0.0
        val bignum = BignumPlatformDecimalFactory.fromDouble(value) as BignumPlatformDecimal
        val rounded = bignum.value.roundSignificand(
            DecimalMode(decimalPrecision = 15L, roundingMode = BignumRoundingMode.ROUND_HALF_AWAY_FROM_ZERO)
        )
        val out = rounded.toPlainString().toDoubleOrNull() ?: value
        return if (out == -0.0) 0.0 else out
    }

    private fun roundToFractionDigits(dec: PlatformDecimal, plainStr: String, maxFractionDigits: Int): String {
        if (dec is BignumPlatformDecimal) {
            val scaled = dec.value.scale(maxFractionDigits.toLong(), BignumRoundingMode.ROUND_HALF_AWAY_FROM_ZERO)
            return BignumPlatformDecimal.stripTrailingZerosPlain(scaled.toPlainString())
        }
        return plainStr
    }

    private fun roundFixedScale(dec: PlatformDecimal, fractionDigits: Int): String {
        if (dec is BignumPlatformDecimal) {
            val scaled = dec.value.scale(fractionDigits.toLong(), BignumRoundingMode.ROUND_HALF_AWAY_FROM_ZERO)
            val raw = scaled.toPlainString()
            if (fractionDigits <= 0) return raw.substringBefore('.')
            val dotIdx = raw.indexOf('.')
            return if (dotIdx < 0) {
                "$raw." + "0".repeat(fractionDigits)
            } else {
                val frac = raw.substring(dotIdx + 1)
                if (frac.length < fractionDigits) {
                    raw + "0".repeat(fractionDigits - frac.length)
                } else {
                    raw.substring(0, dotIdx + 1 + fractionDigits)
                }
            }
        }
        return dec.toCleanedPlainString()
    }

    private fun formatScientific(plain: String, decSep: Char): String {
        val isNeg = plain.startsWith("-")
        val unsigned = if (isNeg) plain.substring(1) else plain
        val dotIdx = unsigned.indexOf('.')
        val digitsOnly = buildString {
            for (c in unsigned) if (c.isDigit()) append(c)
        }
        val firstNonZero = digitsOnly.indexOfFirst { it != '0' }
        if (firstNonZero < 0) return "0"

        val exp = if (dotIdx >= 0) {
            dotIdx - 1 - firstNonZero
        } else {
            digitsOnly.length - 1 - firstNonZero
        }

        val sigDigits = digitsOnly.substring(firstNonZero)
        val maxSig = 9 // 1 integer + up to 8 fractional digits matching DecimalFormat("0.########E0")
        var adjExp = exp
        val truncated = if (sigDigits.length > maxSig) {
            val head = sigDigits.take(maxSig)
            val nextDigit = sigDigits[maxSig]
            if (nextDigit >= '5') {
                val incremented = (head.toLong() + 1L).toString()
                if (incremented.length > head.length) {
                    adjExp += 1
                    incremented.take(maxSig)
                } else {
                    incremented
                }
            } else {
                head
            }
        } else {
            sigDigits
        }
        val lead = truncated[0]
        val tail = truncated.substring(1).trimEnd('0')
        val signPrefix = if (isNeg) "-" else ""
        return if (tail.isEmpty()) {
            "$signPrefix${lead}E$adjExp"
        } else {
            "$signPrefix$lead$decSep${tail}E$adjExp"
        }
    }

    private fun formatPlainWithGrouping(plain: String, decSep: Char, grpSep: Char): String {
        val isNeg = plain.startsWith("-")
        val unsigned = if (isNeg) plain.substring(1) else plain
        val dotIdx = unsigned.indexOf('.')
        val intPart = if (dotIdx >= 0) unsigned.substring(0, dotIdx) else unsigned
        val fracPart = if (dotIdx >= 0) unsigned.substring(dotIdx + 1) else null
        val groupedInt = if (intPart.length > 3) {
            intPart.reversed().chunked(3).joinToString(grpSep.toString()).reversed()
        } else {
            intPart
        }
        val prefix = if (isNeg) "-" else ""
        return if (fracPart != null && fracPart.isNotEmpty()) {
            "$prefix$groupedInt$decSep$fracPart"
        } else {
            "$prefix$groupedInt"
        }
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
