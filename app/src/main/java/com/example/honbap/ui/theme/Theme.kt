package com.example.honbap.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// 디자인이 라이트 전용이라 시스템이 다크 모드여도 항상 이 색을 씀.
// on* 색을 지정하지 않으면 기본 Text 색이 테마에 따라 흰색이 되어 밝은 배경에서 안 보임
private val HonbapColorScheme = lightColorScheme(
    primary = MintStrong,
    onPrimary = TextPrimiry,
    secondary = Mint,
    onSecondary = TextPrimiry,
    background = BgColor,
    onBackground = TextPrimiry,
    surface = BgSurface,
    onSurface = TextPrimiry,
    onSurfaceVariant = TextSecondary,
)

@Composable
fun HonbapTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HonbapColorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
