package com.happyappstudio.vntax.core.salary

import com.happyappstudio.vntax.data.local.entity.SalaryMonthlyEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class SalaryTaxTest {

    private val million = 1_000_000L

    private fun month(
        year: Int,
        gross: Long,
        dependents: Int = 0,
        month: Int = 1,
        region: WageRegion = WageRegion.I
    ) = SalaryTaxCalculator.calculate(
        year = year, month = month, grossIncome = gross, nonTaxableAllowance = 0,
        insuranceMode = "GROSS", customInsuranceBase = null,
        dependents = dependents, region = region
    )

    private fun entity(
        month: Int,
        gross: Long,
        dependents: Int = 0,
        base: Long? = null
    ) = SalaryMonthlyEntity(
        year = 2026, month = month, grossIncome = gross,
        insuranceMode = if (base == null) "GROSS" else "CUSTOM",
        insuranceBase = base, dependents = dependents,
        // Số cũ sai có chủ đích: quyết toán phải tính lại.
        insuranceAmount = 999, taxableIncome = 999, taxAmount = 999, updatedAt = 0
    )

    @Test
    fun `bang gross sang net 2027 tren website`() {
        val table = mapOf(
            10L to listOf(8_950_000L, 8_950_000, 8_950_000),
            18L to listOf(16_079_500L, 16_110_000, 16_110_000),
            20L to listOf(17_780_000L, 17_900_000, 17_900_000),
            30L to listOf(26_215_000L, 26_592_500, 26_850_000),
            50L to listOf(42_325_000L, 42_945_000, 43_565_000),
            60L to listOf(50_274_400L, 51_514_400, 52_423_700),
            100L to listOf(80_085_100L, 81_945_100, 83_805_100)
        )
        table.forEach { (gross, nets) ->
            nets.forEachIndexed { dependents, net ->
                assertEquals(
                    "$gross triệu, $dependents người phụ thuộc",
                    net, month(2027, gross * million, dependents).netIncome
                )
            }
        }
    }

    @Test
    fun `tran bao hiem theo thoi diem va vung`() {
        assertEquals(46_800_000, SalaryTaxRules.socialInsuranceCap(2026, 6))
        assertEquals(50_600_000, SalaryTaxRules.socialInsuranceCap(2026, 7))
        assertEquals(50_600_000, SalaryTaxRules.socialInsuranceCap(2027, 1))
        assertEquals(106_200_000, SalaryTaxRules.unemploymentInsuranceCap(2026, WageRegion.I))
        assertEquals(114_000_000, SalaryTaxRules.unemploymentInsuranceCap(2027, WageRegion.I))
        assertEquals(80_800_000, SalaryTaxRules.unemploymentInsuranceCap(2027, WageRegion.IV))
        // 50,6tr × 9,5% + 80,8tr × 1%
        assertEquals(5_615_000, month(2027, 200 * million, region = WageRegion.IV).insurance)
    }

    @Test
    fun `bieu thue 2025 va 2026`() {
        assertEquals(1_950_000, SalaryTaxCalculator.calculateMonthlyTax(2025, 18 * million))
        assertEquals(18_150_000, SalaryTaxCalculator.calculateMonthlyTax(2025, 80 * million))
        assertEquals(500_000, SalaryTaxCalculator.calculateMonthlyTax(2026, 10 * million))
        assertEquals(20_500_000, SalaryTaxCalculator.calculateMonthlyTax(2026, 100 * million))
        assertEquals(38_000_000, SalaryTaxCalculator.calculateMonthlyTax(2026, 150 * million))
    }

    @Test
    fun `thue nam dung bieu nam, khop chi tiet tung bac`() {
        assertEquals(4_590_000, SalaryTaxCalculator.calculateAnnualTax(2026, 91_800_000))
        assertEquals(29_900_000, SalaryTaxCalculator.calculateAnnualTax(2026, 359 * million))
        for (year in listOf(2025, 2026)) {
            val income = 1_500 * million
            val rows = SalaryTaxCalculator.annualBreakdown(year, income)
            assertEquals(income, rows.sumOf { it.taxablePortion })
            assertEquals(
                SalaryTaxCalculator.calculateAnnualTax(year, income),
                rows.sumOf { it.taxAmount }
            )
        }
    }

    @Test
    fun `quyet toan vi du 1 - luong 30 trieu, thuong 30 trieu, mot nguoi phu thuoc`() {
        val data = (1..12).map {
            if (it == 12) entity(it, 60 * million, 1, base = 30 * million)
            else entity(it, 30 * million, 1)
        }
        val result = AnnualTaxCalculator.calculateAnnual(2026, data)
        assertEquals(390 * million, result.totalGross)
        assertEquals(37_800_000, result.totalInsurance)
        assertEquals(91_800_000, result.taxableIncome)
        assertEquals(4_590_000, result.annualTax)
    }

    @Test
    fun `luong deu 12 thang thi khong phai nop them`() {
        val result = AnnualTaxCalculator.calculateAnnual(
            2026, (1..12).map { entity(it, 40 * million) }
        )
        assertEquals(result.totalTaxPaid, result.annualTax)
    }

    @Test
    fun `lam nua nam duoc hoan vi giam tru ban than du 12 thang`() {
        val result = AnnualTaxCalculator.calculateAnnual(
            2026, (1..6).map { entity(it, 30 * million) }
        )
        assertEquals(186 * million, result.personalDeductionTotal)
        assertEquals(0, result.annualTax)
        assertEquals(6 * 635_000L, result.totalTaxPaid)
    }

    @Test
    fun `giam tru y te, giao duc bi gioi han va chi tu 2026`() {
        val data = (1..12).map { entity(it, 50 * million) }
        val deductions = SettlementDeductions(
            medical = 30 * million, education = 30 * million, charity = 5 * million
        )
        assertEquals(
            52 * million,
            AnnualTaxCalculator.calculateAnnual(2026, data, deductions = deductions)
                .otherDeductionTotal
        )
        assertEquals(
            5 * million,
            AnnualTaxCalculator.calculateAnnual(2025, data, deductions = deductions)
                .otherDeductionTotal
        )
    }

    @Test
    fun `khong co du lieu`() {
        assertEquals(AnnualResult(), AnnualTaxCalculator.calculateAnnual(2026, emptyList()))
    }
}
