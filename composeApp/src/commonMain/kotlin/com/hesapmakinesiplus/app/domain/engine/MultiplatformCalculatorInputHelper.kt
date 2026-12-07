package com.hesapmakinesiplus.app.domain.engine

import com.hesapmakinesiplus.app.platform.PlatformDecimal
import com.hesapmakinesiplus.app.platform.PlatformDecimalFactory

/**
 * Pure Kotlin Multiplatform input helper and high-precision result serializer matching
 * Android's `CalculatorInputHelper` without `java.math.BigDecimal`.
 */
class MultiplatformCalculatorInputHelper(
    private val decimalFactory: PlatformDecimalFactory
) {
    private val plainUpper = decimalFactory.fromString("1E16")!!
    private val plainLower = decimalFactory.fromString("1E-8")!!
    private val binaryOps = charArrayOf('+', '-', '×', '÷', '*', '/', '(', '^')
    private val valueSuffixes = charArrayOf('%', 'π', 'e', ')', '!')

    fun appendDecimal(
        rawExpression: String,
        justEvaluated: Boolean,
        hasError: Boolean
    ): String {
        val base = if (justEvaluated || hasError) "0" else rawExpression.ifEmpty { "0" }
        val lastChar = base.last()
        if (lastChar in valueSuffixes) {
            return "${base}×0."
        }
        val lastOpIndex = findLastSeparatorOpIndex(base)
        val currentToken = base.substring(lastOpIndex + 1)
        if (currentToken.contains('.') || currentToken.contains(',') ||
            currentToken.contains('E') || currentToken.contains('e')
        ) {
            return base
        }
        return if (currentToken.isEmpty()) "${base}0." else "$base."
    }

    fun toRawPlain(value: PlatformDecimal): String {
        val cleanedStr = value.toCleanedPlainString()
        if (cleanedStr == "0") return "0"
        val cleaned = decimalFactory.fromString(cleanedStr) ?: return "0"
        if (cleaned.isZero()) return "0"
        val absVal = cleaned.abs()
        return if (absVal < plainUpper && absVal >= plainLower) {
            cleanedStr
        } else {
            toScientificRaw(cleanedStr)
        }
    }

    private fun toScientificRaw(plain: String): String {
        val isNeg = plain.startsWith("-")
        val unsigned = if (isNeg) plain.substring(1) else plain
        val dotIdx = unsigned.indexOf('.')
        val digitsOnly = buildString { for (c in unsigned) if (c.isDigit()) append(c) }
        val firstNonZero = digitsOnly.indexOfFirst { it != '0' }
        if (firstNonZero < 0) return "0"
        val exp = if (dotIdx >= 0) dotIdx - 1 - firstNonZero else digitsOnly.length - 1 - firstNonZero
        val sig = digitsOnly.substring(firstNonZero)
        val tail = sig.substring(1).trimEnd('0')
        val signPrefix = if (isNeg) "-" else ""
        val expStr = if (exp >= 0) "+$exp" else "$exp"
        return if (tail.isEmpty()) "${signPrefix}${sig[0]}E$expStr" else "${signPrefix}${sig[0]}.${tail}E$expStr"
    }

    private fun findLastSeparatorOpIndex(expr: String): Int {
        for (i in expr.length - 1 downTo 0) {
            val ch = expr[i]
            if (ch in binaryOps) {
                if ((ch == '+' || ch == '-') && i > 0 && (expr[i - 1] == 'E' || expr[i - 1] == 'e')) {
                    continue
                }
                return i
            }
        }
        return -1
    }
}
