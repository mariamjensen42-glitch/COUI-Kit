package com.itos.coui.button

import android.animation.ValueAnimator
import android.content.Context
import android.content.res.Configuration
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.text.TextPaint
import android.util.TypedValue
import android.view.MotionEvent
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import android.view.animation.PathInterpolator
import android.widget.Button
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.graphics.ColorUtils
import com.itos.coui.motion.CouiSpring
import com.itos.coui.shape.couiRoundRectPath
import com.itos.coui.theme.CouiTheme
import kotlin.math.roundToInt

/** 大号进度按钮的四个状态。运行中和已暂停共用进度分色。 */
enum class CouiLoadProgressState {
    Ready,
    Running,
    Paused,
    Retry,
}

/**
 * 带进度填充的操作按钮。宿主持有 [state] 和 [progress]，点击时只请求切换状态。
 * [maxProgress] 必须为正，超范围的 [progress] 按边界显示。
 * [acceptsAction] 可拦截点击与状态请求，同时保留按压反馈和当前外观。
 */
@Composable
fun LoadProgressButton(
    modifier: Modifier = Modifier,
    text: String,
    state: CouiLoadProgressState,
    progress: Int,
    onStateChangeRequest: (CouiLoadProgressState) -> Unit,
    maxProgress: Int = 100,
    enabled: Boolean = true,
    acceptsAction: Boolean = true,
) {
    require(maxProgress > 0) { "按钮进度上限必须大于 0" }
    val theme = CouiTheme.colorScheme
    val primary = theme.controlAccent
    val dark = CouiTheme.isDark
    val alpha = if (dark) 64f / 255f else 38f / 255f
    val colors = LoadProgressColors(
        surface = primary.toArgb(),
        track = primary.copy(alpha = alpha).toArgb(),
        label = Color.White.toArgb(),
        disabled = CouiLoadingButtonDefaults.colors().disabledSurface.toArgb(),
    )
    AndroidView(
        factory = ::LoadProgressButtonView,
        modifier = modifier.size(296.dp, 44.dp),
        update = {
            it.bind(text, state, progress.coerceIn(0, maxProgress), maxProgress, enabled, acceptsAction, colors)
            it.onStateChangeRequest = onStateChangeRequest
        },
    )
}

private data class LoadProgressColors(val surface: Int, val track: Int, val label: Int, val disabled: Int)

