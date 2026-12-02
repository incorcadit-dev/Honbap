package com.example.honbap

import com.example.honbap.data.model.FeatureTag
import com.example.honbap.data.model.Place
import com.example.honbap.data.model.PlaceStats
import com.example.honbap.data.model.Review
import com.example.honbap.data.model.shortCategory
import com.example.honbap.util.timeAgo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** 자주 나올 만한 경계값과 이상한 입력 */
class ModelEdgeCasesTest {

    @Test
    fun 태그_키는_겹치지_않고_fromKey로_되찾을_수_있다() {
        val keys = FeatureTag.entries.map { it.key }
        assertEquals(keys.size, keys.toSet().size)
        FeatureTag.entries.forEach { assertEquals(it, FeatureTag.fromKey(it.key)) }
    }

    @Test
    fun 모르는_태그_키는_null() {
        assertNull(FeatureTag.fromKey("unknown"))
        assertNull(FeatureTag.fromKey(""))
        assertNull(FeatureTag.fromKey("KIOSK"))
    }

    @Test
    fun 같은_리뷰를_다시_저장하면_통계가_그대로다() {
        val s = PlaceStats(3, 12, mapOf("kiosk" to 2, "fast" to 1))
        val old = Review(rating = 4, tags = listOf("kiosk", "fast"))
        assertEquals(s, s.applyReview(old, 4, setOf(FeatureTag.KIOSK, FeatureTag.FAST)))
    }

    @Test
    fun 태그를_모두_빼면_0인_키는_지워진다() {
        val s = PlaceStats(1, 5, mapOf("kiosk" to 1))
        val r = s.applyReview(Review(rating = 5, tags = listOf("kiosk")), 3, emptySet())
        assertTrue(r.tagCounts.isEmpty())
        assertEquals(1, r.reviewCount)
        assertEquals(3, r.ratingSum)
        assertTrue(r.topTags().isEmpty())
    }

    @Test
    fun 옛_리뷰에_모르는_태그가_있어도_음수가_남지_않는다() {
        val s = PlaceStats(1, 4, emptyMap())
        val r = s.applyReview(Review(rating = 4, tags = listOf("removed_tag")), 4, emptySet())
        assertTrue(r.tagCounts.values.all { it > 0 })
    }

    @Test
    fun 첫_리뷰() {
        val r = PlaceStats().applyReview(null, 5, setOf(FeatureTag.QUIET))
        assertEquals(PlaceStats(1, 5, mapOf("quiet" to 1)), r)
        assertEquals(5.0, r.average(), 0.0)
        assertEquals(listOf(FeatureTag.QUIET), r.topTags())
    }

    @Test
    fun timeAgo_경계값() {
        val now = 10_000_000_000L
        val min = 60_000L
        assertEquals("1분 전", timeAgo(now - min, now))
        assertEquals("59분 전", timeAgo(now - 59 * min, now))
        assertEquals("1시간 전", timeAgo(now - 60 * min, now))
        assertEquals("23시간 전", timeAgo(now - (24 * 60 - 1) * min, now))
        assertEquals("1일 전", timeAgo(now - 24 * 60 * min, now))
        assertEquals("29일 전", timeAgo(now - 29 * 24 * 60 * min, now))
        assertEquals("1개월 전", timeAgo(now - 30 * 24 * 60 * min, now))
        assertEquals("방금 전", timeAgo(now, now))
    }

    @Test
    fun 카테고리_구분자_앞뒤가_비어도_안전하다() {
        fun cat(c: String) = Place("1", "가게", c, "", "", "", 0.0, 0.0, "", "").shortCategory()
        assertEquals("라멘", cat("음식점 > 일식 > 라멘 > "))
        assertEquals("음식점", cat("음식점"))
        assertEquals("", cat("   "))
    }
}
