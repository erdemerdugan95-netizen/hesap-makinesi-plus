package com.hesapmakinesiplus.app

import com.hesapmakinesiplus.app.domain.engine.MathErrorType
import com.hesapmakinesiplus.app.domain.engine.MultiplatformCalculatorInputHelper
import com.hesapmakinesiplus.app.domain.engine.MultiplatformEvalResult
import com.hesapmakinesiplus.app.domain.engine.MultiplatformMathEngine
import com.hesapmakinesiplus.app.domain.engine.MultiplatformNumberFormatter
import com.hesapmakinesiplus.app.domain.model.AngleMode
import com.hesapmakinesiplus.app.domain.model.AppLanguage
import com.hesapmakinesiplus.app.platform.BignumPlatformDecimalFactory
import com.hesapmakinesiplus.app.platform.PlatformDecimalFactory
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Platform-independent golden precision & mathematical parity test suite using
 * `com.ionspin.kotlin:bignum:0.4.0` (34-digit DECIMAL128, ROUND_HALF_TO_EVEN)
 * with no `Double` fallback for core decimal arithmetic.
 */
abstract class SharedGoldenPrecisionTest(
    private val decimalFactory: PlatformDecimalFactory = BignumPlatformDecimalFactory
) {
    private val engine = MultiplatformMathEngine(decimalFactory)
    private val formatter = MultiplatformNumberFormatter(decimalFactory)
    private val inputHelper = MultiplatformCalculatorInputHelper(decimalFactory)

    @Test
    fun golden_34DigitDecimal128AndHalfEvenRounding() {
        val one = decimalFactory.fromString("1")!!
        val three = decimalFactory.fromString("3")!!
        val oneThird = one / three
        assertEquals(34, oneThird.toPlainString().substringAfter('.').length)
        assertEquals("0.3333333333333333333333333333", oneThird.toCleanedPlainString())

        // Verify BANKER's (HALF_EVEN) tie-breaking at the 34th significant digit
        // 1 + 5e-34 -> even 34th digit (0) stays 1; 1.0...1 + 5e-34 -> odd 34th digit rounds to even (2)
        val tieEvenA = decimalFactory.fromString("1.0000000000000000000000000000000005")!!
        val tieEvenB = decimalFactory.fromString("1.0000000000000000000000000000000015")!!
        val sumA = (tieEvenA + decimalFactory.zero).toPlainString()
        val sumB = (tieEvenB + decimalFactory.zero).toPlainString()
        assertEquals("1", sumA.trimEnd('0').trimEnd('.'))
        assertEquals("1.000000000000000000000000000000002", sumB.trimEnd('0').trimEnd('.'))

        // High-precision big integer multiplication preserving >15 digits
        val x = decimalFactory.fromString("1234567890123456")!!
        val y = decimalFactory.fromString("2")!!
        assertEquals("2469135780246912", (x * y).toCleanedPlainString())
    }

    @Test
    fun golden_scientificNotationEulerNegativeAndThresholds() {
        val r1 = engine.evaluate("1.0E12+5") as MultiplatformEvalResult.Success
        assertEquals("1000000000005", inputHelper.toRawPlain(r1.exactValue))
        assertEquals("1.000.000.000.005", formatter.formatDecimal(r1.exactValue, AppLanguage.TURKISH))

        val r2 = engine.evaluate("1.5E-6×2") as MultiplatformEvalResult.Success
        assertEquals("0.000003", r2.exactValue.toCleanedPlainString())

        val euler = engine.evaluate("2e") as MultiplatformEvalResult.Success
        assertTrue(abs(euler.value - 2.0 * kotlin.math.E) < 1e-12)

        // IEEE-754 0.1 + 0.2 trap must remain exact 0.3
        val pointThree = engine.evaluate("0.1+0.2") as MultiplatformEvalResult.Success
        assertEquals("0.3", pointThree.exactValue.toCleanedPlainString())

        // Negative values & negative bases
        val negExpr = engine.evaluate("-2^3+5") as MultiplatformEvalResult.Success
        assertEquals("-3", negExpr.exactValue.toCleanedPlainString())
        val negTwo = decimalFactory.fromString("-2")!!
        assertEquals("-8", negTwo.powInt(3).toCleanedPlainString())

        // 1E16 scientific threshold & 1E-13 zero snap threshold
        val belowUpper = engine.evaluate("9999999999999999") as MultiplatformEvalResult.Success
        assertEquals("9.999.999.999.999.999", formatter.formatDecimal(belowUpper.exactValue, AppLanguage.TURKISH))
        assertEquals("9,999,999,999,999,999", formatter.formatDecimal(belowUpper.exactValue, AppLanguage.ENGLISH))
        assertEquals("9,999,999,999,999,999", formatter.formatDecimal(belowUpper.exactValue, AppLanguage.ARABIC))

        val atUpper = engine.evaluate("10000000000000000") as MultiplatformEvalResult.Success
        assertTrue(formatter.formatDecimal(atUpper.exactValue, AppLanguage.ENGLISH).contains("E"))

        val nearZero = decimalFactory.fromString("0.00000000000001")!!
        assertEquals("0", nearZero.toCleanedPlainString())
        assertNotNull(decimalFactory.fromString("1E12"))
    }

    @Test
    fun golden_overflowDivisionPercentagesAndScientific() {
        assertEquals(MultiplatformEvalResult.Error(MathErrorType.OVERFLOW), engine.evaluate("1E308×10"))
        assertEquals(MultiplatformEvalResult.Error(MathErrorType.DIVISION_BY_ZERO), engine.evaluate("5÷0"))

        val pctAdd = engine.evaluate("200+10%") as MultiplatformEvalResult.Success
        assertEquals("220", pctAdd.exactValue.toCleanedPlainString())

        val pctSingle = engine.evaluate("50%") as MultiplatformEvalResult.Success
        assertEquals("0.5", pctSingle.exactValue.toCleanedPlainString())

        val sin30 = engine.evaluate("sin(30)", AngleMode.DEG) as MultiplatformEvalResult.Success
        assertTrue(abs(sin30.value - 0.5) < 1e-12)

        val tenPow12 = decimalFactory.fromString("10")!!.powInt(12)
        assertEquals("1000000000000", tenPow12.toCleanedPlainString())
    }
}
