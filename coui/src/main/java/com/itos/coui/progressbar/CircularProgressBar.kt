package com.itos.coui.progressbar

import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.itos.coui.motion.CouiSpring
import com.itos.coui.theme.CouiTheme
import kotlin.math.PI
import kotlin.math.sqrt

// 原厂以百分数为弹簧单位，刚度 50、阻尼比 1。CouiSpring 接收响应周期。
private val ProgressResponse = (2.0 * PI / sqrt(50.0)).toFloat()

/** 原厂 `couiCircularProgressBarSize` 两档：内容宽高与对应描边宽度。 */
enum class CouiCircularProgressBarSize(internal val contentSize: Dp, internal val strokeWidth: Dp) {
    Medium(30.dp, 3.dp),
    Large(40.dp, 5.dp),
}

/** 原厂 `couiCircularProgressBarType` 三档。 */
enum class CouiCircularProgressBarType {
    /** 轨道直接使用 `trackColor`。 */
    Default,

    /** 图片上的样式：轨道叠加 4 dp 阴影，纵向偏移 2 dp，色值 `#19000000`。 */
    OnImage,

    /** 跟随主题：轨道色按 89/255 的 alpha 叠加。 */
    FollowTheme,
}

/**
 * 显示已知完成比例的圆形进度条。[progress] 是 0 到 100 的整数百分比，越界时取最近端点。
 * [animated] 开启时从零跟随进度，运行中改变目标保留速度。清零或关闭动画会立即定位。
 * [size] 默认 [CouiCircularProgressBarSize.Large]：内容 40 dp、描边 5 dp、外框 48 dp（圆环外径 32 dp）；
 * [CouiCircularProgressBarSize.Medium]：内容 30 dp、描边 3 dp、外框 38 dp（圆环外径 22 dp）。
 * 圆环在短边居中等比收缩，保留原厂两重 4 dp 留白；[modifier] 可覆盖外框尺寸。组件不处理点击。
 */
@Composable
fun CircularProgressBar(
    modifier: Modifier = Modifier,
    progress: Int,
    animated: Boolean = true,
    size: CouiCircularProgressBarSize = CouiCircularProgressBarSize.Large,
    type: CouiCircularProgressBarType = CouiCircularProgressBarType.Default,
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
    val frame = size.contentSize + 8.dp
    Spacer(
        modifier.then(Modifier.size(frame)).semantics {
            progressBarRangeInfo = ProgressBarRangeInfo(percent.toFloat(), 0f..100f, steps = 99)
        }.drawWithCache {
            // 原厂外框 = 内容宽高 + 2×4 dp，绘制时再在内容框内扣两侧 4 dp 留白；
            // 圆心取整到像素，零进度也有顶端圆点。
            val stroke = size.strokeWidth.roundToPx().toFloat()
            val radius = (this.size.minDimension - 4 * 4.dp.roundToPx() - stroke) / 2f
            if (radius <= 0f) return@drawWithCache onDrawBehind {}
            val cx = (this.size.width.toInt() / 2).toFloat()
            val cy = (this.size.height.toInt() / 2).toFloat()
            val resolvedTrack = when (type) {
                CouiCircularProgressBarType.FollowTheme -> trackColor.copy(alpha = trackColor.alpha * (89f / 255f))
                else -> trackColor
            }
            val track = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = stroke
                this.color = resolvedTrack.toArgb()
                if (type == CouiCircularProgressBarType.OnImage) {
                    setShadowLayer(4.dp.toPx(), 0f, 2.dp.toPx(), 0x19000000)
                }
            }
            val arcColor = color.toArgb()
            val arc = Paint(track).apply {
                this.color = arcColor
                strokeCap = Paint.Cap.ROUND
                xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC)
                // 原厂 j.n(true) 只给轨道 F 与图标 H 开阴影，进度弧 G 不继承轨道阴影。
                clearShadowLayer()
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
