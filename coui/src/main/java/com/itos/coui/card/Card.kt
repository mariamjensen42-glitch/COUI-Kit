package com.itos.coui.card

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.itos.coui.shape.CouiShape
import com.itos.coui.theme.CouiTheme

/** 平滑圆角卡片。子项按 Box 叠放，内容留白、点击行为和语义由调用方提供。 */
@Composable
fun Card(
    modifier: Modifier = Modifier,
    color: Color = CouiTheme.colorScheme.card,
    cornerRadius: Dp = 28.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    require(cornerRadius.value.isFinite() && cornerRadius.value >= 0f) { "卡片圆角半径必须为有限非负值" }
    // 天气 17.9.4 城市管理页的 XL 在 OS 17 映射为 28dp，Outline 接收整数像素和权重 3。
    val radius = with(LocalDensity.current) { cornerRadius.roundToPx().toDp() }
    Box(modifier.clip(CouiShape(radius, 3f)).background(color), content = content)
}
