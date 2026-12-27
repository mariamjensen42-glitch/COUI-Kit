package com.itos.coui.progressbar

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.view.View
import android.widget.ProgressBar as PlatformProgressBar
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.itos.coui.theme.CouiTheme

/**
 * 只读水平任务进度。将 [progress] 限制在 0..100，立即显示，不响应拖动。
 * 默认尺寸为 200 × 4 dp。宿主持有进度，离开组合后不保留内部副本。
 */
@Composable
fun HorizontalProgressBar(
    modifier: Modifier = Modifier,
    progress: Int,
    color: Color = CouiTheme.colorScheme.controlAccent,
    trackColor: Color = CouiTheme.colorScheme.outlineVariant,
) {
    AndroidView(
        factory = ::TaskProgressView,
        modifier = modifier.size(200.dp, 4.dp),
        update = { it.bind(progress.coerceIn(0, 100), color.toArgb(), trackColor.toArgb()) },
    )
}

// 沿用系统 ProgressBar 的范围语义和软件图层，避免硬件裁剪改变圆角交界处的像素。
private class TaskProgressView(context: Context) :
    PlatformProgressBar(context, null, 0, android.R.style.Widget_ProgressBar_Horizontal) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.DITHER_FLAG)
    private val track = Path()
    private val fill = Path()
    private var foregroundColor = 0
    private var trackColor = 0

    init {
        isSaveEnabled = false
        isIndeterminate = false
        progressDrawable = null
        background = null
        setPadding(0, 0, 0, 0)
        min = 0
        max = 100
        setLayerType(View.LAYER_TYPE_SOFTWARE, paint)
    }

    fun bind(percent: Int, foreground: Int, track: Int) {
        if (progress == percent && foregroundColor == foreground && trackColor == track) return
        foregroundColor = foreground
        trackColor = track
        progress = percent
        invalidate()
    }

    override fun onRtlPropertiesChanged(layoutDirection: Int) {
        super.onRtlPropertiesChanged(layoutDirection)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val radius = (minOf(width, height) / 2).toFloat()
        track.rewind()
        track.addRoundRect(0f, 0f, w, h, radius, radius, Path.Direction.CCW)
        val save = canvas.save()
        canvas.clipPath(track)
        paint.color = trackColor
        canvas.drawRoundRect(0f, 0f, w, h, radius, radius, paint)

        // 原厂先平移整条前景再求交。两种方向分别取整，不能共用取整后的填充宽度。
        val fraction = progress.toFloat() / max
        val left = if (layoutDirection == View.LAYOUT_DIRECTION_RTL) {
            Math.round(w - fraction * w)
        } else {
            Math.round(-(1f - fraction) * w)
        }
        fill.rewind()
        fill.addRoundRect(left.toFloat(), 0f, (left + width).toFloat(), h, radius, 0f, Path.Direction.CCW)
        fill.op(track, Path.Op.INTERSECT)
        paint.color = foregroundColor
        canvas.drawPath(fill, paint)
        canvas.restoreToCount(save)
    }
}
