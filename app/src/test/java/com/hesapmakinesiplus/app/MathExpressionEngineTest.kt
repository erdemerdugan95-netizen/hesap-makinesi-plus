package com.hesapmakinesiplus.app

import com.hesapmakinesiplus.app.domain.engine.MathErrorType
import com.hesapmakinesiplus.app.domain.engine.MathEvalResult
import com.hesapmakinesiplus.app.domain.engine.MathExpressionEngine
import com.hesapmakinesiplus.app.domain.engine.NumberFormatter
import com.hesapmakinesiplus.app.domain.model.AngleMode
import com.hesapmakinesiplus.app.domain.model.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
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
}
