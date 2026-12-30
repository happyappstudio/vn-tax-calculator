package com.happyappstudio.vntax.core.salary

/** Vùng lương tối thiểu nơi người lao động làm việc. Tên hằng được lưu trong DataStore. */
enum class WageRegion(val label: String) {
    I("Vùng I"),
    II("Vùng II"),
    III("Vùng III"),
    IV("Vùng IV");

    companion object {
        fun fromName(name: String?): WageRegion =
            entries.firstOrNull { it.name == name } ?: I
    }
}

/** Một bậc thuế theo tháng. [upTo] là null với bậc cuối. */
data class TaxBracket(val upTo: Long?, val rate: Int)

/**
 * Các mức áp dụng cho thu nhập từ tiền lương, tiền công của cá nhân cư trú.
 * Khi luật thay đổi, chỉ cần sửa tại đây.
 */
object SalaryTaxRules {

    // Biểu 7 bậc, áp dụng đến hết kỳ tính thuế 2025.
    private val BRACKETS_2025 = listOf(
        TaxBracket(5_000_000, 5),
        TaxBracket(10_000_000, 10),
        TaxBracket(18_000_000, 15),
        TaxBracket(32_000_000, 20),
        TaxBracket(52_000_000, 25),
        TaxBracket(80_000_000, 30),
        TaxBracket(null, 35)
    )

    // Biểu 5 bậc, Luật Thuế TNCN 109/2025/QH15 (VBHN 192), từ kỳ tính thuế 2026.
    private val BRACKETS_2026 = listOf(
        TaxBracket(10_000_000, 5),
        TaxBracket(30_000_000, 10),
        TaxBracket(60_000_000, 20),
        TaxBracket(100_000_000, 30),
        TaxBracket(null, 35)
    )

    fun monthlyBrackets(year: Int): List<TaxBracket> =
        if (year <= 2025) BRACKETS_2025 else BRACKETS_2026

    fun annualBrackets(year: Int): List<TaxBracket> =
        monthlyBrackets(year).map { it.copy(upTo = it.upTo?.times(12)) }

    fun personalDeduction(year: Int): Long =
        if (year <= 2025) 11_000_000 else 15_500_000

    fun dependentDeduction(year: Int): Long =
        if (year <= 2025) 4_400_000 else 6_200_000

    /** Giảm trừ y tế, giáo dục có từ kỳ tính thuế 2026 (Nghị định 253/2026/NĐ-CP). */
    fun medicalDeductionCap(year: Int): Long =
        if (year <= 2025) 0 else 23_000_000

    fun educationDeductionCap(year: Int): Long =
        if (year <= 2025) 0 else 24_000_000

    /** Trần BHXH, BHYT: 20 lần lương cơ sở (2,34 triệu; 2,53 triệu từ 01/7/2026). */
    fun socialInsuranceCap(year: Int, month: Int): Long {
        val baseSalary =
            if (year < 2026 || (year == 2026 && month < 7)) 2_340_000L
            else 2_530_000L
        return baseSalary * 20
    }

    /** Trần BHTN: 20 lần lương tối thiểu tháng theo vùng. */
    fun unemploymentInsuranceCap(year: Int, region: WageRegion): Long =
        minimumWage(year, region) * 20

    private fun minimumWage(year: Int, region: WageRegion): Long {
        val wages = when {
            year <= 2025 -> longArrayOf(4_960_000, 4_410_000, 3_860_000, 3_450_000) // NĐ 74/2024
            year == 2026 -> longArrayOf(5_310_000, 4_730_000, 4_140_000, 3_700_000) // NĐ 293/2025
            else -> longArrayOf(5_700_000, 5_080_000, 4_450_000, 4_040_000)         // NĐ 399/2026
        }
        return wages[region.ordinal]
    }
}
