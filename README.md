<div align="center">

<img src="docs/images/banner.png" alt="오늘혼밥 — 맛있는 한 끼, 나 혼자서." width="100%" />

# 오늘혼밥 · Honbap

**숭실대 근처에서 혼자 먹기 좋은 음식점을 찾는 안드로이드 앱**

혼밥러들이 남긴 별점과 *혼밥 환경 태그*로 "혼자 가도 괜찮은 곳"을 미리 확인하세요.

<p>
  <img src="https://img.shields.io/badge/Kotlin-2.2-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Firebase-Auth%20%C2%B7%20Firestore-FFCA28?logo=firebase&logoColor=black" alt="Firebase" />
  <img src="https://img.shields.io/badge/Kakao-Local%20API-FFCD00?logo=kakao&logoColor=black" alt="Kakao Local API" />
  <img src="https://img.shields.io/badge/minSdk-24-3DDC84?logo=android&logoColor=white" alt="minSdk 24" />
</p>

[주요 기능](#-주요-기능) · [화면](#-화면) · [기술 스택](#-기술-스택) · [구조](#-프로젝트-구조) · [시작하기](#-시작하기) · [테스트](#-테스트)

</div>

---

## 🍚 소개

혼자 밥 먹을 곳을 찾을 때 궁금한 건 맛보다 **"혼자 가도 어색하지 않은가"** 입니다.
오늘혼밥은 카카오 장소 검색으로 학교 주변 음식점을 불러오고, 사용자가 남긴 리뷰를 모아
**키오스크 주문 · 바 좌석 · 1인 메뉴** 같은 혼밥 환경 태그로 보여줍니다.

> [!NOTE]
> 검색 중심은 숭실대학교(반경 2km)로 고정되어 있습니다. 좌표와 반경은 `util/Constants.kt`에서 바꿀 수 있어요.

## ✨ 주요 기능

| | 기능 | 설명 |
|:-:|---|---|
| 🔎 | **음식점 검색** | 카카오 로컬 API로 학교 주변 음식점을 거리순으로 최대 45곳 불러옵니다. 입력 중에는 0.4초 디바운스. |
| 🏷️ | **혼밥 태그 필터** | 리뷰어들이 고른 태그로 목록을 거릅니다. 태그를 한 번이라도 받은 곳만 보여줘요. |
| ⭐ | **별점 · 리뷰** | 1~5점 별점, 혼밥 환경 태그, 50자 한 줄 평. 가게당 한 번만 쓰고 다시 쓰면 수정됩니다. |
| 📍 | **상세 정보** | 평균 별점(부분 채움 별), 많이 선택된 태그, 최근 리뷰, 카카오맵 바로가기. |
| 📶 | **오프라인 대응** | 연결이 끊기면 오류 화면을 보여주고, 다시 연결되면 자동으로 다시 불러옵니다. |
| 🔐 | **계정** | Firebase 이메일 로그인·회원가입, 비밀번호 재설정, 로그인 유지. |

### 혼밥 환경 태그

| 키 | 태그 | | 키 | 태그 |
|---|---|---|---|---|
| `kiosk` | 키오스크 주문 | | `solo_menu` | 1인 메뉴 |
| `bar_seat` | 바 좌석 | | `fast` | 빠른 제공 |
| `no_talk` | 말 없이 주문 | | `quiet` | 조용한 분위기 |

## 📱 화면

### 온보딩 · 로그인

<table>
  <tr>
    <td align="center"><img src="docs/images/onboarding_1.png" width="190" /><br/><sub>혼밥을 특별하게</sub></td>
    <td align="center"><img src="docs/images/onboarding_2.png" width="190" /><br/><sub>1인을 위한 공간</sub></td>
    <td align="center"><img src="docs/images/onboarding_3.png" width="190" /><br/><sub>가기 전에 미리 확인</sub></td>
    <td align="center"><img src="docs/images/get_started.png" width="190" /><br/><sub>시작하기</sub></td>
    <td align="center"><img src="docs/images/login.png" width="190" /><br/><sub>로그인 · 회원가입</sub></td>
  </tr>
</table>

### 검색 · 상세 · 리뷰 쓰기

<table>
  <tr>
    <td align="center"><img src="docs/images/main.png" width="220" /><br/><sub><b>검색</b> — 태그 칩으로 필터</sub></td>
    <td align="center"><img src="docs/images/detail.png" width="220" /><br/><sub><b>상세</b> — 평균 별점과 태그</sub></td>
    <td align="center"><img src="docs/images/detail_empty.png" width="220" /><br/><sub><b>상세</b> — 리뷰가 없을 때</sub></td>
    <td align="center"><img src="docs/images/review.png" width="220" /><br/><sub><b>리뷰 쓰기</b></sub></td>
  </tr>
</table>

### 음식점 카드의 세 가지 상태

<img align="right" src="docs/images/place_card_states.png" width="380" />

목록 카드는 별점을 **확실히 알 때만** 단정해서 보여줍니다.

1. **리뷰 있음** — 민트색 뱃지에 평균 별점, 아래에 많이 선택된 태그 최대 3개
2. **리뷰 없음** — 흐린 `평점 없음` 뱃지와 "아직 리뷰가 없어요"
3. **아직 모름** — 별점을 불러오는 중이거나 실패하면 `–`<br/>
   (잘못된 "리뷰 없음"을 보여주지 않기 위해)

<br clear="right"/>

> [!TIP]
> 스크린샷의 상세·리뷰 화면 데이터는 예시입니다. 검색 화면은 실제 카카오 API 응답이며, 로그인하지 않은 상태라 별점이 `–`로 표시됩니다.

## 🛠 기술 스택

| 영역 | 사용 기술 |
|---|---|
| 언어 | Kotlin 2.2, Coroutines |
| UI | Jetpack Compose (Material 3, BOM 2026.02), Navigation Compose, Lottie |
| 상태 | ViewModel + Compose State, `rememberSaveable`, DataStore(온보딩 여부) |
| 네트워크 | Retrofit 2 + Gson, OkHttp 로깅 인터셉터 |
| 백엔드 | Firebase Authentication, Cloud Firestore |
| 외부 API | [Kakao Local API](https://developers.kakao.com/docs/latest/ko/local/dev-guide) (키워드·카테고리 검색) |
| 디자인 | NanumSquareRound 폰트, `HonbapTextStyles` · `HonbapShapes` 디자인 토큰 |
| 테스트 | JUnit 4, Compose UI Test |

## 🧭 아키텍처

```mermaid
flowchart LR
    subgraph UI["UI (Jetpack Compose)"]
        Main[MainPage] --> VM[MainPageViewModel]
        Detail[PlaceDetailScreen]
        Write[WriteReviewScreen]
    end

    subgraph Data["data/repository"]
        PR[PlaceRepository]
        RR[ReviewRepository]
    end

    VM --> PR
    VM --> RR
    Detail -.->|AppNavHost| RR
    Write -.->|AppNavHost| RR

    PR -->|Retrofit| Kakao[(Kakao Local API)]
    RR -->|Transaction| FS[(Cloud Firestore)]
    RR --> Auth[(Firebase Auth)]
```

- 검색 목록은 **ViewModel**에 있어서 상세 화면에 다녀와도 카카오 API를 다시 부르지 않습니다.
- 화면에 돌아올 때마다 **별점만** Firestore에서 새로 고칩니다 (`refreshStats`).
- 리뷰 저장은 **트랜잭션**으로 리뷰 문서와 장소 통계를 함께 갱신해서 수정해도 평균이 어긋나지 않습니다.

### Firestore 데이터 구조

```text
places/{kakaoPlaceId}                 ← 장소 통계 (리뷰가 생길 때 만들어짐)
├── reviewCount: number
├── ratingSum:   number               ← 평균 = ratingSum / reviewCount
├── tagCounts:   { kiosk: 9, bar_seat: 7, ... }
└── reviews/{uid}                     ← 사용자당 리뷰 1개
    ├── authorName, rating, tags[], text
    └── createdAt, updatedAt
```

## 📂 프로젝트 구조

```text
app/src/main/java/com/example/honbap
├── MainActivity.kt          # 시작 화면 결정 (로그인 → 검색 / 온보딩)
├── navigation/              # AppNavHost, Routes
├── data/
│   ├── model/               # Place, PlaceStats, Review, FeatureTag
│   ├── remote/              # KakaoLocalApi, RetrofitClient, dto
│   ├── mapper/              # Kakao DTO → Place
│   └── repository/          # PlaceRepository, ReviewRepository
├── ui/
│   ├── components/          # PlaceCard, NavBar, NetworkErrorView, MoreButton …
│   ├── mainPage/            # 검색 화면 + ViewModel
│   ├── placeDetail/         # 상세 화면
│   ├── writeReview/         # 리뷰 쓰기
│   ├── favorite/ myProfile/ # 저장한 장소, 프로필
│   ├── onBoarding/ getStarted/ logInPage/ splash/
│   └── theme/               # 색상, 타이포그래피, 모양 토큰
└── util/                    # Constants, NetworkMonitor, TimeAgo, Resource
```

## 🚀 시작하기

**요구 사항:** Android Studio (AGP 9.4 지원 버전), JDK 17+, Android SDK 37

1. 저장소를 클론합니다.

   ```bash
   git clone https://github.com/incorcadit-dev/Honbap.git
   ```

2. 프로젝트 루트의 `local.properties`에 [카카오 REST API 키](https://developers.kakao.com/console/app)를 추가합니다.

   ```properties
   KAKAO_REST_KEY=your_kakao_rest_api_key
   ```

3. Firebase 콘솔에서 받은 `google-services.json`을 `app/`에 넣습니다.
   - Authentication → **이메일/비밀번호** 로그인 사용 설정
   - Cloud Firestore 데이터베이스 생성

4. 실행합니다.

   ```bash
   ./gradlew installDebug
   ```

> [!IMPORTANT]
> `local.properties`와 `google-services.json`은 `.gitignore`에 포함되어 있습니다. 키를 커밋하지 마세요.

## 🧪 테스트

```bash
# 단위 테스트 (JVM)
./gradlew testDebugUnitTest

# UI 테스트 (에뮬레이터 또는 기기 연결 필요)
./gradlew connectedDebugAndroidTest
```

| 종류 | 테스트 | 확인하는 것 |
|---|---|---|
| 단위 | `PlaceStatsTest` | 평균 별점, 상위 태그, 리뷰 수정 시 통계 갱신 |
| 단위 | `ShortCategoryTest` · `CategoryAndDistanceTest` | 카테고리 줄이기, "라멘 · 350m" 표기 |
| 단위 | `TimeAgoTest` | "방금 전 · n분 · n시간 · n일 전" 표기 |
| UI | `PlaceCardTest` | 별점 뱃지 세 가지 상태, 긴 이름 말줄임, 스켈레톤 높이 |
| UI | `PlaceDetailScreenTest` | 전체보기 노출, 평균 별점 표시, 빈 상태 |
| UI | `MainPageTest` | 로딩 스켈레톤, 태그 칩, 하단 탭 |
| UI | `FavoriteScreenTest` | 저장 목록, 15곳씩 더 보기, 빈 화면 |
| UI | `NetworkErrorViewTest` · `MoreButtonTest` | 오류 화면, 더보기 버튼 |

## 🗺 로드맵

- [x] 카카오 장소 검색 · 페이지 불러오기
- [x] 이메일 로그인 · 회원가입 · 비밀번호 재설정
- [x] 별점 · 혼밥 태그 · 한 줄 평 리뷰
- [x] 혼밥 태그 필터
- [x] 오프라인 · 오류 화면
- [ ] 장소 저장(북마크) — 지금은 저장 화면이 예시 데이터를 보여줍니다
- [ ] 현재 위치 기준 검색
- [ ] 다크 모드

<div align="center">
<br/>
<sub>혼밥을 즐기는 사람들을 위해 🍜</sub>
</div>
