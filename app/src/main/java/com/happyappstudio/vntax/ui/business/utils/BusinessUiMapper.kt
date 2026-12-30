package com.happyappstudio.vntax.ui.business.utils

import com.happyappstudio.vntax.core.business.BusinessTaxEstimator
import com.happyappstudio.vntax.core.business.BusinessTaxMethod
import com.happyappstudio.vntax.core.business.BusinessType
import com.happyappstudio.vntax.data.local.entity.BusinessMonthlyEntity
import com.happyappstudio.vntax.data.local.entity.BusinessQuarterEntity
import com.happyappstudio.vntax.ui.business.BusinessMonthUiModel
import com.happyappstudio.vntax.ui.business.BusinessQuarterUiModel
import com.happyappstudio.vntax.ui.settlement.MonthUiModel

fun buildBusinessMonthUi(
    data: List<BusinessMonthlyEntity>,
    method: BusinessTaxMethod,
    vatReduced: Boolean
): List<BusinessMonthUiModel> {

    val map =
        data.associateBy { it.month }

    return (1..12).map { month ->

        val entity = map[month]

        if (entity == null) {

            BusinessMonthUiModel(
                month = month,
                revenue = 0,
                expense = null,
                vatTax = 0,
                personalTax = 0,
                isFilled = false
            )

        } else {

            val tax =
                BusinessTaxEstimator.fromMonth(

                    year = entity.year,
                    monthlyRevenue = entity.revenue,
                    monthlyExpense = entity.expense,

                    businessType = entity.businessType,
                    method = method,
                    vatReduced = vatReduced
                )

            BusinessMonthUiModel(
                month = month,
                revenue = entity.revenue,
                expense = entity.expense,
                vatTax = tax.vatTax,
                personalTax = tax.personalTax,
                isFilled = true
            )
        }
    }
}

fun buildBusinessQuarterUi(
    data: List<BusinessQuarterEntity>,
    method: BusinessTaxMethod,
    vatReduced: Boolean
): List<BusinessQuarterUiModel> {

    val map = data.associateBy { it.quarter }

    return (1..4).map { quarter ->

        val entity = map[quarter]

        if (entity == null) {

            BusinessQuarterUiModel(
                quarter = quarter,
                revenue = 0,
                expense = null,
                vatTax = 0,
                personalTax = 0,
                isFilled = false
            )

        } else {

            val tax =
                BusinessTaxEstimator.fromQuarter(

                    year = entity.year,
                    quarterRevenue = entity.revenue,
                    quarterExpense = entity.expense,

                    businessType = entity.businessType,
                    method = method,
                    vatReduced = vatReduced
                )

            BusinessQuarterUiModel(
                quarter = quarter,
                revenue = entity.revenue,
                expense = entity.expense,
                vatTax = tax.vatTax,
                personalTax = tax.personalTax,
                isFilled = true
            )
        }
    }
}