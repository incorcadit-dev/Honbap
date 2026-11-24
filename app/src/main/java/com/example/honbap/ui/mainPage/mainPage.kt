package com.example.honbap.ui.mainPage

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.example.honbap.data.model.Place
import com.example.honbap.data.model.PlaceStats
import com.example.honbap.data.repository.PlaceRepository
import com.example.honbap.data.repository.ReviewRepository
import com.example.honbap.util.Resource
import com.example.honbap.util.rememberIsOnline
import kotlinx.coroutines.delay
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.example.honbap.navigation.Routes
import com.example.honbap.ui.components.MoreButton
import com.example.honbap.ui.components.NavBar
import com.example.honbap.ui.components.PLACE_PAGE_SIZE
import com.example.honbap.ui.theme.BgSurface
import com.example.honbap.ui.components.PlaceCard
import com.example.honbap.ui.components.PlaceCardSkeleton
import com.example.honbap.ui.theme.HonbapGray
import com.example.honbap.ui.theme.Mint
import com.example.honbap.R
import com.example.honbap.ui.components.HonbapLottie
import com.example.honbap.ui.components.NetworkErrorView
import com.example.honbap.ui.theme.BgColor
import com.example.honbap.ui.theme.HonbapTextStyles
import java.io.IOException
import com.example.honbap.ui.theme.HonbapShapes
import com.example.honbap.ui.theme.TextSecondary

