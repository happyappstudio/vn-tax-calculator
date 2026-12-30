package com.happyappstudio.vntax.data.local.entity

import androidx.room.Entity

@Entity(
    tableName = "salary_monthly",
    primaryKeys = ["year", "month"]
)
data class SalaryMonthlyEntity(
    val year: Int,
    val month: Int,

    val grossIncome: Long,
    val nonTaxableAllowance: Long = 0L,
    val insuranceMode: String,
    val insuranceBase: Long?,
    val dependents: Int,

    val insuranceAmount: Long,
    val taxableIncome: Long,
    val taxAmount: Long,

    val updatedAt: Long
)