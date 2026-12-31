# 顶部提示

`TopTips` 在页面内展示起始图标、正文、一个操作和关闭按钮，支持 API 31 及以上。它参与正常布局，页面负责外边距和显示状态。

~~~kotlin
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.itos.coui.tips.TopTips

@Composable
fun ReminderTip(
    icon: ImageVector,
    message: String,
    actionLabel: String,
    openSettings: () -> Unit,
    hide: () -> Unit,
) {
    TopTips(
        icon = icon,
        message = message,
        actionText = actionLabel,
        onAction = openSettings,
        onDismiss = hide,
    )
}
~~~

请提供有限的可用宽度和非空白的操作文字。单行使用胶囊轮廓，两行仍横排。按横排剩余宽度测得超过两行时，操作移到正文下方，正文重新排版，最多显示三行。建议将重要信息放在开头。

点击操作只调用 `onAction`，点击关闭只调用 `onDismiss`。两者都不会自行移除组件。可用 `containerColor` 和 `contentColor` 覆盖卡片底色、正文及起始图标颜色。

[组件源码](../../coui/src/main/java/com/itos/coui/tips/TopTips.kt) · [Demo 示例](../../demo/src/main/java/com/itos/coui/demo/DemoDisplaySamples.kt)
