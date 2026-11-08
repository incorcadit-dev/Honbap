# 오늘혼밥 백엔드(Firebase) 로드맵

작성일: 2026-11-06 · 기준: `Honbap/app` 폴더 코드 + 피그마 「오늘혼밥 UI 프로토타입」(MVP 화면 15개)
담당: 강민혁(백엔드·DB) · 함께 맞출 사람: 에가이블라디미르(프론트), 손준오(네트워크·카카오 API)

---

## 0. 한눈에 보기

| 단계 | 기간 | 백엔드가 끝내야 할 것 | 연결되는 피그마 화면 |
|---|---|---|---|
| 1주차 | 11/6 ~ 11/12 | 인증 마무리(화면 이동·자동 로그인·로그아웃·비밀번호 재설정), Firestore 추가, 데이터 모델·Repository 인터페이스 합의, Fake 구현, 보안 규칙 초안 | 01~04, 15 |
| 2주차 | 11/13 ~ 11/19 | 저장(북마크) 토글·저장 목록, 가게별 평점·태그 집계 조회 | 05, 06, 10, 13, 14 |
| 3주차 | 11/20 ~ 11/26 | 리뷰 작성·수정(트랜잭션 집계), 리뷰 목록, 프로필 | 10, 11, 12, 15 |
| 4주차 | 11/27 ~ 12/2 | 카카오 결과와 통합, 상태 화면 연결, 보안 규칙 최종, 테스트, 최종 보고서 | 전 화면 |
| 발표 준비 | 12/3 ~ 12/9 | 버그 수정, 시연 데이터 준비 | — |

---

## 1. 지금 프로젝트가 어디까지 와 있나 (코드 기준)

### 1-1. 파일 구성과 연결 관계

```
MainActivity
 └─ HonbapTheme → Scaffold → AppNavHost (navigation/AppNavHost.kt)
       startDestination = Routes.ONBOARDING
       ├─ "onboarding"  → OnBoarding  (HorizontalPager 4페이지)
       │                   page 0 = WelcomeScreen(스플래시, Lottie screen_01)
       │                   page 1~3 = 소개 3장 (Lottie screen_02~04)
       │                   "시작하기" → get_started 로 이동 (onboarding은 백스택에서 제거)
       ├─ "get_started" → GetStarted (계정 만들기 / 로그인 버튼)
       ├─ "login"       → LogInPage(startWithRegister = false)
       └─ "register"    → LogInPage(startWithRegister = true)
                           ├─ HandleLogin()    → FirebaseAuth.signInWithEmailAndPassword
                           └─ HandleRegister() → createUserWithEmailAndPassword + displayName 저장
```

- `ui/theme/*` : 색상(Mint, BgSurface 등), 글꼴(나눔스퀘어라운드), 모양(HonbapShapes) — 피그마 Style Guide를 옮긴 디자인 토큰
- `ui/components/HonbapLottie.kt` : 마스코트 애니메이션 공통 컴포넌트
- `build.gradle.kts` : Firebase BoM 34.0.0 + `firebase-auth`만 들어 있음 (Firestore 없음)

### 1-2. 잘 되어 있는 것
- 이메일/비밀번호 **회원가입**(이름은 Auth의 `displayName`에 저장)과 **로그인**이 실제 Firebase로 동작
- Firebase 오류 코드를 한국어 메시지로 바꾸는 `authErrorMessage()` — 재사용 가치가 높음
- 로딩 중 버튼 비활성화, 에러 문구 표시까지 화면 쪽 처리 완료

### 1-3. 아직 비어 있거나 고쳐야 할 것 (백엔드가 가져가야 할 부분 위주)

