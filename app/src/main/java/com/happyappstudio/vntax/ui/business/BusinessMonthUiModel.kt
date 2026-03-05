package com.happyappstudio.vntax.ui.business

data class BusinessMonthUiModel(

    val month: Int,

    val revenue: Long,

    val expense: Long?,

    val vatTax: Long,

    val personalTax: Long,

    val isFilled: Boolean

) {

    val profit: Long
        get() = revenue - (expense ?: 0)
}