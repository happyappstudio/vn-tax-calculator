package com.happyappstudio.vntax.core.business

data class BusinessTaxResult(

    val revenue: Long,
    val profit: Long,
    val vatTax: Long,
    val personalTax: Long,
    val totalTax: Long,
    val caseType: BusinessCase,
    val vatRate: Double,
    val personalRate: Double
)