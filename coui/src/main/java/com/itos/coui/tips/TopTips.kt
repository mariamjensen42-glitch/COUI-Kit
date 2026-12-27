package com.itos.coui.tips

import android.graphics.Paint
import android.graphics.Typeface
import android.os.Build
import android.text.Layout as AndroidLayout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.itos.coui.R
import com.itos.coui.button.ButtonContent
import com.itos.coui.button.CouiButtonColors
import com.itos.coui.button.CouiButtonDefaults
import com.itos.coui.button.CouiButtonStyle
import com.itos.coui.icon.Icon
import com.itos.coui.shape.CouiCapsuleShape
import com.itos.coui.shape.CouiShape
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.couiTextStyle
import com.itos.coui.text.rememberCouiSystemTextStyle
import com.itos.coui.theme.CouiTheme

/** 天气权限引导使用的无标题提示。操作和关闭均只发出事件，是否移除提示由宿主决定。 */
@Composable
fun TopTips(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    message: String,
    actionText: String,
    onAction: () -> Unit,
    onDismiss: () -> Unit,
    containerColor: Color = CouiTheme.colorScheme.card,
    contentColor: Color = CouiTheme.colorScheme.onSurfaceVariant,
) {
    require(actionText.isNotBlank()) { "提示操作文字不能为空" }
    val density = LocalDensity.current
    val paint = remember(density) {
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = with(density) { 13.sp.roundToPx().toFloat() }
            typeface = Typeface.DEFAULT
        }
    }
    val body = remember(density, contentColor) {
        val spacing = if (Build.VERSION.SDK_INT >= 35) 1.1739f else 1.1f
        couiTextStyle(Typeface.DEFAULT, 400, paint.textSize, spacing, true, density).copy(color = contentColor)
    }
    val colors = CouiButtonDefaults.primaryColors().copy(content = Color(0xE6FFFFFF))
    val closeColor = if (CouiTheme.isDark) Color(0x4DFFFFFF) else Color(0x42000000)
    val actionStyle = rememberCouiSystemTextStyle(CouiTextKind.Button, 14f).copy(color = colors.content)
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(modifier.fillMaxWidth()) {
        require(constraints.hasBoundedWidth) { "顶部提示需要有限的可用宽度" }
        val width = constraints.maxWidth
        val iconSize = with(density) { 24.dp.roundToPx() }
        val edge = with(density) { 16.dp.roundToPx() }
        val gap = with(density) { 8.dp.roundToPx() }
        val inset = with(density) { 12.dp.roundToPx() }
        val start = edge + iconSize + gap
        val wanted = measurer.measure(AnnotatedString(actionText), actionStyle, softWrap = false).size.width
        val buttonWidth = maxOf(wanted + 2 * inset, with(density) { 52.dp.roundToPx() })
        val inlineWidth = width - start - gap - buttonWidth - inset - iconSize - inset
        // 原厂先按横排剩余宽度测完整文字。两行仍横排，三行起才把操作移到下一行。
        val lines = remember(message, paint, inlineWidth) {
            if (inlineWidth <= 0) Int.MAX_VALUE else {
                StaticLayout.Builder.obtain(message, 0, message.length, paint, inlineWidth)
                    .setAlignment(AndroidLayout.Alignment.ALIGN_NORMAL).setIncludePad(false).build().lineCount
            }
        }
        val stacked = lines > 2
        val textWidth = (if (stacked) width - start - gap - iconSize - edge else inlineWidth).coerceAtLeast(0)
        val measure = measurer.measure(AnnotatedString(message), body, overflow = TextOverflow.Ellipsis,
            maxLines = 3, constraints = Constraints.fixedWidth(textWidth))
        val shape = if (lines == 1) CouiCapsuleShape else CouiShape(with(density) { 28.dp.roundToPx().toDp() }, 3f)
        Layout(
            modifier = Modifier.clip(shape).background(containerColor),
            content = {
                Icon(Modifier.size(24.dp), icon, contentDescription = null, tint = contentColor)
                BasicText(message, style = body, maxLines = 3, overflow = TextOverflow.Ellipsis)
                TopTipsAction(actionText, actionStyle, colors, onAction)
                Icon(Modifier.size(24.dp)
                    .drawBehind { drawCircle(closeColor, size.minDimension * 10f / 24f) }
                    .clickable(remember { MutableInteractionSource() }, indication = null, role = Role.Button,
                        onClick = onDismiss),
                    painter = painterResource(R.drawable.coui_top_tips_close),
                    contentDescription = stringResource(R.string.coui_top_tips_close), tint = Color.Unspecified)
            },
        ) { children, bounds ->
            val iconBounds = Constraints.fixed(iconSize, iconSize)
            val leading = children[0].measure(iconBounds)
            val text = children[1].measure(Constraints.fixedWidth(textWidth))
            val actionWidth = minOf(buttonWidth, (width - start - edge).coerceAtLeast(0))
            val action = children[2].measure(Constraints.fixedWidth(actionWidth))
            val close = children[3].measure(iconBounds)
            val bodyHeight = maxOf(20.dp.roundToPx(), text.height)
            val height = inset + bodyHeight + (if (stacked) gap + action.height else 0) + inset
            val iconTop = when {
                !stacked -> (bodyHeight - iconSize) / 2
                measure.lineCount < 2 -> 0
                else -> ((measure.getLineTop(0) + measure.getLineBottom(1) - iconSize) / 2f).toInt().coerceAtLeast(0)
            }
            layout(width, bounds.constrainHeight(height)) {
                leading.placeRelative(edge, inset + iconTop)
                text.placeRelative(start, inset + (bodyHeight - text.height) / 2)
                if (stacked) action.placeRelative(start, inset + bodyHeight + gap)
                else action.placeRelative(width - inset - iconSize - inset - action.width,
                    inset + (bodyHeight - action.height) / 2)
                close.placeRelative(width - (if (stacked) edge else inset) - iconSize, inset + iconTop)
            }
        }
    }
}

@Composable
private fun TopTipsAction(
    label: String,
    style: TextStyle,
    colors: CouiButtonColors,
    onAction: () -> Unit,
) {
    // 小号按钮显式关闭材质，保留按压反馈并允许父级滚动接管。
    ButtonContent(
        modifier = Modifier.sizeIn(minWidth = 52.dp, minHeight = 28.dp),
        onClick = onAction,
        enabled = true,
        dark = CouiTheme.isDark,
        style = CouiButtonStyle.Primary,
        material = false,
        colors = colors,
        consumeDrag = false,
        materialEffects = false,
    ) {
        BasicText(label, style = style, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
