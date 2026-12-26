package com.itos.coui.icon

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.itos.coui.theme.CouiTheme

private val ArrowEasing = CubicBezierEasing(.3f, 0f, .1f, 1f)
private val ArrowStroke = Stroke(width = 4f, join = StrokeJoin.Round)

/**
 * 展开时朝上、收起时朝下的行尾箭头。初次显示直接呈现 [expanded]，后续变化由 [animated] 控制。
 * 仅绘制指示图形，点击、焦点与展开状态的无障碍描述由所在行或按钮负责。
 */
@Composable
fun ExpandArrow(
    modifier: Modifier = Modifier,
    expanded: Boolean,
    animated: Boolean = true,
    color: Color = CouiTheme.colorScheme.onSurfaceVariant,
) {
    val still = remember { collapsedArrowPath() }
    val moving = remember { Path() }
    val progress = remember { Animatable(if (expanded) 1f else 0f) }
    var useTransition by remember { mutableStateOf(false) }
    LaunchedEffect(expanded, animated) {
        val target = if (expanded) 1f else 0f
        if (!animated) {
            useTransition = false
            progress.snapTo(target)
        } else if (progress.targetValue != target) {
            // 原厂选择器使用两个独立的非可逆过渡，反向时从上一次的目标端点重新播放。
            progress.snapTo(1f - target)
            useTransition = true
            progress.animateTo(target, tween(350, easing = ArrowEasing))
        }
    }
    Canvas(modifier.size(16.dp, 24.dp)) {
        if (!useTransition || !animated) {
            val pointUp = if (animated) progress.value == 1f else expanded
            scale(size.width / 16f, size.height / 24f, pivot = Offset.Zero) {
                scale(1f, if (pointUp) -1f else 1f, pivot = Offset(8f, 12f)) {
                    drawPath(still, color)
                }
            }
        } else {
            // 动画矢量采用 48 × 72 视口，静态图则是 16 × 24 的填充轮廓。
            val t = progress.value
            val end = 36f + lerp(-10.5f, 10.61f, t)
            val middle = 36f + lerp(9.1f, -8.99f, t)
            val control = 36f + lerp(9.11f, -8.99f, t)
            moving.reset()
            moving.moveTo(7.5f, end)
            moving.cubicTo(7.5f, end, 27.06f, control, 27.06f, middle)
            moving.cubicTo(27.06f, control, 46.5f, end, 46.5f, end)
            scale(size.width / 48f, size.height / 72f, pivot = Offset.Zero) {
                drawPath(moving, color, style = ArrowStroke)
            }
        }
    }
}

private fun collapsedArrowPath() = Path().apply {
    fillType = PathFillType.EvenOdd
    moveTo(8.595f, 13.743f)
    cubicTo(8.751f, 13.901f, 8.829f, 13.981f, 8.921f, 14.003f)
    cubicTo(8.973f, 14.016f, 9.027f, 14.016f, 9.079f, 14.003f)
    cubicTo(9.171f, 13.981f, 9.249f, 13.901f, 9.405f, 13.743f)
    lineTo(15.035f, 8f)
    lineTo(16f, 8.975f)
    lineTo(9.795f, 15.202f)
    cubicTo(9.489f, 15.509f, 9.336f, 15.663f, 9.154f, 15.707f)
    cubicTo(9.053f, 15.731f, 8.947f, 15.731f, 8.846f, 15.707f)
    cubicTo(8.664f, 15.663f, 8.511f, 15.509f, 8.205f, 15.202f)
    lineTo(2f, 8.975f)
    lineTo(2.966f, 8f)
    close()
}
