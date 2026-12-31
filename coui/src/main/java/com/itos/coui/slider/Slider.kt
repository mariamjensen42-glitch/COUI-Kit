package com.itos.coui.slider

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.VelocityTracker
import android.view.View
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.itos.coui.R
import com.itos.coui.effect.SpotlightPreset
import com.itos.coui.effect.rememberCouiSpotlight
import com.itos.coui.input.isCouiTouchCancelled
import com.itos.coui.motion.CouiTouchMotion
import com.itos.coui.shape.CouiCapsuleShape
import com.itos.coui.theme.CouiTheme
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * steps 是内部等分点数, showTickMarks 独立决定是否使用 SectionSeekBar 的点位与吸附。
 * [hapticEnabled] 默认为 true；设为 false 时关闭内置滑动、边界与分段吸附触感反馈。
 * 不采样背景, 不依赖 Oplus SDK; 宿主提供配色、深浅色和轨道 Shape。
 */
@Composable
fun Slider(
    modifier: Modifier = Modifier,
    value: Float,
    onValueChange: (Float) -> Unit,
    colors: CouiSliderColors? = null,
    dark: Boolean = CouiTheme.isDark,
    shape: Shape = CouiCapsuleShape,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    showTickMarks: Boolean = false,
    enabled: Boolean = true,
    hapticEnabled: Boolean = true,
    onValueChangeFinished: () -> Unit = {},
) {
    SliderContent(
        modifier, null, value, { _, end -> onValueChange(end) }, valueRange, 0f, steps, showTickMarks,
        enabled, hapticEnabled, onValueChangeFinished, colors, dark, shape,
    )
}

/**
 * 双端滑条。点击轨道移动最近的滑块，只有从滑块起拖才能调整端点。重合时按拖动方向选择端点。
 * [value] 必须是 [valueRange] 内有序的有限区间，间距至少为 [minSeparation]（与数值同单位）。
 * [valueRange] 的端点和跨度必须有限，跨度与 [minSeparation] 均非负。[steps] 是全轨内部等分点数，
 * 须为非负且小于 Int.MAX_VALUE。间距落在两档之间时，取满足间距的最近档位。
 * 继续向内拖动时滑块有阻力，越过边界的部分不吸附、不改变选中值。松手后回弹至最近的合法位置。
 * [onValueChange] 实时返回完整区间，宿主应立即更新 [value]。惯性或吸附结束后触发
 * [onValueChangeFinished]，取消不提交。参数不合法时抛出 [IllegalArgumentException]。
 */
@Composable
fun RangeSlider(
    modifier: Modifier = Modifier,
    value: ClosedFloatingPointRange<Float>,
    onValueChange: (ClosedFloatingPointRange<Float>) -> Unit,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    minSeparation: Float = 0f,
    steps: Int = 0,
    showTickMarks: Boolean = false,
    enabled: Boolean = true,
    hapticEnabled: Boolean = true,
    onValueChangeFinished: () -> Unit = {},
    colors: CouiSliderColors? = null,
    dark: Boolean = CouiTheme.isDark,
    shape: Shape = CouiCapsuleShape,
) {
    require(minSeparation.isFinite() && minSeparation >= 0f &&
        hasSliderSeparation(valueRange.start, valueRange.endInclusive, minSeparation)) {
        "最小间距必须为非负有限值且不超过滑条跨度"
    }
    require(value.start in valueRange && value.endInclusive in valueRange &&
        hasSliderSeparation(value.start, value.endInclusive, minSeparation)) {
        "选中区间必须在滑条范围内，且两端有序并满足最小间距"
    }
    SliderContent(
        modifier, value.start, value.endInclusive, { start, end -> onValueChange(start..end) },
        valueRange, minSeparation, steps, showTickMarks, enabled, hapticEnabled, onValueChangeFinished, colors, dark, shape,
    )
}

