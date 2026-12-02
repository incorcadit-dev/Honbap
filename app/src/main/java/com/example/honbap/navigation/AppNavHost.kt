package com.example.honbap.navigation

import android.content.ActivityNotFoundException
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import com.example.honbap.data.setOnboardingDone
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.core.net.toUri
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.honbap.data.model.Place
import com.example.honbap.data.model.Review
import com.example.honbap.data.model.categoryAndDistance
import com.example.honbap.data.repository.ReviewRepository
import com.example.honbap.ui.favorite.FavoriteScreen
import com.example.honbap.ui.favorite.FavoriteViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.honbap.ui.getStarted.GetStarted
import com.example.honbap.ui.logInPage.LogInPage
import com.example.honbap.ui.mainPage.MainPage
import com.example.honbap.ui.myProfile.MyProfileScreen
import com.example.honbap.ui.onBoarding.OnBoarding
import com.example.honbap.ui.placeDetail.DetailUiState
import com.example.honbap.ui.placeDetail.PlaceDetailScreen
import com.example.honbap.ui.writeReview.WriteReviewScreen
import com.example.honbap.util.Resource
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
            // 로그인 후에는 그래프의 시작 화면(온보딩 등)이 백스택에 없어서
            // findStartDestination()으로는 아무것도 안 지워져 탭이 계속 쌓임. 탭의 루트인 MAIN 기준으로 정리
            popUpTo(Routes.MAIN) {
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
                    scope.launch { context.setOnboardingDone() }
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
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.REGISTER) {
            LogInPage(
                startWithRegister = true,
                onAuthSuccess = {
                    navController.navigate(Routes.MAIN) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.MAIN) {
            MainPage(
                onSearchClick = { navigateToTab(Routes.MAIN) },
                onFavoriteClick = { navigateToTab(Routes.FAVORITE) },
                onMyPageClick = { navigateToTab(Routes.MY_PROFILE) },
                onPlaceClick = { navController.navigate(Routes.detail(it)) }
            )
        }

        composable(Routes.DETAIL) { entry ->
            val place = entry.placeArg()

            if (place == null) {
                LaunchedEffect(Unit) { navController.popBackStack() }
            } else {
                var uiState by remember(place.id) { mutableStateOf<DetailUiState>(DetailUiState.Loading) }
                var retryKey by remember { mutableIntStateOf(0) }
                val favorites: FavoriteViewModel = viewModel()

                LaunchedEffect(Unit) { favorites.load() }
                favorites.message?.let { msg ->
                    LaunchedEffect(msg) {
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        favorites.messageShown()
                    }
                }

                LaunchedEffect(place.id, retryKey) {
                    uiState = DetailUiState.Loading
                    val repo = ReviewRepository()
                    val stats = repo.getPlaceStats(place.id)
                    val reviews = repo.getRecentReviews(place.id)
                    uiState = if (stats is Resource.Success && reviews is Resource.Success) {
                        DetailUiState.Loaded(stats.data, reviews.data)
                    } else {
                        DetailUiState.Error(
                            (stats as? Resource.Error)?.message
                                ?: (reviews as? Resource.Error)?.message
                                ?: "데이터를 불러오지 못했어요."
                        )
                    }
                }
                PlaceDetailScreen(
                    name = place.name,
                    subtitle = listOf(
                        place.roadAddress.ifBlank { place.address },
                        place.categoryAndDistance()
                    ).filter { it.isNotBlank() }.joinToString(" · "),
                    uiState = uiState,
                    isSaved = favorites.isSaved(place.id),
                    onBookmarkClick = { favorites.toggle(place) },
                    onBack = { navController.popBackStack() },
                    onRetry = { retryKey++ },
                    onWriteReviewClick = { navController.navigate(Routes.writeReview(place)) },
                    onSeeAllReviewsClick = {
                        val loaded = uiState as? DetailUiState.Loaded
                        if (loaded != null) scope.launch {
                            val all = ReviewRepository().getRecentReviews(place.id, limit = loaded.stats.reviewCount.toLong())
                            if (all is Resource.Success) uiState = loaded.copy(reviews = all.data)
                            else Toast.makeText(context, "리뷰를 불러오지 못했어요.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onKakaoMapClick = {
                        if (place.placeUrl.isBlank()) {
                            Toast.makeText(context, "카카오맵 링크가 없는 장소예요.", Toast.LENGTH_SHORT).show()
                        } else {
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, place.placeUrl.toUri()))
                            } catch (e: ActivityNotFoundException) {
                                Toast.makeText(context, "링크를 열 수 있는 앱이 없어요.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                )
            }
        }

        composable(Routes.WRITE_REVIEW) { entry ->
            val place = entry.placeArg()

            if (place == null) {
                LaunchedEffect(Unit) { navController.popBackStack() }
            } else {
                var isSaving by remember { mutableStateOf(false) }
                var myReview by remember { mutableStateOf<Review?>(null) }
                var ready by remember { mutableStateOf(false) }

                LaunchedEffect(place.id) {
                    myReview = (ReviewRepository().getMyReview(place.id) as? Resource.Success)?.data
                    ready = true
                }

                if (!ready) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    WriteReviewScreen(
                        placeName = place.name,
                        categoryAndDistance = place.categoryAndDistance(),
                        address = place.roadAddress.ifBlank { place.address },
                        initial = myReview,
                        isSaving = isSaving,
                        onBack = { navController.popBackStack() },
                        onSubmit = { rating, tags, text ->
                            if (!isSaving) {
                                isSaving = true
                                scope.launch {
                                    when (val result = ReviewRepository().saveReview(
                                        place.id,
                                        rating,
                                        tags,
                                        text
                                    )) {
                                        is Resource.Success -> navController.popBackStack()
                                        is Resource.Error -> {
                                            isSaving = false
                                            Toast.makeText(
                                                context,
                                                result.message,
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                }
                            }
                        }
                    )
                }
            }
        }
        composable(Routes.FAVORITE) {
            val favorites: FavoriteViewModel = viewModel()
            // 상세 화면에서 저장/해제하고 돌아올 때마다 새로 불러옴
            LaunchedEffect(Unit) { favorites.load() }
            favorites.message?.let { msg ->
                LaunchedEffect(msg) {
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    favorites.messageShown()
                }
            }
            FavoriteScreen(
                // 실패하면 목록에 다시 돌아오고 토스트가 뜸
                onRemove = { favorites.remove(it) },
                places = favorites.places,
                loading = favorites.loading,
                error = favorites.error,
                onRetry = { favorites.load() },
                placeStats = favorites.placeStats,
                statsKnownIds = favorites.statsKnownIds,
                onSearchClick = { navigateToTab(Routes.MAIN) },
                onFavoriteClick = { navigateToTab(Routes.FAVORITE) },
                onMyPageClick = { navigateToTab(Routes.MY_PROFILE) },
                onPlaceClick = { navController.navigate(Routes.detail(it)) }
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

private fun NavBackStackEntry.placeArg(): Place? =
    runCatching {
        Gson().fromJson(arguments?.getString("place").orEmpty(), Place::class.java)
    }.getOrNull()
