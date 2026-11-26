package com.example.honbap.ui.mainPage

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.honbap.ui.components.PLACE_CARD_SKELETON_TAG
import org.junit.Assert.assertEquals
import org.junit.Rule
import com.example.honbap.data.model.FeatureTag
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainPageTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun 불러오는_동안_스켈레톤_카드_6개가_보인다() {
        // 시계를 멈춰서 API 응답이 오기 전 첫 화면을 확인
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent { MainPage() }

        composeRule.onAllNodesWithTag(PLACE_CARD_SKELETON_TAG).assertCountEquals(6)
        composeRule.onNodeWithText("음식점 검색").assertIsDisplayed()
        // 거리순/1km 칩은 혼밥 태그 필터로 바뀜
        composeRule.onNodeWithText("전체").assertIsDisplayed()
        composeRule.onNodeWithText(FeatureTag.entries.first().label).assertIsDisplayed()
    }

    @Test
    fun 하단_탭을_누르면_콜백이_호출된다() {
        var favorite = 0
        var myPage = 0
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            MainPage(onFavoriteClick = { favorite++ }, onMyPageClick = { myPage++ })
        }

        composeRule.onNodeWithText("저장").performClick()
        composeRule.onNodeWithText("프로필").performClick()

        assertEquals(1, favorite)
        assertEquals(1, myPage)
    }

    @Test
    fun 화면이_다시_만들어져도_검색어가_유지된다() {
        // 상세 화면에서 돌아오거나 화면을 돌렸을 때와 같은 상황
        val restoration = StateRestorationTester(composeRule)
        restoration.setContent { MainPage() }

        composeRule.onNodeWithText("음식점 검색").performTextInput("라멘")
        restoration.emulateSavedInstanceStateRestore()

        composeRule.onNodeWithText("라멘").assertIsDisplayed()
    }
}
