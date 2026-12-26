package com.itos.coui.progressbar

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.itos.coui.theme.CouiTheme

private object LoadingIndicatorDefaults {
    // 账号的其他验证方式页使用 coui_spinner_loading_height，弹窗另用 36 dp。
    val size = 40.dp
    // coui_rotating_loading 的日夜资源均为 60 fps，播放区间 [0, 76)，末关键帧为 75。
    const val durationMillis = 1267
    const val lastKeyframe = 75f
    const val shortestArcKeyframe = 37f
    val trimFirst = CubicBezierEasing(.167f, .167f, .833f, 1f)
    val trimSecond = CubicBezierEasing(.167f, 0f, .833f, .833f)
}

/**
 * 页面内的不定进度圆环，进入组合后循环播放，离开组合时停止。宿主负责加载状态和提示文案。
 * 默认尺寸为 40 dp，可用 [modifier] 调整。非正方形区域内按短边居中绘制。
 * [color] 默认随 [dark] 切换黑白，绘制时叠加原有的描边透明度。
 */
@Composable
fun LoadingIndicator(
    modifier: Modifier = Modifier,
    dark: Boolean = CouiTheme.isDark,
    color: Color = if (dark) Color.White else Color.Black,
) {
    val frame by rememberInfiniteTransition(label = "LoadingIndicator").animateFloat(
        initialValue = 0f,
        targetValue = LoadingIndicatorDefaults.lastKeyframe + 1f,
        animationSpec = infiniteRepeatable(tween(LoadingIndicatorDefaults.durationMillis, easing = LinearEasing)),
        label = "Frame",
    )
    Canvas(modifier.size(LoadingIndicatorDefaults.size).semantics {
        progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
    }) {
        val current = frame.coerceAtMost(LoadingIndicatorDefaults.lastKeyframe)
        val middle = LoadingIndicatorDefaults.shortestArcKeyframe
        val trim: Float
        val offset: Float
        if (current <= middle) {
            val progress = current / middle
            trim = lerp(.24f, .86f, LoadingIndicatorDefaults.trimFirst.transform(progress))
            offset = lerp(-90f, -41f, progress)
        } else {
            val progress = (current - middle) / (LoadingIndicatorDefaults.lastKeyframe - middle)
            trim = lerp(.86f, .24f, LoadingIndicatorDefaults.trimSecond.transform(progress))
            offset = lerp(-41f, 270f, progress)
        }
        // 合并原厂椭圆与两级旋转，Trim Paths 的起点和终点共用同一帧。
        val rotation = lerp(90f, 450f, current / LoadingIndicatorDefaults.lastKeyframe)
        val diameter = size.minDimension * (78f / 84f)
        drawArc(
            color = color,
            startAngle = rotation + offset + trim * 360f,
            sweepAngle = (1f - trim) * 360f,
            useCenter = false,
            topLeft = center - Offset(diameter / 2f, diameter / 2f),
            size = Size(diameter, diameter),
            alpha = 216f / 255f,
            style = Stroke(width = size.minDimension * (6f / 84f)),
        )
    }
}
