package com.happyappstudio.vntax.core.business

/**
 * Các mốc và mức thuế của hộ, cá nhân kinh doanh từ kỳ tính thuế 2026.
 * Khi luật thay đổi, chỉ cần sửa tại đây.
 */
object BusinessTaxRules {

    /** Trước năm 2026 hộ kinh doanh nộp thuế khoán, app không tính. */
    const val FIRST_SUPPORTED_YEAR = 2026

    /** Nghị định 141/2026/NĐ-CP, áp dụng từ 01/01/2026. */
    const val EXEMPT_REVENUE = 1_000_000_000L

    private const val PROFIT_15_PERCENT_LIMIT = 3_000_000_000L
    private const val PROFIT_17_PERCENT_LIMIT = 50_000_000_000L

    /** Nghị quyết 43/2026/QH16 và Nghị định 398/2026/NĐ-CP. */
    private const val PERSONAL_TAX_REDUCTION_LIMIT = 10_000_000_000L
    private const val PERSONAL_TAX_REDUCTION_PERCENT = 30
    private val PERSONAL_TAX_REDUCTION_YEARS = 2026..2027

    /** Nghị quyết 204/2025/QH15 hết hiệu lực sau ngày 31/12/2026. */
    private const val LAST_VAT_REDUCTION_YEAR = 2026

    /** Cho xem năm trước để quyết toán, năm nay và năm sau để dự tính. */
    fun selectableYears(currentYear: Int): IntRange =
        maxOf(currentYear - 1, FIRST_SUPPORTED_YEAR)..currentYear + 1

    /** Doanh thu trên 50 tỷ đồng/năm khai theo tháng, còn lại khai theo quý. */
    fun filesMonthly(annualRevenue: Long): Boolean =
        annualRevenue > PROFIT_17_PERCENT_LIMIT

    /**
     * Mức doanh thu tối đa được chọn nộp thuế TNCN theo doanh thu.
     * Luật 33/2026/QH16 nâng từ 3 tỷ lên 10 tỷ đồng, áp dụng từ kỳ tính thuế 2027.
     */
    fun revenueMethodLimit(year: Int): Long =
        if (year <= 2026) 3_000_000_000L else 10_000_000_000L

    fun caseOf(annualRevenue: Long): BusinessCase = when {
        annualRevenue <= EXEMPT_REVENUE -> BusinessCase.EXEMPT
        annualRevenue <= PROFIT_15_PERCENT_LIMIT -> BusinessCase.UP_TO_3B
        annualRevenue <= PROFIT_17_PERCENT_LIMIT -> BusinessCase.FROM_3B_TO_50B
        else -> BusinessCase.ABOVE_50B
    }

    fun profitRateBps(annualRevenue: Long): Int = when (caseOf(annualRevenue)) {
        BusinessCase.EXEMPT -> 0
        BusinessCase.UP_TO_3B -> 1_500
        BusinessCase.FROM_3B_TO_50B -> 1_700
        BusinessCase.ABOVE_50B -> 2_000
    }

    fun allowedMethods(
        year: Int,
        annualRevenue: Long,
        businessType: BusinessType
    ): List<BusinessTaxMethod> = when {

        // Khoản 2, 4 Điều 7: cho thuê bất động sản chỉ tính theo doanh thu.
        businessType == BusinessType.REAL_ESTATE_RENTAL ->
            listOf(BusinessTaxMethod.REVENUE)

        annualRevenue <= EXEMPT_REVENUE ->
            listOf(BusinessTaxMethod.REVENUE)

        annualRevenue <= revenueMethodLimit(year) ->
            listOf(BusinessTaxMethod.REVENUE, BusinessTaxMethod.PROFIT)

        // Năm 2026: hộ đã tính theo doanh thu từ đầu năm mà cuối năm mới vượt 3 tỷ
        // được giữ cách tính đến hết năm (hướng dẫn của Cục Thuế).
        year == 2026 ->
            listOf(BusinessTaxMethod.PROFIT, BusinessTaxMethod.REVENUE)

        else ->
            listOf(BusinessTaxMethod.PROFIT)
    }

    fun personalTaxReductionPercent(year: Int, annualRevenue: Long): Int =
        if (year in PERSONAL_TAX_REDUCTION_YEARS &&
            annualRevenue <= PERSONAL_TAX_REDUCTION_LIMIT
        ) PERSONAL_TAX_REDUCTION_PERCENT else 0

    /** Kinh doanh bất động sản không thuộc diện giảm thuế GTGT. */
    fun canReduceVat(year: Int, businessType: BusinessType): Boolean =
        year <= LAST_VAT_REDUCTION_YEAR &&
                businessType != BusinessType.REAL_ESTATE_RENTAL

    /** Giảm 20% mức tỷ lệ GTGT cho hàng hóa, dịch vụ thuộc diện được giảm. */
    fun vatRateBps(
        year: Int,
        businessType: BusinessType,
        vatReduced: Boolean
    ): Int =
        if (vatReduced && canReduceVat(year, businessType))
            businessType.vatRateBps * 80 / 100
        else
            businessType.vatRateBps
}
