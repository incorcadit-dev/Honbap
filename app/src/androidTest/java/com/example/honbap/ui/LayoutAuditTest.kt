package com.example.honbap.ui

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.FontScale
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.then
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.honbap.data.model.Place
import com.example.honbap.data.model.PlaceStats
import com.example.honbap.data.model.Review
import com.example.honbap.data.repository.PlaceRepository
import com.example.honbap.ui.favorite.FavoriteScreen
import com.example.honbap.ui.getStarted.GetStarted
import com.example.honbap.ui.logInPage.LogInPage
import com.example.honbap.ui.mainPage.MainPage
import com.example.honbap.ui.mainPage.MainPageViewModel
import com.example.honbap.ui.myProfile.MyProfileScreen
import com.example.honbap.ui.onBoarding.OnboardingPageContent
import com.example.honbap.ui.placeDetail.DetailUiState
import com.example.honbap.ui.placeDetail.PlaceDetailScreen
import com.example.honbap.ui.theme.HonbapTheme
import com.example.honbap.ui.writeReview.WriteReviewScreen
import com.example.honbap.R
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.IOException

/**
 * 여러 화면 크기·가로 모드·큰 글꼴에서 각 화면의 핵심 버튼이 (스크롤해서라도) 잘리지 않고 닿는지 확인
 * 실패해도 모든 조합을 돌고 한 번에 보고함. 스크린샷은 기기의 앱 외부 저장소 layout_audit/에 저장
 *   adb pull /sdcard/Android/data/com.example.honbap/files/layout_audit
 */
@RunWith(AndroidJUnit4::class)
class LayoutAuditTest {

    @get:Rule
    val composeRule = createComposeRule()

    private data class Device(val name: String, val w: Int, val h: Int, val font: Float = 1f)

    private val devices = listOf(
        Device("small_320x568", 320, 568),
        Device("phone_411x891", 411, 891),
        Device("phone_font2_411x891", 411, 891, 2f),
        Device("small_font13_360x640", 360, 640, 1.3f),
        Device("land_891x411", 891, 411),
        Device("land_small_640x360", 640, 360),
        Device("tablet_800x1280", 800, 1280),
        Device("tablet_land_1280x800", 1280, 800),
    )

    /** 화면 이름, 화면, 반드시 닿아야 하는 텍스트 */
    private class Screen(val name: String, val mustReach: List<String>, val content: @Composable () -> Unit)

    private val outDir: File by lazy {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        File(ctx.getExternalFilesDir(null), "layout_audit").apply { deleteRecursively(); mkdirs() }
    }

    private fun mainVm(pages: List<Any>, stats: Map<String, PlaceStats> = emptyMap()): MainPageViewModel {
        val vm = MainPageViewModel(PlaceRepository(AndroidFakeKakaoApi(pages)), AndroidFakeStats(stats))
        return vm
    }

    private val reviews = listOf(
        Review(authorName = "혼밥러김", rating = 5, tags = listOf("kiosk"), text = "키오스크라 주문이 편하고 바 좌석이 있어서 혼자 가기 좋아요."),
        Review(authorName = "아주아주긴닉네임을가진사용자입니다", rating = 3, text = "보통이에요"),
    )

