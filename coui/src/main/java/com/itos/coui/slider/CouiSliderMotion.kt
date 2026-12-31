package com.itos.coui.slider

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.view.animation.PathInterpolator
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.itos.coui.motion.CouiSeekBarFling
import com.itos.coui.motion.CouiSpring
import com.itos.coui.motion.inverseRubber
import com.itos.coui.motion.rubber
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.roundToInt
import kotlin.math.ulp

/** 移植 COUISeekBarAdvanced / SectionAnimationHandler, 逻辑进度与绘制位置分别维护。 */
internal class CouiSliderMotion(
    private val range: ClosedFloatingPointRange<Float>,
    private val steps: Int,
    private val section: Boolean,
    private val density: Float,
    initialStart: Float?,
    initialEnd: Float,
    private val minSeparation: Float,
    private val onValueChange: (Float, Float) -> Unit,
    private val onValueChangeFinished: () -> Unit,
    private val feedback: (Int, Boolean) -> Unit,
) {
    private val intervals = steps + 1
    private val span = range.endInclusive - range.start
    private val stretchFraction = if (span > 0f) minOf(minSeparation / span * 0.5f, 0.2f) else 0f
    private var lastExternalStart = initialStart
    private var lastExternalEnd = initialEnd
    private var limits = range
    private var pendingRelease = false
    private var downX = 0f
    private var dragOffset = 0f
    private var anchorSection = -1
    private var anchorX = 0f
    private var direction = 0
    private var lastFingerX = 0f
    private var fingerOffset = 0f
    private var dragAnimValue = 0f
    private var dragAnimStart = 0f
    private var dragAnimEnd = Float.NaN
    private var fastRelease = false
    private var bumpingEnd = false
    private var transition: ValueAnimator? = null
    private var dragSnap: ValueAnimator? = null
    private val fling = CouiSeekBarFling()
    private var pressed = false
    private var dragging = false

    val height: CouiSpring = CouiSpring(0f) {
        // 关闭系统动画时首个积分帧可直接到达终点；该帧交给结束监听退场，运行中重定向会丢失待定目标。
        if (pendingRelease && heightFraction >= 0.5f && height.value < 100f) {
            consumePendingRelease()
        }
    }
    val thumbRadius = CouiSpring(RestThumbRadius)
    val texture = CouiSpring(0f)
    val thumbCover = CouiSpring(100f)
    val position = CouiSpring(0f)
    val glitter = CouiSpring(0f)
    val isRange = initialStart != null
    var startValue by mutableFloatStateOf(initialStart ?: range.start)
        private set
    var endValue by mutableFloatStateOf(initialEnd.coerceIn(range))
        private set
    var activeStart by mutableStateOf(false)
        private set
    var length by mutableFloatStateOf(0f)
        private set
    val heightFraction: Float get() = (height.value / 100f).coerceIn(0f, 1f)
    val visualStart: Float get() = if (activeStart) visualFraction else normalize(startValue)
    val visualEnd: Float get() = if (activeStart) normalize(endValue) else visualFraction
    private val value: Float get() = if (activeStart) startValue else endValue
    private val fraction: Float get() = normalize(value)
    private val minFraction: Float get() = if (isRange && !activeStart) normalize(limits.start) else 0f
    private val maxFraction: Float get() = if (activeStart) normalize(limits.endInclusive) else 1f
    private val visualFraction: Float
        get() {
            if (stretchFraction == 0f || length <= 0f) return normalizePosition(position.value)
            val visual = position.value / length
            return if (activeStart) visual.coerceIn(0f, maxFraction + stretchFraction)
                else visual.coerceIn(minFraction - stretchFraction, 1f)
        }

    fun syncValue(start: Float?, end: Float) {
        if (start == lastExternalStart && end == lastExternalEnd) return
        lastExternalStart = start
        lastExternalEnd = end
        val nextStart = start ?: range.start
        val nextEnd = end.coerceIn(range)
        // 调用方可以把等分档位转成整数, 不让该回传反复打断同一档的视觉动画。
        if (nextStart == startValue && nextEnd == endValue) return
        if (steps > 0 && index(normalize(nextStart)) == index(normalize(startValue)) &&
            index(normalize(nextEnd)) == index(normalize(endValue))) return
        cancelGesture()
        startValue = nextStart
        endValue = nextEnd
        limits = allowedRange(activeStart)
        position.snapTo(fraction * length)
    }

    // 只收窄可到达的端点，步长始终由整条轨道决定。
    fun allowedRange(start: Boolean): ClosedFloatingPointRange<Float> {
        if (!isRange) return range
        val other = if (start) endValue else startValue
        var limit = (if (start) other - minSeparation else other + minSeparation).coerceIn(range)
        if (steps > 0 || section) {
            val nearest = index(normalize(limit))
            val candidate = valueAt(nearest.toFloat() / intervals)
            val fits = if (start) hasSliderSeparation(candidate, other, minSeparation)
                else hasSliderSeparation(other, candidate, minSeparation)
            val tick = if (fits) nearest else if (start) nearest - 1 else nearest + 1
            limit = valueAt(tick.coerceIn(0, intervals).toFloat() / intervals)
        }
        return if (start) range.start..limit else limit..range.endInclusive
    }

    fun semanticSteps(bounds: ClosedFloatingPointRange<Float>): Int {
        if (!isRange || steps == 0) return steps
        return (index(normalize(bounds.endInclusive)) - index(normalize(bounds.start)) - 1).coerceAtLeast(0)
    }

    fun resize(nextLength: Float) {
        if (nextLength == length) return
        cancelGesture()
        stopPositionAnimations()
        length = nextLength.coerceAtLeast(0f)
        position.snapTo(fraction * length)
    }

    fun press(fingerX: Float): Boolean {
        stopPositionAnimations()
        resetAnchor()
        var canDrag = true
        if (isRange) {
            val startX = visualStart * length
            val endX = visualEnd * length
            val startDistance = abs(fingerX - startX)
            val endDistance = abs(fingerX - endX)
            selectThumb(startDistance < endDistance || startX == endX && fingerX < startX)
            canDrag = minOf(startDistance, endDistance) <= ThumbTouchSize * density / 2f
        }
        pressed = true
        dragging = false
        pendingRelease = false
        bumpingEnd = false
        downX = fingerX
        dragOffset = 0f
        height.animateTo(100f, 0.5f, onEnd = ::consumePendingRelease)
        thumbRadius.animateTo(8f, 0.5f, 0.3f, minimumChange = 1f / density)
        texture.animateTo(100f, 0.3f)
        thumbCover.snapTo(100f)
        thumbCover.animateTo(0f, 0.5f)
        return canDrag
    }

    fun drag(fingerX: Float, velocity: Float) {
        if (!pressed || length <= 0f) return
        if (isRange && !dragging) {
            // 重合时等横拖方向明确后再锁定端点，保留按下位置与滑块中心的偏移。
            if (startValue == endValue) selectThumb(fingerX < downX)
            val thumbX = visualFraction * length
            val bound = clampPosition(thumbX)
            // 回弹中重新按住时，从可见位移反推手指位置，避免首帧重复施加阻力。
            dragOffset = downX - bound - inverseRubber(thumbX - bound, StretchRatio, stretchFraction * length)
            downX -= dragOffset
        }
        dragging = true
        val requested = fingerX - dragOffset
        val x = clampPosition(requested)
        val stretching = pastSeparation(requested, x)
        if (section && !stretching) {
            dragSection(x)
        } else {
            if (section) {
                // 超过最后一档后停止吸附。反向拖回时，从边界档位重新计算跨档距离。
                if (anchorSection >= 0) resetAnchor()
                downX = x
            }
            setFraction(normalizePosition(x), vibrate = true)
            val target = if (stretching) x + rubber(requested - x, StretchRatio, stretchFraction * length) else x
            // 原厂 FlexibleFollowHand 使用千分比, 首次远距离拖动也走同一响应时间。
            position.animateTo(target, 0.15f, minimumChange = length / 1000f)
        }
        if (x < length) bumpingEnd = false
        if (!section && x >= length && velocity > 0f && !bumpingEnd) startGlitter(velocity)
    }

    fun release(fingerX: Float, velocity: Float, frameSeconds: Float) {
        if (!pressed) return
        releaseAppearance()
        pressed = false
        if (!dragging) {
            val target = quantize(normalizePosition(fingerX)).coerceIn(minFraction, maxFraction)
            if (section) {
                setFraction(target, vibrate = true)
                animateSection(target * length, 200L)
            } else {
                if (target != fraction && (target == minFraction || target == maxFraction)) feedback(306, false)
                position.animateTo(target * length, 0.3f, onFrame = {
                    setFraction(normalizePosition(it), vibrate = false, truncate = true)
                }) {
                    setFraction(target, vibrate = false)
                    onValueChangeFinished()
                }
            }
            return
        }
        dragging = false
        val requested = fingerX - dragOffset
        val x = clampPosition(requested)
        if (pastSeparation(requested, x)) {
            position.animateTo(x, 0.3f, 0.15f, minimumChange = length / 1000f, onEnd = onValueChangeFinished)
        } else if (section) {
            if (dragSnap?.isRunning == true) {
                fastRelease = true
            } else {
                val segment = length / intervals
                val target = (index(fraction) + ((x - fraction * length) / segment).toInt())
                    .coerceIn(0, intervals)
                snapSection(target)
                resetAnchor()
            }
        } else {
            position.snapTo(x)
            setFraction(normalizePosition(x), vibrate = true)
            if (abs(velocity) >= 100f) startFling(velocity.coerceIn(-8000f, 8000f), frameSeconds)
            else finishDrag()
        }
    }

    fun cancelGesture() {
        if (pressed) releaseAppearance()
        pressed = false
        dragging = false
        fastRelease = false
        stopPositionAnimations()
        resetAnchor()
        if (isRange) position.snapTo(fraction * length)
    }

    fun setFromAction(start: Boolean, nextValue: Float) {
        cancelGesture()
        selectThumb(start)
        setFraction(quantize(normalize(nextValue)), vibrate = true)
        position.snapTo(fraction * length)
        onValueChangeFinished()
    }

    fun dispose() {
        pressed = false
        pendingRelease = false
        stopPositionAnimations()
        listOf(height, thumbRadius, texture, thumbCover, position, glitter).forEach { it.cancel() }
    }

    private fun selectThumb(start: Boolean) {
        limits = allowedRange(start)
        if (activeStart == start) return
        activeStart = start
        position.snapTo(fraction * length)
    }

    private fun finishDrag() {
        if (isRange && steps > 0) position.snapTo(fraction * length)
        onValueChangeFinished()
    }

    private fun releaseAppearance() {
        if (height.isRunning && heightFraction < 0.5f) {
            pendingRelease = true
        } else {
            pendingRelease = false
            height.animateTo(0f, 0.5f)
        }
        thumbRadius.animateTo(RestThumbRadius, 0.5f, minimumChange = 1f / density)
        texture.animateTo(0f, 0.3f)
        thumbCover.animateTo(100f, 0.3f)
    }

    private fun consumePendingRelease() {
        if (!pendingRelease) return
        pendingRelease = false
        height.animateTo(0f, 0.5f)
    }

    private fun dragSection(x: Float) {
        val segment = length / intervals
        if (anchorSection < 0) {
            anchorSection = index(normalizePosition(downX))
            anchorX = anchorSection * segment
            setFraction(anchorSection.toFloat() / intervals, vibrate = true)
            position.snapTo(anchorX)
            direction = if (x < anchorX) -1 else 1
            lastFingerX = x
            return
        }
        val nextDirection = when {
            x > lastFingerX + 0.5f -> 1
            x < lastFingerX - 0.5f -> -1
            else -> 0
        }
        if (nextDirection != 0 && nextDirection == -direction) {
            direction = nextDirection
            if (anchorSection != index(fraction)) {
                anchorSection = index(fraction)
                anchorX = anchorSection * segment
                dragAnimValue = 0f
            }
            dragSnap?.cancel()
        }
        fingerOffset = x - anchorX
        val crossed = ((fingerOffset + if (fingerOffset >= 0f) 0.1f else -0.1f) / segment).toInt()
        val offset = crossed * segment
        if ((anchorSection + crossed).coerceIn(0, intervals) != index(fraction)) {
            startDragSnap(anchorX + offset)
        } else if (dragSnap?.isRunning != true) {
            position.snapTo(clampPosition(anchorX + offset + (fingerOffset - offset) * 0.6f))
        }
        lastFingerX = x
    }

    private fun startDragSnap(target: Float) {
        if (position.value == target || dragSnap?.isRunning == true && dragAnimEnd == target) return
        dragSnap?.cancel()
        dragAnimStart = anchorX
        dragAnimEnd = target
        dragSnap = ValueAnimator.ofFloat(dragAnimValue, target - anchorX).apply {
            duration = 100L
            interpolator = DragInterpolator
            addUpdateListener {
                dragAnimValue = it.animatedValue as Float
                val x = clampPosition(dragAnimStart + dragAnimValue * 0.4f + fingerOffset * 0.6f)
                position.snapTo(x)
                val selected = if (dragAnimEnd > dragAnimStart) (x / (length / intervals)).roundToInt()
                    else ceil(x / (length / intervals)).toInt()
                setFraction(selected.coerceIn(0, intervals).toFloat() / intervals, vibrate = true)
            }
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    if (fastRelease) {
                        fastRelease = false
                        val targetSection = index(normalizePosition(lastFingerX))
                        resetAnchor()
                        snapSection(targetSection)
                    }
                }
            })
            start()
        }
    }

    private fun snapSection(target: Int) {
        setFraction(target.toFloat() / intervals, vibrate = false)
        val x = fraction * length
        if (abs(position.value - x) < 0.5f) {
            position.snapTo(x)
            onValueChangeFinished()
        } else animateSection(x, 150L)
    }

    private fun animateSection(target: Float, durationMs: Long) {
        transition?.cancel()
        transition = ValueAnimator.ofFloat(position.value, target).apply {
            duration = durationMs
            addUpdateListener { position.snapTo(it.animatedValue as Float) }
            addListener(object : AnimatorListenerAdapter() {
                private var cancelled = false
                override fun onAnimationCancel(animation: Animator) { cancelled = true }
                override fun onAnimationEnd(animation: Animator) {
                    if (!cancelled) onValueChangeFinished()
                }
            })
            start()
        }
    }

    private fun startFling(initialVelocity: Float, frameSeconds: Float) {
        fling.start(position.value, initialVelocity, frameSeconds, onFrame = { x, speed ->
            val clamped = clampPosition(x)
            if (x >= length && !bumpingEnd) startGlitter(speed)
            position.snapTo(clamped)
            setFraction(normalizePosition(clamped), vibrate = false)
            x == clamped
        }, onEnd = ::finishDrag)
    }

    private fun startGlitter(velocity: Float) {
        bumpingEnd = true
        glitter.animateTo(0f, 0.6f, velocity = abs(velocity))
    }

    private fun setFraction(next: Float, vibrate: Boolean, truncate: Boolean = false) {
        val raw = next.coerceIn(0f, 1f)
        val selected = if (steps > 0 || section) {
            val i = if (truncate) (raw * intervals).toInt() else index(raw)
            i.toFloat() / intervals
        } else raw
        val nextValue = when {
            !isRange -> range.start + span * selected
            selected <= minFraction -> limits.start
            selected >= maxFraction -> limits.endInclusive
            else -> valueAt(selected).coerceIn(limits)
        }
        if (value == nextValue) return
        if (activeStart) startValue = nextValue else endValue = nextValue
        onValueChange(startValue, endValue)
        val boundary = selected <= minFraction || selected >= maxFraction
        if (vibrate && (section || dragging || boundary)) {
            feedback(if (boundary) 306 else if (section) 308 else 305, section)
        }
    }

    private fun stopPositionAnimations() {
        fastRelease = false
        transition?.cancel()
        dragSnap?.cancel()
        position.cancelComplete()
        fling.cancel()
    }

    private fun resetAnchor() {
        fastRelease = false
        dragSnap?.cancel()
        anchorSection = -1
        anchorX = 0f
        direction = 0
        fingerOffset = 0f
        dragAnimValue = 0f
        dragAnimStart = 0f
        dragAnimEnd = Float.NaN
        lastFingerX = 0f
    }

    private fun valueAt(fraction: Float): Float = when (fraction) {
        0f -> range.start
        1f -> range.endInclusive
        else -> range.start + span * fraction
    }

    private fun pastSeparation(requested: Float, clamped: Float): Boolean =
        stretchFraction > 0f && (if (activeStart) requested > clamped else requested < clamped)

    private fun clampPosition(x: Float): Float = x.coerceIn(minFraction * length, maxFraction * length)
    private fun normalize(next: Float): Float = if (span > 0f) ((next - range.start) / span).coerceIn(0f, 1f) else 0f
    private fun normalizePosition(x: Float): Float = when {
        length <= 0f -> fraction
        x <= minFraction * length -> minFraction
        x >= maxFraction * length -> maxFraction
        else -> x / length
    }

    private fun index(next: Float): Int = (next * intervals).roundToInt().coerceIn(0, intervals)
    private fun quantize(next: Float): Float = if (steps > 0 || section) index(next).toFloat() / intervals else next

    companion object {
        const val RestThumbRadius = 6f
        const val ThumbTouchSize = 48f
        private const val StretchRatio = 0.55f
        private val DragInterpolator = PathInterpolator(0f, 0f, 0.25f, 1f)
    }
}

// 例如 0.9f - 0.8f 略小于 0.1f。按端点的浮点精度比较，避免把相邻的合法档位再推开一档。
internal fun hasSliderSeparation(start: Float, end: Float, minimum: Float): Boolean {
    val gap = end - start
    return gap >= minimum || gap > 0f && minimum - gap <= maxOf(start.ulp, end.ulp)
}
