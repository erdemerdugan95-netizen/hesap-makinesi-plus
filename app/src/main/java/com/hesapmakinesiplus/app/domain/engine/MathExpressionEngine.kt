package com.hesapmakinesiplus.app.domain.engine

import com.hesapmakinesiplus.app.domain.model.AngleMode
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

enum class MathErrorType {
    DIVISION_BY_ZERO,
    DOMAIN_ERROR,
    SYNTAX_ERROR,
    OVERFLOW
}

sealed interface MathEvalResult {
    data class Success(val value: Double) : MathEvalResult
    data class Error(val type: MathErrorType) : MathEvalResult
}

/**
 * Recursive-descent mathematical expression evaluator supporting standard arithmetic,
 * calculator-style percentage semantics, scientific functions, constants, and implicit multiplication.
 */
object MathExpressionEngine {

    private sealed interface Token {
        data class Number(val value: Double) : Token
        data class Func(val name: String) : Token
        data class Constant(val name: String) : Token
        data class Op(val symbol: Char) : Token
        data object LParen : Token
        data object RParen : Token
        data object Percent : Token
        data object Factorial : Token
    }

    fun evaluate(
        rawExpression: String,
        angleMode: AngleMode = AngleMode.DEG,
        autoCloseParentheses: Boolean = true
    ): MathEvalResult {
        val cleanedInput = rawExpression.trim()
        if (cleanedInput.isEmpty()) return MathEvalResult.Error(MathErrorType.SYNTAX_ERROR)

        return try {
            val tokens = tokenize(cleanedInput, autoCloseParentheses)
            if (tokens.isEmpty()) return MathEvalResult.Error(MathErrorType.SYNTAX_ERROR)
            val parser = Parser(tokens, angleMode)
            val result = parser.parseExpression()
            if (parser.hasMore()) {
                return MathEvalResult.Error(MathErrorType.SYNTAX_ERROR)
            }
            if (result.isNaN()) return MathEvalResult.Error(MathErrorType.DOMAIN_ERROR)
            if (result.isInfinite()) return MathEvalResult.Error(MathErrorType.OVERFLOW)
            MathEvalResult.Success(NumberFormatter.cleanDouble(result))
        } catch (e: MathEvalException) {
            MathEvalResult.Error(e.type)
        } catch (_: Exception) {
            MathEvalResult.Error(MathErrorType.SYNTAX_ERROR)
        }
    }

    private class MathEvalException(val type: MathErrorType) : RuntimeException()

    private fun tokenize(input: String, autoCloseParentheses: Boolean): List<Token> {
        val rawTokens = mutableListOf<Token>()
        var i = 0
        var openParens = 0

        while (i < input.length) {
            val ch = input[i]
            when {
                ch.isWhitespace() -> i++
                ch.isDigit() || ch == '.' || ch == ',' -> {
                    val start = i
                    var seenSep = false
                    while (i < input.length) {
                        val c = input[i]
                        if (c.isDigit()) {
                            i++
                        } else if ((c == '.' || c == ',') && !seenSep) {
                            seenSep = true
                            i++
                        } else {
                            break
                        }
                    }
                    val numStr = input.substring(start, i).replace(',', '.')
                    val num = numStr.toDoubleOrNull() ?: throw MathEvalException(MathErrorType.SYNTAX_ERROR)
                    rawTokens.add(Token.Number(num))
                }
                ch == '+' || ch == '-' || ch == '^' -> {
                    rawTokens.add(Token.Op(ch))
                    i++
                }
                ch == '×' || ch == '*' -> {
                    rawTokens.add(Token.Op('*'))
                    i++
                }
                ch == '÷' || ch == '/' -> {
                    rawTokens.add(Token.Op('/'))
                    i++
                }
                ch == '(' -> {
                    rawTokens.add(Token.LParen)
                    openParens++
                    i++
                }
                ch == ')' -> {
                    rawTokens.add(Token.RParen)
                    openParens--
                    i++
                }
                ch == '%' -> {
                    rawTokens.add(Token.Percent)
                    i++
                }
                ch == '!' -> {
                    rawTokens.add(Token.Factorial)
                    i++
                }
                ch == 'π' -> {
                    rawTokens.add(Token.Constant("pi"))
                    i++
                }
                ch == '√' -> {
                    rawTokens.add(Token.Func("sqrt"))
                    i++
                }
                ch.isLetter() -> {
                    val start = i
                    while (i < input.length && (input[i].isLetter() || input[i].isDigit())) {
                        i++
                    }
                    val word = input.substring(start, i).lowercase()
                    when (word) {
                        "pi" -> rawTokens.add(Token.Constant("pi"))
                        "e" -> rawTokens.add(Token.Constant("e"))
                        "sin", "cos", "tan", "asin", "acos", "atan",
                        "sqrt", "cbrt", "log", "ln", "abs", "exp" -> rawTokens.add(Token.Func(word))
                        else -> throw MathEvalException(MathErrorType.SYNTAX_ERROR)
                    }
                }
                else -> throw MathEvalException(MathErrorType.SYNTAX_ERROR)
            }
        }

        if (autoCloseParentheses && openParens > 0) {
            repeat(openParens) {
                rawTokens.add(Token.RParen)
            }
        }

        // Insert implicit multiplication tokens where needed: e.g., 2pi, 2(3), (1)(2), 2sin(30), 5%2
        val result = mutableListOf<Token>()
        for (idx in rawTokens.indices) {
            val cur = rawTokens[idx]
            if (idx > 0) {
                val prev = rawTokens[idx - 1]
                val prevEndsValue = prev is Token.Number || prev is Token.Constant ||
                    prev is Token.RParen || prev is Token.Percent || prev is Token.Factorial
                val curStartsValue = cur is Token.Number || cur is Token.Constant ||
                    cur is Token.LParen || cur is Token.Func
                if (prevEndsValue && curStartsValue) {
                    result.add(Token.Op('*'))
                }
            }
            result.add(cur)
        }
        return result
    }

