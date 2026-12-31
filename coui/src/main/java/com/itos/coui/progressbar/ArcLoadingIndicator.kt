package com.itos.coui.progressbar

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.os.SystemClock
import android.view.View
import android.view.animation.LinearInterpolator
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.itos.coui.theme.CouiTheme
import kotlin.math.abs
import kotlin.math.roundToInt

/** 小号和中号共用 18 dp 几何，大号使用 26 dp。 */
enum class CouiArcLoadingIndicatorSize(internal val diameter: Dp, internal val strokeWidth: Dp) {
    Small(18.dp, 2.669983.dp),
    Large(26.dp, 3.3299866.dp),
}

/**
 * 带底环的短弧加载指示器。提供不定进度语义，无点击动作。
 * 宿主按任务状态加入或移除组件。恢复显示时按系统运行时间继续计算弧线相位。
 * 自定义尺寸时按短边居中，描边仍取所选 [size] 的像素取整值。
 */
@Composable
fun ArcLoadingIndicator(
    modifier: Modifier = Modifier,
    size: CouiArcLoadingIndicatorSize = CouiArcLoadingIndicatorSize.Small,
    color: Color = CouiTheme.colorScheme.controlAccent,
    trackColor: Color = color.copy(alpha = color.alpha * if (CouiTheme.isDark) 64f / 255f else 38f / 255f),
) {
    AndroidView(
        factory = ::ArcLoadingView,
        modifier = modifier.size(size.diameter).semantics {
            progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
        },
        update = { it.bind(size.strokeWidth, color.toArgb(), trackColor.toArgb()) },
    )
}

private class ArcLoadingView(context: Context) : View(context) {
    private val track = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val arc = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val bounds = RectF()
    private val redraw = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 480L
        interpolator = LinearInterpolator()
        repeatCount = ValueAnimator.INFINITE
        addUpdateListener { invalidate() }
    }

    init {
        isForceDarkAllowed = false
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    fun bind(strokeWidth: Dp, arcColor: Int, trackColor: Int) {
        val pixels = (strokeWidth.value * resources.displayMetrics.density).roundToInt().coerceAtLeast(1)
        arc.strokeWidth = pixels.toFloat()
        track.strokeWidth = arc.strokeWidth
        arc.color = arcColor
        track.color = trackColor
        updateBounds()
        invalidate()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        updateBounds()
    }

    private fun updateBounds() {
        val x = (width / 2).toFloat()
        val y = (height / 2).toFloat()
        val radius = minOf(x, y) - arc.strokeWidth / 2f
        bounds.set(x - radius, y - radius, x + radius, y + radius)
    }

    override fun onVisibilityAggregated(isVisible: Boolean) {
        super.onVisibilityAggregated(isVisible)
        if (isVisible) {
            if (!redraw.isStarted) redraw.start()
        } else {
            redraw.cancel()
        }
    }

    override fun onDetachedFromWindow() {
        redraw.cancel()
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        if (bounds.isEmpty) return
        val angle = (SystemClock.uptimeMillis() % 1000L) * 360L / 1000f
        val sweep = (2f - abs((180f - angle) / 180f)) * 60f
        canvas.drawCircle(bounds.centerX(), bounds.centerY(), bounds.width() / 2f, track)
        val saved = canvas.save()
        canvas.rotate(-90f, bounds.centerX(), bounds.centerY())
        canvas.drawArc(bounds, angle - 30f, sweep, false, arc)
        canvas.restoreToCount(saved)
    }
}
