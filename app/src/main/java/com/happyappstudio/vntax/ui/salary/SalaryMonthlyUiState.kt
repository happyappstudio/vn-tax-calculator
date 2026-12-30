package com.happyappstudio.vntax.ui.salary

import com.happyappstudio.vntax.core.salary.SalaryTaxResult
import com.happyappstudio.vntax.core.salary.WageRegion
import java.time.LocalDate

data class SalaryMonthlyUiState(
    val selectedYear: String = LocalDate.now().year.toString(),
    val selectedMonth: String = LocalDate.now().monthValue.toString(),

    val grossIncome: String = "",
    val nonTaxableAllowance: String = "",

    val insuranceMode: String = "GROSS",
    val customInsuranceBase: String = "",
    val dependents: Int = 0,
    val region: WageRegion = WageRegion.I,

    val taxResult: SalaryTaxResult? = null,

    val grossError: String? = null,
    val insuranceError: String? = null,

    val isInitialized: Boolean = false
)