@Composable
private fun SliderContent(
    modifier: Modifier,
    startValue: Float?,
    endValue: Float,
    onValueChange: (Float, Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    minSeparation: Float,
    steps: Int,
    showTickMarks: Boolean,
    enabled: Boolean,
    hapticEnabled: Boolean,
    onValueChangeFinished: () -> Unit,
    colors: CouiSliderColors?,
    dark: Boolean,
    shape: Shape,
) {
    val resolvedColors = colors ?: CouiSliderDefaults.colors(CouiTheme.colorSchemeFor(dark).controlAccent, dark, enabled)
    require(steps >= 0 && steps < Int.MAX_VALUE) { "内部等分点数必须非负且小于 Int.MAX_VALUE" }
    require(endValue.isFinite() && valueRange.start.isFinite() && valueRange.endInclusive.isFinite()) {
        "滑条数值和范围端点必须有限"
    }
    val span = valueRange.endInclusive - valueRange.start
    require(span >= 0f && span.isFinite()) { "滑条跨度必须为非负有限值" }
    val interactive = enabled && span > minSeparation
    val density = LocalDensity.current.density
    val layoutDirection = LocalLayoutDirection.current
    val rtl = layoutDirection == LayoutDirection.Rtl
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val onChange by rememberUpdatedState(onValueChange)
    val onFinished by rememberUpdatedState(onValueChangeFinished)
    val hapticOn by rememberUpdatedState(hapticEnabled)
    val motion = remember(valueRange, minSeparation, steps, showTickMarks, density, view) {
        CouiSliderMotion(
            valueRange, steps, showTickMarks, density, startValue, endValue, minSeparation,
            { start, end -> onChange(start, end) }, { onFinished() },
        ) { code, section ->
            if (hapticOn) performSliderHaptic(view, code, section)
        }
    }
    val touch = remember(scope, density) { CouiTouchMotion(scope, density, deformationEnabled = false) }
    val renderer = remember(density, shape, layoutDirection) { CouiSliderRenderer(density, shape, layoutDirection) }
    val (spotlightInput, drawSpotlight) = rememberCouiSpotlight(
        interactive = interactive,
        preset = SpotlightPreset.OpaqueMedium1,
        dark = dark,
    )
    SideEffect {
        motion.syncValue(startValue, endValue)
        if (!interactive) {
            motion.cancelGesture()
            touch.release(Offset.Zero)
        }
    }
    DisposableEffect(motion) {
        onDispose { motion.dispose() }
    }
    DisposableEffect(touch, renderer) {
        onDispose {
            touch.dispose()
            renderer.dispose()
        }
    }
    val keyIncrement = span / if (steps > 0 || showTickMarks) steps + 1 else 100
    fun Modifier.thumbInput(start: Boolean): Modifier {
        val bounds = motion.allowedRange(start)
        val current = if (start) motion.startValue else if (motion.isRange) motion.endValue else endValue
        val adjustable = interactive && bounds.endInclusive > bounds.start
        return progressSemantics(current.coerceIn(bounds), bounds, motion.semanticSteps(bounds))
            .semantics {
                if (!adjustable) disabled()
                setProgress { next ->
                    if (!adjustable || !next.isFinite()) false
                    else {
                        motion.setFromAction(start, next)
                        true
                    }
                }
            }
            .onKeyEvent { event ->
                if (!adjustable || event.type != KeyEventType.KeyDown) return@onKeyEvent false
                val value = if (start) motion.startValue else motion.endValue
                val next = when (event.key) {
                    Key.DirectionLeft -> value + keyIncrement * if (rtl) 1f else -1f
                    Key.DirectionRight -> value + keyIncrement * if (rtl) -1f else 1f
                    Key.DirectionUp -> value + keyIncrement
                    Key.DirectionDown -> value - keyIncrement
                    Key.MoveHome -> bounds.start
                    Key.MoveEnd -> bounds.endInclusive
                    else -> return@onKeyEvent false
                }
                motion.setFromAction(start, next)
                true
            }
            .focusable(adjustable)
    }
    Box(
        modifier
            .defaultMinSize(minWidth = 144.dp, minHeight = 48.dp)
            .then(if (motion.isRange) Modifier else Modifier.thumbInput(start = false))
            .onSizeChanged { motion.resize(it.width - 28f * density) }
            .pointerInput(motion, touch, interactive, rtl) {
                if (!interactive) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown()
                    if (motion.length <= 0f) return@awaitEachGesture
                    val tracker = VelocityTracker.obtain()
                    val downTime = down.uptimeMillis
                    var active = down.id
                    var pointerOffset = 0f
                    var origin = down.position
                    var dragging = false
                    var completed = false
                    fun fingerX(x: Float): Float {
                        val local = x - pointerOffset - touch.translationX.value - 14f * density
                        return if (rtl) motion.length - local else local
                    }
                    try {
                        tracker.addChange(downTime, down)
                        val canDrag = motion.press(fingerX(down.position.x))
                        touch.begin(down.position, size)
                        while (true) {
                            val event = awaitPointerEvent()
                            if (event.isCouiTouchCancelled()) break
                            val tracked = event.changes.firstOrNull { it.id == active } ?: break
                            val next = if (!tracked.pressed) event.changes.firstOrNull { it.pressed } else null
                            if (next != null) {
                                pointerOffset += next.position.x - tracked.position.x
                                origin += next.position - tracked.position
                                touch.switchPointer(tracked.position, next.position)
                                active = next.id
                                tracker.clear()
                                tracker.addChange(downTime, next)
                                continue
                            }
                            if (tracked.isConsumed) break
                            val delta = tracked.position - origin
                            if (!canDrag && delta.getDistance() > viewConfiguration.touchSlop) break
                            if (!tracked.pressed) {
                                val local = fingerX(tracked.position.x)
                                val inside = tracked.position.x in 0f..size.width.toFloat() &&
                                    tracked.position.y in 0f..size.height.toFloat()
                                if (dragging || inside) {
                                    val refreshRate = view.display?.refreshRate?.takeIf { it > 0f } ?: 60f
                                    if (dragging) motion.drag(local, tracker.xVelocity * if (rtl) -1f else 1f)
                                    motion.release(local, tracker.xVelocity * if (rtl) -1f else 1f, 1f / refreshRate)
                                    tracked.consume()
                                } else motion.cancelGesture()
                                touch.release(Offset(tracker.xVelocity * 0.0003f, 0f))
                                completed = true
                                break
                            }
                            tracker.addChange(downTime, tracked)
                            tracker.computeCurrentVelocity(1000, 8000f)
                            if (!dragging && abs(delta.y) > viewConfiguration.touchSlop && abs(delta.y) > abs(delta.x)) break
                            if (canDrag && abs(delta.x) >= 5f) touch.move(Offset(tracked.position.x, down.position.y))
                            if (dragging || abs(delta.x) > viewConfiguration.touchSlop) {
                                dragging = true
                                motion.drag(fingerX(tracked.position.x), tracker.xVelocity * if (rtl) -1f else 1f)
                                tracked.consume()
                            }
                        }
                    } finally {
                        tracker.recycle()
                        if (!completed) {
                            motion.cancelGesture()
                            touch.release(Offset.Zero)
                        }
                    }
                }
            },
    ) {
        if (motion.isRange) {
            repeat(2) { index ->
                val start = index == 0
                val label = stringResource(if (start) R.string.coui_slider_lower else R.string.coui_slider_upper)
                Spacer(
                    Modifier.align(Alignment.CenterStart)
                        .offset {
                            val fraction = if (start) motion.visualStart else motion.visualEnd
                            val x = 14.dp.toPx() + motion.length * fraction
                            // 两端重合时保留各自的无障碍焦点区域。
                            val inset = if (start) 32.dp else 16.dp
                            IntOffset((x - inset.toPx()).roundToInt(), 0)
                        }
                        .size(CouiSliderMotion.ThumbTouchSize.dp)
                        .semantics { contentDescription = label }
                        .thumbInput(start),
                )
            }
        }
        Canvas(
            Modifier.matchParentSize()
                .graphicsLayer {
                    translationX = touch.translationX.value
                    compositingStrategy = if (drawSpotlight == null) CompositingStrategy.Auto else CompositingStrategy.Offscreen
                }
                .then(spotlightInput),
        ) {
            val canvas = drawContext.canvas.nativeCanvas
            renderer.draw(canvas, size.height, motion, resolvedColors, interactive, rtl, if (showTickMarks) steps + 1 else 0)
            if (drawSpotlight != null) {
                val checkpoint = canvas.save()
                renderer.clipTrack(canvas)
                drawSpotlight()
                canvas.restoreToCount(checkpoint)
            }
        }
    }
}

private fun VelocityTracker.addChange(downTime: Long, change: PointerInputChange) {
    for (sample in change.historical) {
        val event = MotionEvent.obtain(downTime, sample.uptimeMillis, MotionEvent.ACTION_MOVE, sample.position.x, sample.position.y, 0)
        addMovement(event)
        event.recycle()
    }
    val action = when {
        !change.previousPressed -> MotionEvent.ACTION_DOWN
        else -> MotionEvent.ACTION_MOVE
    }
    val event = MotionEvent.obtain(downTime, change.uptimeMillis, action, change.position.x, change.position.y, 0)
    addMovement(event)
    event.recycle()
}

private fun performSliderHaptic(view: View, code: Int, section: Boolean) {
    if (view.performHapticFeedback(code)) return
    if (section && code == 308 && view.performHapticFeedback(302)) return
    val standard = when {
        code == 306 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> HapticFeedbackConstants.GESTURE_END
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE ->
            if (section) HapticFeedbackConstants.SEGMENT_TICK else HapticFeedbackConstants.SEGMENT_FREQUENT_TICK
        else -> HapticFeedbackConstants.CLOCK_TICK
    }
    view.performHapticFeedback(standard)
}