private class LoadProgressButtonView(context: Context) : View(context) {
    private val surface = Paint(Paint.ANTI_ALIAS_FLAG)
    private val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    }
    private val hsl = FloatArray(3)
    private val bounds = RectF()
    private var outline: Path? = null
    private var label = ""
    private var renderLabel = ""
    private var labelSize = 0f
    private val labelMetrics = Paint.FontMetricsInt()
    private var range = 100
    private var target = 0
    private var state = CouiLoadProgressState.Ready
    private var colors = LoadProgressColors(0, 0, 0, 0)
    private var acceptsAction = true
    private var shown = false
    private var down = false
    private var press = 0f
    private var pressAnimation: ValueAnimator? = null
    private val progress = CouiSpring(initial = 0f, onUpdate = { invalidate() })
    var onStateChangeRequest: (CouiLoadProgressState) -> Unit = {}

    init {
        isForceDarkAllowed = false
        isClickable = true
        isFocusable = true
    }

    fun bind(
        text: String,
        nextState: CouiLoadProgressState,
        nextProgress: Int,
        nextRange: Int,
        enabled: Boolean,
        actionable: Boolean,
        palette: LoadProgressColors,
    ) {
        if (label != text) {
            label = text
            contentDescription = text
            updateLabel()
        }
        state = nextState
        colors = palette
        acceptsAction = actionable
        isEnabled = enabled
        if (!enabled && down) {
            down = false
            animatePress(false)
        }
        if (target != nextProgress || range != nextRange) {
            val rangeChanged = range != nextRange
            range = nextRange
            target = nextProgress
            if (shown && !rangeChanged && ValueAnimator.areAnimatorsEnabled()) {
                progress.animateTo(target.toFloat(), response = 1f)
            } else {
                progress.snapTo(target.toFloat())
            }
        }
        invalidate()
    }

    override fun getAccessibilityClassName(): CharSequence = Button::class.java.name

    override fun onInitializeAccessibilityNodeInfo(info: AccessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(info)
        if (showsProgress()) {
            info.rangeInfo = AccessibilityNodeInfo.RangeInfo(
                AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_INT, 0f, range.toFloat(), target.toFloat(),
            )
        }
        if (!acceptsAction) {
            info.isClickable = false
            info.removeAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_CLICK)
        }
    }

    override fun performClick(): Boolean {
        if (!isEnabled || !acceptsAction) return false
        super.performClick()
        onStateChangeRequest(
            if (state == CouiLoadProgressState.Running) CouiLoadProgressState.Paused
            else CouiLoadProgressState.Running,
        )
        return true
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                down = true
                animatePress(true)
            }
            MotionEvent.ACTION_UP -> {
                if (!down) return false
                down = false
                animatePress(false)
                if (event.x in 0f..width.toFloat() && event.y in 0f..height.toFloat()) performClick()
            }
            MotionEvent.ACTION_CANCEL -> {
                down = false
                animatePress(false)
            }
        }
        return true
    }

    private fun animatePress(active: Boolean) {
        pressAnimation?.cancel()
        pressAnimation = ValueAnimator.ofFloat(if (active) 0f else press, if (active) 1f else 0f).apply {
            duration = if (active) 200 else 340
            interpolator = PathInterpolator(0.3f, 0f, 0.1f, 1f)
            addUpdateListener {
                press = it.animatedValue as Float
                updateOutline()
                invalidate()
            }
            start()
        }
    }

    override fun onVisibilityAggregated(isVisible: Boolean) {
        super.onVisibilityAggregated(isVisible)
        shown = isVisible
        if (!isVisible) resetMotion()
    }

    override fun onDetachedFromWindow() {
        shown = false
        resetMotion()
        super.onDetachedFromWindow()
    }

    private fun resetMotion() {
        down = false
        pressAnimation?.cancel()
        press = 0f
        progress.snapTo(target.toFloat())
        updateOutline()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        updateOutline()
        updateLabel()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        outline = null
        updateOutline()
        updateLabel()
        invalidate()
    }

    private fun updateOutline() {
        val scale = if (down) press.coerceAtLeast(0.1f) else press
        val x = (width * 0.05f * scale).roundToInt().toFloat()
        val y = (height * 0.05f * scale).roundToInt().toFloat()
        if (outline != null && bounds.left == x && bounds.top == y &&
            bounds.right == width - x && bounds.bottom == height - y
        ) return
        bounds.set(x, y, width - x, height - y)
        outline = if (bounds.isEmpty) null else {
            val offset = 0.5f * resources.displayMetrics.density
            val radius = (bounds.height() / 2f - offset).coerceAtLeast(0f)
            couiRoundRectPath(Size(bounds.width(), bounds.height()), radius).asAndroidPath()
        }
    }

    private fun baseTextSize(): Float {
        val fontScale = resources.configuration.fontScale
        val raw = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 14f, resources.displayMetrics).roundToInt()
        val cappedScale = if (fontScale < 1.15f) 1f else 1.15f
        return ((raw / fontScale).roundToInt() * cappedScale).toInt().toFloat()
    }

    private fun updateLabel() {
        labelSize = baseTextSize()
        labelPaint.textSize = labelSize
        labelPaint.getFontMetricsInt(labelMetrics)
        renderLabel = fitLabel()
    }

    private fun fitLabel(): String {
        val density = resources.displayMetrics.density
        val available = width - (1.5f * density).roundToInt() * 2
        if (available <= 0) return label
        val first = labelPaint.breakText(label, true, available.toFloat(), null)
        if (first <= 1 || first == label.length) return label
        val shortened = label.substring(0, first - 1)
        val padding = (12 * density).toInt() * 2
        val ellipsis = "..."
        val limit = available - padding - labelPaint.measureText(ellipsis).toInt()
        val second = labelPaint.breakText(shortened, true, limit.coerceAtLeast(0).toFloat(), null)
        val prefix = if (second in 1 until shortened.length) shortened.substring(0, second - 1) else shortened
        val wordBoundary = prefix.lastIndexOf(' ')
        val hasCjk = prefix.any { it in '\u4E00'..'\u9FA5' }
        val end = if (!hasCjk && wordBoundary > 0) wordBoundary else prefix.length
        val safeEnd = if (end > 0 && Character.isHighSurrogate(prefix[end - 1])) end - 1 else end
        return prefix.substring(0, safeEnd) + ellipsis
    }

    override fun onDraw(canvas: Canvas) {
        if (bounds.isEmpty) return
        labelPaint.textSize = labelSize * (1f - 0.08f * press)
        val x = (width - labelPaint.measureText(renderLabel)) / 2f
        val baseline = (height - labelMetrics.descent - labelMetrics.ascent) / 2f
        val segmented = showsProgress()
        drawSurface(canvas, if (segmented) colors.track else colors.surface)
        val filled = (bounds.width() * (progress.value / range).coerceIn(0f, 1f)).toInt()
        if (segmented) {
            val save = canvas.save()
            clipProgress(canvas, filled)
            drawSurface(canvas, colors.surface)
            canvas.restoreToCount(save)
        }
        labelPaint.color = if (segmented) colors.surface else colors.label
        canvas.drawText(renderLabel, x, baseline, labelPaint)
        if (segmented) {
            val save = canvas.save()
            clipProgress(canvas, filled)
            labelPaint.color = colors.label
            canvas.drawText(renderLabel, x, baseline, labelPaint)
            canvas.restoreToCount(save)
        }
    }

    private fun clipProgress(canvas: Canvas, pixels: Int) {
        if (layoutDirection == LAYOUT_DIRECTION_RTL) {
            canvas.clipRect(bounds.right - pixels - bounds.left, bounds.top, bounds.right, bounds.bottom)
        } else {
            canvas.clipRect(bounds.left, bounds.top, bounds.left + pixels, bounds.bottom)
        }
    }

    private fun showsProgress(): Boolean =
        state == CouiLoadProgressState.Running || state == CouiLoadProgressState.Paused

    private fun drawSurface(canvas: Canvas, color: Int) {
        surface.color = if (isEnabled) {
            ColorUtils.colorToHSL(color, hsl)
            hsl[2] *= 1f - 0.2f * press
            ColorUtils.setAlphaComponent(ColorUtils.HSLToColor(hsl), color ushr 24)
        } else {
            colors.disabled
        }
        val path = outline ?: return
        val save = canvas.save()
        canvas.translate(bounds.left, bounds.top)
        canvas.drawPath(path, surface)
        canvas.restoreToCount(save)
    }
}
