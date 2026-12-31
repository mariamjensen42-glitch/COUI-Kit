package com.itos.coui.expandable

import android.view.View
import android.view.ViewGroup
import android.widget.AbsListView
import android.widget.BaseExpandableListAdapter
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionContext
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCompositionContext
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.viewinterop.AndroidView
import com.itos.coui.R
import com.itos.coui.effect.couiButtonFeedback

/**
 * 受控分组列表。每个组键必须唯一且稳定，宿主需提供有限高度。
 * 组头点击由列表处理，子项的交互由 [childContent] 提供。首次展示直接采用 [expandedGroups]。
 */
@Composable
fun <K : Any> ExpandableList(
    groups: List<K>,
    expandedGroups: Set<K>,
    onExpandedChange: (group: K, expanded: Boolean) -> Unit,
    childCount: (group: K) -> Int,
    modifier: Modifier = Modifier,
    animated: Boolean = true,
    groupContent: @Composable (group: K, expanded: Boolean) -> Unit,
    childContent: @Composable (group: K, child: Int) -> Unit,
) {
    val keys = groups.toList()
    require(keys.distinct().size == keys.size) { "分组键必须唯一" }
    val counts = keys.map(childCount)
    require(counts.all { it >= 0 }) { "子项数量不能为负数" }
    val expanded = keys.map { it in expandedGroups }
    // 结构改变时重建原生位置映射，避免缓存的子项索引访问新数据。
    key(keys, counts) {
        val parent = rememberCompositionContext()
        val open = rememberUpdatedState(expanded)
        val change = rememberUpdatedState(onExpandedChange)
        val header = rememberUpdatedState(groupContent)
        val child = rememberUpdatedState(childContent)
        AndroidView(
            modifier = modifier,
            factory = { context ->
                val rows = ExpandableRows(parent, keys, counts, open, change, header, child)
                ExpandableHost(context, rows)
            },
            onReset = null,
            onRelease = { it.release() },
            update = { it.sync(expanded, animated) },
        )
    }
}

internal class ExpandableRows<K : Any>(
    private val parentContext: CompositionContext,
    private val keys: List<K>,
    private val counts: List<Int>,
    private val expanded: State<List<Boolean>>,
    private val change: State<(K, Boolean) -> Unit>,
    private val header: State<@Composable (K, Boolean) -> Unit>,
    private val child: State<@Composable (K, Int) -> Unit>,
) : BaseExpandableListAdapter() {
    val motions = mutableMapOf<Int, GroupMotion>()

    fun toggle(group: Int) {
        change.value(keys[group], !expanded.value[group])
    }

    override fun getGroupCount() = keys.size
    override fun getGroup(groupPosition: Int) = keys[groupPosition]
    override fun getGroupId(groupPosition: Int) = groupPosition.toLong()
    override fun hasStableIds() = true
    override fun getChild(groupPosition: Int, childPosition: Int) = childPosition
    override fun getChildId(groupPosition: Int, childPosition: Int) = childPosition.toLong()
    override fun getChildTypeCount() = 2
    override fun getChildType(groupPosition: Int, childPosition: Int) = if (groupPosition in motions) 0 else 1
    override fun getChildrenCount(groupPosition: Int) = if (groupPosition in motions) 1 else counts[groupPosition]
    override fun isChildSelectable(groupPosition: Int, childPosition: Int) = false
    override fun areAllItemsEnabled() = false

    private fun row(parent: ViewGroup, recycled: View?): ComposeView =
        recycled as? ComposeView ?: ComposeView(parent.context).apply {
            layoutParams = AbsListView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setParentCompositionContext(parentContext)
        }

    override fun getGroupView(groupPosition: Int, isExpanded: Boolean, convertView: View?, parent: ViewGroup): View =
        row(parent, convertView).apply {
            // ListView 在占位高度改变时可重复索取同一行。内容槽通过 State 保持最新。
            if (tag == groupPosition) return@apply
            tag = groupPosition
            setContent {
                val id = keys[groupPosition]
                key(id) {
                    val active = remember { derivedStateOf { expanded.value[groupPosition] } }.value
                    val label = stringResource(if (active) R.string.coui_group_open else R.string.coui_group_closed)
                    val source = remember { MutableInteractionSource() }
                    Box(Modifier.fillMaxWidth().semantics { stateDescription = label }
                        .couiButtonFeedback(interactionSource = source, list = true)
                        .clickable(source, null, role = Role.Button) { toggle(groupPosition) }) {
                        header.value(id, active)
                    }
                }
            }
        }

    override fun getChildView(groupPosition: Int, childPosition: Int, isLastChild: Boolean,
        convertView: View?, parent: ViewGroup): View {
        val id = keys[groupPosition]
        val motion = motions[groupPosition]
        if (motion != null) {
            val strip = convertView as? AnimationStrip ?: AnimationStrip(parent.context, parentContext)
            strip.bind(motion, counts[groupPosition]) { index -> child.value(id, index) }
            return strip
        }
        return row(parent, convertView).apply {
            val binding = getCombinedChildId(groupPosition.toLong(), childPosition.toLong())
            if (tag == binding) return@apply
            tag = binding
            setContent { key(id, childPosition) { child.value(id, childPosition) } }
        }
    }
}
