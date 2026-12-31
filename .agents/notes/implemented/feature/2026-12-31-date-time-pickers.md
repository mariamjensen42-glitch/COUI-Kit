# Agent Note: 日期与时间滚轮公开契约

Status: implemented

## Problem

表单、预约、闹钟反复装配相同的日期或时间列。月历日期编辑器已有日期边界和月长处理，独立页面需要同一逻辑。

## Decision

公开 [DatePicker](../../../../coui/src/main/java/com/itos/coui/picker/DatePicker.kt) 与 [TimePicker](../../../../coui/src/main/java/com/itos/coui/picker/TimePicker.kt)。月历复用 DatePicker，继续传入原有配色和文案。两个入口复用受控 WheelPicker 的输入、动画和语义。宿主保存已接受的 LocalDate 或 LocalTime，弹窗保存草稿。

日期使用闭区间，年月调整在目标月内夹紧，并按下限或上限继续夹紧。时间用当前地区排列时段，保留独立的分钟滚动，双向经过 11 和 12 时切换时段。支持系统小时制与显式模式覆盖。

## Evidence

手机管家 17.3.13 的 COUIDatePicker 在构造时按地区模板重排年月日，日期边界更新卷轴范围，日期、月份、年份长按间隔分别为 100、200、100 毫秒。COUITimePicker 使用日期、小时、分钟和时段四列，24 小时制隐藏时段列，分钟独立循环。其进入 12 点会翻转时段，Compose 接口同时覆盖反向经过 12 点的操作。当次核对限于控件源码和缺口清单已有布局证据，原厂实际页面主题及设备画面未复核。

## Existing-note audit

[受控滚轮与月历选择器](2026-11-01-coui-pickers.md) 保留滚轮和月历决策。其组合预设仅在 Demo 提供的范围决定由本篇部分接替。[Modifier 与 Picker 布局](../architecture/2026-11-02-modifier-contracts-and-picker-layout.md) 部分重叠，沿用根 Modifier 与选择线的职责。活跃提案和已拒绝说明中未发现重复决定。

## Alternatives considered

继续用 Demo 作为可复制样例可以少维护公共 API。目前表单和闹钟已共享时间选择，月历和独立日期也需要相同边界，公开受控入口让这些行为集中维护。

## Consequences

调用方可以直接使用年月日或时间滚轮，主题、确认与业务状态留给宿主。原厂日期加时间联合列、可忽略年份、限时规则和输入框编辑各自需要独立证据。公开参数和例子见[选择器](../../../../docs/components/pickers.md)。
