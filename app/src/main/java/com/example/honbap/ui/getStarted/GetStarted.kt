package com.example.honbap.ui.getStarted

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.honbap.R
import com.example.honbap.ui.components.HonbapLottie
import com.example.honbap.ui.theme.BgSurface
import com.example.honbap.ui.theme.HonbapRadius
import com.example.honbap.ui.theme.HonbapTextStyles
import com.example.honbap.ui.theme.HonbapTheme
import com.example.honbap.ui.theme.TextTernary
import com.example.honbap.ui.theme.Tint

@Composable
fun GetStarted(
    modifier: Modifier = Modifier,
    onCreateAccount: () -> Unit = {},
    onLogin: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BgSurface)
    ) {
        // 고정 높이(515dp)면 작은 화면에서 버튼이 밀려나므로 남는 공간을 일러스트가 차지하게 함
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Tint)
                .statusBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            HonbapLottie(
                res = R.raw.screen_05,
                modifier = Modifier.fillMaxSize()
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-24).dp)
                .clip(RoundedCornerShape(topStart = HonbapRadius.xxl, topEnd = HonbapRadius.xxl))
                .background(BgSurface)
                .navigationBarsPadding()
                .padding(start = 24.dp, end = 24.dp, top = 30.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "1인석으로 부탁해요",
                style = HonbapTextStyles.headingXl,
                modifier = Modifier.padding(top = 10.dp)
            )
            Text(
                text = "나만의 일정으로 매 끼니를 즐기는 혼밥러들과\n함께하세요.",
                style = HonbapTextStyles.bodyL,
                color = TextTernary,
                modifier = Modifier.padding(top = 20.dp)
            )

            Button(
                onClick = onCreateAccount,
                modifier = Modifier.padding(top = 30.dp).height(60.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )
            ) {
                Text(
                    text = "계정 만들기",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    style = HonbapTextStyles.button
                )
            }

            TextButton(
                onClick = onLogin,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 16.dp)
            ) {
                Text(
                    text = "이미 계정이 있어요"
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun GetStartedPreview() {
    HonbapTheme {
        GetStarted()
    }
}
