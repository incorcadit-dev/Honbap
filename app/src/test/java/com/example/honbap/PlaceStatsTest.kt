package com.example.honbap

import com.example.honbap.data.model.FeatureTag
import com.example.honbap.data.model.PlaceStats
import com.example.honbap.data.model.Review
import org.junit.Assert.assertEquals
import org.junit.Test

class PlaceStatsTest {
    @Test
    fun topTags_상위3개_동점은선언순서() {
        val stats = PlaceStats(
            reviewCount = 10,
            ratingSum = 45,
            tagCounts = mapOf(
                "quiet" to 5,
                "kiosk" to 5,
                "fast" to 9,
                "bar_seat" to 1,
                "solo_menu" to 0
            )
        )
        // fast(9) > kiosk(5)=quiet(5, 선언 순서상 kiosk가 먼저) → bar_seat(1)은 4위라 제외
        assertEquals(listOf(FeatureTag.FAST, FeatureTag.KIOSK, FeatureTag.QUIET), stats.topTags())
    }

    @Test
    fun average_리뷰없으면0() {
        assertEquals(0.0, PlaceStats().average(), 0.0)
        assertEquals(4.5, PlaceStats(10, 45).average(), 0.001)
    }

    @Test
    fun applyReview_신규는_개수와_합계가_늘어난다() {
        val s = PlaceStats(reviewCount = 1, ratingSum = 5, tagCounts = mapOf("kiosk" to 1))
        val r = s.applyReview(null, 3, setOf(FeatureTag.KIOSK, FeatureTag.FAST))
        assertEquals(2, r.reviewCount)
        assertEquals(8, r.ratingSum)
        assertEquals(mapOf("kiosk" to 2, "fast" to 1), r.tagCounts)
    }

    @Test
    fun applyReview_수정은_개수유지_옛값제거() {
        val s = PlaceStats(reviewCount = 2, ratingSum = 9, tagCounts = mapOf("kiosk" to 2, "fast" to 1))
        val old = Review(rating = 4, tags = listOf("fast"))
        val r = s.applyReview(old, 5, setOf(FeatureTag.KIOSK))
        assertEquals(2, r.reviewCount)
        assertEquals(10, r.ratingSum)
        assertEquals(mapOf("kiosk" to 3), r.tagCounts)
    }
}
