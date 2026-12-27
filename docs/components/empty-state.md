# EmptyState 空状态

`com.itos.coui.emptyview.EmptyState` 适用于 API 31 及以上的空列表和无结果页面。只显示提示时，传入 `title` 即可。

~~~kotlin
EmptyState(title = "暂无照片")
~~~

## 添加插图与操作

~~~kotlin
@Composable
fun EmptyAlbum(onAdd: () -> Unit, artwork: @Composable () -> Unit) {
    EmptyState(
        modifier = Modifier.fillMaxSize(),
        title = "暂无照片",
        subtitle = "添加照片后可在这里查看。",
        actionText = "添加照片",
        onAction = onAdd,
        illustration = artwork,
    )
}
~~~

- 内容默认占满可用宽度，高度随内容。全屏使用时传入 `fillMaxSize()`，在纵向滚动列表中可用 `height` 指定展示高度。
- `size` 为 `Auto` 时，可用高度低于 200dp 会收起插图（`Small` 始终收起，`Medium`、`Large` 始终保留）。收起时插图仍参与组合但实测为 0 × 0dp，不占布局空间；保留时插图槽为 120 × 100dp，装饰性图片应省略无障碍描述。插图资源、动画播放和恢复由宿主管理。
- 标题最多两行，说明最多三行。文字区宽度至多 280dp，高度至多 92dp，超出高度时可滚动。空字符串不占位。
- `actionText` 非空时必须同时提供 `onAction`，否则抛出 `IllegalArgumentException`。省略操作时两者都使用默认值。操作具有按钮语义，数据更新与页面切换由宿主负责。

[组件源码](../../coui/src/main/java/com/itos/coui/emptyview/EmptyState.kt) · [可调高度示例](../../demo/src/main/java/com/itos/coui/demo/DemoDisplaySamples.kt)
