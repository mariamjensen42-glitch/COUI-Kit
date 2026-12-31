package com.itos.coui.banner

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.View
import android.view.animation.PathInterpolator
import androidx.viewpager2.widget.ViewPager2
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

/** COUIPageIndicatorKit 的到达端粘连绘制，供轮播和独立分页指示器复用。 */
internal class BannerDots(
    context: Context,
    private val count: Int,
    private val rtl: Boolean,
    private val looping: Boolean = true,
) : View(context) {
    private val size = (resources.displayMetrics.density * 6).roundToInt()
    private val gap = (resources.displayMetrics.density * 3).roundToInt()
    private val step = size + 2 * gap
    private val span = count * step
    private val radius = size * 0.5f
    private val corner = (size / 2).toFloat()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val trace = RectF()
    private val port = RectF()
    private val bridge = Path()
    private var current = 0
    private var last = 0
    private var settled = true
    private var cutRight = false
    private var sourceLeft = 0f
    private var sourceRight = 0f
    private var targetLeft = 0f
    private var portIndex = -1
    private var canceled = false
    private var pagerWasMoving = false
    private var dotColor = 0x4DFFFFFF
    private var traceColor = 0xE6FFFFFF.toInt()

    private fun dotLeft(index: Int): Float =
        ((if (rtl) count - index - 1 else index) * step + gap).toFloat()

    private val tail = ValueAnimator.ofFloat(0f, 1f).apply {
        interpolator = PathInterpolator(0.25f, 0.1f, 0.25f, 1f)
        addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationStart(animation: Animator) {
                canceled = false
                sourceLeft = trace.left
                sourceRight = trace.right
            }

            override fun onAnimationCancel(animation: Animator) {
                canceled = true
            }

            override fun onAnimationEnd(animation: Animator) {
                if (!canceled) {
                    if (!looping) trace.left = targetLeft
                    trace.right = trace.left + size
                    settled = true
                    invalidate()
                }
                current = last
            }
        })
        addUpdateListener {
            val fraction = it.animatedValue as Float
            if (cutRight) {
                val end = sourceRight - (sourceRight - (targetLeft + size)) * fraction
                trace.right = if (end < trace.left + size) sourceLeft + size else end
            } else {
                trace.left = minOf(trace.right - size, sourceLeft - (sourceLeft - targetLeft) * fraction)
            }
            invalidate()
        }
    }
    private val startTail = Runnable { tail.start() }

    init {
        // 原厂圆点接收触摸，但 Banner 没有安装点击跳页回调。
        isClickable = looping
        isSoundEffectsEnabled = false
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
        snap(0)
    }

    fun stop() {
        removeCallbacks(startTail)
        tail.cancel()
        clearPort()
        snap(last)
    }

    override fun onDetachedFromWindow() {
        stop()
        super.onDetachedFromWindow()
    }

    fun snap(index: Int) {
        current = index
        last = index
        targetLeft = dotLeft(index)
        trace.set(targetLeft, 0f, targetLeft + size, size.toFloat())
        settled = true
        invalidate()
    }

    fun stateChanged(state: Int) {
        if (state == ViewPager2.SCROLL_STATE_DRAGGING) settled = false
    }

    fun updatePager(position: Float, moving: Boolean, inactive: Int, active: Int) {
        if (dotColor != inactive || traceColor != active) {
            dotColor = inactive
            traceColor = active
            invalidate()
        }
        if (moving) {
            if (!pagerWasMoving) {
                stop()
                settled = false
            }
            val index = position.toInt()
            scroll(index, position - index)
        } else {
            val index = position.roundToInt()
            if (pagerWasMoving && index != last) {
                scroll(index, 0f)
                select(index)
            } else if (pagerWasMoving || index != last) {
                stop()
                snap(index)
            }
        }
        pagerWasMoving = moving
    }

    fun select(index: Int) {
        if (last == index) return
        settled = false
        cutRight = if (rtl) last > index else last < index
        targetLeft = dotLeft(index)
        removeCallbacks(startTail)
        tail.cancel()
        tail.duration = if (looping && abs(last - index) == count - 1) 0L else 240L
        postDelayed(startTail, 100L)
        last = index
    }

    fun scroll(index: Int, fraction: Float) {
        val rightward = rtl == (current > index)
        val wrap = looping && index == count - 1 && (current == index || (current == 0 && fraction != 0f))
        if (wrap) {
            trace.left = dotLeft(current)
            trace.right = trace.left + size
        } else {
            portIndex = if (rightward != rtl) index + 1 else index
            val x = dotLeft(index) + (if (rtl) -step else step) * fraction
            if (rightward) {
                trace.right = x + size
                if (settled || trace.width() < size) trace.left = trace.right - size
            } else {
                trace.left = x
                if (settled || trace.width() < size) trace.right = x + size
            }
        }
        trace.right = minOf(trace.right, (span - gap).toFloat())
        sourceLeft = trace.left
        sourceRight = trace.right
        if (fraction == 0f) {
            current = index
            clearPort()
        } else {
            updatePort(if (rightward) trace.right - radius else trace.left + radius)
        }
        invalidate()
    }

    private fun clearPort() {
        portIndex = -1
        port.setEmpty()
        bridge.reset()
    }

    private fun updatePort(control: Float) {
        val left = dotLeft(portIndex)
        val end = left + radius
        val distance = abs(control - end)
        if (portIndex == -1 || distance >= 2.95f * radius) {
            clearPort()
            return
        }
        port.set(left, 0f, left + size, size.toFloat())
        val r = radius
        val root = sqrt(2f)
        val near = distance < 2.8f * r
        val diagonal = 0.5f * root * r
        val offset = (3f * r - distance).coerceIn(0f, r)
        val x: Float
        val y: Float
        if (near) {
            x = (-1.25f * root * r + 0.625f * root * distance).coerceIn(0f, diagonal)
            y = sqrt(r * r - x * x)
        } else {
            x = ((7.5f * root - 21f) * r + (7.5f - 2.5f * root) * distance)
                .coerceIn(diagonal, 1.5f * r)
            y = (distance - 2f * x) * r / (root * distance - 2f * r)
        }
        val sign = if (control > end) -1f else 1f
        val dx = sign * x
        val edge = sign * diagonal
        val middle = (control + end) * 0.5f
        bridge.apply {
            reset()
            if (near) moveTo(control + dx, r + y) else {
                moveTo(control + edge, r + diagonal)
                lineTo(control + dx, r + y)
            }
            quadTo(middle, r + offset, end - dx, r + y)
            if (!near) {
                lineTo(end - edge, r + diagonal)
                lineTo(end - edge, r - diagonal)
            }
            lineTo(end - dx, r - y)
            quadTo(middle, r - offset, control + dx, r - y)
            if (!near) lineTo(control + edge, r - diagonal)
            close()
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        if (looping) {
            setMeasuredDimension(span, size)
        } else {
            setMeasuredDimension(resolveSize(span, widthMeasureSpec), resolveSize(size, heightMeasureSpec))
        }
    }

    override fun onDraw(canvas: Canvas) {
        val checkpoint = canvas.save()
        if (!looping) {
            val scale = minOf(1f, width.toFloat() / span, height.toFloat() / size)
            canvas.translate((width - span * scale) * 0.5f, (height - size * scale) * 0.5f)
            canvas.scale(scale, scale)
        }
        paint.color = dotColor
        repeat(count) { index ->
            val left = dotLeft(index)
            canvas.drawRoundRect(left, 0f, left + size, size.toFloat(), corner, corner, paint)
        }
        paint.color = traceColor
        canvas.drawRoundRect(trace, corner, corner, paint)
        canvas.drawRoundRect(port, corner, corner, paint)
        canvas.drawPath(bridge, paint)
        canvas.restoreToCount(checkpoint)
    }
}
