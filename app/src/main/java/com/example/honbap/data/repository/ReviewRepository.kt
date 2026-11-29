package com.example.honbap.data.repository

import com.example.honbap.data.model.FeatureTag
import com.example.honbap.data.model.PlaceStats
import com.example.honbap.data.model.Review
import com.example.honbap.util.Resource
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

/** 목록 카드용 통계 조회. 검색 화면 ViewModel 테스트에서 Firestore 없이 가짜로 바꿔 끼우려고 분리 */
interface PlaceStatsSource {
    suspend fun getStatsFor(placeIds: List<String>): Resource<Map<String, PlaceStats>>
}

class ReviewRepository : PlaceStatsSource {
    private val db = FirebaseFirestore.getInstance()

    suspend fun getPlaceStats(placeId: String): Resource<PlaceStats> = safeCall {
        db.collection("places").document(placeId).get().await().toObject(PlaceStats::class.java) ?: PlaceStats()
    }

    /**
     * 목록 카드용으로 여러 장소의 통계를 한 번에 조회. 리뷰가 없는 장소는 결과에 없음
     * whereIn은 한 번에 30개까지라 나눠서 조회함
     */
    override suspend fun getStatsFor(placeIds: List<String>): Resource<Map<String, PlaceStats>> = safeCall {
        placeIds.distinct().chunked(30).flatMap { chunk ->
            db.collection("places")
                .whereIn(FieldPath.documentId(), chunk)
                .get().await()
                .documents
                .mapNotNull { doc -> doc.toObject(PlaceStats::class.java)?.let { doc.id to it } }
        }.toMap()
    }

    suspend fun getRecentReviews(placeId: String, limit: Long = 2): Resource<List<Review>> = safeCall {
        db.collection("places").document(placeId).collection("reviews")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(limit)
            .get().await()
            .toObjects(Review::class.java)
    }

    private suspend fun <T> safeCall(block: suspend () -> T): Resource<T> =
        try {
            Resource.Success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseFirestoreException) {
            val msg = when (e.code) {
                FirebaseFirestoreException.Code.PERMISSION_DENIED -> "읽기 권한이 없어요. 로그인 상태를 확인해주세요."
                FirebaseFirestoreException.Code.UNAVAILABLE -> "네트워크 연결을 확인해주세요."
                else -> "데이터를 불러오지 못했어요. (${e.code})"
            }
            Resource.Error(msg, e)
        } catch (e: Exception) {
            Resource.Error("알 수 없는 오류가 발생했어요.", e)
        }

    suspend fun saveReview(
        placeId: String,
        rating: Int,
        tags: Set<FeatureTag>,
        text: String
    ): Resource<Unit> {
        val user = FirebaseAuth.getInstance().currentUser
            ?: return Resource.Error("로그인이 필요해요.")
        val body = text.trim()
        if (rating !in 1..5) return Resource.Error("별점은 1~5점으로 남겨 주세요.")
        if (body.length > 50) return Resource.Error("한 줄 평은 50자까지 쓸 수 있어요.")

        return safeCall {
            val placeRef = db.collection("places").document(placeId)
            val reviewRef = placeRef.collection("reviews").document(user.uid)

            db.runTransaction { tx ->
                val old = tx.get(reviewRef).toObject(Review::class.java)
                val stats = tx.get(placeRef).toObject(PlaceStats::class.java) ?: PlaceStats()
                val updated = stats.applyReview(old, rating, tags)

                tx.set(
                    placeRef,
                    mapOf(
                        "reviewCount" to updated.reviewCount,
                        "ratingSum" to updated.ratingSum,
                        "tagCounts" to updated.tagCounts
                    )
                )
                tx.set(
                    reviewRef,
                    mapOf(
                        "authorName" to (user.displayName ?: "익명"),
                        "rating" to rating,
                        "tags" to tags.map { it.key },
                        "text" to body,
                        "createdAt" to (old?.createdAt ?: FieldValue.serverTimestamp()),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                null
            }.await()
            Unit
        }
    }
    suspend fun getMyReview(placeId: String): Resource<Review?> {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
            ?: return Resource.Error("로그인이 필요해요.")
        return safeCall {
            db.collection("places").document(placeId)
                .collection("reviews").document(uid)
                .get().await()
                .toObject(Review::class.java)
        }
    }
}