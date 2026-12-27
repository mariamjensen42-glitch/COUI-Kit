package com.itos.coui.snackbar

import android.graphics.Typeface
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.itos.coui.effect.CouiShadowStyle
import com.itos.coui.effect.couiShadow
import com.itos.coui.layout.centerSixColumnWidth
import com.itos.coui.motion.CouiSpring
import com.itos.coui.text.CouiTextAction
import com.itos.coui.text.couiTextStyle
import com.itos.coui.theme.CouiTheme
import kotlinx.coroutines.delay

/** 底部轻提示。由宿主控制显隐，关闭时保留调用以播放退场动画。时长为零时不自动关闭。 */
@Composable
fun Snackbar(
    modifier: Modifier = Modifier,
    visible: Boolean,
    message: String,
    onDismissRequest: () -> Unit,
    actionText: String = "",
    onAction: (() -> Unit)? = null,
    durationMillis: Long = 5000L,
) {
    require(durationMillis >= 0L) { "提示时长不能为负数" }
    require(actionText.isNotEmpty() == (onAction != null)) { "操作文字与回调必须同时提供" }
    var mounted by remember { mutableStateOf(false) }
    if (!visible && !mounted) return
    val spring = remember { CouiSpring(0f) }
    DisposableEffect(visible) {
        // COUISnackBar.animateSpring 每次从 0 开始，退场的映射方向相反。
        mounted = true
        spring.snapTo(0f)
        spring.animateTo(10000f, response = if (visible) 0.3f else 0.25f, bounce = 0f,
            onEnd = { if (!visible) mounted = false })
        onDispose { spring.cancelComplete() }
    }
    val dismiss by rememberUpdatedState(onDismissRequest)
    var holding by remember(visible) { mutableStateOf(false) }
    var restart by remember { mutableIntStateOf(0) }
    LaunchedEffect(visible, durationMillis, holding, restart) {
        if (visible && !holding && durationMillis != 0L) {
            delay(durationMillis)
            dismiss()
        }
    }
    val timerInput = Modifier.pointerInput(visible) {
        if (!visible) return@pointerInput
        awaitEachGesture {
            // 操作文字先处理自己的点击，只有提示主体接收的触摸暂停倒计时。
            val down = awaitFirstDown(requireUnconsumed = false)
            if (down.isConsumed) return@awaitEachGesture
            down.consume()
            holding = true
            try {
                do {
                    val event = awaitPointerEvent()
                } while (event.changes.any { it.pressed && !it.isConsumed })
            } finally {
                holding = false
                restart++
            }
        }
    }
    BoxWithConstraints(modifier.fillMaxWidth().padding(bottom = 64.dp), contentAlignment = Alignment.BottomCenter) {
        val density = LocalDensity.current
        val gridWidth = with(density) { centerSixColumnWidth(LocalWindowInfo.current.containerDpSize) }
        val width = if (gridWidth > maxWidth) (maxWidth - 32.dp).coerceAtLeast(0.dp) else gridWidth
        if (width <= 0.dp) return@BoxWithConstraints
        val colors = CouiTheme.colorScheme
        val typeface = remember { Typeface.create("sans-serif-medium", Typeface.NORMAL) }
        val textSize = with(density) { 14.sp.roundToPx().toFloat() }
        val body = remember(density, textSize) {
            val spacing = if (Build.VERSION.SDK_INT >= 35) 1.2245f else 1.1f
            couiTextStyle(typeface, 500, textSize, spacing, true, density)
        }
        val action = remember(density, textSize) { couiTextStyle(typeface, 500, textSize, 1.15f, true, density) }
        val measurer = rememberTextMeasurer()
        val available = with(density) { width.roundToPx() }
        val edge = with(density) { 16.dp.roundToPx() }
        val text = measurer.measure(AnnotatedString(message), body,
            constraints = Constraints(maxWidth = (available - 2 * edge).coerceAtLeast(0)))
        val actionWidth = if (onAction == null) 0 else {
            measurer.measure(AnnotatedString(actionText), action, softWrap = false).size.width +
                with(density) { 2 * 12.dp.toPx().toInt() + 4.dp.roundToPx() }
        }
        val vertical = text.lineCount > 1 || text.size.width + 2 * edge + actionWidth > available
        val surface = Modifier.graphicsLayer {
            val fraction = spring.value / 10000f
            alpha = if (visible) fraction else 1f - fraction
            scaleX = 0.8f + 0.2f * alpha
            scaleY = scaleX
        }.then(timerInput).semantics { liveRegion = LiveRegionMode.Polite }
        val sized = if (onAction == null) surface.widthIn(max = width) else surface.width(width)
        val panel = sized.snackbarSurface(vertical, colors.container)
        val bodyStyle = body.copy(color = colors.onSurface)
        val actionStyle = action.copy(color = colors.accentOnSurface)
        if (vertical) {
            Column(panel.padding(top = 12.dp, bottom = if (onAction == null) 10.dp else 9.dp)) {
                BasicText(message, Modifier.padding(horizontal = 16.dp), style = bodyStyle)
                if (onAction != null) {
                    CouiTextAction(Modifier.align(Alignment.End).padding(top = 10.dp, end = 4.dp),
                        actionText, actionStyle, visible) {
                        onAction()
                        dismiss()
                    }
                }
            }
        } else {
            Row(panel.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                val textModifier = if (onAction == null) Modifier else Modifier.weight(1f)
                BasicText(message, textModifier.padding(horizontal = 16.dp), style = bodyStyle)
                if (onAction != null) {
                    CouiTextAction(Modifier.padding(end = 4.dp), actionText, actionStyle, visible) {
                        onAction()
                        dismiss()
                    }
                }
            }
        }
    }
}

@Composable
private fun Modifier.snackbarSurface(vertical: Boolean, color: Color): Modifier {
    // COUISnackBar 的公开 Outline 分支使用 XXL / L。投影位于裁剪外侧。
    val radius = if (vertical) 16.dp else 24.dp
    val shape = RoundedCornerShape(radius)
    val projection = if (Build.VERSION.SDK_INT >= 34) {
        val tint = if (CouiTheme.isDark) Color(0x78000000) else Color(0x28000000)
        couiShadow(CouiShadowStyle(350.dp, tint, (-160).dp, 10000.dp, 2000.dp), radius = radius)
    } else {
        shadow(26.dp, shape, clip = false, spotColor = Color(0xEE000000))
    }
    return projection.clip(shape).background(color)
}
