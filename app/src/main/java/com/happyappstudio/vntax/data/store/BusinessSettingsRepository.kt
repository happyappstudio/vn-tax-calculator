package com.happyappstudio.vntax.data.store

import android.content.Context
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.first

class BusinessSettingsRepository(
    private val context: Context
) {

    suspend fun load(): Triple<String, String, String> {

        val prefs =
            context.businessDataStore.data.first()

        val mode =
            prefs[BusinessSettingsKeys.MODE] ?: "MONTH"

        val taxMethod =
            prefs[BusinessSettingsKeys.TAX_METHOD] ?: "REVENUE"

        val businessType =
            prefs[BusinessSettingsKeys.BUSINESS_TYPE] ?: "TRADE"

        return Triple(mode, taxMethod, businessType)
    }

    suspend fun loadVatReduced(): Boolean =
        context.businessDataStore.data.first()[BusinessSettingsKeys.VAT_REDUCED] ?: false

    suspend fun saveVatReduced(reduced: Boolean) {

        context.businessDataStore.edit {
            it[BusinessSettingsKeys.VAT_REDUCED] = reduced
        }
    }

    suspend fun saveMode(mode: String) {

        context.businessDataStore.edit {
            it[BusinessSettingsKeys.MODE] = mode
        }
    }

    suspend fun saveTaxMethod(method: String) {

        context.businessDataStore.edit {
            it[BusinessSettingsKeys.TAX_METHOD] = method
        }
    }

    suspend fun saveBusinessType(type: String) {

        context.businessDataStore.edit {
            it[BusinessSettingsKeys.BUSINESS_TYPE] = type
        }
    }
}