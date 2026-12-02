package com.example.honbap.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.honbap.ui.theme.BgSurface
import com.example.honbap.ui.theme.HonbapShapes
import com.example.honbap.ui.theme.HonbapTextStyles
import com.example.honbap.ui.theme.Tomato
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val DeleteButtonWidth = 64.dp
private val DeleteButtonGap = 10.dp

/**
 * 왼쪽으로 밀면 카드가 옆으로 비켜나고 오른쪽에 작은 빨간 '삭제' 버튼이 보임.
 * 카드는 사라지지 않고, 버튼을 눌러야 [onDelete]가 호출됨. 반대로 밀거나 [revealed]가 false가 되면 닫힘
 * 한 번에 한 카드만 열리도록 열림 상태는 바깥에서 관리
 */
@Composable
fun SwipeToRevealDelete(
    revealed: Boolean,
    onRevealedChange: (Boolean) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val revealPx = with(LocalDensity.current) { (DeleteButtonWidth + DeleteButtonGap).toPx() }
    val offset = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    // 바깥에서 닫으면(다른 카드를 열었을 때 등) 애니메이션으로 따라감
    LaunchedEffect(revealed) {
        offset.animateTo(if (revealed) -revealPx else 0f)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(DeleteButtonWidth)
                .fillMaxHeight()
                // 닫혀 있을 때 카드의 둥근 모서리 사이로 비치지 않게 숨김
                .alpha((-offset.value / revealPx).coerceIn(0f, 1f))
                .background(Tomato, HonbapShapes.xl)
                .then(
                    // 닫혀 있을 땐 눌리지도, TalkBack에 읽히지도 않게 함 (카드의 '삭제' 동작으로 대신 지울 수 있음)
                    if (revealed) Modifier.clickable(role = Role.Button, onClickLabel = "삭제") { onDelete() }
                    else Modifier.clearAndSetSemantics {}
                )
        ) {
            Text(text = "삭제", style = HonbapTextStyles.captionBold, color = BgSurface)
        }

        Box(
            modifier = Modifier
                .offset { IntOffset(offset.value.roundToInt(), 0) }
                .pointerInput(revealPx) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            val open = offset.value < -revealPx / 2
                            scope.launch { offset.animateTo(if (open) -revealPx else 0f) }
                            onRevealedChange(open)
                        },
                        onDragCancel = {
                            scope.launch { offset.animateTo(if (revealed) -revealPx else 0f) }
                        }
                    ) { change, dragAmount ->
                        change.consume()
                        scope.launch { offset.snapTo((offset.value + dragAmount).coerceIn(-revealPx, 0f)) }
                    }
                }
                // 스와이프를 못 하는 사용자(TalkBack 등)도 지울 수 있게
                .semantics {
                    customActions = listOf(CustomAccessibilityAction("삭제") { onDelete(); true })
                }
        ) {
            content()
        }
    }
}
