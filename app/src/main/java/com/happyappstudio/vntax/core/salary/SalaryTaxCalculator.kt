package com.happyappstudio.vntax.core.salary

object SalaryTaxCalculator {

    private const val INSURANCE_RATE = 0.105   // 10.5%

    fun calculate(
        year: Int,
        grossIncome: Long,
        insuranceMode: String,
        customInsuranceBase: Long?,
        dependents: Int
    ): SalaryTaxResult {

        val insuranceBase = if (insuranceMode == "CUSTOM" && customInsuranceBase != null) {
            customInsuranceBase
        } else {
            grossIncome
        }

        val insurance = (insuranceBase * INSURANCE_RATE).toLong()

        val (personalDeduction, dependentDeduction) =
            if (year == 2025) {
                Pair(11_000_000L, 4_400_000L)
            } else {
                Pair(15_500_000L, 6_200_000L)
            }

        val totalDeduction =
            personalDeduction + (dependentDeduction * dependents)

        val taxableIncome =
            grossIncome - insurance - totalDeduction

        if (taxableIncome <= 0) {
            return SalaryTaxResult(
                insurance = insurance,
                taxableIncome = 0,
                tax = 0
            )
        }

        val tax = if (year == 2025) {
            calculate2025Tax(taxableIncome)
        } else {
            calculate2026Tax(taxableIncome)
        }

        return SalaryTaxResult(
            insurance = insurance,
            taxableIncome = taxableIncome,
            tax = tax
        )
    }

    private fun calculate2025Tax(income: Long): Long {
        return when {
            income <= 5_000_000 -> income * 5 / 100
            income <= 10_000_000 -> income * 10 / 100 - 250_000
            income <= 18_000_000 -> income * 15 / 100 - 750_000
            income <= 32_000_000 -> income * 20 / 100 - 1_650_000
            income <= 52_000_000 -> income * 25 / 100 - 3_250_000
            income <= 80_000_000 -> income * 30 / 100 - 5_850_000
            else -> income * 35 / 100 - 9_850_000
        }
    }

    private fun calculate2026Tax(income: Long): Long {
        return when {
            income <= 10_000_000 -> income * 5 / 100
            income <= 30_000_000 -> income * 10 / 100 - 500_000
            income <= 60_000_000 -> income * 20 / 100 - 3_500_000
            income <= 100_000_000 -> income * 30 / 100 - 9_500_000
            else -> income * 35 / 100 - 14_500_000
        }
    }
}

data class SalaryTaxResult(
    val insurance: Long,
    val taxableIncome: Long,
    val tax: Long
)