package com.happyappstudio.vntax.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.*
import com.happyappstudio.vntax.ui.home.HomeScreen
import com.happyappstudio.vntax.ui.salary.SalaryMonthlyScreen

object Routes {
    const val HOME = "home"
    const val SALARY = "salary"
}

@Composable
fun AppNavHost() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {

        composable(Routes.HOME) {
            HomeScreen(
                onNavigateSalary = {
                    navController.navigate(Routes.SALARY)
                }
            )
        }

        composable(Routes.SALARY) {
            SalaryMonthlyScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}