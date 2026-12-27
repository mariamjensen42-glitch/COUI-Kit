package com.itos.coui.pager

import android.view.ViewConfiguration
import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.animateTo
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.gestures.TargetedFlingBehavior
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerScope
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalViewConfiguration
import com.itos.coui.scroll.rememberAxisOverscrollEffect
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * 水平整页分页器。宿主用 rememberPagerState 持有位置，标签点击调用 [animateToTab]。
 * [userScrollEnabled] 控制手势和无障碍翻页，不影响程序跳转。
 */
@Composable
fun Pager(
    modifier: Modifier = Modifier,
    state: PagerState,
    userScrollEnabled: Boolean = true,
    hapticFeedbackEnabled: Boolean = true,
    key: ((Int) -> Any)? = null,
    content: @Composable PagerScope.(Int) -> Unit,
) {
    val platform = ViewConfiguration.get(LocalContext.current)
    val original = LocalViewConfiguration.current
    val slop = platform.scaledPagingTouchSlop.toFloat()
    val paging = remember(original, slop) {
        object : androidx.compose.ui.platform.ViewConfiguration by original {
            override val touchSlop = slop
        }
    }
    val dpi = LocalConfiguration.current.densityDpi.coerceAtLeast(1)
    val minimum = platform.scaledMinimumFlingVelocity
    val fling = remember(state, dpi, minimum) { PageSnap(state, dpi, minimum) }
    val edge = rememberAxisOverscrollEffect(hapticFeedbackEnabled, horizontal = true)
    CompositionLocalProvider(LocalViewConfiguration provides paging) {
        HorizontalPager(
            state = state,
            modifier = modifier.clipToBounds(),
            beyondViewportPageCount = if (state.pageCount > 1) 1 else 0,
            userScrollEnabled = userScrollEnabled,
            flingBehavior = fling,
            overscrollEffect = edge,
            key = key,
        ) { index ->
            // 分页阈值只属于父容器，页内的点击、拖动和长按仍读取宿主配置。
            CompositionLocalProvider(LocalViewConfiguration provides original) { content(index) }
        }
    }
}

/** 按 COUITabLayoutMediator 的点击路径滚动，保留中间页和正在进行的偏移。 */
suspend fun PagerState.animateToTab(index: Int) {
    require(index in 0 until pageCount) { "目标页超出分页范围" }
    scroll {
        val width = layoutInfo.pageSize
        if (width <= 0) {
            updateCurrentPage(index)
            return@scroll
        }
        val distance = ((index - currentPage - currentPageOffsetFraction) * width).roundToInt()
        if (distance == 0) return@scroll
        updateTargetPage(index)
        val pages = abs(distance).toFloat() / width
        val duration = when {
            pages <= 1f -> 350
            pages > 3f -> 650
            else -> (350f + pages / 3f * 300f).toInt()
        }
        movePages(distance, duration, TabEase) {}
    }
}

private val TabEase = CubicBezierEasing(.3f, 0f, .1f, 1f)
private val Decelerate = Easing { 1f - (1f - it) * (1f - it) }
private val Quintic = Easing { val x = it - 1f; 1f + x * x * x * x * x }

private class PageSnap(
    private val state: PagerState,
    private val dpi: Int,
    private val minimum: Int,
) : TargetedFlingBehavior {
    override suspend fun ScrollScope.performFling(
        initialVelocity: Float,
        onRemainingDistanceUpdated: (Float) -> Unit,
    ): Float {
        val width = state.layoutInfo.pageSize
        if (width <= 0 || state.pageCount == 0) return 0f
        val offset = (state.currentPageOffsetFraction * width).roundToInt()
        if (offset == 0) return 0f
        val speed = initialVelocity.toInt()
        val fling = abs(speed) > minimum
        // PagerSnapHelper 从当前可见的两个页中心挑选速度所指的一侧，慢拖取最近中心。
        val step = when {
            fling && speed > 0 && offset > 0 -> 1
            fling && speed < 0 && offset < 0 -> -1
            fling -> 0
            offset * 2 > width -> 1
            offset * 2 <= -width -> -1
            else -> 0
        }
        val target = (state.currentPage + step).coerceIn(0, state.pageCount - 1)
        val distance = (target - state.currentPage) * width - offset
        if (fling) {
            val time = minOf(100, ceil(abs(distance) * (100f / dpi)).toInt())
            movePages(distance, ceil(time / .3356f).toInt(), Decelerate, onRemainingDistanceUpdated)
        } else {
            val duration = ((1f + abs(distance).toFloat() / width) * 300f).toInt().coerceAtMost(2000)
            movePages(distance, duration, Quintic, onRemainingDistanceUpdated)
        }
        return 0f
    }
}

private suspend fun ScrollScope.movePages(distance: Int, duration: Int, easing: Easing, remaining: (Float) -> Unit) {
    var previous = 0
    remaining(distance.toFloat())
    AnimationState(0f).animateTo(distance.toFloat(), tween(duration, easing = easing)) {
        val position = value.roundToInt()
        val delta = (position - previous).toFloat()
        previous = position
        val consumed = scrollBy(delta)
        remaining((distance - position).toFloat())
        if (abs(delta - consumed) > .5f) cancelAnimation()
    }
}
