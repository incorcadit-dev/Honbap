package com.example.honbap.ui.myProfile

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.honbap.navigation.Routes
import com.example.honbap.ui.components.NavBar
import com.example.honbap.ui.theme.HonbapTextStyles

@Composable
fun MyProfileScreen(
    onSearchClick: () -> Unit = {},
    onFavoriteClick: () -> Unit = {},
    onMyPageClick: () -> Unit = {}
) {
    Scaffold(
        bottomBar = {
            NavBar(
                currentRoute = Routes.MY_PROFILE,
                onSearchClick = onSearchClick,
                onFavoriteClick = onFavoriteClick,
                onMyPageClick = onMyPageClick
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "마이 프로필",
                style = HonbapTextStyles.headingXl
            )
        }
    }
}
