package com.happyappstudio.vntax.core.salary

import com.happyappstudio.vntax.core.utils.MoneyFormatter

data class TaxBracketResult(
    val lowerBound: Long,
    val upperBound: Long?,
    val rate: Int,
    val taxablePortion: Long,
    val taxAmount: Long
)

object SalaryTaxCalculator {

    private const val INSURANCE_RATE = 0.105   // 10.5%

    fun calculate(
        year: Int,
        grossIncome: Long,
        nonTaxableAllowance: Long,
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
                tax = 0,
                netIncome = grossIncome + nonTaxableAllowance - insurance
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
            tax = tax,
            netIncome = grossIncome + nonTaxableAllowance - insurance - tax
        )
    }

    fun calculate2025Tax(income: Long): Long {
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

    fun calculate2026Tax(income: Long): Long {
        return when {
            income <= 10_000_000 -> income * 5 / 100
            income <= 30_000_000 -> income * 10 / 100 - 500_000
            income <= 60_000_000 -> income * 20 / 100 - 3_500_000
            income <= 100_000_000 -> income * 30 / 100 - 9_500_000
            else -> income * 35 / 100 - 14_500_000
        }
    }

    fun calculateBreakdown2025(taxableIncome: Long): List<TaxBracketResult> {

        val brackets = listOf(
            Triple(0L, 60_000_000L, 5),
            Triple(60_000_000L, 120_000_000L, 10),
            Triple(120_000_000L, 216_000_000L, 15),
            Triple(216_000_000L, 384_000_000L, 20),
            Triple(384_000_000L, 624_000_000L, 25),
            Triple(624_000_000L, 960_000_000L, 30),
            Triple(960_000_000L, null, 35)
        )

        var remaining = taxableIncome
        val result = mutableListOf<TaxBracketResult>()

        for ((lower, upper, rate) in brackets) {

            if (remaining <= 0) break

            val bracketLimit = if (upper != null) upper - lower else remaining

            val portion = minOf(remaining, bracketLimit)

            val tax = portion * rate / 100

            result.add(
                TaxBracketResult(
                    lowerBound = lower,
                    upperBound = upper,
                    rate = rate,
                    taxablePortion = portion,
                    taxAmount = tax
                )
            )

            remaining -= portion
        }

        return result
    }

    fun calculateBreakdown2026(taxableIncome: Long): List<TaxBracketResult> {

        val brackets = listOf(
            Triple(0L, 10_000_000L, 5),
            Triple(10_000_000L, 30_000_000L, 10),
            Triple(30_000_000L, 60_000_000L, 20),
            Triple(60_000_000L, 100_000_000L, 30),
            Triple(100_000_000L, null, 35)
        )

        var remaining = taxableIncome
        val result = mutableListOf<TaxBracketResult>()

        for ((lower, upper, rate) in brackets) {

            if (remaining <= 0) break

            val bracketLimit =
                if (upper != null) upper - lower
                else remaining

            val portion = minOf(remaining, bracketLimit)

            val tax = portion * rate / 100

            result.add(
                TaxBracketResult(
                    lowerBound = lower,
                    upperBound = upper,
                    rate = rate,
                    taxablePortion = portion,
                    taxAmount = tax
                )
            )

            remaining -= portion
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

data class SalaryTaxResult(
    val insurance: Long,
    val taxableIncome: Long,
    val tax: Long,
    val netIncome: Long
)