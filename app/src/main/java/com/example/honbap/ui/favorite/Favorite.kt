package com.example.honbap.ui.favorite

import androidx.compose.ui.text.style.TextAlign

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.honbap.R
import com.example.honbap.data.model.Place
import com.example.honbap.navigation.Routes
import com.example.honbap.ui.components.PlaceCard
import com.example.honbap.ui.components.HonbapLottie
import com.example.honbap.ui.components.MoreButton
import com.example.honbap.ui.components.NavBar
import com.example.honbap.ui.components.PLACE_PAGE_SIZE
import com.example.honbap.ui.components.NetworkErrorView
import com.example.honbap.ui.theme.HonbapTextStyles
import com.example.honbap.ui.theme.Mint
import com.example.honbap.ui.theme.MintSoft
import com.example.honbap.ui.theme.TextSecondary
import com.example.honbap.util.rememberIsOnline
import com.example.honbap.ui.theme.TextPrimiry
import com.example.honbap.ui.theme.HonbapShapes

@Composable
fun FavoriteScreen(
    onSearchClick: () -> Unit = {},
    onFavoriteClick: () -> Unit = {},
    onMyPageClick: () -> Unit = {},
    onPlaceClick: (Place) -> Unit = {},
    places: List<Place> = samplePlaces
) {
    // 다시 시도 버튼을 누르면 값이 바뀌어 연결 상태를 다시 확인함
    var retryKey by remember { mutableIntStateOf(0) }
    var visibleCount by rememberSaveable { mutableIntStateOf(PLACE_PAGE_SIZE) }
    val online = rememberIsOnline(retryKey)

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
            if (online) {
                Text(
                    text = "또 가고 싶은 곳 ${places.size}곳",
                    style = HonbapTextStyles.bodyM,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }


            if (!online) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    NetworkErrorView(
                        onRetry = { retryKey++ },
                        onBackToSearch = onSearchClick
                    )
                }
            } else if (places.isEmpty()) {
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
                        style = HonbapTextStyles.bodyM,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(48.dp))

                    Button(
                        onClick = onSearchClick,
                        colors = ButtonDefaults.buttonColors(containerColor = Mint),
                        shape = HonbapShapes.full,
                        modifier = Modifier.height(60.dp).width(320.dp)
                    ) {
                        Text(
                            text = "음식점 찾아보기",
                            style = HonbapTextStyles.button,
                            color = TextPrimiry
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
                        items(places.take(visibleCount), key = { it.id }) {
                            PlaceCard(
                                place = it,
                                // 저장 화면은 아직 별점을 불러오지 않아서 '평점 없음'이라고 단정하지 않음
                                statsKnown = false,
                                onClick = { onPlaceClick(it) }
                            )
                        }
                        if (places.size > visibleCount) {
                            item {
                                MoreButton(onClick = { visibleCount += PLACE_PAGE_SIZE })
                            }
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

// 저장 기능이 생기기 전까지 쓰는 임시 데이터
private val samplePlaces = listOf(
    Place("sample-1", "멘야 소라", "음식점 > 일식 > 라멘", "", "", "서울 동작구 상도로 369", 37.4963, 126.9572, "", "350"),
    Place("sample-2", "숭실 김밥", "음식점 > 분식 > 김밥", "", "", "서울 동작구 상도로 361", 37.4968, 126.9560, "", "420"),
    Place("sample-3", "상도 비빔밥", "음식점 > 한식", "", "", "서울 동작구 상도로 355", 37.4972, 126.9551, "", "610"),
    Place("sample-4", "카페 혼밥", "음식점 > 카페", "", "", "서울 동작구 사당로 50", 37.4957, 126.9585, "", "780")
)

@Preview
@Composable
fun FavoriteScreenPreview() {
    FavoriteScreen()
}