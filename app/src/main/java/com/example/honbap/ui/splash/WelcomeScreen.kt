package com.example.honbap.ui.splash

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.honbap.R
import com.example.honbap.ui.components.HonbapLottie
import com.example.honbap.ui.theme.HonbapTextStyles
import com.example.honbap.ui.theme.HonbapTheme
import com.example.honbap.ui.theme.TextTernary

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
                style = HonbapTextStyles.logo,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 19.dp)
            )
            Text(
                text = "맛있는 한 끼, 나 혼자서.",
                style = HonbapTextStyles.bodyL,
                modifier = Modifier.padding(top = 13.dp)
            )
        }

        Text(
            text = "혼밥을 즐기는 사람들을 위해",
            color = TextTernary
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun WelcomeScreenPreview() {
    HonbapTheme {
        WelcomeScreen()
    }
}
