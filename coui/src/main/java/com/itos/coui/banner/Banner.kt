package com.itos.coui.banner

import android.content.Context
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionContext
import androidx.compose.runtime.State
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCompositionContext
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.recyclerview.widget.RecyclerView

/** 横向循环卡片。宿主提供有限宽高，内容索引始终是真实页索引。宽屏自动使用展开列表。 */
@Composable
fun Banner(
    count: Int,
    modifier: Modifier = Modifier,
    autoLoop: Boolean = true,
    loopSeconds: Int = 5,
    durationMillis: Int = 950,
    pageMargin: Dp = 24.dp,
    leftItemWidth: Dp = 0.dp,
    rightItemWidth: Dp = 0.dp,
    expanded: Boolean = false,
    content: @Composable (index: Int) -> Unit,
) {
    require(count in 0..Int.MAX_VALUE - 2)
    require(loopSeconds > 0 && durationMillis > 0)
    require(listOf(pageMargin, leftItemWidth, rightItemWidth).all { it.value.isFinite() && it.value >= 0 })
    if (count == 0) return

    val list = expanded || LocalConfiguration.current.screenWidthDp >= 600
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val density = LocalDensity.current
    key(count, list, rtl, density.density) {
        // 列表缩短时，旧占位页释放前不能读到新内容槽。
        val parent = rememberCompositionContext()
        val slot = rememberUpdatedState(content)
        AndroidView<BannerHost>(
            modifier = modifier,
            onReset = null,
            factory = { context ->
                val pages = BannerPages(count, list, parent, slot)
                if (list) ExpandedBanner(context, pages) else PagedBanner(context, pages, rtl)
            },
            update = { view ->
                if (view is PagedBanner) with(density) {
                    view.configure(autoLoop, loopSeconds, durationMillis, pageMargin.roundToPx(),
                        leftItemWidth.roundToPx(), rightItemWidth.roundToPx())
                }
            },
            onRelease = { view -> view.release() },
        )
    }
}

internal abstract class BannerHost(context: Context) : android.widget.FrameLayout(context) {
    abstract fun release()
}

internal class BannerPages(
    val count: Int,
    private val expanded: Boolean,
    private val parent: CompositionContext,
    private val slot: State<@Composable (Int) -> Unit>,
) : RecyclerView.Adapter<BannerPages.Holder>() {
    class Holder(val page: ComposeView) : RecyclerView.ViewHolder(page)

    override fun getItemCount(): Int = if (expanded) count else count + 2

    fun real(position: Int): Int = when {
        expanded -> position
        position == 0 -> count - 1
        position == count + 1 -> 0
        else -> position - 1
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(ComposeView(parent.context).apply {
            layoutParams = RecyclerView.LayoutParams(MATCH_PARENT, MATCH_PARENT)
            setParentCompositionContext(this@BannerPages.parent)
        })

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val index = real(position)
        holder.page.setContent { key(position) { slot.value(index) } }
    }

    override fun onViewRecycled(holder: Holder) {
        holder.page.disposeComposition()
    }
}
