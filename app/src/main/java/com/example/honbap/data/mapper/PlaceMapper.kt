package com.example.honbap.data.mapper

import com.example.honbap.data.model.PlaceEntity
import com.example.honbap.data.remote.dto.PlaceDto

fun PlaceDto.toEntity(keyword: String): PlaceEntity = PlaceEntity(
    id = id,
    name = placeName,
    category = categoryName,
    phone = phone,
    address = addressName,
    roadAddress = roadAddressName,
    lat = y.toDoubleOrNull() ?: 0.0,    // y가 위도
    lng = x.toDoubleOrNull() ?: 0.0,    // x가 경도
    placeUrl = placeUrl,
    keyword = keyword,
    cachedAt = System.currentTimeMillis()
)

fun List<PlaceDto>.toEntityList(keyword: String): List<PlaceEntity> =
    map { it.toEntity(keyword) }