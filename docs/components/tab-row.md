# 标签栏

`TabRow` 用于同一页面内切换内容分区，支持 API 31 及以上。标签文字一行显示，内容过宽时可以横向滚动。需要胶囊形分类项时可使用 [ChipTab](chip-tab.md)。

~~~kotlin
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import com.itos.coui.pager.Pager
import com.itos.coui.pager.animateToTab
import com.itos.coui.tab.TabRow
import kotlinx.coroutines.launch

@Composable
fun Sections(titles: List<String>, page: @Composable (Int) -> Unit) {
    val pager = rememberPagerState { titles.size }
    val scope = rememberCoroutineScope()
    Column {
        TabRow(
            titles = titles,
            selectedIndex = pager.targetPage,
            onSelect = { index -> scope.launch { pager.animateToTab(index) } },
            pagerState = pager,
        )
        Pager(state = pager) { page(it) }
    }
}
~~~

- 宿主提供非空标题列表、有效的选中下标和有限宽度。点击标签通过 `onSelect` 返回下标，重复点击也会回调。若不使用分页，省略 `pagerState` 并由宿主直接更新选中项。
- 传入 `pagerState` 后，页数须与标签数一致。手势翻页期间指示线跟随页面偏移。点击切换时按跨越的标签数播放 200 至 300 毫秒动画。
- 默认高度 40 dp，文字使用原厂 16 dp 固定字号。指示线高 2 dp，最小宽度 32 dp。标题超宽时限制单项宽度，支持从右向左布局。
- 按下未选中的标签时请求系统触觉反馈 302。可传入 `hapticFeedbackEnabled = false` 关闭。设备是否响应由系统决定。

参数来自手机管家 17.3.13 应用清理页的 `COUISmallTabLayoutStyle` 和 `COUISlidingTabStrip` 固定模式。使用 COUI-Kit 主题的正文色和次级色。示例通过[分页器](pager.md)处理正文拖动和标签跳页。

[组件源码](../../coui/src/main/java/com/itos/coui/tab/TabRow.kt) · [Demo 示例](../../demo/src/main/java/com/itos/coui/demo/DemoTabRow.kt)
