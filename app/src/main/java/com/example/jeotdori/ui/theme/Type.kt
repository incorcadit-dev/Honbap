package com.example.jeotdori.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.jeotdori.R

// 나눔스퀘어 라운드 (NanumSquare Round), bundled in res/font
val NanumSquareRound = FontFamily(
    Font(R.font.nanum_square_round_l, FontWeight.Light),
    Font(R.font.nanum_square_round_r, FontWeight.Normal),
    Font(R.font.nanum_square_round_b, FontWeight.Bold),
    Font(R.font.nanum_square_round_eb, FontWeight.ExtraBold),
)

private val Default = Typography()

// Material typography with NanumSquare Round applied to every style
val Typography = Typography(
    displayLarge = Default.displayLarge.copy(fontFamily = NanumSquareRound),
    displayMedium = Default.displayMedium.copy(fontFamily = NanumSquareRound),
    displaySmall = Default.displaySmall.copy(fontFamily = NanumSquareRound),
    headlineLarge = Default.headlineLarge.copy(fontFamily = NanumSquareRound),
    headlineMedium = Default.headlineMedium.copy(fontFamily = NanumSquareRound),
    headlineSmall = Default.headlineSmall.copy(fontFamily = NanumSquareRound),
    titleLarge = Default.titleLarge.copy(fontFamily = NanumSquareRound),
    titleMedium = Default.titleMedium.copy(fontFamily = NanumSquareRound),
    titleSmall = Default.titleSmall.copy(fontFamily = NanumSquareRound),
    bodyLarge = TextStyle(
        fontFamily = NanumSquareRound,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),
    bodyMedium = Default.bodyMedium.copy(fontFamily = NanumSquareRound),
    bodySmall = Default.bodySmall.copy(fontFamily = NanumSquareRound),
    labelLarge = Default.labelLarge.copy(fontFamily = NanumSquareRound),
    labelMedium = Default.labelMedium.copy(fontFamily = NanumSquareRound),
    labelSmall = Default.labelSmall.copy(fontFamily = NanumSquareRound),
)
