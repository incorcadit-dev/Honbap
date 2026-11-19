package com.example.honbap.ui.favorite

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.honbap.data.model.Place
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** 기기가 인터넷에 연결된 상태에서 실행해야 함 (오프라인이면 NetworkErrorView가 대신 보임) */
@RunWith(AndroidJUnit4::class)
class FavoriteScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val places = listOf(
        Place("a", "숭실 김밥", "음식점 > 분식 > 김밥", "", "", "", 37.0, 127.0, "", "420"),
        Place("b", "카페 혼밥", "음식점 > 카페", "", "", "", 37.0, 127.0, "", "780")
    )

    @Test
    fun 저장한_장소_개수와_카드가_보인다() {
        composeRule.setContent { FavoriteScreen(places = places) }

        composeRule.onNodeWithText("저장한 장소").assertIsDisplayed()
        composeRule.onNodeWithText("또 가고 싶은 곳 2곳").assertIsDisplayed()
        composeRule.onNodeWithText("숭실 김밥").assertIsDisplayed()
        composeRule.onNodeWithText("김밥 · 420m").assertIsDisplayed()
        composeRule.onNodeWithText("카페 혼밥").assertIsDisplayed()
    }

    @Test
    fun 카드를_누르면_해당_장소로_onPlaceClick이_호출된다() {
        var clicked: Place? = null
        composeRule.setContent { FavoriteScreen(places = places, onPlaceClick = { clicked = it }) }

        composeRule.onNodeWithText("카페 혼밥").performClick()

        assertEquals("b", clicked?.id)
    }

    @Test
    fun 비어있으면_안내문구와_찾아보기_버튼이_보인다() {
        var search = 0
        composeRule.setContent { FavoriteScreen(places = emptyList(), onSearchClick = { search++ }) }

        composeRule.onNodeWithText("또 가고 싶은 곳 0곳").assertIsDisplayed()
        composeRule.onNodeWithText("아직 저장한 곳이 없어요").assertIsDisplayed()
        composeRule.onNodeWithText("음식점 찾아보기").assertIsDisplayed().performClick()

        assertEquals(1, search)
    }

    @Test
    fun 기본값은_임시_데이터_4곳이다() {
        composeRule.setContent { FavoriteScreen() }

        composeRule.onNodeWithText("또 가고 싶은 곳 4곳").assertIsDisplayed()
        composeRule.onNodeWithText("멘야 소라").assertIsDisplayed()
    }

    private fun manyPlaces(count: Int) = (1..count).map {
        Place("p$it", "장소 $it", "음식점 > 한식", "", "", "", 37.0, 127.0, "", "${it * 10}")
    }

    @Test
    fun 적으면_더_보기_버튼이_없다() {
        composeRule.setContent { FavoriteScreen(places = places) }

        composeRule.onNodeWithText("더 보기").assertDoesNotExist()
    }

    @Test
    fun 많으면_15곳만_보여주고_더_보기로_나머지를_보여준다() {
        composeRule.setContent { FavoriteScreen(places = manyPlaces(20)) }
        val list = composeRule.onNode(hasScrollAction())

        // 개수는 전체 기준
        composeRule.onNodeWithText("또 가고 싶은 곳 20곳").assertIsDisplayed()

        list.performScrollToNode(hasText("더 보기"))
        composeRule.onNodeWithText("장소 15").assertIsDisplayed()
        composeRule.onNodeWithText("장소 16").assertDoesNotExist()

        composeRule.onNodeWithText("더 보기").performClick()

        list.performScrollToNode(hasText("장소 20"))
        composeRule.onNodeWithText("장소 20").assertIsDisplayed()
        composeRule.onNodeWithText("더 보기").assertDoesNotExist()
    }

    @Test
    fun 더_보기를_누를_때마다_15곳씩_늘어난다() {
        composeRule.setContent { FavoriteScreen(places = manyPlaces(40)) }
        val list = composeRule.onNode(hasScrollAction())

        list.performScrollToNode(hasText("더 보기"))
        composeRule.onNodeWithText("더 보기").performClick()

        // 30곳까지 보이고 아직 10곳이 남아 버튼이 남아 있음
        list.performScrollToNode(hasText("더 보기"))
        composeRule.onNodeWithText("장소 30").assertIsDisplayed()
        composeRule.onNodeWithText("장소 31").assertDoesNotExist()

        composeRule.onNodeWithText("더 보기").performClick()
        list.performScrollToNode(hasText("장소 40"))
        composeRule.onNodeWithText("더 보기").assertDoesNotExist()
    }
}
