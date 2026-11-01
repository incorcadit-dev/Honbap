package com.example.honbap

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.annotation.RawRes
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import com.airbnb.lottie.LottieCompositionFactory
import com.airbnb.lottie.compose.*
import com.example.honbap.ui.theme.HonbapTheme
import com.example.honbap.ui.theme.NanumSquareRound
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.honbap.ui.theme.DarkGray
import com.example.honbap.ui.theme.GetStarted
import com.example.honbap.ui.theme.LightGray

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HonbapTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    OnBoarding(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun OnBoarding(modifier: Modifier = Modifier) {
    val pagerState = rememberPagerState(pageCount = { 4 })
    val scope = rememberCoroutineScope()

    LaunchedEffect(pagerState.currentPage) {
        if (pagerState.currentPage == 0) {
            delay(3000)
            pagerState.animateScrollToPage(1)
        }
    }

    val onSkip: () -> Unit = {
        scope.launch {
            pagerState.animateScrollToPage(3)
        }
    }

    val onNext: () -> Unit = {
        scope.launch {
            if (pagerState.currentPage < 3) {
                pagerState.animateScrollToPage(pagerState.currentPage + 1)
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
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.primary
                    )

                    TextButton(
                        onClick = onSkip,
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(
                            text = "건너뛰기",
                            color = DarkGray,
                            fontSize = 14.sp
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
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = Color.Black
                    )
                }
            }
        }
    }
}

@Composable
fun WelcomeScreen(onAnimationEnd: () -> Unit = {}) {
    Column(
        modifier = Modifier.padding(52.dp).fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            HonbapLottie(
                res = R.raw.screen_01,
                iterations = 1,
                onFinished = onAnimationEnd,
                modifier = Modifier.padding(top = 100.dp)
            )

            Text(
                text = "오늘혼밥",
                fontFamily = NanumSquareRound,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 19.dp)
            )
            Text(
                text = "맛있는 한 끼, 나 혼자서.",
                fontWeight = FontWeight.Normal,
                fontSize = 17.sp,
                modifier = Modifier.padding(top = 13.dp)
            )
        }

        Text(
            text = "혼밥을 즐기는 사람들을 위해",
            color = LightGray
        )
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
                fontWeight = FontWeight.Bold,
                fontSize = 34.sp
            )
            Text(
                text = description,
                fontWeight = FontWeight.Normal,
                fontSize = 17.sp,
                color = LightGray
            )
        }

        Box(modifier = Modifier.height(60.dp))
    }
}

@Composable
fun GetStarted(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(515.dp)
                .background(GetStarted),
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
                .fillMaxHeight()
                .offset(y = (-24).dp)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(Color.White)
                .padding(start = 24.dp, end = 24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "1인석으로 부탁해요",
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                modifier = Modifier.padding(top = 10.dp)
            )
            Text(
                text = "나만의 일정으로 매 끼니를 즐기는 혼밥러들과\n함께하세요.",
                fontWeight = FontWeight.Normal,
                fontSize = 17.sp,
                color = LightGray,
                modifier = Modifier.padding(top = 20.dp)
            )

            Button(
                onClick = {},
                modifier = Modifier.padding(top = 30.dp).height(60.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )
            ){
                Text(
                    text = "계정 만들기",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            }

            TextButton(
                onClick = {},
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 16.dp)
            ) {
                Text(
                    text = "이미 계정이 있어요"
                )
            }
        }
    }
}

/**
 * Lottie, который виден и в превью Android Studio.
 * В превью анимация загружается сразу и показывается один кадр (previewProgress),
 * в приложении — обычная асинхронная загрузка и проигрывание.
 */
@Composable
fun HonbapLottie(
    @RawRes res: Int,
    modifier: Modifier = Modifier,
    iterations: Int = LottieConstants.IterateForever,
    previewProgress: Float = 1f,
    onFinished: () -> Unit = {}
) {
    if (LocalInspectionMode.current) {
        val context = LocalContext.current
        val composition = remember(res) {
            LottieCompositionFactory.fromRawResSync(context, res).value
        }
        LottieAnimation(
            composition = composition,
            progress = { previewProgress },
            modifier = modifier
        )
        return
    }

    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(res))
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = iterations
    )

    LaunchedEffect(progress) {
        if (iterations == 1 && progress == 1f && composition != null) {
            onFinished()
        }
    }

    LottieAnimation(
        composition = composition,
        progress = { progress },
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun OnBoardingPreview() {
    HonbapTheme {
        OnBoarding()
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun FirstOnboardingPagePreview() {
    HonbapTheme {
        OnboardingPageContent(
            lottieRes = R.raw.screen_02,
            title = "혼밥을 특별하게",
            description = "오늘혼밥은 나만의 방식으로 조용히 식사를 즐기는 사람들을 위해 만들었어요 — 약속도, 기다림도 없이."
        )
    }
}
