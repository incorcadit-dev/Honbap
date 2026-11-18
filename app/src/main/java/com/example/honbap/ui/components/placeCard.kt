package com.example.honbap.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.honbap.ui.theme.Cream
import com.example.honbap.ui.theme.HonbapShapes
import com.example.honbap.R
import com.example.honbap.ui.theme.BgSurface
import com.example.honbap.ui.theme.HonbapTextStyles
import com.example.honbap.ui.theme.MintStrong
import com.example.honbap.ui.theme.HonbapRadius

@Composable
fun PlaceCard(
    modifier: Modifier = Modifier,
    name: String = "멘야 소라",
    subtitle: String = "라멘 · 350m",
    onClick: () -> Unit = {}
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp)
            .clickable(onClick = onClick),
        shape = HonbapShapes.xl,
        colors = CardDefaults.cardColors(containerColor = BgSurface),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .background(Cream, RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.drawable.img_food_ramen),
                    contentDescription = "카테고리",
                    modifier = Modifier.size(44.dp)
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp)
            ) {
                Text(
                    text = name,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    color = Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "키오스크 · 바 좌석",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.height(32.dp).width(65.dp)
                    .background(color = MintStrong, shape = RoundedCornerShape(HonbapRadius.xl))
            ){

                Icon(
                    painter = painterResource(R.drawable.ic_star),
                    contentDescription = "none",
                    modifier = Modifier.size(16.dp)
                    )

                Box(){
                    Text(
                        text = "4.8",
                        style = HonbapTextStyles.bodyMBold,
                    )
                }
            }

        }


    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFF0000)
@Composable
private fun PlaceCardPreview() {
    PlaceCard(modifier = Modifier.padding(16.dp))
}