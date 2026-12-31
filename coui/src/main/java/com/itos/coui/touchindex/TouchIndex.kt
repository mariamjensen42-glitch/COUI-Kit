package com.itos.coui.touchindex

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.animation.PathInterpolator
import android.widget.PopupWindow
import android.widget.TextView
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.ViewCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.customview.widget.ExploreByTouchHelper
import com.itos.coui.R
import com.itos.coui.input.CouiHapticFeedback
import com.itos.coui.input.performCouiHapticFeedback
import com.itos.coui.theme.CouiTheme
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * 按字符跳转的触摸索引。宿主提供有序且不重复的 [keys]，并在 [onKeySelected] 中定位列表。
 * 高度受限时，若干按键共用点位，点位内仍按字符分段命中。高度过低时不绘制索引。
 * [firstKeyIsFavorite] 将首键显示为收藏星形，其回调值仍为首个键名。
 */
@Composable
fun TouchIndex(
    modifier: Modifier = Modifier,
    keys: List<String>,
    onKeySelected: (String) -> Unit,
    firstKeyIsFavorite: Boolean = false,
) {
    require(keys.none(String::isBlank) && keys.size == keys.distinct().size) { "索引字符须非空且唯一" }
    val colors = CouiTheme.colorScheme
    AndroidView(
        factory = ::TouchIndexView,
        modifier = modifier.width(22.dp).fillMaxHeight(),
        update = {
            it.onKeySelected = onKeySelected
            it.bind(
                keys, firstKeyIsFavorite, colors.onSurfaceVariant.toArgb(),
                colors.accentOnSurface.toArgb(), colors.menuSurface.toArgb(), colors.onSurface.toArgb(),
            )
        },
    )
}

