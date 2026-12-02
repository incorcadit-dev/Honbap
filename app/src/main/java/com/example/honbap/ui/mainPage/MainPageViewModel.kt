package com.example.honbap.ui.mainPage

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.honbap.data.model.Place
import com.example.honbap.data.model.PlaceStats
import com.example.honbap.data.repository.PlaceRepository
import com.example.honbap.data.repository.ReviewRepository
import com.example.honbap.util.Resource
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.IOException

/**
 * 검색 화면의 목록 상태.
 * 화면(컴포지션)이 아니라 백스택 항목에 붙어 있어서 상세 화면에 다녀와도 목록이 남아 있음
 * → 돌아올 때마다 카카오 API를 다시 부르지 않고, 오프라인이어도 보던 목록이 유지됨
 */
class MainPageViewModel(
    private val placeRepository: PlaceRepository = PlaceRepository(),
    private val reviewRepository: ReviewRepository = ReviewRepository()
) : ViewModel() {

    var places by mutableStateOf<List<Place>>(emptyList())
        private set

    /** 장소 ID -> 리뷰 통계, 리뷰가 없는 장소는 없음 */
    var placeStats by mutableStateOf<Map<String, PlaceStats>>(emptyMap())
        private set

    var loading by mutableStateOf(true)
        private set

    /** 통계 요청이 성공해서 결과를 알고 있는 장소 ID (리뷰가 없어 placeStats에 없는 곳도 포함) */
    var statsKnownIds by mutableStateOf<Set<String>>(emptySet())
        private set

    /** 별점/태그를 불러오는 중. 태그 필터는 이 값이 있어야 거를 수 있음 */
    var statsLoading by mutableStateOf(false)
        private set

    /** 마지막 별점/태그 요청이 실패했으면 true */
    var statsError by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    /** 받은 페이지가 하나도 없이 네트워크 오류가 났을 때만 true (오류 화면 표시용) */
    var networkError by mutableStateOf(false)
        private set

    // 마지막으로 불러온(또는 불러오는 중인) 검색어, null이면 아직 한 번도 안 불러옴
    private var loadedQuery: String? = null
    private var searchJob: Job? = null
    private var statsJob: Job? = null

    /**
     * 검색어로 목록을 불러옴. 같은 검색어를 이미 불러왔으면 아무것도 안 함
     * 입력 중에는 0.4초 기다렸다가 호출하고, 새 검색어가 오면 이전 호출은 취소됨
     */
// 상태 추가
    private var page = 1
    var isEnd by mutableStateOf(false)
        private set
    var loadingMore by mutableStateOf(false)
        private set

    fun search(query: String, force: Boolean = false) {
        val q = query.trim()
        if (!force && q == loadedQuery && !networkError) return

        loadedQuery = q
        searchJob?.cancel()
        loading = true
        error = null
        networkError = false
        page = 1
        isEnd = false

        searchJob = viewModelScope.launch {
            if (q.isNotEmpty()) delay(400)

            val result = if (q.isEmpty()) placeRepository.getNearbyPlaces(1)
            else placeRepository.searchPlaces(q, 1)

            when (result) {
                is Resource.Success -> {
                    places = result.data
                    if (result.data.size < 15) isEnd = true
                }
                is Resource.Error -> {
                    error = result.message
                    networkError = result.throwable is IOException
                    places = emptyList()
                }
            }
            refreshStats()
            loading = false
        }
    }

    fun loadMore() {
        if (isEnd || loading || loadingMore) return

        viewModelScope.launch {
            loadingMore = true
            val next = page + 1
            val q = loadedQuery ?: return@launch

            val result = if (q.isEmpty()) placeRepository.getNearbyPlaces(next)
            else placeRepository.searchPlaces(q, next)

            when (result) {
                is Resource.Success -> {
                    if (result.data.isEmpty()) {
                        isEnd = true
                    } else {
                        places = (places + result.data).distinctBy { it.id }
                        page = next
                        if (result.data.size < 15) isEnd = true
                    }
                    refreshStats()
                }
                is Resource.Error -> error = result.message
            }
            loadingMore = false
        }
    }

    /** 다시 시도 버튼, 연결 복구 시 사용 */
    fun retry(query: String) = search(query, force = true)

    /**
     * 카드에 보여줄 별점/태그만 다시 불러옴 (Firestore만 호출, 카카오 API는 안 부름)
     * 리뷰를 쓰고 돌아왔을 때 바로 반영되도록 화면에 들어올 때마다 호출. 실패하면 기존 값 유지
     */
    fun refreshStats() {
        val ids = places.map { it.id }
        statsJob?.cancel()
        if (ids.isEmpty()) {
            statsLoading = false
            return
        }
        statsLoading = true
        statsJob = viewModelScope.launch {
            val result = reviewRepository.getStatsFor(ids)
            if (result is Resource.Success) {
                placeStats = result.data
                statsKnownIds = ids.toSet()
            }
            statsError = result !is Resource.Success
            statsLoading = false
        }
    }
}
