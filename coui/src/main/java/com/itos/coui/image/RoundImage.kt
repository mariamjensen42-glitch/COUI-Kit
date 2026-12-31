package com.itos.coui.image

import android.graphics.BitmapShader
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Shader
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.itos.coui.shape.couiRoundRectPath
import com.itos.coui.theme.CouiTheme

/**
 * 将 [bitmap] 等比放大或缩小，居中裁切到圆形或圆角矩形。
 * [cornerRadius] 为 null 时默认绘制 24 dp 圆形，传入有限非负半径时默认绘制 36 dp 圆角矩形。
 * [modifier] 可覆盖尺寸。装饰图的 [contentDescription] 传 null。
 * [hasBorder] 开启时沿轮廓绘制原厂外圈描边：宽 2 物理像素，圆形描边半径比裁切半径小 0.5 px，
 * 圆角矩形在两侧内缩 1 px 的矩形上描边且半径减 1 px。[borderColor] 传 null 时使用
 * `#1a000000`（夜间 `#33ffffff`）。
 * 位图由宿主持有，显示期间不可回收。
 */
@Composable
fun RoundImage(
    modifier: Modifier = Modifier,
    bitmap: ImageBitmap,
    contentDescription: String?,
    cornerRadius: Dp? = null,
    hasBorder: Boolean = false,
    borderColor: Color? = null,
) {
    require(cornerRadius == null || (cornerRadius.value.isFinite() && cornerRadius.value >= 0f)) {
        "图片圆角半径必须为有限非负值"
    }
    val description = if (contentDescription == null) Modifier else Modifier.semantics {
        this.contentDescription = contentDescription
        role = Role.Image
    }
    val resolvedBorderColor = borderColor ?: if (CouiTheme.isDark) Color(0x33FFFFFF) else Color(0x1A000000)
    val defaultSize = if (cornerRadius == null) 24.dp else 36.dp
    Spacer(modifier.size(defaultSize).then(description).drawWithCache {
        if (size.minDimension <= 0f) return@drawWithCache onDrawBehind {}
        val source = bitmap.asAndroidBitmap()
        val scale = if (cornerRadius == null) {
            size.minDimension / minOf(source.width, source.height)
        } else {
            maxOf(size.width / source.width, size.height / source.height)
        }
        val matrix = Matrix().apply {
            setScale(scale, scale)
            postTranslate((size.width - source.width * scale) / 2f, (size.height - source.height * scale) / 2f)
        }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = BitmapShader(source, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP).apply {
                setLocalMatrix(matrix)
            }
        }
        val radius = cornerRadius?.roundToPx()?.toFloat()?.coerceAtMost(size.minDimension / 2f)
        val path = radius?.let { couiRoundRectPath(size, it).asAndroidPath() }
        val borderStroke = 2f
        val borderPaint = if (hasBorder) Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = borderStroke
            color = resolvedBorderColor.toArgb()
        } else null
        val inset = borderStroke / 2f
        val borderPath = if (hasBorder && radius != null && size.width > borderStroke && size.height > borderStroke) {
            couiRoundRectPath(Size(size.width - borderStroke, size.height - borderStroke), (radius - inset).coerceAtLeast(0f)).asAndroidPath()
        } else null
        onDrawBehind {
            val canvas = drawContext.canvas.nativeCanvas
            if (path == null) {
                val radiusPx = size.minDimension / 2f
                canvas.drawCircle(center.x, center.y, radiusPx, paint)
                if (borderPaint != null && radiusPx > 0.5f) {
                    canvas.drawCircle(center.x, center.y, radiusPx - 0.5f, borderPaint)
                }
            } else {
                canvas.drawPath(path, paint)
                if (borderPaint != null && borderPath != null) {
                    val save = canvas.save()
                    canvas.translate(inset, inset)
                    canvas.drawPath(borderPath, borderPaint)
                    canvas.restoreToCount(save)
                }
            }
        }
    })
}
