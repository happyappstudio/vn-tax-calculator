package com.happyappstudio.vntax.data.store

import android.content.Context
import androidx.datastore.preferences.core.edit
import com.happyappstudio.vntax.core.salary.WageRegion
import kotlinx.coroutines.flow.first

class SalaryProfileRepository(
    private val context: Context
) {

    suspend fun loadRegion(): WageRegion =
        WageRegion.fromName(
            context.salaryProfileDataStore.data.first()[SalaryProfileKeys.REGION]
        )

    suspend fun saveRegion(region: WageRegion) {

        context.salaryProfileDataStore.edit {
            it[SalaryProfileKeys.REGION] = region.name
        }
    }

    suspend fun load(): SalaryProfile? {

        val prefs =
            context.salaryProfileDataStore.data.first()

        val gross =
            prefs[SalaryProfileKeys.LAST_GROSS]

        val allowance =
            prefs[SalaryProfileKeys.LAST_ALLOWANCE]

        val mode =
            prefs[SalaryProfileKeys.INSURANCE_MODE]

        val dependents =
            prefs[SalaryProfileKeys.DEPENDENTS]

        if (gross == null || mode == null || dependents == null)
            return null

        val base =
            prefs[SalaryProfileKeys.INSURANCE_BASE]

        return SalaryProfile(
            lastGrossIncome = gross,
            lastNonTaxableAllowance = allowance ?: 0,
            insuranceMode = mode,
            insuranceBase = base,
            dependents = dependents
        )
    }

    suspend fun save(
        gross: Long,
        allowances: Long? = null,
        mode: String,
        base: Long?,
        dependents: Int
    ) {

        context.salaryProfileDataStore.edit {

            it[SalaryProfileKeys.LAST_GROSS] = gross
            it[SalaryProfileKeys.LAST_ALLOWANCE] = allowances ?: 0
            it[SalaryProfileKeys.INSURANCE_MODE] = mode
            it[SalaryProfileKeys.DEPENDENTS] = dependents

            if (base != null)
                it[SalaryProfileKeys.INSURANCE_BASE] = base
            else
                it.remove(SalaryProfileKeys.INSURANCE_BASE)
        }
    }
}