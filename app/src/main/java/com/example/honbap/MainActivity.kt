package com.example.honbap

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.honbap.navigation.AppNavHost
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
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppNavHost(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}
