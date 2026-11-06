package com.example.honbap.data.repository

import com.example.honbap.data.mapper.toEntityList
import com.example.honbap.data.model.PlaceEntity
import com.example.honbap.data.remote.RetrofitClient
import com.example.honbap.util.Constants
import com.example.honbap.util.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

//사용법
//val repository = PlaceRepository()
//val result = repository.getNearbyPlaces()   //이건 숭실대 2km 음식점 정보
//val result = repository.searchPlaces("keyword") // keyword 검색, 카테고리용
//val places = result.data //성공하면 여기에 데이터가 들어감
//result.message //실패하면 여기에 메시지가 들어감
//val place = places[0] // 데이터 하나 가져옴
//place.id //이런식을 데이터를 사용하면 됨
//id,name,category,phone,address,roadAddress,lat,lng,placeUrl,keyword,cachedAt

class PlaceRepository {

    private val api = RetrofitClient.api // room api 넣으면 완성

    /**
     * 키워드로 음식점 검색
     * TODO: Room 연결 후 캐시 우선 조회 추가
     */
    suspend fun searchPlaces(
        keyword: String,
        page: Int = 1
    ): Resource<List<PlaceEntity>> = safeApiCall {
        val response = api.searchKeyword(
            query = keyword,
            longitude = Constants.DEFAULT_LONGITUDE,
            latitude = Constants.DEFAULT_LATITUDE,
            radius = Constants.DEFAULT_RADIUS,
            page = page
        )
        response.documents.toEntityList(keyword)
    }

    /**
     * 주변 음식점 전체 조회
     * TODO: Room 연결 후 캐시 우선 조회 추가
     */
    suspend fun getNearbyPlaces(
        page: Int = 1
    ): Resource<List<PlaceEntity>> = safeApiCall {
        val response = api.searchCategory(
            longitude = Constants.DEFAULT_LONGITUDE,
            latitude = Constants.DEFAULT_LATITUDE,
            radius = Constants.DEFAULT_RADIUS,
            page = page
        )
        response.documents.toEntityList(NEARBY_KEYWORD)
    }

    /**
     * API 호출 공통 예외 처리
     */
    private suspend fun <T> safeApiCall(
        block: suspend () -> T
    ): Resource<T> = withContext(Dispatchers.IO) {
        try {
            Resource.Success(block())
        } catch (e: HttpException) {
            val msg = when (e.code()) {
                400 -> "잘못된 요청입니다."
                401 -> "API 키가 올바르지 않습니다."
                403 -> "API 사용 권한이 없습니다."
                429 -> "요청 한도를 초과했습니다. 잠시 후 다시 시도해 주세요."
                else -> "서버 오류가 발생했습니다. (${e.code()})"
            }
            Resource.Error(msg, e)
        } catch (e: IOException) {
            Resource.Error("네트워크 연결을 확인해 주세요.", e)
        } catch (e: Exception) {
            Resource.Error("알 수 없는 오류가 발생했습니다.", e)
        }
    }

    companion object {
        private const val NEARBY_KEYWORD = "__nearby__"   // 주변 검색 캐시 구분용
    }
}