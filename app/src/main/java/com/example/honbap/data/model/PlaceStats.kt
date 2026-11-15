package com.example.honbap.data.model

data class PlaceStats(
    val reviewCount: Int = 0,
    val ratingSum: Int = 0,
    val tagCounts: Map<String, Int> = emptyMap()
) {
    fun average(): Double =
        if (reviewCount == 0) 0.0 else ratingSum.toDouble() / reviewCount

    fun topTags(): List<FeatureTag> =
        FeatureTag.entries
            .filter { (tagCounts[it.key] ?: 0) > 0}
            .sortedByDescending { tagCounts[it.key] ?: 0 }
            .take(3)

    fun applyReview(old: Review?, rating: Int, tags: Set<FeatureTag>): PlaceStats {
        val counts = tagCounts.toMutableMap()
        old?.tags?.forEach { counts[it] = (counts[it] ?: 0) - 1 }
        tags.forEach { counts[it.key] = (counts[it.key] ?: 0) + 1 }
        return PlaceStats(
            reviewCount = reviewCount + if (old == null) 1 else 0,
            ratingSum = ratingSum - (old?.rating ?: 0) + rating,
            tagCounts = counts.filterValues { it > 0 }
        )
    }
}
