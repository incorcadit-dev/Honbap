package com.example.honbap.ui.placeDetail

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.unit.dp
import com.example.honbap.R
import com.example.honbap.ui.theme.BgColor
import com.example.honbap.ui.theme.HonbapGray
import com.example.honbap.ui.theme.HonbapRadius
import com.example.honbap.ui.theme.HonbapTextStyles
import com.example.honbap.ui.theme.Mint
import com.example.honbap.ui.theme.MintSoft
import com.example.honbap.ui.theme.TextPrimiry
import com.example.honbap.ui.theme.TextSecondary
import com.example.honbap.ui.theme.TextTernary
import com.example.honbap.ui.theme.Tint

@Composable
fun PlaceDetailScreen(
    name: String,
    subtitle: String,
    onBack: () -> Unit = {},
    onBookmarkClick: () -> Unit = {},
    onWriteReviewClick: () -> Unit = {},
    onKakaoMapClick: () -> Unit = {}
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
                        .padding(start = 20.dp, top = 52.dp)
                )
                CircleIconButton(
                    iconRes = R.drawable.ic_bookmark,
                    description = "저장",
                    onClick = onBookmarkClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 20.dp, top = 52.dp)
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
                Spacer(modifier = Modifier.height(22.dp))
                RatingEmptyCard()
                Spacer(modifier = Modifier.height(30.dp))
                FeatureTagSection()
                Spacer(modifier = Modifier.height(26.dp))
                EmptyReviewSection()
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onWriteReviewClick,
                modifier = Modifier.weight(1f).height(60.dp),
                contentPadding = PaddingValues(horizontal = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Mint,
                    contentColor = TextPrimiry
                )
            ) {
                Text(text = "첫 리뷰 쓰기",
                    style = HonbapTextStyles.button,
                    maxLines = 1,
                    softWrap = false
                )
            }
            Button(
                onClick = onKakaoMapClick,
                modifier = Modifier.weight(1f).height(60.dp),
                contentPadding = PaddingValues(horizontal = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = TextPrimiry
                )
            ) {
                Text(
                    text = "카카오맵에서 보기",
                    style = HonbapTextStyles.button,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
private fun CircleIconButton(
    iconRes: Int,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(44.dp)
            .background(Color.White, CircleShape),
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
    val shape = RoundedCornerShape(HonbapRadius.xl)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(78.dp)
            .background(Color.White, shape)
            .border(1.dp, HonbapGray, shape)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_star),
            contentDescription = null,
            tint = Color(0xFFD8D6CF),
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
private fun FeatureChip(
    label: String,
    iconRes: Int
) {
    val shape = RoundedCornerShape(50)

    Row(
        modifier = Modifier
            .height(34.dp)
            .background(Tint,shape)
            .border(1.dp, HonbapGray, shape)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            tint = TextTernary,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, style = HonbapTextStyles.caption, color = TextTernary)
    }
}

private val featureTags = listOf(
    R.drawable.ic_kiosk to "키오스크 주문",
    R.drawable.ic_seat to "바 좌석",
    R.drawable.ic_no_talk to "말 없이 주문",
    R.drawable.ic_solo to "1인 메뉴",
    R.drawable.ic_bolt to "빠른 제공",
    R.drawable.ic_moon to "조용한 분위기",
)

@Composable
private fun FeatureTagSection() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = "혼밥 환경", style = HonbapTextStyles.bodyMBold)
        Text(
            text = "아직 선택된 태그가 없어요",
            style = HonbapTextStyles.caption,
            color = TextSecondary
        )
    }
    Spacer(modifier = Modifier.height(16.dp))
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        featureTags.forEach { (iconRes, label) ->
            FeatureChip(label = label, iconRes = iconRes)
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

@Preview(showBackground = true)
@Composable
fun PlaceDetailScreenPreview() {
    PlaceDetailScreen(
        name = "돈카츠 하루",
        subtitle = "서울 동작구 상도로 61길, 일식, 640m"
    )
}