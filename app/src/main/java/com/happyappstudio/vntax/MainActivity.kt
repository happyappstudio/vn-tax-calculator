package com.happyappstudio.vntax

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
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

        // Thống nhất cách tính vùng thanh trạng thái, bàn phím trên mọi đời Android.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.argb(0xE6, 0xFF, 0xFF, 0xFF), Color.DKGRAY)
        )

        AdsManager.init(this)

        billingManager = BillingManager(this)
        billingManager.startConnection()

        setContent {
            VNTaxTheme {
                AppNavHost()
            }
        }
    }
}