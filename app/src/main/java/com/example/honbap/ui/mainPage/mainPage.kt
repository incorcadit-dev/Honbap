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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.honbap.data.model.FeatureTag
import com.example.honbap.data.model.Place
import com.example.honbap.util.rememberIsOnline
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
import com.example.honbap.ui.theme.HonbapShapes
import com.example.honbap.ui.theme.TextSecondary

@Composable
fun MainPage(
    onSearchClick: () -> Unit = {},
    onFavoriteClick: () -> Unit = {},
    onMyPageClick: () -> Unit = {},
    onPlaceClick: (Place) -> Unit = {},
    viewModel: MainPageViewModel = viewModel()
) {

    // 상세 화면에서 돌아오거나 화면을 돌려도 검색어/필터가 유지되도록 rememberSaveable 사용
    // 선택한 혼밥 태그 키, null이면 전체
    var selectedTagKey by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedTag = FeatureTag.entries.firstOrNull { it.key == selectedTagKey }
    var textState by rememberSaveable { mutableStateOf("") }
    // 목록은 ViewModel에 있어서 상세 화면에 다녀와도 다시 불러오지 않음
    val places = viewModel.places
    val placeStats = viewModel.placeStats
    val loading = viewModel.loading
    val error = viewModel.error
    val networkError = viewModel.networkError
    val statsLoading = viewModel.statsLoading
    val statsError = viewModel.statsError
    val online = rememberIsOnline()

    // 오류 화면에서 연결이 돌아오면 자동으로 다시 불러옴
    LaunchedEffect(online) {
        if (online && networkError) viewModel.retry(textState)
    }

    // 검색어가 바뀌면 불러옴 (같은 검색어면 ViewModel이 무시)
    LaunchedEffect(textState) {
        viewModel.search(textState)
    }

    // 화면에 들어올 때마다(리뷰를 쓰고 돌아온 경우 포함) 별점만 새로 고침
    LaunchedEffect(Unit) {
        viewModel.refreshStats()
    }

    // 태그 필터: 리뷰에서 해당 태그를 한 번이라도 받은 곳만 보여줌 (거리순 유지)
    val shown = if (selectedTag == null) places
        else places.filter { (placeStats[it.id]?.tagCounts?.get(selectedTag.key) ?: 0) > 0 }
    // 검색어나 필터가 바뀌면 다시 첫 15곳만 보여줌
    var visibleCount by rememberSaveable(textState, selectedTagKey) { mutableIntStateOf(PLACE_PAGE_SIZE) }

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

            // 혼밥 태그 칩 (가로 스크롤)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChipButton(
                    text = "전체",
                    selected = selectedTag == null,
                    onClick = { selectedTagKey = null }
                )
                FeatureTag.entries.forEach { tag ->
                    FilterChipButton(
                        text = tag.label,
                        selected = selectedTag == tag,
                        onClick = { selectedTagKey = tag.key }
                    )
                }
            }

            Spacer(modifier = Modifier.height(19.dp))
            // 태그 필터는 별점/태그가 있어야 거를 수 있어서, 결과가 없는데 아직 불러오는 중이면 스켈레톤 유지
            if (loading || (selectedTag != null && shown.isEmpty() && statsLoading)) {
                Column(
                    modifier = Modifier.padding(top = 41.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    repeat(6) { PlaceCardSkeleton() }
                }
            } else if (networkError) {
                NetworkErrorView(
                    onRetry = { viewModel.retry(textState) },
                    onBackToSearch = { textState = ""; viewModel.retry("") }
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
                        text = when {
                            error != null -> "불러오지 못했어요"
                            selectedTag != null && places.isNotEmpty() && statsError -> "태그 정보를 불러오지 못했어요"
                            selectedTag != null && places.isNotEmpty() -> "'${selectedTag.label}' 리뷰가 있는 곳이 없어요"
                            else -> "검색 결과가 없어요"
                        },
                        style = HonbapTextStyles.headingM
                    )

                    Spacer(modifier = Modifier.height(15.dp))

                    Text(
                        text = error ?: if (selectedTag != null && places.isNotEmpty() && statsError)
                            "잠시 후 다시 시도하거나\n'전체'에서 둘러보세요."
                        else if (selectedTag != null && places.isNotEmpty())
                            "다른 태그를 고르거나 직접 다녀와서\n첫 리뷰를 남겨주세요."
                        else "철자를 확인하거나 더 넓은 키워드로\n다시 검색해보세요.",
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

@Composable
private fun FilterChipButton(text: String, selected: Boolean, onClick: () -> Unit) {
    FilledTonalButton(
        onClick = onClick,
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = if (selected) Mint else BgSurface
        ),
        shape = HonbapShapes.full,
        border = if (!selected) BorderStroke(1.dp, HonbapGray) else null
    ) {
        Text(text = text, style = HonbapTextStyles.bodyM, maxLines = 1)
    }
}

@Preview
@Composable
fun MainPagePreview() {
    MainPage()
}
