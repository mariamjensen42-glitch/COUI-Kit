# CircularProgressBar 圆形进度条

`com.itos.coui.progressbar.CircularProgressBar` 用于显示扫描、下载等任务的完成百分比，支持 API 31 及以上。任务没有可用的完成比例时可用[加载指示器](loading-indicator.md)。

## 显示百分比

在宿主 Composable 中传入整数百分比。下面的圆环显示 65%。

~~~kotlin
CircularProgressBar(progress = 65)
~~~

组件将输入限制在 0 到 100 之间，无障碍服务读取目标进度。默认从零开始播放，后续更新保留弹簧速度。传入 0 会立即复位并保留轨道顶部的起点。需要直接显示保存的进度时可关闭动画。

~~~kotlin
CircularProgressBar(
    modifier = Modifier.size(48.dp),
    progress = savedPercent,
    animated = false,
)
~~~

## 尺寸和配色

默认外框为 70 dp，包含圆环四周的留白。圆环按短边居中，描边固定为 3 dp。尺寸不足以容纳留白和描边时不绘制。默认进度色和轨道色分别取主题的 `controlAccent` 和 `outlineVariant`，可用 `color`、`trackColor` 覆盖。

组件只展示进度，暂停、继续和取消操作由宿主处理。需要拖动跳转播放位置时使用[进度条](progress-bar.md)。

## 源码与示例

- [CircularProgressBar.kt](../../coui/src/main/java/com/itos/coui/progressbar/CircularProgressBar.kt)
- [Demo 进度、动画和配色切换](../../demo/src/main/java/com/itos/coui/demo/DemoDisplaySamples.kt)
