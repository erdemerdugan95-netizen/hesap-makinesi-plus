package com.hesapmakinesiplus.app

import com.hesapmakinesiplus.app.domain.engine.CalculatorInputHelper
import com.hesapmakinesiplus.app.domain.engine.MathErrorType
import com.hesapmakinesiplus.app.domain.engine.MathEvalResult
import com.hesapmakinesiplus.app.domain.engine.MathExpressionEngine
import com.hesapmakinesiplus.app.domain.engine.MultiplatformCalculatorInputHelper
import com.hesapmakinesiplus.app.domain.engine.MultiplatformEvalResult
import com.hesapmakinesiplus.app.domain.engine.MultiplatformMathEngine
import com.hesapmakinesiplus.app.domain.engine.MultiplatformNumberFormatter
import com.hesapmakinesiplus.app.domain.engine.NumberFormatter
import com.hesapmakinesiplus.app.domain.model.AngleMode
import com.hesapmakinesiplus.app.domain.model.AppLanguage
import com.hesapmakinesiplus.app.platform.AndroidPlatformDecimalFactory
import com.hesapmakinesiplus.app.platform.BignumPlatformDecimalFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

/**
 * Cross-verifies Android `java.math.BigDecimal` (DECIMAL128) against the multiplatform
 * `ionspin/bignum 0.4.0` engine (`34` digits, `ROUND_HALF_TO_EVEN`) used by iOS across
 * identical golden calculation, rounding, threshold, scientific notation, and overflow vectors.
 */
class GoldenCrossPlatformPrecisionTest {

    private val decimalFactory = AndroidPlatformDecimalFactory
    private val bignumFactory = BignumPlatformDecimalFactory
    private val bignumEngine = MultiplatformMathEngine(bignumFactory)
    private val bignumFormatter = MultiplatformNumberFormatter(bignumFactory)
    private val bignumInputHelper = MultiplatformCalculatorInputHelper(bignumFactory)

    @Test
    fun goldenVector_scientificNotationAndEulerDisambiguation() {
        val r1 = MathExpressionEngine.evaluate("1.0E12+5")
        assertTrue(r1 is MathEvalResult.Success)
        val exact1 = (r1 as MathEvalResult.Success).exactValue
        assertEquals(0, exact1.compareTo(BigDecimal("1000000000005")))
        assertEquals("1000000000005", CalculatorInputHelper.toRawPlain(exact1))
        assertEquals("1.000.000.000.005", NumberFormatter.formatBigDecimal(exact1, AppLanguage.TURKISH))

        val r2 = MathExpressionEngine.evaluate("1.5E-6×2") as MathEvalResult.Success
        assertEquals(0, r2.exactValue.compareTo(BigDecimal("0.000003")))

        // Standalone 'e' constant stays Euler's number (~2.7182818...)
        val euler = MathExpressionEngine.evaluate("2e") as MathEvalResult.Success
        assertEquals(2.0 * kotlin.math.E, euler.value, 1e-12)
    }

    @Test
    fun goldenVector_decimal128PrecisionAndThresholds() {
        // Classic IEEE-754 trap must remain exact 0.3
        val sum = MathExpressionEngine.evaluate("0.1+0.2") as MathEvalResult.Success
        assertEquals(0, sum.exactValue.compareTo(BigDecimal("0.3")))

        // 15+16 digit integer preservation up to 1E16 threshold
        val belowUpper = MathExpressionEngine.evaluate("9999999999999999") as MathEvalResult.Success
        assertEquals("9.999.999.999.999.999", NumberFormatter.formatBigDecimal(belowUpper.exactValue, AppLanguage.TURKISH))
        assertEquals("9,999,999,999,999,999", NumberFormatter.formatBigDecimal(belowUpper.exactValue, AppLanguage.ENGLISH))
        assertEquals("9,999,999,999,999,999", NumberFormatter.formatBigDecimal(belowUpper.exactValue, AppLanguage.ARABIC))

        val atUpper = MathExpressionEngine.evaluate("10000000000000000") as MathEvalResult.Success
        val formattedUpper = NumberFormatter.formatBigDecimal(atUpper.exactValue, AppLanguage.ENGLISH)
        assertTrue("Expected scientific notation at 1E16, got $formattedUpper", formattedUpper.contains("E"))

        // Near-zero snap threshold (< 1E-13 -> "0")
        val nearZero = decimalFactory.fromString("0.00000000000001")!!
        assertEquals("0", nearZero.toCleanedPlainString())
    }