| # | 현재 상태 | 문제 | 해결 방향 |
|---|---|---|---|
| A | `composable(Routes.LOGIN) { LogInPage(...) }`에 `onAuthSuccess`를 넘기지 않음 | 로그인에 성공해도 토스트만 뜨고 화면이 그대로 | 메인(탭) 화면 라우트를 만들고, 성공 시 이동 + 이전 화면 백스택 제거 |
| B | `startDestination = ONBOARDING` 고정 | 앱을 켤 때마다 온보딩이 나옴. 이미 로그인한 사람도 다시 로그인해야 함 | DataStore에 "온보딩 봤음" 저장 + `FirebaseAuth.currentUser` 확인해서 시작 화면 결정 |
| C | "비밀번호를 잊으셨나요?" `onClick = {}` | 동작 없음 | `sendPasswordResetEmail(email)` 연결 |
| D | Firebase 호출이 화면 파일(`logInPage.kt`)에 있음 | 테스트·교체가 어렵고, 기능이 늘면 화면 파일이 비대해짐 | `AuthRepository` + `AuthViewModel`로 분리 (코드 주석에도 이미 계획되어 있음) |
| E | 로그아웃 없음 | 프로필 화면(15)의 "로그아웃" 필요 | `signOut()` 후 GetStarted로 이동 |
| F | Firestore 의존성 없음 | 저장·리뷰·평점 기능 불가 | `firebase-firestore` 추가 |

> 참고: 스플래시(WelcomeScreen)가 온보딩 Pager의 0번 페이지로 들어가 있어서, "온보딩은 처음 설치 때만" 규칙을 적용하면 스플래시도 같이 사라집니다. 스플래시를 별도 라우트로 빼는 것은 프론트 담당과 같이 정하세요.

---

## 2. 피그마 화면별로 "백엔드가 책임지는 데이터"

피그마는 섹션 5개, 화면 15개입니다. 각 화면에서 **카카오 API(네트워크 담당)** 데이터와 **Firebase(백엔드 담당)** 데이터를 구분하면 역할이 선명해집니다.

| 화면 | 화면에 보이는 데이터 | 카카오(손준오) | Firebase(강민혁) |
|---|---|---|---|
| 01 스플래시·온보딩 | 처음 설치 시에만 소개 3장 | — | 온보딩 완료 여부(로컬 DataStore) |
| 02 Welcome | 계정 만들기/로그인 | — | — |
| 03 로그인 / 04 회원가입 | 이메일·비밀번호·이름, "6자 이상", 비밀번호 찾기 | — | **Auth** 로그인·가입·재설정 메일 |
| 05 지도 홈 | 지도 마커에 **별점**(4.8, 4.7 …, 리뷰 없으면 "–") | 가게 목록·좌표 | **가게별 평균 별점** 일괄 조회 |
| 05-1 검색 시트 | 추천 키워드, **최근 검색어**(개별 삭제·전체 삭제) | — | 최근 검색어 저장(로컬 DataStore 권장) |
| 06 검색 결과 | 가게명·카테고리·거리, **별점 배지**, **태그 2개**(키오스크·바 좌석) | 검색 결과·거리순·1km·더 보기 | 결과 가게들의 **평점 + 상위 태그** |
| 07~09 로딩/결과 없음/네트워크 오류 | 상태 화면 | 오류·빈 결과 판단 | (리뷰·저장 쪽 오류도 같은 상태 모델로 전달) |
| 10 가게 상세 | 북마크 아이콘, **평균 4.8 / 리뷰 126개**, **혼밥 환경 태그**(선택된 태그 강조), **리뷰 2개 미리보기**(이름·"2일 전"·별점·내용), 리뷰 쓰기, 카카오맵에서 보기 | 가게 기본 정보, place_url | 저장 여부, 집계, 리뷰 목록 |
| 11 상세·리뷰 없음 | "아직 평점이 없어요", "아직 선택된 태그가 없어요" | — | 집계 문서가 없을 때 빈 상태 |
| 12 리뷰 쓰기 | 별점 1~5, 태그 6종 다중 선택, 한 줄 평 0/50, "가게당 한 번, 다시 쓰면 수정" | — | **리뷰 저장/수정 + 집계 트랜잭션**, 기존 리뷰 불러오기 |
| 13 저장 | "또 가고 싶은 곳 N곳", 저장 목록(이름·카테고리·거리·태그·별점), "**오프라인에서도 목록**" | — | `users/{uid}/saved` 실시간 구독 |
| 14 저장·비어 있음 | 0곳 → 음식점 찾아보기 | — | 빈 목록 |
| 15 프로필 | 이름·이메일, 저장한 장소, 로그아웃, v1.0 | — | Auth 사용자 정보, 로그아웃 |

