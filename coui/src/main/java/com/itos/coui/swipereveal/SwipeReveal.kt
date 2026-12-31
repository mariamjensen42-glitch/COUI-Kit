package com.itos.coui.swipereveal

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import com.itos.coui.R
import com.itos.coui.input.isCouiTouchCancelled
import kotlin.math.roundToInt

private val RevealSettle = spring<Float>(dampingRatio = 1f, stiffness = 200f)
private const val FlingThresholdPx = 1000f

/**
 * 朝逻辑起始侧拖动前景，在逻辑末端露出行操作。松手后请求宿主更新 [expanded]。
 * 父级须提供有限宽度。[actionWidth] 必须是正有限值，实际宽度受行宽约束，行高由 [content] 决定。
 * [actions] 的布尔值仅在操作区展开到位时为 true，应传给其中控件的 enabled 参数。
 * 宿主负责多行互斥、操作提交和删除。
 */
@Composable
fun SwipeReveal(
    modifier: Modifier = Modifier,
    expanded: Boolean,
    actionWidth: Dp,
    onExpandedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
    actions: @Composable BoxScope.(Boolean) -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    require(actionWidth.value.isFinite() && actionWidth.value > 0f) { "侧滑操作区宽度必须为正有限值" }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val latestOnExpandedChange by rememberUpdatedState(onExpandedChange)
    val open = expanded && enabled
    val latestOpen by rememberUpdatedState(open)
    val label = stringResource(if (open) R.string.coui_swipe_hide_actions else R.string.coui_swipe_show_actions)
    BoxWithConstraints(modifier.fillMaxWidth().clipToBounds()) {
        require(constraints.hasBoundedWidth) { "侧滑操作行需要有限的父级宽度" }
        val width = with(LocalDensity.current) { actionWidth.coerceAtMost(maxWidth).roundToPx() }
        var reveal by remember { mutableFloatStateOf(if (open) width.toFloat() else 0f) }
        var dragging by remember { mutableStateOf(false) }
        var settleRequest by remember { mutableIntStateOf(0) }
        LaunchedEffect(open, width, dragging, settleRequest) {
            if (!dragging) {
                val request = settleRequest
                val target = if (open) width.toFloat() else 0f
                animate(reveal, target, animationSpec = RevealSettle) { value, _ ->
                    if (!dragging && request == settleRequest) reveal = value
                }
            }
        }
        val input = if (enabled && width > 0) Modifier.pointerInput(width, rtl) {
            val direction = if (rtl) 1f else -1f
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                val tracker = VelocityTracker()
                tracker.addPosition(down.uptimeMillis, down.position)
                try {
                    val start = awaitHorizontalTouchSlopOrCancellation(down.id) { change, over ->
                        dragging = true
                        reveal = (reveal + over * direction).coerceIn(0f, width.toFloat())
                        change.consume()
                    } ?: return@awaitEachGesture
                    tracker.addPosition(start.uptimeMillis, start.position)
                    val pointer = start.id
                    while (true) {
                        val event = awaitPointerEvent()
                        if (event.isCouiTouchCancelled()) break
                        val change = event.changes.firstOrNull { it.id == pointer } ?: break
                        if (change.isConsumed) break
                        tracker.addPosition(change.uptimeMillis, change.position)
                        if (!change.pressed) {
                            val velocity = tracker.calculateVelocity().x * direction
                            val target = when {
                                velocity > FlingThresholdPx -> true
                                velocity < -FlingThresholdPx -> false
                                else -> reveal > width * 0.5f
                            }
                            if (target != latestOpen) latestOnExpandedChange(target)
                            break
                        }
                        val delta = change.position.x - change.previousPosition.x
                        reveal = (reveal + delta * direction).coerceIn(0f, width.toFloat())
                        change.consume()
                    }
                } finally {
                    if (dragging) {
                        dragging = false
                        settleRequest++
                    }
                }
            }
        } else Modifier
        Box(Modifier.fillMaxWidth().then(input)) {
            val visibleWidth = reveal.roundToInt().coerceIn(0, width)
            if (visibleWidth > 0) {
                Box(Modifier.matchParentSize(), contentAlignment = Alignment.CenterEnd) {
                    Box(
                        Modifier.clipToBounds().layout { measurable, constraints ->
                            val child = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
                            layout(visibleWidth, child.height) {
                                child.placeRelative(visibleWidth - width, 0)
                            }
                        },
                        contentAlignment = Alignment.Center,
                    ) {
                        actions(open && !dragging && visibleWidth == width)
                    }
                }
            }
            val semantics = if (enabled && width > 0) Modifier.semantics(mergeDescendants = true) {
                customActions = listOf(CustomAccessibilityAction(label) {
                    latestOnExpandedChange(!latestOpen)
                    true
                })
            } else Modifier
            Box(
                Modifier.fillMaxWidth().offset { IntOffset(-visibleWidth, 0) }.then(semantics),
                content = content,
            )
        }
    }
}
