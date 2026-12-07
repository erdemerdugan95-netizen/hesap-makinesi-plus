package com.hesapmakinesiplus.app.domain.engine

import com.hesapmakinesiplus.app.domain.model.AmortizationRow
import com.hesapmakinesiplus.app.domain.model.DiscountResult
import com.hesapmakinesiplus.app.domain.model.LoanResult
import com.hesapmakinesiplus.app.domain.model.PercentageMode
import com.hesapmakinesiplus.app.domain.model.PercentageResult
import com.hesapmakinesiplus.app.domain.model.VatDirection
import com.hesapmakinesiplus.app.domain.model.VatResult
import kotlin.math.max
import kotlin.math.pow

object FinancialCalculator {

    const val MAX_LOAN_MONTHS = 360
    const val MAX_LOAN_YEARS = 30

    fun calculatePercentage(
        mode: PercentageMode,
        firstValue: Double,
        secondValue: Double
    ): PercentageResult? {
        return when (mode) {
            PercentageMode.PERCENT_OF -> {
                // firstValue% of secondValue
                PercentageResult(primaryValue = secondValue * (firstValue / 100.0))
            }
            PercentageMode.WHAT_PERCENT -> {
                if (secondValue == 0.0) return null
                PercentageResult(primaryValue = (firstValue / secondValue) * 100.0)
            }
            PercentageMode.PERCENT_CHANGE -> {
                if (firstValue == 0.0) return null
                val diff = secondValue - firstValue
                val pct = (diff / firstValue) * 100.0
                PercentageResult(primaryValue = pct, secondaryValue = diff)
            }
            PercentageMode.ADD_SUB_PERCENT -> {
                val delta = firstValue * (secondValue / 100.0)
                PercentageResult(
                    primaryValue = firstValue + delta,
                    secondaryValue = firstValue - delta
                )
            }
        }
    }

    fun calculateDiscount(
        originalPrice: Double,
        discountPercent: Double,
        extraDiscountPercent: Double = 0.0,
        vatPercent: Double = 0.0,
        extraDiscountAsAmount: Boolean = false
    ): DiscountResult {
        val safePrice = max(0.0, originalPrice)
        val d1 = discountPercent.coerceIn(0.0, 100.0) / 100.0
        val safeVat = max(0.0, vatPercent) / 100.0

        val afterFirst = safePrice * (1.0 - d1)
        val afterSecond = if (extraDiscountAsAmount) {
            max(0.0, afterFirst - max(0.0, extraDiscountPercent))
        } else {
            val d2 = extraDiscountPercent.coerceIn(0.0, 100.0) / 100.0
            afterFirst * (1.0 - d2)
        }
        val savings = safePrice - afterSecond
        val vatAmount = afterSecond * safeVat
        val finalPrice = afterSecond + vatAmount
        val effectivePct = if (safePrice > 0.0) (savings / safePrice) * 100.0 else 0.0

        return DiscountResult(
            originalPrice = safePrice,
            finalPrice = finalPrice,
            totalSavings = savings,
            effectiveDiscountPercent = effectivePct,
            vatAmount = vatAmount
        )
    }

    fun calculateVat(
        amount: Double,
        ratePercent: Double,
        direction: VatDirection
    ): VatResult {
        val safeAmount = max(0.0, amount)
        val safeRate = max(0.0, ratePercent)
        val rateDecimal = safeRate / 100.0

        return when (direction) {
            VatDirection.EXCLUDED_TO_INCLUDED -> {
                val vat = safeAmount * rateDecimal
                VatResult(
                    netAmount = safeAmount,
                    vatAmount = vat,
                    grossAmount = safeAmount + vat,
                    ratePercent = safeRate
                )
            }
            VatDirection.INCLUDED_TO_EXCLUDED -> {
                val net = if (1.0 + rateDecimal > 0.0) safeAmount / (1.0 + rateDecimal) else safeAmount
                val vat = safeAmount - net
                VatResult(
                    netAmount = net,
                    vatAmount = vat,
                    grossAmount = safeAmount,
                    ratePercent = safeRate
                )
            }
        }
    }

    /**
     * Standard annuity loan amortization.
     * When [includeTurkeyConsumerTax] is true, adds 15% KKDF + 15% BSMV (total 30% tax on monthly interest),
     * matching Turkish banking consumer loan schedules.
     */
    fun calculateLoan(
        principal: Double,
        ratePercent: Double,
        isAnnualRate: Boolean,
        termMonths: Int,
        includeTurkeyConsumerTax: Boolean = false
    ): LoanResult? {
        if (principal <= 0.0 || termMonths !in 1..MAX_LOAN_MONTHS || ratePercent < 0.0) return null

        val baseMonthlyRate = if (isAnnualRate) (ratePercent / 12.0) / 100.0 else ratePercent / 100.0
        val taxMultiplier = if (includeTurkeyConsumerTax) 0.30 else 0.0 // 15% KKDF + 15% BSMV on interest
        val effectiveMonthlyRate = baseMonthlyRate * (1.0 + taxMultiplier)

        val monthlyPayment = if (effectiveMonthlyRate == 0.0) {
            principal / termMonths
        } else {
            val factor = (1.0 + effectiveMonthlyRate).pow(termMonths)
            principal * (effectiveMonthlyRate * factor) / (factor - 1.0)
        }

        val schedule = mutableListOf<AmortizationRow>()
        var remaining = principal
        var totalInterest = 0.0
        var totalTax = 0.0
        var totalPayment = 0.0

        for (month in 1..termMonths) {
            val rawInterest = remaining * baseMonthlyRate
            val tax = rawInterest * taxMultiplier
            var principalPart = monthlyPayment - rawInterest - tax
            var paymentThisMonth = monthlyPayment
            if (month == termMonths || principalPart > remaining) {
                principalPart = remaining
                paymentThisMonth = principalPart + rawInterest + tax
            }
            remaining = max(0.0, remaining - principalPart)

            totalInterest += rawInterest
            totalTax += tax
            totalPayment += paymentThisMonth

            schedule.add(
                AmortizationRow(
                    month = month,
                    payment = paymentThisMonth,
                    principalPart = principalPart,
                    interestPart = rawInterest,
                    taxPart = tax,
                    remainingBalance = remaining
                )
            )
        }

        return LoanResult(
            monthlyPayment = monthlyPayment,
            totalPayment = totalPayment,
            totalInterest = totalInterest,
            totalTax = totalTax,
            effectiveMonthlyRatePercent = effectiveMonthlyRate * 100.0,
            schedule = schedule
        )
    }
}
