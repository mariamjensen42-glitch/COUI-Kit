package com.itos.coui.emptyview

import android.graphics.Typeface
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.itos.coui.effect.couiTextActionFeedback
import com.itos.coui.scroll.couiVerticalScroll
import com.itos.coui.text.couiTextStyle
import com.itos.coui.theme.CouiTheme
import kotlin.math.roundToInt

/** 原厂空状态尺寸。当前版本的中、大尺寸共用插图规格和定位比例。 */
enum class CouiEmptyStateSize { Auto, Small, Medium, Large }

/** 自动模式下可用高度不足 200dp 时收起插图。操作文字和回调需同时提供。 */
@Composable
fun EmptyState(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String = "",
    actionText: String = "",
    onAction: (() -> Unit)? = null,
    size: CouiEmptyStateSize = CouiEmptyStateSize.Auto,
    illustration: (@Composable () -> Unit)? = null,
) {
    require(actionText.isEmpty() == (onAction == null)) { "操作文字和回调需同时提供或同时省略" }
    val colors = CouiTheme.colorScheme
    val density = LocalDensity.current
    val threshold = with(density) { 200.dp.roundToPx() }
    fun compact(height: Int) = size == CouiEmptyStateSize.Small ||
        (size == CouiEmptyStateSize.Auto && height < threshold)
    // 原厂按父级给出的高度选择插图，再按最终测量高度分配上下留白。
    BoxWithConstraints(modifier.fillMaxWidth().layout { measurable, constraints ->
        val group = measurable.measure(constraints.copy(minHeight = 0))
        val height = group.height.coerceAtLeast(constraints.minHeight)
        val ratio = if (compact(height)) .5f else .45f
        layout(group.width, height) {
            group.place(0, ((height - group.height) * ratio).roundToInt())
        }
    }, contentAlignment = Alignment.TopCenter) {
        val showImage = !compact(constraints.maxHeight)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // EmptyStateAnimView 即使没有图片资源也参与测量。收起时保留槽内状态，但不放置子节点。
            Box(Modifier.layout { measurable, limits ->
                val image = measurable.measure(limits)
                if (showImage) layout(image.width, image.height) { image.place(0, 0) }
                else layout(0, 0) {}
            }.size(120.dp, 100.dp), contentAlignment = Alignment.Center) {
                illustration?.invoke()
            }
            if (title.isNotEmpty() || subtitle.isNotEmpty()) {
                val scroll = rememberScrollState()
                // COUIMaxHeightScrollView 先于操作按钮测量，只有内容超高时才允许越界回弹。
                val maxTextHeight = with(density) { 92.dp.toPx().toInt().toDp() }
                Column(Modifier.width(280.dp).heightIn(max = maxTextHeight)
                    .emptyTextEdges(scroll).couiVerticalScroll(scroll, enabled = scroll.maxValue > 0)) {
                    if (title.isNotEmpty()) {
                        BasicText(title, Modifier.fillMaxWidth(), maxLines = 2, overflow = TextOverflow.Ellipsis,
                            style = emptyTextStyle(16, 1.05f, medium = true).copy(color = colors.onSurface))
                    }
                    if (subtitle.isNotEmpty()) {
                        BasicText(subtitle, Modifier.fillMaxWidth().padding(top = 2.dp),
                            maxLines = 3, overflow = TextOverflow.Ellipsis,
                            style = emptyTextStyle(12, 1f, medium = false).copy(color = colors.onSurfaceVariant))
                    }
                }
            }
            if (onAction != null) {
                val source = remember { MutableInteractionSource() }
                BasicText(actionText, Modifier.padding(top = 8.dp)
                    .couiTextActionFeedback(source)
                    .clickable(source, indication = null, role = Role.Button, onClick = onAction)
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                    style = emptyTextStyle(14, 1.1f, medium = true).copy(color = colors.accentOnSurface))
            }
        }
    }
}

@Composable
private fun emptyTextStyle(spSize: Int, spacing: Float, medium: Boolean): TextStyle {
    val density = LocalDensity.current
    return remember(density, spSize, spacing, medium) {
        val family = if (medium) "sans-serif-medium" else "sans-serif"
        val pixels = with(density) { spSize.sp.roundToPx().toFloat() }
        couiTextStyle(Typeface.create(family, Typeface.NORMAL), if (medium) 500 else 400,
            pixels, spacing, includeFontPadding = true, density = density).copy(textAlign = TextAlign.Center)
    }
}

// 只对可滚动的文字做边缘渐隐，插图和操作不参与遮罩。
private fun Modifier.emptyTextEdges(scroll: ScrollState) = graphicsLayer {
    compositingStrategy = if (scroll.maxValue > 0) CompositingStrategy.Offscreen else CompositingStrategy.Auto
}.drawWithContent {
    drawContent()
    val limit = minOf(30.dp.roundToPx().toFloat(), size.height / 2f)
    val top = minOf(limit, scroll.value.toFloat())
    val bottom = minOf(limit, (scroll.maxValue - scroll.value).toFloat())
    if (top > 0f) {
        drawRect(Brush.verticalGradient(listOf(Color.Black, Color.Transparent), endY = top),
            blendMode = BlendMode.DstOut)
    }
    if (bottom > 0f) {
        drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black),
            startY = size.height - bottom, endY = size.height), blendMode = BlendMode.DstOut)
    }
}
