package com.example.honbap.ui.placeDetail

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.TextButton
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.honbap.R
import com.example.honbap.data.model.FeatureTag
import com.example.honbap.data.model.PlaceStats
import com.example.honbap.data.model.Review
import com.example.honbap.ui.theme.BgColor
import com.example.honbap.ui.theme.HonbapGray
import com.example.honbap.ui.theme.HonbapTextStyles
import com.example.honbap.ui.theme.Mint
import com.example.honbap.ui.theme.MintSoft
import com.example.honbap.ui.theme.TextPrimiry
import com.example.honbap.ui.theme.TextSecondary
import com.example.honbap.ui.theme.TextTernary
import com.example.honbap.ui.theme.Tint
import com.example.honbap.util.timeAgo
import java.util.Locale
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.honbap.ui.theme.BgSurface
import com.example.honbap.ui.theme.BorderDots
import com.example.honbap.ui.theme.HonbapShapes

@Composable
fun PlaceDetailScreen(
    name: String,
    subtitle: String,
    uiState: DetailUiState,
    isSaved: Boolean = false,
    onBack: () -> Unit = {},
    onRetry: () -> Unit = {},
    onBookmarkClick: () -> Unit = {},
    onWriteReviewClick: () -> Unit = {},
    onKakaoMapClick: () -> Unit = {},
    onSeeAllReviewsClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .background(MintSoft)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_food_kimbap),
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 28.dp)
                        .size(width = 200.dp, height = 150.dp)
                )
                CircleIconButton(
                    iconRes = R.drawable.ic_chevron_left,
                    description = "뒤로 가기",
                    onClick = onBack,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .statusBarsPadding()
                        .padding(start = 20.dp, top = 20.dp)
                )
                CircleIconButton(
                    iconRes = if (isSaved) R.drawable.ic_bookmark_filled else R.drawable.ic_bookmark,
                    description = if (isSaved) "저장 해제" else "저장",
                    onClick = onBookmarkClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(end = 20.dp, top = 20.dp)
                )
            }
            Column(
                modifier = Modifier.padding(horizontal = 24.dp)
            ) {
                Spacer(modifier = Modifier.height(18.dp))
                Text(text = name, style = HonbapTextStyles.headingL)
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_pin),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = subtitle,
                        style = HonbapTextStyles.caption,
                        color = TextSecondary
                    )
                }
                    when (uiState) {
                        is DetailUiState.Loading -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 80.dp),
                                contentAlignment = Alignment.Center
                            ) { CircularProgressIndicator(color = Mint) }
                        }

                        is DetailUiState.Error -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 40.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = uiState.message,
                                    color = TextSecondary,
                                    style = HonbapTextStyles.bodyM
                                )
                                TextButton(onClick = onRetry) {
                                    Text(
                                        text = "다시 시도",
                                        style = HonbapTextStyles.bodyMBold,
                                        color = TextPrimiry
                                    )
                                }
                            }
                        }

                        is DetailUiState.Loaded -> {
                            if (uiState.stats.reviewCount == 0){
                                Spacer(modifier = Modifier.height(22.dp))
                                RatingEmptyCard()
                                Spacer(modifier = Modifier.height(30.dp))
                                FeatureTagSection(litTags = emptySet())
                                Spacer(modifier = Modifier.height(26.dp))
                                EmptyReviewSection()
                            } else {
                                Spacer(modifier = Modifier.height(22.dp))
                                RatingCard(average = uiState.stats.average(), reviewCount = uiState.stats.reviewCount)
                                Spacer(modifier = Modifier.height(30.dp))
                                FeatureTagSection(litTags = uiState.stats.topTags().toSet())
                                Spacer(modifier = Modifier.height(30.dp))
                                ReviewSection(
                                    reviews = uiState.reviews,
                                    // 전부 불러왔으면 '전체보기'를 숨김
                                    hasMore = uiState.stats.reviewCount > uiState.reviews.size,
                                    onSeeAllClick = onSeeAllReviewsClick
                                )
                                Spacer(modifier = Modifier.height(24.dp))
                            }
                        }
                    }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onWriteReviewClick,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 60.dp),
                contentPadding = PaddingValues(horizontal = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Mint,
                    contentColor = TextPrimiry
                )
            ) {
                val hasReviews = uiState is DetailUiState.Loaded && uiState.stats.reviewCount > 0
                Text(text = if (hasReviews) "리뷰 쓰기" else "첫 리뷰 쓰기",
                    style = HonbapTextStyles.button,
                    // 큰 글꼴에서 단어 중간에 줄바꿈되지 않도록 한 줄에 맞게 글자 크기를 줄임
                    maxLines = 1,
                    autoSize = ButtonTextAutoSize
                )
            }
            Button(
                onClick = onKakaoMapClick,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 60.dp),
                contentPadding = PaddingValues(horizontal = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BgSurface,
                    contentColor = TextPrimiry
                )
            ) {
                Text(
                    text = "카카오맵에서 보기",
                    style = HonbapTextStyles.button,
                    // 큰 글꼴에서 단어 중간에 줄바꿈되지 않도록 한 줄에 맞게 글자 크기를 줄임
                    maxLines = 1,
                    autoSize = ButtonTextAutoSize
                )
            }
        }
    }
}

private val ButtonTextAutoSize = TextAutoSize.StepBased(
    minFontSize = 10.sp,
    maxFontSize = HonbapTextStyles.button.fontSize
)

