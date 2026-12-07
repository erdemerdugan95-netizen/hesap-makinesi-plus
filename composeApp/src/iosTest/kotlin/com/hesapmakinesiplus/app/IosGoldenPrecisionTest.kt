package com.hesapmakinesiplus.app

import com.hesapmakinesiplus.app.domain.engine.MathErrorType
import com.hesapmakinesiplus.app.domain.engine.MultiplatformEvalResult
import com.hesapmakinesiplus.app.domain.engine.MultiplatformMathEngine
import com.hesapmakinesiplus.app.domain.engine.NumberFormatter
import com.hesapmakinesiplus.app.domain.model.AngleMode
import com.hesapmakinesiplus.app.domain.model.AppLanguage
import com.hesapmakinesiplus.app.platform.IosPlatformDecimalFactory
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Executes golden precision, rounding, scientific, factorial, trig, negative-exponent,
 * overflow, division-by-zero, and locale formatting checks against iOS
 * `IosPlatformDecimalFactory` (`bignum 0.4.0`) inside Kotlin/Native (`iosSimulatorArm64Test`).
 */
class IosGoldenPrecisionTest : SharedGoldenPrecisionTest(IosPlatformDecimalFactory) {

    private val engine = MultiplatformMathEngine(IosPlatformDecimalFactory)

    @Test
    fun iosNumberFormatter_matchesTurkishEnglishAndArabicSeparators() {
        assertEquals(',', NumberFormatter.decimalSeparator(AppLanguage.TURKISH))
        assertEquals('.', NumberFormatter.groupingSeparator(AppLanguage.TURKISH))
        assertEquals('.', NumberFormatter.decimalSeparator(AppLanguage.ENGLISH))
        assertEquals(',', NumberFormatter.groupingSeparator(AppLanguage.ENGLISH))
        assertEquals('.', NumberFormatter.decimalSeparator(AppLanguage.ARABIC))
        assertEquals(',', NumberFormatter.groupingSeparator(AppLanguage.ARABIC))

        assertEquals("1.234.567,89", NumberFormatter.formatNumber(1234567.89, AppLanguage.TURKISH))
        assertEquals("1,234,567.89", NumberFormatter.formatNumber(1234567.89, AppLanguage.ENGLISH))
    }

    @Test
    fun iosNativeEngine_verifiesFactorialsTrigNegativeExponentsAndDomainErrors() {
        // Factorial parity (5! = 120, 170! finite, 171! overflow, -1! domain error)
        val fact5 = engine.evaluate("5!") as MultiplatformEvalResult.Success
        assertEquals("120", fact5.exactValue.toCleanedPlainString())
        assertTrue(engine.evaluate("170!") is MultiplatformEvalResult.Success)
        assertEquals(MultiplatformEvalResult.Error(MathErrorType.OVERFLOW), engine.evaluate("171!"))
        assertEquals(MultiplatformEvalResult.Error(MathErrorType.DOMAIN_ERROR), engine.evaluate("(-1)!"))

        // Negative exponents & division by zero on 0^-2
        val negExp = engine.evaluate("2^-2") as MultiplatformEvalResult.Success
        assertEquals("0.25", negExp.exactValue.toCleanedPlainString())
        assertEquals(MultiplatformEvalResult.Error(MathErrorType.DIVISION_BY_ZERO), engine.evaluate("0^-2"))

        // Trig (DEG/RAD) & inverse trig & domain errors
        val cos60 = engine.evaluate("cos(60)", AngleMode.DEG) as MultiplatformEvalResult.Success
        assertTrue(abs(cos60.value - 0.5) < 1e-12)
        val tan45 = engine.evaluate("tan(45)", AngleMode.DEG) as MultiplatformEvalResult.Success
        assertTrue(abs(tan45.value - 1.0) < 1e-12)
        val asinHalf = engine.evaluate("asin(0.5)", AngleMode.DEG) as MultiplatformEvalResult.Success
        assertTrue(abs(asinHalf.value - 30.0) < 1e-12)

        assertEquals(MultiplatformEvalResult.Error(MathErrorType.DOMAIN_ERROR), engine.evaluate("tan(90)", AngleMode.DEG))
        assertEquals(MultiplatformEvalResult.Error(MathErrorType.DOMAIN_ERROR), engine.evaluate("sqrt(-9)"))
        assertEquals(MultiplatformEvalResult.Error(MathErrorType.DOMAIN_ERROR), engine.evaluate("ln(0)"))
    }
}
