package com.itos.coui.button

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.itos.coui.icon.Icon
import com.itos.coui.motion.couiPressMotion
import com.itos.coui.motion.couiTouchMotion
import com.itos.coui.motion.rememberCouiPressMotion
import com.itos.coui.motion.rememberCouiTouchMotion
import com.itos.coui.theme.CouiTheme

/** 天气首页的圆形图标操作。使用纯色底层，图标着色跟随宿主内容色。 */
@Composable
fun IconButton(
    modifier: Modifier = Modifier,
    imageVector: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    tint: Color = CouiTheme.contentColor,
    containerColor: Color = Color(0x33FFFFFF),
) {
    // COUIButton 在禁用时立即清除形变，重新启用时不延续旧手势。
    val motion = key(enabled) { rememberCouiTouchMotion(enabled) }
    val press = key(enabled) { rememberCouiPressMotion() }
    val pressed = remember(press) { mutableStateOf(false) }
    val updatePressed = remember(pressed) { { value: Boolean -> pressed.value = value } }
    val source = remember { MutableInteractionSource() }
    Box(
        modifier = modifier.size(44.dp)
            .couiTouchMotion(motion, enabled, cancelOnConsumedMove = true)
            .couiPressMotion(press, enabled, cancelOnConsumedMove = true, onPressedChange = updatePressed)
            .clickable(source, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
            .graphicsLayer {
                scaleX = motion.scaleX.value + press.scale.value - 1f
                scaleY = motion.scaleY.value + press.scale.value - 1f
                translationX = motion.translationX.value
                translationY = motion.translationY.value
            }
            .background(containerColor, CircleShape)
            .drawBehind {
                if (pressed.value) drawCircle(Color(0x1A000000))
            },
        contentAlignment = IconAlignment,
    ) {
        Icon(Modifier.size(24.dp), imageVector, contentDescription, tint)
    }
}

// COUIIconButton 无文字时横向分别取整两个中心，纵向先相减再取半。
private object IconAlignment : Alignment {
    override fun align(size: IntSize, space: IntSize, layoutDirection: LayoutDirection) =
        IntOffset(space.width / 2 - size.width / 2, (space.height - size.height) shr 1)
}
