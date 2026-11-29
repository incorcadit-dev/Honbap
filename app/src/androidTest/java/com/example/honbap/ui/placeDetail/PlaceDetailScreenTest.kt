package com.example.honbap.ui.placeDetail

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.honbap.data.model.PlaceStats
import com.example.honbap.data.model.Review
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlaceDetailScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val reviews = listOf(
        Review(authorName = "혼밥러", rating = 5, text = "좋아요"),
        Review(authorName = "밥친구", rating = 4, text = "괜찮아요")
    )

    private fun setScreen(reviewCount: Int, ratingSum: Int, onSeeAll: () -> Unit = {}) {
        composeRule.setContent {
            PlaceDetailScreen(
                name = "멘야 소라",
                subtitle = "상도로 369 · 라멘 · 350m",
                uiState = DetailUiState.Loaded(PlaceStats(reviewCount, ratingSum), reviews),
                onSeeAllReviewsClick = onSeeAll
            )
        }
    }

    @Test
    fun 리뷰가_더_있으면_전체보기가_보이고_누르면_콜백이_호출된다() {
        var clicks = 0
        setScreen(reviewCount = 5, ratingSum = 22) { clicks++ }

        composeRule.onNodeWithText("전체보기").performScrollTo().performClick()

        assertEquals(1, clicks)
    }

    @Test
    fun 리뷰를_모두_보여주고_있으면_전체보기를_숨긴다() {
        setScreen(reviewCount = 2, ratingSum = 9)

        composeRule.onNodeWithText("혼밥러").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("전체보기").assertDoesNotExist()
    }

    @Test
    fun 평균_별점은_반올림하지_않고_그대로_표시한다() {
        setScreen(reviewCount = 2, ratingSum = 9)

        composeRule.onNodeWithText("4.5").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("별점 4.5점").assertIsDisplayed()
    }

    @Test
    fun 리뷰가_없으면_첫_리뷰_쓰기_버튼과_빈_상태를_보여준다() {
        setScreen(reviewCount = 0, ratingSum = 0)

        composeRule.onNodeWithText("아직 평점이 없어요").assertIsDisplayed()
        composeRule.onNodeWithText("첫 리뷰 쓰기").assertIsDisplayed()
        composeRule.onNodeWithText("전체보기").assertDoesNotExist()
    }

    @Test
    fun 저장하지_않은_장소는_저장_버튼이_보이고_누르면_콜백이_호출된다() {
        var clicks = 0
        composeRule.setContent {
            PlaceDetailScreen(
                name = "멘야 소라",
                subtitle = "",
                uiState = DetailUiState.Loading,
                isSaved = false,
                onBookmarkClick = { clicks++ }
            )
        }

        composeRule.onNodeWithContentDescription("저장 해제").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("저장").performClick()

        assertEquals(1, clicks)
    }

    @Test
    fun 저장한_장소는_저장_해제_버튼으로_보인다() {
        composeRule.setContent {
            PlaceDetailScreen(name = "멘야 소라", subtitle = "", uiState = DetailUiState.Loading, isSaved = true)
        }

        composeRule.onNodeWithContentDescription("저장 해제").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("저장").assertDoesNotExist()
    }
}
