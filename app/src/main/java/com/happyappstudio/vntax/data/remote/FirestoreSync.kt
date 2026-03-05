package com.happyappstudio.vntax.data.remote

import android.content.Context
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import com.happyappstudio.vntax.core.device.DeviceManager
import com.happyappstudio.vntax.data.local.entity.SalaryMonthlyEntity
import com.happyappstudio.vntax.data.local.entity.BusinessMonthlyEntity
import com.happyappstudio.vntax.data.local.entity.BusinessQuarterEntity

object FirestoreSync {

    // =========================
    // SALARY
    // =========================

    suspend fun syncSalary(
        context: Context,
        entity: SalaryMonthlyEntity
    ) {

        try {

            val deviceId = DeviceManager.getDeviceId(context)

            val data = mapOf(
                "year" to entity.year,
                "month" to entity.month,
                "grossIncome" to entity.grossIncome,
                "insuranceMode" to entity.insuranceMode,
                "insuranceBase" to entity.insuranceBase,
                "dependents" to entity.dependents,
                "insuranceAmount" to entity.insuranceAmount,
                "taxableIncome" to entity.taxableIncome,
                "taxAmount" to entity.taxAmount,
                "updatedAt" to entity.updatedAt
            )

            FirebaseFirestore.getInstance()
                .collection("users")
                .document(deviceId)
                .collection("salary")
                .document("${entity.year}-${entity.month}")
                .set(data, SetOptions.merge())
                .await()

        } catch (_: Exception) {}
    }

    // =========================
    // BUSINESS MONTHLY
    // =========================

    suspend fun syncBusinessMonthly(
        context: Context,
        entity: BusinessMonthlyEntity
    ) {

        try {

            val deviceId = DeviceManager.getDeviceId(context)

            val data = mapOf(

                "year" to entity.year,
                "month" to entity.month,

                "revenue" to entity.revenue,
                "expense" to entity.expense,

                "businessType" to entity.businessType,
                "method" to entity.taxMethod
            )

            FirebaseFirestore.getInstance()
                .collection("users")
                .document(deviceId)
                .collection("business_monthly")
                .document("${entity.year}-${entity.month}")
                .set(data, SetOptions.merge())
                .await()

        } catch (_: Exception) {}
    }

    // =========================
    // BUSINESS QUARTER
    // =========================

    suspend fun syncBusinessQuarter(
        context: Context,
        entity: BusinessQuarterEntity
    ) {

        try {

            val deviceId = DeviceManager.getDeviceId(context)

            val data = mapOf(

                "year" to entity.year,
                "quarter" to entity.quarter,

                "revenue" to entity.revenue,
                "expense" to entity.expense,

                "businessType" to entity.businessType,
                "method" to entity.method,

                "vatTax" to entity.vatTax,
                "personalTax" to entity.personalTax
            )

            FirebaseFirestore.getInstance()
                .collection("users")
                .document(deviceId)
                .collection("business_quarter")
                .document("${entity.year}-${entity.quarter}")
                .set(data, SetOptions.merge())
                .await()

        } catch (_: Exception) {}
    }
}