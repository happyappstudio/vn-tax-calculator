package com.happyappstudio.vntax.core.business

/**
 * Tỷ lệ GTGT và thuế suất TNCN theo doanh thu, tính bằng phần vạn (100 = 1%).
 * TNCN: khoản 3, 4 Điều 7 Luật Thuế TNCN (VBHN 192/VBHN-VPQH năm 2026).
 *
 * Tên hằng được lưu trong Room và DataStore: chỉ thêm mới, không đổi tên.
 */
enum class BusinessType(
    val label: String,
    val vatRateBps: Int,
    val personalRateBps: Int
) {

    TRADE("Bán hàng", 100, 50),

    SERVICE("Dịch vụ", 500, 200),

    MANUFACTURING("Sản xuất, dịch vụ gắn với hàng hóa", 300, 150),

    TRANSPORT("Vận tải", 300, 150),

    CONSTRUCTION("Xây dựng không bao thầu vật liệu", 500, 200),

    CONSTRUCTION_WITH_MATERIALS("Xây dựng có bao thầu vật liệu", 300, 150),

    REAL_ESTATE_RENTAL("Cho thuê nhà, bất động sản", 500, 500),

    ASSET_RENTAL("Cho thuê tài sản khác", 500, 500),

    DIGITAL_CONTENT("Nội dung số, quảng cáo số", 500, 500),

    OTHER("Hoạt động khác", 200, 100);

    companion object {
        fun fromName(name: String): BusinessType =
            entries.firstOrNull { it.name == name } ?: TRADE
    }
}
