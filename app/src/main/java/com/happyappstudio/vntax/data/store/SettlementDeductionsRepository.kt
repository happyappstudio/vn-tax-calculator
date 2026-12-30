package com.happyappstudio.vntax.data.store

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import com.happyappstudio.vntax.core.salary.SettlementDeductions
import kotlinx.coroutines.flow.first

/** Lưu các khoản giảm trừ khi quyết toán, riêng cho từng năm. */
class SettlementDeductionsRepository(
    private val context: Context
) {

    private fun medicalKey(year: Int) = longPreferencesKey("medical_$year")
    private fun educationKey(year: Int) = longPreferencesKey("education_$year")
    private fun taxPaidKey(year: Int) = longPreferencesKey("tax_paid_$year")
    private fun charityKey(year: Int) = longPreferencesKey("charity_$year")

    suspend fun load(year: Int): SettlementDeductions {

        val prefs = context.salaryProfileDataStore.data.first()

        return SettlementDeductions(
            medical = prefs[medicalKey(year)] ?: 0,
            education = prefs[educationKey(year)] ?: 0,
            charity = prefs[charityKey(year)] ?: 0
        )
    }

    /** Số thuế đã khấu trừ theo chứng từ, null nếu dùng số app tự tính. */
    suspend fun loadTaxPaid(year: Int): Long? =
        context.salaryProfileDataStore.data.first()[taxPaidKey(year)]

    suspend fun saveTaxPaid(year: Int, taxPaid: Long?) {

        context.salaryProfileDataStore.edit {
            if (taxPaid != null) it[taxPaidKey(year)] = taxPaid
            else it.remove(taxPaidKey(year))
        }
    }

    suspend fun save(year: Int, deductions: SettlementDeductions) {

        context.salaryProfileDataStore.edit {
            it[medicalKey(year)] = deductions.medical
            it[educationKey(year)] = deductions.education
            it[charityKey(year)] = deductions.charity
        }
    }
}
