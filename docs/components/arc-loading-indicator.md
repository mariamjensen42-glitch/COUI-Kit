# ArcLoadingIndicator 短弧加载指示器

`com.itos.coui.progressbar.ArcLoadingIndicator` 用带底环的旋转短弧表示不定进度，可放在页面或列表行尾。组件支持 API 31 及以上，提供不定进度无障碍语义，无独立点击操作。

## 基本用法

~~~kotlin
import com.itos.coui.progressbar.ArcLoadingIndicator
import com.itos.coui.progressbar.CouiArcLoadingIndicatorSize

// 在宿主 Composable 中由任务状态控制显隐
if (loading) {
    ArcLoadingIndicator(size = CouiArcLoadingIndicatorSize.Large)
}
~~~

默认小号为 18 dp，大号为 26 dp。圆弧每 1 秒旋转一周，弧长在 60° 到 120° 之间变化。组件从组合移除或所在窗口隐藏时停止逐帧重绘，恢复显示时按系统运行时间取相位。

默认弧色取主题的控件强调色，底环使用带日夜透明度的同色。可用 `color` 和 `trackColor` 单独覆盖。自定义布局时，圆环按短边居中，描边仍由所选档位决定。

当列表行尾只预留 18 dp、需要更粗的描边时，组合 `Modifier.size(18.dp)` 和 `CouiArcLoadingIndicatorSize.Large`。Demo 可对比相同外径的细、粗描边以及 26 dp 大号。

## 源码与示例

- [ArcLoadingIndicator.kt](../../coui/src/main/java/com/itos/coui/progressbar/ArcLoadingIndicator.kt)
- [Demo 尺寸、描边及显隐示例](../../demo/src/main/java/com/itos/coui/demo/DemoArcLoadingIndicator.kt)
- [原厂加载圆环核对](../development/original-component-gaps.md#加载圆环核对)
