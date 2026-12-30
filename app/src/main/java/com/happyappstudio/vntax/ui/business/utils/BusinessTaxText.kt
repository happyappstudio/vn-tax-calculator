package com.happyappstudio.vntax.ui.business.utils

import com.happyappstudio.vntax.core.business.BusinessTaxMethod
import com.happyappstudio.vntax.core.business.BusinessTaxRules
import com.happyappstudio.vntax.core.business.BusinessType
import com.happyappstudio.vntax.ui.components.Choice
import java.math.BigDecimal

/** 50 -> "0,5%", 1700 -> "17%". */
fun formatRate(bps: Int): String =
    BigDecimal(bps).movePointLeft(2).stripTrailingZeros()
        .toPlainString().replace('.', ',') + "%"

val BusinessType.example: String
    get() = when (this) {
        BusinessType.TRADE -> "Tạp hóa, quần áo, bán hàng online..."
        BusinessType.SERVICE -> "Sửa chữa, làm đẹp, lưu trú, tư vấn..."
        BusinessType.MANUFACTURING -> "Xưởng sản xuất, gia công, ăn uống..."
        BusinessType.TRANSPORT -> "Chở hàng, chở khách"
        BusinessType.CONSTRUCTION -> "Chỉ nhận nhân công, không gồm vật liệu"
        BusinessType.CONSTRUCTION_WITH_MATERIALS -> "Nhận cả nhân công và vật liệu"
        BusinessType.REAL_ESTATE_RENTAL -> "Nhà, phòng trọ, căn hộ, mặt bằng. Không gồm homestay theo ngày"
        BusinessType.ASSET_RENTAL -> "Cho thuê xe, máy móc, thiết bị..."
        BusinessType.DIGITAL_CONTENT -> "YouTube, TikTok, game, nhạc số, quảng cáo số..."
        BusinessType.OTHER -> "Không thuộc các nhóm trên"
    }

fun methodChoices(methods: List<BusinessTaxMethod>): List<Choice<BusinessTaxMethod>> =
    methods.map {
        when (it) {
            BusinessTaxMethod.REVENUE -> Choice(
                it, "Theo doanh thu",
                "Đơn giản, không cần chứng minh chi phí. Hợp với đa số hộ bán hàng."
            )

            BusinessTaxMethod.PROFIT -> Choice(
                it, "Theo lợi nhuận",
                "Trừ chi phí có hóa đơn, chứng từ. Phải giữ cách này ổn định 2 năm."
            )
        }
    }

fun methodLabel(year: Int, annualRevenue: Long): String =
    if (annualRevenue <= BusinessTaxRules.revenueMethodLimit(year)) "Bạn được chọn một trong hai cách"
    else "Chọn cách bạn đã áp dụng từ đầu năm"

/** Giải thích khi luật giới hạn cách tính, null nếu được chọn tự do. */
fun methodNote(year: Int, annualRevenue: Long, businessType: BusinessType): String? = when {

    annualRevenue <= BusinessTaxRules.EXEMPT_REVENUE -> null

    businessType == BusinessType.REAL_ESTATE_RENTAL ->
        "Cho thuê bất động sản chỉ được tính thuế theo doanh thu."

    annualRevenue <= BusinessTaxRules.revenueMethodLimit(year) -> null

    year == 2026 ->
        "Doanh thu năm 2026 trên 3 tỷ đồng phải tính theo lợi nhuận. " +
                "Chỉ được tính theo doanh thu nếu bạn đã chọn cách này từ đầu năm."

    else ->
        "Doanh thu trên 10 tỷ đồng/năm bắt buộc tính theo lợi nhuận."
}