private class TouchIndexView(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        textAlign = Paint.Align.CENTER
    }
    private val star = Path().apply {
        repeat(10) { index ->
            val angle = (index / 10.0 * 2 * Math.PI) - Math.PI / 2
            val radius = if (index % 2 == 0) 0.43 else 0.19
            val x = (radius * cos(angle)).toFloat()
            val y = (radius * sin(angle)).toFloat()
            if (index == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
    private var bubbleIsFavorite = false
    private val bubble = object : TextView(context) {
        private val starPaint = Paint(Paint.ANTI_ALIAS_FLAG)

        override fun onDraw(canvas: Canvas) {
            if (bubbleIsFavorite) {
                starPaint.color = currentTextColor
                drawStar(canvas, width / 2f, height / 2f, 24f, starPaint)
            } else {
                super.onDraw(canvas)
            }
        }
    }.apply {
        gravity = Gravity.CENTER
        textSize = 20f
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }
    private val bubbleBackground = GradientDrawable().apply { shape = GradientDrawable.OVAL }
    private val popup = PopupWindow(bubble, px(48f), px(48f), false).apply {
        isTouchable = false
        isClippingEnabled = false
        animationStyle = 0
        elevation = px(4f).toFloat()
        setBackgroundDrawable(bubbleBackground)
    }
    private val windowLocation = IntArray(2)
    private val hide = Runnable { animatePopup(false) }
    private var popupAnimation: ValueAnimator? = null
    private var popupExiting = false
    private var keys = emptyList<String>()
    private var bands = emptyList<TouchIndexBand>()
    private var favorite = false
    private var activePointer = -1
    private var lastKey = -1
    private var highlighted = -1
    private var compact = false
    private var normalColor = 0
    private var pressedColor = 0

    var onKeySelected: (String) -> Unit = {}

    private val accessibility = object : ExploreByTouchHelper(this) {
        override fun getVirtualViewAt(x: Float, y: Float): Int =
            bandAt(y.toInt())?.indexAt(y.toInt()) ?: INVALID_ID

        override fun getVisibleVirtualViews(virtualViewIds: MutableList<Int>) {
            if (bands.isNotEmpty()) virtualViewIds.addAll(keys.indices)
        }

        @Suppress("DEPRECATION") // ExploreByTouchHelper 以父节点坐标换算屏幕边界。
        override fun onPopulateNodeForVirtualView(virtualViewId: Int, node: AccessibilityNodeInfoCompat) {
            val band = bands.firstOrNull { virtualViewId in it.first until it.end }
            node.className = android.widget.Button::class.java.name
            node.contentDescription = spokenKey(virtualViewId)
            node.isClickable = band != null
            if (band != null) node.addAction(AccessibilityNodeInfoCompat.ACTION_CLICK)
            val top = band?.let { it.top + (virtualViewId - it.first) * it.itemHeight } ?: 0
            val bottom = band?.let { minOf(it.bottom, top + it.itemHeight) } ?: 0
            node.setBoundsInParent(Rect(0, top, width, bottom))
        }

        override fun onPerformActionForVirtualView(virtualViewId: Int, action: Int, arguments: Bundle?): Boolean {
            if (action != AccessibilityNodeInfoCompat.ACTION_CLICK) return false
            val cell = bands.indexOfFirst { virtualViewId in it.first until it.end }
            if (cell < 0) return false
            lastKey = -1
            select(cell, virtualViewId)
            postDelayed(hide, 1000L)
            return true
        }
    }

    init {
        isForceDarkAllowed = false
        isFocusable = true
        ViewCompat.setAccessibilityDelegate(this, accessibility)
    }

    fun bind(
        entries: List<String>,
        firstFavorite: Boolean,
        text: Int,
        selected: Int,
        surface: Int,
        popupLabel: Int,
    ) {
        if (keys != entries || favorite != firstFavorite) {
            keys = entries.toList()
            favorite = firstFavorite
            rebuildBands()
        }
        normalColor = text
        pressedColor = selected
        bubbleBackground.setColor(surface)
        bubble.setTextColor(popupLabel)
        invalidate()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        rebuildBands()
    }

    private fun rebuildBands() {
        dismissPopup()
        activePointer = -1
        lastKey = -1
        highlighted = -1
        bands = if (keys.isEmpty()) emptyList() else touchIndexBands(
            count = keys.size,
            height = height,
            edgePadding = px(16f),
            thresholdStep = px(16f),
            rowStep = (14f * resources.displayMetrics.density).toInt() + px(2f),
            leadingHeight = if (favorite) px(12f) else 0,
        )
        compact = bands.any(TouchIndexBand::isGroup)
        accessibility.invalidateRoot()
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        bands.forEachIndexed { index, band ->
            paint.color = if (highlighted == index) pressedColor else normalColor
            if (index == 0 && favorite) {
                drawStar(canvas, (width / 2).toFloat(), band.center.toFloat(), 12f, paint)
            } else {
                paint.textSize = px(if (band.isGroup) 20f else 12f).toFloat()
                val baseline = band.center - (paint.ascent() + paint.descent()) / 2f
                canvas.drawText(if (band.isGroup) "·" else keys[band.first], (width / 2).toFloat(), baseline, paint)
            }
        }
    }

    private fun drawStar(canvas: Canvas, x: Float, y: Float, sizeDp: Float, paint: Paint) {
        val save = canvas.save()
        canvas.translate(x, y)
        val size = px(sizeDp).toFloat()
        canvas.scale(size, size)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 0.7f / 12f
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeJoin = Paint.Join.ROUND
        canvas.drawPath(star, paint)
        paint.style = Paint.Style.FILL
        canvas.restoreToCount(save)
    }

    override fun dispatchHoverEvent(event: MotionEvent): Boolean =
        accessibility.dispatchHoverEvent(event) || super.dispatchHoverEvent(event)

    override fun dispatchKeyEvent(event: KeyEvent): Boolean =
        accessibility.dispatchKeyEvent(event) || super.dispatchKeyEvent(event)

    override fun onFocusChanged(gainFocus: Boolean, direction: Int, previous: Rect?) {
        super.onFocusChanged(gainFocus, direction, previous)
        accessibility.onFocusChanged(gainFocus, direction, previous)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (bands.isEmpty()) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                activePointer = event.getPointerId(0)
                parent?.requestDisallowInterceptTouchEvent(true)
                lastKey = -1
                removeCallbacks(hide)
                stopPopupMotion()
                bubble.alpha = 0f
                bubble.scaleX = 0.8f
                bubble.scaleY = 0.8f
                selectAt(event.y.toInt())
            }
            MotionEvent.ACTION_MOVE -> {
                val index = event.findPointerIndex(activePointer)
                if (index >= 0) selectAt(event.getY(index).toInt())
            }
            MotionEvent.ACTION_POINTER_UP -> {
                if (event.getPointerId(event.actionIndex) == activePointer) finishTouch()
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> finishTouch()
        }
        return true
    }

    private fun bandAt(y: Int): TouchIndexBand? =
        bands.firstOrNull { y <= it.bottom } ?: if (compact) null else bands.lastOrNull()

    private fun selectAt(y: Int) {
        val band = bandAt(y) ?: return
        select(bands.indexOf(band), band.indexAt(y))
    }

    private fun select(cell: Int, key: Int) {
        if (key == lastKey) return
        lastKey = key
        removeCallbacks(hide)
        showPopup(cell, key)
        if (highlighted != cell && !performHapticFeedback(308)) {
            performCouiHapticFeedback(CouiHapticFeedback.Switch)
        }
        highlighted = cell
        invalidate()
        onKeySelected(keys[key])
    }

    private fun finishTouch() {
        parent?.requestDisallowInterceptTouchEvent(false)
        activePointer = -1
        lastKey = -1
        removeCallbacks(hide)
        if (popup.isShowing) postDelayed(hide, 1000L)
    }

    private fun showPopup(cell: Int, key: Int) {
        if (!isAttachedToWindow) return
        bubbleIsFavorite = favorite && key == 0
        bubble.text = if (bubbleIsFavorite) "" else keys[key]
        bubble.invalidate()
        getLocationInWindow(windowLocation)
        val gap = px(8f) + px(0.5f)
        val x = if (layoutDirection == LAYOUT_DIRECTION_RTL) {
            windowLocation[0] + width + gap
        } else {
            windowLocation[0] - popup.width - gap
        }
        val y = windowLocation[1] + bands[cell].center - popup.height / 2
        if (popup.isShowing) {
            popup.update(x, y, popup.width, popup.height)
            if (popupExiting || (bubble.alpha < 1f && popupAnimation?.isRunning != true)) animatePopup(true)
        } else {
            bubble.alpha = 0f
            bubble.scaleX = 0.8f
            bubble.scaleY = 0.8f
            popup.showAtLocation(this, Gravity.TOP or Gravity.LEFT, x, y)
            animatePopup(true)
        }
    }

    private fun animatePopup(visible: Boolean) {
        stopPopupMotion()
        popupExiting = !visible
        val alpha = bubble.alpha
        val scale = bubble.scaleX
        val targetAlpha = if (visible) 1f else 0f
        val targetScale = if (visible) 1f else 0.8f
        popupAnimation = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = if (visible) 350L else 300L
            interpolator = PathInterpolator(0.3f, 0f, 0.1f, 1f)
            addUpdateListener {
                val fraction = it.animatedValue as Float
                bubble.alpha = alpha + (targetAlpha - alpha) * fraction
                bubble.scaleX = scale + (targetScale - scale) * fraction
                bubble.scaleY = bubble.scaleX
            }
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    if (!visible) popup.dismiss()
                }
            })
            start()
        }
    }

    private fun dismissPopup() {
        removeCallbacks(hide)
        stopPopupMotion()
        popup.dismiss()
    }

    private fun stopPopupMotion() {
        popupAnimation?.removeAllListeners()
        popupAnimation?.cancel()
        popupAnimation = null
        popupExiting = false
    }

    override fun onVisibilityAggregated(isVisible: Boolean) {
        super.onVisibilityAggregated(isVisible)
        if (!isVisible) {
            activePointer = -1
            highlighted = -1
            dismissPopup()
        }
    }

    override fun onDetachedFromWindow() {
        dismissPopup()
        super.onDetachedFromWindow()
    }

    private fun spokenKey(index: Int): String =
        if (favorite && index == 0) context.getString(R.string.coui_touch_index_favorites)
        else keys.getOrNull(index).orEmpty()

    private fun px(dp: Float): Int = (dp * resources.displayMetrics.density).roundToInt()
}
