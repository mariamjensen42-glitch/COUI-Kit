# Tag 标签

`Tag` 用于「NEW」「BETA」这类紧凑的状态标记：单行文字放在带圆角并裁剪内容的背景上，可选前置与后置图标。标签本身不处理点击或按压；需要点按操作时使用 [Chip](chip.md)。支持 Android 12（API 31）及以上，无需背景采样。

## 基本用法

文字固定为 10dp 像素字号，不随系统字体缩放，默认使用 `sans-serif-medium`。给定额外宽度时，图标和文字作为整体居中。文字单行显示，空间不足时在末尾省略。省略两个图标槽位时不占空间，标签随文字宽度自适应；传入空字符串时不组合文字，可只显示图标。

~~~kotlin
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import com.itos.coui.tag.Tag

@Composable
fun VersionRow() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Tag(text = "ColorOS")
        Tag(text = "NEW")
    }
}
~~~

## 尺寸与背景

| 部分 | 尺寸与行为 |
| --- | --- |
| 文字 | 10dp 固定像素、`sans-serif-medium`、行距倍数 1.0、居中、单行末尾省略 |
| 水平内边距 | 左右各 3dp |
| 前置图标槽 | 5×10dp，位于上下各 3dp 的区域内，与文字间隔 2dp |
| 后置图标槽 | 按自身尺寸紧随文字，不附加间距 |
| 描边 | 由 `strokeWidth` 与 `CouiTagColors.strokeColor` 决定；宽度为 0dp 时不绘制 |

`shape` 默认 4dp 圆角，可使用 `RoundedCornerShape` 为四个角设置不同半径；背景、描边与内容裁切共用该轮廓。`CouiTagColors` 分别指定填充、文字和描边颜色；图标通过主题内容色继承标签文字颜色。`textSize` 以 dp 指定固定像素字号，独立于系统字体缩放。

~~~kotlin
Tag(
    text = "Outlined",
    shape = RoundedCornerShape(topStart = 6.dp, bottomEnd = 6.dp),
    colors = CouiTagColors(Color.Transparent, CouiTheme.colorScheme.accent, CouiTheme.colorScheme.accent),
    strokeWidth = 1.dp,
)
~~~

## 图标

`leadingIcon` 与 `trailingIcon` 是 Compose 插槽，可放 `Icon`、`Image` 或自定义内容；标签内未指定颜色时继承标签文字色。前置槽会约束传入的图标至 5×10dp；后置槽保持调用方尺寸，可直接传入 10dp 图标或 `painterResource`。

~~~kotlin
Tag(
    text = "BETA",
    leadingIcon = { Icon(Modifier.size(width = 5.dp, height = 10.dp), CouiIcons.Filled.Sun, null) },
    trailingIcon = { Icon(Modifier.size(10.dp), CouiIcons.Filled.Close, null) },
)
~~~

## 源码依据与已知差异

- 布局、尺寸与文字参数来自原厂 `COUITagView`、`COUITagBackgroundView`、`coui_tag_view_layout.xml`、`couiTextTag`、`coui_default_tag_textsize` 与 `coui_spacing_multiplier_tag`。原厂 XML 中标签文字默认白色；属性允许通过 `couiTagViewTextColor`、`couiTagViewTextSize`、左右 Drawable 及 tint 覆盖。
- 原厂背景色默认读取主题属性 `?attr/couiColorBackgroundWithTag`，描边默认透明、宽度 0dp，统一圆角属性默认 0dp。这些主题取值不在已取得的宿主资源中；本库的默认外观因此采用**强调色填充、白色文字、透明描边和 4dp 圆角**作为可见的项目默认值，不声称为原厂固定值。需要匹配宿主时应显式传入 `colors`、`shape` 与 `strokeWidth`。
- 原厂背景/描边颜色接受 `ColorStateList`，本实现只接受单一 `Color`；若需随外部状态切换颜色，可在外层记录状态并传入对应的 `CouiTagColors`。
- 原厂图标为 Android `Drawable`：仅在显式传入非零 tint 或覆盖颜色时才染色，否则保留资源自身颜色。这里改为 Compose 插槽并通过局部内容色统一继承标签文字颜色，调用方可自行提供颜色或自定义内容。原厂可省略 `text` 只显示图标；这里 `text` 必须传入字符串，空字符串按省略文字处理。原厂内部嵌套的第二个背景视图没有复制，保持相同的背景、裁剪和图标布局结果。
- 原厂不支持点击；本组件也不添加点击角色、水波纹或焦点描边。前置与后置图标默认应由调用方视为装饰（`contentDescription = null`），除非图标携带独立语义。

## 源码与示例

- [Tag 与 CouiTagDefaults](../../coui/src/main/java/com/itos/coui/tag/Tag.kt)
- [Demo 的 TagSample](../../demo/src/main/java/com/itos/coui/demo/TagSample.kt)