**결론: 백엔드 담당이 맡을 기능은 4묶음입니다.**
1. 인증·세션 (로그인 유지, 로그아웃, 비밀번호 재설정, 시작 화면 결정)
2. 저장(북마크)
3. 리뷰 + 평점·태그 집계
4. 로컬 저장소 (온보딩 여부, 최근 검색어)

---

## 3. Firestore 데이터 구조

팀 문서에 정해 둔 규칙(저장 경로, 리뷰 ID=`가게id_uid`, 트랜잭션 집계)을 그대로 따르면서 피그마 화면에 필요한 필드를 채운 설계입니다.

```
users/{uid}/saved/{placeId}          ← 13 저장 화면
  placeId, name, category, address, x, y, placeUrl, savedAt

places/{placeId}                     ← 05·06·10 화면의 별점·태그 (집계 전용 문서)
  name, category, address, x, y, placeUrl     (첫 리뷰 때 함께 기록 → 카카오 재검색 없이 표시 가능)
  ratingSum   : Long                 (별점 합계)
  ratingCount : Long                 (리뷰 수 = "리뷰 126개 기준")
  tagCounts   : Map<String, Long>    ({ "kiosk": 40, "bar_seat": 31, ... })
  updatedAt

reviews/{placeId}_{uid}              ← 10·12 화면 (문서 ID 덕분에 1인 1리뷰가 자동 보장)
  placeId, uid, authorName, rating(1~5), tags: List<String>, comment(≤50자),
  createdAt, updatedAt
```

왜 이렇게 하나요?
- **평균을 저장하지 않고 합계·개수를 저장**: 평균 = `ratingSum / ratingCount`로 앱에서 계산합니다. 리뷰를 수정할 때 "옛 별점을 빼고 새 별점을 더하기"만 하면 되어 계산이 단순합니다.
- **places 문서에 가게 기본 정보도 복사**: 카카오 로컬 API는 검색형 API라 "가게 ID 하나로 다시 조회"하기가 어렵습니다. 저장 목록·상세 화면에서 필요한 정보를 Firestore에 같이 두면 카카오를 다시 부르지 않아도 됩니다.
- **태그는 영문 키로 저장**: 화면의 한국어 이름은 바뀔 수 있으니 키로 저장하고 UI에서 변환합니다.

| 키 | 화면 표시 |
|---|---|
| `kiosk` | 키오스크 주문 |
| `bar_seat` | 바 좌석 |
| `no_talk` | 말 없이 주문 |
| `solo_menu` | 1인 메뉴 |
| `fast` | 빠른 제공 |
| `quiet` | 조용한 분위기 |

---

## 4. 코드 구조 (MVVM + Repository + Fake)

```
com.example.honbap
 ├─ data
 │   ├─ model        Place, PlaceStats, Review, SavedPlace, UserInfo, ReviewTag
 │   ├─ auth         AuthRepository(인터페이스) / FirebaseAuthRepository / FakeAuthRepository
 │   ├─ saved        SavedRepository / FirestoreSavedRepository / FakeSavedRepository
 │   ├─ review       ReviewRepository / FirestoreReviewRepository / FakeReviewRepository
 │   ├─ local        AppPreferences (DataStore: 온보딩 완료, 최근 검색어)
 │   └─ place        PlaceRepository (손준오 담당: 카카오 검색)  ← 모델만 같이 합의
 ├─ ui/...           화면 (에가이블라디미르)
 │   └─ 각 화면의 ViewModel  ← Repository를 받아서 화면 상태(UiState)로 변환
 └─ navigation
```

