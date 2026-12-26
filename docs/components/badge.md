# Badge 消息角标

`com.itos.coui.badge.Badge` 可独立放在列表行末尾，也可叠放在图标上。它随核心模块 `coui` 提供，支持 API 31 及以上。未读数量、清零时机和点击行为由宿主管理。

## 独立显示

在宿主 Composable 中，省略 `count` 显示红点，传入正整数显示未读数量。

~~~kotlin
Badge()
Badge(count = 12)
~~~

| `count` | 显示效果 |
| --- | --- |
| `null` | 6 dp 红点 |
| `0` | 隐藏角标，独立使用时不占位 |
| `1..999` | 显示完整数字，宽度随位数变化 |
| `1000` 及以上 | 显示三个点，默认无障碍描述仍包含实际数量 |

负数会抛出 `IllegalArgumentException`。仅有“是否有新消息”状态时，可在列表行的 `trailing` 槽中使用 `Badge(visible = hasUnread)`。传入 `visible = false` 会同时隐藏角标及其无障碍描述，保留图标和它的布局空间。

## 放在图标上

下面的示例接收宿主提供的矢量图标、名称和未读数量。图标尺寸设在 [Icon](icons.md) 上，`Badge` 的 `modifier` 作用于整个组合。

~~~kotlin
@Composable
fun InboxIcon(icon: ImageVector, label: String, unread: Int) {
    Badge(
        modifier = Modifier.semantics(mergeDescendants = true) {},
        count = unread,
    ) {
        Icon(
            modifier = Modifier.size(42.dp),
            imageVector = icon,
            contentDescription = label,
        )
    }
}
~~~

角标跟随布局方向放在顶部末端。红点向图标内侧偏移 1 dp。数字角标根据图标短边预留空间，例如 42 dp 图标在顶端和末端各预留 3 dp。数量清零后图标仍保留这部分空间。建议让外层按内容测量，避免强制把整个组件限制在图标尺寸内。

默认底色随深浅色模式切换，文字为白色。可用 `color` 和 `contentColor` 覆盖。数字固定为 10 dp，不随系统字号缩放。使用 `contentDescription` 可替换角标的通知描述，父级已提供完整描述时传 `null`，避免重复播报。

## 源码与示例

- [Badge.kt](../../coui/src/main/java/com/itos/coui/badge/Badge.kt)
- [Demo 图标和收件箱示例](../../demo/src/main/java/com/itos/coui/demo/DemoBadge.kt)
