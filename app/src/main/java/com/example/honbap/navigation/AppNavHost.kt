package com.example.honbap.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.example.honbap.data.setOnboardingDone
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.honbap.data.model.Place
import com.example.honbap.ui.favorite.FavoriteScreen
import com.example.honbap.ui.getStarted.GetStarted
import com.example.honbap.ui.logInPage.LogInPage
import com.example.honbap.ui.mainPage.MainPage
import com.example.honbap.ui.myProfile.MyProfileScreen
import com.example.honbap.ui.onBoarding.OnBoarding
import com.example.honbap.ui.placeDetail.PlaceDetailScreen
import com.google.gson.Gson

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = Routes.ONBOARDING
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Routes.ONBOARDING) {
            OnBoarding(
                onFinishOnboarding = {
                    scope.launch { context.setOnboardingDone() }
                    navController.navigate(Routes.GET_STARTED) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                },
                onSkip = {
                    navController.navigate(Routes.LOGIN) {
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
            LogInPage(
                startWithRegister = false,
                onAuthSuccess = {
                    navController.navigate(Routes.MAIN) {
                        popUpTo(Routes.GET_STARTED) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.REGISTER) {
            LogInPage(
                startWithRegister = true,
                onAuthSuccess = {
                    navController.navigate(Routes.MAIN) {
                        popUpTo(Routes.GET_STARTED) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.MAIN) {
            MainPage(
                onSearchClick = { navigateToTab(Routes.MAIN) },
                onFavoriteClick = { navigateToTab(Routes.FAVORITE) },
                onMyPageClick = { navigateToTab(Routes.MY_PROFILE) },
                onPlaceClick = { navController.navigate(Routes.detail(it))}
            )
        }

        composable(Routes.DETAIL) { entry ->
            val json = entry.arguments?.getString("place").orEmpty()
            val place = runCatching { Gson().fromJson(json, Place::class.java) }.getOrNull()

            if (place == null) {
                LaunchedEffect(Unit) { navController.popBackStack() }
            } else {
                PlaceDetailScreen(
                    name = place.name,
                    subtitle = "${place.roadAddress} · ${place.category.substringAfterLast(" > ")} · ${place.distance}m ",
                    onBack = { navController.popBackStack() }
                )
            }
        }

        composable(Routes.FAVORITE) {
            FavoriteScreen(
                onSearchClick = { navigateToTab(Routes.MAIN) },
                onFavoriteClick = { navigateToTab(Routes.FAVORITE) },
                onMyPageClick = { navigateToTab(Routes.MY_PROFILE) }
            )
        }

        composable(Routes.MY_PROFILE) {
            MyProfileScreen(
                onSearchClick = { navigateToTab(Routes.MAIN) },
                onFavoriteClick = { navigateToTab(Routes.FAVORITE) },
                onMyPageClick = { navigateToTab(Routes.MY_PROFILE) },
                onLogout = {
                    navController.navigate(Routes.GET_STARTED) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }
    }
}
