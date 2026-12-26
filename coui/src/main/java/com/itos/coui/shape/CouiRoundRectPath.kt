package com.itos.coui.shape

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path

/**
 * COUIRoundRectUtil 进入 COUIShapePath 的三段贝塞尔分支，供角标和圆角图片共用。
 * 半径由调用方按各自的像素取整规则传入，每个绘制节点独立持有路径。
 */
internal fun couiRoundRectPath(size: Size, radius: Float): Path {
    val w = size.width
    val h = size.height
    val ratio = radius / (size.minDimension / 2f)
    val unit = radius / 100f
    val reach = unit * 128.19f * (1f - ((ratio - .5f) / .4f).coerceIn(0f, 1f) * .13877845f)
    val control = unit * 83.62f * (1f + ((ratio - .6f) / .3f).coerceIn(0f, 1f) * .042454004f)
    val x = minOf(w / 2f, reach)
    val y = minOf(h / 2f, reach)
    val a = unit * 67.45f
    val b = unit * 4.64f
    val c = unit * 51.16f
    val d = unit * 13.36f
    val e = unit * 34.86f
    val f = unit * 22.07f
    return Path().apply {
        moveTo(w / 2f, 0f)
        lineTo(w - x, 0f)
        cubicTo(w - control, 0f, w - a, b, w - c, d)
        cubicTo(w - e, f, w - f, e, w - d, c)
        cubicTo(w - b, a, w, control, w, y)
        lineTo(w, h - y)
        cubicTo(w, h - control, w - b, h - a, w - d, h - c)
        cubicTo(w - f, h - e, w - e, h - f, w - c, h - d)
        cubicTo(w - a, h - b, w - control, h, w - x, h)
        lineTo(x, h)
        cubicTo(control, h, a, h - b, c, h - d)
        cubicTo(e, h - f, f, h - e, d, h - c)
        cubicTo(b, h - a, 0f, h - control, 0f, h - y)
        lineTo(0f, y)
        cubicTo(0f, control, b, a, d, c)
        cubicTo(f, e, e, f, c, d)
        cubicTo(a, b, control, 0f, x, 0f)
        close()
    }
}
