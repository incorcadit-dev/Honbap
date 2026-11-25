package com.example.honbap.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.honbap.R
import com.example.honbap.navigation.Routes
import com.example.honbap.ui.theme.HonbapRadius
import com.example.honbap.ui.theme.HonbapShapes
import com.example.honbap.ui.theme.HonbapTextStyles
import com.example.honbap.ui.theme.MintStrong
import com.example.honbap.ui.theme.TextSecondary
import com.example.honbap.ui.theme.BgSurface
import com.example.honbap.ui.theme.TextPrimiry

@Composable
fun NavBar(
    modifier: Modifier = Modifier,
    currentRoute: String = Routes.MAIN,
    onSearchClick: () -> Unit = {},
    onFavoriteClick: () -> Unit = {},
    onMyPageClick: () -> Unit = {},
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = BgSurface,
        shape = RoundedCornerShape(topStart = HonbapRadius.xxl, topEnd = HonbapRadius.xxl),
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .height(84.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Search / Main Tab
            val isSearchActive = currentRoute == Routes.MAIN
            Button(
                onClick = onSearchClick,
                // 큰 글꼴에서 라벨이 버튼 밖으로 나가지 않도록 최소 크기만 지정
                modifier = Modifier
                    .heightIn(min = 56.dp)
                    .widthIn(min = 56.dp),
                shape = HonbapShapes.lg,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isSearchActive) MintStrong else Color.Transparent,
                    contentColor = if (isSearchActive) TextPrimiry else TextSecondary
                ),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_search),
                        contentDescription = "검색"
                    )

                    Text(
                        text = "검색",
                        style = HonbapTextStyles.caption,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            // Bookmark / Favorite Tab
            val isBookmarkActive = currentRoute == Routes.FAVORITE
            Button(
                onClick = onFavoriteClick,
                // 큰 글꼴에서 라벨이 버튼 밖으로 나가지 않도록 최소 크기만 지정
                modifier = Modifier
                    .heightIn(min = 56.dp)
                    .widthIn(min = 56.dp),
                shape = HonbapShapes.lg,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isBookmarkActive) MintStrong else Color.Transparent,
                    contentColor = if (isBookmarkActive) TextPrimiry else TextSecondary
                ),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_bookmark),
                        contentDescription = "저장"
                    )

                    Text(
                        text = "저장",
                        style = HonbapTextStyles.caption,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            // User / Profile Tab
            val isUserActive = currentRoute == Routes.MY_PROFILE
            Button(
                onClick = onMyPageClick,
                // 큰 글꼴에서 라벨이 버튼 밖으로 나가지 않도록 최소 크기만 지정
                modifier = Modifier
                    .heightIn(min = 56.dp)
                    .widthIn(min = 56.dp),
                shape = HonbapShapes.lg,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isUserActive) MintStrong else Color.Transparent,
                    contentColor = if (isUserActive) TextPrimiry else TextSecondary
                ),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_user),
                        contentDescription = "프로필"
                    )

                    Text(
                        text = "프로필",
                        style = HonbapTextStyles.caption,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFff0000)
@Composable
fun NavBarPreview() {
    NavBar()
}
