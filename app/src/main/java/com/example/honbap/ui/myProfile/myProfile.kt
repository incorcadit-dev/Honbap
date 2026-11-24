package com.example.honbap.ui.myProfile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.honbap.R
import com.google.firebase.auth.FirebaseAuth
import com.example.honbap.navigation.Routes
import com.example.honbap.ui.components.NavBar
import com.example.honbap.ui.theme.HonbapGray
import com.example.honbap.ui.theme.HonbapTextStyles
import com.example.honbap.ui.theme.MintStrong
import com.example.honbap.ui.theme.BgSurface
import com.example.honbap.ui.theme.HonbapShapes
import com.example.honbap.ui.theme.TextPrimiry
import com.example.honbap.ui.theme.TextSecondary

fun HandleLogout(onLogout: () -> Unit) {
    FirebaseAuth.getInstance().signOut()
    onLogout()
}



@Composable
fun MyProfileScreen(
    onSearchClick: () -> Unit = {},
    onFavoriteClick: () -> Unit = {},
    onMyPageClick: () -> Unit = {},
    onLogout: () -> Unit = {}
) {

    val user = FirebaseAuth.getInstance().currentUser
    // 이름을 설정하지 않은 계정도 있으므로 가짜 예시 값 대신 중립적인 문구를 보여줌
    val name = user?.displayName?.takeIf { it.isNotBlank() } ?: "혼밥러"
    val email = user?.email?.takeIf { it.isNotBlank() } ?: "-"


    Scaffold(
        bottomBar = {
            NavBar(
                currentRoute = Routes.MY_PROFILE,
                onSearchClick = onSearchClick,
                onFavoriteClick = onFavoriteClick,
                onMyPageClick = onMyPageClick
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "내 프로필",
                style = HonbapTextStyles.headingM,
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(24.dp))
            Image(
                painter = painterResource(id = R.drawable.avatar),
                contentDescription = "프로필 사진",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = name,
                style = HonbapTextStyles.headingS,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(9.dp))
            Text(
                text = email,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(37.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(color = BgSurface, shape = HonbapShapes.xl)
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "이름",
                        color = TextSecondary,
                        style = HonbapTextStyles.bodyM
                    )
                    Text(
                        text = name,
                        style = HonbapTextStyles.bodyM,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(start = 16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Spacer(
                    modifier = Modifier
                        .height(1.dp)
                        .fillMaxWidth()
                        .background(color = HonbapGray)
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "이메일",
                        color = TextSecondary,
                        style = HonbapTextStyles.bodyM
                    )
                    Text(
                        text = email,
                        style = HonbapTextStyles.bodyM,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(start = 16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(29.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onFavoriteClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BgSurface,
                        contentColor = TextPrimiry
                    ),
                    shape = HonbapShapes.lg,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(color = MintStrong, shape = HonbapShapes.md),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_bookmark),
                                contentDescription = "저장한 장소",
                                tint = Color.Unspecified,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "저장한 장소",
                            style = HonbapTextStyles.bodyL,
                            color = TextPrimiry
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Icon(
                            painter = painterResource(id = R.drawable.ic_chevron_right),
                            contentDescription = "chevron right",
                            tint = Color.Unspecified
                        )
                    }
                }

                Button(
                    onClick = { HandleLogout(onLogout) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BgSurface,
                        contentColor = TextPrimiry
                    ),
                    shape = HonbapShapes.lg,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(color = MintStrong, shape = HonbapShapes.md),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_logout),
                                contentDescription = "로그아웃",
                                tint = Color.Unspecified,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "로그아웃",
                            style = HonbapTextStyles.bodyL,
                            color = TextPrimiry
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Icon(
                            painter = painterResource(id = R.drawable.ic_chevron_right),
                            contentDescription = "chevron right",
                            tint = Color.Unspecified
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "오늘혼밥 v1.0",
                color = TextSecondary
            )
        }
    }
}



@Preview
@Composable
fun MyProfileScreenPreview() {
    MyProfileScreen()
}