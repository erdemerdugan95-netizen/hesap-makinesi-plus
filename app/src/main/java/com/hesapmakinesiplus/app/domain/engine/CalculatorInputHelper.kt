package com.hesapmakinesiplus.app.domain.engine

import java.math.BigDecimal

/**
 * Pure input and result-serialization helpers shared by [com.hesapmakinesiplus.app.ui.AppViewModel]
 * and unit tests.
 */
object CalculatorInputHelper {

    private val PLAIN_UPPER = BigDecimal("1E16")
    private val PLAIN_LOWER = BigDecimal("1E-8")
    private val BINARY_OPS = charArrayOf('+', '-', '×', '÷', '*', '/', '(', '^')
    private val VALUE_SUFFIXES = charArrayOf('%', 'π', 'e', ')', '!')

    /**
     * Appends a decimal separator to [rawExpression] safely:
     * - After '%', 'π', 'e', ')', or '!', automatically inserts '×0.' so expressions like "50%×0.5" work cleanly.
     * - Prevents duplicate decimal points or decimals inside scientific exponents (e.g. "1.0E12").
     */
    fun appendDecimal(
        rawExpression: String,
        justEvaluated: Boolean,
        hasError: Boolean
    ): String {
        val base = if (justEvaluated || hasError) "0" else rawExpression.ifEmpty { "0" }
        val lastChar = base.last()
        if (lastChar in VALUE_SUFFIXES) {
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

    /**
     * Converts a high-precision [BigDecimal] result into a clean internal raw expression string.
     */
    fun toRawPlain(value: BigDecimal): String {
        val cleaned = NumberFormatter.cleanBigDecimal(value)
        if (cleaned.compareTo(BigDecimal.ZERO) == 0) return "0"
        val absVal = cleaned.abs()
        return if (absVal < PLAIN_UPPER && absVal >= PLAIN_LOWER) {
            cleaned.toPlainString()
        } else {
            cleaned.toString()
        }
    }

    private fun findLastSeparatorOpIndex(expr: String): Int {
        for (i in expr.length - 1 downTo 0) {
            val ch = expr[i]
            if (ch in BINARY_OPS) {
                // Do not split scientific notation exponent sign (e.g. 1.5E-6)
                if ((ch == '+' || ch == '-') && i > 0 && (expr[i - 1] == 'E' || expr[i - 1] == 'e')) {
                    continue
                }
                return i
            }
        }
        return -1
    }
}
