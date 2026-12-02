package com.example.honbap.data.repository

import com.example.honbap.data.mapper.favoriteToPlace
import com.example.honbap.data.mapper.toFavoriteMap
import com.example.honbap.data.model.Place
import com.example.honbap.util.Resource
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

/** 저장한 장소. ViewModel 테스트에서 Firestore 없이 가짜로 바꿔 끼우려고 분리 */
interface FavoriteSource {
    /** 최근에 저장한 순서 */
    suspend fun getFavorites(): Resource<List<Place>>
    suspend fun addFavorite(place: Place): Resource<Unit>
    suspend fun removeFavorite(placeId: String): Resource<Unit>
}

/** users/{uid}/favorites/{placeId} 에 저장. 사용자마다 따로 저장됨 */
class FavoriteRepository : FavoriteSource {
    private val db = FirebaseFirestore.getInstance()

    private fun favorites(uid: String) =
        db.collection("users").document(uid).collection("favorites")

    override suspend fun getFavorites(): Resource<List<Place>> = withUser { uid ->
        favorites(uid)
            .orderBy("savedAt", Query.Direction.DESCENDING)
            .get().await()
            .documents
            .mapNotNull { doc -> doc.data?.let { favoriteToPlace(doc.id, it) } }
    }

    override suspend fun addFavorite(place: Place): Resource<Unit> = withUser { uid ->
        favorites(uid).document(place.id)
            .set(place.toFavoriteMap() + ("savedAt" to FieldValue.serverTimestamp()))
            .await()
        Unit
    }

    override suspend fun removeFavorite(placeId: String): Resource<Unit> = withUser { uid ->
        favorites(uid).document(placeId).delete().await()
        Unit
    }

    private suspend fun <T> withUser(block: suspend (uid: String) -> T): Resource<T> {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
            ?: return Resource.Error("로그인이 필요해요.")
        return try {
            Resource.Success(block(uid))
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseFirestoreException) {
            val msg = when (e.code) {
                // 로그인 여부는 위에서 이미 확인함. 여기까지 오면 Firestore 보안 규칙이 막은 것
                FirebaseFirestoreException.Code.PERMISSION_DENIED -> "저장할 수 없어요. 잠시 후 다시 시도해 주세요."
                FirebaseFirestoreException.Code.UNAVAILABLE -> "네트워크 연결을 확인해주세요."
                else -> "저장한 장소를 처리하지 못했어요. (${e.code})"
            }
            Resource.Error(msg, e)
        } catch (e: Exception) {
            Resource.Error("알 수 없는 오류가 발생했어요.", e)
        }
    }
}
