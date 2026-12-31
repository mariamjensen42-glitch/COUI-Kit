# Agent Note: 多选弹窗与草稿提交

Status: implemented

## Problem

多选设置需要在同一窗口内独立切换多个选项，取消后要能丢弃草稿。列表、复选框、弹窗窗口和操作区已有公开或内部实现，预设需要统一装配和整行交互。

## Decision

[MultiChoiceDialog](../../../../coui/src/main/java/com/itos/coui/dialog/MultiChoiceDialog.kt) 通过稳定选项值和宿主传入的集合显示勾选状态。整行承担切换、键盘和无障碍语义。宿主通过操作区决定提交时机，示例在每次打开时以已保存值初始化草稿，确认时才保存。

设置样本为 `com.android.settings` 17.0.0（17000000），APK SHA-256 为 `de544baddb0e0326345bc71070724b55fe21f5d3abc87b759c93871db9e9e407`。`PreferenceDialogUtils.onDisplayOplusPreferenceDialog` 按偏好类型分发到 `COUIMultiSelectListPreferenceDialogFragment`。其 `onCreateDialog` 用 BottomAssignment 样式和 `ChoiceListAdapter` 多选分支构建窗口，适配器修改行内草稿，`onDialogClosed` 的正向结果才提交偏好。布局 `coui_select_dialog_multichoice` 将复选框设为不可点击和不可聚焦，由行处理点击。资源定义了 24 dp 水平内边距、10 dp 垂直内边距、16 dp 文本末端间距和 48 dp 最小行高，正文与说明之间隔 2 dp。

## Alternatives considered

- 直接在通用 Dialog 正文中拼装复选行，适用于完全自定义内容。独立预设可以让标题、操作区和滚动区遵循单选弹窗已有布局，并复用整行勾选语义。
- 在组件中维护初值、草稿和提交结果，可以减少调用代码。受控集合允许宿主恢复草稿、校验选择并安排提交时机，沿用现有弹窗契约。

## Consequences

窗口材质、位置及退场沿用现有弹窗实现，复选样式、文本和分隔线沿用库内组件。设置样本的具体偏好页面、触点跟随与原厂设备画面仍待核对。接入见[多选弹窗](../../../../docs/components/dialog.md#多选弹窗)。

## Existing-note audit

[单选弹窗与 USB 用途参考](2026-11-24-coui-single-choice-dialog.md) 继续记录单选分支。两种预设复用窗口、标题与操作区，分别提供单选与复选语义。
