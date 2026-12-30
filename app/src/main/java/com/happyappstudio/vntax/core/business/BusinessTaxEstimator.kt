package com.happyappstudio.vntax.core.business

/**
 * Tháng và quý được quy đổi ra cả năm để xác định mốc doanh thu, rồi chia đều.
 * Đây là số ước tính; số chính thức dựa trên doanh thu thực tế của cả năm.
 */
object BusinessTaxEstimator {

    const val MONTHS_PER_YEAR = 12
    const val QUARTERS_PER_YEAR = 4

    fun fromMonth(
        year: Int,
        monthlyRevenue: Long,
        monthlyExpense: Long?,
        businessType: BusinessType,
        method: BusinessTaxMethod,
        vatReduced: Boolean = false
    ): BusinessTaxResult = fromPeriod(
        MONTHS_PER_YEAR, year, monthlyRevenue, monthlyExpense,
        businessType, method, vatReduced
    )

    fun fromQuarter(
        year: Int,
        quarterRevenue: Long,
        quarterExpense: Long?,
        businessType: BusinessType,
        method: BusinessTaxMethod,
        vatReduced: Boolean = false
    ): BusinessTaxResult = fromPeriod(
        QUARTERS_PER_YEAR, year, quarterRevenue, quarterExpense,
        businessType, method, vatReduced
    )

    fun fromYear(
        year: Int,
        annualRevenue: Long,
        annualExpense: Long?,
        businessType: BusinessType,
        method: BusinessTaxMethod,
        vatReduced: Boolean = false
    ): BusinessTaxResult = BusinessTaxYearlyRule.calculate(
        year = year,
        annualRevenue = annualRevenue,
        annualExpense = annualExpense,
        businessType = businessType,
        method = method,
        vatReduced = vatReduced
    )

    private fun fromPeriod(
        periodsPerYear: Int,
        year: Int,
        revenue: Long,
        expense: Long?,
        businessType: BusinessType,
        method: BusinessTaxMethod,
        vatReduced: Boolean
    ): BusinessTaxResult = fromYear(
        year = year,
        annualRevenue = revenue * periodsPerYear,
        annualExpense = expense?.times(periodsPerYear),
        businessType = businessType,
        method = method,
        vatReduced = vatReduced
    ).scale(periodsPerYear)

    private fun BusinessTaxResult.scale(divisor: Int): BusinessTaxResult {

        val vat = vatTax / divisor
        val beforeReduction = personalTaxBeforeReduction / divisor
        val personal = personalTax / divisor

        return copy(
            revenue = revenue / divisor,
            profit = profit / divisor,
            vatTax = vat,
            personalTaxBeforeReduction = beforeReduction,
            personalTaxReduction = beforeReduction - personal,
            personalTax = personal,
            totalTax = vat + personal
        )
    }
}
