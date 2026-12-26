# ExpandArrow 展开箭头

`com.itos.coui.icon.ExpandArrow` 用于列表行或按钮末端，支持 API 31 及以上。收起时箭头朝下，展开时朝上。默认尺寸为 16 × 24 dp，颜色取主题的 `onSurfaceVariant`。

## 跟随列表行展开

将箭头放入 [Item](item.md) 的 `trailing` 槽。整行持有唯一的点击入口和本地化状态描述，箭头与详情共用同一个 `expanded` 值。

~~~kotlin
@Composable
fun DetailsRow(
    title: String,
    expanded: Boolean,
    stateLabel: String,
    onExpandedChange: (Boolean) -> Unit,
) {
    Item(
        modifier = Modifier.semantics { stateDescription = stateLabel },
        onClick = { onExpandedChange(!expanded) },
        trailing = { ExpandArrow(expanded = expanded) },
    ) {
        Text(text = title, kind = CouiTextKind.ItemTitle)
    }
}
~~~

首次显示时直接呈现当前方向。之后每次切换用 350 ms 改变箭头路径，连续反向时从上一次目标方向播放反向动画。传入 `animated = false` 可直接切换静态图形。用 `color` 覆盖颜色。

箭头不接管输入。单独用作按钮时，在外层提供点击范围、操作名称和焦点，参考 [Demo 联系人姓名输入行](../../demo/src/main/java/com/itos/coui/demo/DemoTextField.kt)。

## 源码与示例

- [ExpandArrow.kt](../../coui/src/main/java/com/itos/coui/icon/ExpandArrow.kt)
- [Demo 存储空间明细](../../demo/src/main/java/com/itos/coui/demo/DemoDisplaySamples.kt)
