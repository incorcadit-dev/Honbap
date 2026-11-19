package com.example.honbap.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.honbap.ui.theme.BgSurface
import com.example.honbap.ui.theme.HonbapShapes
import com.example.honbap.ui.theme.HonbapTextStyles
import com.example.honbap.ui.theme.TextPrimiry

/** 음식점 목록에서 한 번에 보여주는 개수, 더 보기를 누를 때마다 이만큼 늘어남 */
const val PLACE_PAGE_SIZE = 15

/** 검색, 저장한 장소 목록 맨 아래의 더 보기 버튼 */
@Composable
fun MoreButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = HonbapShapes.full,
        colors = ButtonDefaults.buttonColors(
            containerColor = BgSurface,
            contentColor = TextPrimiry
        )
    ) {
        Text(
            text = "더 보기",
            style = HonbapTextStyles.button
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFAF9F6)
@Composable
private fun MoreButtonPreview() {
    MoreButton(onClick = {}, modifier = Modifier.padding(16.dp))
}
