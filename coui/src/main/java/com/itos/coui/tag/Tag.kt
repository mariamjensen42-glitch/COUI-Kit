package com.itos.coui.tag

import android.graphics.Typeface
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.itos.coui.text.couiTextStyle
import com.itos.coui.theme.CouiTheme
import com.itos.coui.theme.ProvideCouiContent

/** [Tag] 的填充、文字与描边颜色。 */
@Immutable
data class CouiTagColors(
    val containerColor: Color,
    val contentColor: Color,
    val strokeColor: Color,
)

/**
 * 小型状态标签，对应原厂 `COUITagView`：可带前置与后置图标，单行文字末尾省略。
 * 标签本身不处理点击；需要点击操作或按压反馈时使用 [com.itos.coui.chip.Chip]。
 *
 * [leadingIcon] 位于 5×10dp 的图片槽，上下各留 3dp、与文字间隔 2dp；
 * [trailingIcon] 按自身尺寸紧随文字，不附加间距。两个槽位继承 [CouiTagColors.contentColor]。
 * 空字符串不组合文字，可只显示图标。
 * [text] 使用原厂固定像素字号（默认 10dp，不随系统字体缩放）；[textSize] 以 dp 指定。
 * 内容被 [shape] 裁切；[strokeWidth] 为 0 或 [CouiTagColors.strokeColor] 透明时不绘制描边。
 */
@Composable
fun Tag(
    modifier: Modifier = Modifier,
    text: String,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    colors: CouiTagColors = CouiTagDefaults.colors(),
    shape: Shape = CouiTagDefaults.Shape,
    strokeWidth: Dp = CouiTagDefaults.StrokeWidth,
    textSize: Dp = CouiTagDefaults.TextSize,
) {
    require(textSize > 0.dp) { "标签字号必须大于 0dp" }
    require(strokeWidth >= 0.dp) { "标签描边宽度不能为负数" }
    val style = CouiTagDefaults.textStyle(textSize, colors.contentColor)
    ProvideCouiContent(color = colors.contentColor) {
        Layout(
            modifier = modifier
                .clip(shape)
                .background(colors.containerColor, shape)
                .then(if (strokeWidth > 0.dp) Modifier.border(strokeWidth, colors.strokeColor, shape) else Modifier)
                .padding(horizontal = 3.dp),
            content = {
                if (leadingIcon != null) {
                    Box(Modifier.padding(vertical = 3.dp).size(width = 5.dp, height = 10.dp),
                        contentAlignment = Alignment.Center) { leadingIcon() }
                }
                if (text.isNotEmpty()) {
                    BasicText(text, style = style, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (trailingIcon != null) Box(contentAlignment = Alignment.Center) { trailingIcon() }
            },
        ) {
            measurables, constraints ->
            val loose = constraints.copy(minWidth = 0, minHeight = 0)
            var index = 0
            val leading = if (leadingIcon != null) measurables[index++].measure(loose) else null
            val gap = if (leading != null) 2.dp.roundToPx() else 0
            val trailing = if (trailingIcon != null) measurables.last().measure(loose) else null
            val fixedWidth = (leading?.width ?: 0) + gap + (trailing?.width ?: 0)
            val text = if (text.isNotEmpty()) {
                val maxTextWidth = if (constraints.hasBoundedWidth) {
                    (constraints.maxWidth - fixedWidth).coerceAtLeast(0)
                } else Constraints.Infinity
                measurables[index].measure(Constraints(0, maxTextWidth, 0, constraints.maxHeight))
            } else null
            val contentWidth = fixedWidth + (text?.width ?: 0)
            val contentHeight = maxOf(leading?.height ?: 0, text?.height ?: 0, trailing?.height ?: 0)
            val width = contentWidth.coerceIn(constraints.minWidth, constraints.maxWidth)
            val height = contentHeight.coerceIn(constraints.minHeight, constraints.maxHeight)
            layout(width, height) {
                // 原厂横向 LinearLayout 使用 CENTER，固定宽度时整体居中。
                var x = (width - contentWidth) / 2
                fun placeVertically(placeable: androidx.compose.ui.layout.Placeable) {
                    placeable.placeRelative(x, (height - placeable.height) / 2)
                    x += placeable.width
                }
                leading?.let(::placeVertically)
                if (leading != null) x += gap
                text?.let(::placeVertically)
                trailing?.let(::placeVertically)
            }
        }
    }
}

/** [Tag] 的默认尺寸、形状与配色。 */
object CouiTagDefaults {
    /** 原厂 `coui_default_tag_textsize`：10dp 按像素设定，不随字体缩放。 */
    val TextSize: Dp = 10.dp
    /** 原厂 `couiTagStrokeWidth` 默认值。 */
    val StrokeWidth: Dp = 0.dp
    /** 本库默认圆角；原厂 `couiTagCornerRadius` 属性默认 0dp，实际取值由宿主样式决定。 */
    val Shape: Shape = RoundedCornerShape(4.dp)

    /**
     * 默认强调色填充、白色文字、透明描边。
     * 原厂 `COUITagBackgroundView` 通过 `COUIThemeUtils.a` 读取 `?attr/couiColorBackgroundWithTag`
     * （宿主主题未声明时回退 0 透明），`COUITagView` 文字色默认 `coui_color_white`，
     * 字号为 `coui_default_tag_textsize` = 10dip 换算成像素后按 COMPLEX_UNIT_PX 设定，
     * 覆盖 `couiTextTag` 样式的 10sp / 行距 1.0 / sans-serif-medium。
     * 这里采用本库强调色作为可见默认值，需要严格还原宿主时请显式传入 [colors]。
     */
    @Composable
    fun colors(
        dark: Boolean = CouiTheme.isDark,
        containerColor: Color = CouiTheme.colorSchemeFor(dark).accent,
        contentColor: Color = Color.White,
        strokeColor: Color = Color.Transparent,
    ): CouiTagColors = CouiTagColors(containerColor, contentColor, strokeColor)

    /** 原厂标签的默认文字样式；字号固定为 10dp 像素值，行距 1.0。 */
    @Composable
    fun textStyle(textSize: Dp = TextSize, color: Color = Color.White): TextStyle {
        require(textSize > 0.dp) { "标签字号必须大于 0dp" }
        val density = LocalDensity.current
        return remember(density, textSize, color) {
            // couiTextTag 的字族与行距；布局关闭字体额外留白，字号按固定像素覆盖。
            couiTextStyle(Typeface.create("sans-serif-medium", Typeface.NORMAL), 500,
                with(density) { textSize.toPx() }, 1f, includeFontPadding = false, density = density)
                .copy(color = color, textAlign = TextAlign.Center)
        }
    }
}