    private class Parser(
        private val tokens: List<Token>,
        private val angleMode: AngleMode
    ) {
        private var pos = 0

        fun hasMore(): Boolean = pos < tokens.size

        private fun peek(): Token? = tokens.getOrNull(pos)

        private fun consume(): Token = tokens[pos++]

        fun parseExpression(): Double {
            var left = parseTerm()
            while (true) {
                val next = peek()
                if (next is Token.Op && (next.symbol == '+' || next.symbol == '-')) {
                    consume()
                    // Check if right-hand term ends with a standalone percentage (e.g., 200 + 10% -> 200 + 20)
                    val termStartPos = pos
                    val rightTerm = parseTermWithPercentInfo()
                    val valueToApply = if (rightTerm.endedWithPercent && rightTerm.wasSingleFactor) {
                        left * rightTerm.value
                    } else {
                        rightTerm.value
                    }
                    left = if (next.symbol == '+') left + valueToApply else left - valueToApply
                } else {
                    break
                }
            }
            return left
        }

        private data class TermResult(
            val value: Double,
            val endedWithPercent: Boolean,
            val wasSingleFactor: Boolean
        )

        private fun parseTerm(): Double = parseTermWithPercentInfo().value

        private fun parseTermWithPercentInfo(): TermResult {
            val first = parsePowerWithPercentInfo()
            var left = first.value
            var hasMoreFactors = false
            while (true) {
                val next = peek()
                if (next is Token.Op && (next.symbol == '*' || next.symbol == '/')) {
                    hasMoreFactors = true
                    consume()
                    val right = parsePower()
                    if (next.symbol == '*') {
                        left *= right
                    } else {
                        if (abs(right) < 1e-15) throw MathEvalException(MathErrorType.DIVISION_BY_ZERO)
                        left /= right
                    }
                } else {
                    break
                }
            }
            return TermResult(
                value = left,
                endedWithPercent = first.endedWithPercent && !hasMoreFactors,
                wasSingleFactor = !hasMoreFactors
            )
        }

        private fun parsePower(): Double = parsePowerWithPercentInfo().value

        private fun parsePowerWithPercentInfo(): TermResult {
            val base = parseUnaryWithPercentInfo()
            val next = peek()
            return if (next is Token.Op && next.symbol == '^') {
                consume()
                val exponent = parsePower() // right-associative
                val powered = base.value.pow(exponent)
                if (powered.isNaN()) throw MathEvalException(MathErrorType.DOMAIN_ERROR)
                if (powered.isInfinite()) throw MathEvalException(MathErrorType.OVERFLOW)
                TermResult(powered, endedWithPercent = false, wasSingleFactor = false)
            } else {
                base
            }
        }

        private fun parseUnaryWithPercentInfo(): TermResult {
            val next = peek()
            return if (next is Token.Op && (next.symbol == '+' || next.symbol == '-')) {
                consume()
                val inner = parseUnaryWithPercentInfo()
                val v = if (next.symbol == '-') -inner.value else inner.value
                TermResult(v, endedWithPercent = inner.endedWithPercent, wasSingleFactor = inner.wasSingleFactor)
            } else {
                parsePostfix()
            }
        }

        private fun parsePostfix(): TermResult {
            var value = parsePrimary()
            var endedWithPercent = false
            while (true) {
                when (peek()) {
                    is Token.Percent -> {
                        consume()
                        value /= 100.0
                        endedWithPercent = true
                    }
                    is Token.Factorial -> {
                        consume()
                        value = factorial(value)
                        endedWithPercent = false
                    }
                    else -> break
                }
            }
            return TermResult(value, endedWithPercent = endedWithPercent, wasSingleFactor = true)
        }

        private fun parsePrimary(): Double {
            val token = peek() ?: throw MathEvalException(MathErrorType.SYNTAX_ERROR)
            return when (token) {
                is Token.Number -> {
                    consume()
                    token.value
                }
                is Token.Constant -> {
                    consume()
                    when (token.name) {
                        "pi" -> PI
                        "e" -> kotlin.math.E
                        else -> throw MathEvalException(MathErrorType.SYNTAX_ERROR)
                    }
                }
                is Token.LParen -> {
                    consume()
                    val inside = parseExpression()
                    if (peek() !is Token.RParen) throw MathEvalException(MathErrorType.SYNTAX_ERROR)
                    consume()
                    inside
                }
                is Token.Func -> {
                    consume()
                    val arg = if (peek() is Token.LParen) {
                        consume()
                        val inside = parseExpression()
                        if (peek() !is Token.RParen) throw MathEvalException(MathErrorType.SYNTAX_ERROR)
                        consume()
                        inside
                    } else {
                        parseUnaryWithPercentInfo().value
                    }
                    applyFunction(token.name, arg)
                }
                else -> throw MathEvalException(MathErrorType.SYNTAX_ERROR)
            }
        }

        private fun applyFunction(name: String, arg: Double): Double {
            val res = when (name) {
                "sin" -> {
                    val rad = if (angleMode == AngleMode.DEG) Math.toRadians(arg) else arg
                    sin(rad)
                }
                "cos" -> {
                    val rad = if (angleMode == AngleMode.DEG) Math.toRadians(arg) else arg
                    cos(rad)
                }
                "tan" -> {
                    val rad = if (angleMode == AngleMode.DEG) Math.toRadians(arg) else arg
                    val c = cos(rad)
                    if (abs(c) < 1e-12) throw MathEvalException(MathErrorType.DOMAIN_ERROR)
                    tan(rad)
                }
                "asin" -> {
                    if (arg < -1.0 || arg > 1.0) throw MathEvalException(MathErrorType.DOMAIN_ERROR)
                    val rad = asin(arg)
                    if (angleMode == AngleMode.DEG) Math.toDegrees(rad) else rad
                }
                "acos" -> {
                    if (arg < -1.0 || arg > 1.0) throw MathEvalException(MathErrorType.DOMAIN_ERROR)
                    val rad = acos(arg)
                    if (angleMode == AngleMode.DEG) Math.toDegrees(rad) else rad
                }
                "atan" -> {
                    val rad = atan(arg)
                    if (angleMode == AngleMode.DEG) Math.toDegrees(rad) else rad
                }
                "sqrt" -> {
                    if (arg < 0.0) throw MathEvalException(MathErrorType.DOMAIN_ERROR)
                    sqrt(arg)
                }
                "cbrt" -> cbrt(arg)
                "log" -> {
                    if (arg <= 0.0) throw MathEvalException(MathErrorType.DOMAIN_ERROR)
                    log10(arg)
                }
                "ln" -> {
                    if (arg <= 0.0) throw MathEvalException(MathErrorType.DOMAIN_ERROR)
                    ln(arg)
                }
                "abs" -> abs(arg)
                "exp" -> exp(arg)
                else -> throw MathEvalException(MathErrorType.SYNTAX_ERROR)
            }
            if (res.isNaN()) throw MathEvalException(MathErrorType.DOMAIN_ERROR)
            if (res.isInfinite()) throw MathEvalException(MathErrorType.OVERFLOW)
            return if (abs(res) < 1e-12) 0.0 else res
        }

        private fun factorial(n: Double): Double {
            if (n < 0.0 || abs(n - kotlin.math.round(n)) > 1e-9) {
                throw MathEvalException(MathErrorType.DOMAIN_ERROR)
            }
            val intVal = kotlin.math.round(n).toInt()
            if (intVal > 170) throw MathEvalException(MathErrorType.OVERFLOW)
            var acc = 1.0
            for (k in 2..intVal) {
                acc *= k
            }
            return acc
        }
    }
}
