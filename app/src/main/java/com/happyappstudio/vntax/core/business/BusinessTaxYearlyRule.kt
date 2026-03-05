package com.happyappstudio.vntax.core.business

object BusinessTaxYearlyRule {

    fun calculate(
        annualRevenue: Long,
        annualExpense: Long?,
        businessType: BusinessType,
        method: BusinessTaxMethod
    ): BusinessTaxResult {

        var vatRate = businessType.vatRate

        var personalRate = businessType.personalRate

        val profit = annualRevenue - (annualExpense ?: 0)

        val caseType =
            when {

                annualRevenue <= 500_000_000 ->
                    BusinessCase.UNDER_500M

                annualRevenue <= 3_000_000_000 ->
                    BusinessCase.FROM_500M_TO_3B

                annualRevenue <= 50_000_000_000 ->
                    BusinessCase.FROM_3B_TO_50B

                else ->
                    BusinessCase.ABOVE_50B
            }

        var vat = 0L
        var personal = 0L

        when (caseType) {

            BusinessCase.UNDER_500M -> {
                vat = 0
                personal = 0
                vatRate = 0.0
                personalRate = 0.0
            }

            BusinessCase.FROM_500M_TO_3B -> {

                vat = (annualRevenue * vatRate).toLong()


                    when (method) {

                        BusinessTaxMethod.REVENUE -> {
                            personal = ((annualRevenue - 500_000_000).coerceAtLeast(0) * personalRate).toLong()
                        }
                        BusinessTaxMethod.PROFIT -> {
                            personalRate = 0.15
                            personal = (profit.coerceAtLeast(0) * personalRate).toLong()
                        }
                    }
            }

            BusinessCase.FROM_3B_TO_50B -> {

                vat = (annualRevenue * vatRate).toLong()
                personalRate = 0.17
                personal =
                    (profit.coerceAtLeast(0) * personalRate).toLong()
            }

            BusinessCase.ABOVE_50B -> {

                vat = (annualRevenue * vatRate).toLong()
                personalRate = 0.20
                personal =
                    (profit.coerceAtLeast(0) * personalRate).toLong()
            }
        }

        return BusinessTaxResult(
            revenue = annualRevenue,
            profit = profit,
            vatTax = vat,
            personalTax = personal,
            totalTax = vat + personal,
            caseType = caseType,
            vatRate = vatRate,
            personalRate = personalRate
        )
    }
}