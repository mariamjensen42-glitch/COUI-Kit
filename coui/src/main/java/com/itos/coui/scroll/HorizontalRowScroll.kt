package com.itos.coui.scroll

import android.animation.ValueAnimator
import android.view.Choreographer
import android.view.ViewConfiguration
import android.view.animation.AnimationUtils
import android.view.animation.PathInterpolator
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.semantics.ScrollAxisRange
import androidx.compose.ui.semantics.horizontalScrollAxisRange
import androidx.compose.ui.semantics.scrollBy
import androidx.compose.ui.semantics.semantics
import androidx.dynamicanimation.animation.FloatValueHolder
import androidx.dynamicanimation.animation.SpringAnimation
import androidx.dynamicanimation.animation.SpringForce
import com.itos.coui.input.isCouiTouchCancelled
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

internal class HorizontalRowScroll(
    animationLevel: Int,
    initialPosition: Int = 0,
    private var initialized: Boolean = false,
    private val centerSelection: Boolean = false,
) {
    private var centering: ValueAnimator? = null
    var position by mutableIntStateOf(initialPosition)
        private set
    var maximum by mutableIntStateOf(0)
        private set
    private var viewport = 0
    private var padding = 0
    private var contentWidth = 0
    private var lefts = IntArray(0)
    private var widths = IntArray(0)
    private var layoutRtl: Boolean? = null
    private var lastSelectedKey: Any? = null
    private var lastSelectedIndex = -1
    private var frameTime = 0L
    private var frameSeconds = 0.016f
    private var nominalFrameSeconds = 0.016f
    private var animationStartMillis = 0L
    private var screenWidth = 1
    private var disposed = false
    private val physics = CouiScrollPhysics(animationLevel)
    private val holder = FloatValueHolder()
    private val selection = SpringAnimation(holder).apply {
        spring = SpringForce().apply {
            stiffness = ((2.0 * PI / 0.4f) * (2.0 * PI / 0.4f)).toFloat()
            dampingRatio = 0.8f
        }
        addUpdateListener { _, value, _ -> position = value.roundToInt().coerceIn(0, maximum) }
    }
    private val choreographer = Choreographer.getInstance()
    private val frame = object : Choreographer.FrameCallback {
        override fun doFrame(time: Long) {
            if (disposed || !physics.running) return
            frameSeconds = if (frameTime == 0L) frameSeconds else (time - frameTime) / 1_000_000_000f
            frameTime = time
            val old = position
            physics.update(frameSeconds, (AnimationUtils.currentAnimationTimeMillis() - animationStartMillis).toFloat())
            var next = physics.current
            if (next < 0 || next > maximum) {
                val edge = if (next < 0) 0 else maximum
                val raw = next - edge
                val distance = screenWidth * 0.3731f
                next = edge + ((raw * distance).toDouble() / sqrt((distance * distance + raw * raw).toDouble())).toInt()
            }
            if ((old >= 0 && next < 0) || (old <= maximum && next > maximum)) {
                physics.returnToBounds(next, maximum, preserveVelocity = true)
            }
            position = if (maximum == 0) 0 else next
            if (physics.running) choreographer.postFrameCallback(this)
        }
    }

    fun layout(viewport: Int, padding: Int, contentWidth: Int, lefts: IntArray, widths: IntArray, rtl: Boolean,
        selectedKey: Any?, selectedIndex: Int, page: Float? = null) {
        val firstLayout = !initialized
        val selectionChanged = layoutRtl != null && (lastSelectedKey != selectedKey || lastSelectedIndex != selectedIndex)
        val layoutChanged = layoutRtl != null && (this.viewport != viewport || this.padding != padding ||
            this.contentWidth != contentWidth || layoutRtl != rtl ||
            !this.lefts.contentEquals(lefts) || !this.widths.contentEquals(widths))
        this.viewport = viewport
        this.padding = padding
        this.contentWidth = contentWidth
        this.lefts = lefts
        this.widths = widths
        val oldMaximum = maximum
        maximum = max(0, contentWidth - (viewport - padding * 2).coerceAtLeast(0))
        if (maximum == 0) {
            stopScroll()
            position = 0
        } else if ((!initialized && rtl) || (layoutRtl != null && layoutRtl != rtl)) position = if (rtl) maximum else 0
        else if (maximum != oldMaximum) {
            stopScroll()
            position = position.coerceIn(0, maximum)
        }
        layoutRtl = rtl
        lastSelectedKey = selectedKey
        lastSelectedIndex = selectedIndex
        initialized = true
        if (centerSelection && maximum > 0 && (page != null || firstLayout || layoutChanged || selectionChanged)) {
            stopScroll()
            val anchor = page ?: selectedIndex.toFloat()
            val index = anchor.toInt().coerceIn(lefts.indices)
            val next = min(index + 1, lefts.lastIndex)
            val center = lefts[index] + widths[index] / 2
            val shift = ((widths[index] + widths[next]) * .5f * (anchor - index)).toInt()
            val target = (center + (if (rtl) -shift else shift) + padding - viewport / 2).coerceIn(0, maximum)
            if (page != null || firstLayout || !selectionChanged) position = target
            else if (position != target) {
                centering = ValueAnimator.ofInt(position, target).apply {
                    duration = 300L
                    interpolator = PathInterpolator(.33f, 0f, .67f, 1f)
                    addUpdateListener { position = it.animatedValue as Int }
                    start()
                }
            }
        } else if (!centerSelection && (selectionChanged || layoutChanged)) {
            stopScroll()
            reveal(selectedIndex)
        }
    }

    fun stopScroll() {
        centering?.cancel()
        centering = null
        physics.stop()
        choreographer.removeFrameCallback(frame)
        frameTime = 0L
        selection.cancel()
    }

    fun setRefreshRate(rate: Float) {
        require(rate.isFinite() && rate > 0f) { "显示刷新率必须为有限正值" }
        nominalFrameSeconds = (1_000_000_000f / rate).toLong() / 1_000_000f / 1000f
    }

    fun drag(delta: Int, screenWidth: Int) {
        selection.cancel()
        val over = when { position < 0 -> position; position > maximum -> position - maximum; else -> 0 }
        val actual = if (over == 0) delta else (((1f - min(abs(over).toFloat() / screenWidth, 1f)) * delta / 5f) * 2f).toInt()
        if (maximum > 0) position += actual
    }

    fun release(fingerVelocity: Int, minimumVelocity: Int, screenWidth: Int) {
        // 同一帧的点击可能已启动选中露出，不能再启动一条竞争的回弹。
        if (disposed || maximum == 0 || selection.isRunning || centering?.isRunning == true) return
        this.screenWidth = screenWidth.coerceAtLeast(1)
        val speed = abs(fingerVelocity.toLong())
        val fling = speed > minimumVelocity && (position in 1 until maximum ||
            position > maximum && fingerVelocity >= 1500 || position < 0 && fingerVelocity <= -1500)
        if (fling) physics.fling(position, -fingerVelocity, nominalFrameSeconds)
        else physics.returnToBounds(position, maximum, initialVelocity = if (speed > minimumVelocity) -fingerVelocity.toFloat() else null)
        frameTime = System.nanoTime()
        animationStartMillis = AnimationUtils.currentAnimationTimeMillis()
        choreographer.removeFrameCallback(frame)
        if (physics.running) choreographer.postFrameCallback(frame)
    }

    fun reveal(index: Int) {
        if (index !in lefts.indices) return
        val extent = (viewport - padding * 2).coerceAtLeast(0)
        val visibleLeft = position
        val visibleRight = position + extent
        val left = lefts[index]
        val right = left + widths[index]
        val target = when {
            left < visibleLeft -> left
            right > visibleRight -> right - extent
            else -> return
        }.coerceIn(0, maximum)
        stopScroll()
        holder.value = position.toFloat()
        selection.setStartValue(position.toFloat())
        selection.setStartVelocity(0f)
        selection.animateToFinalPosition(target.toFloat())
    }

    fun scrollBy(delta: Float) {
        stopScroll()
        position = (position + delta.roundToInt()).coerceIn(0, maximum)
    }

    fun dispose() {
        disposed = true
        stopScroll()
    }
}


