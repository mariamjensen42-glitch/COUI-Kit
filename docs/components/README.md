# 组件目录

需要直接在布局中使用控件时，可从下表按场景选择。每个组件均可单独接入，也可与 Material 3、Miuix 等现有设计体系混搭，无需替换宿主的 `Scaffold`、主题或导航框架。

- 首次接入环境与依赖配置见[快速开始](../guide/getting-started.md)。
- 第三方页面容器集成方法见[宿主页面接入](../guide/secondary-pages.md)。
- 浮动材质所需的公共背景采样见[背景采样](../effects/backdrop.md)；单独调用底层绘制算法见[效果目录](../effects/README.md)。

## 页面容器与栏位

| 组件 | 定位与核心能力 | 最低版本 / 前置依赖 |
| --- | --- | --- |
| [页面容器](scaffold.md) | 可选的 `Scaffold`，统一顶栏、底栏与正文 `PaddingValues`、安全区及自动背景源 | API 31+；无需 Material 3 |
| [导航转场](predictive-back.md) | Nav3 的 AOSP 跟手缩放与 ChatGPT 水平转场预设 | API 31+；跟手预览需要系统提供手势进度 |
| [顶栏与按钮](top-app-bar.md) | `TopAppBar` 标题与操作槽位、`TopAppBarSurface` 自定义渐进模糊背景容器、可独立使用的 `TopAppBarButton` 浮动按钮 | 容器 API 31+，按钮需 API 34+ 与背景源 |
| [折叠顶栏](collapsing-app-bar.md) | `LargeTopAppBar` 大标题弧线收起、`CollapsingTopAppBar` 联动常驻搜索折叠 | 容器 API 31+；需滚动连接与 `backdrop` |
| [顶栏搜索](search.md) | `TopAppBarSearch` 顶栏搜索按钮到胶囊输入框的融合展开转场 | API 34+；需位于顶栏作用域内 |
| [常驻搜索](search-bar.md) | `SearchBar` 常驻搜索胶囊与分裂取消按钮，支持联动页面与结果层 | API 31+（API 34+ 启用浮动模糊材质）；需 `backdrop` |
| [底栏](navigation-bar.md) | `NavigationBar` 支持拖动触感、跟随翻页的选中胶囊与左右可折叠融合附件 | API 34+；需 `backdrop`（可选独立三主体 `renderer`） |
| [FAB](fab.md) | `Fab` 独立浮动操作按钮，支持主题强调色、内置配色预设与自定义形状 | API 34+；需 `backdrop`（可选独立 `standalone` `renderer`） |
| [悬浮操作栏](floating-toolbar.md) | `FloatingToolbar` 胶囊浮动操作栏，同级操作并列、按列数收放并支持反馈蒙版 | API 34+；需 `backdrop`（可选独立 `standalone` `renderer`） |

## 列表与分组

| 组件 | 定位与核心能力 |
| --- | --- |
| [卡片](card.md) | 平滑圆角容器，统一裁剪底色与叠放内容 |
| [阴影卡片](shadow-card.md) | 四边渐变投影、圆角裁剪与叠放内容 |
| [Group](group.md) | 分组卡片容器、组标题操作与说明布局 |
| [Item](item.md) | 列表行容器、文本角色与点击/选择装配 |
| [Divider](divider.md) | 分组卡片内部条目分隔线 |
| [Footer](footer.md) | 分组卡片底部辅助说明 |
| [消息角标](badge.md) | 在列表行末尾或图标上显示通知红点和未读数量 |
| [空状态](empty-state.md) | 空列表插图、标题、说明与操作，按可用高度收起插图 |
| [展开箭头](expand-arrow.md) | 行尾箭头随展开状态变形，由父行处理点击和无障碍操作 |
| [分组展开列表](expandable-list.md) | 受控多组展开、整数高度动画、反向切换和子项内容槽 |
| [侧滑操作行](swipe-reveal.md) | 受控侧滑露出行尾操作，支持反向收起、RTL 与无障碍动作 |

## 选择与输入

