package com.itos.coui.button

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ValueAnimator
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.text.TextPaint
import android.view.View
import android.view.animation.LinearInterpolator
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiTheme

/** 加载时禁止重复提交。省略 loadingText 或空间不足时仅绘制三个圆点。 */
@Composable
fun LoadingButton(
    modifier: Modifier = Modifier,
    text: String,
    loading: Boolean,
    onClick: () -> Unit,
    loadingText: String = "",
    enabled: Boolean = true,
    colors: CouiButtonColors = CouiLoadingButtonDefaults.colors(),
) {
    require(text.isNotBlank()) { "按钮文案不能为空" }
    Button(modifier.width(296.dp), onClick = onClick, enabled = enabled && !loading,
        style = CouiButtonStyle.Primary, colors = colors,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)) {
        if (loading) {
            LoadingLabel(text, loadingText, colors.disabledContent)
        } else {
            Text(text = text, kind = CouiTextKind.Button, maxLines = 1,
                color = if (enabled) colors.content else colors.disabledContent)
        }
    }
}

object CouiLoadingButtonDefaults {
    @Composable
    fun colors(): CouiButtonColors {
        val dark = CouiTheme.isDark
        return CouiButtonDefaults.primaryColors().copy(
            disabledSurface = if (dark) Color(0x26FFFFFF) else Color(0x14000000),
            disabledContent = if (dark) Color(0x28FFFFFF) else Color(0x8AFFFFFF),
        )
    }
}

@Composable
private fun LoadingLabel(label: String, loadingText: String, tint: Color) {
    val style = CouiButtonDefaults.textStyle()
    val face = LocalFontFamilyResolver.current.resolve(style.fontFamily, style.fontWeight ?: FontWeight.Medium,
        fontSynthesis = FontSynthesis.None).value as? Typeface ?: Typeface.create("sans-serif-medium", Typeface.NORMAL)
    val pixels = with(LocalDensity.current) { style.fontSize.toPx() }
    val paint = remember(face, pixels, tint) {
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = face
            textSize = pixels
            color = tint.toArgb()
        }
    }
    val bounds = remember { Rect() }
    val alphas = rememberLoadingAlphas()
    // 原厂加载时清空 Button 文案，保留单行行高，随后在 onDraw 中绘制加载内容。
    BasicText("", style = style, modifier = Modifier.fillMaxWidth()
        .clearAndSetSemantics {
            contentDescription = label
            if (loadingText.isNotEmpty()) stateDescription = loadingText
            progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
        }
        .drawBehind {
            val canvas = drawContext.canvas.nativeCanvas
            val rtl = layoutDirection == LayoutDirection.Rtl
            val original = paint.alpha
            val dots = "..."
            val textWidth = paint.measureText(loadingText)
            val dotsWidth = paint.measureText(dots)
            if (loadingText.isEmpty() || textWidth + dotsWidth > size.width) {
                val radius = 1.dp.toPx().toInt().toFloat()
                val gap = 2.dp.toPx().toInt().toFloat()
                val pitch = 2f * radius + gap
                repeat(3) { index ->
                    paint.alpha = alphas[if (rtl) 2 - index else index].intValue
                    canvas.drawCircle(center.x + (index - 1) * pitch, center.y, radius, paint)
                }
            } else {
                val start = (size.width - textWidth - dotsWidth) / 2f
                val metrics = paint.fontMetrics
                val baseline = (size.height + metrics.bottom - metrics.top) / 2f - metrics.bottom
                canvas.drawText(loadingText, if (rtl) start + dotsWidth else start, baseline, paint)
                val x = if (rtl) start else start + textWidth
                var left = x
                repeat(3) { index ->
                    val right = if (index == 2) x + dotsWidth else {
                        paint.getTextBounds(dots, 0, index + 1, bounds)
                        x + bounds.right
                    }
                    paint.alpha = alphas[if (rtl) 2 - index else index].intValue
                    val save = canvas.save()
                    canvas.clipRect(left, 0f, right, size.height)
                    canvas.drawText(dots, x, baseline, paint)
                    canvas.restoreToCount(save)
                    left = right
                }
            }
            paint.alpha = original
        })
}

@Composable
private fun rememberLoadingAlphas(): List<MutableIntState> {
    val view = LocalView.current
    val values = remember(view) { List(3) { mutableIntStateOf(51) } }
    DisposableEffect(view) {
        val animations = mutableListOf<Animator>()
        values.forEachIndexed { index, alpha ->
            fun segment(from: Float, to: Float, delay: Long, millis: Long) {
                animations += ValueAnimator.ofFloat(from, to).apply {
                    duration = millis
                    startDelay = index * 333L + delay
                    addUpdateListener { alpha.intValue = (it.animatedValue as Float).toInt() }
                }
            }
            segment(51f, 127.5f, 0L, 133L)
            segment(127.5f, 255f, 133L, 67L)
            segment(255f, 127.5f, 467L, 67L)
            segment(127.5f, 51f, 533L, 133L)
        }
        val set = AnimatorSet().apply {
            playTogether(animations)
            interpolator = LinearInterpolator()
        }
        val listener = object : AnimatorListenerAdapter(), View.OnAttachStateChangeListener, Runnable {
            override fun run() {
                if (view.isAttachedToWindow && !set.isStarted) set.start()
            }

            override fun onAnimationEnd(animation: Animator) {
                if (view.isAttachedToWindow && ValueAnimator.areAnimatorsEnabled()) view.post(this)
            }

            override fun onViewAttachedToWindow(v: View) = run()

            override fun onViewDetachedFromWindow(v: View) {
                set.cancel()
                v.removeCallbacks(this)
                values.forEach { it.intValue = 51 }
            }
        }
        set.addListener(listener)
        view.addOnAttachStateChangeListener(listener)
        listener.run()
        onDispose {
            view.removeOnAttachStateChangeListener(listener)
            set.removeListener(listener)
            set.cancel()
            view.removeCallbacks(listener)
        }
    }
    return values
}
