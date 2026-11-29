package com.example.honbap

import com.example.honbap.data.mapper.toPlace
import com.example.honbap.data.repository.PlaceRepository
import com.example.honbap.util.Constants
import com.example.honbap.util.Resource
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class PlaceRepositoryTest {
    private val io = UnconfinedTestDispatcher()

    private suspend fun errorFor(t: Throwable): String {
        val repo = PlaceRepository(FakeKakaoApi(mapOf("" to listOf(t))), io)
        val r = repo.getNearbyPlaces()
        assertTrue(r is Resource.Error)
        return (r as Resource.Error).message
    }

    @Test
    fun HTTP_코드별_메시지() = runTest(io) {
        assertEquals("잘못된 요청입니다.", errorFor(httpError(400)))
        assertEquals("API 키가 올바르지 않습니다.", errorFor(httpError(401)))
        assertEquals("API 사용 권한이 없습니다.", errorFor(httpError(403)))
        assertEquals("요청 한도를 초과했습니다. 잠시 후 다시 시도해 주세요.", errorFor(httpError(429)))
        assertEquals("서버 오류가 발생했습니다. (503)", errorFor(httpError(503)))
    }

    @Test
    fun 네트워크_오류와_알수없는_오류() = runTest(io) {
        assertEquals("네트워크 연결을 확인해 주세요.", errorFor(IOException()))
        assertEquals("알 수 없는 오류가 발생했습니다.", errorFor(IllegalStateException()))
    }

    @Test
    fun 숭실대_중심_반경으로_검색한다() = runTest(io) {
        val api = FakeKakaoApi(mapOf("" to listOf(listOf(placeDto("1"))), "김밥" to listOf(listOf(placeDto("2")))))
        val repo = PlaceRepository(api, io)

        repo.getNearbyPlaces(page = 2)
        repo.searchPlaces("김밥")

        api.calls.forEach {
            assertEquals(Constants.DEFAULT_LONGITUDE, it.x)
            assertEquals(Constants.DEFAULT_LATITUDE, it.y)
            assertEquals(Constants.DEFAULT_RADIUS, it.radius)
            assertEquals("distance", it.sort)
        }
        assertEquals(2, api.calls[0].page)
        assertEquals("김밥", api.calls[1].query)
    }

    @Test
    fun 매퍼는_y를_위도_x를_경도로_옮긴다() {
        val p = placeDto("42", name = "멘야 소라", distance = "350").toPlace()
        assertEquals("42", p.id)
        assertEquals("멘야 소라", p.name)
        assertEquals(37.4963, p.lat, 1e-9)
        assertEquals(126.9572, p.lng, 1e-9)
        assertEquals("서울 동작구 상도로 369", p.roadAddress)
        assertEquals("350", p.distance)
    }

    @Test
    fun 좌표가_비거나_잘못되면_0() {
        val p = placeDto("1").copy(x = "", y = "abc").toPlace()
        assertEquals(0.0, p.lat, 0.0)
        assertEquals(0.0, p.lng, 0.0)
    }
}
