package com.itos.coui.expandable

import android.content.Context
import android.view.MotionEvent
import android.view.ViewGroup
import android.widget.AbsListView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionContext
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.Constraints

/** 动画期间只暴露一个不可操作的裁剪窗口，子项仍按原宽和自然高度排版。 */
internal class AnimationStrip(context: Context, parentContext: CompositionContext) : ViewGroup(context) {
    private val content = ComposeView(context).apply { setParentCompositionContext(parentContext) }
    private var bound: GroupMotion? = null

    init {
        layoutParams = AbsListView.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        descendantFocusability = FOCUS_BLOCK_DESCENDANTS
        clipChildren = true
        addView(content)
    }

    fun bind(motion: GroupMotion, count: Int, item: @Composable (Int) -> Unit) {
        if (bound === motion && motion.strip === this) return
        if (bound?.strip === this) bound?.strip = null
        bound = motion
        motion.strip = this
        content.setContent {
            key(motion) {
                SubcomposeLayout { constraints ->
                    val width = constraints.maxWidth
                    val row = Constraints.fixedWidth(width)
                    val children = mutableListOf<androidx.compose.ui.layout.Placeable>()
                    var total = 0
                    for (index in 0 until count) {
                        val child = subcompose(index) {
                            Box(Modifier.fillMaxWidth().clipToBounds()) { item(index) }
                        }.single().measure(row)
                        children.add(child)
                        total += child.height
                        // 保留越过测量上限的整项。原厂展开最多预量两屏，收起预量一屏。
                        if (total > motion.limit) break
                    }
                    layout(width, total) {
                        var y = 0
                        for (child in children) {
                            child.place(0, y)
                            y += child.height
                        }
                    }
                }
            }
        }
        requestLayout()
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean = false

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        content.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
            MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED))
        val motion = checkNotNull(bound)
        motion.measured = content.measuredHeight
        val height = if (motion.current >= 0) motion.current else if (motion.opening) 0 else motion.measured
        setMeasuredDimension(width, height)
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        content.layout(0, 0, content.measuredWidth, content.measuredHeight)
    }
}
