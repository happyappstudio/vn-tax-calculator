package com.happyappstudio.vntax.core.business

enum class BusinessType(
    val label: String,
    val vatRate: Double,
    val personalRate: Double
) {

    TRADE(
        "Bán hàng",
        0.01,
        0.005
    ),

    SERVICE(
        "Dịch vụ",
        0.05,
        0.02
    ),

    MANUFACTURING(
        "Sản xuất",
        0.03,
        0.015
    ),

    TRANSPORT(
        "Vận tải",
        0.03,
        0.015
    ),

    CONSTRUCTION(
        "Xây dựng",
        0.05,
        0.02
    )
}