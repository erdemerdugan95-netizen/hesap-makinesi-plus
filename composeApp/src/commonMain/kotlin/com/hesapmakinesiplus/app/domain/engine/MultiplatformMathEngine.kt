package com.hesapmakinesiplus.app.domain.engine

import com.hesapmakinesiplus.app.domain.model.AngleMode
import com.hesapmakinesiplus.app.platform.BignumPlatformDecimalFactory
import com.hesapmakinesiplus.app.platform.PlatformDecimal
import com.hesapmakinesiplus.app.platform.PlatformDecimalFactory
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

sealed interface MultiplatformEvalResult {
    data class Success(
        val value: Double,
        val exactValue: PlatformDecimal
    ) : MultiplatformEvalResult

    data class Error(val type: MathErrorType) : MultiplatformEvalResult
}

/**
 * Pure Kotlin Multiplatform mathematical expression evaluator mirroring Android's
 * `MathExpressionEngine` using [PlatformDecimal] (`bignum 0.4.0` on iOS, 34-digit
 * `HALF_EVEN` precision) with no `Double` fallback for core arithmetic, percentages,
 * factorials, integer powers, scientific notation, overflow, or zero snapping.
 */
class MultiplatformMathEngine(
    private val decimalFactory: PlatformDecimalFactory = BignumPlatformDecimalFactory
) {
    private val hundred = decimalFactory.fromString("100")!!
    private val maxMagnitude = decimalFactory.fromString("1E308")!!
    private val zeroSnapThreshold = decimalFactory.fromString("1E-12")!!

    private sealed interface Token {
        data class Number(val value: PlatformDecimal) : Token
        data class Func(val name: String) : Token
        data class Constant(val name: String) : Token
        data class Op(val symbol: Char) : Token
        data object LParen : Token
        data object RParen : Token
        data object Percent : Token
        data object Factorial : Token
    }

    private class MathEvalException(val type: MathErrorType) : RuntimeException()

    fun evaluate(
        rawExpression: String,
        angleMode: AngleMode = AngleMode.DEG,
        autoCloseParentheses: Boolean = true
    ): MultiplatformEvalResult {
        val cleanedInput = rawExpression.trim()
        if (cleanedInput.isEmpty()) return MultiplatformEvalResult.Error(MathErrorType.SYNTAX_ERROR)

        return try {
            val tokens = tokenize(cleanedInput, autoCloseParentheses)
            if (tokens.isEmpty()) return MultiplatformEvalResult.Error(MathErrorType.SYNTAX_ERROR)
            val parser = Parser(tokens, angleMode)
            val result = parser.parseExpression()
            if (parser.hasMore()) {
                return MultiplatformEvalResult.Error(MathErrorType.SYNTAX_ERROR)
            }
            if (result.abs() > maxMagnitude) {
                return MultiplatformEvalResult.Error(MathErrorType.OVERFLOW)
            }
            val cleanedStr = result.toCleanedPlainString()
            val cleaned = decimalFactory.fromString(cleanedStr) ?: decimalFactory.zero
            val asDouble = cleaned.toDouble()
            if (asDouble.isNaN()) return MultiplatformEvalResult.Error(MathErrorType.DOMAIN_ERROR)
            if (asDouble.isInfinite()) return MultiplatformEvalResult.Error(MathErrorType.OVERFLOW)
            MultiplatformEvalResult.Success(
                value = if (asDouble == -0.0) 0.0 else asDouble,
                exactValue = cleaned
            )
        } catch (e: MathEvalException) {
            MultiplatformEvalResult.Error(e.type)
        } catch (_: ArithmeticException) {
            MultiplatformEvalResult.Error(MathErrorType.OVERFLOW)
        } catch (_: Exception) {
            MultiplatformEvalResult.Error(MathErrorType.SYNTAX_ERROR)
        }
    }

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
                    if (i < input.length && (input[i] == 'E' || input[i] == 'e')) {
                        val expChar = input[i]
                        val next1 = input.getOrNull(i + 1)
                        val next2 = input.getOrNull(i + 2)
                        val isSciExp = when {
                            next1 != null && next1.isDigit() -> true
                            expChar == 'E' && (next1 == '+' || next1 == '-') && next2 != null && next2.isDigit() -> true
                            else -> false
                        }
                        if (isSciExp) {
                            i++
                            if (i < input.length && (input[i] == '+' || input[i] == '-')) {
                                i++
                            }
                            while (i < input.length && input[i].isDigit()) {
                                i++
                            }
                        }
                    }
                    val numStr = input.substring(start, i).replace(',', '.')
                    val num = decimalFactory.fromString(numStr)
                        ?: throw MathEvalException(MathErrorType.SYNTAX_ERROR)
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
            repeat(openParens) { rawTokens.add(Token.RParen) }
        }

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

    private data class TermResult(
        val value: PlatformDecimal,
        val endedWithPercent: Boolean,
        val wasSingleFactor: Boolean
    )

    private inner class Parser(
        private val tokens: List<Token>,
        private val angleMode: AngleMode
    ) {
        private var pos = 0

        fun hasMore(): Boolean = pos < tokens.size
        private fun peek(): Token? = tokens.getOrNull(pos)
        private fun consume(): Token = tokens[pos++]

        fun parseExpression(): PlatformDecimal {
            var left = parseTerm()
            while (true) {
                val next = peek()
                if (next is Token.Op && (next.symbol == '+' || next.symbol == '-')) {
                    consume()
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

        private fun parseTerm(): PlatformDecimal = parseTermWithPercentInfo().value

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
                        left = left * right
                    } else {
                        if (right.isZero()) {
                            throw MathEvalException(MathErrorType.DIVISION_BY_ZERO)
                        }
                        left = left / right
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

        private fun parsePower(): PlatformDecimal = parsePowerWithPercentInfo().value

        private fun parsePowerWithPercentInfo(): TermResult {
            val base = parseUnaryWithPercentInfo()
            val next = peek()
            return if (next is Token.Op && next.symbol == '^') {
                consume()
                val exponent = parsePower()
                val expDouble = exponent.toDouble()
                val intExp = if (exponent.isWholeNumber() && abs(expDouble) <= 999.0) {
                    exponent.toIntOrNull()
                } else null
                val powered = if (intExp != null) {
                    if (base.value.isZero() && intExp < 0) {
                        throw MathEvalException(MathErrorType.DIVISION_BY_ZERO)
                    }
                    base.value.powInt(intExp)
                } else {
                    val dPowered = base.value.toDouble().pow(expDouble)
                    if (dPowered.isNaN()) throw MathEvalException(MathErrorType.DOMAIN_ERROR)
                    if (dPowered.isInfinite()) throw MathEvalException(MathErrorType.OVERFLOW)
                    decimalFactory.fromDouble(dPowered)
                }
                if (powered.abs() > maxMagnitude) throw MathEvalException(MathErrorType.OVERFLOW)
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
                        value = value / hundred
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

        private fun parsePrimary(): PlatformDecimal {
            val token = peek() ?: throw MathEvalException(MathErrorType.SYNTAX_ERROR)
            return when (token) {
                is Token.Number -> {
                    consume()
                    token.value
                }
                is Token.Constant -> {
                    consume()
                    when (token.name) {
                        "pi" -> decimalFactory.fromDouble(PI)
                        "e" -> decimalFactory.fromDouble(kotlin.math.E)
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

        private fun applyFunction(name: String, argDec: PlatformDecimal): PlatformDecimal {
            if (name == "abs") return argDec.abs()
            val arg = argDec.toDouble()
            if (arg.isInfinite()) throw MathEvalException(MathErrorType.OVERFLOW)
            val res = when (name) {
                "sin" -> sin(if (angleMode == AngleMode.DEG) arg * PI / 180.0 else arg)
                "cos" -> cos(if (angleMode == AngleMode.DEG) arg * PI / 180.0 else arg)
                "tan" -> {
                    val rad = if (angleMode == AngleMode.DEG) arg * PI / 180.0 else arg
                    if (abs(cos(rad)) < 1e-12) throw MathEvalException(MathErrorType.DOMAIN_ERROR)
                    tan(rad)
                }
                "asin" -> {
                    if (arg < -1.0 || arg > 1.0) throw MathEvalException(MathErrorType.DOMAIN_ERROR)
                    val rad = asin(arg)
                    if (angleMode == AngleMode.DEG) rad * 180.0 / PI else rad
                }
                "acos" -> {
                    if (arg < -1.0 || arg > 1.0) throw MathEvalException(MathErrorType.DOMAIN_ERROR)
                    val rad = acos(arg)
                    if (angleMode == AngleMode.DEG) rad * 180.0 / PI else rad
                }
                "atan" -> {
                    val rad = atan(arg)
                    if (angleMode == AngleMode.DEG) rad * 180.0 / PI else rad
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
                "exp" -> exp(arg)
                else -> throw MathEvalException(MathErrorType.SYNTAX_ERROR)
            }
            if (res.isNaN()) throw MathEvalException(MathErrorType.DOMAIN_ERROR)
            if (res.isInfinite()) throw MathEvalException(MathErrorType.OVERFLOW)
            if (abs(res) < 1e-12) return decimalFactory.zero
            val dec = decimalFactory.fromDouble(res)
            return if (dec.abs() < zeroSnapThreshold) decimalFactory.zero else dec
        }

        private fun factorial(nDec: PlatformDecimal): PlatformDecimal {
            val n = nDec.toDouble()
            if (n < 0.0 || !nDec.isWholeNumber()) {
                throw MathEvalException(MathErrorType.DOMAIN_ERROR)
            }
            if (n > 170.0) throw MathEvalException(MathErrorType.OVERFLOW)
            val intVal = nDec.toIntOrNull() ?: throw MathEvalException(MathErrorType.OVERFLOW)
            var acc = decimalFactory.one
            for (k in 2..intVal) {
                val factor = decimalFactory.fromString(k.toString())!!
                acc = acc * factor
            }
            return acc
        }
    }
}
