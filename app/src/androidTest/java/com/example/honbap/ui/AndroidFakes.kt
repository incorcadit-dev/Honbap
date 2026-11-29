package com.example.honbap.ui

import com.example.honbap.data.model.PlaceStats
import com.example.honbap.data.remote.KakaoLocalApi
import com.example.honbap.data.remote.dto.KakaoSearchResponse
import com.example.honbap.data.remote.dto.MetaDto
import com.example.honbap.data.remote.dto.PlaceDto
import com.example.honbap.data.repository.PlaceStatsSource
import com.example.honbap.util.Resource

fun androidPlaceDto(id: String, name: String = "가게$id") = PlaceDto(
    id = id, placeName = name, categoryName = "음식점 > 일식 > 라멘", categoryGroupCode = "FD6",
    phone = "", addressName = "서울 동작구 상도동", roadAddressName = "서울 동작구 상도로 369",
    x = "126.9572", y = "37.4963", placeUrl = "", distance = "${100 + id.length * 50}"
)

/** pages[n]이 n+1페이지 응답(문서 목록 또는 던질 예외). 검색어와 상관없이 같은 응답 */
class AndroidFakeKakaoApi(private val pages: List<Any>) : KakaoLocalApi {
    private fun respond(page: Int): KakaoSearchResponse {
        val p = pages.getOrNull(page - 1) ?: emptyList<PlaceDto>()
        if (p is Throwable) throw p
        @Suppress("UNCHECKED_CAST") val docs = p as List<PlaceDto>
        return KakaoSearchResponse(MetaDto(docs.size, docs.size, true), docs)
    }

    override suspend fun searchKeyword(
        query: String, categoryGroupCode: String, longitude: String?, latitude: String?,
        radius: Int?, page: Int, size: Int, sort: String
    ) = respond(page)

    override suspend fun searchCategory(
        categoryGroupCode: String, longitude: String, latitude: String,
        radius: Int, page: Int, size: Int, sort: String
    ) = respond(page)
}

class AndroidFakeStats(private val stats: Map<String, PlaceStats>) : PlaceStatsSource {
    override suspend fun getStatsFor(placeIds: List<String>) = Resource.Success(stats.filterKeys { it in placeIds })
}
