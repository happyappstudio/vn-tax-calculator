package com.happyappstudio.vntax.ui.navigation

import android.app.Activity
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.compose.*
import com.happyappstudio.vntax.MainActivity
import com.happyappstudio.vntax.core.monetization.BillingManager
import com.happyappstudio.vntax.core.monetization.UpgradeScreen
import com.happyappstudio.vntax.ui.business.BusinessLedgerScreen
import com.happyappstudio.vntax.ui.business.BusinessQuickScreen
import com.happyappstudio.vntax.ui.components.DisclaimerScreen
import com.happyappstudio.vntax.ui.home.HomeScreen
import com.happyappstudio.vntax.ui.salary.SalaryMonthlyScreen
import com.happyappstudio.vntax.ui.settlement.SettlementScreen

object Routes {

    const val HOME = "home"
    const val SALARY = "salary"
    const val BUSINESS_QUICK = "business_quick"
    const val BUSINESS_LEDGER = "business_ledger"
    const val SETTLEMENT = "settlement"
    const val PREMIUM = "premium"
    const val DISCLAIMER = "disclaimer"
}

@Composable
fun AppNavHost() {

    val navController = rememberNavController()
    val activity = navController.context as MainActivity

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,

        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = tween(180)
            )
        },

        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { -it / 4 },
                animationSpec = tween(180)
            )
        },

        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { -it / 4 },
                animationSpec = tween(180)
            )
        },

        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = tween(180)
            )
        }
    ) {
        composable(Routes.HOME) {

            HomeScreen(
                onNavigatePremium = {
                    navController.navigate(Routes.PREMIUM)
                },

                onNavigateSalary = {
                    navController.navigate(Routes.SALARY)
                },

                onNavigateBusinessQuick = {
                    navController.navigate(Routes.BUSINESS_QUICK)
                },

                onNavigateBusinessLedger = {
                    navController.navigate(Routes.BUSINESS_LEDGER)
                },

                onNavigateSettlement = {
                    navController.navigate(Routes.SETTLEMENT)
                },

                onNavigateDisclaimer = {
                    navController.navigate(Routes.DISCLAIMER)
                }
            )
        }

        composable(Routes.SALARY) {
            SalaryMonthlyScreen(
                onBack = { navController.popBackStack() },
                onOpenSettlement = { navController.navigate(Routes.SETTLEMENT) }
            )
        }

        composable(Routes.BUSINESS_QUICK) {
            BusinessQuickScreen(
                onBack = { navController.popBackStack() },
                onOpenLedger = { navController.navigate(Routes.BUSINESS_LEDGER) }
            )
        }

        composable(Routes.BUSINESS_LEDGER) {
            BusinessLedgerScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SETTLEMENT) {
            SettlementScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.PREMIUM) {

            val activity = navController.context as MainActivity

            UpgradeScreen(
                onBack = { navController.popBackStack() },
                onBuyClick = {

                    activity.billingManager
                        .launchPurchaseFlow(activity)

                }
            )

        }
        composable(Routes.DISCLAIMER) {
            DisclaimerScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}