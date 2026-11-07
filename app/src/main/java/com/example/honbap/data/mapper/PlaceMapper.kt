package com.example.honbap.data.mapper

import com.example.honbap.data.model.Place
import com.example.honbap.data.remote.dto.PlaceDto

fun PlaceDto.toPlace(): Place = Place(
    id = id,
    name = placeName,
    category = categoryName,
    phone = phone,
    address = addressName,
    roadAddress = roadAddressName,
    lat = y.toDoubleOrNull() ?: 0.0,    // y가 위도
    lng = x.toDoubleOrNull() ?: 0.0,    // x가 경도
    placeUrl = placeUrl,
    distance = distance
)

fun List<PlaceDto>.toPlaceList(): List<Place> =
    map { it.toPlace() }