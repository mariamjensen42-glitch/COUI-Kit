package com.itos.coui.badge

import android.graphics.Paint
import android.graphics.Typeface
import android.text.TextPaint
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.itos.coui.R
import com.itos.coui.shape.couiRoundRectPath
import com.itos.coui.theme.CouiColor
import com.itos.coui.theme.CouiTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

private const val BadgeScaleDurationMillis = 520
private const val BadgeRollDurationMillis = 517
private const val BadgeFadeDurationMillis = 150
private val BadgeMoveEase = CubicBezierEasing(0.3f, 0f, 0.1f, 1f)
private val BadgeFadeEase = Easing { fraction -> (1f - cos(fraction * PI).toFloat()) / 2f }

/**
 * 消息角标。[count] 为空显示红点，为零时隐藏，达到 1000 后显示三个点。负数会抛出异常。
 * 可独立放在列表行内，也可传入 [anchor]，在图标的顶部末端叠放角标。
 * [visible] 为 false 时只保留 [anchor] 及其布局空间。点击和未读状态由宿主管理。
 * [outlined] 开启后使用 1 dp 描边（默认白色，取 [contentColor]）：红点为实色圆核外加 1 dp 白边，独立显示时
 * 外径 16 dp，叠放在图标上时按图标档位使用 6/8/12 dp 圆核（外径 8/10/14 dp）；数字档为胶囊内缩 1 dp 的实色
 * 圆角矩形，独立显示时高 16 dp，叠放在图标上时小/中档高 18 dp、大档高 20 dp，文字仍居中绘制；三点溢出规则不变。
 * [contentDescription] 默认描述完整数量，父级已播报时可传 null。
 */
@Composable
fun Badge(
    modifier: Modifier = Modifier,
    count: Int? = null,
    contentDescription: String? = badgeDescription(count),
    visible: Boolean = true,
    outlined: Boolean = false,
    dark: Boolean = CouiTheme.isDark,
    color: Color = if (dark) CouiColor.Night.RED else CouiColor.Day.RED,
    contentColor: Color = Color.White,
    anchor: (@Composable () -> Unit)? = null,
) {
    require(count == null || count >= 0) { "消息角标数量不能为负数" }
    val showMark = visible && count != 0
    val scale = remember { Animatable(1f) }
    var renderedShow by remember { mutableStateOf(showMark) }
    var initialized by remember { mutableStateOf(false) }
    LaunchedEffect(showMark) {
        if (!initialized) {
            initialized = true
            return@LaunchedEffect
        }
        if (showMark) {
            renderedShow = true
            scale.snapTo(0f)
            scale.animateTo(1f, tween(BadgeScaleDurationMillis, easing = BadgeMoveEase))
        } else {
            scale.animateTo(0f, tween(BadgeScaleDurationMillis, easing = BadgeMoveEase))
            renderedShow = false
        }
    }
    var previousCount by remember { mutableIntStateOf(count ?: 0) }
    var targetCount by remember { mutableIntStateOf(count ?: 0) }
    val roll = remember { Animatable(1f) }
    val fade = remember { Animatable(1f) }
    LaunchedEffect(count) {
        val next = count ?: 0
        val previous = targetCount
        if (previous > 0 && next > 0 && previous != next && showMark) {
            previousCount = previous
            targetCount = next
            roll.snapTo(0f)
            fade.snapTo(0f)
            launch { roll.animateTo(1f, tween(BadgeRollDurationMillis, easing = BadgeMoveEase)) }
            launch {
                fade.animateTo(1f, tween(BadgeFadeDurationMillis, easing = BadgeFadeEase))
                previousCount = next
            }
        } else {
            roll.snapTo(1f)
            fade.snapTo(1f)
            previousCount = next
            targetCount = next
        }
    }
    val rolling = previousCount > 0 && targetCount > 0 && previousCount != targetCount && roll.value < 1f
    val oldAlpha = if (rolling) 1f - fade.value else 0f
    val newAlpha = if (rolling) fade.value else 1f
    if (!showMark && anchor == null) return
    Layout(
        modifier = modifier,
        content = {
            if (anchor != null) Box { anchor() }
            if (renderedShow) {
                val description = if (contentDescription == null) Modifier else Modifier.semantics {
                    this.contentDescription = contentDescription
                }
                Spacer(description.graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                }.badgeMark(count, previousCount, oldAlpha, newAlpha, color, contentColor, outlined))
            }
        },
    ) { measurables, constraints ->
        val icon = if (anchor == null) null else measurables.first().measure(
            constraints.copy(minWidth = 0, minHeight = 0)
        )
        val side = if (icon == null) 0 else minOf(icon.width, icon.height)
        val large = side >= 50.dp.roundToPx()
        // 原厂 COUIRedDotFrameLayout 按短边档位选择红点直径与矩形图标的外扩留白。
        val small = side < 36.dp.roundToPx()
        val dotDiameter = when {
            icon == null -> if (outlined) 16.dp.roundToPx() else 6.dp.roundToPx()
            large -> 12.dp.roundToPx()
            small -> 6.dp.roundToPx()
            else -> 8.dp.roundToPx()
        }
        val outset = when {
            icon == null -> 0
            count == null -> when {
                large -> 4.dp.roundToPx()
                small -> 1.dp.roundToPx()
                else -> 2.dp.roundToPx()
            }
            small || large -> 6.dp.roundToPx()
            else -> 3.dp.roundToPx()
        }
        val baseHeight = when {
            count == null -> dotDiameter
            large -> 18.dp.roundToPx()
            else -> 16.dp.roundToPx()
        }
        // 原厂 COUIRedDotFrameLayout 给描边档位额外加 2 dp 直径/高度；独立显示保持 COUIHintRedDot 默认尺寸。
        val markHeight = baseHeight + if (outlined && icon != null) 2.dp.roundToPx() else 0
        fun numberWidth(value: Int): Int = when {
            value <= 0 -> 16.dp.roundToPx()
            value < 10 -> markHeight
            value in 100..999 -> 26.dp.roundToPx()
            else -> 20.dp.roundToPx()
        }
        val targetWidth = if (count == null) markHeight else numberWidth(count)
        val markWidth = if (rolling) {
            lerp(numberWidth(previousCount).toFloat(), targetWidth.toFloat(), roll.value).roundToInt()
        } else {
            targetWidth
        }
        val mark = if (renderedShow) measurables.last().measure(Constraints.fixed(markWidth, markHeight)) else null
        val frameWidth = maxOf(icon?.width ?: 0, markWidth) + outset
        val frameHeight = maxOf(icon?.height ?: 0, markHeight) + outset
        val width = constraints.constrainWidth(frameWidth)
        val height = constraints.constrainHeight(frameHeight)
        layout(width, height) {
            val start = (width - frameWidth).coerceAtLeast(0) / 2
            val top = (height - frameHeight).coerceAtLeast(0) / 2
            icon?.placeRelative(start, top + minOf(outset, (height - icon.height).coerceAtLeast(0)))
            mark?.placeRelative(start + minOf(width, frameWidth) - markWidth, top)
        }
    }
}

