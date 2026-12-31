# 自动轮播

`com.itos.coui.banner.Banner` 用于展示少量横向卡片。普通模式按时翻页，允许手动滑动并在首尾循环。屏幕宽度达到 600 dp 时自动改用横向列表。最低 API 31，无需背景采样或 Material 3。

## 使用

```kotlin
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.itos.coui.banner.Banner
import com.itos.coui.card.Card

@Composable
fun ColorBanner(colors: List<Color>, play: Boolean) {
    Banner(
        count = colors.size,
        modifier = Modifier.fillMaxWidth().height(200.dp),
        autoLoop = play,
    ) { index ->
        Card(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize().background(colors[index]))
        }
    }
}
```

给容器有限宽高。卡片形状、图片裁切、点击和内容描述由宿主提供。指示器覆盖在内容底部，使用半透明白色底点和高亮白色轨迹，适合深色背景。自动轮播不需要额外的协程或计时器。

## 参数与行为

| 参数 | 默认值 | 作用 |
| --- | --- | --- |
| `count` | 必填 | 真实卡片数。0 时不占位，单项仍遵循普通模式的循环规则。 |
| `autoLoop` | `true` | 关闭时取消下一次自动翻页，保留正在进行的动画以及手势循环。 |
| `loopSeconds` | `5` | 正整数，单位为秒。改变间隔会重新计时。 |
| `durationMillis` | `950` | 正整数，单位为毫秒。控制自动翻页，不改变手动松手速度。 |
| `pageMargin` | `24.dp` | 普通模式的页间距，同时计入两侧内边距。 |
| `leftItemWidth`、`rightItemWidth` | `0.dp` | 普通模式物理左、右两侧露出的相邻页宽度。尺寸参数须为有限非负值，两侧预览宽度之和加两倍页间距须小于容器宽度。 |
| `expanded` | `false` | 设为 true 可在窄屏强制展开。宽屏按配置的 `screenWidthDp` 自动展开。 |
| `content` | 必填 | 按从 0 开始的真实索引绘制卡片。 |

普通模式首次等待和后续调度周期均为 `loopSeconds × 1000 + durationMillis`，默认 5,950 ms。按下取消待执行任务，抬起或收到取消事件后重新等待完整周期。按住不会中止已开始的动画。触摸圆点不跳页。离开窗口时清理任务，重新挂载后恢复计时。页面仍挂载但被遮挡时，宿主可通过 `autoLoop` 控制播放。

首尾占位页和预加载可能同时组合相同索引的内容。将共享状态放在宿主，避免在内容槽中直接提交曝光或业务事件。数量、模式、布局方向或显示密度改变时重新创建容器，从首项开始。需要由外部页状态控制跳页时，使用 [Pager](pager.md)。

普通模式下，关闭自动翻页会清除待执行任务。重新开启或修改间隔时，若没有手指按住，从修改时刻重新等待完整周期。仅修改动画时长时，已安排的启动时间和进行中的动画保持不变，下一次翻页使用新时长。

展开模式不显示指示器，不自动翻页，也不使用循环占位页。左右各留 24 dp，每项右侧有 8 dp 透明装饰。当前每项填满列表可用区域。

## 对照范围

普通模式使用 AndroidX ViewPager2 模拟拖动，内容由 Compose 绘制。展开列表使用 RecyclerView 与 Android OverScroller。原厂专用滚动器的边界反馈、惯性取整和打断行为仍需设备对照。原厂样本的实际弹窗使用展开模式，尚未找到启用普通自动轮播的多卡页面。详见[源码分支与差异](../development/original-component-gaps.md#轮播分支核对)。

[Demo](../../demo/src/main/java/com/itos/coui/demo/DemoBanner.kt) 默认提供四张风景卡片。打开「单卡展示」可复现手机管家弹窗的容器配置（单项、展开、关闭自动翻页、页边距为零），卡片内容仍为示例插画。关闭后恢复先前的模式设置。在窄屏可切换自动翻页、相邻预览和展开模式，两种模式均可切换布局方向。

[组件源码](../../coui/src/main/java/com/itos/coui/banner/Banner.kt)