**연결 원칙**
1. 화면(Composable)은 ViewModel만 압니다. Firebase를 직접 import하지 않습니다.
2. ViewModel은 Repository **인터페이스**만 압니다. 그래서 처음엔 Fake, 나중엔 Firestore 구현으로 한 줄만 바꿔 교체할 수 있습니다.
3. `Place` 모델(카카오 결과)은 손준오 님과 같이 정하고, 리뷰·저장 함수는 모두 `Place` 또는 `placeId`를 받습니다. → 세 사람 코드가 만나는 접점이 `Place` 하나로 정리됩니다.

### 4-1. 함께 맞춰야 할 공통 모델 (초안)

```kotlin
// 카카오 결과를 앱 모델로 변환한 것 (네트워크 담당이 채움)
data class Place(
    val id: String,          // 카카오 documents[].id
    val name: String,        // place_name
    val category: String,    // category_name 마지막 부분 (예: "라멘")
    val address: String,     // road_address_name (없으면 address_name)
    val x: Double,           // 경도
    val y: Double,           // 위도
    val distance: Int?,      // 미터, 검색 시 x·y를 줬을 때만 옴
    val placeUrl: String     // 카카오맵에서 보기
)

data class PlaceStats(
    val ratingSum: Long = 0,
    val ratingCount: Long = 0,
    val tagCounts: Map<String, Long> = emptyMap()
) {
    val average: Double? get() = if (ratingCount == 0L) null else ratingSum.toDouble() / ratingCount
    fun topTags(n: Int) = tagCounts.filterValues { it > 0 }.entries
        .sortedByDescending { it.value }.take(n).map { it.key }
}

data class UserInfo(val uid: String, val name: String, val email: String)
```

### 4-2. Repository 인터페이스 (초안 — 프론트와 이 시그니처만 먼저 합의)

```kotlin
interface AuthRepository {
    val currentUser: UserInfo?
    suspend fun signUp(name: String, email: String, password: String): Result<Unit>
    suspend fun logIn(email: String, password: String): Result<Unit>
    suspend fun sendPasswordReset(email: String): Result<Unit>
    fun logOut()
}

interface SavedRepository {
    fun observeSaved(): Flow<List<SavedPlace>>            // 13 저장 화면
    fun observeIsSaved(placeId: String): Flow<Boolean>    // 10 상세 북마크 아이콘
    suspend fun save(place: Place)
    suspend fun unsave(placeId: String)
}

interface ReviewRepository {
    suspend fun getStats(placeIds: List<String>): Map<String, PlaceStats>   // 05·06 여러 가게 한 번에
    fun observeStats(placeId: String): Flow<PlaceStats?>                    // 10 상세
    fun observeReviews(placeId: String, limit: Long): Flow<List<Review>>    // 10 미리보기(2개)·전체보기
    suspend fun getMyReview(placeId: String): Review?                       // 12 수정 모드
    suspend fun submitReview(place: Place, rating: Int, tags: List<String>, comment: String): Result<Unit>
}
```

---

## 5. 단계별 상세 로드맵

### 1주차 (11/6 ~ 11/12) — 인증 마무리 + 기반 공사

**① 의존성 추가** (`app/build.gradle.kts`)
```kotlin
implementation(platform("com.google.firebase:firebase-bom:34.0.0"))
implementation("com.google.firebase:firebase-auth")
implementation("com.google.firebase:firebase-firestore")                  // 추가
implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.10.2") // Task.await()
implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.0")    // viewModel()
implementation("androidx.datastore:datastore-preferences:1.1.1")          // 온보딩·최근검색어
```
- BoM 34.0.0부터 `-ktx` 모듈이 빠졌으므로 `firebase-firestore-ktx`가 아니라 `firebase-firestore`를 쓰고, `com.google.firebase.Firebase` / `com.google.firebase.firestore.firestore`에서 Kotlin API를 import합니다.
- 버전 숫자는 Android Studio가 더 최신 안정 버전을 제안하면 그걸 쓰고, 가능하면 `libs.versions.toml`에 등록하세요.

**② Firebase 콘솔에서 Firestore 데이터베이스 생성**
- 위치는 서울(`asia-northeast3`) 추천. 한 번 정하면 못 바꿉니다.
- "테스트 모드"로 시작하면 일정 기간 뒤 모든 접근이 막히므로, 같은 주에 아래 7장의 보안 규칙을 넣어 두세요.

