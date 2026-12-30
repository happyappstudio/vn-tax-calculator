package com.happyappstudio.vntax.core.business

data class BusinessTaxResult(

    val revenue: Long,
    val profit: Long,
    val vatTax: Long,
    /** Thuế TNCN trước khi được giảm. */
    val personalTaxBeforeReduction: Long,
    val personalTaxReduction: Long,
    /** Thuế TNCN còn phải nộp. */
    val personalTax: Long,
    val totalTax: Long,
    val caseType: BusinessCase,
    /** Phương pháp thực sự được áp dụng, có thể khác lựa chọn nếu luật không cho phép. */
    val method: BusinessTaxMethod,
    val vatRateBps: Int,
    val personalRateBps: Int,
    val personalTaxReductionPercent: Int
)
