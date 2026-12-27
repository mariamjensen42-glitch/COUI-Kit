package com.itos.coui.textfield

import android.graphics.Typeface
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.itos.coui.R
import com.itos.coui.shape.CouiShape
import com.itos.coui.text.CouiTextAction
import com.itos.coui.text.couiTextStyle
import com.itos.coui.theme.CouiTheme

/** 六位短信验证码。宿主持有输入和剩余秒数，倒计时归零后恢复请求操作。 */
@Composable
fun CodeInput(
    modifier: Modifier = Modifier,
    state: TextFieldState,
    placeholder: String,
    requestText: String,
    onRequest: () -> Unit,
    remainingSeconds: Int = 0,
    requestEnabled: Boolean = true,
    autoFocus: Boolean = false,
    onKeyboardAction: KeyboardActionHandler? = null,
) {
    require(remainingSeconds >= 0) { "剩余秒数不能为负数" }
    require(requestText.isNotBlank() && placeholder.isNotBlank()) { "请求文字和输入提示不能为空" }
    val colors = CouiTheme.colorScheme
    val density = LocalDensity.current
    // 帐号短信页的平滑圆角分支使用 16.1 版 XL 参数，区别于天气卡片。
    val shape = CouiShape(with(density) { 24.dp.roundToPx().toDp() }, 2.5f)
    TextField(
        modifier = modifier.fillMaxWidth().clip(shape).background(colors.card),
        state = state,
        autoFocus = autoFocus,
        placeholder = placeholder,
        textStyle = CouiTextFieldDefaults.inputTextStyle(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
        onKeyboardAction = onKeyboardAction,
        inputTransformation = CodeDigits,
        contentPadding = PaddingValues(start = 16.dp, top = 15.dp, end = 4.dp, bottom = 15.dp),
        trailing = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // TextField 已提供 12dp 间距。分隔线和操作共占两个可见位置，原厂隐藏清除键。
                Box(Modifier.padding(horizontal = 4.dp).size(1.dp, 16.dp).background(colors.outlineVariant))
                val actionStyle = remember(density) {
                    val size = with(density) { 14.sp.roundToPx().toFloat() }
                    couiTextStyle(Typeface.create("sans-serif-medium", Typeface.NORMAL), 500, size,
                        if (Build.VERSION.SDK_INT >= 35) 1.2245f else 1.1f, true, density)
                }
                if (remainingSeconds > 0) {
                    BasicText("${remainingSeconds}s", Modifier.padding(horizontal = 12.dp).clearAndSetSemantics {},
                        style = actionStyle.copy(color = colors.onSurfaceVariant))
                    val view = LocalView.current
                    val message = pluralStringResource(R.plurals.coui_code_seconds, remainingSeconds, remainingSeconds)
                    LaunchedEffect(remainingSeconds) {
                        @Suppress("DEPRECATION")
                        if (remainingSeconds % 10 == 0) view.announceForAccessibility(message)
                    }
                } else {
                    val tint = if (requestEnabled) colors.accentOnSurface else colors.onSurfaceVariant
                    CouiTextAction(Modifier, requestText, actionStyle.copy(color = tint), requestEnabled, onRequest)
                }
            }
        },
    )
}

// COUIInputView 的观察器在替换结束后截取整个结果的前六位。
private val CodeDigits = InputTransformation {
    for (index in length - 1 downTo 0) {
        if (asCharSequence()[index] !in '0'..'9') replace(index, index + 1, "")
    }
    if (length > 6) replace(6, length, "")
}
