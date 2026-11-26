package com.example.honbap.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.honbap.ui.theme.Cream
import com.example.honbap.ui.theme.HonbapShapes
import com.example.honbap.R
import com.example.honbap.data.model.Place
import com.example.honbap.data.model.PlaceStats
import java.util.Locale
import com.example.honbap.data.model.categoryAndDistance
import com.example.honbap.ui.theme.BgSurface
import com.example.honbap.ui.theme.HonbapTextStyles
import com.example.honbap.ui.theme.MintStrong
import com.example.honbap.ui.theme.Sceleton
import com.example.honbap.ui.theme.SceletonSubtle
import com.example.honbap.ui.theme.TextPrimiry
import com.example.honbap.ui.theme.TextSecondary
import com.example.honbap.ui.theme.TextTernary
import com.example.honbap.ui.theme.Tint

/** 검색, 저장한 장소 화면에서 공통으로 쓰는 음식점 카드 */
@Composable
fun PlaceCard(
    place: Place,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    stats: PlaceStats? = null,
    statsKnown: Boolean = true
) {
    val reviewed = stats?.takeIf { it.reviewCount > 0 }
    PlaceCard(
        modifier = modifier,
        name = place.name,
        subtitle = place.categoryAndDistance(),
        rating = reviewed?.average(),
        tags = reviewed?.topTags()?.joinToString(" · ") { it.label }.orEmpty(),
        // 통계를 이미 받은 장소는 새로 고치는 중이거나 실패해도 기존 값을 보여줌
        statsKnown = statsKnown || stats != null,
        onClick = onClick
    )
}

/**
 * @param rating 평균 별점, 리뷰가 없으면 null이고 뱃지를 숨김
 * @param tags 리뷰어들이 많이 고른 태그, 비어 있으면 안내 문구를 보여줌
 * @param statsKnown false면 아직 별점을 못 받은 상태(로딩 중/실패)라 '평점 없음' 대신 '–'를 보여줌
 */
@Composable
fun PlaceCard(
    modifier: Modifier = Modifier,
    name: String = "멘야 소라",
    subtitle: String = "라멘 · 350m",
    rating: Double? = null,
    tags: String = "",
    statsKnown: Boolean = true,
    onClick: () -> Unit = {}
) {
    Card(
        onClick = onClick,
        // 큰 글꼴 설정에서도 세 줄이 잘리지 않도록 최소 높이만 지정
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 92.dp),
        shape = HonbapShapes.xl,
        colors = CardDefaults.cardColors(containerColor = BgSurface),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 92.dp)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .background(Cream, RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.drawable.img_food_ramen),
                    contentDescription = null,
                    modifier = Modifier.size(44.dp)
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp, end = 8.dp)
            ) {
                Text(
                    text = name,
                    style = HonbapTextStyles.bodyL,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimiry,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = when {
                        tags.isNotBlank() -> tags
                        rating != null -> "아직 선택된 태그가 없어요"
                        // 모르는 상태에서 '리뷰가 없어요'라고 하면 틀릴 수 있어서 비워 둠 (줄 높이는 유지)
                        !statsKnown -> " "
                        else -> "아직 리뷰가 없어요"
                    },
                    color = if (tags.isBlank()) TextTernary else TextPrimiry,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            // 리뷰가 없으면 같은 자리에 흐린 '평점 없음' 뱃지를 보여줘서 카드 모양을 맞춤
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .height(32.dp)
                    .widthIn(min = 65.dp)
                    .background(color = if (rating != null) MintStrong else Tint, shape = HonbapShapes.xl)
                    .padding(horizontal = if (rating != null) 8.dp else 12.dp)
            ) {
                if (rating != null) {
                    Icon(
                        painter = painterResource(R.drawable.ic_star),
                        contentDescription = "평점",
                        tint = TextPrimiry,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = String.format(Locale.US, "%.1f", rating),
                        style = HonbapTextStyles.bodyMBold,
                        color = TextPrimiry
                    )
                } else {
                    Text(
                        text = if (statsKnown) "평점 없음" else "–",
                        style = HonbapTextStyles.captionBold,
                        color = TextTernary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

const val PLACE_CARD_SKELETON_TAG = "PlaceCardSkeleton"

/** 음식점 목록을 불러오는 동안 보여주는 PlaceCard 모양의 스켈레톤 */
@Composable
fun PlaceCardSkeleton(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val pulse by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.5f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "skeletonAlpha"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp)
            .testTag(PLACE_CARD_SKELETON_TAG),
        shape = HonbapShapes.xl,
        colors = CardDefaults.cardColors(containerColor = BgSurface),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp)
                .alpha(pulse),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .background(Sceleton, RoundedCornerShape(18.dp))
            )
            Column(
                modifier = Modifier.padding(start = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 150.dp, height = 16.dp)
                        .background(Sceleton, HonbapShapes.full)
                )
                Box(
                    modifier = Modifier
                        .size(width = 110.dp, height = 12.dp)
                        .background(SceletonSubtle, HonbapShapes.full)
                )
                Box(
                    modifier = Modifier
                        .size(width = 190.dp, height = 12.dp)
                        .background(SceletonSubtle, HonbapShapes.full)
                )
            }
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .size(width = 48.dp, height = 28.dp)
                    .background(Sceleton, HonbapShapes.full)
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFAF9F6)
@Composable
private fun PlaceCardSkeletonPreview() {
    PlaceCardSkeleton(modifier = Modifier.padding(16.dp))
}

@Preview(showBackground = true, backgroundColor = 0xFFFF0000)
@Composable
private fun PlaceCardPreview() {
    PlaceCard(modifier = Modifier.padding(16.dp), rating = 4.8, tags = "키오스크 주문 · 바 좌석")
}