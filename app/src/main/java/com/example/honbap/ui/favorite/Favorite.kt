package com.example.honbap.ui.favorite

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.honbap.navigation.Routes
import com.example.honbap.ui.components.FavoriteCard
import com.example.honbap.ui.components.NavBar
import com.example.honbap.ui.theme.HonbapTextStyles

@Composable
fun FavoriteScreen(
    onSearchClick: () -> Unit = {},
    onFavoriteClick: () -> Unit = {},
    onMyPageClick: () -> Unit = {}
) {
    Scaffold(
        bottomBar = {
            NavBar(
                currentRoute = Routes.FAVORITE,
                onSearchClick = onSearchClick,
                onFavoriteClick = onFavoriteClick,
                onMyPageClick = onMyPageClick
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier.padding(top = 24.dp, start = 24.dp, end = 24.dp).fillMaxSize()
        ) {
            Text(
                text = "저장한 장소",
                style = HonbapTextStyles.headingM
            )
            Text(
                text = "또 가고 싶은 곳 4곳",
                style = HonbapTextStyles.bodyM,
                color = Color.Gray,
                modifier = Modifier.padding(top = 12.dp)
            )
            // Cards Container
            Column(
                modifier = Modifier.padding(top = 29.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FavoriteCard()
                FavoriteCard()
                FavoriteCard()
                FavoriteCard()
                FavoriteCard()
                FavoriteCard()



            }
        }
    }
}

@Preview
@Composable
fun FavoriteScreenPreview() {
    FavoriteScreen()
}