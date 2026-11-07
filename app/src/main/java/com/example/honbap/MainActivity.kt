package com.example.honbap

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import com.example.honbap.data.onboardingDone
import com.example.honbap.navigation.AppNavHost
import com.example.honbap.navigation.Routes
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.first
import com.example.honbap.ui.theme.HonbapTheme
import android.util.Log
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.example.honbap.data.repository.PlaceRepository
import com.example.honbap.util.Resource
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        lifecycleScope.launch {
            val repo = PlaceRepository()

            // 1. 주변 음식점 전체
            when (val result = repo.getNearbyPlaces()) {
                is Resource.Success -> {
                    Log.d("TEST", "=== 주변 음식점 ${result.data.size}건 ===")
                    result.data.forEach { Log.d("TEST", it.toString()) }
                }
                is Resource.Error -> Log.e("TEST", "주변 검색 실패: ${result.message}")
            }

            // 2. 키워드 검색
            when (val result = repo.searchPlaces("한식")) {
                is Resource.Success -> {
                    Log.d("TEST", "=== 한식 검색 ${result.data.size}건 ===")
                    result.data.forEach { Log.d("TEST", it.toString()) }
                }
                is Resource.Error -> Log.e("TEST", "한식 검색 실패: ${result.message}")
            }
        }
        setContent {
            HonbapTheme {
                val context = LocalContext.current
                // null = DataStore 읽는 중. 이때 그리면 온보딩이 깜빡이므로 대기
                val done by produceState<Boolean?>(null) { value = context.onboardingDone().first() }
                done?.let {
                    val start = when {
                        FirebaseAuth.getInstance().currentUser != null -> Routes.MAIN
                        it -> Routes.GET_STARTED
                        else -> Routes.ONBOARDING
                    }
                    AppNavHost(modifier = Modifier.fillMaxSize(), startDestination = start)
                }
            }
        }
    }
}
