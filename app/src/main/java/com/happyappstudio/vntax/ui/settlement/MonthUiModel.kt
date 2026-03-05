package com.happyappstudio.vntax.ui.settlement

data class MonthUiModel(
    val month: Int,
    val isFilled: Boolean,
    val gross: Long = 0,
    val nonTaxableAllowance: Long = 0,
    val insuranceBase: Long? = null,
    val dependents: Int = 0
)