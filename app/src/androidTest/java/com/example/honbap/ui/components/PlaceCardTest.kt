package com.example.honbap.ui.components

import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.honbap.data.model.Place
import com.example.honbap.data.model.PlaceStats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlaceCardTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val place = Place(
        "1", "멘야 소라", "음식점 > 일식 > 라멘", "", "", "", 37.0, 127.0, "", "350"
    )

    @Test
    fun Place의_이름과_마지막_카테고리_거리가_보인다() {
        composeRule.setContent { PlaceCard(place = place, onClick = {}) }

        composeRule.onNodeWithText("멘야 소라").assertIsDisplayed()
        composeRule.onNodeWithText("라멘 · 350m").assertIsDisplayed()
    }

    @Test
    fun 카드를_누르면_onClick이_호출된다() {
        var clicks = 0
        composeRule.setContent { PlaceCard(place = place, onClick = { clicks++ }) }

        composeRule.onNodeWithText("멘야 소라").performClick()

        assertEquals(1, clicks)
    }

    @Test
    fun 긴_이름이어도_카드_높이와_너비를_넘지_않는다() {
        val longName = "아주아주아주 긴 이름을 가진 숭실대 앞 혼밥하기 좋은 라멘 전문점 본점 2호"
        composeRule.setContent {
            PlaceCard(
                modifier = Modifier.width(320.dp),
                name = longName,
                subtitle = "라멘 · 350m",
                rating = 4.8
            )
        }

        composeRule.onNodeWithText(longName).assertIsDisplayed()
        composeRule.onNodeWithText("4.8").assertIsDisplayed()

        // 이름은 한 줄로 말줄임 처리되고 평점 뱃지는 카드 안에 남아 있어야 함
        // (카드가 clickable이라 병합된 트리에서는 카드 전체 크기가 나오므로 병합 전 트리로 확인)
        val nameBounds = composeRule.onNodeWithText(longName, useUnmergedTree = true).getUnclippedBoundsInRoot()
        val ratingBounds = composeRule.onNodeWithText("4.8", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue("이름이 한 줄을 넘음", nameBounds.height < 40.dp)
        assertTrue("이름이 평점 뱃지를 침범함", nameBounds.right <= ratingBounds.left)
        assertTrue("평점 뱃지가 카드 밖으로 밀려남", ratingBounds.right <= 320.dp)
    }

    @Test
    fun 통계가_있으면_평균_별점과_상위_태그가_보인다() {
        val stats = PlaceStats(reviewCount = 2, ratingSum = 9, tagCounts = mapOf("kiosk" to 2, "bar_seat" to 1))
        composeRule.setContent { PlaceCard(place = place, onClick = {}, stats = stats) }

        composeRule.onNodeWithText("4.5").assertIsDisplayed()
        composeRule.onNodeWithText("키오스크 주문 · 바 좌석").assertIsDisplayed()
    }

    @Test
    fun 리뷰가_없으면_평점_없음_뱃지와_안내_문구가_보인다() {
        composeRule.setContent { PlaceCard(place = place, onClick = {}) }

        composeRule.onNodeWithText("아직 리뷰가 없어요").assertIsDisplayed()
        composeRule.onNodeWithText("평점 없음").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("평점").assertDoesNotExist()
    }

    @Test
    fun 별점을_아직_모르면_평점_없음_대신_대시를_보여준다() {
        composeRule.setContent { PlaceCard(place = place, onClick = {}, statsKnown = false) }

        composeRule.onNodeWithText("–").assertIsDisplayed()
        composeRule.onNodeWithText("평점 없음").assertDoesNotExist()
        composeRule.onNodeWithText("아직 리뷰가 없어요").assertDoesNotExist()
    }

    @Test
    fun 이미_받은_별점은_새로_고침_중에도_유지된다() {
        val stats = PlaceStats(reviewCount = 1, ratingSum = 5)
        composeRule.setContent { PlaceCard(place = place, onClick = {}, stats = stats, statsKnown = false) }

        composeRule.onNodeWithText("5.0").assertIsDisplayed()
        composeRule.onNodeWithText("–").assertDoesNotExist()
    }

    @Test
    fun 리뷰는_있지만_태그가_없으면_상세_화면과_같은_문구() {
        val stats = PlaceStats(reviewCount = 1, ratingSum = 4)
        composeRule.setContent { PlaceCard(place = place, onClick = {}, stats = stats) }

        composeRule.onNodeWithText("4.0").assertIsDisplayed()
        composeRule.onNodeWithText("아직 선택된 태그가 없어요").assertIsDisplayed()
    }

    @Test
    fun 거리가_없으면_구분점_없이_카테고리만() {
        composeRule.setContent { PlaceCard(place = place.copy(distance = ""), onClick = {}) }

        composeRule.onNodeWithText("라멘").assertIsDisplayed()
    }

    @Test
    fun 평점_없음_뱃지는_카드_너비를_넘지_않는다() {
        composeRule.setContent {
            PlaceCard(modifier = Modifier.width(320.dp), name = "아주아주아주 긴 이름을 가진 숭실대 앞 혼밥 식당")
        }

        val nameBounds = composeRule.onNodeWithText("아주아주아주 긴 이름을 가진 숭실대 앞 혼밥 식당", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val badgeBounds = composeRule.onNodeWithText("평점 없음", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue("이름이 뱃지를 침범함", nameBounds.right <= badgeBounds.left)
        assertTrue("뱃지가 카드 밖으로 밀려남", badgeBounds.right <= 320.dp)
    }

    @Test
    fun 스켈레톤은_실제_카드와_같은_높이다() {
        composeRule.setContent { PlaceCardSkeleton() }

        composeRule.onNodeWithTag(PLACE_CARD_SKELETON_TAG)
            .assertIsDisplayed()
            .assertHeightIsEqualTo(92.dp)
    }
}
