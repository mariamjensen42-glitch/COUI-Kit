package com.itos.coui.banner

import android.content.Context
import android.graphics.Rect
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.widget.OverScroller
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlin.math.abs
import kotlin.math.roundToInt

internal class ExpandedBanner(context: Context, pages: BannerPages) : BannerHost(context) {
    private val row = BannerRow(context)

    init {
        row.adapter = pages
        addView(row, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
    }

    override fun release() {
        row.stopMotion()
        row.adapter = null
    }
}

/** 展开分支按装饰后的起始边定位，最后一项完整露出时不再纠偏。 */
private class BannerRow(context: Context) : RecyclerView(context) {
    private val linear = LinearLayoutManager(context, HORIZONTAL, false)
    private val motion = OverScroller(context).apply {
        setFriction(ViewConfiguration.getScrollFriction() * 2.5f)
    }
    private var distance = 0
    private var applied = 0
    private var stopping = false
    private val frame = object : Runnable {
        override fun run() {
            if (!motion.computeScrollOffset()) {
                align()
                return
            }
            val x = if (motion.finalX == 0) 0 else
                (motion.currX.toDouble() / motion.finalX * distance).roundToInt()
            scrollBy(x - applied, 0)
            applied = x
            postOnAnimation(this)
        }
    }

    init {
        layoutManager = linear
        val density = resources.displayMetrics.density
        val inset = (24 * density).roundToInt()
        val decoration = (8 * density).roundToInt()
        setPadding(inset, 0, inset, 0)
        clipToPadding = false
        addItemDecoration(object : ItemDecoration() {
            override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: State) {
                outRect.set(0, 0, decoration, 0)
            }
        })
        addOnScrollListener(object : OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                if (!stopping && newState == SCROLL_STATE_IDLE && motion.isFinished) align()
            }
        })
    }

    private fun offset(child: View): Int =
        if (layoutDirection == LAYOUT_DIRECTION_RTL) linear.getDecoratedRight(child) - width + paddingRight
        else linear.getDecoratedLeft(child) - paddingLeft

    private fun nearest(): View? {
        if (linear.findLastCompletelyVisibleItemPosition() == linear.itemCount - 1) return null
        return (0 until childCount).mapNotNull { getChildAt(it) }.minByOrNull { abs(offset(it)) }
    }

    private fun align() {
        val dx = offset(nearest() ?: return)
        if (abs(dx) > 1) smoothScrollBy(dx, 0)
    }

    override fun fling(velocityX: Int, velocityY: Int): Boolean {
        if (abs(velocityX) < minFlingVelocity) return false
        val vx = velocityX.coerceIn(-maxFlingVelocity, maxFlingVelocity)
        motion.fling(0, 0, vx, 0, Int.MIN_VALUE, Int.MAX_VALUE, 0, 0)
        distance = motion.finalX
        nearest()?.let { child ->
            val stride = linear.getDecoratedMeasuredWidth(child)
            if (stride > 0) {
                val shift = Math.round(distance.toFloat() / stride)
                val target = linear.getPosition(child) +
                    (if (layoutDirection == LAYOUT_DIRECTION_RTL) -shift else shift)
                if (shift != 0 && target in 0 until linear.itemCount) {
                    distance = offset(child) + shift * stride
                }
            }
        }
        applied = 0
        removeCallbacks(frame)
        postOnAnimation(frame)
        return true
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_DOWN) stopMotion()
        return super.dispatchTouchEvent(event)
    }

    fun stopMotion() {
        removeCallbacks(frame)
        motion.forceFinished(true)
        stopping = true
        stopScroll()
        stopping = false
    }

    override fun onDetachedFromWindow() {
        stopMotion()
        super.onDetachedFromWindow()
    }
}
