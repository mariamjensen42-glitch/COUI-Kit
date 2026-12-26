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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.itos.coui.shape.couiRoundRectPath

/**
 * 将 [bitmap] 等比放大或缩小，居中裁切到圆形或圆角矩形。
 * [cornerRadius] 为 null 时默认绘制 24 dp 圆形，传入有限非负半径时默认绘制 36 dp 圆角矩形。
 * [modifier] 可覆盖尺寸。装饰图的 [contentDescription] 传 null。
 * 位图由宿主持有，显示期间不可回收。
 */
@Composable
fun RoundImage(
    modifier: Modifier = Modifier,
    bitmap: ImageBitmap,
    contentDescription: String?,
    cornerRadius: Dp? = null,
) {
    require(cornerRadius == null || (cornerRadius.value.isFinite() && cornerRadius.value >= 0f)) {
        "图片圆角半径必须为有限非负值"
    }
    val description = if (contentDescription == null) Modifier else Modifier.semantics {
        this.contentDescription = contentDescription
        role = Role.Image
    }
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
        val path = cornerRadius?.let {
            couiRoundRectPath(size, it.roundToPx().toFloat().coerceAtMost(size.minDimension / 2f)).asAndroidPath()
        }
        onDrawBehind {
            val canvas = drawContext.canvas.nativeCanvas
            if (path == null) canvas.drawCircle(center.x, center.y, size.minDimension / 2f, paint)
            else canvas.drawPath(path, paint)
        }
    })
}
