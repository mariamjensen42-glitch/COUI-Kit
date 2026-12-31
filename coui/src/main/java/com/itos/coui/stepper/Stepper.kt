package com.itos.coui.stepper

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.itos.coui.R
import com.itos.coui.effect.couiStateMask
import com.itos.coui.input.isCouiTouchCancelled
import com.itos.coui.motion.couiPressMotion
import com.itos.coui.motion.rememberCouiPressMotion
import com.itos.coui.text.couiTextStyle
import com.itos.coui.theme.CouiTheme
import kotlin.math.roundToInt
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 原厂数值步进器：左右各一个 32dp 圆形按钮，中间为 18sp 数值。
 * [value] 超出 [minimum]..[maximum] 时按原厂模型夹紧显示；按钮只提交夹紧后的新值。
 * 最小/最大值沿用原厂 [-999, 9999] 边界，[unit] 可为负数但需保持上下限有效。
 */
@Composable
fun Stepper(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    minimum: Int = -999,
    maximum: Int = 9999,
    unit: Int = 1,
    enabled: Boolean = true,
) {
    require(minimum in -999..9999) { "minimum 必须在原厂范围 -999..9999 内" }
    require(maximum in -999..9999) { "maximum 必须在原厂范围 -999..9999 内" }
    require(maximum >= minimum) { "maximum 不能小于 minimum" }
    val dark = CouiTheme.isDark
    val current = value.coerceIn(minimum, maximum)
    val primary = CouiTheme.colorScheme.onSurface
    val divider = CouiTheme.colorScheme.outlineVariant
    val container = if (dark) Color(0x1AFFFFFF) else Color(0x14000000)
    val view = LocalView.current
    val density = LocalDensity.current
    // 原厂在每次测量前按 maximum 的位数测量最宽数字；TextView 的精确宽度覆盖 minWidth=44dp。
    val indicatorWidth: Dp = remember(maximum, density) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            textSize = with(density) { 18.sp.toPx() }
        }
        val widest = (0..9).maxByOrNull { paint.measureText(it.toString()) } ?: 0
        val digits = maximum.toString().length.coerceAtLeast(1)
        val widthPx = paint.measureText(widest.toString().repeat(digits)).roundToInt()
        with(density) { widthPx.toDp() }
    }
    val textStyle = remember(density, primary, divider, enabled) {
        val pixels = with(density) { 18.sp.toPx() }
        // COUIStepperViewTextDefStyle 只覆盖字号、颜色和字族，行距保持 TextView 默认。
        couiTextStyle(Typeface.create("sans-serif-medium", Typeface.NORMAL), 500, pixels, 1f,
            includeFontPadding = true, density = density).copy(color = if (enabled) primary else divider,
            textAlign = TextAlign.Center)
    }
    fun step(delta: Int) {
        view.performHapticFeedback(308)
        val next = (current + delta).coerceIn(minimum, maximum)
        if (next != current) onValueChange(next)
    }
    val canDecrease = enabled && current > minimum
    val canIncrease = enabled && current < maximum
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        StepperButton(decrease = true, enabled = canDecrease,
            container = container, tint = if (canDecrease) primary else divider, dark = dark,
            description = stringResource(R.string.coui_stepper_decrease)) { step(-unit) }
        Spacer(Modifier.width(12.dp))
        BasicText(current.toString(), Modifier.width(indicatorWidth), style = textStyle)
        Spacer(Modifier.width(12.dp))
        StepperButton(decrease = false, enabled = canIncrease,
            container = container, tint = if (canIncrease) primary else divider, dark = dark,
            description = stringResource(R.string.coui_stepper_increase)) { step(unit) }
    }
}

@Composable
private fun StepperButton(
    decrease: Boolean,
    enabled: Boolean,
    container: Color,
    tint: Color,
    dark: Boolean,
    description: String,
    onClick: () -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val press = rememberCouiPressMotion()
    val step = rememberUpdatedState(onClick)
    Box(Modifier.size(32.dp).semantics { contentDescription = description }
        .couiPressMotion(press, enabled, cancelOnConsumedMove = true)
        .graphicsLayer {
            scaleX = press.scale.value
            scaleY = press.scale.value
        }
        .clip(CircleShape)
        .background(container)
        .then(couiStateMask(source, enabled, sharedMaskVisible = false, dark = dark))
        .clickable(source, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
        // 内层先处理指针，外层 clickable 保留键盘和无障碍单步操作。
        .pointerInput(source, enabled) {
            if (enabled) coroutineScope {
                val scope = this
                awaitEachGesture {
                    val down = awaitFirstDown()
                    down.consume()
                    val interaction = PressInteraction.Press(down.position)
                    source.tryEmit(interaction)
                    var repeated = false
                    var released = false
                    val repeat = scope.launch {
                        delay(viewConfiguration.longPressTimeoutMillis)
                        repeated = true
                        while (true) {
                            step.value()
                            delay(100L)
                        }
                    }
                    try {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Main)
                            val change = event.changes.singleOrNull { it.id == down.id } ?: break
                            if (event.isCouiTouchCancelled() || change.isConsumed || event.changes.size != 1) break
                            if (!change.pressed) {
                                change.consume()
                                released = true
                                if (!repeated) step.value()
                                break
                            }
                            if (!repeated && (change.position - down.position).getDistance() > viewConfiguration.touchSlop) break
                            if (awaitPointerEvent(PointerEventPass.Final).changes.any { it.isConsumed }) break
                        }
                    } finally {
                        repeat.cancel()
                        source.tryEmit(if (released) PressInteraction.Release(interaction)
                            else PressInteraction.Cancel(interaction))
                    }
                }
            }
        }
        .drawWithCache {
            // 加号是单条闭合路径，避免半透明禁用色在交点叠加。
            val plus = if (decrease) null else Path().apply {
                fillType = PathFillType.EvenOdd
                moveTo(16.799f, 9.2f)
                cubicTo(16.799f, 8.758f, 16.44f, 8.4f, 15.998f, 8.4f)
                cubicTo(15.557f, 8.4f, 15.198f, 8.758f, 15.198f, 9.2f)
                lineTo(15.198f, 15.2f)
                lineTo(9.198f, 15.2f)
                cubicTo(8.757f, 15.2f, 8.398f, 15.558f, 8.398f, 16f)
                cubicTo(8.398f, 16.442f, 8.757f, 16.8f, 9.198f, 16.8f)
                lineTo(15.198f, 16.8f)
                lineTo(15.198f, 22.8f)
                cubicTo(15.198f, 23.242f, 15.557f, 23.6f, 15.998f, 23.6f)
                cubicTo(16.44f, 23.6f, 16.799f, 23.242f, 16.799f, 22.8f)
                lineTo(16.799f, 16.8f)
                lineTo(22.798f, 16.8f)
                cubicTo(23.24f, 16.8f, 23.598f, 16.442f, 23.598f, 16f)
                cubicTo(23.598f, 15.558f, 23.24f, 15.2f, 22.798f, 15.2f)
                lineTo(16.799f, 15.2f)
                close()
            }
            onDrawBehind {
                scale(size.minDimension / 32f, pivot = Offset.Zero) {
                    if (plus != null) drawPath(plus, tint)
                    else drawLine(tint, Offset(9.199f, 16f), Offset(22.799f, 16f), 1.6f, StrokeCap.Round)
                }
            }
        })
}
