package com.example.honbap.ui.onBoarding

import androidx.annotation.RawRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.honbap.R
import com.example.honbap.ui.components.HonbapLottie
import com.example.honbap.ui.splash.WelcomeScreen
import com.example.honbap.ui.theme.HonbapTextStyles
import com.example.honbap.ui.theme.HonbapTheme
import com.example.honbap.ui.theme.TextPrimiry
import com.example.honbap.ui.theme.TextSecondary
import com.example.honbap.ui.theme.TextTernary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

@Composable
fun OnBoarding(
    modifier: Modifier = Modifier,
    onFinishOnboarding: () -> Unit = {},
    onSkip: () -> Unit = {}
) {
    val pagerState = rememberPagerState(pageCount = { 4 })
    val scope = rememberCoroutineScope()

    LaunchedEffect(pagerState.currentPage) {
        if (pagerState.currentPage == 0) {
            delay(3.seconds)
            pagerState.animateScrollToPage(1)
        }
    }

    val onNext: () -> Unit = {
        scope.launch {
            if (pagerState.currentPage < 3) {
                pagerState.animateScrollToPage(pagerState.currentPage + 1)
            } else {
                onFinishOnboarding()
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            when (page) {
                0 -> WelcomeScreen(onAnimationEnd = {
                    scope.launch {
                        if (pagerState.currentPage == 0) {
                            pagerState.animateScrollToPage(1)
                        }
                    }
                })
                1 -> OnboardingPageContent(
                    lottieRes = R.raw.screen_02,
                    title = "혼밥을 특별하게",
                    description = "오늘혼밥은 나만의 방식으로 조용히 식사를 즐기는 사람들을 위해 만들었어요 — 약속도, 기다림도 없이."
                )
                2 -> OnboardingPageContent(
                    lottieRes = R.raw.screen_03,
                    title = "1인을 위한 공간",
                    description = "근처에서 혼자 앉기 딱 좋은 카페와 식당을 찾아보세요 — 바 좌석, 조용한 구석, 어색한 시선 없이."
                )
                3 -> OnboardingPageContent(
                    lottieRes = R.raw.screen_04,
                    title = "가기 전에 미리 확인",
                    description = "키오스크 주문이 되는지, 1인 좌석이 있는지 확인하고 다른 혼밥러들의 후기를 읽어보세요."
                )
            }
        }

        if (pagerState.currentPage > 0) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .padding(24.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "오늘혼밥",
                        style = HonbapTextStyles.title,
                        color = MaterialTheme.colorScheme.primary
                    )

                    TextButton(
                        onClick = onSkip,
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(
                            text = "건너뛰기",
                            color = TextSecondary,
                            style = HonbapTextStyles.bodyM
                        )
                    }
                }

                Button(
                    onClick = onNext,
                    modifier = Modifier
                        .align(Alignment.End)
                        .width(150.dp)
                        .height(60.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Text(
                        text = if (pagerState.currentPage == 3) "시작하기" else "다음",
                        style = HonbapTextStyles.button,
                        color = TextPrimiry
                    )
                }
            }
        }
    }
}

@Composable
fun OnboardingPageContent(
    @RawRes lottieRes: Int,
    title: String,
    description: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start
        ) {
            Spacer(modifier = Modifier.height(55.dp))

            HonbapLottie(
                res = lottieRes,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(364f / 420f)
            )

            Text(
                modifier = Modifier.padding(top = 34.dp, bottom = 12.dp),
                text = title,
                style = HonbapTextStyles.headingXl
            )
            Text(
                text = description,
                style = HonbapTextStyles.bodyL,
                color = TextTernary
            )
        }

        Box(modifier = Modifier.height(60.dp))
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun OnBoardingPreview() {
    HonbapTheme {
        OnBoarding()
    }
}
