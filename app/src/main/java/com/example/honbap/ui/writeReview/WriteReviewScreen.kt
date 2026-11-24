package com.example.honbap.ui.writeReview

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults.colors
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.honbap.R
import com.example.honbap.data.model.FeatureTag
import com.example.honbap.data.model.Review
import com.example.honbap.ui.placeDetail.CircleIconButton
import com.example.honbap.ui.placeDetail.FeatureChip
import com.example.honbap.ui.theme.BgColor
import com.example.honbap.ui.theme.BorderDots
import com.example.honbap.ui.theme.Cream
import com.example.honbap.ui.theme.HonbapGray
import com.example.honbap.ui.theme.HonbapTextStyles
import com.example.honbap.ui.theme.Mint
import com.example.honbap.ui.theme.TextPrimiry
import com.example.honbap.ui.theme.TextSecondary
import com.example.honbap.ui.theme.TextTernary
import com.example.honbap.ui.theme.BgSurface
import com.example.honbap.ui.theme.HonbapShapes

@Composable
fun WriteReviewScreen (
    placeName: String,
    categoryAndDistance: String,
    address: String,
    initial: Review? = null,
    onBack: () -> Unit = {},
    onSubmit: (rating: Int, tags: Set<FeatureTag>, text: String) -> Unit = { _, _, _ -> },
    isSaving: Boolean = false
) {
    // 화면 회전 등으로 다시 만들어져도 입력한 내용이 남도록 rememberSaveable 사용
    var rating by rememberSaveable { mutableIntStateOf(initial?.rating ?: 0) }
    var selectedTags by rememberSaveable(stateSaver = FeatureTagSetSaver) {
        mutableStateOf(initial?.tags.orEmpty().mapNotNull { FeatureTag.fromKey(it) }.toSet())
    }
    var text by rememberSaveable { mutableStateOf(initial?.text ?: "") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
            .imePadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            CircleIconButton(
                iconRes = R.drawable.ic_chevron_left,
                description = "뒤로 가기",
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart)
            )
            Text(text = "리뷰 쓰기", style = HonbapTextStyles.title)
        }

        Column(modifier = Modifier
            .weight(1f)
            .verticalScroll(rememberScrollState())
            .padding(horizontal =  24.dp)
        ) {
            Spacer(modifier = Modifier.height(20.dp))
            PlaceSummaryRow(placeName, categoryAndDistance, address)

            Spacer(modifier = Modifier.height(28.dp))
            Text(text = "별점", style = HonbapTextStyles.bodyMBold)
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(5) { index ->
                        Icon(
                            painter = painterResource(id = R.drawable.ic_star),
                            contentDescription = "별 ${index + 1}개",
                            tint = if (index < rating) Mint else BorderDots,
                            modifier = Modifier
                                .size(40.dp)
                                .clickable { rating = index + 1 }
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                if (rating > 0) {
                    Text(text = "${rating}점", style = HonbapTextStyles.bodyMBold)
                }
            }
            Spacer(modifier = Modifier.height(38.dp))
            Text(text = "혼밥 환경 태그", style = HonbapTextStyles.bodyMBold)
            Spacer(modifier = Modifier.height(7.dp))
            Text(
                text = "해당하는 태그를 모두 선택해주세요.",
                style = HonbapTextStyles.caption,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(16.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FeatureTag.entries.forEach { tag ->
                    val selected = tag in selectedTags
                    FeatureChip(
                        tag = tag,
                        lit = selected,
                        modifier = Modifier
                            .clip(HonbapShapes.full)
                            .clickable {
                                selectedTags = if (selected) selectedTags - tag else selectedTags + tag
                            }
                    )
                }
            }
            Spacer(modifier = Modifier.height(30.dp))
            Text(text = "한 줄 평", style = HonbapTextStyles.bodyMBold)
            Spacer(modifier = Modifier.height(16.dp))
            Box {
                OutlinedTextField(
                    value = text,
                    // 붙여넣기로 50자를 넘으면 통째로 무시하지 않고 50자까지만 남김
                    onValueChange = { text = it.take(50) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp),
                    shape = HonbapShapes.xl,
                    textStyle = HonbapTextStyles.bodyM,
                    placeholder =  {
                        Text(text = "혼밥하기 어땠는지 한 줄로 남겨주세요", style = HonbapTextStyles.bodyM, color = TextTernary)
                    },
                    colors = colors(
                        focusedContainerColor =  BgSurface,
                        unfocusedContainerColor = BgSurface,
                        focusedBorderColor = Mint,
                        unfocusedBorderColor = HonbapGray,
                        focusedTextColor = TextPrimiry,
                        unfocusedTextColor = TextPrimiry
                    )
                )
                Text(
                    text = "${text.length}/50",
                    style = HonbapTextStyles.caption,
                    color = TextSecondary,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = 10.dp)
                )
            }
            Spacer(modifier = Modifier.height(26.dp))
            Text(
                text = "리뷰는 가게당 한 번만 작성할 수 있어요. 다시 쓰면 기존 리뷰가 수정돼요.",
                style = HonbapTextStyles.caption,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
        Button(
            onClick = { onSubmit(rating, selectedTags, text) },
            enabled = rating > 0 && !isSaving,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 24.dp)
                .height(60.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Mint,
                contentColor = TextPrimiry,
                disabledContainerColor = Mint.copy(alpha = 0.4f),
                disabledContentColor = TextPrimiry.copy(alpha = 0.4f)
            )
        ) {
            Text(text = if (isSaving) "등록 중..." else "리뷰 등록", style = HonbapTextStyles.button)
        }
    }
}

private val FeatureTagSetSaver = listSaver<Set<FeatureTag>, String>(
    save = { tags -> tags.map { it.key } },
    restore = { keys -> keys.mapNotNull { FeatureTag.fromKey(it) }.toSet() }
)

@Composable
private fun PlaceSummaryRow(name: String, categoryAndDistance: String, address: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgSurface, HonbapShapes.xl)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .background(Cream, RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_food_kimbap),
                contentDescription = null,
                modifier = Modifier.size(width = 54.dp, height = 40.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column {
            Text(text = name, style = HonbapTextStyles.button)
            Text(
                text = categoryAndDistance,
                style = HonbapTextStyles.caption,
                color = TextSecondary
            )
            Text(text = address, style = HonbapTextStyles.caption)
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp =  917)
@Composable
fun WriteReviewScreenPreview() {
    WriteReviewScreen(
        placeName = "멘야 소라",
        categoryAndDistance = "라멘 · 350m",
        address = "서울 동작구 상도로 369"
    )
}