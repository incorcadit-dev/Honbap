package com.example.honbap.ui.components

import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MoreButtonTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun 더_보기_버튼이_보이고_누르면_onClick이_호출된다() {
        var clicks = 0
        composeRule.setContent { MoreButton(onClick = { clicks++ }) }

        composeRule.onNodeWithText("더 보기")
            .assertIsDisplayed()
            .assertHasClickAction()
            .performClick()

        assertEquals(1, clicks)
    }

    @Test
    fun 버튼_높이는_52dp다() {
        composeRule.setContent { MoreButton(onClick = {}) }

        composeRule.onNodeWithText("더 보기").assertHeightIsEqualTo(52.dp)
    }
}