    @Test
    fun goldenVector_decimal128HalfEvenParityInPlatformDecimal() {
        val a = decimalFactory.fromString("1")!!
        val b = decimalFactory.fromString("3")!!
        val divResult = a / b
        assertEquals(34, divResult.toPlainString().substringAfter('.').length)
        assertEquals("0.3333333333333333333333333333", divResult.toCleanedPlainString())

        // High-precision big integer multiplication preserving >15 digits
        val x = decimalFactory.fromString("1234567890123456")!!
        val y = decimalFactory.fromString("2")!!
        assertEquals("2469135780246912", (x * y).toCleanedPlainString())

        // Integer power under DECIMAL128
        val ten = decimalFactory.fromString("10")!!
        assertEquals("1000000000000", ten.powInt(12).toCleanedPlainString())

        val negTwo = decimalFactory.fromString("-2")!!
        assertEquals("-8", negTwo.powInt(3).toCleanedPlainString())
        assertNotNull(decimalFactory.fromString("1E12"))
    }

    @Test
    fun goldenVector_overflowDivisionAndScientificFunctions() {
        val overflow = MathExpressionEngine.evaluate("1E308×10")
        assertEquals(MathEvalResult.Error(MathErrorType.OVERFLOW), overflow)

        val divZero = MathExpressionEngine.evaluate("5÷0")
        assertEquals(MathEvalResult.Error(MathErrorType.DIVISION_BY_ZERO), divZero)

        val sin30 = MathExpressionEngine.evaluate("sin(30)", AngleMode.DEG) as MathEvalResult.Success
        assertEquals(0.5, sin30.value, 1e-12)

        val piProd = MathExpressionEngine.evaluate("π×2") as MathEvalResult.Success
        assertEquals(2.0 * kotlin.math.PI, piProd.value, 1e-12)

        val pct = MathExpressionEngine.evaluate("50%") as MathEvalResult.Success
        assertEquals(0, pct.exactValue.compareTo(BigDecimal("0.5")))
    }

    @Test
    fun androidBigDecimal_matchesBignum040_acrossAllGoldenVectors() {
        val expressions = listOf(
            "2+3×4",
            "0.1+0.2",
            "1÷3",
            "200+10%",
            "1.0E12+5",
            "1.5E-6×2",
            "1234567890123456×2",
            "9999999999999999",
            "10000000000000000",
            "-2^3+5",
            "2^-2",
            "0.00000000000001",
            "sin(30)",
            "cos(60)",
            "sqrt(2)",
            "π×2",
            "50%",
            "5!"
        )
        for (expr in expressions) {
            val androidRes = MathExpressionEngine.evaluate(expr, AngleMode.DEG) as MathEvalResult.Success
            val bignumRes = bignumEngine.evaluate(expr, AngleMode.DEG) as MultiplatformEvalResult.Success

            assertEquals("Raw plain mismatch for $expr",
                CalculatorInputHelper.toRawPlain(androidRes.exactValue),
                bignumInputHelper.toRawPlain(bignumRes.exactValue)
            )
            for (lang in AppLanguage.entries) {
                assertEquals("Formatted ($lang) mismatch for $expr",
                    NumberFormatter.formatBigDecimal(androidRes.exactValue, lang),
                    bignumFormatter.formatDecimal(bignumRes.exactValue, lang)
                )
            }
        }

        // Verify Android vs bignum HALF_EVEN 34-digit division + overflow + div-zero parity
        val androidOneThird = decimalFactory.fromString("1")!! / decimalFactory.fromString("3")!!
        val bignumOneThird = bignumFactory.fromString("1")!! / bignumFactory.fromString("3")!!
        assertEquals(androidOneThird.toPlainString(), bignumOneThird.toPlainString())
        assertEquals(androidOneThird.toCleanedPlainString(), bignumOneThird.toCleanedPlainString())

        // Verify BANKER's rounding tie-breaking parity at 34th significant digit
        val aEven = "1.0000000000000000000000000000000005"
        val aOdd = "1.0000000000000000000000000000000015"
        assertEquals(
            (decimalFactory.fromString(aEven)!! + decimalFactory.zero).toCleanedPlainString(),
            (bignumFactory.fromString(aEven)!! + bignumFactory.zero).toCleanedPlainString()
        )
        assertEquals(
            (decimalFactory.fromString(aOdd)!! + decimalFactory.zero).toCleanedPlainString(),
            (bignumFactory.fromString(aOdd)!! + bignumFactory.zero).toCleanedPlainString()
        )

        val errorCases = listOf("1E308×10" to MathErrorType.OVERFLOW, "5÷0" to MathErrorType.DIVISION_BY_ZERO, "sqrt(-1)" to MathErrorType.DOMAIN_ERROR)
        for ((expr, expectedError) in errorCases) {
            assertEquals(MathEvalResult.Error(expectedError), MathExpressionEngine.evaluate(expr))
            assertEquals(MultiplatformEvalResult.Error(expectedError), bignumEngine.evaluate(expr))
        }
    }
}
