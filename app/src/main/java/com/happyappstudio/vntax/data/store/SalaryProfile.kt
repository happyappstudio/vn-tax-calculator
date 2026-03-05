package com.happyappstudio.vntax.data.store

data class SalaryProfile(
    val lastGrossIncome: Long,
    val lastNonTaxableAllowance: Long,
    val insuranceMode: String,
    val insuranceBase: Long?,
    val dependents: Int
)