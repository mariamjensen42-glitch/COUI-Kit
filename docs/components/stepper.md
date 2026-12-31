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
- 短按松手时提交一步。按住达到系统长按阈值时立即步进，之后每 100 毫秒重复一次。松手不额外步进，取消、父容器接管滚动或对应按钮禁用时停止。键盘和无障碍点击每次提交一步。
- `minimum`、`maximum` 沿用原厂范围 `-999..9999` 且 `maximum >= minimum`，否则抛出 `IllegalArgumentException`。外部传入越界的 `value` 仅按边界夹紧显示与步进，不回写宿主的原值；需要规范化时由宿主处理。
- `unit` 默认为 `1`，可为负数或零（零值点击不提交变化）；步进始终以传入的边界夹紧。
- `enabled = false` 时两个按钮、文字、图标与按压反馈均禁用；接近边界时仅对应方向的按钮置灰，数值保持可用文字色。
- 两个按钮具有 `Role.Button` 与“减少/增加”无障碍描述；步进时请求原厂使用的系统触感反馈代码 `308`（设备不支持时由系统忽略，不合成马达波形）。

## 原厂尺寸与状态

| 项目 | 行为 |
| --- | --- |
| 按钮 | 直径 `32dp` 的圆形底 `couiColorContainer8`，日间 `#14000000`、夜间 `#1AFFFFFF`；加号按单条闭合路径填充，减号使用 1.6dp 圆头描边，颜色使用 `couiColorPrimaryNeutral` |
| 禁用色 | 按钮图标与整体禁用时的数值使用 `couiColorDivider`，日间 `#1F000000`、夜间 `#33FFFFFF` |
| 数值 | `18sp` `sans-serif-medium` 居中显示；可用时使用 `couiColorPrimaryNeutral`（日间 `#E6000000`、夜间 `#E6FFFFFF`），默认行距 |
| 间距 | 按钮与数值区间水平各 `12dp`；数值宽度按 `maximum` 的十进制位数测量 0–9 中最宽数字并重复计算，使边界变化时数值居中且宽度稳定 |
| 按压反馈 | 按下时在圆形底上叠加 `couiColorPress`（日间 `#1F000000`、夜间 `#33FFFFFF`），松开淡出 |

加减号按手机管家默认样式的 `coui_stepper_plus`、`coui_stepper_minus` 选择器切换颜色。加号一次填充，禁用时交点不会重复叠色。按钮按下时围绕中心缩放。按压和悬停复用[状态遮罩](../../coui/src/main/java/com/itos/coui/effect/CouiStateMask.kt)，短按释放时保留最低按压进度。

在示例中调大步长，分别点到 0 和 20，检查对应方向的图标置灰，再切换整体启用状态检查数字颜色。按住按钮后纵向滑动列表，检查取消时是否误提交。

## 已知差异

- 尚未移植原厂独立的焦点图层。图标采用固定路径，不读取宿主 XML 的替换资源。
- 原厂通过 `Observable` 回调向适配器同步旧值；Compose 版本为受控 API，只提交新值。

[组件源码](../../coui/src/main/java/com/itos/coui/stepper/Stepper.kt) · [Demo 示例](../../demo/src/main/java/com/itos/coui/demo/StepperSample.kt)
