package com.example.honbap.data.remote

import com.example.honbap.data.remote.dto.KakaoSearchResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface KakaoLocalApi {

    @GET("v2/local/search/keyword.json")
    suspend fun searchKeyword(
        @Query("query") query: String,
        @Query("category_group_code") categoryGroupCode: String = CATEGORY_RESTAURANT,
        @Query("x") longitude: String? = null,
        @Query("y") latitude: String? = null,
        @Query("radius") radius: Int? = null,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 15,
        @Query("sort") sort: String = SORT_ACCURACY
    ): KakaoSearchResponse

    @GET("v2/local/search/category.json")
    suspend fun searchCategory(
        @Query("category_group_code") categoryGroupCode: String = CATEGORY_RESTAURANT,
        @Query("x") longitude: String,
        @Query("y") latitude: String,
        @Query("radius") radius: Int = 2000,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 15,
        @Query("sort") sort: String = SORT_DISTANCE
    ): KakaoSearchResponse

    companion object {
        const val BASE_URL = "https://dapi.kakao.com/"
        const val CATEGORY_RESTAURANT = "FD6"   // 음식점 한정
        const val SORT_ACCURACY = "accuracy"
        const val SORT_DISTANCE = "distance"
    }
}