package com.example.honbap.ui.components

import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NetworkErrorViewTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun 오류_문구와_버튼이_보인다() {
        composeRule.setContent { NetworkErrorView(onRetry = {}, onBackToSearch = {}) }

        composeRule.onNodeWithText("인터넷 연결을 확인해주세요").assertIsDisplayed()
        composeRule.onNodeWithText("음식점 정보를 불러오지 못했어요", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("다시 시도").assertIsDisplayed().assertHasClickAction()
        composeRule.onNodeWithText("검색으로 돌아가기").assertIsDisplayed().assertHasClickAction()
    }

    @Test
    fun 다시_시도를_누르면_onRetry만_호출된다() {
        var retry = 0
        var back = 0
        composeRule.setContent { NetworkErrorView(onRetry = { retry++ }, onBackToSearch = { back++ }) }

        composeRule.onNodeWithText("다시 시도").performClick()

        assertEquals(1, retry)
        assertEquals(0, back)
    }

    @Test
    fun 검색으로_돌아가기를_누르면_onBackToSearch만_호출된다() {
        var retry = 0
        var back = 0
        composeRule.setContent { NetworkErrorView(onRetry = { retry++ }, onBackToSearch = { back++ }) }

        composeRule.onNodeWithText("검색으로 돌아가기").performClick()

        assertEquals(0, retry)
        assertEquals(1, back)
    }
}
