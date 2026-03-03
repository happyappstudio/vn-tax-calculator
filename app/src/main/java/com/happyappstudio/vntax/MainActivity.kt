package com.happyappstudio.vntax

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.happyappstudio.vntax.ui.navigation.AppNavHost
import com.happyappstudio.vntax.ui.theme.VNTaxTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            VNTaxTheme {
                AppNavHost()
            }
        }
    }
}