internal fun Modifier.horizontalRowInput(
    scroll: HorizontalRowScroll,
    enabled: Boolean,
    rtl: Boolean,
    screenWidth: Int,
    configuration: ViewConfiguration,
): Modifier = this
    .semantics {
        horizontalScrollAxisRange = ScrollAxisRange({ scroll.position.toFloat() }, { scroll.maximum.toFloat() }, rtl)
        if (enabled) scrollBy { x, _ -> scroll.scrollBy(if (rtl) -x else x); true }
    }
    .pointerInput(scroll, enabled, screenWidth, configuration) {
        if (!enabled) return@pointerInput
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            scroll.stopScroll()
            var fingerVelocity = 0
            try {
                val tracker = VelocityTracker()
                tracker.addPosition(down.uptimeMillis, down.position)
                val dragged = awaitHorizontalTouchSlopOrCancellation(down.id) { change, over ->
                    scroll.drag(-over.toInt(), screenWidth)
                    change.consume()
                } ?: return@awaitEachGesture
                tracker.addPosition(dragged.uptimeMillis, dragged.position)
                var pointer = dragged.id
                var lastX = dragged.position.x.toInt()
                var released = false
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Main)
                    if (event.isCouiTouchCancelled()) break
                    var change = event.changes.firstOrNull { it.id == pointer }
                    if (change == null || !change.pressed) {
                        val replacement = event.changes.firstOrNull { it.pressed }
                        if (replacement == null) {
                            if (change != null) tracker.addPosition(change.uptimeMillis, change.position)
                            released = true
                            break
                        }
                        change = replacement
                        pointer = change.id
                        lastX = change.position.x.toInt()
                        tracker.resetTracking()
                    }
                    if (change.isConsumed) break
                    tracker.addPosition(change.uptimeMillis, change.position)
                    val x = change.position.x.toInt()
                    scroll.drag(lastX - x, screenWidth)
                    lastX = x
                    change.consume()
                }
                if (released) {
                    fingerVelocity = tracker.calculateVelocity().x.roundToInt().coerceIn(
                        -configuration.scaledMaximumFlingVelocity, configuration.scaledMaximumFlingVelocity)
                }
            } finally {
                // 未超过拖动阈值的 UP/CANCEL 也必须恢复被 DOWN 中断的越界回弹。
                scroll.release(fingerVelocity, configuration.scaledMinimumFlingVelocity, screenWidth)
            }
        }
    }
