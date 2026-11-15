package com.example.honbap.util

fun timeAgo(thenMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
    val minutes = (nowMillis - thenMillis) / 60_000
    return when {
        minutes < 1 -> "방금 전"
        minutes < 60 -> "${minutes}분 전"
        minutes < 60 * 24 -> "${minutes / 60}시간 전"
        minutes < 60 * 24 * 30 -> "${minutes / (60 * 24)}일 전"
        else -> "${minutes / (60 * 24 * 30)}개월 전"
    }
}