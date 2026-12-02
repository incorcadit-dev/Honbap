package com.example.honbap.data.repository

import com.example.honbap.data.mapper.toPlaceList
import com.example.honbap.data.model.Place
import com.example.honbap.data.remote.KakaoLocalApi
import com.example.honbap.data.remote.RetrofitClient
import com.example.honbap.util.Constants
import com.example.honbap.util.Resource
import kotlinx.coroutines.CoroutineDispatcher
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

/** api, io는 테스트에서 가짜로 바꿔 끼우기 위한 것. 앱에서는 기본값을 씀 */
class PlaceRepository(
    private val api: KakaoLocalApi = RetrofitClient.api,
    private val io: CoroutineDispatcher = Dispatchers.IO
) {

    /**
     * 숭실대 주변 음식점 전체 조회 (거리순)
     * @param page 1~3 (한 페이지 15건, 최대 45건)
     */
    suspend fun getNearbyPlaces(page: Int = 1): Resource<List<Place>> = safeApiCall {
        api.searchCategory(
            longitude = Constants.DEFAULT_LONGITUDE,
            latitude = Constants.DEFAULT_LATITUDE,
            radius = Constants.DEFAULT_RADIUS,
            page = page
        ).documents.toPlaceList()
    }

    /**
     * 키워드로 음식점 검색 (거리순)
     * @param keyword "한식", "파스타" 등
     */
    suspend fun searchPlaces(keyword: String, page: Int = 1): Resource<List<Place>> = safeApiCall {
        api.searchKeyword(
            query = keyword,
            longitude = Constants.DEFAULT_LONGITUDE,
            latitude = Constants.DEFAULT_LATITUDE,
            radius = Constants.DEFAULT_RADIUS,
            sort = KakaoLocalApi.SORT_DISTANCE,
            page = page
        ).documents.toPlaceList()
    }

    /** API 호출 공통 예외 처리 */
    private suspend fun <T> safeApiCall(block: suspend () -> T): Resource<T> =
        withContext(io) {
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
}