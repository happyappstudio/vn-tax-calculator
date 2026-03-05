package com.happyappstudio.vntax.core.business

object BusinessTaxMethodResolver {

    fun allowedMethods(revenue: Long): List<BusinessTaxMethod> {

        return when {

            revenue <= 500_000_000 ->
                listOf(
                    BusinessTaxMethod.REVENUE
                )

            revenue <= 3_000_000_000 ->
                listOf(
                    BusinessTaxMethod.REVENUE,
                    BusinessTaxMethod.PROFIT
                )

            else ->
                listOf(BusinessTaxMethod.PROFIT)
        }
    }

}