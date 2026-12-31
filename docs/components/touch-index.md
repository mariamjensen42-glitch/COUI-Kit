# TouchIndex 字母索引

`com.itos.coui.touchindex.TouchIndex` 用于分组列表的快速定位，支持 API 31 及以上。宿主提供有序且唯一的字符，并处理字符到列表位置的映射。

~~~kotlin
val scope = rememberCoroutineScope()
val listState = rememberLazyListState()

TouchIndex(
    modifier = Modifier.height(480.dp),
    keys = sectionKeys,
    onKeySelected = { key ->
        sectionStarts[key]?.let { index ->
            scope.launch { listState.scrollToItem(index) }
        }
    },
)
~~~

索引默认宽 22 dp，有界父容器内占满高度。点按或拖动会更新浮标并提交新的字符，触点进入紧凑点位时，按点位内的纵坐标分辨字符。高度不足时索引隐藏，建议宿主仍允许通过常规滚动访问列表。RTL 布局下浮标显示在索引的另一侧。

首项用于收藏时传入 `firstKeyIsFavorite = true`。界面会显示星形并提供本地化读屏描述，回调仍使用 `keys` 里的首个值。

- [TouchIndex.kt](../../coui/src/main/java/com/itos/coui/touchindex/TouchIndex.kt)
- [Demo 列表与紧凑索引](../../demo/src/main/java/com/itos/coui/demo/DemoTouchIndex.kt)
- [原厂地区选择页分支](../development/original-component-gaps.md#字母触摸索引分支核对)
