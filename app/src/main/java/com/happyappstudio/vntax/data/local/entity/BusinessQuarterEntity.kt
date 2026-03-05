package com.happyappstudio.vntax.data.local.entity

import androidx.room.Entity
import com.happyappstudio.vntax.core.business.BusinessTaxMethod
import com.happyappstudio.vntax.core.business.BusinessType

@Entity(
    tableName = "business_quarter",
    primaryKeys = ["year", "quarter"]
)
data class BusinessQuarterEntity(

    val year: Int,
    val quarter: Int,

    val revenue: Long,
    val expense: Long?,

    val businessType: BusinessType,
    val method: BusinessTaxMethod,

    val vatTax: Long,
    val personalTax: Long
)