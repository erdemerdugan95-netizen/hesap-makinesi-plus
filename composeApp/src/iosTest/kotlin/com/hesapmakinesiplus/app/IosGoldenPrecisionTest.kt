package com.hesapmakinesiplus.app

import com.hesapmakinesiplus.app.domain.engine.NumberFormatter
import com.hesapmakinesiplus.app.domain.model.AppLanguage
import com.hesapmakinesiplus.app.platform.IosPlatformDecimalFactory
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Executes the shared golden precision vectors against iOS `IosPlatformDecimalFactory`
 * (`com.ionspin.kotlin:bignum:0.4.0`, 34-digit DECIMAL128, HALF_EVEN) and verifies
 * iOS `NumberFormatter` localization rules when run on macOS/Xcode (`iosSimulatorArm64Test`).
 */
class IosGoldenPrecisionTest : SharedGoldenPrecisionTest(IosPlatformDecimalFactory) {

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
}
