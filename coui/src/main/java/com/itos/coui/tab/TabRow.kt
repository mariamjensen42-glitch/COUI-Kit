package com.itos.coui.tab

import android.animation.ArgbEvaluator
import android.graphics.Typeface
import android.view.ViewConfiguration
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.LayoutModifier
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.itos.coui.effect.couiButtonFeedback
import com.itos.coui.input.CouiHapticFeedback
import com.itos.coui.input.performCouiHapticFeedback
import com.itos.coui.layout.CouiLayoutGrid
import com.itos.coui.scroll.HorizontalRowScroll
import com.itos.coui.scroll.horizontalRowInput
import com.itos.coui.text.couiTextStyle
import com.itos.coui.theme.CouiTheme
import kotlin.math.abs

/**
 * 手机管家应用清理页的文字标签栏。按文字宽度分配间距，超宽时允许横向拖动。
 * [selectedIndex] 由宿主持有。[pagerState] 只用于跟随手势，点击后的翻页由 [onSelect] 处理。
 */
@Composable
fun TabRow(
    modifier: Modifier = Modifier,
    titles: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    pagerState: PagerState? = null,
    hapticFeedbackEnabled: Boolean = true,
) {
    require(selectedIndex in titles.indices && titles.none { it.isBlank() }) { "标签文字不能为空，选中位置必须有效" }
    require(pagerState == null || pagerState.pageCount == titles.size) { "标签数必须与页数一致" }
    val view = LocalView.current
    val density = LocalDensity.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val configuration = remember(view) { ViewConfiguration.get(view.context) }
    val scroll = rememberSaveable(saver = Saver<HorizontalRowScroll, Int>(
        save = { it.position }, restore = { HorizontalRowScroll(1, it, true, centerSelection = true) },
    )) { HorizontalRowScroll(1, centerSelection = true) }
    DisposableEffect(scroll) { onDispose { scroll.dispose() } }
    view.display?.let { scroll.setRefreshRate(it.refreshRate) }
    val motion = remember(titles.size, pagerState) { TabMotion(selectedIndex) }
    var dragStart by remember(pagerState, titles.size) { mutableIntStateOf(-1) }
    val dragging = dragStart >= 0
    if (pagerState != null) {
        LaunchedEffect(pagerState, titles.size) {
            pagerState.interactionSource.interactions.collect {
                if (it is DragInteraction.Start) dragStart = pagerState.settledPage
            }
        }
        if (dragging && !pagerState.isScrollInProgress) SideEffect { dragStart = -1 }
    }
    val page = if (dragging && pagerState != null) {
        (pagerState.currentPage + pagerState.currentPageOffsetFraction).coerceIn(0f, titles.lastIndex.toFloat())
    } else null
    LaunchedEffect(selectedIndex, dragging, motion) { motion.select(selectedIndex, dragging) }
    val colors = CouiTheme.colorScheme
    val normal = remember(density) {
        couiTextStyle(Typeface.DEFAULT, 400, with(density) { 16.dp.roundToPx().toFloat() }, 1f, false, density)
    }
    val selected = remember(density) {
        couiTextStyle(Typeface.create("sans-serif-medium", Typeface.NORMAL), 500,
            with(density) { 16.dp.roundToPx().toFloat() }, 1f, false, density)
    }
    val window = LocalWindowInfo.current.containerDpSize
    Layout(
        modifier = modifier.fillMaxWidth().height(40.dp).clipToBounds().selectableGroup()
            .then(if (scroll.maximum > 0) Modifier.tabFadingEdges(scroll) else Modifier)
            .horizontalRowInput(scroll, scroll.maximum > 0, rtl, view.resources.displayMetrics.widthPixels, configuration),
        content = {
            titles.forEachIndexed { index, title ->
                val active = index == if (dragging) dragStart else selectedIndex
                val progress = motion.emphasis(index, page, dragStart)
                val color = motion.mix(progress, colors.onSurfaceVariant, colors.onSurface)
                TabLabel(title, active, if (active) selected else normal, color,
                    hapticFeedbackEnabled, onFocus = { scroll.reveal(index) }, onClick = { onSelect(index) })
            }
            Box(Modifier.background(colors.onSurface))
        },
    ) { children, constraints ->
        require(constraints.hasBoundedWidth) { "标签栏需要有限宽度" }
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val count = titles.size
        val text = IntArray(count) { children[it].maxIntrinsicWidth(height).coerceAtMost((width * .7f).toInt()) }
        val grid = CouiLayoutGrid.forWindow(DpSize(width.toDp(), window.height))
        val margin = grid.margin.roundToPx()
        val gap = (if (grid == CouiLayoutGrid.Compact) 20.dp else 24.dp).roundToPx()
        val total = text.sum()
        val minimum = total + (count - 1) * gap + margin * 2
        val limit = 360.dp.roundToPx()
        // COUISlidingTabStrip 以整像素计算两侧留白。getTabMinWidth 实际返回 0。
        val half: Int
        val padding: Int
        if (minimum <= limit) {
            val spacing = maxOf((minOf(width, limit) - total) / (count + 1), gap)
            half = spacing / 2
            padding = ((width - limit).coerceAtLeast(0) + spacing) / 2
        } else {
            half = gap / 2
            padding = if (minimum <= width) (width - total - count * gap) / 2 else margin - half
        }
        val widths = IntArray(count) { text[it] + 2 * half }
        val contentWidth = widths.sum()
        val lefts = IntArray(count)
        var used = 0
        val cells = widths.mapIndexed { index, cell ->
            lefts[index] = if (rtl) contentWidth - used - cell else used
            used += cell
            children[index].measure(Constraints(text[index], cell, height, height))
        }
        scroll.layout(width, padding, contentWidth, lefts, widths, rtl, selectedIndex, selectedIndex, page)
        val from = page?.toInt() ?: motion.from
        val to = if (page != null) minOf(from + 1, count - 1) else motion.to
        val fraction = if (page != null) page - from else motion.fraction.value
        val left = lefts[from] + half + (lefts[to] - lefts[from]) * fraction
        val line = (text[from] + (text[to] - text[from]) * fraction).toInt()
        val center = left.toInt() + line / 2
        val radius = maxOf(line, 32.dp.roundToPx()) / 2
        val indicator = children.last().measure(Constraints.fixed(radius * 2, 2.dp.roundToPx()))
        layout(width, height) {
            val start = padding - scroll.position + if (rtl) (width - padding * 2 - contentWidth).coerceAtLeast(0) else 0
            cells.forEachIndexed { index, cell -> cell.place(start + lefts[index], 0) }
            indicator.place(start + center - radius, height - indicator.height)
        }
    }
}

