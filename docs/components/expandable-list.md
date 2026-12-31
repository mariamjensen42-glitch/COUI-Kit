# 分组展开列表

`com.itos.coui.expandable.ExpandableList` 适用于带独立滚动区域的两级列表。组头与子项使用 Compose 内容槽，Android 平台的 ExpandableListView 维护列表位置。最低 API 31，无需背景采样。

## 使用

```kotlin
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.itos.coui.expandable.ExpandableList
import com.itos.coui.icon.ExpandArrow
import com.itos.coui.layout.Item
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text

@Composable
fun FileGroups(files: Map<String, List<String>>) {
    var open by remember { mutableStateOf(emptySet<String>()) }
    ExpandableList(
        groups = files.keys.toList(),
        expandedGroups = open,
        onExpandedChange = { group, expand ->
            open = if (expand) open + group else open - group
        },
        childCount = { files.getValue(it).size },
        modifier = Modifier.fillMaxWidth().height(352.dp),
        groupContent = { group, expanded ->
            Item(trailing = { ExpandArrow(expanded = expanded) }) {
                Text(text = group, kind = CouiTextKind.ItemTitle)
            }
        },
    ) { group, index ->
        Item {
            Text(text = files.getValue(group)[index], kind = CouiTextKind.ItemSummary)
        }
    }
}
```

## 状态与输入

- `groups` 按显示顺序提供唯一、稳定的键。`childCount` 返回非负数量。子项索引从 0 开始。设置有限高度，让长列表在容器内滚动。
- `expandedGroups` 由宿主持有。点击组头时，`onExpandedChange` 提交组键与目标状态。可同时展开多组，也可以在回调中只保留一个键。组头已负责点击和展开状态语义，勿再给整行绑定第二个点击。
- 首次显示直接采用传入的展开集合。设置 `animated = false` 可立即切换，箭头单独接收同一参数。若使用 [ExpandArrow](expand-arrow.md)，箭头沿用自身的 350 ms 路径动画。
- 子项操作由 `childContent` 定义。动画期间子项仅参与排版与绘制，无法点击。动画行和常规行可能分别组合内容，勾选、输入和加载结果应按键保存在列表外。组顺序、键或数量变化以及子项数量变化会重建列表位置映射，展开集合仍由宿主控制。

## 动画和边界

普通收放使用 400 ms 的整数高度动画，按原厂移动曲线 (0.3, 0, 0.1, 1) 插值。连续点击从当前高度反向，原厂临时行按子项自然高度从上到下裁剪。触及视口边缘时可以提前完成。末个可见组头抵达底边时，交给系统展开并滚动露出子项。

系统组指示器和默认分隔线关闭。可在组头与子项中使用 [Item](item.md)、[Divider](divider.md)，外部可包裹 [Group](group.md)。

[Demo](../../demo/src/main/java/com/itos/coui/demo/DemoExpandableList.kt) 展示多组勾选、批量展开与收起、动画开关。原厂照片清理页主动拦截组头，分批无动画展开。此处提供通用组头切换，照片业务由宿主决定。见[原厂分支与适配边界](../development/original-component-gaps.md#分组展开列表分支核对)。

[组件源码](../../coui/src/main/java/com/itos/coui/expandable/ExpandableList.kt)
