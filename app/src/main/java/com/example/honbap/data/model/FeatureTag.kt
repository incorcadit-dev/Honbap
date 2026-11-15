package com.example.honbap.data.model

import androidx.annotation.DrawableRes
import com.example.honbap.R

enum class FeatureTag(
    val key: String,
    val label: String,
    @DrawableRes val iconRes: Int
) {
    KIOSK("kiosk", "키오스크 주문", R.drawable.ic_kiosk),
    BAR_SEAT("bar_seat", "바 좌석", R.drawable.ic_seat),
    NO_TALK("no_talk","말 없이 주문", R.drawable.ic_no_talk),
    SOLO_MENU("solo_menu", "1인 메뉴", R.drawable.ic_solo),
    FAST("fast", "빠른 제공", R.drawable.ic_bolt),
    QUIET("quiet", "조용한 분위기", R.drawable.ic_moon);

    companion object {
        fun fromKey(key: String): FeatureTag? = entries.firstOrNull { it.key == key }
    }
}
