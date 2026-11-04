package com.example.honbap.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.honbap.ui.getStarted.GetStarted
import com.example.honbap.ui.logInPage.LogInPage
import com.example.honbap.ui.onBoarding.OnBoarding

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = Routes.ONBOARDING
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Routes.ONBOARDING) {
            OnBoarding(
                onFinishOnboarding = {
                    navController.navigate(Routes.GET_STARTED) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.GET_STARTED) {
            GetStarted(
                onCreateAccount = { navController.navigate(Routes.REGISTER) },
                onLogin = { navController.navigate(Routes.LOGIN) }
            )
        }

        composable(Routes.LOGIN) {
            LogInPage(startWithRegister = false)
        }

        composable(Routes.REGISTER) {
            LogInPage(startWithRegister = true)
        }
    }
}
