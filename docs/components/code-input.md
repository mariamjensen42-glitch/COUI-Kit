# 验证码输入

`CodeInput` 适用于 API 31 及以上的短信验证页。它在单行卡片里显示数字输入区、分隔线和获取操作。输入区复用[输入框](text-field.md)，请求短信与校验由宿主处理。

~~~kotlin
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import com.itos.coui.textfield.CodeInput

@Composable
fun SmsCode(
    state: TextFieldState,
    sending: Boolean,
    seconds: Int,
    request: () -> Unit,
) {
    CodeInput(
        state = state,
        placeholder = "请输入验证码",
        requestText = "获取验证码",
        requestEnabled = !sending,
        remainingSeconds = seconds,
        onRequest = request,
    )
}
~~~

- 宿主通过 `state.text` 读取输入。用户编辑和粘贴后只保留前六个 ASCII 数字，包括开头的零。宿主直接写入 `state` 时应自行校验，组件不会截断程序赋值或自动提交。
- `remainingSeconds` 取非负整数。正数时隐藏请求按钮，每逢十秒倍数发送无障碍播报。归零后按 `requestEnabled` 恢复操作。宿主负责计时，建议根据截止时间计算剩余秒数。
- `placeholder` 和 `requestText` 均须非空白。可用 `autoFocus` 设置初始焦点，用 `onKeyboardAction` 接收键盘完成操作。
- 对应帐号 EXP_10.01.002 的短信登录页，采用平滑圆角开启且厂商系统版本号大于 37 的分支。输入区不显示计数和清除图标。颜色取自 COUI-Kit 主题。

[组件源码](../../coui/src/main/java/com/itos/coui/textfield/CodeInput.kt) · [Demo 示例](../../demo/src/main/java/com/itos/coui/demo/DemoCodeInput.kt)
