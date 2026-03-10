package com.happyappstudio.vntax

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.happyappstudio.vntax.core.monetization.AdsManager
import com.happyappstudio.vntax.core.monetization.BillingManager
import com.happyappstudio.vntax.ui.navigation.AppNavHost
import com.happyappstudio.vntax.ui.theme.VNTaxTheme

class MainActivity : ComponentActivity() {

    lateinit var billingManager: BillingManager

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        AdsManager.init(this)
        AdsManager.loadInterstitial(this)

        billingManager = BillingManager(this)
        billingManager.startConnection()

        setContent {
            VNTaxTheme {
                AppNavHost()
            }
        }
    }
}