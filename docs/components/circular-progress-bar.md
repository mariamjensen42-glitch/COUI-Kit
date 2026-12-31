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

`size` 对应原厂 `couiCircularProgressBarSize` 两档，默认 `CouiCircularProgressBarSize.Large`：

| 档位 | 外框 | 内容宽高 | 描边 | 圆环外径 | 半径 |
| --- | --- | --- | --- | --- | --- |
| `Large` | 48 dp | 40 dp | 5 dp | 32 dp | 13.5 dp |
| `Medium` | 38 dp | 30 dp | 3 dp | 22 dp | 9.5 dp |

圆环按短边居中等比收缩，保留原厂两重 4 dp 留白（外框四周 4 dp 加内容框四周 4 dp），尺寸不足以容纳留白和描边时不绘制。`modifier` 可覆盖外框尺寸。

~~~kotlin
CircularProgressBar(
    progress = percent,
    size = CouiCircularProgressBarSize.Medium,
)
~~~

`type` 对应原厂 `couiCircularProgressBarType`：

- `CouiCircularProgressBarType.Default`：轨道直接使用 `trackColor`。
- `CouiCircularProgressBarType.OnImage`：图片上的样式，轨道叠加高斯半径 4 dp、纵向偏移 2 dp、色值 `#19000000` 的阴影。
- `CouiCircularProgressBarType.FollowTheme`：轨道色按 89/255 的 alpha 叠加。

默认进度色和轨道色分别取主题的 `controlAccent` 和 `outlineVariant`，可用 `color`、`trackColor` 覆盖。原厂暂停和错误图标需要额外状态驱动，未包含在此接口中。

组件只展示进度，暂停、继续和取消操作由宿主处理。需要拖动跳转播放位置时使用[进度条](progress-bar.md)。

## 源码与示例

- [CircularProgressBar.kt](../../coui/src/main/java/com/itos/coui/progressbar/CircularProgressBar.kt)
- [Demo 进度、动画和配色切换](../../demo/src/main/java/com/itos/coui/demo/DemoDisplaySamples.kt)
