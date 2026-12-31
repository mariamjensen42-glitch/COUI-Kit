# 底部轻提示

`Snackbar` 在页面底部短暂显示一条消息，可附带一个操作。支持 API 31 及以上。将它放在页面的固定层，外层负责系统栏和输入法避让。组件在所在区域内水平居中，底部留出 64 dp。

~~~kotlin
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.itos.coui.snackbar.Snackbar

@Composable
fun BoxScope.RemovalNotice(
    visible: Boolean,
    message: String,
    undoLabel: String,
    undo: () -> Unit,
    close: () -> Unit,
) {
    Snackbar(
        modifier = Modifier.align(Alignment.BottomCenter),
        visible = visible,
        message = message,
        actionText = undoLabel,
        onAction = undo,
        onDismissRequest = close,
    )
}
~~~

宿主收到关闭请求时把 `visible` 改为 `false`，保留组合直到退场完成。移除节点会直接结束动画和计时。每个位置放一个实例，由宿主决定消息的显示顺序。

- `durationMillis` 默认为 5000，传 0 可一直显示，负数会抛出异常。按住提示正文会暂停计时，抬手或取消时重新计算完整时长。修改时长也会重新计时。
- `actionText` 与 `onAction` 一起传入或一起省略。点击操作时先调用 `onAction`，再请求关闭。正文换行或横向空间不足时，操作会移到正文下方。
- 提示使用主题的容器色、正文色和强调色。轮廓采用公开圆角分支，API 34 起使用[普通阴影](../effects/shadow.md)，早期版本使用平台投影。

[组件源码](../../coui/src/main/java/com/itos/coui/snackbar/Snackbar.kt) · [Demo 示例](../../demo/src/main/java/com/itos/coui/demo/DemoSnackbar.kt)
