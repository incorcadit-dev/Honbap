package com.example.honbap

import com.example.honbap.data.model.PlaceStats
import com.example.honbap.data.remote.KakaoLocalApi
import com.example.honbap.data.remote.dto.KakaoSearchResponse
import com.example.honbap.data.remote.dto.MetaDto
import com.example.honbap.data.remote.dto.PlaceDto
import com.example.honbap.data.repository.PlaceStatsSource
import com.example.honbap.util.Resource
import kotlinx.coroutines.CompletableDeferred
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response

fun placeDto(id: String, name: String = "가게$id", distance: String = "100") = PlaceDto(
    id = id,
    placeName = name,
    categoryName = "음식점 > 일식 > 라멘",
    categoryGroupCode = "FD6",
    phone = "",
    addressName = "서울 동작구 상도동",
    roadAddressName = "서울 동작구 상도로 369",
    x = "126.9572",
    y = "37.4963",
    placeUrl = "http://place.map.kakao.com/$id",
    distance = distance
)

fun httpError(code: Int) = HttpException(Response.error<Any>(code, "".toResponseBody()))

/** 카카오 API 가짜. pages[검색어]의 n번째 원소가 n+1페이지 응답(문서 목록 또는 던질 예외) */
class FakeKakaoApi(private val pages: Map<String, List<Any>>) : KakaoLocalApi {
    data class Call(val query: String?, val page: Int, val sort: String, val radius: Int?, val x: String?, val y: String?)

    val calls = mutableListOf<Call>()

    private fun respond(key: String, page: Int): KakaoSearchResponse {
        val p = pages[key].orEmpty().getOrNull(page - 1) ?: emptyList<PlaceDto>()
        if (p is Throwable) throw p
        @Suppress("UNCHECKED_CAST")
        val docs = p as List<PlaceDto>
        return KakaoSearchResponse(MetaDto(docs.size, docs.size, true), docs)
    }

    override suspend fun searchKeyword(
        query: String, categoryGroupCode: String, longitude: String?, latitude: String?,
        radius: Int?, page: Int, size: Int, sort: String
    ): KakaoSearchResponse {
        calls += Call(query, page, sort, radius, longitude, latitude)
        return respond(query, page)
    }

    override suspend fun searchCategory(
        categoryGroupCode: String, longitude: String, latitude: String,
        radius: Int, page: Int, size: Int, sort: String
    ): KakaoSearchResponse {
        calls += Call(null, page, sort, radius, longitude, latitude)
        return respond("", page)
    }
}

/** 통계 가짜. gate를 주면 complete될 때까지 응답을 미룸 (로딩 중 상태 확인용) */
class FakeStats(
    var result: Resource<Map<String, PlaceStats>> = Resource.Success(emptyMap())
) : PlaceStatsSource {
    var gate: CompletableDeferred<Unit>? = null
    val requested = mutableListOf<List<String>>()

    override suspend fun getStatsFor(placeIds: List<String>): Resource<Map<String, PlaceStats>> {
        requested += placeIds
        gate?.await()
        return result
    }
}
