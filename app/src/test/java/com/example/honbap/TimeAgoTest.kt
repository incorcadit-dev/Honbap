package com.example.honbap

import com.example.honbap.util.timeAgo
import org.junit.Assert.assertEquals
import org.junit.Test

class TimeAgoTest {
    private val now = 1_000_000_000_000L
    private val min = 60_000L

    @Test
    fun 구간별_표시() {
        assertEquals("방금 전", timeAgo(now - 30_000, now))
        assertEquals("5분 전", timeAgo(now - 5 * min, now))
        assertEquals("3시간 전", timeAgo(now - 3 * 60 * min, now))
        assertEquals("2일 전", timeAgo(now - 2 * 24 * 60 * min, now))
        assertEquals("2개월 전", timeAgo(now - 65 * 24 * 60 * min, now))
    }

    @Test
    fun 미래시각은_방금전() {
        assertEquals("방금 전", timeAgo(now + 10 * min, now))
    }
}