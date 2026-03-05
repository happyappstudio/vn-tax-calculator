package com.happyappstudio.vntax.data.store

import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

object SalaryProfileKeys {

    val LAST_GROSS =
        longPreferencesKey("last_gross")

    val LAST_ALLOWANCE =
        longPreferencesKey("last_allowance")

    val INSURANCE_MODE =
        stringPreferencesKey("insurance_mode")

    val INSURANCE_BASE =
        longPreferencesKey("insurance_base")

    val DEPENDENTS =
        intPreferencesKey("dependents")
}