# 水平进度条

`HorizontalProgressBar` 适合在下载弹窗或列表中显示已知完成比例的任务。支持 API 31 及以上，无需背景采样。

```kotlin
import com.itos.coui.progressbar.HorizontalProgressBar

// 在 @Composable 中调用
HorizontalProgressBar(progress = 35)
```

将 `progress` 绑定到宿主持有的整数百分比。小于 0 时显示空轨，超过 100 时显示满轨。更新、回退和清零都立即生效。任务完成后，由宿主决定是否关闭弹窗。重新进入页面时传入当前进度即可。

默认尺寸为 200 × 4 dp。在列表中可用 `Modifier.fillMaxWidth()` 占满可用宽度。进度从布局起始侧填充，外侧沿轨道圆角裁剪，前沿为直边。`color` 和 `trackColor` 分别跟随当前主题的控件强调色和分隔线色。

组件通过系统进度条提供无障碍范围信息，不接管点击或拖动。需要拖动跳转时使用[播放进度条](progress-bar.md)，无法确定完成比例时使用[加载指示器](loading-indicator.md)。

[组件源码](../../coui/src/main/java/com/itos/coui/progressbar/HorizontalProgressBar.kt) · [可调整进度和方向的 Demo](../../demo/src/main/java/com/itos/coui/demo/DemoDisplaySamples.kt)
