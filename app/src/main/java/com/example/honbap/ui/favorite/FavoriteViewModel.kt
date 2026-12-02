package com.example.honbap.ui.favorite

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.honbap.data.model.Place
import com.example.honbap.data.model.PlaceStats
import com.example.honbap.data.repository.FavoriteRepository
import com.example.honbap.data.repository.FavoriteSource
import com.example.honbap.data.repository.PlaceStatsSource
import com.example.honbap.data.repository.ReviewRepository
import com.example.honbap.util.Resource
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * 저장한 장소 목록과 저장/해제.
 * 저장 화면과 상세 화면의 북마크 버튼에서 같이 씀
 */
class FavoriteViewModel(
    private val favoriteSource: FavoriteSource = FavoriteRepository(),
    private val statsSource: PlaceStatsSource = ReviewRepository()
) : ViewModel() {

    /** 최근에 저장한 순서 */
    var places by mutableStateOf<List<Place>>(emptyList())
        private set

    /** 처음 불러오기 전에는 true. 다시 불러올 때는 기존 목록을 그대로 보여줌 */
    var loading by mutableStateOf(true)
        private set

    /** 목록을 불러오지 못했을 때의 메시지 */
    var error by mutableStateOf<String?>(null)
        private set

    /** 저장/해제가 실패했을 때 한 번 보여줄 메시지. 보여준 뒤 [messageShown] 호출 */
    var message by mutableStateOf<String?>(null)
        private set

    var placeStats by mutableStateOf<Map<String, PlaceStats>>(emptyMap())
        private set

    var statsKnownIds by mutableStateOf<Set<String>>(emptySet())
        private set

    /** 서버 응답을 기다리는 장소 ID. 연타로 저장/해제가 꼬이지 않게 막음 */
    private val pending = mutableSetOf<String>()
    private var loadJob: Job? = null

    fun isSaved(placeId: String): Boolean = places.any { it.id == placeId }

    /** 화면에 들어올 때마다 호출. 실패하면 기존 목록 유지 */
    fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            when (val result = favoriteSource.getFavorites()) {
                is Resource.Success -> {
                    places = result.data
                    error = null
                    loadStats()
                }
                is Resource.Error -> error = result.message
            }
            loading = false
        }
    }

    /**
     * 저장돼 있으면 해제, 아니면 저장.
     * 화면은 바로 바뀌고(낙관적 업데이트), 실패하면 원래대로 되돌리고 메시지를 띄움
     */
    fun toggle(place: Place) {
        if (!pending.add(place.id)) return
        // 불러오는 중에 토글하면 오래된 목록으로 덮어쓰지 않게 취소
        loadJob?.cancel()
        loading = false
        val wasSaved = isSaved(place.id)
        val before = places
        places = if (wasSaved) places.filterNot { it.id == place.id } else listOf(place) + places

        viewModelScope.launch {
            val result = if (wasSaved) favoriteSource.removeFavorite(place.id)
            else favoriteSource.addFavorite(place)
            if (result is Resource.Error) {
                // 그 사이 다른 장소가 바뀌었을 수 있어서 이 장소만 되돌림
                places = if (wasSaved) {
                    val index = before.indexOfFirst { it.id == place.id }
                    places.toMutableList().apply { add(index.coerceAtMost(size), place) }
                } else {
                    places.filterNot { it.id == place.id }
                }
                message = result.message
            }
            pending.remove(place.id)
        }
    }

    /** 저장 화면의 삭제 버튼용. 이미 목록에 없으면 아무것도 안 함 (toggle처럼 다시 저장되지 않게) */
    fun remove(place: Place) {
        if (isSaved(place.id)) toggle(place)
    }

    fun messageShown() {
        message = null
    }

    private suspend fun loadStats() {
        val ids = places.map { it.id }
        if (ids.isEmpty()) return
        val result = statsSource.getStatsFor(ids)
        if (result is Resource.Success) {
            placeStats = result.data
            statsKnownIds = ids.toSet()
        }
    }
}
