# 加载按钮

`LoadingButton` 适合等待提交或处理完成的操作，支持 API 31 及以上。它复用[按钮](button.md)的交互与文字样式。宿主在点击后设置加载状态，操作完成、失败或取消时恢复。

~~~kotlin
import androidx.compose.runtime.Composable
import com.itos.coui.button.LoadingButton

@Composable
fun SubmitAction(
    label: String,
    progressLabel: String,
    submitting: Boolean,
    submit: () -> Unit,
) {
    LoadingButton(
        text = label,
        loading = submitting,
        loadingText = progressLabel,
        onClick = submit,
    )
}
~~~

- `text` 不能为空白。加载时按钮禁用，`loadingText` 后自动绘制三个动态句点。文字放不下或传入空字符串时，改为居中的三个圆点。RTL 下动画顺序反转。
- 默认宽度为 296 dp，受父容器约束，可用 `Modifier.width` 覆盖。按钮使用主题主色，加载时取 `colors` 的禁用配色。
- 浅色页面上的默认禁用文字对比度较低。需要突出加载文案时，可用 `CouiLoadingButtonDefaults.colors().copy(disabledContent = …)` 指定文字颜色。
- 退出加载后恢复当前 `text` 和 `enabled`。组件不启动业务任务，也不设超时。保留加载状态重新进入页面时，动画从头开始。

[组件源码](../../coui/src/main/java/com/itos/coui/button/LoadingButton.kt) · [Demo 示例](../../demo/src/main/java/com/itos/coui/demo/DemoDisplaySamples.kt)