**③ AuthRepository 분리** — `logInPage.kt`의 `HandleLogin/HandleRegister/authErrorMessage`를 옮깁니다.
```kotlin
class FirebaseAuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : AuthRepository {
    override val currentUser: UserInfo?
        get() = auth.currentUser?.let { UserInfo(it.uid, it.displayName ?: "혼밥러", it.email ?: "") }

    override suspend fun logIn(email: String, password: String) = runCatching {
        auth.signInWithEmailAndPassword(email.trim(), password).await()
        Unit
    }.mapError()

    override suspend fun signUp(name: String, email: String, password: String) = runCatching {
        val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
        result.user?.updateProfile(userProfileChangeRequest { displayName = name.trim() })?.await()
        Unit
    }.mapError()

    override suspend fun sendPasswordReset(email: String) = runCatching {
        auth.sendPasswordResetEmail(email.trim()).await()
        Unit
    }.mapError()

    override fun logOut() = auth.signOut()

    // 기존 authErrorMessage()를 재사용해서 사용자용 메시지로 바꿈
    private fun Result<Unit>.mapError() =
        exceptionOrNull()?.let { Result.failure(Exception(authErrorMessage(it as? Exception))) } ?: this
}
```

**④ 시작 화면 결정 + 로그인 후 이동** (`AppNavHost`)
```
앱 시작
 ├─ 온보딩 안 봄            → ONBOARDING
 ├─ 온보딩 봄 + 로그인 안 됨 → GET_STARTED
 └─ 온보딩 봄 + 로그인 됨    → MAIN (검색/저장/프로필 탭)
```
```kotlin
composable(Routes.LOGIN) {
    LogInPage(startWithRegister = false, onAuthSuccess = {
        navController.navigate(Routes.MAIN) {
            popUpTo(navController.graph.id) { inclusive = true }   // 뒤로가기로 로그인 화면에 못 돌아오게
        }
    })
}
```
- 온보딩 "시작하기"를 누를 때 `AppPreferences.setOnboardingDone(true)` 저장.
- DataStore 읽기는 비동기라, 값을 읽는 동안 스플래시를 보여주고 결정되면 이동합니다.

**⑤ 비밀번호 재설정** — "비밀번호를 잊으셨나요?" → 입력된 이메일로 `sendPasswordReset` → "재설정 메일을 보냈어요" 안내.

**⑥ Fake 구현 3개 작성** — `FakeSavedRepository`, `FakeReviewRepository`는 메모리 리스트/`MutableStateFlow`로 피그마의 예시 데이터(멘야 소라 4.8, 리뷰 126개 등)를 돌려줍니다. 프론트는 이것으로 화면을 먼저 완성할 수 있습니다.

✅ 완료 기준: 앱 재실행 시 로그인 유지, 로그인/가입 성공 → 메인 이동, 로그아웃 → GetStarted, 재설정 메일 수신 확인.

---

### 2주차 (11/13 ~ 11/19) — 저장(북마크) + 평점 조회

**① 저장 토글 / 저장 목록 (화면 10의 북마크, 13·14)**
```kotlin
class FirestoreSavedRepository(
    private val db: FirebaseFirestore = Firebase.firestore,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : SavedRepository {
    private fun savedCol() = db.collection("users").document(auth.currentUser!!.uid).collection("saved")

    override suspend fun save(place: Place) {
        savedCol().document(place.id).set(mapOf(
            "placeId" to place.id, "name" to place.name, "category" to place.category,
            "address" to place.address, "x" to place.x, "y" to place.y,
            "placeUrl" to place.placeUrl, "savedAt" to FieldValue.serverTimestamp()
        ))   // ⚠ await() 하지 않음 — 아래 설명 참고
    }

    override suspend fun unsave(placeId: String) { savedCol().document(placeId).delete() }

    override fun observeSaved(): Flow<List<SavedPlace>> = callbackFlow {
        val reg = savedCol().orderBy("savedAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, e ->
                if (e != null) { close(e); return@addSnapshotListener }
                trySend(snap!!.toObjects(SavedPlace::class.java))
            }
        awaitClose { reg.remove() }
    }
}
```
- **"오프라인에서도 목록을 볼 수 있어요"(화면 13)**: Android의 Firestore는 오프라인 캐시가 **기본으로 켜져 있어서**, 스냅샷 리스너를 쓰면 별도 작업 없이 오프라인에서도 마지막 목록이 보입니다.
- ⚠ 초보자가 자주 막히는 부분: 오프라인 상태에서 `set().await()`는 **서버에 반영될 때까지 끝나지 않습니다**. 북마크 버튼이 멈춘 것처럼 보이니, 쓰기는 기다리지 말고 화면은 스냅샷 리스너가 바로 갱신하도록 두세요.
- 거리(350m)는 저장 시점이 아니라 학교 좌표 기준으로 표시하는 값이므로, 저장한 `x, y`로 앱에서 다시 계산하거나 네트워크 담당의 거리 계산 함수를 재사용합니다.

