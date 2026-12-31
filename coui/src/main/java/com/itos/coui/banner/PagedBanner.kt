package com.itos.coui.banner

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.view.Gravity
import android.view.MotionEvent
import android.view.animation.PathInterpolator
import androidx.viewpager2.widget.ViewPager2
import androidx.viewpager2.widget.ViewPager2.SCROLL_STATE_DRAGGING
import androidx.viewpager2.widget.ViewPager2.SCROLL_STATE_IDLE
import androidx.viewpager2.widget.ViewPager2.SCROLL_STATE_SETTLING
import kotlin.math.roundToInt

internal class PagedBanner(context: Context, private val pages: BannerPages, rtl: Boolean) :
    BannerHost(context) {
    private val pager = ViewPager2(context)
    private val dots = BannerDots(context, pages.count, rtl)
    private var enabledLoop = false
    private var seconds = 5
    private var slideMillis = 950
    private var touching = false
    private var marginPx = -1
    private var selected = -1
    private var moving = false
    private var released = false
    private var slide: ValueAnimator? = null

    private val listener = object : ViewPager2.OnPageChangeCallback() {
        override fun onPageScrollStateChanged(state: Int) {
            moving = state != SCROLL_STATE_IDLE
            if (!moving) {
                // 两个占位页只参与滑动。静止后无动画切回对应的真实页面。
                when (selected) {
                    0 -> pager.setCurrentItem(pages.count, false)
                    pages.count + 1 -> pager.setCurrentItem(1, false)
                }
                selected = -1
            }
            val fake = state == SCROLL_STATE_DRAGGING && pager.isFakeDragging
            dots.stateChanged(if (fake) SCROLL_STATE_SETTLING else state)
        }

        override fun onPageSelected(position: Int) {
            if (!moving) return
            selected = position
            dots.select(pages.real(position))
        }

        override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {
            val index = pages.real(position)
            dots.scroll(index, positionOffset)
            if (positionOffset == 0f && ((index == 0 && pager.currentItem == 1) || index == pages.count - 1)) {
                dots.snap(index)
            }
        }
    }

    init {
        pager.layoutDirection = if (rtl) LAYOUT_DIRECTION_RTL else LAYOUT_DIRECTION_LTR
        pager.offscreenPageLimit = 2
        pager.clipChildren = false
        pager.clipToPadding = false
        pager.registerOnPageChangeCallback(listener)
        pager.adapter = pages
        pager.setCurrentItem(1, false)
        addView(pager, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        addView(dots, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL).apply {
            bottomMargin = (10 * resources.displayMetrics.density).roundToInt()
        })
    }

    fun configure(auto: Boolean, interval: Int, duration: Int, margin: Int, left: Int, right: Int) {
        pager.setPadding(left + margin, 0, right + margin, 0)
        if (marginPx != margin) {
            marginPx = margin
            pager.setPageTransformer { page, position ->
                page.translationX = position * if (pager.layoutDirection == LAYOUT_DIRECTION_RTL) -margin else margin
            }
        }
        // 原厂 setDuration 只更新后续动画，setLoopDuration 才会重新排期。
        slideMillis = duration
        if (enabledLoop != auto || seconds != interval) {
            enabledLoop = auto
            seconds = interval
            schedule()
        }
    }

    private val advance = Runnable {
        val distance = pager.width - pager.paddingLeft - pager.paddingRight
        if (distance > 0 && !pager.isFakeDragging && pager.beginFakeDrag()) {
            var previous = 0f
            slide = ValueAnimator.ofFloat(0f, 1f).apply {
                duration = slideMillis.toLong()
                interpolator = PathInterpolator(0.2f, 0f, 0.1f, 1f)
                addUpdateListener {
                    val offset = (it.animatedValue as Float) * distance
                    pager.fakeDragBy(previous - offset)
                    previous = offset
                }
                addListener(object : AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: Animator) {
                        if (pager.isFakeDragging) pager.endFakeDrag()
                        slide = null
                    }
                })
                start()
            }
        }
        schedule()
    }

    private fun schedule() {
        removeCallbacks(advance)
        if (enabledLoop && !touching && isAttachedToWindow && !released) {
            postDelayed(advance, seconds * 1000L + slideMillis)
        }
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                touching = true
                removeCallbacks(advance)
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                touching = false
                schedule()
            }
        }
        return super.dispatchTouchEvent(event)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        schedule()
    }

    private fun stop() {
        touching = false
        removeCallbacks(advance)
        slide?.cancel()
        slide = null
        dots.stop()
    }

    override fun onDetachedFromWindow() {
        stop()
        super.onDetachedFromWindow()
    }

    override fun release() {
        released = true
        pager.unregisterOnPageChangeCallback(listener)
        stop()
        pager.adapter = null
    }
}
