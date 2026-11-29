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
import com.example.honbap.ui.components.PlaceCardSkeleton
import com.example.honbap.ui.components.SwipeToRevealDelete
import androidx.compose.runtime.mutableStateOf
import com.example.honbap.data.model.PlaceStats
import androidx.compose.material3.TextButton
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
    onRemove: (Place) -> Unit = {},
    places: List<Place> = emptyList(),
    loading: Boolean = false,
    error: String? = null,
    onRetry: () -> Unit = {},
    placeStats: Map<String, PlaceStats> = emptyMap(),
    statsKnownIds: Set<String> = emptySet()
) {
    // 다시 시도 버튼을 누르면 값이 바뀌어 연결 상태를 다시 확인함
    var retryKey by remember { mutableIntStateOf(0) }
    var visibleCount by rememberSaveable { mutableIntStateOf(PLACE_PAGE_SIZE) }
    // 삭제 버튼이 열린 카드. 한 번에 하나만 열림
    var revealedId by rememberSaveable { mutableStateOf<String?>(null) }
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
            if (online && !loading && error == null) {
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
                        onRetry = { retryKey++; onRetry() },
                        onBackToSearch = onSearchClick
                    )
                }
            } else if (loading) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 29.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    repeat(4) { PlaceCardSkeleton() }
                }
            } else if (error != null && places.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 80.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = error, style = HonbapTextStyles.bodyM, color = TextSecondary, textAlign = TextAlign.Center)
                    TextButton(onClick = onRetry) {
                        Text(text = "다시 시도", style = HonbapTextStyles.bodyMBold, color = TextPrimiry)
                    }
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
                            val revealed = revealedId == it.id
                            SwipeToRevealDelete(
                                revealed = revealed,
                                onRevealedChange = { open -> revealedId = if (open) it.id else null },
                                onDelete = {
                                    revealedId = null
                                    onRemove(it)
                                }
                            ) {
                                PlaceCard(
                                    place = it,
                                    stats = placeStats[it.id],
                                    // 별점을 못 불러온 곳은 '평점 없음'이라고 단정하지 않음
                                    statsKnown = it.id in statsKnownIds,
                                    // 버튼이 열려 있으면 누를 때 상세로 가지 않고 닫기만 함
                                    onClick = { if (revealed) revealedId = null else onPlaceClick(it) }
                                )
                            }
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

private val previewPlaces = listOf(
    Place("sample-1", "멘야 소라", "음식점 > 일식 > 라멘", "", "", "서울 동작구 상도로 369", 37.4963, 126.9572, "", "350"),
    Place("sample-2", "숭실 김밥", "음식점 > 분식 > 김밥", "", "", "서울 동작구 상도로 361", 37.4968, 126.9560, "", "420")
)

@Preview
@Composable
fun FavoriteScreenPreview() {
    FavoriteScreen(places = previewPlaces)
}