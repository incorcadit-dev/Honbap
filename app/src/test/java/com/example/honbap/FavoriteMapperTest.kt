package com.example.honbap

import com.example.honbap.data.mapper.favoriteToPlace
import com.example.honbap.data.mapper.toFavoriteMap
import com.example.honbap.data.model.Place
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class FavoriteMapperTest {
    private val place = Place(
        "123", "멘야 소라", "음식점 > 일식 > 라멘", "02-000-0000", "상도동 1",
        "상도로 369", 37.4963, 126.9572, "http://place.map.kakao.com/123", "350"
    )

    @Test
    fun 저장했다가_읽으면_같은_장소가_된다() {
        assertEquals(place, favoriteToPlace(place.id, place.toFavoriteMap()))
    }

    @Test
    fun id는_문서_ID로만_저장하고_필드에는_넣지_않는다() {
        assertFalse("id" in place.toFavoriteMap())
    }

    @Test
    fun Firestore가_Long으로_돌려준_좌표도_Double로_읽는다() {
        val data = place.toFavoriteMap() + mapOf("lat" to 37L, "lng" to 127L)
        val read = favoriteToPlace("1", data)!!
        assertEquals(37.0, read.lat, 0.0)
        assertEquals(127.0, read.lng, 0.0)
    }

    @Test
    fun 빠진_필드는_기본값으로_채운다() {
        val read = favoriteToPlace("1", mapOf("name" to "숭실 김밥"))!!
        assertEquals("숭실 김밥", read.name)
        assertEquals("", read.category)
        assertEquals("", read.distance)
        assertEquals(0.0, read.lat, 0.0)
    }

    @Test
    fun 타입이_다른_필드는_무시한다() {
        val read = favoriteToPlace("1", mapOf("name" to "숭실 김밥", "phone" to 123, "lat" to "abc"))!!
        assertEquals("", read.phone)
        assertEquals(0.0, read.lat, 0.0)
    }

    @Test
    fun 이름이_없으면_보여줄_수_없어서_null() {
        assertNull(favoriteToPlace("1", mapOf("category" to "음식점")))
        assertNull(favoriteToPlace("1", mapOf("name" to "  ")))
    }

    @Test
    fun savedAt_같은_추가_필드는_무시한다() {
        val data = place.toFavoriteMap() + ("savedAt" to Any())
        assertEquals(place, favoriteToPlace(place.id, data))
    }
}
