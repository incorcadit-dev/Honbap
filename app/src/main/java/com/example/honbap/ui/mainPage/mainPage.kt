package com.example.honbap.ui.mainPage

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.honbap.navigation.Routes
import com.example.honbap.ui.components.NavBar
import com.example.honbap.ui.theme.HonbapTextStyles

@Composable
fun MainPage(
    onSearchClick: () -> Unit = {},
    onFavoriteClick: () -> Unit = {},
    onMyPageClick: () -> Unit = {}
) {
    Scaffold(
        bottomBar = {
            NavBar(
                currentRoute = Routes.MAIN,
                onSearchClick = onSearchClick,
                onFavoriteClick = onFavoriteClick,
                onMyPageClick = onMyPageClick
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(color = Color.Red)
            ,
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "메인 / 검색 화면",
                style = HonbapTextStyles.headingXl
            )
        }
    }
}
