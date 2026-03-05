package com.happyappstudio.vntax.data.store

import androidx.datastore.preferences.core.stringPreferencesKey

object BusinessSettingsKeys {

    val TAX_METHOD =
        stringPreferencesKey("tax_method")

    val BUSINESS_TYPE =
        stringPreferencesKey("business_type")

    val MODE =
        stringPreferencesKey("mode")
}