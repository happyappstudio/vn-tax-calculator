package com.happyappstudio.vntax.ui.business.utils

import com.happyappstudio.vntax.core.business.BusinessCase
import com.happyappstudio.vntax.core.business.BusinessTaxMethod
import com.happyappstudio.vntax.core.business.BusinessTaxResult
import com.happyappstudio.vntax.core.business.BusinessTaxRules
import com.happyappstudio.vntax.core.business.BusinessType
import com.happyappstudio.vntax.core.utils.MoneyFormatter
import java.math.BigDecimal

/** 50 -> "0,5%", 1700 -> "17%". */
fun formatRate(bps: Int): String =
    BigDecimal(bps).movePointLeft(2).stripTrailingZeros()
        .toPlainString().replace('.', ',') + "%"

fun BusinessTaxResult.vatExplanation(): String =
    if (caseType == BusinessCase.EXEMPT)
        "Doanh thu năm từ 1 tỷ đồng trở xuống không chịu thuế GTGT"
    else
        "Thuế GTGT = Toàn bộ doanh thu × ${formatRate(vatRateBps)}"

/** [periodsPerYear]: 12 với tháng, 4 với quý, 1 với năm. */
fun BusinessTaxResult.personalTaxExplanation(periodsPerYear: Int): String {

    if (caseType == BusinessCase.EXEMPT)
        return "Doanh thu năm từ 1 tỷ đồng trở xuống không phải nộp thuế TNCN"

    val rate = formatRate(personalRateBps)

    val formula = when {
        method == BusinessTaxMethod.PROFIT ->
            "(Doanh thu - Chi phí được trừ) × $rate"

        periodsPerYear == 1 ->
            "(Doanh thu năm - 1 tỷ) × $rate"

        else ->
            "(Doanh thu năm ước tính - 1 tỷ) × $rate ÷ $periodsPerYear. " +
                    "Doanh thu năm ước tính = Doanh thu kỳ này × $periodsPerYear"
    }

    val reduction =
        if (personalTaxReductionPercent > 0)
            ". Đã giảm $personalTaxReductionPercent% " +
                    "(${MoneyFormatter.format(personalTaxReduction)}) " +
                    "theo Nghị quyết 43/2026/QH16"
        else ""

    return "Thuế TNCN = $formula$reduction"
}

/** Lưu ý về mốc doanh thu và phương pháp, null nếu không có gì cần lưu ý. */
fun businessTaxNote(
    year: Int,
    annualRevenue: Long,
    businessType: BusinessType,
    method: BusinessTaxMethod
): String? = when {

    annualRevenue <= 0 -> null

    annualRevenue <= BusinessTaxRules.EXEMPT_REVENUE ->
        "Doanh thu năm ≤ 1 tỷ: không phải nộp thuế, nhưng vẫn phải thông báo doanh thu với cơ quan thuế"

    businessType == BusinessType.REAL_ESTATE_RENTAL ->
        "Cho thuê bất động sản chỉ tính thuế theo doanh thu"

    annualRevenue <= BusinessTaxRules.revenueMethodLimit(year) -> null

    year == 2026 && method == BusinessTaxMethod.REVENUE ->
        "Doanh thu năm > 3 tỷ: chỉ được tính theo doanh thu nếu bạn đã chọn cách này từ đầu năm 2026"

    year == 2026 ->
        "Doanh thu năm > 3 tỷ: tính theo lợi nhuận, trừ khi bạn đã chọn tính theo doanh thu từ đầu năm 2026"

    else ->
        "Doanh thu năm > 10 tỷ: bắt buộc tính theo lợi nhuận"
}
