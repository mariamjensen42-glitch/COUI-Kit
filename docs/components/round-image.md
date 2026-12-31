# RoundImage 圆角图片

`com.itos.coui.image.RoundImage` 用于显示圆形头像和圆角缩略图，支持 API 31 及以上。宿主提供已解码的 `ImageBitmap`，组件按比例缩放位图并居中裁切。

## 圆形头像

省略 `cornerRadius` 时默认绘制 24 dp 的圆。用 `Modifier.size` 设置头像尺寸。若布局给出矩形区域，圆形按短边居中绘制。

~~~kotlin
@Composable
fun Avatar(photo: ImageBitmap, name: String) {
    RoundImage(
        modifier = Modifier.size(48.dp),
        bitmap = photo,
        contentDescription = name,
    )
}
~~~

## 圆角缩略图

传入 `cornerRadius` 切换到圆角矩形，默认尺寸为 36 dp。下面的示例将图片裁切到横向区域。相邻文字已说明图片内容时可传 `contentDescription = null`。

~~~kotlin
RoundImage(
    modifier = Modifier.size(width = 120.dp, height = 80.dp),
    bitmap = thumbnail,
    contentDescription = null,
    cornerRadius = 12.dp,
)
~~~

半径为 0 时绘制直角矩形。负值、无穷值和 `Dp.Unspecified` 会触发 `IllegalArgumentException`。绘制半径最多取短边的一半。

## 外圈描边

传入 `hasBorder = true` 会在图片轮廓外再画一圈原厂描边，宽 2 物理像素：圆形描边半径比裁切半径小 0.5 px；圆角矩形在四周内缩 1 px 的轮廓上描边，半径同时减 1 px。`borderColor` 省略时使用 `#1a000000`，夜间使用 `#33ffffff`。

~~~kotlin
RoundImage(
    modifier = Modifier.size(48.dp),
    bitmap = photo,
    contentDescription = null,
    hasBorder = true,
)
~~~

描边与图片使用同一个修饰符尺寸，圆角矩形描边会随 `cornerRadius` 变化。原厂类型 2 的阴影合成需要 ROM 私有阴影资源，未包含在此接口中。

宿主负责加载和管理位图，在显示期间不要回收它。圆角仅影响图片绘制，点击区域由宿主设置。显示矢量图标时可用 [Icon](icons.md)。

## 源码与示例

- [RoundImage.kt](../../coui/src/main/java/com/itos/coui/image/RoundImage.kt)
- [Demo 圆形和圆角矩形对照](../../demo/src/main/java/com/itos/coui/demo/DemoDisplaySamples.kt)
