package com.itos.coui.text

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.itos.coui.effect.couiTextActionFeedback

@Composable
internal fun CouiTextAction(modifier: Modifier, label: String, style: TextStyle, enabled: Boolean, click: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    val density = LocalDensity.current
    val horizontal = with(density) { 12.dp.toPx().toInt().toDp() }
    val vertical = with(density) { 4.dp.toPx().toInt().toDp() }
    BasicText(label, modifier.couiTextActionFeedback(source)
        .clickable(source, indication = null, enabled = enabled, role = Role.Button, onClick = click)
        .padding(horizontal = horizontal, vertical = vertical),
        style = style, maxLines = 2, overflow = TextOverflow.Ellipsis)
}