**② 여러 가게의 평점 한 번에 가져오기 (화면 05 마커, 06 결과 목록)**
```kotlin
override suspend fun getStats(placeIds: List<String>): Map<String, PlaceStats> =
    placeIds.distinct().chunked(10).flatMap { chunk ->       // in 쿼리는 한 번에 넣을 수 있는 값 개수 제한이 있음
        db.collection("places").whereIn(FieldPath.documentId(), chunk).get().await().documents
    }.associate { it.id to (it.toObject(PlaceStats::class.java) ?: PlaceStats()) }
```
- 흐름: 손준오 님의 카카오 검색 결과(`List<Place>`) → id 목록으로 `getStats()` → ViewModel에서 합쳐서 `PlaceRow(place, stats)`로 화면에 전달.
- 결과에 없는 id = 리뷰 없는 가게 → 마커에 "–", 상세 화면에 "아직 평점이 없어요".
- 카카오 검색이 15개씩 오므로(더 보기) 요청 수도 그만큼 작습니다.

✅ 완료 기준: 상세에서 북마크 누르면 저장 탭에 즉시 반영, 비행기 모드에서도 저장 목록 표시, 결과 목록에 평점 배지 표시.

---

### 3주차 (11/20 ~ 11/26) — 리뷰 + 집계 + 프로필

**① 리뷰 작성/수정 트랜잭션 (화면 12)** — 이 프로젝트 백엔드의 핵심입니다.

해야 할 일: 리뷰 문서 저장 + 가게 집계(합계·개수·태그 수) 갱신을 **한 번에, 원자적으로** 처리. 이미 쓴 리뷰를 다시 쓰면 "옛 값을 빼고 새 값을 더한다".

