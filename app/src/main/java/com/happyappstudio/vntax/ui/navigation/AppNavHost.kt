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
import com.happyappstudio.vntax.ui.business.BusinessMonthlyScreen
import com.happyappstudio.vntax.ui.business.BusinessQuarterScreen
import com.happyappstudio.vntax.ui.business.BusinessYearScreen
import com.happyappstudio.vntax.ui.components.DisclaimerScreen
import com.happyappstudio.vntax.ui.home.HomeScreen
import com.happyappstudio.vntax.ui.salary.SalaryMonthlyScreen
import com.happyappstudio.vntax.ui.settlement.SettlementScreen

object Routes {

    const val HOME = "home"
    const val SALARY = "salary"
    const val BUSINESS_MONTH = "business_month"
    const val BUSINESS_QUARTER = "business_quarter"
    const val BUSINESS_YEAR = "business_year"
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

                onNavigateBusinessMonthly = {
                    navController.navigate(Routes.BUSINESS_MONTH)
                },

                onNavigateBusinessQuarter = {
                    navController.navigate(Routes.BUSINESS_QUARTER)
                },

                onNavigateBusinessYear = {
                    navController.navigate(Routes.BUSINESS_YEAR)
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
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.BUSINESS_MONTH) {
            BusinessMonthlyScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.BUSINESS_QUARTER) {
            BusinessQuarterScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.BUSINESS_YEAR) {
            BusinessYearScreen(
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