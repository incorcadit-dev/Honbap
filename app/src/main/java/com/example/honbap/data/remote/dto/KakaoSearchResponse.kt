package com.example.honbap.data.remote.dto

import com.google.gson.annotations.SerializedName

data class KakaoSearchResponse(
    val meta: MetaDto,
    val documents: List<PlaceDto>
)

data class MetaDto(
    @SerializedName("total_count") val totalCount: Int,
    @SerializedName("pageable_count") val pageableCount: Int,
    @SerializedName("is_end") val isEnd: Boolean
)

data class PlaceDto(
    val id: String,
    @SerializedName("place_name") val placeName: String,
    @SerializedName("category_name") val categoryName: String,
    @SerializedName("category_group_code") val categoryGroupCode: String,
    val phone: String,
    @SerializedName("address_name") val addressName: String,
    @SerializedName("road_address_name") val roadAddressName: String,
    val x: String,              // 경도 longitude
    val y: String,              // 위도 latitude
    @SerializedName("place_url") val placeUrl: String,
    val distance: String
)