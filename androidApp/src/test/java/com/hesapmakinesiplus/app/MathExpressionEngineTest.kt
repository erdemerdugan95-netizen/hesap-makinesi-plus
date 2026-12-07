package com.hesapmakinesiplus.app

import com.hesapmakinesiplus.app.domain.engine.CalculatorInputHelper
import com.hesapmakinesiplus.app.domain.engine.MathErrorType
import com.hesapmakinesiplus.app.domain.engine.MathEvalResult
import com.hesapmakinesiplus.app.domain.engine.MathExpressionEngine
import com.hesapmakinesiplus.app.domain.engine.NumberFormatter
import com.hesapmakinesiplus.app.domain.model.AngleMode
import com.hesapmakinesiplus.app.domain.model.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import kotlin.math.E
import kotlin.math.PI

class MathExpressionEngineTest {

    private fun evalSuccess(expr: String, mode: AngleMode = AngleMode.DEG): Double {
        val res = MathExpressionEngine.evaluate(expr, mode)
        assertTrue("Expected Success for '$expr', got $res", res is MathEvalResult.Success)
        return (res as MathEvalResult.Success).value
    }

    @Test
    fun standardPrecedence_matchesReferenceExample() {
        val result = evalSuccess("125×8+32")
        assertEquals(1032.0, result, 1e-9)
        assertEquals("1.032", NumberFormatter.formatNumber(result, AppLanguage.TURKISH))
        assertEquals("1,032", NumberFormatter.formatNumber(result, AppLanguage.ENGLISH))
    }

    @Test
    fun floatingPointCleanup_avoidsIeeeArtifacts() {
        assertEquals(0.3, evalSuccess("0.1+0.2"), 1e-12)
        assertEquals("0,3", NumberFormatter.formatNumber(evalSuccess("0,1+0,2"), AppLanguage.TURKISH))
    }

    @Test
    fun calculatorPercentageSemantics() {
        assertEquals(220.0, evalSuccess("200+10%"), 1e-9)
        assertEquals(180.0, evalSuccess("200-10%"), 1e-9)
        assertEquals(20.0, evalSuccess("200×10%"), 1e-9)
        assertEquals(0.5, evalSuccess("50%"), 1e-9)
    }

    @Test
    fun scientificFunctions_degAndRad() {
        assertEquals(0.5, evalSuccess("sin(30)", AngleMode.DEG), 1e-9)
        assertEquals(0.0, evalSuccess("cos(90)", AngleMode.DEG), 1e-9)
        assertEquals(30.0, evalSuccess("asin(0.5)", AngleMode.DEG), 1e-9)
        assertEquals(1.0, evalSuccess("sin(π÷2)", AngleMode.RAD), 1e-9)
        assertEquals(2.0, evalSuccess("log(100)"), 1e-9)
        assertEquals(1.0, evalSuccess("ln(e)"), 1e-9)
        assertEquals(12.0, evalSuccess("sqrt(144)"), 1e-9)
        assertEquals(120.0, evalSuccess("5!"), 1e-9)
        assertEquals(1024.0, evalSuccess("2^10"), 1e-9)
    }

    @Test
    fun implicitMultiplication_andAutoCloseParens() {
        assertEquals(2.0 * PI, evalSuccess("2π"), 1e-9)
        assertEquals(14.0, evalSuccess("2(3+4)"), 1e-9)
        assertEquals(14.0, evalSuccess("2(3+4"), 1e-9)
    }

    @Test
    fun errorHandling_returnsSpecificMathErrors() {
        val divZero = MathExpressionEngine.evaluate("10÷0")
        assertEquals(MathEvalResult.Error(MathErrorType.DIVISION_BY_ZERO), divZero)

        val domainSqrt = MathExpressionEngine.evaluate("sqrt(-9)")
        assertEquals(MathEvalResult.Error(MathErrorType.DOMAIN_ERROR), domainSqrt)

        val domainLog = MathExpressionEngine.evaluate("log(0)")
        assertEquals(MathEvalResult.Error(MathErrorType.DOMAIN_ERROR), domainLog)
    }

    private fun assertBigDecimalEquals(expected: String, actual: BigDecimal) {
        val exp = BigDecimal(expected)
        assertTrue(
            "Expected $expected, got ${actual.toPlainString()}",
            exp.compareTo(actual) == 0
        )
    }

    @Test
    fun scientificNotation_evaluatesAndFormatsWithoutEulerConfusion() {
        val plusRes = MathExpressionEngine.evaluate("1.0E12+5") as MathEvalResult.Success
        assertBigDecimalEquals("1000000000005", plusRes.exactValue)
        assertEquals("1.000.000.000.005", NumberFormatter.formatBigDecimal(plusRes.exactValue, AppLanguage.TURKISH))
        assertEquals("1000000000005", CalculatorInputHelper.toRawPlain(plusRes.exactValue))

        val negExp = MathExpressionEngine.evaluate("1.0E-5+1") as MathEvalResult.Success
        assertBigDecimalEquals("1.00001", negExp.exactValue)

        val posExp = MathExpressionEngine.evaluate("2.5E+12×2") as MathEvalResult.Success
        assertBigDecimalEquals("5000000000000", posExp.exactValue)

        assertEquals("1,0E-5 + 1", NumberFormatter.formatExpressionForDisplay("1.0E-5+1", AppLanguage.TURKISH))

        // Lowercase 'e' with + remains Euler's constant: 2*e + 1
        assertEquals(2.0 * E + 1.0, evalSuccess("2e+1"), 1e-9)
    }

    @Test
    fun decimalInput_afterPercentPiAndConstants_autoInsertsMultiplication() {
        val afterPercent = CalculatorInputHelper.appendDecimal("50%", justEvaluated = false, hasError = false)
        assertEquals("50%×0.", afterPercent)
        assertEquals(0.25, evalSuccess("${afterPercent}5"), 1e-9)

        val afterPi = CalculatorInputHelper.appendDecimal("π", justEvaluated = false, hasError = false)
        assertEquals("π×0.", afterPi)
        assertEquals(PI * 0.5, evalSuccess("${afterPi}5"), 1e-9)

        val afterParen = CalculatorInputHelper.appendDecimal("(2+3)", justEvaluated = false, hasError = false)
        assertEquals("(2+3)×0.", afterParen)
        assertEquals(2.5, evalSuccess("${afterParen}5"), 1e-9)

        // Do not append extra decimal inside scientific notation
        val afterSci = CalculatorInputHelper.appendDecimal("1.5E-6", justEvaluated = false, hasError = false)
        assertEquals("1.5E-6", afterSci)
    }

    @Test
    fun largeNumbers_preservePrecisionBeyond13Digits() {
        val sum15 = MathExpressionEngine.evaluate("123456789012345+1") as MathEvalResult.Success
        assertBigDecimalEquals("123456789012346", sum15.exactValue)
        assertEquals("123.456.789.012.346", NumberFormatter.formatBigDecimal(sum15.exactValue, AppLanguage.TURKISH))

        val sum18 = MathExpressionEngine.evaluate("999999999999999999+1") as MathEvalResult.Success
        assertBigDecimalEquals("1000000000000000000", sum18.exactValue)

        assertEquals(12345678901234.0, NumberFormatter.cleanDouble(12345678901234.0), 0.0)

        val fact20 = MathExpressionEngine.evaluate("20!") as MathEvalResult.Success
        assertBigDecimalEquals("2432902008176640000", fact20.exactValue)
    }
}