@Composable
private fun badgeDescription(count: Int?): String? = when {
    count == null -> stringResource(R.string.coui_badge_notification)
    count > 0 -> pluralStringResource(R.plurals.coui_badge_notifications, count, count)
    else -> null
}

private fun Modifier.badgeMark(
    count: Int?,
    previousCount: Int,
    oldAlpha: Float,
    newAlpha: Float,
    color: Color,
    contentColor: Color,
    outlined: Boolean,
) = drawWithCache {
    if (count == null && !outlined) {
        onDrawBehind { drawCircle(color) }
    } else if (count == null) {
        val strokeWidth = 1.dp.toPx()
        val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            this.strokeWidth = strokeWidth
            this.color = contentColor.toArgb()
        }
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color.toArgb() }
        onDrawBehind {
            val canvas = drawContext.canvas.nativeCanvas
            canvas.drawCircle(center.x, center.y, size.minDimension / 2f - strokeWidth / 2f, ring)
            val fillRadius = size.height / 2f - strokeWidth
            if (fillRadius > 0f) canvas.drawCircle(center.x, center.y, fillRadius, fill)
        }
    } else {
        val strokeWidth = 1.dp.roundToPx().toFloat()
        val path = couiRoundRectPath(size, (size.minDimension.toInt() / 2).toFloat())
        val innerPath = if (outlined && size.width > 2 * strokeWidth && size.height > 2 * strokeWidth) {
            couiRoundRectPath(
                Size(size.width - 2 * strokeWidth, size.height - 2 * strokeWidth),
                ((size.minDimension - 2 * strokeWidth).toInt() / 2).coerceAtLeast(0).toFloat(),
            )
        } else null
        val paint = TextPaint().apply {
            isAntiAlias = true
            this.color = contentColor.toArgb()
            textSize = 10.dp.roundToPx().toFloat()
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }
        val metrics = paint.fontMetricsInt
        val baseline = (size.height - metrics.ascent - metrics.descent) / 2f
        val diameter = 2.dp.roundToPx().toFloat()
        val spacing = 2.dp.roundToPx()
        onDrawBehind {
            drawPath(path, if (outlined) contentColor else color)
            val canvas = drawContext.canvas.nativeCanvas
            if (innerPath != null) {
                val save = canvas.save()
                canvas.translate(strokeWidth, strokeWidth)
                drawPath(innerPath, color)
                canvas.restoreToCount(save)
            }
            // 原厂数字分支在 count >= 1000 时直接画三个白点；文本分支再按字宽判断是否改画三个圆。
            fun drawNumber(value: Int, alpha: Float) {
                if (alpha <= 0f || value <= 0) return
                paint.alpha = (alpha * 255).roundToInt().coerceIn(0, 255)
                val text = value.toString()
                val textWidth = paint.measureText(text)
                if (value >= 1000 || textWidth >= paint.measureText("1000")) {
                    for (i in -1..1) {
                        canvas.drawCircle(center.x + i * (diameter + spacing), center.y, diameter / 2f, paint)
                    }
                } else {
                    canvas.drawText(text, (size.width - textWidth) / 2f, baseline, paint)
                }
            }
            if (oldAlpha > newAlpha) {
                drawNumber(previousCount, oldAlpha)
                drawNumber(count, newAlpha)
            } else {
                drawNumber(count, newAlpha)
                drawNumber(previousCount, oldAlpha)
            }
        }
    }
}
