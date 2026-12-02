package com.example.honbap

import com.example.honbap.data.model.Place
import com.example.honbap.data.model.PlaceStats
import com.example.honbap.data.repository.FavoriteSource
import com.example.honbap.ui.favorite.FavoriteViewModel
import com.example.honbap.util.Resource
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** 저장 목록을 메모리에 들고 있는 가짜. gate를 주면 complete될 때까지 응답을 미룸 */
class FakeFavorites(initial: List<Place> = emptyList()) : FavoriteSource {
    val saved = initial.toMutableList()
    var failWith: String? = null
    var gate: CompletableDeferred<Unit>? = null
    var getCalls = 0
    val added = mutableListOf<String>()
    val removed = mutableListOf<String>()

    override suspend fun getFavorites(): Resource<List<Place>> {
        getCalls++
        gate?.await()
        return failWith?.let { Resource.Error(it) } ?: Resource.Success(saved.toList())
    }

    override suspend fun addFavorite(place: Place): Resource<Unit> {
        added += place.id
        gate?.await()
        failWith?.let { return Resource.Error(it) }
        saved.add(0, place)
        return Resource.Success(Unit)
    }

    override suspend fun removeFavorite(placeId: String): Resource<Unit> {
        removed += placeId
        gate?.await()
        failWith?.let { return Resource.Error(it) }
        saved.removeAll { it.id == placeId }
        return Resource.Success(Unit)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class FavoriteViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun test(block: suspend TestScope.() -> Unit) = runTest(dispatcher) { block() }

    private fun place(id: String) = Place(id, "가게$id", "음식점 > 한식", "", "", "", 37.0, 127.0, "", "100")

    private fun ids(vm: FavoriteViewModel) = vm.places.map { it.id }

    @Test
    fun 불러오기_전에는_로딩_중이고_불러오면_목록이_채워진다() = test {
        val vm = FavoriteViewModel(FakeFavorites(listOf(place("a"), place("b"))), FakeStats())
        assertTrue(vm.loading)

        vm.load()
        advanceUntilIdle()

        assertFalse(vm.loading)
        assertEquals(listOf("a", "b"), ids(vm))
        assertNull(vm.error)
    }

    @Test
    fun 불러오기에_실패하면_오류를_보여주고_기존_목록은_유지한다() = test {
        val source = FakeFavorites(listOf(place("a")))
        val vm = FavoriteViewModel(source, FakeStats())
        vm.load()
        advanceUntilIdle()

        source.failWith = "네트워크 연결을 확인해주세요."
        vm.load()
        advanceUntilIdle()

        assertEquals("네트워크 연결을 확인해주세요.", vm.error)
        assertEquals(listOf("a"), ids(vm))
        assertFalse(vm.loading)
    }

    @Test
    fun 다시_불러와서_성공하면_오류가_사라진다() = test {
        val source = FakeFavorites(listOf(place("a"))).apply { failWith = "실패" }
        val vm = FavoriteViewModel(source, FakeStats())
        vm.load()
        advanceUntilIdle()
        assertEquals("실패", vm.error)

        source.failWith = null
        vm.load()
        advanceUntilIdle()

        assertNull(vm.error)
        assertEquals(listOf("a"), ids(vm))
    }

    @Test
    fun 저장하면_응답_전에_바로_맨_앞에_추가된다() = test {
        val source = FakeFavorites(listOf(place("a")))
        val vm = FavoriteViewModel(source, FakeStats())
        vm.load()
        advanceUntilIdle()

        source.gate = CompletableDeferred()
        vm.toggle(place("b"))

        assertTrue(vm.isSaved("b"))
        assertEquals(listOf("b", "a"), ids(vm))

        source.gate!!.complete(Unit)
        advanceUntilIdle()
        assertEquals(listOf("b"), source.added)
        assertTrue(vm.isSaved("b"))
        assertNull(vm.message)
    }

    @Test
    fun 저장된_장소를_토글하면_해제된다() = test {
        val source = FakeFavorites(listOf(place("a"), place("b")))
        val vm = FavoriteViewModel(source, FakeStats())
        vm.load()
        advanceUntilIdle()

        vm.toggle(place("a"))
        advanceUntilIdle()

        assertFalse(vm.isSaved("a"))
        assertEquals(listOf("b"), ids(vm))
        assertEquals(listOf("a"), source.removed)
    }

    @Test
    fun 저장에_실패하면_되돌리고_메시지를_띄운다() = test {
        val source = FakeFavorites().apply { failWith = "로그인이 필요해요." }
        val vm = FavoriteViewModel(source, FakeStats())

        vm.toggle(place("a"))
        assertTrue(vm.isSaved("a"))
        advanceUntilIdle()

        assertFalse(vm.isSaved("a"))
        assertEquals("로그인이 필요해요.", vm.message)

        vm.messageShown()
        assertNull(vm.message)
    }

    @Test
    fun 해제에_실패하면_원래_자리로_되돌린다() = test {
        val source = FakeFavorites(listOf(place("a"), place("b"), place("c")))
        val vm = FavoriteViewModel(source, FakeStats())
        vm.load()
        advanceUntilIdle()

        source.failWith = "실패"
        vm.toggle(place("b"))
        assertEquals(listOf("a", "c"), ids(vm))
        advanceUntilIdle()

        assertEquals(listOf("a", "b", "c"), ids(vm))
        assertEquals("실패", vm.message)
    }

    @Test
    fun 응답을_기다리는_동안_다시_누르면_무시한다() = test {
        val source = FakeFavorites()
        val vm = FavoriteViewModel(source, FakeStats())
        source.gate = CompletableDeferred()

        vm.toggle(place("a"))
        runCurrent()
        vm.toggle(place("a"))
        vm.toggle(place("a"))

        source.gate!!.complete(Unit)
        advanceUntilIdle()

        assertEquals(listOf("a"), source.added)
        assertTrue(source.removed.isEmpty())
        assertTrue(vm.isSaved("a"))
    }

    @Test
    fun 응답이_오면_같은_장소를_다시_토글할_수_있다() = test {
        val source = FakeFavorites()
        val vm = FavoriteViewModel(source, FakeStats())

        vm.toggle(place("a"))
        advanceUntilIdle()
        vm.toggle(place("a"))
        advanceUntilIdle()

        assertFalse(vm.isSaved("a"))
        assertEquals(listOf("a"), source.added)
        assertEquals(listOf("a"), source.removed)
    }

    @Test
    fun 다른_장소는_응답을_기다리지_않고_토글된다() = test {
        val source = FakeFavorites()
        val vm = FavoriteViewModel(source, FakeStats())
        source.gate = CompletableDeferred()

        vm.toggle(place("a"))
        vm.toggle(place("b"))

        assertEquals(listOf("b", "a"), ids(vm))
        source.gate!!.complete(Unit)
        advanceUntilIdle()
        assertEquals(setOf("a", "b"), source.added.toSet())
    }

    @Test
    fun 불러오는_중에_저장하면_오래된_목록으로_덮어쓰지_않는다() = test {
        val source = FakeFavorites()
        val vm = FavoriteViewModel(source, FakeStats())
        source.gate = CompletableDeferred()

        vm.load()
        runCurrent()
        vm.toggle(place("a"))
        source.gate!!.complete(Unit)
        advanceUntilIdle()

        assertTrue(vm.isSaved("a"))
        assertFalse(vm.loading)
    }

    @Test
    fun 목록을_불러오면_별점도_함께_불러온다() = test {
        val stats = FakeStats(Resource.Success(mapOf("a" to PlaceStats(2, 9))))
        val vm = FavoriteViewModel(FakeFavorites(listOf(place("a"), place("b"))), stats)

        vm.load()
        advanceUntilIdle()

        assertEquals(listOf(listOf("a", "b")), stats.requested)
        assertEquals(PlaceStats(2, 9), vm.placeStats["a"])
        // b는 리뷰가 없다는 걸 알고 있음
        assertEquals(setOf("a", "b"), vm.statsKnownIds)
    }

    @Test
    fun 별점을_못_불러오면_모르는_상태로_둔다() = test {
        val stats = FakeStats(Resource.Error("실패"))
        val vm = FavoriteViewModel(FakeFavorites(listOf(place("a"))), stats)

        vm.load()
        advanceUntilIdle()

        assertTrue(vm.statsKnownIds.isEmpty())
        assertEquals(listOf("a"), ids(vm))
        assertNull(vm.error)
    }

    @Test
    fun 저장한_곳이_없으면_별점을_요청하지_않는다() = test {
        val stats = FakeStats()
        val vm = FavoriteViewModel(FakeFavorites(), stats)

        vm.load()
        advanceUntilIdle()

        assertTrue(stats.requested.isEmpty())
        assertTrue(vm.places.isEmpty())
        assertFalse(vm.loading)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class FavoriteViewModelRemoveTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun place(id: String) = Place(id, "가게$id", "음식점 > 한식", "", "", "", 37.0, 127.0, "", "100")

    @Test
    fun remove는_저장된_장소를_지운다() = runTest(dispatcher) {
        val source = FakeFavorites(listOf(place("a"), place("b")))
        val vm = FavoriteViewModel(source, FakeStats())
        vm.load()
        advanceUntilIdle()

        vm.remove(place("a"))
        advanceUntilIdle()

        assertEquals(listOf("b"), vm.places.map { it.id })
        assertEquals(listOf("a"), source.removed)
    }

    @Test
    fun remove는_목록에_없는_장소를_다시_저장하지_않는다() = runTest(dispatcher) {
        val source = FakeFavorites()
        val vm = FavoriteViewModel(source, FakeStats())

        vm.remove(place("a"))
        advanceUntilIdle()

        assertFalse(vm.isSaved("a"))
        assertTrue(source.added.isEmpty())
        assertTrue(source.removed.isEmpty())
    }

    @Test
    fun remove를_연타해도_한_번만_지운다() = runTest(dispatcher) {
        val source = FakeFavorites(listOf(place("a")))
        val vm = FavoriteViewModel(source, FakeStats())
        vm.load()
        advanceUntilIdle()
        source.gate = CompletableDeferred()

        vm.remove(place("a"))
        vm.remove(place("a"))
        source.gate!!.complete(Unit)
        advanceUntilIdle()

        assertEquals(listOf("a"), source.removed)
        assertTrue(source.added.isEmpty())
    }
}
