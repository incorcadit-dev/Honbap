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

/**
 * 카드에 보여줄 짧은 카테고리 ("음식점 > 일식 > 라멘" → "라멘")
 * 체인점은 마지막 단계가 브랜드명이라("음식점 > 치킨 > BHC치킨") 상호명이 그걸로 시작하면 한 단계 위를 씀
 */
fun Place.shortCategory(): String {
    val parts = category.split(" > ").filter { it.isNotBlank() }
    val last = parts.lastOrNull() ?: return ""
    return if (parts.size > 2 && name.startsWith(last)) parts[parts.size - 2] else last
}
/** "라멘 · 350m" 형태. 카테고리나 거리가 비어 있으면 해당 부분과 구분점을 생략 */
fun Place.categoryAndDistance(): String =
    listOf(shortCategory(), distance.takeIf { it.isNotBlank() }?.let { "${it}m" }.orEmpty())
        .filter { it.isNotBlank() }
        .joinToString(" · ")
