# 卡片

`com.itos.coui.card.Card` 适用于封面、图标和文字叠放的内容块，支持 API 31 及以上。需要设置项分组、标题和页边距时使用 [Group](group.md)。

~~~kotlin
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.itos.coui.card.Card
import com.itos.coui.theme.CouiTheme

@Composable
fun CityCard(city: String) {
    Card(Modifier.fillMaxWidth()) {
        BasicText(city, Modifier.padding(20.dp), style = TextStyle(color = CouiTheme.colorScheme.onSurface))
    }
}
~~~

底色默认取当前主题的 `card`。自带底图的内容可传入 `color = Color.Transparent`。底色和子项共享同一平滑轮廓，`cornerRadius` 表示最终半径，默认 28 dp，须为有限非负值，绘制时最多取短边的一半。

内容按 `BoxScope` 叠放。卡片没有默认阴影、边距或点击动作。将内容留白加在子项上，外侧间距加在卡片的 `modifier` 上。交互由宿主提供，圆角裁剪不改变外层点击区域。

[组件源码](../../coui/src/main/java/com/itos/coui/card/Card.kt) · [Demo 示例](../../demo/src/main/java/com/itos/coui/demo/DemoDisplaySamples.kt)
