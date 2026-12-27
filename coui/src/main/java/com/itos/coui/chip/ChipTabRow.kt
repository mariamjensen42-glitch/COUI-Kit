package com.itos.coui.chip

import com.itos.coui.scroll.HorizontalRowScroll
import com.itos.coui.scroll.horizontalRowInput

import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.rememberCouiTextStyle
import com.itos.coui.theme.CouiTheme

import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Shader
import android.view.ViewConfiguration
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.dp
import com.itos.coui.backdrop.CouiBackdrop
import com.itos.coui.backdrop.LocalCouiBackdrop
import com.itos.coui.effect.CouiFloatingRenderer
import com.itos.coui.effect.LocalCouiContourGlowEnabled
import com.itos.coui.topappbar.TopAppBarActionVisibility

private val ChipMaskFade = 12.dp
private val ChipShadowExpansion = 100.dp
private const val ChipActionVisibilityDuration = 280

// 原位节点只录制绘制，裁剪负责限制子项命中；阴影在整栏共享层中回放。
private object ChipViewportShape : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val expansion = with(density) { ChipShadowExpansion.toPx() }
        return Outline.Rectangle(Rect(0f, -expansion, size.width, size.height + expansion))
    }
}

/** key 在同一分类栏内唯一，且在重排及重组期间保持稳定。图标不由组件重新着色。 */
data class CouiChipTabItem(
    val key: Any,
    val label: String,
    val enabled: Boolean = true,
    val icon: (@Composable () -> Unit)? = null,
)

/**
 * 单行、受控单选分类栏。非空列表必须提供有效 selectedKey；重复点击不会取消选择。
 * 点击、焦点及 selectedKey 变化会滚动显示对应项目；首次布局保留初始或恢复的位置。
 * animationLevel 对应原厂 1=高、2=中、3=低、4=极低；不读取厂商私有系统属性。
 * itemSpacing 默认遵循原厂 group 的分类间距；宿主可按页面资源配置间隔。
 * leadingAction 位于单选组之外，为 null 时只显示分类列表；leadingActionVisible 控制其动画显隐。
 * 需要退出过渡时保留 leadingAction 内容，只切换 leadingActionVisible。
 * renderers 与项目按顺序对应，不得跨节点复用。
 * selectedColor / selectedContentColor 分别覆盖选中背景与前景；未指定选中前景时沿用 contentColor。
 * 前景色传入 Color.Unspecified 时继承当前内容色。
 * 禁用项的选中与未选中前景均使用 disabledContentColor。
 * themeTint 为中性玻璃底层的染色基准色（强度由库统一控制，透明关闭，不干扰 selectedColor）。
 */