    @Test
    fun 모든_화면이_모든_크기에서_잘리지_않는다() {
        val manyPlaces = (0 until 20).map { androidPlaceDto("$it", if (it == 0) "아주 긴 가게 이름이 들어가는 숭실대입구역 2번 출구 앞 본점 라멘집" else "가게$it") }
        val listVm = mainVm(listOf(manyPlaces.take(15), manyPlaces.drop(15)),
            mapOf("1" to PlaceStats(3, 13, mapOf("kiosk" to 2, "bar_seat" to 1, "quiet" to 1))))
        val emptyVm = mainVm(listOf(emptyList<Any>()))
        val offlineVm = mainVm(listOf(IOException("offline")))
        listOf(listVm, emptyVm, offlineVm).forEach { vm ->
            composeRule.runOnUiThread { vm.search("") }
            composeRule.waitUntil(10_000) { !vm.loading && !vm.statsLoading }
        }

        val screens = listOf(
            Screen("onboarding", listOf("가기 전에 미리 확인")) {
                OnboardingPageContent(R.raw.screen_04, "가기 전에 미리 확인",
                    "키오스크 주문이 되는지, 1인 좌석이 있는지 확인하고 다른 혼밥러들의 후기를 읽어보세요.")
            },
            Screen("get_started", listOf("계정 만들기", "이미 계정이 있어요")) { GetStarted() },
            Screen("login", listOf("이메일 주소", "비밀번호", "로그인", "계정이 없으신가요?")) { LogInPage() },
            Screen("register", listOf("이름", "계정 만들기")) { LogInPage(startWithRegister = true) },
            Screen("main_list", listOf("음식점 검색", "음식점 20곳", "더 보기")) { MainPage(viewModel = listVm) },
            Screen("main_empty", listOf("검색 결과가 없어요", "라멘")) { MainPage(viewModel = emptyVm) },
            Screen("main_offline", listOf("인터넷 연결을 확인해주세요", "다시 시도", "검색으로 돌아가기")) { MainPage(viewModel = offlineVm) },
            Screen("detail_loaded", listOf("혼밥러들의 리뷰", "보통이에요", "리뷰 쓰기", "카카오맵에서 보기")) {
                PlaceDetailScreen(
                    name = "아주 긴 가게 이름이 들어가는 숭실대입구역 2번 출구 앞 본점 라멘집",
                    subtitle = "서울 동작구 상도로 369 · 라멘 · 350m",
                    uiState = DetailUiState.Loaded(PlaceStats(5, 21, mapOf("kiosk" to 3, "quiet" to 1)), reviews)
                )
            },
            Screen("detail_empty", listOf("아직 리뷰가 없어요", "첫 리뷰 쓰기")) {
                PlaceDetailScreen("멘야 소라", "서울 동작구 상도로 369 · 라멘 · 350m", DetailUiState.Loaded(PlaceStats(), emptyList()))
            },
            Screen("detail_error", listOf("다시 시도")) {
                PlaceDetailScreen("멘야 소라", "라멘 · 350m", DetailUiState.Error("네트워크 연결을 확인해주세요."))
            },
            Screen("write_review", listOf("한 줄 평", "리뷰 등록")) {
                WriteReviewScreen("아주 긴 가게 이름이 들어가는 숭실대입구역 2번 출구 앞 본점 라멘집", "라멘 · 350m", "서울 동작구 상도로 369")
            },
            Screen("favorite_list", listOf("저장한 장소", "멘야 소라")) { FavoriteScreen(places = listOf(Place("1", "멘야 소라", "음식점 > 일식 > 라멘", "", "", "", 37.0, 127.0, "", "350"))) },
            Screen("favorite_empty", listOf("아직 저장한 곳이 없어요", "음식점 찾아보기")) { FavoriteScreen(places = emptyList()) },
            Screen("profile", listOf("내 프로필", "로그아웃", "오늘혼밥 v1.0")) { MyProfileScreen() },
        )

        var current by mutableStateOf(devices.first() to screens.first())
        composeRule.setContent {
            val (device, screen) = current
            key(device, screen.name) {
                DeviceConfigurationOverride(
                    DeviceConfigurationOverride.ForcedSize(DpSize(device.w.dp, device.h.dp)) then
                        DeviceConfigurationOverride.FontScale(device.font)
                ) {
                    HonbapTheme { screen.content() }
                }
            }
        }

        val problems = mutableListOf<String>()
        for (screen in screens) for (device in devices) {
            composeRule.runOnUiThread { current = device to screen }
            composeRule.mainClock.advanceTimeBy(500)
            // ViewModel은 실제 디스패처에서 돌기 때문에 첫 텍스트가 나올 때까지 잠깐 기다림
            runCatching { composeRule.waitUntil(3_000) { composeRule.onAllNodes(hasText(screen.mustReach.first())).fetchSemanticsNodes().isNotEmpty() } }
            composeRule.waitForIdle()
            save("${screen.name}__${device.name}")

            for (text in screen.mustReach) {
                val issue = reachIssue(text)
                if (issue != null) problems += "${screen.name} @ ${device.name}: '$text' $issue"
            }
        }

        File(outDir, "report.txt").writeText(problems.joinToString("\n").ifEmpty { "OK" })
        if (problems.isNotEmpty()) fail("레이아웃 문제 ${problems.size}건:\n" + problems.joinToString("\n"))
    }

    /** 스크롤해서라도 노드 전체가 화면 안에 보이면 null, 아니면 문제 설명. 같은 글자가 여러 개면 맨 아래 것(보통 버튼)을 봄 */
    private fun reachIssue(text: String): String? {
        val all = composeRule.onAllNodes(hasText(text))
        val count = all.fetchSemanticsNodes().size
        if (count == 0) return "없음"
        val node = all[count - 1]
        runCatching { node.performScrollTo() }
        composeRule.waitForIdle()
        val n = node.fetchSemanticsNode()
        val root = composeRule.onRoot().fetchSemanticsNode().boundsInRoot
        val b = n.boundsInRoot
        val fullH = n.size.height.toFloat()
        return when {
            b.height < 1f -> "화면 밖이거나 완전히 가려짐"
            b.height + 1f < fullH -> "일부 잘림 (보이는 높이 ${b.height.toInt()}/${fullH.toInt()}px)"
            b.bottom > root.bottom + 1f || b.right > root.right + 1f -> "화면 밖으로 나감"
            else -> null
        }
    }

    private fun save(name: String) {
        runCatching {
            val bmp = composeRule.onRoot().captureToImage().asAndroidBitmap()
            File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 90, it) }
        }
    }
}
