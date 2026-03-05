package com.happyappstudio.vntax.data.store

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore

val Context.businessDataStore by preferencesDataStore(
    name = "business_settings"
)

val Context.salaryProfileDataStore by preferencesDataStore(
    name = "salary_profile"
)