@RequiresApi(34)
@Composable
fun ChipTabRow(
    modifier: Modifier = Modifier,
    items: List<CouiChipTabItem>,
    selectedKey: Any?,
    onSelectedKeyChange: (Any) -> Unit,
    backdrop: CouiBackdrop = checkNotNull(LocalCouiBackdrop.current) {
        "ChipTabRow 需要显式 backdrop 或容器提供的背景源"
    },
    dark: Boolean = CouiTheme.isDark,
    enabled: Boolean = true,
    leadingAction: (@Composable () -> Unit)? = null,
    leadingActionVisible: Boolean = true,
    itemSpacing: Dp = 8.dp,
    animationLevel: Int = 1,
    contentColor: Color = CouiChipTabDefaults.contentColor(dark, enabled),
    disabledContentColor: Color = CouiChipTabDefaults.contentColor(dark, false),
    textStyle: TextStyle = rememberCouiTextStyle(CouiTextKind.Chip),
    contourGlowEnabled: Boolean = LocalCouiContourGlowEnabled.current,
    renderers: List<CouiFloatingRenderer> = items.map { item ->
        key(item.key) { remember { CouiFloatingRenderer.standalone() } }
    },
    selectedColor: Color? = null,
    selectedContentColor: Color = contentColor,
    themeTint: Color = CouiTheme.materialTintFor(dark),
) {
    require(items.map { it.key }.distinct().size == items.size) { "分类项的 key 必须唯一" }
    val selectedIndex = items.indexOfFirst { it.key == selectedKey }
    require(if (items.isEmpty()) selectedKey == null else selectedIndex >= 0) { "选中分类必须属于当前列表" }
    require(itemSpacing.value.isFinite() && itemSpacing >= 0.dp) { "分类间距必须为有限非负值" }
    require(animationLevel in 1..4) { "动画等级必须在 1 到 4 之间" }
    require(renderers.size == items.size && renderers.distinct().size == renderers.size) { "每个分类项必须使用独立渲染器" }
    val scroll = rememberSaveable(animationLevel, saver = Saver<HorizontalRowScroll, Int>(
        save = { it.position }, restore = { HorizontalRowScroll(animationLevel, it, true) },
    )) { HorizontalRowScroll(animationLevel) }
    DisposableEffect(scroll) { onDispose { scroll.dispose() } }
    val context = LocalContext.current
    val configuration = remember(context) { ViewConfiguration.get(context) }
    val screenWidth = context.resources.displayMetrics.widthPixels
    scroll.setRefreshRate(checkNotNull(LocalView.current.display) { "无法读取分类栏所在显示器" }.refreshRate)
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val onSelect by rememberUpdatedState(onSelectedKeyChange)
    val showLeadingAction = leadingAction != null && leadingActionVisible
    val contentPadding by animateDpAsState(
        targetValue = if (showLeadingAction) 8.dp else 16.dp,
        animationSpec = tween(ChipActionVisibilityDuration, easing = FastOutSlowInEasing),
        label = "chipTabContentPadding",
    )
    val viewportLayer = rememberGraphicsLayer()
    val actionLayer = rememberGraphicsLayer()
    var viewportBounds by remember { mutableStateOf(Rect.Zero) }
    Row(modifier.chipMask(scroll, contentPadding, viewportLayer, actionLayer) { viewportBounds },
        verticalAlignment = Alignment.CenterVertically) {
        TopAppBarActionVisibility(visible = showLeadingAction,
            durationMillis = ChipActionVisibilityDuration, easing = FastOutSlowInEasing) {
            Box(Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp)) { leadingAction?.invoke() }
        }
        Layout(
            modifier = Modifier.weight(1f)
                .onPlaced { viewportBounds = Rect(it.positionInParent(), Size(it.size.width.toFloat(), it.size.height.toFloat())) }
                .clip(ChipViewportShape)
                .drawWithContent { viewportLayer.record { this@drawWithContent.drawContent() } }
                .selectableGroup()
                .horizontalRowInput(scroll, enabled, rtl, screenWidth, configuration),
            content = {
                items.forEachIndexed { index, item ->
                    key(item.key) {
                        ChipTab(
                            modifier = Modifier.onFocusChanged { if (it.isFocused) scroll.reveal(index) },
                            selected = selectedKey == item.key,
                            onClick = {
                                if (selectedKey != item.key) onSelect(item.key)
                                scroll.reveal(index)
                            },
                            label = item.label, backdrop = backdrop, dark = dark, enabled = enabled && item.enabled,
                            icon = item.icon, contentColor = if (enabled && item.enabled) contentColor else disabledContentColor,
                            textStyle = textStyle, contourGlowEnabled = contourGlowEnabled, renderer = renderers[index],
                            selectedColor = selectedColor,
                            selectedContentColor = if (enabled && item.enabled) selectedContentColor else disabledContentColor,
                            themeTint = themeTint,
                        )
                    }
                }
            },
        ) { measurables, constraints ->
            require(constraints.hasBoundedWidth) { "分类栏必须有有限宽度" }
            val padding = contentPadding.roundToPx()
            val fade = ChipMaskFade.roundToPx()
            val verticalPadding = 8.dp.roundToPx()
            val spacing = itemSpacing.roundToPx()
            val width = constraints.maxWidth
            val itemMaxWidth = (width - padding * 2 - fade * 2).coerceAtLeast(0)
            val children = measurables.map { it.measure(Constraints(maxWidth = itemMaxWidth, maxHeight = constraints.maxHeight)) }
            val contentWidth = children.sumOf { it.width } + (children.size - 1).coerceAtLeast(0) * spacing
            val height = constraints.constrainHeight((children.maxOfOrNull { it.height } ?: 32.dp.roundToPx()) + verticalPadding * 2)
            val lefts = IntArray(children.size)
            var used = 0
            children.forEachIndexed { index, child ->
                lefts[index] = if (rtl) contentWidth - used - child.width else used
                used += child.width + spacing
            }
            scroll.layout(width, padding, contentWidth, lefts, children.map { it.width }.toIntArray(), rtl,
                selectedKey, selectedIndex)
            layout(width, height) {
                children.forEachIndexed { index, child -> child.place(padding + lefts[index] - scroll.position, verticalPadding) }
            }
        }
    }
}

private fun Modifier.chipMask(scroll: HorizontalRowScroll, padding: Dp, viewportLayer: GraphicsLayer, actionLayer: GraphicsLayer,
    viewportBounds: () -> Rect): Modifier = drawWithCache {
    val bounds = viewportBounds()
    val inset = padding.roundToPx().toFloat()
    val fade = ChipMaskFade.toPx()
    // 渐隐在停靠边界处结束，避免覆盖按内边距对齐的完整胶囊。
    val left = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_OUT)
        shader = LinearGradient(inset - fade, 0f, inset, 0f, -1, 0, Shader.TileMode.CLAMP)
    }
    val right = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_OUT)
        shader = LinearGradient(bounds.width - inset, 0f, bounds.width - inset + fade, 0f, 0, -1, Shader.TileMode.CLAMP)
    }
    val expansion = ChipShadowExpansion.toPx()
    onDrawWithContent {
        // 列表原位只录制；完整动作槽位随后回放，保留其位置、淡化与外围投影。
        actionLayer.record { this@onDrawWithContent.drawContent() }
        val canvas = drawContext.canvas.nativeCanvas
        val layer = canvas.saveLayer(0f, -expansion, size.width, size.height + expansion, null)
        val viewport = canvas.save()
        canvas.translate(bounds.left, bounds.top)
        val clip = canvas.save()
        val fadeLeft = scroll.position > 0
        val fadeRight = scroll.position < scroll.maximum
        canvas.clipRect(if (fadeLeft) inset - fade else -100f, -100f,
            if (fadeRight) bounds.width - inset + fade else bounds.width + 100f, bounds.height + 100f)
        drawLayer(viewportLayer)
        canvas.restoreToCount(clip)
        if (fadeLeft) canvas.drawRect(inset - fade, -100f, inset, bounds.height + 100f, left)
        if (fadeRight) canvas.drawRect(bounds.width - inset, -100f, bounds.width - inset + fade, bounds.height + 100f, right)
        canvas.restoreToCount(viewport)
        // 原厂图标标签以正 elevation 排在列表之后，不受列表的 DST_OUT 遮罩擦除。
        drawLayer(actionLayer)
        canvas.restoreToCount(layer)
    }
}
