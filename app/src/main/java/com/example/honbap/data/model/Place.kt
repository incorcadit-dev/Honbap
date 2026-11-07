package com.example.honbap.data.model

data class Place(
    val id: String,          // 카카오 장소 ID (기본키)
    val name: String,        // 상호명
    val category: String,    // "음식점 > 양식 > 이탈리안"
    val phone: String,       // 전화번호 (없으면 "")
    val address: String,     // 지번 주소
    val roadAddress: String, // 도로명 주소
    val lat: Double,         // 위도
    val lng: Double,         // 경도
    val placeUrl: String,    // 카카오맵 링크
    val distance: String     // 숭실대로부터 거리(m)
)