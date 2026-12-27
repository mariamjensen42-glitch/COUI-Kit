package com.itos.coui.card

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.Shader
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.itos.coui.theme.CouiTheme
import kotlin.math.ceil
import kotlin.math.roundToInt

/** 带兼容投影的圆角卡片。投影不参与测量，父容器需留出绘制空间。 */
@Composable
fun ShadowCard(
    modifier: Modifier = Modifier,
    color: Color = if (CouiTheme.isDark) Color(0xFF282929) else Color(0xFFEDF0F5),
    cornerRadius: Dp = 20.dp,
    shadowSize: Dp = 20.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    require(cornerRadius.value.isFinite() && cornerRadius.value >= 0f) { "卡片圆角半径必须为有限非负值" }
    require(shadowSize.value.isFinite() && shadowSize.value >= 0f) { "投影尺寸必须为有限非负值" }
    val radius = with(LocalDensity.current) { cornerRadius.roundToPx().toFloat() }
    val shadowColor = if (CouiTheme.isDark) Color(0x80000000) else Color(0xFFC0C0C0)
    val projection = remember(radius, shadowSize, shadowColor) {
        Modifier.drawWithCache {
            val spread = ceil(shadowSize.roundToPx() * 0.75f).toInt()
            if (spread == 0 || size.minDimension <= 0f) {
                onDrawBehind {}
            } else {
                val bitmap = cardShadowBitmap(size.width.roundToInt(), size.height.roundToInt(),
                    radius.coerceAtMost(size.minDimension / 2f), spread, shadowColor.toArgb())
                onDrawBehind {
                    drawContext.canvas.nativeCanvas.drawBitmap(bitmap, -spread.toFloat(), OffsetPx - spread, null)
                }
            }
        }
    }
    Box(
        modifier = modifier.then(projection).clip(RoundedCornerShape(radius)).background(color),
        content = content,
    )
}

// 手机管家 17.3.13 的 COUIShapeDrawable.draw 在每次绘制前写回偏移，缺省值为原始像素。
private const val OffsetPx = 7f

/** COUIShadowCardView 的四边可见分支。兼容投影使用软件渐变，与普通 Mesh 投影的光源模型不同。 */
private fun cardShadowBitmap(width: Int, height: Int, radius: Float, spread: Int, tint: Int): Bitmap {
    val bitmap = Bitmap.createBitmap(width + 2 * spread, height + 2 * spread, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val w = width.toFloat()
    val h = height.toFloat()
    val blur = spread.toFloat()
    val rgb = tint and 0xFFFFFF
    val start = rgb or (68 shl 24)
    val middle = rgb or (20 shl 24)
    val outer = radius + blur
    val stop = 1f - blur / outer
    val corner = Paint(Paint.DITHER_FLAG).apply {
        shader = RadialGradient(0f, 0f, outer, intArrayOf(0, start, middle, rgb),
            floatArrayOf(0f, stop, stop + (1f - stop) / 2f, 1f), Shader.TileMode.CLAMP)
    }
    val edge = Paint(Paint.DITHER_FLAG).apply {
        shader = LinearGradient(0f, -outer, 0f, -radius, intArrayOf(rgb, middle, start),
            floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP)
    }
    val outline = Path().apply { addRoundRect(0f, 0f, w, h, radius, radius, Path.Direction.CW) }
    canvas.translate(blur, blur)
    canvas.drawPath(outline, Paint().apply { color = start })
    val cutout = Path().apply { addCircle(0f, 0f, radius, Path.Direction.CW) }
    // 从右上角开始，顺时针绘制每个角及其后的直边。
    repeat(4) { index ->
        val saved = canvas.save()
        canvas.translate(if (index < 2) w - radius else radius, if (index == 0 || index == 3) radius else h - radius)
        canvas.rotate((index + 1) * 90f)
        val arc = canvas.save()
        canvas.clipOutPath(cutout)
        canvas.drawArc(-outer, -outer, outer, outer, 180f, 90f, true, corner)
        canvas.restoreToCount(arc)
        val length = (if (index % 2 == 0) h else w) - 2f * radius
        if (length > 0f) canvas.drawRect(0f, -outer, length, -radius, edge)
        canvas.restoreToCount(saved)
    }
    // 清除卡片本体占据的区域，避免半透明内容透出内部投影。
    canvas.translate(0f, -OffsetPx)
    canvas.drawPath(outline, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_OUT)
    })
    return bitmap
}
