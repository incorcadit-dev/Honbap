package com.example.honbap

import com.example.honbap.data.model.Place
import com.example.honbap.data.model.shortCategory
import org.junit.Assert.assertEquals
import org.junit.Test

class ShortCategoryTest {
    private fun place(name: String, category: String) =
        Place("1", name, category, "", "", "", 0.0, 0.0, "", "100")

    @Test
    fun 일반_가게는_마지막_단계() {
        assertEquals("라멘", place("멘야 소라", "음식점 > 일식 > 라멘").shortCategory())
        assertEquals("칼국수", place("손칼국수", "음식점 > 한식 > 국수 > 칼국수").shortCategory())
    }

    @Test
    fun 상호명_일부가_카테고리여도_그대로() {
        // "쿼터피자"는 "피자"로 시작하지 않으므로 브랜드로 보지 않음
        assertEquals("피자", place("쿼터피자 숭실대 학생회관점", "음식점 > 양식 > 피자").shortCategory())
    }

    @Test
    fun 체인점은_브랜드_대신_한_단계_위() {
        assertEquals("치킨", place("BHC치킨 숭실대점", "음식점 > 치킨 > BHC치킨").shortCategory())
        assertEquals("일식", place("면식당 숭실대점", "음식점 > 일식 > 면식당").shortCategory())
        assertEquals("국밥", place("더진국 숭실대점", "음식점 > 한식 > 국밥 > 더진국").shortCategory())
    }

    @Test
    fun 두_단계_이하는_마지막_단계() {
        assertEquals("술집", place("술집", "음식점 > 술집").shortCategory())
        assertEquals("", place("가게", "").shortCategory())
    }
}
