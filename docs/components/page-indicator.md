# 分页指示器

`PageIndicator` 从横向分页器的 `PagerState` 读取页数、当前位置和滑动偏移，显示跟随手势的粘连圆点。支持 Android 12 / API 31 及以上。

```kotlin
import androidx.compose.foundation.pager.rememberPagerState
import com.itos.coui.pager.PageIndicator
import com.itos.coui.pager.Pager

val pager = rememberPagerState { pages.size }
if (pages.isNotEmpty()) {
    Pager(state = pager) { index -> PageContent(pages[index]) }
    PageIndicator(state = pager)
}
```

与分页器共用 `PagerState` 即可同步滑动、程序跳页和页数变化。少于两页时隐藏，RTL 下圆点顺序镜像。空间不足时等比缩小整条指示器。圆点用于展示位置，无障碍服务可读取当前页与总页数。默认采用当前主题内容色，可通过 `activeColor` 和 `inactiveColor` 覆盖。

绘制复用 Banner 的 `COUIPageIndicatorKit` 到达端粘连路径。独立入口由 Compose 分页状态驱动，滚动结束后触发尾部收束。Banner 继续按 ViewPager2 事件驱动循环模式、首尾占位和自动翻页。原厂其他指示器变体仍待移植。

[分页器](pager.md) · [自动轮播](banner.md) · [可操作示例](../../demo/src/main/java/com/itos/coui/demo/DemoPager.kt)
