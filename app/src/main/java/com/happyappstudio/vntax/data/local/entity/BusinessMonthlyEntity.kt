package com.happyappstudio.vntax.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.happyappstudio.vntax.core.business.BusinessTaxMethod
import com.happyappstudio.vntax.core.business.BusinessType

@Entity(
    tableName = "business_monthly",
    primaryKeys = ["year", "month"]
)
data class BusinessMonthlyEntity(
    val id: Long = 0,

    val year: Int,

    val month: Int,

    val revenue: Long,

    val expense: Long?,

    val taxMethod: BusinessTaxMethod,

    val businessType: BusinessType
)