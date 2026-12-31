# 滚动条

`Modifier.couiScrollbar` 为使用 `verticalScroll` 的垂直容器提供可拖动滑块，支持 API 31 及以上。它和滚动容器共用一个 `ScrollState`，无需额外同步位置。

~~~kotlin
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.itos.coui.scrollbar.couiScrollbar

@Composable
fun ScrollableDetails(content: @Composable ColumnScope.() -> Unit) {
    val scroll = rememberScrollState()
    Column(
        modifier = Modifier.heightIn(max = 320.dp)
            .couiScrollbar(scroll)
            .verticalScroll(scroll),
        content = content,
    )
}
~~~

- 将滚动条放在高度约束之后、`verticalScroll` 之前。滚动条覆盖在内容末端，RTL 下移至左侧。使用反向滚动时，两处都传入 `reverseScrolling = true`。
- 内容能完整显示时隐藏滑块。滚动停止或松开滑块约 2 秒后开始淡出。按住可见滑块拖动可以快速定位，滑块隐藏后不再拦截触摸。
- `enabled = false` 关闭滑块拖动，仍显示位置。滚动容器负责无障碍滚动语义。当前接口适用于 `ScrollState`，不接受 `LazyListState`。
- 天气 17.9.4 的 `COUIScrollBar.Builder` 默认使用 14 dp 宽的触摸区，最小高度为 48 dp。图形上下分别内缩 8 dp 和 16 dp。[弹出菜单](menu.md)和子菜单复用同一实现，沿用原厂菜单上下各 18 dp 的覆盖值。

[组件源码](../../coui/src/main/java/com/itos/coui/scrollbar/Scrollbar.kt) · [Demo 示例](../../demo/src/main/java/com/itos/coui/demo/DemoScrollbar.kt)
