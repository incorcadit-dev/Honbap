package com.example.honbap

import android.os.Bundle
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 배경이 항상 밝으므로 다크 모드에서도 상태바/내비게이션 아이콘을 어둡게 유지
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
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
