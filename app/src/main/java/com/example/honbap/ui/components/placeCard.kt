package com.example.honbap.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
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
import com.example.honbap.data.model.shortCategory
import com.example.honbap.ui.theme.BgSurface
import com.example.honbap.ui.theme.HonbapTextStyles
import com.example.honbap.ui.theme.MintStrong
import com.example.honbap.ui.theme.Sceleton
import com.example.honbap.ui.theme.SceletonSubtle
import com.example.honbap.ui.theme.TextPrimiry
import com.example.honbap.ui.theme.TextSecondary

/** 검색, 저장한 장소 화면에서 공통으로 쓰는 음식점 카드 */
@Composable
fun PlaceCard(
    place: Place,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    PlaceCard(
        modifier = modifier,
        name = place.name,
        subtitle = "${place.shortCategory()} · ${place.distance}m",
        onClick = onClick
    )
}

@Composable
fun PlaceCard(
    modifier: Modifier = Modifier,
    name: String = "멘야 소라",
    subtitle: String = "라멘 · 350m",
    onClick: () -> Unit = {}
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp)
            .clickable(onClick = onClick),
        shape = HonbapShapes.xl,
        colors = CardDefaults.cardColors(containerColor = BgSurface),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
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
                    contentDescription = "카테고리",
                    modifier = Modifier.size(44.dp)
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp)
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
                    text = "키오스크 · 바 좌석",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.height(32.dp).width(65.dp)
                    .background(color = MintStrong, shape = HonbapShapes.xl)
            ){

                Icon(
                    painter = painterResource(R.drawable.ic_star),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                    )

                Box(){
                    Text(
                        text = "4.8",
                        style = HonbapTextStyles.bodyMBold,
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
    PlaceCard(modifier = Modifier.padding(16.dp))
}