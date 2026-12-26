package com.itos.coui.progressbar

import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.itos.coui.motion.CouiSpring
import com.itos.coui.theme.CouiTheme
import kotlin.math.PI
import kotlin.math.sqrt

// 原厂以百分数为弹簧单位，刚度 50、阻尼比 1。CouiSpring 接收响应周期。
private val ProgressResponse = (2.0 * PI / sqrt(50.0)).toFloat()

/**
 * 显示已知完成比例的圆形进度条。[progress] 是 0 到 100 的整数百分比，越界时取最近端点。
 * [animated] 开启时从零跟随进度，运行中改变目标保留速度。清零或关闭动画会立即定位。
 * 默认外框为 70 dp，圆环按短边居中，固定使用 3 dp 描边。组件不处理点击。
 */
@Composable
fun CircularProgressBar(
    modifier: Modifier = Modifier,
    progress: Int,
    animated: Boolean = true,
    color: Color = CouiTheme.colorScheme.controlAccent,
    trackColor: Color = CouiTheme.colorScheme.outlineVariant,
) {
    val percent = progress.coerceIn(0, 100)
    val motion = remember { CouiSpring(if (animated) 0f else percent.toFloat()) }
    DisposableEffect(motion) {
        onDispose { motion.cancel() }
    }
    LaunchedEffect(percent, animated) {
        // 保留原厂把整数百分比归一化后再映射回弹簧范围的浮点顺序。
        val target = percent / 100f * 100f
        if (!animated || percent == 0) motion.snapTo(target)
        else if (motion.isRunning || motion.value != target) motion.animateTo(target, ProgressResponse)
    }
    Spacer(
        modifier.semantics {
            progressBarRangeInfo = ProgressBarRangeInfo(percent.toFloat(), 0f..100f, steps = 99)
        }.padding(4.dp).size(62.dp).drawWithCache {
            // 原厂在 62 dp 内容框内再扣两侧留白，圆心取整到像素，零进度也有顶端圆点。
            val stroke = 3.dp.roundToPx().toFloat()
            val radius = (size.minDimension - 2 * 4.dp.roundToPx() - stroke) / 2f
            if (radius <= 0f) return@drawWithCache onDrawBehind {}
            val cx = (size.width.toInt() / 2).toFloat()
            val cy = (size.height.toInt() / 2).toFloat()
            val track = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = stroke
                this.color = trackColor.toArgb()
            }
            val arcColor = color.toArgb()
            val arc = Paint(track).apply {
                this.color = arcColor
                strokeCap = Paint.Cap.ROUND
                xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC)
            }
            onDrawBehind {
                val canvas = drawContext.canvas.nativeCanvas
                // SRC 仅替换轨道层中的像素，半透明进度色不会擦除宿主背景。
                val save = canvas.saveLayerAlpha(0f, 0f, cx * 2f, cy * 2f, 255)
                canvas.drawCircle(cx, cy, radius, track)
                canvas.rotate(-90f, cx, cy)
                canvas.drawArc(cx - radius, cy - radius, cx + radius, cy + radius,
                    0f, maxOf(.0001f, motion.value * 360f / 100f), false, arc)
                canvas.restoreToCount(save)
            }
        },
    )
}
