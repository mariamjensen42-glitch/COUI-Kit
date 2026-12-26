package com.itos.coui.badge

import android.graphics.Typeface
import android.text.TextPaint
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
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
import com.itos.coui.R
import com.itos.coui.shape.couiRoundRectPath
import com.itos.coui.theme.CouiColor
import com.itos.coui.theme.CouiTheme

/**
 * 消息角标。[count] 为空显示红点，为零时隐藏，达到 1000 后显示三个点。负数会抛出异常。
 * 可独立放在列表行内，也可传入 [anchor]，在图标的顶部末端叠放角标。
 * [visible] 为 false 时只保留 [anchor] 及其布局空间。点击和未读状态由宿主管理。
 * [contentDescription] 默认描述完整数量，父级已播报时可传 null。
 */
@Composable
fun Badge(
    modifier: Modifier = Modifier,
    count: Int? = null,
    contentDescription: String? = badgeDescription(count),
    visible: Boolean = true,
    dark: Boolean = CouiTheme.isDark,
    color: Color = if (dark) CouiColor.Night.RED else CouiColor.Day.RED,
    contentColor: Color = Color.White,
    anchor: (@Composable () -> Unit)? = null,
) {
    require(count == null || count >= 0) { "消息角标数量不能为负数" }
    val showMark = visible && count != 0
    if (!showMark && anchor == null) return
    Layout(
        modifier = modifier,
        content = {
            if (anchor != null) Box { anchor() }
            if (showMark) {
                val description = if (contentDescription == null) Modifier else Modifier.semantics {
                    this.contentDescription = contentDescription
                }
                val label = when {
                    count == null -> null
                    count >= 1000 -> stringResource(R.string.coui_badge_overflow)
                    else -> count.toString()
                }
                Spacer(description.badgeMark(label, color, contentColor))
            }
        },
    ) { measurables, constraints ->
        val icon = if (anchor == null) null else measurables.first().measure(
            constraints.copy(minWidth = 0, minHeight = 0)
        )
        val side = if (icon == null) 0 else minOf(icon.width, icon.height)
        val large = side >= 50.dp.roundToPx()
        // 工具箱的红点向内留白。应用更新的数字角标按矩形图标档位向外扩展。
        val inset = if (icon != null && count == null) 1.dp.roundToPx() else 0
        val outset = when {
            icon == null || count == null -> 0
            side < 36.dp.roundToPx() || large -> 6.dp.roundToPx()
            else -> 3.dp.roundToPx()
        }
        val markHeight = when {
            count == null -> 6.dp
            large -> 18.dp
            else -> 16.dp
        }.roundToPx()
        val markWidth = when {
            count == null || count < 10 -> markHeight
            count in 100..999 -> 26.dp.roundToPx()
            else -> 20.dp.roundToPx()
        }
        val mark = if (showMark) measurables.last().measure(Constraints.fixed(markWidth, markHeight)) else null
        val frameWidth = maxOf(icon?.width ?: 0, markWidth + inset) + outset
        val frameHeight = maxOf(icon?.height ?: 0, markHeight + inset) + outset
        val width = constraints.constrainWidth(frameWidth)
        val height = constraints.constrainHeight(frameHeight)
        layout(width, height) {
            val start = (width - frameWidth).coerceAtLeast(0) / 2
            val top = (height - frameHeight).coerceAtLeast(0) / 2
            icon?.placeRelative(start, top + minOf(outset, height - icon.height))
            mark?.placeRelative(start + minOf(width, frameWidth) - markWidth - inset, top + inset)
        }
    }
}

@Composable
private fun badgeDescription(count: Int?): String? = when {
    count == null -> stringResource(R.string.coui_badge_notification)
    count > 0 -> pluralStringResource(R.plurals.coui_badge_notifications, count, count)
    else -> null
}

private fun Modifier.badgeMark(label: String?, color: Color, contentColor: Color) = drawWithCache {
    if (label == null) {
        onDrawBehind { drawCircle(color) }
    } else {
        val path = couiRoundRectPath(size, (size.minDimension.toInt() / 2).toFloat())
        val paint = TextPaint().apply {
            isAntiAlias = true
            this.color = contentColor.toArgb()
            textSize = 10.dp.roundToPx().toFloat()
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }
        val textWidth = paint.measureText(label)
        // 原厂静态分支先替换溢出文本，再用实际字宽判断是否改画三个圆。
        val drawDots = textWidth >= paint.measureText("1000")
        val metrics = paint.fontMetricsInt
        val baseline = (size.height - metrics.ascent - metrics.descent) / 2f
        val diameter = 2.dp.roundToPx().toFloat()
        val spacing = 2.dp.roundToPx()
        onDrawBehind {
            drawPath(path, color)
            val canvas = drawContext.canvas.nativeCanvas
            if (drawDots) {
                for (i in -1..1) {
                    canvas.drawCircle(center.x + i * (diameter + spacing), center.y, diameter / 2f, paint)
                }
            } else {
                canvas.drawText(label, (size.width - textWidth) / 2f, baseline, paint)
            }
        }
    }
}
