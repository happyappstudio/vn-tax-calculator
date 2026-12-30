package com.happyappstudio.vntax.core.salary

import com.happyappstudio.vntax.core.utils.MoneyFormatter

data class TaxBracketResult(
    val lowerBound: Long,
    val upperBound: Long?,
    val rate: Int,
    val taxablePortion: Long,
    val taxAmount: Long
)

data class SalaryTaxResult(
    val insurance: Long,
    val personalDeduction: Long,
    val dependentDeduction: Long,
    val taxableIncome: Long,
    val tax: Long,
    val netIncome: Long
)

object SalaryTaxCalculator {

    // Phần nghìn, phần người lao động đóng.
    private const val SOCIAL_AND_HEALTH_RATE = 95 // BHXH 8% + BHYT 1,5%
    private const val UNEMPLOYMENT_RATE = 10      // BHTN 1%

    fun calculate(
        year: Int,
        month: Int,
        grossIncome: Long,
        nonTaxableAllowance: Long,
        insuranceMode: String,
        customInsuranceBase: Long?,
        dependents: Int,
        region: WageRegion = WageRegion.I
    ): SalaryTaxResult {

        val insurance = calculateInsurance(
            year = year,
            month = month,
            base = insuranceBase(grossIncome, insuranceMode, customInsuranceBase),
            region = region
        )

        val personalDeduction = SalaryTaxRules.personalDeduction(year)
        val dependentDeduction = SalaryTaxRules.dependentDeduction(year) * dependents

        val taxableIncome =
            (grossIncome - insurance - personalDeduction - dependentDeduction)
                .coerceAtLeast(0)

        val tax = calculateMonthlyTax(year, taxableIncome)

        return SalaryTaxResult(
            insurance = insurance,
            personalDeduction = personalDeduction,
            dependentDeduction = dependentDeduction,
            taxableIncome = taxableIncome,
            tax = tax,
            netIncome = grossIncome + nonTaxableAllowance - insurance - tax
        )
    }

    fun insuranceBase(
        grossIncome: Long,
        insuranceMode: String,
        customInsuranceBase: Long?
    ): Long =
        if (insuranceMode == "CUSTOM" && customInsuranceBase != null)
            customInsuranceBase
        else
            grossIncome

    fun calculateInsurance(
        year: Int,
        month: Int,
        base: Long,
        region: WageRegion
    ): Long {
        val socialBase =
            minOf(base, SalaryTaxRules.socialInsuranceCap(year, month))
        val unemploymentBase =
            minOf(base, SalaryTaxRules.unemploymentInsuranceCap(year, region))

        return (socialBase * SOCIAL_AND_HEALTH_RATE +
                unemploymentBase * UNEMPLOYMENT_RATE) / 1_000
    }

    fun calculateMonthlyTax(year: Int, taxableIncome: Long): Long =
        progressiveTax(taxableIncome, SalaryTaxRules.monthlyBrackets(year))

    fun calculateAnnualTax(year: Int, taxableIncome: Long): Long =
        progressiveTax(taxableIncome, SalaryTaxRules.annualBrackets(year))

    fun annualBreakdown(year: Int, taxableIncome: Long): List<TaxBracketResult> =
        breakdown(taxableIncome, SalaryTaxRules.annualBrackets(year))

    private fun progressiveTax(income: Long, brackets: List<TaxBracket>): Long =
        breakdown(income, brackets).sumOf { it.taxablePortion * it.rate } / 100

    private fun breakdown(
        income: Long,
        brackets: List<TaxBracket>
    ): List<TaxBracketResult> {

        val result = mutableListOf<TaxBracketResult>()
        var lower = 0L

        for (bracket in brackets) {

            if (income <= lower) break

            val portion = minOf(income, bracket.upTo ?: income) - lower

            result += TaxBracketResult(
                lowerBound = lower,
                upperBound = bracket.upTo,
                rate = bracket.rate,
                taxablePortion = portion,
                taxAmount = portion * bracket.rate / 100
            )

            lower = bracket.upTo ?: break
        }

        return result
    }

    fun TaxBracketResult.rangeText(): String {
        return if (upperBound != null) {
            "${MoneyFormatter.format(lowerBound)} - ${MoneyFormatter.format(upperBound)}"
        } else {
            "Trên ${MoneyFormatter.format(lowerBound)}"
        }
    }
}