| 组件 | 定位与核心能力 |
| --- | --- |
| [开关](switch.md) | 二值切换、拖动吸附与加载状态 |
| [单/复选框](checkbox.md) | 单选、复选状态与切换动画 |
| [步进器](stepper.md) | 左右圆形按钮按固定步长增减有界整数，支持禁用与按压反馈 |
| [标签](tag.md) | 小型填充状态标签，支持前置/后置图标、逐角圆角与描边 |
| [滑动选择条](slider.md) | 单值与区间选择、连续调节、分段吸附和隐藏刻度 |
| [进度条](progress-bar.md) | 显示播放和缓冲进度，支持自定义轨道粗细、按压背景、播放锥光、触摸跟手光和播放位置跳转 |
| [滚动条](scrollbar.md) | 垂直滚动位置、滑块拖动和闲置淡出 |
| [字母索引](touch-index.md) | 按字符定位列表项，支持紧凑点位和浮标 |
| [水平进度条](horizontal-progress-bar.md) | 只读任务进度，按布局方向即时填充 |
| [圆形进度条](circular-progress-bar.md) | 显示 0 到 100 的任务进度，支持弹簧跟随和立即复位 |
| [加载指示器](loading-indicator.md) | 在页面或列表行内显示不定进度圆环，支持调整外径、线宽和颜色 |
| [短弧加载指示器](arc-loading-indicator.md) | 带底环的旋转短弧，提供 18 dp 与 26 dp 两种尺寸 |
| [Chip](chip.md) | 支持前置图标的操作标签，适用于搜索历史等场景 |
| [分页器](pager.md) | 水平整页滑动、松手吸附和标签跳页 |
| [分页指示器](page-indicator.md) | 独立的粘连圆点，与横向分页状态联动 |
| [自动轮播](banner.md) | 首尾循环、触摸暂停、粘连指示器与宽屏展开列表 |
| [标签栏](tab-row.md) | 文字标签、底部指示线、超宽滚动和分页联动 |
| [ChipTab](chip-tab.md) | 单选分类标签栏、横向滚动与独立图标动作 |
| [分段选择器](segmented-control.md) | 胶囊内单选滑块、不等宽标签与拖动回弹 |
| [顶部提示](top-tips.md) | 带图标的页内提示，正文较长时将操作移到下方 |
| [底部轻提示](snackbar.md) | 消息与可选操作，支持定时关闭和多行排版 |
| [图标按钮](icon-button.md) | 圆形单图标操作，支持按压缩放与拖动形变 |
| [加载按钮](loading-button.md) | 加载时禁用提交，显示带动态省略号的文字或三个圆点 |
| [进度按钮](load-progress-button.md) | 同一胶囊内显示任务进度，支持开始、暂停、继续和重试 |
| [按钮](button.md) | `Button` 胶囊操作按钮，支持文字、图标与自定义内容槽，提供主/次/透明三档、按压形变、跟手光与 API 34+ 自身背景模糊材质 |
| [验证码输入](code-input.md) | 六位数字、获取操作与倒计时 |
| [输入框](text-field.md) | `TextField` 无边框输入行、`TextFieldSelector` 前置选择器与 `UnderlinedTextField` 焦点下划线输入框 |
| [多行输入卡](card-multi-input.md) | 固定视口、长文滚动与可选字数限制反馈 |
| [消息输入栏](message-input-bar.md) | `MessageInputBar` 消息编辑、操作与底部渐变遮罩 |

## 浮层、选择器与图标

| 组件 | 定位与核心能力 |
| --- | --- |
| [菜单](menu.md) | 弹出菜单、勾选、分组与一级子菜单 |
| [弹窗](dialog.md) | 底部/居中窗口、受控操作、单选、多选、输入与加载预设 |
| [面板拖动条](sheet-drag-handle.md) | 自定义面板顶部的拖动条，带按压反馈，手势归父面板 |
| [Sheet 面板](bottom-sheet.md) | 受控入退场、拖动关闭和通用内容槽 |
| [选择器](pickers.md) | 受控整数滚轮、公历年月日滚轮、12/24 小时滚轮与月历 |
| [图标](icons.md) | `Icon` 的主题着色、尺寸与语义，以及可选的 `coui-icons` 日夜资源 |
| [圆角图片](round-image.md) | 将位图居中裁切为圆形头像或圆角缩略图 |