private fun Modifier.tabFadingEdges(scroll: HorizontalRowScroll): Modifier =
    graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }.drawWithCache {
        val limit = minOf(58.dp.roundToPx().toFloat(), size.width / 2)
        val left = scroll.position.toFloat().coerceIn(0f, limit)
        val right = (scroll.maximum - scroll.position).toFloat().coerceIn(0f, limit)
        val colors = listOf(Color.Black, Color.Transparent)
        val start = if (left > 1f) Brush.horizontalGradient(colors, endX = left) else null
        val end = if (right > 1f) Brush.horizontalGradient(colors, startX = size.width, endX = size.width - right) else null
        onDrawWithContent {
            drawContent()
            if (start != null) drawRect(start, size = Size(left, size.height), blendMode = BlendMode.DstOut)
            if (end != null) drawRect(end, topLeft = Offset(size.width - right, 0f),
                size = Size(right, size.height), blendMode = BlendMode.DstOut)
        }
    }

@Composable
private fun TabLabel(
    title: String,
    active: Boolean,
    style: TextStyle,
    color: Color,
    haptic: Boolean,
    onFocus: () -> Unit,
    onClick: () -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val view = LocalView.current
    val vibrate by rememberUpdatedState(haptic && !active)
    Box(
        Modifier.clip(RoundedCornerShape(8.dp)).onFocusChanged { if (it.isFocused) onFocus() }
            .pointerInput(view) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    view.performCouiHapticFeedback(CouiHapticFeedback.Switch, vibrate)
                }
            }
            .couiButtonFeedback(interactionSource = source)
            .selectable(active, source, indication = null, role = Role.Tab, onClick = onClick)
            .then(TabCellPadding),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(title, style = style.copy(color = if (pressed) CouiTheme.colorScheme.onSurface else color),
            maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
    }
}

// 父布局传入文字宽和整项宽。限制长标题时仍保留两侧可点区域。
private object TabCellPadding : LayoutModifier {
    override fun IntrinsicMeasureScope.maxIntrinsicWidth(measurable: IntrinsicMeasurable, height: Int) =
        measurable.maxIntrinsicWidth(height)

    override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints) =
        with(constraints) {
            val label = measurable.measure(Constraints.fixed(minWidth, maxHeight))
            layout(maxWidth, maxHeight) { label.place((maxWidth - minWidth) / 2, 0) }
        }
}

private class TabMotion(initial: Int) {
    var from by mutableIntStateOf(initial)
    var to by mutableIntStateOf(initial)
    val fraction = Animatable(1f)
    private val evaluator = ArgbEvaluator()
    private var following = false

    suspend fun select(index: Int, dragging: Boolean) {
        if (dragging || following) {
            from = index
            to = index
            following = dragging
            fraction.snapTo(1f)
        } else if (index != to) {
            val reversing = index == from && fraction.value < 1f
            val start = if (reversing) 1f - fraction.value else 0f
            from = to
            to = index
            fraction.snapTo(start)
            val duration = minOf(300, 150 + abs(to - from) * 50)
            fraction.animateTo(1f, tween(duration, easing = CubicBezierEasing(.33f, 0f, .67f, 1f)))
        }
    }

    fun emphasis(index: Int, page: Float?, dragStart: Int): Float {
        if (page != null) {
            val distance = abs(index - page)
            if (distance >= 1f) return 0f
            val anchor = if (page >= dragStart) page.toInt() else kotlin.math.ceil(page).toInt()
            val progress = (abs(page - anchor) * 2f - 1f).coerceIn(0f, 1f)
            return if (index == anchor) 1f - progress else progress
        }
        return when (index) {
            to -> fraction.value
            from -> 1f - fraction.value
            else -> 0f
        }
    }

    fun mix(progress: Float, normal: Color, selected: Color): Color = when (progress) {
        0f -> normal
        1f -> selected
        else -> Color(evaluator.evaluate(progress, normal.toArgb(), selected.toArgb()) as Int)
    }
}
