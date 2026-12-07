package com.hesapmakinesiplus.app

import com.hesapmakinesiplus.app.data.remote.CurrencyRepository
import com.hesapmakinesiplus.app.domain.engine.FinancialCalculator
import com.hesapmakinesiplus.app.domain.engine.NumberFormatter
import com.hesapmakinesiplus.app.domain.engine.UnitConverterEngine
import com.hesapmakinesiplus.app.domain.model.AppLanguage
import com.hesapmakinesiplus.app.domain.model.PercentageMode
import com.hesapmakinesiplus.app.domain.model.UnitCategory
import com.hesapmakinesiplus.app.domain.model.VatDirection
import com.hesapmakinesiplus.app.ui.strings.stringsFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class FinancialAndUnitTest {

    @Test
    fun percentageCalculations_allModes() {
        val p1 = FinancialCalculator.calculatePercentage(PercentageMode.PERCENT_OF, 20.0, 1500.0)
        assertEquals(300.0, p1!!.primaryValue, 1e-9)

        val p2 = FinancialCalculator.calculatePercentage(PercentageMode.WHAT_PERCENT, 45.0, 180.0)
        assertEquals(25.0, p2!!.primaryValue, 1e-9)

        val p3 = FinancialCalculator.calculatePercentage(PercentageMode.PERCENT_CHANGE, 100.0, 135.0)
        assertEquals(35.0, p3!!.primaryValue, 1e-9)
        assertEquals(35.0, p3.secondaryValue!!, 1e-9)

        val p4 = FinancialCalculator.calculatePercentage(PercentageMode.ADD_SUB_PERCENT, 1000.0, 15.0)
        assertEquals(1150.0, p4!!.primaryValue, 1e-9)
        assertEquals(850.0, p4.secondaryValue!!, 1e-9)
    }

    @Test
    fun discountCalculation_withExtraDiscountAndVat() {
        val res = FinancialCalculator.calculateDiscount(
            originalPrice = 1000.0,
            discountPercent = 20.0,
            extraDiscountPercent = 10.0,
            vatPercent = 0.0
        )
        assertEquals(720.0, res.finalPrice, 1e-9)
        assertEquals(280.0, res.totalSavings, 1e-9)
        assertEquals(28.0, res.effectiveDiscountPercent, 1e-9)

        val amountRes = FinancialCalculator.calculateDiscount(
            originalPrice = 5000.0,
            discountPercent = 20.0,
            extraDiscountPercent = 1000.0,
            vatPercent = 0.0,
            extraDiscountAsAmount = true
        )
        assertEquals(3000.0, amountRes.finalPrice, 1e-9)
        assertEquals(2000.0, amountRes.totalSavings, 1e-9)
        assertEquals(40.0, amountRes.effectiveDiscountPercent, 1e-9)

        val cappedAmountRes = FinancialCalculator.calculateDiscount(
            originalPrice = 5000.0,
            discountPercent = 20.0,
            extraDiscountPercent = 10000.0,
            vatPercent = 0.0,
            extraDiscountAsAmount = true
        )
        assertEquals(0.0, cappedAmountRes.finalPrice, 1e-9)
        assertEquals(5000.0, cappedAmountRes.totalSavings, 1e-9)
    }

    @Test
    fun vatCalculations_excludedAndIncluded() {
        val exclToIncl = FinancialCalculator.calculateVat(1000.0, 20.0, VatDirection.EXCLUDED_TO_INCLUDED)
        assertEquals(1000.0, exclToIncl.netAmount, 1e-9)
        assertEquals(200.0, exclToIncl.vatAmount, 1e-9)
        assertEquals(1200.0, exclToIncl.grossAmount, 1e-9)

        val inclToExcl = FinancialCalculator.calculateVat(1200.0, 20.0, VatDirection.INCLUDED_TO_EXCLUDED)
        assertEquals(1000.0, inclToExcl.netAmount, 1e-9)
        assertEquals(200.0, inclToExcl.vatAmount, 1e-9)
        assertEquals(1200.0, inclToExcl.grossAmount, 1e-9)
    }

    @Test
    fun loanAmortization_balancesOutToZero() {
        val loan = FinancialCalculator.calculateLoan(
            principal = 100_000.0,
            ratePercent = 3.5,
            isAnnualRate = false,
            termMonths = 12,
            includeTurkeyConsumerTax = true
        )
        assertNotNull(loan)
        assertEquals(12, loan!!.schedule.size)
        val totalPrincipalPaid = loan.schedule.sumOf { it.principalPart }
        assertEquals(100_000.0, totalPrincipalPaid, 1e-4)
        assertEquals(0.0, loan.schedule.last().remainingBalance, 1e-4)
    }

    @Test
    fun loanTermLimits_enforcesMax360Months() {
        val maxValid = FinancialCalculator.calculateLoan(
            principal = 100_000.0,
            ratePercent = 2.5,
            isAnnualRate = false,
            termMonths = FinancialCalculator.MAX_LOAN_MONTHS
        )
        assertNotNull(maxValid)
        assertEquals(360, maxValid!!.schedule.size)

        val over30Years = FinancialCalculator.calculateLoan(
            principal = 100_000.0,
            ratePercent = 2.5,
            isAnnualRate = false,
            termMonths = 35 * 12
        )
        assertNull(over30Years)

        val over360Months = FinancialCalculator.calculateLoan(
            principal = 100_000.0,
            ratePercent = 2.5,
            isAnnualRate = false,
            termMonths = 361
        )
        assertNull(over360Months)
    }

    @Test
    fun unitConversions_acrossCategories() {
        val km = UnitConverterEngine.unitsForCategory(UnitCategory.LENGTH).first { it.id == "km" }
        val m = UnitConverterEngine.unitsForCategory(UnitCategory.LENGTH).first { it.id == "m" }
        assertEquals(2500.0, UnitConverterEngine.convert(2.5, km, m), 1e-9)

        val c = UnitConverterEngine.unitsForCategory(UnitCategory.TEMPERATURE).first { it.id == "c" }
        val f = UnitConverterEngine.unitsForCategory(UnitCategory.TEMPERATURE).first { it.id == "f" }
        val k = UnitConverterEngine.unitsForCategory(UnitCategory.TEMPERATURE).first { it.id == "k" }
        assertEquals(212.0, UnitConverterEngine.convert(100.0, c, f), 1e-9)
        assertEquals(273.15, UnitConverterEngine.convert(0.0, c, k), 1e-9)

        val gb = UnitConverterEngine.unitsForCategory(UnitCategory.DATA).first { it.id == "gb" }
        val mb = UnitConverterEngine.unitsForCategory(UnitCategory.DATA).first { it.id == "mb" }
        assertEquals(1024.0, UnitConverterEngine.convert(1.0, gb, mb), 1e-9)
    }

    @Test
    fun numberFormatter_parsesBothLocales() {
        assertEquals(1234.56, NumberFormatter.parseInput("1.234,56")!!, 1e-9)
        assertEquals(1234.56, NumberFormatter.parseInput("1,234.56")!!, 1e-9)
        assertEquals(3.5, NumberFormatter.parseInput("3.5")!!, 1e-9)
        assertEquals(3.5, NumberFormatter.parseInput("3,5")!!, 1e-9)
        assertEquals(1032.0, NumberFormatter.parseFormattedNumber("1.032", AppLanguage.TURKISH)!!, 1e-9)
        assertEquals(1032.0, NumberFormatter.parseFormattedNumber("1,032", AppLanguage.ENGLISH)!!, 1e-9)
    }

    @Test
    fun allLanguages_unitsAndCurrenciesLocalizedNonBlank() {
        AppLanguage.entries.forEach { lang ->
            val s = stringsFor(lang)
            assertFalse(s.appTitleMain.isBlank())
            assertFalse(s.loanMaxTermWarning.isBlank())
            assertFalse(s.aboutBody.isBlank())
            assertFalse(s.privacyBody.isBlank())
            assertFalse(s.termsBody.isBlank())
            UnitConverterEngine.allUnits.forEach { unit ->
                assertFalse(unit.localizedName(lang).isBlank())
            }
            CurrencyRepository.SUPPORTED_CURRENCIES.forEach { curr ->
                assertFalse(curr.localizedName(lang).isBlank())
            }
        }
    }
}
