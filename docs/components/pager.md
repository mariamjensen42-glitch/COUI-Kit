# 分页器

横向分页需要显示圆点时，可将同一个 `PagerState` 交给 [分页指示器](page-indicator.md)。

`Pager` 是横向整页容器，支持 API 31 及以上。宿主使用 Compose 的 `rememberPagerState` 保存位置，可以通过 [TabRow](tab-row.md) 切换分区，也可以使用其他导航入口。

~~~kotlin
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.itos.coui.pager.Pager
import com.itos.coui.pager.animateToTab
import com.itos.coui.tab.TabRow
import kotlinx.coroutines.launch

@Composable
fun Gallery(titles: List<String>, content: @Composable (Int) -> Unit) {
    val state = rememberPagerState { titles.size }
    val scope = rememberCoroutineScope()
    Column {
        TabRow(
            titles = titles,
            selectedIndex = state.targetPage,
            onSelect = { index -> scope.launch { state.animateToTab(index) } },
            pagerState = state,
        )
        Pager(modifier = Modifier.weight(1f), state = state) { index -> content(index) }
    }
}
~~~

- 分页器需要有限宽度。示例使用有界高度的父容器。页内数据会重排时，通过 `key` 为每页提供唯一且稳定的标识。
- `currentPage` 是当前最靠近中心的页，`targetPage` 是切换目标。提交业务结果时可观察 `settledPage`，避免把跨页经过的页面当作最终选择。
- 手势松手时，超过系统最小惯性速度就沿速度方向吸附，否则回到最近页。边界使用 COUI 越界回弹，`hapticFeedbackEnabled` 控制边界触觉请求。
- 点击标签时调用挂起函数 `state.animateToTab(index)`。一页内耗时 350 毫秒，超过一页按距离增加，最多 650 毫秒。目标必须是有效下标。无动画跳页用 `state.scrollToPage(index)`。
- `userScrollEnabled = false` 关闭手势和无障碍翻页，程序跳页仍可用。此时应提供可点击的翻页操作。

对齐手机管家 17.3.13 应用清理页的 `COUIViewPager2` 默认吸附分支和 `COUITabLayoutMediator` 点击分支，每侧额外布局一页。页面组合、焦点和无障碍由 Compose Foundation 管理。

在 [Demo](../../demo/src/main/java/com/itos/coui/demo/DemoPager.kt) 中，先在首页向外拖动，再切换「翻到边界时振动」重复操作。开关仅控制触觉请求，越界回弹仍保留。关闭手势后可用首末页按钮检查跨四页切换，再打开从右向左布局检查滑动方向。实际振动取决于设备和系统设置。

[组件源码](../../coui/src/main/java/com/itos/coui/pager/Pager.kt)
