package com.example.honbap.ui.components

import androidx.annotation.RawRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import com.airbnb.lottie.LottieCompositionFactory
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition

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
