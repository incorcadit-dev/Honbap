package com.example.honbap.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.example.honbap.R
import com.example.honbap.ui.theme.HonbapTextStyles
import com.example.honbap.ui.theme.Mint
import com.example.honbap.ui.theme.TextPrimiry
import com.example.honbap.ui.theme.TextSecondary
import com.example.honbap.ui.theme.HonbapShapes

@Composable
fun NetworkErrorView(
    onRetry: () -> Unit,
    onBackToSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(top = 26.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HonbapLottie(
            res = R.raw.screen_09
        )

        Spacer(modifier = Modifier.height(29.dp))

        Text(
            text = "인터넷 연결을 확인해주세요",
            style = HonbapTextStyles.headingS,
            color = TextPrimiry
        )

        Spacer(modifier = Modifier.height(15.dp))

        Text(
            text = "음식점 정보를 불러오지 못했어요.\n연결 상태를 확인한 뒤 다시 시도해주세요.",
            style = HonbapTextStyles.bodyM,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(48.dp))

        FilledTonalButton(
            onClick = onRetry,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .height(56.dp)
                .dropShadow(
                    shape = HonbapShapes.full,
                    shadow = Shadow(
                        color = Mint.copy(alpha = 0.3f),
                        radius = 16.dp,
                        offset = DpOffset(0.dp, 6.dp)
                    )
                ),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = Mint
            ),
            shape = HonbapShapes.full
        ) {
            Text(
                text = "다시 시도",
                style = HonbapTextStyles.button,
                color = TextPrimiry
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = onBackToSearch) {
            Text(
                text = "검색으로 돌아가기",
                style = HonbapTextStyles.bodyL,
                color = TextSecondary
            )
        }
    }
}

@Preview
@Composable
fun NetworkErrorViewPreview() {
    NetworkErrorView(onRetry = {}, onBackToSearch = {})
}
