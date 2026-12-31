# 图标按钮

`IconButton` 用于仅以图标表示的单个操作，支持 API 31 及以上。圆形底色与图标一起缩放和移动，无需背景采样源。带文字的操作可使用 [Button](button.md)。

~~~kotlin
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.itos.coui.button.IconButton

@Composable
fun AlbumAction(icon: ImageVector, openAlbumLabel: String, openAlbum: () -> Unit) {
    IconButton(imageVector = icon, contentDescription = openAlbumLabel, onClick = openAlbum)
}
~~~

按钮默认 44 dp，图标为 24 dp。底色为半透明白色，图标继承当前内容色。放在浅色背景上时，可通过 `containerColor` 和 `tint` 调整对比度。外部调整尺寸时请保持正方形。

`contentDescription` 应描述点击后的操作。父容器接管滚动时按压反馈结束，禁用时清除形变并阻止点击。页面跳转、重复点击限制和状态保存由宿主负责。

[组件源码](../../coui/src/main/java/com/itos/coui/button/IconButton.kt) · [Demo 示例](../../demo/src/main/java/com/itos/coui/demo/DemoDisplaySamples.kt)
