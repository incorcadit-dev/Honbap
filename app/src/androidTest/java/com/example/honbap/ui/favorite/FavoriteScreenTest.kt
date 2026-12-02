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
import com.example.honbap.data.model.PlaceStats
import com.example.honbap.ui.components.PLACE_CARD_SKELETON_TAG
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.test.swipeLeft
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
    fun 불러오는_중에는_스켈레톤만_보이고_개수와_빈_상태는_숨긴다() {
        composeRule.setContent { FavoriteScreen(places = emptyList(), loading = true) }

        composeRule.onAllNodesWithTag(PLACE_CARD_SKELETON_TAG).onFirst().assertIsDisplayed()
        composeRule.onNodeWithText("또 가고 싶은 곳 0곳").assertDoesNotExist()
        composeRule.onNodeWithText("아직 저장한 곳이 없어요").assertDoesNotExist()
    }

    @Test
    fun 불러오기에_실패하면_메시지와_다시_시도_버튼이_보인다() {
        var retry = 0
        composeRule.setContent {
            FavoriteScreen(places = emptyList(), error = "네트워크 연결을 확인해주세요.", onRetry = { retry++ })
        }

        composeRule.onNodeWithText("네트워크 연결을 확인해주세요.").assertIsDisplayed()
        composeRule.onNodeWithText("아직 저장한 곳이 없어요").assertDoesNotExist()
        composeRule.onNodeWithText("다시 시도").performClick()

        assertEquals(1, retry)
    }

    @Test
    fun 다시_불러오다_실패해도_기존_목록은_보여준다() {
        composeRule.setContent { FavoriteScreen(places = places, error = "실패") }

        composeRule.onNodeWithText("숭실 김밥").assertIsDisplayed()
        composeRule.onNodeWithText("다시 시도").assertDoesNotExist()
    }

    @Test
    fun 별점을_불러온_장소는_별점과_평점_없음을_구분해서_보여준다() {
        composeRule.setContent {
            FavoriteScreen(
                places = places,
                placeStats = mapOf("a" to PlaceStats(reviewCount = 2, ratingSum = 9)),
                statsKnownIds = setOf("a", "b")
            )
        }

        composeRule.onNodeWithText("4.5").assertIsDisplayed()
        composeRule.onNodeWithText("평점 없음").assertIsDisplayed()
    }

    @Test
    fun 별점을_모르는_장소는_평점_없음이라고_단정하지_않는다() {
        composeRule.setContent { FavoriteScreen(places = places) }

        composeRule.onNodeWithText("평점 없음").assertDoesNotExist()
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

    @Test
    fun 왼쪽으로_밀면_오른쪽에_삭제_버튼이_보이고_카드는_남아있다() {
        composeRule.setContent { FavoriteScreen(places = places) }

        composeRule.onNodeWithText("숭실 김밥").performTouchInput { swipeLeft() }
        composeRule.waitForIdle()

        val button = composeRule.onNode(hasText("삭제") and hasClickAction()).assertIsDisplayed()
            .fetchSemanticsNode().boundsInRoot
        val card = composeRule.onNodeWithText("숭실 김밥").assertIsDisplayed()
            .fetchSemanticsNode().boundsInRoot
        assertTrue("삭제 버튼이 카드 오른쪽에 있어야 함", button.left > card.left)
        composeRule.onNodeWithText("또 가고 싶은 곳 2곳").assertIsDisplayed()
    }

    @Test
    fun 삭제_버튼을_누르면_해당_장소로_onRemove가_호출된다() {
        var removed: Place? = null
        composeRule.setContent { FavoriteScreen(places = places, onRemove = { removed = it }) }

        composeRule.onNodeWithText("카페 혼밥").performTouchInput { swipeLeft() }
        composeRule.waitForIdle()
        composeRule.onNode(hasText("삭제") and hasClickAction()).performClick()

        assertEquals("b", removed?.id)
    }

    @Test
    fun 밀지_않으면_삭제_버튼을_누를_수_없다() {
        var removed: Place? = null
        composeRule.setContent { FavoriteScreen(places = places, onRemove = { removed = it }) }

        composeRule.onAllNodes(hasText("삭제") and hasClickAction()).assertCountEquals(0)
        assertNull(removed)
    }

    @Test
    fun 열린_카드를_누르면_상세로_가지_않고_닫힌다() {
        var clicked: Place? = null
        composeRule.setContent { FavoriteScreen(places = places, onPlaceClick = { clicked = it }) }

        composeRule.onNodeWithText("숭실 김밥").performTouchInput { swipeLeft() }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("숭실 김밥").performClick()
        composeRule.waitForIdle()

        assertNull(clicked)
        composeRule.onAllNodes(hasText("삭제") and hasClickAction()).assertCountEquals(0)

        // 닫힌 뒤에는 다시 상세로 감
        composeRule.onNodeWithText("숭실 김밥").performClick()
        assertEquals("a", clicked?.id)
    }

    @Test
    fun 다른_카드를_열면_먼저_열린_카드는_닫힌다() {
        composeRule.setContent { FavoriteScreen(places = places) }

        composeRule.onNodeWithText("숭실 김밥").performTouchInput { swipeLeft() }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("카페 혼밥").performTouchInput { swipeLeft() }
        composeRule.waitForIdle()

        composeRule.onAllNodes(hasText("삭제") and hasClickAction()).assertCountEquals(1)
    }

    @Test
    fun 오른쪽으로_밀면_다시_닫힌다() {
        composeRule.setContent { FavoriteScreen(places = places) }

        composeRule.onNodeWithText("숭실 김밥").performTouchInput { swipeLeft() }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("숭실 김밥").performTouchInput { swipeRight() }
        composeRule.waitForIdle()

        composeRule.onAllNodes(hasText("삭제") and hasClickAction()).assertCountEquals(0)
    }
}
