package com.happyappstudio.vntax.core.business

object BusinessTaxYearlyRule {

    fun calculate(
        year: Int,
        annualRevenue: Long,
        annualExpense: Long?,
        businessType: BusinessType,
        method: BusinessTaxMethod,
        vatReduced: Boolean = false
    ): BusinessTaxResult {

        val profit = annualRevenue - (annualExpense ?: 0)
        val caseType = BusinessTaxRules.caseOf(annualRevenue)

        val allowed =
            BusinessTaxRules.allowedMethods(year, annualRevenue, businessType)
        val appliedMethod = if (method in allowed) method else allowed.first()

        if (caseType == BusinessCase.EXEMPT) {
            return BusinessTaxResult(
                revenue = annualRevenue,
                profit = profit,
                vatTax = 0,
                personalTaxBeforeReduction = 0,
                personalTaxReduction = 0,
                personalTax = 0,
                totalTax = 0,
                caseType = caseType,
                method = appliedMethod,
                vatRateBps = 0,
                personalRateBps = 0,
                personalTaxReductionPercent = 0
            )
        }

        // Thuế GTGT tính trên toàn bộ doanh thu, không trừ 1 tỷ đồng.
        val vatRateBps =
            BusinessTaxRules.vatRateBps(year, businessType, vatReduced)
        val vat = annualRevenue.applyRate(vatRateBps)

        val personalRateBps = when (appliedMethod) {
            BusinessTaxMethod.REVENUE -> businessType.personalRateBps
            BusinessTaxMethod.PROFIT -> BusinessTaxRules.profitRateBps(annualRevenue)
        }

        val personalTaxBase = when (appliedMethod) {
            BusinessTaxMethod.REVENUE -> annualRevenue - BusinessTaxRules.EXEMPT_REVENUE
            BusinessTaxMethod.PROFIT -> profit
        }.coerceAtLeast(0)

        val beforeReduction = personalTaxBase.applyRate(personalRateBps)
        val reductionPercent =
            BusinessTaxRules.personalTaxReductionPercent(year, annualRevenue)
        val reduction = beforeReduction.percent(reductionPercent)
        val personal = beforeReduction - reduction

        return BusinessTaxResult(
            revenue = annualRevenue,
            profit = profit,
            vatTax = vat,
            personalTaxBeforeReduction = beforeReduction,
            personalTaxReduction = reduction,
            personalTax = personal,
            totalTax = vat + personal,
            caseType = caseType,
            method = appliedMethod,
            vatRateBps = vatRateBps,
            personalRateBps = personalRateBps,
            personalTaxReductionPercent = reductionPercent
        )
    }
}

/** Làm tròn đến đồng. */
internal fun Long.applyRate(bps: Int): Long = (this * bps + 5_000) / 10_000

internal fun Long.percent(percent: Int): Long = (this * percent + 50) / 100
