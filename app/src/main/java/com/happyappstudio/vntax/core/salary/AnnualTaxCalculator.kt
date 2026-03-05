package com.happyappstudio.vntax.core.salary

import com.happyappstudio.vntax.data.local.entity.SalaryMonthlyEntity
import kotlin.math.max

data class AnnualResult(
    val totalGross: Long,
    val totalNonTaxableAllowance: Long,
    val totalInsurance: Long,
    val personalDeductionTotal: Long,
    val dependentDeductionTotal: Long,
    val taxableIncome: Long,
    val totalTaxPaid: Long,
    val annualTax: Long
)

object AnnualTaxCalculator {

    fun calculateAnnual(
        year: Int,
        monthlyData: List<SalaryMonthlyEntity>
    ): AnnualResult {

        if (monthlyData.isEmpty()) {
            return AnnualResult(
                totalGross = 0,
                totalNonTaxableAllowance = 0,
                totalInsurance = 0,
                personalDeductionTotal = 0,
                dependentDeductionTotal = 0,
                taxableIncome = 0,
                totalTaxPaid = 0,
                annualTax = 0
            )
        }

        val totalGross = monthlyData.sumOf { it.grossIncome }
        val totalInsurance = monthlyData.sumOf { it.insuranceAmount }
        val totalTaxPaid = monthlyData.sumOf { it.taxAmount }
        val totalNonTaxableAllowance = monthlyData.sumOf { it.nonTaxableAllowance }

        val (personalDeduction, dependentDeduction) =
            if (year == 2025)
                11_000_000L to 4_400_000L
            else
                15_500_000L to 6_200_000L

        // ===== số tháng có thu nhập =====
        val monthsWithIncome =
            monthlyData.count { it.grossIncome > 0 }

        // ===== giảm trừ bản thân =====
        val hasIncome = monthlyData.any { it.grossIncome > 0 }

        val personalDeductionTotal =
            if (hasIncome) personalDeduction * 12 else 0

        // ===== giảm trừ phụ thuộc theo tháng =====
        val dependentDeductionTotal =
            monthlyData.sumOf { it.dependents * dependentDeduction }

        // ===== thu nhập tính thuế =====
        val taxableIncome = max(
            0,
            totalGross -
                    totalInsurance -
                    personalDeductionTotal -
                    dependentDeductionTotal
        )

        // ===== tính thuế =====
        val annualTax =
            if (taxableIncome == 0L) 0
            else if (year == 2025)
                SalaryTaxCalculator.calculate2025Tax(taxableIncome)
            else
                SalaryTaxCalculator.calculate2026Tax(taxableIncome)

        return AnnualResult(
            totalGross = totalGross,
            totalNonTaxableAllowance = totalNonTaxableAllowance,
            totalInsurance = totalInsurance,
            personalDeductionTotal = personalDeductionTotal,
            dependentDeductionTotal = dependentDeductionTotal,
            taxableIncome = taxableIncome,
            totalTaxPaid = totalTaxPaid,
            annualTax = annualTax
        )
    }
}