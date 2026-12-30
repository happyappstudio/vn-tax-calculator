package com.happyappstudio.vntax.core.business

enum class BusinessTaxMethod(
    val label: String,
    val shortLabel: String
) {

    REVENUE("Theo Doanh Thu", "Doanh thu"),
    PROFIT("Theo Lợi Nhuận", "Lợi nhuận")

}