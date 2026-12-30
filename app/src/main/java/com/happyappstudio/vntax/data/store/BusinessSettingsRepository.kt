package com.happyappstudio.vntax.data.store

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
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

    /** Hộ có doanh thu năm trước trên 1 tỷ đồng nên khai thuế từ đầu năm; null nếu chưa chọn. */
    suspend fun loadFilesFromStart(year: Int): Boolean? =
        context.businessDataStore.data.first()[filesFromStartKey(year)]

    suspend fun saveFilesFromStart(year: Int, filesFromStart: Boolean) {

        context.businessDataStore.edit {
            it[filesFromStartKey(year)] = filesFromStart
        }
    }

    private fun filesFromStartKey(year: Int) =
        booleanPreferencesKey("files_from_start_$year")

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