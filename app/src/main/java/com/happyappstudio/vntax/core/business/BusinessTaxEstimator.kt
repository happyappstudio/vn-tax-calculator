package com.happyappstudio.vntax.core.business

object BusinessTaxEstimator {

    fun fromMonth(
        monthlyRevenue: Long,
        monthlyExpense: Long?,
        businessType: BusinessType,
        method: BusinessTaxMethod
    ): BusinessTaxResult {

        val annualRevenue = monthlyRevenue * 12
        val annualExpense = monthlyExpense?.times(12)

        val yearly = BusinessTaxYearlyRule.calculate(
            annualRevenue = annualRevenue,
            annualExpense = annualExpense,
            businessType = businessType,
            method = method
        )

        return yearly.scale(12)
    }

    fun fromQuarter(
        quarterRevenue: Long,
        quarterExpense: Long?,
        businessType: BusinessType,
        method: BusinessTaxMethod
    ): BusinessTaxResult {

        val annualRevenue = quarterRevenue * 4
        val annualExpense = quarterExpense?.times(4)

        val yearly = BusinessTaxYearlyRule.calculate(
            annualRevenue = annualRevenue,
            annualExpense = annualExpense,
            businessType = businessType,
            method = method
        )

        return yearly.scale(4)
    }

    fun fromYear(
        annualRevenue: Long,
        annualExpense: Long?,
        businessType: BusinessType,
        method: BusinessTaxMethod
    ): BusinessTaxResult {

        return BusinessTaxYearlyRule.calculate(
            annualRevenue = annualRevenue,
            annualExpense = annualExpense,
            businessType = businessType,
            method = method
        )
    }

    private fun BusinessTaxResult.scale(divisor: Int): BusinessTaxResult {

        val scaledRevenue = revenue / divisor
        val scaledProfit = profit / divisor
        val scaledVat = vatTax / divisor
        val scaledPersonal = personalTax / divisor

        return copy(
            revenue = scaledRevenue,
            profit = scaledProfit,
            vatTax = scaledVat,
            personalTax = scaledPersonal,
            totalTax = scaledVat + scaledPersonal
        )
    }
}