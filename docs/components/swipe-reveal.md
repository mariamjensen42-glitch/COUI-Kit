# 侧滑操作行

`SwipeReveal` 用于列表行尾操作。朝起始侧水平拖动可露出操作区，反向拖动可收起，RTL 下方向镜像。支持 Android 12 / API 31 及以上。

```kotlin
import androidx.compose.ui.unit.dp
import com.itos.coui.button.Button
import com.itos.coui.layout.Item
import com.itos.coui.swipereveal.SwipeReveal
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text

SwipeReveal(
    expanded = openId == row.id,
    actionWidth = 96.dp,
    onExpandedChange = { open ->
        if (open) openId = row.id
        else if (openId == row.id) openId = null
    },
    actions = { enabled ->
        Button(enabled = enabled, onClick = {
            onArchive(row.id)
            openId = null
        }) {
            Text(text = "归档", kind = CouiTextKind.ItemTitle)
        }
    },
) {
    Item(title = { Text(text = row.title, kind = CouiTextKind.ItemTitle) })
}
```

- 调用方持有展开状态，列表可使用稳定的行 ID 控制同时只展开一行。手势取消时回到调用方给出的状态。行正文提供点击时，可由宿主决定点击后是否收起。
- 父级提供有限宽度，正文决定行高。在有底图的列表中，正文槽可设置自己的不透明背景。操作区应将槽位提供的 `enabled` 传给交互控件，展开到位后才可操作。
- 水平拖动超过系统阈值才接管输入，页面可继续进行纵向滚动。松手根据滑动速度及是否越过操作区半宽选择停靠点。无障碍服务可通过行的自定义动作展开或收起。
- 实现参考手机管家 17.3.13 的 `COUISlideView` 普通释放分支，包括 1000 px/s 的甩动阈值及刚度 200、阻尼比 1 的停靠弹簧。操作区布局来自内容槽。原厂的越界拉伸、快速删除及离场收缩属于其他分支。

[可操作示例](../../demo/src/main/java/com/itos/coui/demo/DemoSwipeReveal.kt)