@Composable
fun MainPage(
    onSearchClick: () -> Unit = {},
    onFavoriteClick: () -> Unit = {},
    onMyPageClick: () -> Unit = {},
    onPlaceClick: (Place) -> Unit = {}
) {

    // 상세 화면에서 돌아오거나 화면을 돌려도 검색어/필터가 유지되도록 rememberSaveable 사용
    var activeBtn by rememberSaveable { mutableStateOf("거리순") }
    var textState by rememberSaveable { mutableStateOf("") }
    val repository = remember { PlaceRepository() }
    var places by remember { mutableStateOf<List<Place>>(emptyList()) }
    val reviewRepository = remember { ReviewRepository() }
    // 장소 ID -> 리뷰 통계, 리뷰가 없는 장소는 없음
    var placeStats by remember { mutableStateOf<Map<String, PlaceStats>>(emptyMap()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var networkError by remember { mutableStateOf(false) }
    // 다시 시도 버튼을 누르면 값이 바뀌어 검색을 다시 실행함
    var retryKey by remember { mutableIntStateOf(0) }
    val online = rememberIsOnline()

    // 오류 화면에서 연결이 돌아오면 자동으로 다시 불러옴
    LaunchedEffect(online) {
        if (online && networkError) retryKey++
    }

    // 입력이 멈춘 뒤 0.4초 후 호출, 빈 입력이면 주변 음식점 (이전 호출은 자동 취소됨)
    LaunchedEffect(textState, retryKey) {
        loading = true
        if (textState.isNotBlank()) delay(400)
        error = null
        networkError = false
        val all = mutableListOf<Place>()
        for (page in 1..3) {
            val result = if (textState.isBlank()) repository.getNearbyPlaces(page)
            else repository.searchPlaces(textState.trim(), page)
            when (result) {
                is Resource.Success -> {
                    all.addAll(result.data)
                    if (result.data.size < 15) break
                }
                is Resource.Error -> {
                    error = result.message
                    // 이미 받은 페이지가 있으면 목록을 보여주고, 하나도 없을 때만 오류 화면
                    networkError = result.throwable is IOException && all.isEmpty()
                    break
                }
            }
        }
        places = all
        loading = false
    }

    // 목록이 바뀌면 카드에 보여줄 별점/태그를 한 번에 불러옴 (실패하면 뱃지 없이 표시)
    LaunchedEffect(places) {
        if (places.isEmpty()) return@LaunchedEffect
        (reviewRepository.getStatsFor(places.map { it.id }) as? Resource.Success)?.let {
            placeStats = it.data
        }
    }
    // 1km 필터는 클라이언트에서 거리(m)로 거름
    val shown = if (activeBtn == "학교 기준 1km")
        places.filter { (it.distance.toIntOrNull() ?: Int.MAX_VALUE) <= 1000 } else places
    // 검색어나 필터가 바뀌면 다시 첫 15곳만 보여줌
    var visibleCount by rememberSaveable(textState, activeBtn) { mutableIntStateOf(PLACE_PAGE_SIZE) }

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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp, vertical = 16.dp),

        ) {
            Box(
                contentAlignment = Alignment.CenterStart,

            ){
                TextField(
                    value = textState,
                    onValueChange = { textState = it },
                    placeholder = { Text("음식점 검색") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .dropShadow(
                            shape = HonbapShapes.full,
                            shadow = Shadow(
                                color = Color.Black.copy(alpha = 0.08f),
                                radius = 12.dp,
                                offset = DpOffset(0.dp, 4.dp)
                            )
                        ),
                    shape = HonbapShapes.full,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = BgSurface,
                        unfocusedContainerColor = BgSurface,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    singleLine = true,
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_search),
                            contentDescription = "Search"
                        )
                    }
                )

            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = { activeBtn = "거리순" },
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = if (activeBtn == "거리순") Mint else BgSurface,
                    ),
                    shape = HonbapShapes.full,
                    border = if (activeBtn != "거리순") BorderStroke(1.dp, HonbapGray) else null
                ) {
                    Text(
                        text = "거리순",
                        style = HonbapTextStyles.bodyM
                    )
                }

                FilledTonalButton(
                    onClick = { activeBtn = "학교 기준 1km" },
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = if (activeBtn == "학교 기준 1km") Mint else BgSurface
                    ),
                    shape = HonbapShapes.full,
                    border = if (activeBtn != "학교 기준 1km") BorderStroke(1.dp, HonbapGray) else null
                ) {
                    Text(
                        text = "학교 기준 1km",
                        style = HonbapTextStyles.bodyM
                    )
                }
            }



            Spacer(modifier = Modifier.height(19.dp))
            if (loading) {
                Column(
                    modifier = Modifier.padding(top = 41.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    repeat(6) { PlaceCardSkeleton() }
                }
            } else if (networkError) {
                NetworkErrorView(
                    onRetry = { retryKey++ },
                    onBackToSearch = { textState = ""; retryKey++ }
                )
            } else if (shown.isNotEmpty()) {
                Row {
                    Text(
                        text = "음식점 ${shown.size}곳",

                    )
                }


                //Cards Container
                Column(
                    modifier = Modifier.padding(top = 19.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    shown.take(visibleCount).forEach {
                        PlaceCard(
                            place = it,
                            stats = placeStats[it.id],
                            onClick = { onPlaceClick(it) }
                        )
                    }
                    if (shown.size > visibleCount) {
                        MoreButton(onClick = { visibleCount += PLACE_PAGE_SIZE })
                    }
                }

            }else{
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    HonbapLottie(
                        res = R.raw.screen_14
                    )

                    Spacer(modifier = Modifier.height(29.dp))

                    Text(
                        text = if (error != null) "불러오지 못했어요" else "검색 결과가 없어요",
                        style = HonbapTextStyles.headingM
                    )

                    Spacer(modifier = Modifier.height(15.dp))

                    Text(
                        text = error ?: "철자를 확인하거나 더 넓은 키워드로\n다시 검색해보세요.",
                        style = HonbapTextStyles.bodyM,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )

                    Row(
                        modifier = Modifier.padding(top = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        FilledTonalButton(
                            onClick = {textState = "한식"},
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = BgColor
                            ),
                            border = BorderStroke(1.dp, HonbapGray)
                        ) {
                            Text(
                                text = "한식"
                            )
                        }
                        FilledTonalButton(
                            onClick = { textState = "카페"},
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = BgColor
                            ),
                            border = BorderStroke(1.dp, HonbapGray)
                        ) {
                            Text(
                                text = "카페"
                            )
                        }
                        FilledTonalButton(
                            onClick = {textState = "라멘"},
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = BgColor
                            ),
                            border = BorderStroke(1.dp, HonbapGray)
                        ) {
                            Text(
                                text = "라멘"
                            )
                        }
                    }
                }

            }

        }

    }
}

@Preview
@Composable
fun MainPagePreview() {
    MainPage()
}
