# SheetDragHandle 面板拖动条

`com.itos.coui.sheet.SheetDragHandle` 适用于 API 31 及以上的自定义面板。它占满可用宽度，默认高 16dp，在距顶部 12dp 处居中绘制 36 × 4dp 的横条。默认跟随 `CouiTheme.isDark`，可用 `dark` 匹配独立面板的背景。

~~~kotlin
Column {
    SheetDragHandle()
    // 在此放置面板正文。
}
~~~

按住组件顶部居中 70 × 12dp 的命中区时，距顶部 4dp 处会淡入 70 × 20dp 的胶囊形按压底，200ms 淡入、松手或取消后以 200ms 从当前透明度淡出；底图可超出组件 16dp 的布局高度。横条只提供视觉和按压提示，不消费触摸，拖动、关闭和无障碍操作仍由父面板提供。避免把横条本身当成唯一的拖动命中区。

使用 [BottomSheet](bottom-sheet.md) 时直接打开内置拖动条，避免在正文里重复放置。隐藏横条后仍可通过 `draggable` 单独控制拖动。

~~~kotlin
val visible = rememberSaveable { mutableStateOf(false) }
BottomSheet(visible = visible, showDragHandle = true) {
    // 宿主通过 visible.value = true 打开面板。
}
~~~

[组件源码](../../coui/src/main/java/com/itos/coui/sheet/BottomSheet.kt) · [显隐和拖动示例](../../demo/src/main/java/com/itos/coui/demo/DemoDisplaySamples.kt)
