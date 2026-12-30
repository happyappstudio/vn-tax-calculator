package com.happyappstudio.vntax.core.salary

import com.happyappstudio.vntax.data.local.entity.SalaryMonthlyEntity

/** Các khoản giảm trừ chỉ được tính khi cá nhân tự quyết toán. */
data class SettlementDeductions(
    val medical: Long = 0,
    val education: Long = 0,
    val charity: Long = 0
)

data class AnnualResult(
    val totalGross: Long = 0,
    val totalNonTaxableAllowance: Long = 0,
    val totalInsurance: Long = 0,
    val personalDeductionTotal: Long = 0,
    val dependentDeductionTotal: Long = 0,
    /** Y tế, giáo dục (đã áp mức trần) và từ thiện. */
    val otherDeductionTotal: Long = 0,
    val taxableIncome: Long = 0,
    /** Thuế đã khấu trừ trong năm. */
    val totalTaxPaid: Long = 0,
    val annualTax: Long = 0
) {
    /** Dương: phải nộp thêm. Âm: nộp thừa, được hoàn hoặc bù trừ. */
    val taxDue: Long get() = annualTax - totalTaxPaid
}

object AnnualTaxCalculator {

    /** Được miễn nếu số thuế phải nộp thêm sau quyết toán không vượt mức này. */
    const val EXEMPT_ADDITIONAL_TAX = 50_000L

    fun calculateAnnual(
        year: Int,
        monthlyData: List<SalaryMonthlyEntity>,
        region: WageRegion = WageRegion.I,
        deductions: SettlementDeductions = SettlementDeductions(),
        /** Theo chứng từ khấu trừ thuế; null thì cộng thuế hằng tháng do app tính. */
        actualTaxPaid: Long? = null
    ): AnnualResult {

        if (monthlyData.isEmpty()) return AnnualResult()

        // Tính lại từ dữ liệu người dùng nhập, vì số đã lưu có thể theo quy định cũ.
        val monthlyResults = monthlyData.map {
            SalaryTaxCalculator.calculate(
                year = year,
                month = it.month,
                grossIncome = it.grossIncome,
                nonTaxableAllowance = it.nonTaxableAllowance,
                insuranceMode = it.insuranceMode,
                customInsuranceBase = it.insuranceBase,
                dependents = it.dependents,
                region = region
            )
        }

        val totalGross = monthlyData.sumOf { it.grossIncome }
        val totalInsurance = monthlyResults.sumOf { it.insurance }

        // Bản thân được giảm trừ đủ 12 tháng kể cả khi không làm cả năm.
        val personalDeductionTotal =
            if (totalGross > 0) SalaryTaxRules.personalDeduction(year) * 12 else 0

        val dependentDeductionTotal = monthlyResults.sumOf { it.dependentDeduction }

        val otherDeductionTotal =
            minOf(deductions.medical, SalaryTaxRules.medicalDeductionCap(year)) +
                    minOf(deductions.education, SalaryTaxRules.educationDeductionCap(year)) +
                    deductions.charity

        val taxableIncome = (totalGross -
                totalInsurance -
                personalDeductionTotal -
                dependentDeductionTotal -
                otherDeductionTotal).coerceAtLeast(0)

        return AnnualResult(
            totalGross = totalGross,
            totalNonTaxableAllowance = monthlyData.sumOf { it.nonTaxableAllowance },
            totalInsurance = totalInsurance,
            personalDeductionTotal = personalDeductionTotal,
            dependentDeductionTotal = dependentDeductionTotal,
            otherDeductionTotal = otherDeductionTotal,
            taxableIncome = taxableIncome,
            totalTaxPaid = actualTaxPaid ?: monthlyResults.sumOf { it.tax },
            annualTax = SalaryTaxCalculator.calculateAnnualTax(year, taxableIncome)
        )
    }
}
