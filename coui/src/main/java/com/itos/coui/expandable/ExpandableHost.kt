package com.itos.coui.expandable

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.SoundEffectConstants
import android.view.animation.PathInterpolator
import android.widget.ExpandableListView

/** 由原生列表维护组位置、可见范围和末行展开时的定位滚动。 */
internal class ExpandableHost(context: Context, private val rows: ExpandableRows<*>) :
    ExpandableListView(context) {
    private var initial = true
    private var animated = true

    init {
        isSaveEnabled = false
        // AbsListView 默认关闭子视图裁剪，动画临时行会越过列表底边画到宿主卡片外；
        // 原厂按视口边界裁剪并提前结束，这里恢复裁剪使溢出与视口一致。
        clipChildren = true
        divider = null
        dividerHeight = 0
        setChildDivider(null)
        setGroupIndicator(null)
        setChildIndicator(null)
        selector = ColorDrawable(Color.TRANSPARENT)
        setFooterDividersEnabled(false)
        overScrollMode = OVER_SCROLL_IF_CONTENT_SCROLLS
        isNestedScrollingEnabled = true
        setAdapter(rows)
        // 物理键盘与平台无障碍操作走原生组点击。触摸由组头的 Compose 点击区域处理
        // （Compose 1.13 的 Modifier.clickable 已自动播放系统点击音，不在此重复）。
        // 原厂 COUIExpandableListView$a.onGroupClick 在折叠/展开前调用 playSoundEffect(CLICK)。
        setOnGroupClickListener { _, _, group, _ ->
            playSoundEffect(SoundEffectConstants.CLICK)
            rows.toggle(group)
            true
        }
    }

    fun sync(expanded: List<Boolean>, animate: Boolean) {
        animated = animate
        expanded.forEachIndexed { group, open ->
            val running = rows.motions[group]
            if (running != null && !animate) {
                finish(running, open)
            } else if ((running?.opening ?: isGroupExpanded(group)) != open) {
                change(group, open, running)
            }
        }
        initial = false
    }

    private fun change(group: Int, open: Boolean, running: GroupMotion?) {
        if (running != null) {
            running.reverse(open)
            return
        }
        val first = visibleGroup(firstVisiblePosition)
        val last = visibleGroup(lastVisiblePosition)
        if (initial || !animated || !isAttachedToWindow || group !in first..last ||
            rows.getChildrenCount(group) == 0) {
            if (open) expandGroup(group, false) else collapseGroup(group)
            return
        }
        if (open && group == last && childCount > 0 &&
            getChildAt(childCount - 1).bottom >= height - listPaddingBottom) {
            // 原厂组点击在这里返回 false，由平台定位到最后一个子项，并以组头为滚动边界。
            expandGroup(group, true)
            return
        }
        val motion = GroupMotion(this, group, open, group == rows.groupCount - 1)
        rows.motions[group] = motion
        if (open) {
            if (!expandGroup(group, false)) finish(motion, true)
        } else {
            rows.notifyDataSetChanged()
        }
    }

    private fun visibleGroup(flat: Int): Int =
        if (flat < 0 || flat >= count) -1 else getPackedPositionGroup(getExpandableListPosition(flat))

    fun outside(motion: GroupMotion): Boolean {
        if (motion.useBottomBound) return motion.opening && (motion.strip?.bottom ?: 0) > bottom
        val last = visibleGroup(lastVisiblePosition)
        if (motion.group !in visibleGroup(firstVisiblePosition)..last) return true
        return motion.opening && last == motion.group &&
            getPackedPositionChild(getExpandableListPosition(lastVisiblePosition)) == 0
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)
        // 组头滑出屏幕后，占位行可能根本没有被创建，不能一直停留在临时数据集。
        for (motion in rows.motions.values) motion.afterLayout()
    }

    fun finish(motion: GroupMotion, open: Boolean) {
        if (rows.motions[motion.group] !== motion) return
        rows.motions.remove(motion.group)
        motion.dispose()
        if (!open && isGroupExpanded(motion.group)) collapseGroup(motion.group)
        else rows.notifyDataSetChanged()
    }

    private fun settle() {
        for (motion in rows.motions.values.toList()) finish(motion, motion.opening)
    }

    override fun onDetachedFromWindow() {
        settle()
        super.onDetachedFromWindow()
    }

    fun release() {
        settle()
        setOnGroupClickListener(null)
        setAdapter(null as android.widget.ExpandableListAdapter?)
    }
}

internal class GroupMotion(
    private val host: ExpandableHost,
    val group: Int,
    opening: Boolean,
    lastGroup: Boolean,
) {
    var useBottomBound = lastGroup
        private set
    var opening = opening
        private set
    var strip: AnimationStrip? = null
    var current = -1
        private set
    var measured = -1
    val limit = host.bottom * if (opening) 2 else 1
    private var animator: ValueAnimator? = null
    private var queued = false
    private val start = Runnable {
        queued = false
        if (strip?.parent !== host || measured < 0) host.finish(this, opening) else play()
    }

    fun afterLayout() {
        if (animator == null && !queued) {
            queued = true
            host.post(start)
        }
    }

    fun reverse(open: Boolean) {
        opening = open
        if (animator != null) {
            // 原厂反向时改传占位行的 isLastChild。动画组始终只有这一行。
            useBottomBound = true
            cancel()
            play()
        } else {
            // 同一布局帧内再次切换，尚无中间高度。
            host.finish(this, open)
        }
    }

    private fun play() {
        val from = if (current >= 0) current else if (opening) 0 else measured
        val to = if (opening) measured else 0
        var firstFrame = true
        val value = ValueAnimator.ofInt(from, to)
        animator = value
        value.duration = 400L
        value.interpolator = PathInterpolator(0.3f, 0f, 0.1f, 1f)
        value.addUpdateListener {
            if (!firstFrame && (strip?.parent !== host || host.outside(this))) {
                host.finish(this, opening)
            } else {
                firstFrame = false
                val next = it.animatedValue as Int
                current = next
                if (strip?.measuredHeight != next) strip?.requestLayout()
            }
        }
        value.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                host.finish(this@GroupMotion, opening)
            }
        })
        value.start()
    }

    private fun cancel() {
        animator?.apply {
            removeAllListeners()
            removeAllUpdateListeners()
            cancel()
        }
        animator = null
    }

    fun dispose() {
        host.removeCallbacks(start)
        cancel()
        strip = null
    }
}
