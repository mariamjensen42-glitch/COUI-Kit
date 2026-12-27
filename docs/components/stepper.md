# Stepper 步进器

`com.itos.coui.stepper.Stepper` 用左右两个圆形按钮按固定步长增减受控整数，适用于数量、份数与等级等有界输入，支持 API 31 及以上。

## 基本用法

~~~kotlin
@Composable
fun QuantityStepper() {
    var quantity by rememberSaveable { mutableIntStateOf(2) }
    Stepper(
        value = quantity,
        onValueChange = { quantity = it },
        minimum = 0,
        maximum = 20,
        unit = 1,
    )
}
~~~

- `value` 是受控值；每次点击提交夹紧后的新值，宿主应在 `onValueChange` 中更新状态。点击只改变一个 `unit`，越过边界时停在 `minimum` 或 `maximum`。
- `minimum`、`maximum` 沿用原厂范围 `-999..9999` 且 `maximum >= minimum`，否则抛出 `IllegalArgumentException`。外部传入越界的 `value` 仅按边界夹紧显示与步进，不回写宿主的原值；需要规范化时由宿主处理。
- `unit` 默认为 `1`，可为负数或零（零值点击不提交变化）；步进始终以传入的边界夹紧。
- `enabled = false` 时两个按钮、文字、图标与按压反馈均禁用；接近边界时仅对应方向的按钮置灰，数值保持可用文字色。
- 两个按钮具有 `Role.Button` 与“减少/增加”无障碍描述；步进时请求原厂使用的系统触感反馈代码 `308`（设备不支持时由系统忽略，不合成马达波形）。

## 原厂尺寸与状态

| 项目 | 行为 |
| --- | --- |
| 按钮 | 直径 `32dp` 的圆形底 `couiColorContainer8`，日间 `#14000000`、夜间 `#1AFFFFFF`；加号为 1.6dp 圆头线条交叉、减号为横线，颜色使用 `couiColorPrimaryNeutral` |
| 禁用色 | 按钮图标与整体禁用时的数值使用 `couiColorDivider`，日间 `#1F000000`、夜间 `#33FFFFFF` |
| 数值 | `18sp` `sans-serif-medium` 居中显示；可用时使用 `couiColorPrimaryNeutral`（日间 `#E6000000`、夜间 `#E6FFFFFF`），默认行距 |
| 间距 | 按钮与数值区间水平各 `12dp`；数值宽度按 `maximum` 的十进制位数测量 0–9 中最宽数字并重复计算，使边界变化时数值居中且宽度稳定 |
| 按压反馈 | 按下时在圆形底上叠加 `couiColorPress`（日间 `#1F000000`、夜间 `#33FFFFFF`），松开淡出 |

## 已知差异

- 原厂通过 `COUIMaskEffectDrawable` 配合阻尼比 `0.3` 的弹簧绘制按压反馈，并带焦点/悬停图层；本实现保留按压颜色、圆形范围与原厂触感代码，用 `120ms` 的线性补间驱动按压缩放，不含焦点与悬停图层。
- 原厂加号使用填充路径、减号使用矢量描边；本实现按相同端点坐标和线宽直接画圆头线段，视觉等价但不读取可替换的图标资源或 XML 属性。
- 原厂通过 `Observable` 回调向适配器同步旧值；Compose 版本为受控 API，只提交新值。

[组件源码](../../coui/src/main/java/com/itos/coui/stepper/Stepper.kt) · [Demo 示例](../../demo/src/main/java/com/itos/coui/demo/StepperSample.kt)
