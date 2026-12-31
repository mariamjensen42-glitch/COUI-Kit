# LoadingIndicator 加载指示器

任务没有可展示的完成比例时，可在页面或列表中放置 `com.itos.coui.progressbar.LoadingIndicator`。组件支持 API 31 及以上，无需背景采样源，也不会拦截点击或滚动。

## 基本用法

在宿主 Composable 中用任务状态控制圆环是否进入组合。任务结束时移除圆环，动画随之停止。再次进入组合时从头播放。

~~~kotlin
if (isLoading) {
    LoadingIndicator()
}
~~~

圆环默认大小为 40 dp，浅色模式用黑色，深色模式用白色。传入 `color` 可覆盖默认颜色，绘制时仍会叠加圆环的描边透明度。用 `Modifier.size` 调整大小，非正方形区域内的圆环按短边等比缩放并居中；原厂 `COUILottieLoadingView` 的 small / large 两档（16 dp / 26 dp）复用同一圆环动画，也可直接通过 `Modifier.size` 覆盖。

用 `strokeWidth` 单独设置线宽。例如 `LoadingIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)`。省略线宽或传入 `Dp.Unspecified` 时，线宽为外径的 1/14。指定线宽须为有限正值，绘制时最大为半径，外径保持不变。

## 放在列表行末尾

下面的示例由宿主传入当前状态文案。圆环自带不定进度语义，整行合并语义后，读屏服务可以一起读出任务和进度状态。

~~~kotlin
@Composable
fun SyncItem(syncing: Boolean, status: String) {
    Item(
        modifier = Modifier.semantics(mergeDescendants = true) {},
        trailing = {
            if (syncing) {
                LoadingIndicator(
                    modifier = Modifier.size(24.dp),
                    color = CouiTheme.colorScheme.controlAccent,
                )
            }
        },
    ) {
        Text(text = status, kind = CouiTextKind.ItemTitle)
    }
}
~~~

需要居中窗口、遮罩和单行提示时，使用[加载弹窗](dialog.md#显示加载弹窗)。它复用同一动画并将圆环设为 36 dp。需要带底环的旋转短弧时，使用[短弧加载指示器](arc-loading-indicator.md)。已知任务完成百分比时可用[圆形进度条](circular-progress-bar.md)，播放位置和缓冲比例可用[进度条](progress-bar.md)展示。

## 源码与示例

- [LoadingIndicator.kt](../../coui/src/main/java/com/itos/coui/progressbar/LoadingIndicator.kt)
- [Demo 默认圆环与列表行示例](../../demo/src/main/java/com/itos/coui/demo/DemoLoadingIndicator.kt)
