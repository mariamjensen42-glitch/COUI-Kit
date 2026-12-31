# 阴影卡片

`ShadowCard` 适合展示桌面小组件预览和带投影的内容块。支持 API 31 及以上，内容按 `BoxScope` 叠放，卡片本身不处理点击。

~~~kotlin
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.itos.coui.card.ShadowCard

@Composable
fun WidgetPreview(content: @Composable BoxScope.() -> Unit) {
    ShadowCard(Modifier.padding(24.dp).size(156.dp), content = content)
}
~~~

`cornerRadius` 和 `shadowSize` 均默认 20 dp，须为有限非负值。设 `shadowSize = 0.dp` 可关闭投影。卡片按明暗主题选择底色，显式传入 `color` 可覆盖。

投影不占布局尺寸。向外渐变的宽度为投影尺寸换算到整像素后的 75%，向上取整，整体向下偏移 7 个物理像素。请为投影预留外边距，避免在卡片边界裁剪。每个实例按尺寸缓存一张投影位图，连续改变卡片大小会重建缓存。

需要平滑圆角且不需要投影时，可使用 [Card](card.md)。

[组件源码](../../coui/src/main/java/com/itos/coui/card/ShadowCard.kt) · [Demo 示例](../../demo/src/main/java/com/itos/coui/demo/DemoDisplaySamples.kt)
