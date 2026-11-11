package com.example.honbap.ui.favorite

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.honbap.R
import com.example.honbap.navigation.Routes
import com.example.honbap.ui.components.FavoriteCard
import com.example.honbap.ui.components.HonbapLottie
import com.example.honbap.ui.components.NavBar
import com.example.honbap.ui.theme.HonbapTextStyles
import com.example.honbap.ui.theme.Mint
import com.example.honbap.ui.theme.MintSoft
import com.example.honbap.ui.theme.TextSecondary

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
            modifier = Modifier.padding(top = 24.dp, start = 24.dp, end = 24.dp).padding(paddingValues).fillMaxSize()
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


            if (false) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 29.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .background(MintSoft, shape = CircleShape)
                    ) {
                        HonbapLottie(
                            res = R.raw.screen_14
                        )
                    }

                    Spacer(modifier = Modifier.height(15.dp))

                    Text(
                        text = "아직 저장한 곳이 없어요",
                        style = HonbapTextStyles.headingS
                    )

                    Text(
                        text = "가보고 싶은 가게를 저장하면\n" +
                                "여기에서 모아볼 수 있어요.",
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(48.dp))

                    Button(
                        onClick = onSearchClick,
                        colors = ButtonDefaults.buttonColors(containerColor = Mint),
                        shape = CircleShape,
                        modifier = Modifier.height(60.dp).width(320.dp)
                    ) {
                        Text(
                            text = "음식점 찾아보기",
                            style = HonbapTextStyles.button,
                            color = Color.Black
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(top = 29.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        items(30) {
                            FavoriteCard()
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        MaterialTheme.colorScheme.background
                                    )
                                )
                            )
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun FavoriteScreenPreview() {
    FavoriteScreen()
}