package com.happyappstudio.vntax.core.analytics

import android.content.Context
import android.os.Bundle
import com.google.firebase.Firebase
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.analytics

object AnalyticsManager {

    private lateinit var firebaseAnalytics: FirebaseAnalytics

    fun init(context: Context) {
        firebaseAnalytics = Firebase.analytics
    }

    fun logEvent(
        name: String,
        params: Bundle? = null
    ) {
        firebaseAnalytics.logEvent(name, params)
    }

}