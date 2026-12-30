package com.happyappstudio.vntax.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.happyappstudio.vntax.MainActivity
import com.happyappstudio.vntax.core.monetization.AdsManager
import com.happyappstudio.vntax.core.monetization.BannerAd
import com.happyappstudio.vntax.core.monetization.UpgradeScreen
import com.happyappstudio.vntax.core.monetization.rememberBannerAdState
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppNavHost() {

    val navController = rememberNavController()
    val activity = navController.context as MainActivity
    val banner = rememberBannerAdState()

    DisposableEffect(navController) {
        var previous: String? = null
        val listener = NavController.OnDestinationChangedListener { _, destination, _ ->
            val route = destination.route
            if (route == Routes.HOME && previous != null && previous != Routes.HOME) {
                AdsManager.onReturnHome(activity)
            }
            previous = route
            AdsManager.preload(activity)
        }
        navController.addOnDestinationChangedListener(listener)
        onDispose { navController.removeOnDestinationChangedListener(listener) }
    }

    val route = navController.currentBackStackEntryAsState().value?.destination?.route
    val showBanner = banner.isLoaded && !WindowInsets.isImeVisible &&
            route != Routes.PREMIUM && route != Routes.DISCLAIMER

    Column(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .weight(1f)
                .then(
                    if (showBanner) Modifier.consumeWindowInsets(WindowInsets.navigationBars)
                    else Modifier
                )
        ) {
            AppRoutes(navController, activity)
        }
        if (showBanner) BannerAd(banner)
    }
}

@Composable
private fun AppRoutes(navController: NavHostController, activity: MainActivity) {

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