```kotlin
override suspend fun submitReview(place: Place, rating: Int, tags: List<String>, comment: String) = runCatching {
    val user = auth.currentUser ?: error("로그인이 필요해요")
    val reviewRef = db.collection("reviews").document("${place.id}_${user.uid}")
    val placeRef  = db.collection("places").document(place.id)

    db.runTransaction { tx ->
        // 1) 읽기는 반드시 쓰기보다 먼저
        val old = tx.get(reviewRef)
        val isNew = !old.exists()
        val oldRating = old.getLong("rating") ?: 0L
        val oldTags = (old.get("tags") as? List<*>)?.filterIsInstance<String>() ?: emptyList()

        // 2) 태그 변화량 계산 (새로 고른 태그 +1, 빠진 태그 -1)
        val tagDelta = mutableMapOf<String, Any>()
        (tags - oldTags.toSet()).forEach { tagDelta[it] = FieldValue.increment(1) }
        (oldTags - tags.toSet()).forEach { tagDelta[it] = FieldValue.increment(-1) }

        // 3) 가게 집계 갱신 (문서가 없으면 새로 만들어짐)
        val placeData = mutableMapOf<String, Any>(
            "name" to place.name, "category" to place.category, "address" to place.address,
            "x" to place.x, "y" to place.y, "placeUrl" to place.placeUrl,
            "ratingSum" to FieldValue.increment(rating - oldRating),
            "ratingCount" to FieldValue.increment(if (isNew) 1L else 0L),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (tagDelta.isNotEmpty()) placeData["tagCounts"] = tagDelta
        tx.set(placeRef, placeData, SetOptions.merge())

        // 4) 리뷰 저장
        val reviewData = mutableMapOf<String, Any>(
            "placeId" to place.id, "uid" to user.uid, "authorName" to user.displayName.orEmpty(),
            "rating" to rating, "tags" to tags, "comment" to comment.take(50),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (isNew) reviewData["createdAt"] = FieldValue.serverTimestamp()
        tx.set(reviewRef, reviewData, SetOptions.merge())
        null
    }.await()
    Unit
}
```
- 트랜잭션은 **네트워크가 있어야** 성공합니다. 오프라인이면 실패하므로 화면 09처럼 "인터넷 연결을 확인해주세요"를 보여주세요.
- 리뷰 쓰기 화면에 들어올 때 `getMyReview(placeId)`로 기존 리뷰를 불러와 별점·태그·한 줄 평을 미리 채우면 "다시 쓰면 기존 리뷰가 수정돼요" 안내와 동작이 일치합니다.
- `authorName`을 리뷰에 복사해 두는 이유: 리뷰 목록마다 사용자 문서를 따로 읽지 않기 위해서입니다(Firestore에서 흔히 쓰는 "비정규화").

**② 리뷰 목록 (화면 10 미리보기 2개 / 전체보기)**
```kotlin
db.collection("reviews")
  .whereEqualTo("placeId", placeId)
  .orderBy("updatedAt", Query.Direction.DESCENDING)
  .limit(limit)
```
- "같은 필드가 아닌 필드로 필터 + 정렬"이라 **복합 색인**이 필요합니다. 처음 실행하면 Logcat에 색인 생성 링크가 담긴 오류가 나오니, 링크를 눌러 만들면 됩니다.
- "2일 전", "1주 전"은 `updatedAt`(Timestamp)으로 앱에서 계산.

**③ 상세 화면 집계 표시 (화면 10·11)** — `observeStats(placeId)`로 `places/{placeId}` 구독 → 평균, "리뷰 N개 기준", `tagCounts > 0`인 태그는 강조·나머지는 흐리게. 문서가 없으면 화면 11의 빈 상태.

**④ 프로필 (화면 15)** — `currentUser`의 이름·이메일, "저장한 장소" → 저장 탭으로 이동, "로그아웃" → `logOut()` 후 GetStarted로 이동하며 백스택 비우기.

✅ 완료 기준: 리뷰 작성 → 상세의 평균·개수·태그 즉시 반영, 같은 가게에 다시 쓰면 개수는 그대로·평균만 변경, 프로필에서 로그아웃 동작.

---

### 4주차 (11/27 ~ 12/2) — 통합·마감

1. **Fake → 실제 구현 교체**: ViewModel에 넣는 Repository만 바꿉니다.
2. **최근 검색어** (화면 05-1): DataStore에 최대 N개 저장, 개별 삭제·전체 삭제.
3. **상태 화면 연결**: 로딩/오류/빈 상태를 공통 `UiState`(Loading, Empty, Error, Success)로 통일해서 프론트에 전달.
4. **보안 규칙 최종 적용** (7장) 후, 다른 계정으로 남의 저장 목록·리뷰 수정이 막히는지 확인.
5. **시연 데이터**: 학교 주변 가게 5~7곳에 테스트 계정으로 리뷰를 남겨 지도 마커 별점이 보이도록.
6. **최종 보고서(12/02)용 자료**: 3장 데이터 구조, 트랜잭션 설명, 보안 규칙을 그대로 활용.

---

## 6. 세 사람 코드가 만나는 지점 (연결도)

