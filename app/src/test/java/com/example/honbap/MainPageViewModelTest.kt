package com.example.honbap

import com.example.honbap.data.model.PlaceStats
import com.example.honbap.data.repository.PlaceRepository
import com.example.honbap.ui.mainPage.MainPageViewModel
import com.example.honbap.util.Resource
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class MainPageViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun page(from: Int, count: Int) = (from until from + count).map { placeDto("$it") }

    private fun vm(api: FakeKakaoApi, stats: FakeStats = FakeStats()) =
        MainPageViewModel(PlaceRepository(api, dispatcher), stats)

    private fun test(block: suspend TestScope.() -> Unit) = runTest(dispatcher) { block() }

    @Test
    fun 빈_검색어는_주변_음식점을_15개씩_마지막_페이지까지_불러온다() = test {
        val api = FakeKakaoApi(mapOf("" to listOf(page(0, 15), page(15, 15), page(30, 5))))
        val vm = vm(api)

        vm.search("")
        advanceUntilIdle()

        assertEquals(35, vm.places.size)
        assertEquals(listOf(1, 2, 3), api.calls.map { it.page })
        assertTrue(api.calls.all { it.query == null && it.radius == 2000 })
        assertFalse(vm.loading)
        assertNull(vm.error)
    }

    @Test
    fun 첫_페이지가_15개_미만이면_다음_페이지를_부르지_않는다() = test {
        val api = FakeKakaoApi(mapOf("" to listOf(page(0, 7))))
        val vm = vm(api)

        vm.search("")
        advanceUntilIdle()

        assertEquals(7, vm.places.size)
        assertEquals(1, api.calls.size)
    }

    @Test
    fun 최대_3페이지_45곳까지만_불러온다() = test {
        val api = FakeKakaoApi(mapOf("" to listOf(page(0, 15), page(15, 15), page(30, 15), page(45, 15))))
        val vm = vm(api)

        vm.search("")
        advanceUntilIdle()

        assertEquals(45, vm.places.size)
        assertEquals(3, api.calls.size)
    }

    @Test
    fun 키워드_검색은_거리순으로_부른다() = test {
        val api = FakeKakaoApi(mapOf("라멘" to listOf(page(0, 3))))
        val vm = vm(api)

        vm.search("라멘")
        advanceUntilIdle()

        assertEquals(3, vm.places.size)
        assertEquals("distance", api.calls.single().sort)
    }

    @Test
    fun 입력_중에는_마지막_검색어만_요청한다() = test {
        val api = FakeKakaoApi(mapOf("라" to listOf(page(0, 1)), "라멘" to listOf(page(0, 2))))
        val vm = vm(api)

        vm.search("라")
        advanceTimeBy(200)
        vm.search("라멘")
        advanceUntilIdle()

        assertEquals(listOf("라멘"), api.calls.map { it.query })
        assertEquals(2, vm.places.size)
    }

    @Test
    fun 디바운스_중에는_로딩_상태다() = test {
        val api = FakeKakaoApi(mapOf("라멘" to listOf(page(0, 2))))
        val vm = vm(api)

        vm.search("라멘")
        advanceTimeBy(300)

        assertTrue(vm.loading)
        assertTrue(api.calls.isEmpty())
        advanceUntilIdle()
        assertFalse(vm.loading)
    }

    @Test
    fun 같은_검색어는_다시_부르지_않고_앞뒤_공백은_무시한다() = test {
        val api = FakeKakaoApi(mapOf("라멘" to listOf(page(0, 2))))
        val vm = vm(api)

        vm.search("라멘")
        advanceUntilIdle()
        vm.search("  라멘 ")
        advanceUntilIdle()

        assertEquals(1, api.calls.size)
    }

    @Test
    fun 다시_시도는_같은_검색어도_다시_부른다() = test {
        val api = FakeKakaoApi(mapOf("라멘" to listOf(page(0, 2))))
        val vm = vm(api)

        vm.search("라멘")
        advanceUntilIdle()
        vm.retry("라멘")
        advanceUntilIdle()

        assertEquals(2, api.calls.size)
    }

    @Test
    fun 첫_페이지부터_연결이_끊기면_오류_화면() = test {
        val api = FakeKakaoApi(mapOf("" to listOf(IOException("offline"))))
        val vm = vm(api)

        vm.search("")
        advanceUntilIdle()

        assertTrue(vm.networkError)
        assertEquals("네트워크 연결을 확인해 주세요.", vm.error)
        assertTrue(vm.places.isEmpty())
        assertFalse(vm.loading)
    }

    @Test
    fun 오류_화면에서는_같은_검색어도_다시_부른다() = test {
        val api = FakeKakaoApi(mapOf("" to listOf(IOException("offline"))))
        val vm = vm(api)

        vm.search("")
        advanceUntilIdle()
        vm.search("")
        advanceUntilIdle()

        assertEquals(2, api.calls.size)
    }

    @Test
    fun 두번째_페이지에서_끊기면_받은_목록은_보여준다() = test {
        val api = FakeKakaoApi(mapOf("" to listOf(page(0, 15), IOException("offline"))))
        val vm = vm(api)

        vm.search("")
        advanceUntilIdle()

        assertEquals(15, vm.places.size)
        assertFalse(vm.networkError)
        assertEquals("네트워크 연결을 확인해 주세요.", vm.error)
    }

    @Test
    fun 서버_오류는_오류_화면이_아니라_메시지로_보여준다() = test {
        val api = FakeKakaoApi(mapOf("" to listOf(httpError(401))))
        val vm = vm(api)

        vm.search("")
        advanceUntilIdle()

        assertFalse(vm.networkError)
        assertEquals("API 키가 올바르지 않습니다.", vm.error)
    }

    @Test
    fun 새_검색을_시작하면_이전_오류가_지워진다() = test {
        val api = FakeKakaoApi(mapOf("" to listOf(IOException("offline")), "라멘" to listOf(page(0, 1))))
        val vm = vm(api)

        vm.search("")
        advanceUntilIdle()
        vm.search("라멘")

        assertNull(vm.error)
        assertFalse(vm.networkError)
        assertTrue(vm.loading)
    }

    @Test
    fun 목록과_함께_통계를_불러오고_리뷰없는_곳도_알고있는_장소로_표시한다() = test {
        val api = FakeKakaoApi(mapOf("" to listOf(page(0, 3))))
        val stats = FakeStats(Resource.Success(mapOf("1" to PlaceStats(1, 5, mapOf("kiosk" to 1)))))
        val vm = vm(api, stats)

        vm.search("")
        advanceUntilIdle()

        assertEquals(listOf("0", "1", "2"), stats.requested.single())
        assertEquals(setOf("1"), vm.placeStats.keys)
        assertEquals(setOf("0", "1", "2"), vm.statsKnownIds)
        assertFalse(vm.statsLoading)
        assertFalse(vm.statsError)
    }

    @Test
    fun 목록이_나오는_순간_통계는_이미_로딩중이다() = test {
        // 태그 필터를 켠 채 목록이 먼저 오면 '결과 없음'이 잠깐 보이던 문제의 회귀 테스트
        val api = FakeKakaoApi(mapOf("" to listOf(page(0, 3))))
        val stats = FakeStats().apply { gate = CompletableDeferred() }
        val vm = vm(api, stats)

        vm.search("")
        advanceUntilIdle()

        assertFalse(vm.loading)
        assertEquals(3, vm.places.size)
        assertTrue(vm.statsLoading)

        stats.gate!!.complete(Unit)
        advanceUntilIdle()
        assertFalse(vm.statsLoading)
    }

    @Test
    fun 통계_새로고침이_실패하면_기존_값을_유지한다() = test {
        val api = FakeKakaoApi(mapOf("" to listOf(page(0, 2))))
        val old = mapOf("0" to PlaceStats(2, 9))
        val stats = FakeStats(Resource.Success(old))
        val vm = vm(api, stats)
        vm.search("")
        advanceUntilIdle()

        stats.result = Resource.Error("fail")
        vm.refreshStats()
        advanceUntilIdle()

        assertEquals(old, vm.placeStats)
        assertTrue(vm.statsError)
        assertFalse(vm.statsLoading)

        stats.result = Resource.Success(old)
        vm.refreshStats()
        advanceUntilIdle()
        assertFalse(vm.statsError)
    }

    @Test
    fun 목록이_비어있으면_통계를_부르지_않는다() = test {
        val api = FakeKakaoApi(mapOf("없는가게" to listOf(emptyList<Any>())))
        val stats = FakeStats()
        val vm = vm(api, stats)

        vm.search("없는가게")
        advanceUntilIdle()

        assertTrue(vm.places.isEmpty())
        assertTrue(stats.requested.isEmpty())
        assertFalse(vm.statsLoading)
        assertNull(vm.error)
    }
}
