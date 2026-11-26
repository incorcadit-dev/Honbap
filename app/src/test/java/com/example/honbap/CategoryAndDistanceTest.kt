package com.example.honbap

import com.example.honbap.data.model.Place
import com.example.honbap.data.model.categoryAndDistance
import org.junit.Assert.assertEquals
import org.junit.Test

class CategoryAndDistanceTest {
    private fun place(category: String, distance: String) =
        Place("1", "멘야 소라", category, "", "", "", 0.0, 0.0, "", distance)

    @Test
    fun 카테고리와_거리를_점으로_잇는다() {
        assertEquals("라멘 · 350m", place("음식점 > 일식 > 라멘", "350").categoryAndDistance())
    }

    @Test
    fun 거리가_비면_m만_남지_않는다() {
        assertEquals("라멘", place("음식점 > 일식 > 라멘", "").categoryAndDistance())
    }

    @Test
    fun 카테고리가_비면_앞에_구분점이_없다() {
        assertEquals("350m", place("", "350").categoryAndDistance())
    }

    @Test
    fun 둘_다_비면_빈_문자열() {
        assertEquals("", place("", "").categoryAndDistance())
    }
}