```
[카카오 로컬 API] ──(손준오: PlaceRepository)──▶ List<Place>
                                                  │ id 목록
                                                  ▼
[Firestore places] ──(강민혁: ReviewRepository.getStats)──▶ Map<id, PlaceStats>
                                                  │
                                SearchViewModel이 합침 → List<PlaceRow(place, stats)>
                                                  ▼
                                (에가이블라디미르: 05 지도 마커 / 06 결과 목록)
                                                  │ 가게 클릭 (Place 전달)
                                                  ▼
                          10 상세 ── observeStats / observeReviews / observeIsSaved
                             ├─ 북마크 → SavedRepository.save/unsave → 13 저장 탭
                             ├─ 리뷰 쓰기 → 12 → submitReview(트랜잭션) → 10 자동 갱신
                             └─ 카카오맵에서 보기 → place.placeUrl
```

- **가게 정보 전달 방법**: Navigation 인자로는 `placeId`만 넘기고, 상세 화면은 ① 검색 때 받은 `Place`를 들고 있는 공유 ViewModel(또는 메모리 캐시)에서 꺼내거나 ② 없으면 `places/{placeId}` / `saved` 문서의 복사본을 씁니다(저장 탭에서 들어온 경우). 이 방식을 프론트·네트워크 담당과 미리 정하세요.

---

## 7. Firestore 보안 규칙 (초안)

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    function signedIn() { return request.auth != null; }

    // 내 저장 목록은 나만 읽고 쓴다
    match /users/{uid}/{document=**} {
      allow read, write: if signedIn() && request.auth.uid == uid;
    }

    // 가게 집계: 로그인한 사용자는 읽기 가능, 쓰기는 리뷰 트랜잭션에서 발생
    match /places/{placeId} {
      allow read: if signedIn();
      allow write: if signedIn();
    }

    // 리뷰: 문서 ID가 "가게id_내uid"일 때만 작성·수정, 별점 1~5, 한 줄 평 50자 이하
    match /reviews/{reviewId} {
      allow read: if signedIn();
      allow create, update: if signedIn()
        && request.resource.data.uid == request.auth.uid
        && reviewId == request.resource.data.placeId + '_' + request.auth.uid
        && request.resource.data.rating is int
        && request.resource.data.rating >= 1 && request.resource.data.rating <= 5
        && request.resource.data.comment is string
        && request.resource.data.comment.size() <= 50;
      allow delete: if false;   // MVP에서는 삭제 없음 (집계가 꼬이지 않게)
    }
  }
}
```
- 한계(보고서에 적어 두면 좋음): Cloud Functions를 쓸 수 없어서(Blaze 요금제 필요) `places` 집계가 리뷰와 정확히 일치하는지 서버에서 완벽히 검증할 수는 없습니다. 수업 MVP 범위에서는 클라이언트 트랜잭션 + 리뷰 규칙 검증으로 충분합니다.
- 콘솔의 **규칙 플레이그라운드**로 "다른 uid로 남의 saved 읽기 → 거부"를 확인할 수 있습니다.

---

## 8. 팀원과 이번 주에 정할 것 (체크리스트)

- [ ] `Place` 모델 필드 (손준오) — 특히 `id`, `x/y`, `distance`, `placeUrl`
- [ ] Repository 인터페이스 시그니처 (에가이블라디미르) — 4-2 초안 기준
- [ ] 태그 키 6개와 표시 이름 (3장 표)
- [ ] 메인 탭 라우트 이름: `main`, `search`, `results`, `place/{placeId}`, `review/{placeId}`, `saved`, `profile`
- [ ] 스플래시를 온보딩 Pager에서 분리할지
- [ ] 최근 검색어를 로컬(DataStore)로 할지 계정별(Firestore)로 할지 — 권장: 로컬
- [ ] GitHub Flow: 기능별 브랜치 예) `feature/auth-repository`, `feature/firestore-saved`, `feature/review-transaction` → PR → main

---

## 참고 자료
- Firebase BoM 34.0.0 KTX 모듈 제거 안내: https://firebase.google.com/docs/android/kotlin-migration
- Firestore 오프라인 데이터(안드로이드 기본 활성화): https://firebase.google.com/docs/firestore/manage-data/enable-offline
- 카카오 로컬 API 응답 필드 정리: https://wooiljeong.github.io/python/kakao_local_api
