package com.itos.coui.stepper

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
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
import com.itos.coui.text.couiTextStyle
import com.itos.coui.theme.CouiTheme
import kotlin.math.roundToInt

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
    val textStyle = remember(density, primary) {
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
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        StepperButton(decrease = true, enabled = enabled && current > minimum,
            container = container, tint = if (enabled) primary else divider, dark = dark,
            description = stringResource(R.string.coui_stepper_decrease)) { step(-unit) }
        Spacer(Modifier.width(12.dp))
        BasicText(current.toString(), Modifier.width(indicatorWidth), style = textStyle)
        Spacer(Modifier.width(12.dp))
        StepperButton(decrease = false, enabled = enabled && current < maximum,
            container = container, tint = if (enabled) primary else divider, dark = dark,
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
    val pressed by source.collectIsPressedAsState()
    val feedback by animateFloatAsState(if (pressed && enabled) 1f else 0f, tween(120), label = "stepperPress")
    Box(Modifier.size(32.dp).semantics { contentDescription = description }.clip(CircleShape)
        .background(container)
        .clickable(source, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
        .drawBehind {
            // ?couiColorPress：日间 #1F000000，夜间 #33FFFFFF。
            if (feedback > 0f) drawCircle(if (dark) Color(0x33FFFFFF) else Color(0x1F000000), alpha = feedback)
            val scale = size.minDimension / 32f
            val start = Offset(9.2f * scale, 16f * scale)
            val end = Offset(22.8f * scale, 16f * scale)
            val strokeWidth = 1.6f * scale
            drawLine(tint, start, end, strokeWidth = strokeWidth, cap = StrokeCap.Round)
            if (!decrease) {
                drawLine(tint, Offset(16f * scale, 9.2f * scale), Offset(16f * scale, 22.8f * scale),
                    strokeWidth = strokeWidth, cap = StrokeCap.Round)
            }
        })
}