@Composable
internal fun CircleIconButton(
    iconRes: Int,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(44.dp)
            .background(BgSurface, CircleShape),
        colors = IconButtonDefaults.iconButtonColors(Color.Transparent)
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = description,
            tint = Color.Unspecified,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun RatingEmptyCard() {
    val shape = HonbapShapes.xl

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(78.dp)
            .background(BgSurface, shape)
            .border(1.dp, HonbapGray, shape)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_star),
            contentDescription = null,
            tint = BorderDots,
            modifier = Modifier.size(32.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column {
            Text(text = "아직 평점이 없어요", style = HonbapTextStyles.bodyMBold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = "첫 번째 평점을 남겨주세요", style = HonbapTextStyles.caption)
        }
    }
}

@Composable
internal fun FeatureChip(
    tag: FeatureTag,
    lit: Boolean,
    modifier: Modifier = Modifier
) {
    val shape = HonbapShapes.full
    val contentColor = if (lit) TextPrimiry else TextTernary

    Row(
        modifier = modifier
            .height(34.dp)
            .background(if (lit) Mint else Tint, shape)
            .border(1.dp, if (lit) Mint else HonbapGray, shape)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = tag.iconRes),
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = tag.label, style = HonbapTextStyles.caption, color = contentColor)
    }
}

@Composable
private fun FeatureTagSection(litTags: Set<FeatureTag>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = "혼밥 환경", style = HonbapTextStyles.bodyMBold)
        Text(
            text = if(litTags.isEmpty())"아직 선택된 태그가 없어요" else "리뷰어들이 선택한 태그",
            style = HonbapTextStyles.caption,
            color = TextSecondary
        )
    }
    Spacer(modifier = Modifier.height(16.dp))
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FeatureTag.entries.forEach { tag ->
            FeatureChip(tag = tag, lit = tag in litTags)
        }
    }
}

@Composable
private fun EmptyReviewSection() {
    Text(text = "혼밥러들의 리뷰", style = HonbapTextStyles.bodyMBold)
    Spacer(modifier = Modifier.height(3.dp))

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.size(width = 120.dp, height = 150.dp)) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 12.dp)
                    .size(120.dp)
                    .background(MintSoft, CircleShape)
            )
            Image(
                painter = painterResource(id = R.drawable.img_mascot_wave),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(width = 103.dp, height = 150.dp)
            )
        }
        Text(text = "아직 리뷰가 없어요", style = HonbapTextStyles.title)
        Spacer(modifier = Modifier.height(13.dp))
        Text(
            text = "첫 번째 혼밥 리뷰를 남겨주세요",
            style = HonbapTextStyles.bodyM,
            color = TextSecondary
        )
    }
}

@Composable
private fun RatingCard(average: Double, reviewCount: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(90.dp)
            .background(Mint, HonbapShapes.xl)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = String.format(Locale.US, "%.1f", average), style = HonbapTextStyles.display)
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            StarRow(value = average)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "리뷰 ${reviewCount}개 기준", style = HonbapTextStyles.caption)
        }
    }
}

/** 별 다섯 개. 평균 4.5면 네 개 반만 칠함 (반올림하면 4.5가 별 다섯 개로 보였음) */
@Composable
internal fun StarRow(
    value: Double,
    size: Dp = 18.dp,
    color: Color = TextPrimiry) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier.semantics(mergeDescendants = true) {
            contentDescription = "별점 ${String.format(Locale.US, "%.1f", value)}점"
        }
    ) {
        repeat(5) { index ->
            val fill = (value - index).toFloat().coerceIn(0f, 1f)
            Box(modifier = Modifier.size(size)) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_star),
                    contentDescription = null,
                    tint = color.copy(alpha = 0.25f),
                    modifier = Modifier.size(size)
                )
                if (fill > 0f) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_star),
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier
                            .size(size)
                            .drawWithContent {
                                clipRect(right = this.size.width * fill) { this@drawWithContent.drawContent() }
                            }
                    )
                }
            }
        }
    }
}

@Composable
private fun ReviewCard(review: Review) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgSurface, HonbapShapes.xl)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(40.dp).background(Mint, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = review.authorName.take(1), style = HonbapTextStyles.bodyMBold)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = review.authorName, style = HonbapTextStyles.bodyMBold)
                val ago = review.createdAt?.toDate()?.time?.let { timeAgo(it) } ?: "방금 전"
                Text(
                    text = "혼밥 방문 · $ago",
                    style = HonbapTextStyles.caption,
                    color = TextSecondary
                )
            }
            StarRow(value = review.rating.toDouble(), size = 14.dp, color = Mint)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = review.text, style = HonbapTextStyles.bodyM)
    }
}

@Composable
private fun ReviewSection(reviews: List<Review>, hasMore: Boolean, onSeeAllClick: () -> Unit = {}) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = "혼밥러들의 리뷰", style = HonbapTextStyles.bodyMBold)
        if (hasMore) {
            Text(
                text = "전체보기",
                style = HonbapTextStyles.captionBold,
                modifier = Modifier.clickable(onClick = onSeeAllClick)
            )
        }
    }
    Spacer(modifier = Modifier.height(16.dp))
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        reviews.forEach { ReviewCard(it) }
    }
}

@Preview(showBackground = true)
@Composable
fun PlaceDetailScreenPreview() {
    PlaceDetailScreen(
        name = "돈카츠 하루",
        subtitle = "서울 동작구 상도로 61길, 일식, 640m",
        uiState = DetailUiState.Loaded(
            PlaceStats(
                reviewCount = 126,
                ratingSum = 605,
                tagCounts = mapOf("kiosk" to 40, "bar_seat" to 31, "no_talk" to 22, "fast" to 3)
            ),
            emptyList()
        )
    )
}