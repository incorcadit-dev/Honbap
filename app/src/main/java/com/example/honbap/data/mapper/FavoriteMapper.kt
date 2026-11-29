package com.example.honbap.data.mapper

import com.example.honbap.data.model.Place

/**
 * 저장한 장소는 users/{uid}/favorites/{placeId} 문서에 Place 필드를 그대로 복사해 둠
 * → 저장 화면에서 카카오 API를 다시 부르지 않고 바로 목록을 그릴 수 있음
 * Place에는 기본 생성자가 없어서 toObject 대신 직접 변환
 */
fun Place.toFavoriteMap(): Map<String, Any> = mapOf(
    "name" to name,
    "category" to category,
    "phone" to phone,
    "address" to address,
    "roadAddress" to roadAddress,
    "lat" to lat,
    "lng" to lng,
    "placeUrl" to placeUrl,
    "distance" to distance
)

/** 필드가 빠졌거나 타입이 달라도 앱이 죽지 않게 기본값을 씀. 이름이 없으면 보여줄 수 없어서 null */
fun favoriteToPlace(id: String, data: Map<String, Any?>): Place? {
    fun str(key: String) = data[key] as? String ?: ""
    fun num(key: String) = (data[key] as? Number)?.toDouble() ?: 0.0
    val name = str("name").ifBlank { return null }
    return Place(
        id = id,
        name = name,
        category = str("category"),
        phone = str("phone"),
        address = str("address"),
        roadAddress = str("roadAddress"),
        lat = num("lat"),
        lng = num("lng"),
        placeUrl = str("placeUrl"),
        distance = str("distance")
    )
}
