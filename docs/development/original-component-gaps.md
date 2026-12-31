# 原厂 COUI 组件缺口清单

本次按原厂类反查 [COUI-Kit 公开组件](../components/README.md)、[基础效果](../effects/README.md) 和 Demo。独立分页指示器和侧滑操作行已覆盖常用分支。侧边导航轨、侧边导航栏和双窗格布局仍缺公开入口。

共归并 **55 组**，其中 **13 组缺独立入口**、**33 组部分覆盖**、**1 组已有独立入口**、**5 组待核**、**3 组排除**。另有 [待核项核销](#待核项核销) 记录已查清职责的宿主耦合类。同族变体合并计数，待核项不计入确认缺口。

## 样本和口径

| 代号 | 应用与包名 | 版本 | DEX 文件 | 全部类 | 名称不含 $ 的类 |
| --- | --- | --- | ---: | ---: | ---: |
| P | 手机管家 `com.coloros.phonemanager` | 17.3.13 (17003013) | 9 | 2082 | 1112 |
| W | 天气 `com.coloros.weather2` | 17.9.4 (17009004) | 5 | 1782 | 578 |
| A | 账号 `com.oplus.account` | EXP_10.01.002_94362b2 (1001002) | 2 | 1038 | 393 |
| I | 安装器 `com.android.packageinstaller` | 17.0.1 (17000001) | 1 | 0 | 0 |

从四份 apktool 导出的所有 DEX 的 `class_defs` 提取 `com.coui.*`，按完整类名去重得到 3,303 条，去掉名称含 `$` 的内部类和合成类等后保留 1,343 条。P 与本地 `coui_classes.txt` 双向差集均为空。安装器零命中只表示未发现这个包名前缀。附录覆盖上述样本，无法代表未取得的厂商 SDK、其他应用、被裁剪或改包的组件。

- **缺** 表示未发现对应的公开专用入口。**部分** 表示有相关原语、组合、Demo 或部分变体。**待核** 表示职责、分支或是否应独立公开仍不明确。
- 类名后标记样本代号。**J** 表示手机管家 JADX 导出中有同包同名 Java 文件，**L** 表示至少一份样本的布局 XML 中出现完整类名。没有 J 时仅按 DEX 或资源列候选，功能名称为初判。布局可能是库自带模板，不能证明实际页面启用了该分支。
- 同名类跨版本可能不同。此表用于筛选移植目标，未逐项验证设备画面、原厂调用链或交互一致性。立项前按[复刻指南](replication-guide.md)固定应用和页面。
- 下拉刷新、上拉加载、骨架屏、双端范围滑块等通用需求未在这些样本中定位到明确的专用入口，暂不计入。Preference 行仅比较界面预设，偏好存储和业务逻辑仍归宿主。


## 列表、轮播与滚动

| 状态 | 组件族 | 原厂类及证据 | 库内对照 |
| --- | --- | --- | --- |
| 部分 | [自动轮播](#轮播分支核对) | `COUIBanner` PA·J·L | [Banner](../components/banner.md) 提供普通与展开模式，展开列表滚动物理有差异 |
| 部分 | 分页指示器 | `COUIPageIndicator` PWA·J·L<br>`COUIPageIndicator2` PWA·J·L<br>`COUIPageIndicatorKit` PWA·J·L | [PageIndicator](../components/page-indicator.md) 复用 Kit 到达端绘制，其余两种变体仍待核对 |
| 部分 | 侧滑菜单与删除动画 | `COUISlideView` P·J<br>`COUISlideMenuItem` P·J<br>`COUISlideDeleteAnimation` P·J<br>`COUISlideCollapseAnimation` P·J | [SwipeReveal](../components/swipe-reveal.md) 提供普通操作区。快速删除和离场收缩仍缺通用入口 |
| 部分 | [分组展开列表](#分组展开列表分支核对) | `COUIExpandableListView` P·J<br>`COUIExpandableRecyclerView` P·J·L | [ExpandableList](../components/expandable-list.md) 对应 ListView 分支。清理建议页的 RecyclerView 分支仍独立 |
| 部分 | [字母触摸索引](#字母触摸索引分支核对) | `COUITouchSearchView` A·L | [TouchIndex](../components/touch-index.md) 对应地区选择页的字符索引和主浮标。次级窗口与逐项禁用待补 |
| 缺 | 弹簧联动网格 | `COUIGridSpringChain` P·J<br>`COUIGridSpringChainItem` P·J<br>`COUIGridSpringChainScrollView` P·J | 现有回弹作用于滚动边界，缺网格子项联动 |
| 排除 | 前景列表与触控列表 | `COUIForegroundListView` PWA·J·L<br>`COUITouchListView` PWA·J·L<br>`COUITouchRecyclerView` PWA·J·L | 菜单内部宿主与触控动效容器，不作为独立公开入口，见[待核项核销](#待核项核销) |

## 导航、栏位与自适应

| 状态 | 组件族 | 原厂类及证据 | 库内对照 |
| --- | --- | --- | --- |
| 缺 | 侧边导航轨 | `COUINavigationRailView` P·J | NavigationBar 仅覆盖底栏 |
| 缺 | 侧边导航栏 | `COUISideNavigationBar` P·J | 缺独立侧栏入口 |
| 缺 | 双窗格及列表详情布局 | `COUISidePaneLayout` P·J<br>`COUIListDetailView` PWA·J | Scaffold 未提供双栏切换和分栏布局 |
| 部分 | 响应式栅格与百分比宽度 | `COUIGridLayout` PWA·J<br>`COUIPercentWidthConstraintLayout` PWA·J·L<br>`COUIPercentWidthFrameLayout` PWA·J·L<br>`COUIPercentWidthLinearLayout` PWA·J·L<br>`COUIPercentWidthRelativeLayout` PWA·J·L<br>`COUIPercentWidthListView` PWA·J·L<br>`COUIPercentWidthRecyclerView` PWA·J·L | CouiLayoutGrid 为内部计算，缺通用公开布局 |
| 部分 | 底部编辑工具栏 | `COUIBottomFloatingEditToolbar` PWA·J·L | FloatingToolbar 可承载编辑动作，需核对编辑栏专属布局和菜单 |
| 部分 | 搜索与标签栏组合 | `COUIPercentTabWithSearchView` PA·J | 已有 TabRow 和 SearchBar，缺一体布局 |
| 排除 | 用户信息与关注顶栏 | `COUIUserInfoToolbar` PWA·J<br>`COUIUserFollowView` PWA·J | 关注状态业务顶栏，不是通用 COUI 原语，见[待核项核销](#待核项核销) |
| 部分 | 折叠感知工具栏 | `COUICollapsingPerceptionToolbarLayout` PWA·J | 仅上报 0/1/2 折叠状态，无独立折叠算法；`CouiCollapsingAppBarState.collapsedFraction` 覆盖，见[待核项核销](#待核项核销) |
| 缺 | 传统放大项底栏 | `COUINavigationView` PA·J·L<br>`BottomNavigationView` PA·J | 原厂是最多 10 项、支持放大项与弹窗屏障的传统底栏，不是侧栏；`NavigationBar` 是胶囊浮层底栏，见[待核项核销](#待核项核销) |

## 输入、选择与文本

| 状态 | 组件族 | 原厂类及证据 | 库内对照 |
| --- | --- | --- | --- |
| 缺 | 可编辑标签组 | `COUIChipGroup` PW·J·L<br>`COUIChipGroupEditText` PW·J | Chip 和 ChipTabRow 未提供标签编辑容器 |
| 部分 | 可勾选布局与组 | `CheckableLayout` PWA·J·L<br>`COUICheckableGroup` W | Item 支持选择，缺独立组控件 |
| 部分 | [单项和多项卡片输入](#多行卡片输入分支核对) | `COUICardSingleInputView` PA·J·L<br>`COUICardMultiInputView` PA·J·L | [CardMultiInput](../components/card-multi-input.md) 提供多行卡，单项卡片仍由 Card 与 TextField 组合 |
| 部分 | 密码显隐控件 | `COUICheckBoxPwd` PWA·J·L | 输入框可放尾部操作，缺密码专用预设 |
| 缺 | 锁屏密码输入 | `COUILockScreenPwdInputLayout` PA·J<br>`COUILockScreenPwdInputView` PWA·J·L | CodeInput 面向验证码，未覆盖锁屏密码交互 |
| 部分 | 滚动输入与错误辅助 | `COUIScrolledEditText` PWA·J<br>`COUIErrorEditTextHelper` W | `COUIScrolledEditText` 仅做多行触摸拦截，无错误反馈；`COUIErrorEditTextHelper` 待 W 样本，见[待核项核销](#待核项核销) |
| 缺 | 跑马灯文本 | `COUIMarqueeTextView` PWA·J·L | 未提供专用滚动文本 |
| 部分 | 可点击文本片段 | `COUIClickableSpan` W | 可借助 Compose 文本标注，缺独立 COUI 预设 |
| 缺 | 竖向滑动条 | `COUIVerticalSeekBar` P·J | Slider 只有横向入口 |
| 缺 | 图标滑动条 | `COUIIconSeekBar` PA·J | 缺配套图标滑动控件 |
| 部分 | 公历日期滚轮 | `COUIDatePicker` PA·J·L | [DatePicker](../components/pickers.md#公历日期滚轮datepicker) 公开年月日滚轮并供 CalendarPicker 共用，原厂可忽略年份与内联编辑分支待核 |
| 缺 | 农历日期选择 | `COUILunarDatePicker` PA·J | CalendarPicker 仅公历 |
| 部分 | 时间选择 | `COUITimePicker` PA·J<br>`COUITimeLimitPicker` PWA·J·L | [TimePicker](../components/pickers.md#时间滚轮timepicker) 公开 12/24 小时时间滚轮，原厂日期联动及 TimeLimitPicker 限时规则待核 |

## 弹窗、面板与声明

| 状态 | 组件族 | 原厂类及证据 | 库内对照 |
| --- | --- | --- | --- |
| 部分 | 列表式底部面板 | `COUIListBottomSheetDialog` PWA·J<br>`COUIBottomSheetChoiceListAdapter` PWA·J | BottomSheet 可放列表，缺选择列表预设 |
| 部分 | 多选偏好弹窗 | `COUIMultiSelectListPreference` PWA·J<br>`COUIMultiSelectListPreferenceDialogFragment` W | [MultiChoiceDialog](../components/dialog.md#多选弹窗) 提供受控多选。设置样本的具体偏好页面和触点跟随分支未验证 |
| 待核 | 安全提示和旋转弹窗 | `COUISecurityAlertDialogBuilder` W<br>`COUIRotatingDialogBuilder` W | 通用 Dialog 已有，专用行为待查 |
| 待核 | 选择菜单 | `COUIClickSelectMenu` W | Menu 已支持勾选，需确认专用选择协议 |
| 缺 | 完整页面声明 | `COUIFullPageStatement` PWA·J·L<br>`COUICheckBoxItemView` PA·J | 缺声明正文、同意项和操作区组合 |
| 缺 | 用户与单项声明弹窗 | `COUIUserStatementDialog` PW·J<br>`COUIIndividualStatementDialog` P·J | 缺专用声明流程，正文和同意结果由宿主管理 |
| 部分 | 引导面板 | `COUIGuideLayoutContentView` PA·J<br>`COUIGuideBehavior` PWA·J | 已有 BottomSheet，缺引导布局预设 |

## 反馈、进度与动效

| 状态 | 组件族 | 原厂类及证据 | 库内对照 |
| --- | --- | --- | --- |
| 部分 | [安装和下载进度操作](#安装与下载进度按钮分支核对) | `COUIInstallLoadProgress` PWA·J·L<br>`COUILoadProgress` PWA·J | [LoadProgressButton](../components/load-progress-button.md) 提供大号胶囊分支。小号文本按钮和圆形图标分支待移植 |
| 部分 | 带提示的复合进度 | `COUICompProgressIndicator` PWA·J·L | LoadingIndicator 缺加载类型与提示文字组合 |
| 部分 | Lottie 加载视图 | `COUILottieLoadingView` PA·J·L | [LoadingIndicator](../../coui/src/main/java/com/itos/coui/progressbar/LoadingIndicator.kt) 对齐 `coui_rotating_loading.json` 圆环几何与 1267ms 动画；缺 `EffectiveAnimationView` 资源注入与宽高样式入口，见[加载圆环核对](#加载圆环核对) |
| 已有入口 | 短弧加载指示器 | `COUILoadingView` PWA·J·L | [ArcLoadingIndicator](../components/arc-loading-indicator.md) 提供两档尺寸与 1 秒旋转短弧，见[加载圆环核对](#加载圆环核对) |
| 部分 | 空状态动画 | `EmptyStateAnimView` PA·J·L | EmptyState 支持插图，需核对动画装配 |
| 待核 | 完成状态视图 | `COUICompleteStateView` A | 仅作为候选，需查完成态含义 |
| 部分 | 通知型和自定义轻提示 | `COUINotificationSnackBar` PWA·J·L<br>`COUICustomSnackBar` PA·J | 已有 Snackbar，缺独立变体入口 |
| 部分 | 跑马灯与自定义顶部提示 | `COUIMarqueeTopTips` PWA·J·L<br>`COUICustomTopTips` PWA·J | TopTips 支持长文换行，未提供滚动预设 |
| 排除 | 搜索提示动画 | `COUIHintAnimationLayout` PWA·J·L | 绑定搜索框 `EditText` 的提示轮播，与搜索框展开无关，见[待核项核销](#待核项核销) |
| 部分 | 旋转视图 | `COUIRotateView` P·J·L | [ExpandArrow](../components/expand-arrow.md) 对应 `supportRotateType=0` 的矢量形变分支；`supportRotateType=1` 的整视图 180° 旋转分支未覆盖 |
| 待核 | 全屏扫描视图 | `COUIFullscreenScanView` A<br>`FinderView` A<br>`RotateLottieAnimationView` A·L | 先核对扫描框、动效和宿主业务边界 |

## 操作与设置预设

| 状态 | 组件族 | 原厂类及证据 | 库内对照 |
| --- | --- | --- | --- |
| 部分 | 按钮组布局 | `COUIButtonLayout` PWA·J·L<br>`COUIButtonBarLayout` PWA·J·L | Button 和 Dialog 已有，缺独立按钮排布容器 |
| 待核 | 浮动按钮标签与子项 | `COUIFloatingButtonItem` W<br>`COUIFloatingButtonLabel` W | 已有 Fab，需确认是否存在独立展开菜单路径 |
| 部分 | 卡片入口与说明 | `COUICardButtonPreference` PWA·J<br>`COUICardEntrancePreference` PWA·J<br>`COUICardInstructionPreference` PWA·J | Group、Card 和 Item 可组合 |
| 部分 | 推荐项、应用信息与页头页尾 | `COUIRecommendedPreference` PWA·J<br>`COUIAppInfoPreference` WA<br>`COUIPagerHeaderPreference` PWA·J<br>`COUIPagerFooterPreference` PWA·J<br>`COUIBottomPreference` PWA·J | 已有通用行和 Footer，缺专用预设 |
| 部分 | 跳转、菜单、列表与滑动选择项 | `COUIJumpPreference` PWA·J<br>`COUIMenuPreference` PWA·J<br>`COUIListPreference` PWA·J<br>`COUISlideSelectPreference` PWA·J<br>`COUIActivityDialogPreference` PWA·J | 已有 Item、Menu 和 Dialog |
| 部分 | 切换、勾选与标记项 | `COUISwitchPreference` PWA·J<br>`COUISwitchLoadingPreference` PWA·J<br>`COUISwitchWithDividerPreference` PWA·J<br>`COUICheckBoxPreference` PWA·J<br>`COUICheckBoxWithDividerPreference` PWA·J<br>`COUIMarkPreference` PWA·J<br>`COUIMarkWithDividerPreference` PWA·J<br>`COUIStatusSwitchingPreference` PWA·J | 已有选择原语，缺整行偏好预设 |
| 部分 | 输入、步进和按钮项 | `COUIInputPreference` PWA·J<br>`COUIEditTextPreference` PWA·J<br>`COUIStepperPreference` PWA·J<br>`COUIButtonPreference` PWA·J<br>`COUISpannablePreference` PWA·J | 已有输入和步进原语，缺专用偏好项 |
| 部分 | 加载分类与安装进度项 | `COUILoadingPreferenceCategory` PWA·J<br>`COUILoadInstallProgressPreference` PWA·J<br>`COUICheckBoxPreferenceCategory` PWA·J | 现有 Group 无这些专用预设 |

## 分组展开列表分支核对

手机管家 17.3.13（17003013）有两条独立实现。查找布局时要追踪子类，直接搜索基类全名会漏掉照片清理页。

| 核对点 | 源码入口与实际行为 |
| --- | --- |
| 页面装配 | `clear.photoclear.PhotoDetailListActivity` 按分支加载 `clear_photo_detail_list.xml` 或 `clear_photo_detail_list_screenshot.xml`。两者的 `photo_image_list_view` 都是 `SecurityExpandableListView → BaseExpandListView → COUIExpandableListView`，高度填满父容器，关闭状态保存、系统组指示器和分隔线。 |
| 初始展开 | Activity 先处理最多两组，再每批处理最多两组。`h0` 跳过已展开组，调用继承的双参数 `expandGroup(group, false)`，绕过 COUI 的单参数动画入口。 |
| 组头操作 | `photoclear/i.java` 的组点击监听返回 true，消费默认切换。`photoclear/w.java` 的组内选择控件调用 `selectGroup` 切换整组选中状态。选择和展开是两个独立动作。 |
| 控件动画 | `com.coui.appcompat.expandable.COUIExpandableListView` 的单参数 `expandGroup` 和 `collapseGroup` 路径使用临时子视图承载内容，按整数高度逐帧更新。内部动画器设置 400 ms，`animation/e.java` 的移动曲线控制点为 (0.3, 0) 和 (0.1, 1)。视口边界可使动画提前结束。`COUIExpandableListView$a.onGroupClick` 在外部监听未消费点击时先调用 `playSoundEffect(SoundEffectConstants.CLICK)` 再折叠/展开；`COUIExpandableListView$f` 的占位子项类型为 `Int.MIN_VALUE`，`isLastChild` 恒为 true。 |
| 另一实现 | `clear_advice_layout.xml` 和 `clear_deep_type_layout.xml` 直接使用 `COUIExpandableRecyclerView`，由 `ExpandableRecyclerConnector` 管理分组。不能将其回调与动画分支套用到 ListView。 |

### ListView 移植对照

- [ExpandableList](../../coui/src/main/java/com/itos/coui/expandable/ExpandableList.kt) 使用稳定组键与受控展开集合。原厂 DEX 中组点击监听返回 true 时消费，返回 false 时继续默认切换。宿主可在回调中保留原集合以拦截切换。首次传入展开集合直接显示，业务分批加载和整组选择由宿主控制。
- [ExpandableHost](../../coui/src/main/java/com/itos/coui/expandable/ExpandableHost.kt) 使用平台分组位置映射。末个可见组头抵达列表下边界时，调用双参数展开并定位末子项。其他可见组以一行临时内容播放动画，收起结束才调用平台折叠。反向时取消旧监听，从记录的整数高度重新播放 400 ms。首帧之后才检查离屏、触底和末组边界。原生组点击回调（键盘与无障碍）播放 `SoundEffectConstants.CLICK` 与 `$a` 对齐；触摸路径由 Compose 1.13 的 `Modifier.clickable` 自动播放系统点击音，不重复触发。
- [AnimationStrip](../../coui/src/main/java/com/itos/coui/expandable/AnimationStrip.kt) 以固定宽度和自然高度依次测量子项，展开超过列表底坐标两倍、收起超过一倍时停止，保留越界的整项。原厂缓存离屏 View 并手动绘制，这里由 Compose 子组合和不可交互的裁剪容器承载。[ExpandableHost](../../coui/src/main/java/com/itos/coui/expandable/ExpandableHost.kt) 恢复平台列表默认关闭的 `clipChildren`，让临时行与常规行按列表视口裁剪，不会越出宿主卡片。组头反馈交给 Compose，箭头由调用方选择，原生默认箭头和分隔线关闭。

照片清理页可核对初始展开和选择行为。尚未定位启用单参数收放动画的原厂业务页，不能由该页面推断动画中间帧一致。

## 轮播分支核对

核对范围为手机管家 17.3.13（17003013）。账号样本只确认包含同名类。库内普通模式以控件源码为依据，手机管家弹窗仅用于核对展开模式。

### 实际弹窗

`com.oplus.phonemanager.common.toptipscard` 下的 `CardClearManager`、`CardClearWidgetManager` 和 `CardComposeWidgetManager` 都加载 `dialog_shelf_layout.xml`，查找 `banner` 后绑定 `COUICardAdapter`。各分支传入的 `listOf(1)` 至 `listOf(4)` 都只有一项，数字是卡片类型。适配器的展开视图加载 `item_cardview.xml`。

- 布局指定 `couiBannerType="expand"`、`couiAutoLoop="false"`、`couiPageMargin="0.0dp"`。`attrs.xml` 将 expand 映射到 1。`COUIBanner.b()` 隐藏 ViewPager2 与指示器，`setBannerAdapter` 将数据交给横向 `COUIBannerRecyclerView` 后返回。
- 展开列表左右各留 24 dp，不裁剪内边距，使用宽 8 dp 的透明装饰资源 `coui_item_decoration_8dp`。横向对齐参数为 1，启用原生过度滚动，滑动摩擦系数为系统值的 2.5 倍。普通模式的页边距不控制此列表。

### 普通模式的源码行为

以下来自 `com.coui.appcompat.banner` 的普通模式分支，尚未定位到开启自动播放的多卡业务页。

| 核对点 | 生效条件与行为 | 逆向入口 |
| --- | --- | --- |
| 模式 | normal 为 0。带 XML 属性构造时，屏宽达到 600 dp 强制展开。配置变化到宽屏时切换到展开，回到窄屏时恢复保存的类型。 | `COUIBanner` 构造器、`onConfigurationChanged` |
| 调度 | 默认开启。挂载且为普通模式时先移除旧任务，再延迟 `间隔秒数 × 1000 + 动画毫秒数`。默认首次等待 5,950 ms。任务发起翻页后立即安排下一次，未等待动画结束。 | `onAttachedToWindow`、`h()`、内部 Runnable |
| 触摸 | DOWN 移除待执行任务。UP 或 CANCEL 在仍开启且为普通模式时重新等待完整周期，包括轻触未拖动和父容器接管。这里没有取消已启动动画的调用。 | `dispatchTouchEvent` |
| 循环 | N 个真实项对应 N+2 个位置，默认从位置 1 开始。位置 0 映射到末项，N+1 映射到首项。滚动空闲时分别无动画跳回 N 和 1。 | `adapter/a.java`、`banner/b.java`、`banner/a.java` |
| 几何 | 默认左右预览宽均为 0，页边距默认 24 dp。每侧内边距为对应预览宽加页边距。页面平移量为页边距乘相对位置，横向 RTL 取反。 | `COUIBanner.f/g`、`l6/a.java` |
| 自动翻页 | 距离为视口宽减两倍页边距再减左右预览宽。通过 ViewPager2 模拟拖动，按帧提交上次位移减当前位移，结束时释放。默认 950 ms，贝塞尔控制点为 (0.2, 0) 和 (0.1, 1)。已在模拟拖动时跳过本次启动。 | `COUIBanner.e()`、`q7/c.java`、`q7/b.java` |
| 指示器 | `coui_banner_content_layout.xml` 使用底部居中的 `COUIPageIndicatorKit`，底距 10 dp。点数取真实项数，初始位置为 0。默认点径 6 dp、单侧间距 3 dp，步距按取整后的点径加两倍间距计算。模拟拖动时将拖动状态 1 转成安定状态 2 交给指示器。 | `banner/a.java`、`COUIPageIndicatorKit`、`values/dimens.xml` |

### 与现有实现的差异

- [PagedBanner](../../coui/src/main/java/com/itos/coui/banner/PagedBanner.kt) 使用 AndroidX ViewPager2 1.1.0。原包版本标记为 1.1.0-beta02。释放时仅移除本实例的回调，避免影响同线程其他组件。
- [BannerDots](../../coui/src/main/java/com/itos/coui/banner/BannerDots.kt) 按 `dispatchDraw` 的顺序绘制底点、轨迹、到达点和连接路径。距离达到 2.95 倍半径时断开，2.8 倍半径处切换控制点公式。选中后延迟 100 ms 收尾，首尾互跳时长为零，其余为 240 ms。原厂计算的离开端路径未参与绘制。
- [ExpandedBanner](../../coui/src/main/java/com/itos/coui/banner/ExpandedBanner.kt) 对照 `COUIRecyclerView`、`x6/a.java` 和 `x6/e.java`，采用 RecyclerView 1.4.0 与公开 OverScroller。保留摩擦系数、起始边定位和末项完整露出时停止校正的规则。公开滚动物理与原厂自定义滚动器的逐帧取整、边缘反馈和触摸打断可能不同。

[Pager](../components/pager.md) 的松手目标限制在真实页范围内。直接定时调用 `animateToTab` 无法复现首尾占位页、空闲回跳或逐帧模拟拖动。后续验收应分别覆盖单卡展开、普通模式首轮计时、轻触与取消、动画中接触、首尾双向跨页、RTL、跨 600 dp 切换与重新挂载。空数据、单项自动播放和指示器粘连动画仍需结合开启轮播的实际页面验证。

### 独立指示器

[`PageIndicator`](../components/page-indicator.md) 从 Compose `PagerState` 读取当前位置。滚动中将 `currentPage + currentPageOffsetFraction` 换算成整页与正向偏移，进入静止时通过同一绘制器收束。该时序由 Compose 状态决定，原厂 `onPageSelected` 可以早于静止事件。库内 Banner 仍由 ViewPager2 监听器驱动，保留首尾占位特例和原有默认颜色。

## 侧滑操作行核对

手机管家 17.3.13 的 `DeleteColorSlideView` 构造时关闭默认删除项，加入 62 dp 的忽略图标项。现有样本未定位该子类的实际页面消费者，因此仅以控件及子类源码为依据。

- `COUISlideView.onTouchEvent` 在快速删除关闭且允许滑动时，按物理 X 速度 ±1000 px/s 或操作区半宽决定停靠。常规释放经 `animationScrollTo` 使用刚度 200、阻尼比 1 的弹簧。
- [SwipeReveal](../components/swipe-reveal.md) 以 Compose 水平触摸阈值接管输入，速度和位移换算到逻辑方向，结束时由宿主确定展开状态。取消返回宿主当前状态。菜单宽度与内容由调用方指定。原厂滚动阻尼、长拉删除和后续高度收缩仍在本实现覆盖范围之外。

## 字母触摸索引分支核对

A 的 `classes2.dex` 中，`SelectCountryPanelFragment.initView` 加载 `ac_layout_panel_country_select.xml`。地区列表与索引条在同一容器叠放，索引条宽 22 dp，位于逻辑尾侧，离尾侧 7 dp，上下外边距分别为 25 和 42 dp。

| 核对点 | 账号地区面板的生效路径 |
| --- | --- |
| 按键来源 | `initViews` 从 `normal_touchsearch_keys` 取首个收藏项、A 到 Z 和末尾井号，逐个标为启用并传入控件。基础样式的首项采用收藏图形。列表加载时索引隐藏，绑定适配器后且搜索未获焦时才允许显示。 |
| 命中与定位 | `COUITouchSearchView.j` 根据纵坐标查找普通按键或压缩组内字符，并在同一手势内过滤重复字符。控件回调字符，`SelectCountryPanelFragment.onKey` 用字符查 `indexMap`，命中后让相应列表项以顶部偏移 0 定位。无匹配项时保留原位置。 |
| 浮标窗口 | 主浮标从选中按键的窗口坐标定位，RTL 镜像到索引的另一侧。浮标显示和退出使用独立动画。抬起或取消后，次级窗口未显示时延迟 1 秒安排结束。列表交互与搜索焦点变化另有主动关闭路径。 |
| 紧凑与无障碍 | 可用高度低于完整按键所需高度时，`r()` 构造压缩组，`f()` 将组内触点映射回真实按键。原厂用虚拟节点为索引条提供分项语义和操作。 |

常规和紧凑布局共享同一真实字符序列。[TouchIndexLayout](../../coui/src/main/java/com/itos/coui/touchindex/TouchIndexLayout.kt) 对照 `g/h/r` 的高度档位和 `f` 的组内分段。处理宿主自定义字符数时，按实际余数分配组内字符，防止点位溢出可用高度。高度低于最小档位时隐藏索引。主浮标采用 48 dp 圆形，沿选中项定位，显示 350 ms、退出 300 ms，退出前等待 1 秒。等尺寸收藏星形和浮标阴影采用平台绘制。原厂的速度感应线性马达和次级名称窗口在此移植中没有对应入口。紧凑跨组命中、RTL 坐标和读屏节点仍需设备验收。

## 安装与下载进度按钮分支核对

P 的 `DustCleanActivity` 加载 `activity_dust_clean.xml`。底部控件继承链为 `MyCOUIInstallLoadProgress` → `COUIInstallLoadProgress` → `COUILoadProgress`。布局选用 `InstallDownloadLarge`，`couiStyle=bigRoundButton` 对应分支 1，明确传入 296 × 44 dp。自绘标签使用 14 sp 的 `sans-serif-medium`，文字缩放分档由控件的字号策略决定。

| 核对点 | 原厂路径与生效条件 |
| --- | --- |
| 初始与进度 | `initView` 初始化状态 0、清灰开始文案和上限 10,000。进入播放时控件为状态 1，任务进度观察者更新百分比文字，并将百分数乘以 100 后截取整数交给控件。 |
| 点击锁定 | `MyCOUIInstallLoadProgress` 在播放期间用 `setCanPerformClick(false)` 拦截状态请求与点击，继承的按压仍可运行。通话期间的可用性另外由 Activity 设置。 |
| 通用状态 | `COUILoadProgress.performClick` 先切换状态再调用平台点击入口。状态 0、2、3 请求进入 1，状态 1 请求进入 2。Activity 的回调可以根据业务状态回退。 |
| 填充与文字 | 分支 1 的状态 0、3 用主色铺满。状态 1、2 先画次色，再按可视进度以整数像素裁剪主色层；标签先按主色完整绘制，再在进度裁剪中绘制白色标签。RTL 使用右侧裁剪路径。 |
| 按压与弹簧 | 大号按下在 200 ms 内将横纵各边缩进到对应尺寸的 5%，字号缩到 92%，HSL 亮度降到 80%。抬手或取消用 340 ms 回弹，边界内抬手才触发点击。两段使用 `(0.3, 0, 0.1, 1)`。进度以 COUI 弹簧的 1 秒响应周期、阻尼比 1 更新，动画中改目标保留速度。 |

[LoadProgressButton](../components/load-progress-button.md) 采用受控状态请求并复用本库弹簧。原厂 `w6.a.b()` 检查厂商系统版本和圆角动画配置。返回 1 时绘制厂商平滑轮廓，其他分支调用 `COUIShapePath`。移植复用库内同一三段贝塞尔轮廓，半径为绘制高度的一半减 0.5 dp。文字按原厂两次宽度检查截断，无中日韩统一表意文字时优先保留整词，省略符为三个点。按压中断、字体缩放、弹簧收尾和 RTL 仍需设备对照。

三份样本的 `coui_preference_load_progress.xml` 都声明小号文本分支。W 另有小圆形样式声明，现有样本未定位两者的实际业务页及动态覆盖；这两个分支与底图型按钮均待核对。

## 多行卡片输入分支核对

P 的 `FalseReportFeedbackActivity` 加载 `activity_false_report_feedback.xml`，其中多行输入卡关闭控件自带的计数器。原厂已确认有以下两层配置：

| 位置 | 生效行为 |
| --- | --- |
| `COUICardMultiInputView` 与 `coui_multi_input_card_view.xml` | 基础输入容器高 152 dp，编辑器从控件左右各缩进 32 dp，卡片绘制从两侧各缩进 16 dp。内部 `COUIEditText` 采用 `Widget.COUI.MultiInput`，15 sp、1.1 倍行距、上内边距 13 dp、无底线。构造器和文本观察者 `edittext/a.java` 在空态使用三行省略，有内容时使用五行且关闭省略。 |
| `FalseReportFeedbackActivity.setupForm` / `updateInputHeight` | Activity 为编辑器安装 `InputFilter.LengthFilter(300)`，刷新外部计数器和提交按钮，并将输入提示设为当前主题次要标签色。Activity 改写容器高，按五个文本行高、上传说明高度与图片区域额外留白计算，上传区域有图时的留白为 134 dp，无图时为 55 dp。 |
| `COUICardMultiInputView.l` / `c.afterTextChanged` | 独立计数器仅在宿主启用且上限大于 0 时挂入。该分支按 UTF-16 长度计数，在达到上限时启动 250 ms 计数颜色过渡，并计划在 1 秒后恢复。误报页走自己的计数与过滤路径。 |
| `COUICardMultiInputView.onInterceptTouchEvent` | 文本行高总和超过内容区高度、按下点处于输入区时，调用 `requestDisallowInterceptTouchEvent(true)`。需用长文验证与父滚动的交接。 |

[CardMultiInput](../components/card-multi-input.md) 复用 [Card](../components/card.md) 轮廓和 [TextField](../components/text-field.md) 的输入配色，用平台编辑器保留原厂的固定视口、行距乘数、选区与输入法行为。计数变化使用平台 `ArgbEvaluator`，底部预留量取实际测量的计数高度。原厂形状另有系统扩展分支，移植使用库内平滑圆角；文本截断保护 UTF-16 代理对，卡片留白在完成点击时聚焦。上传区、外部计数、提交状态和页面高度覆盖由宿主配置。长文触摸交接、RTL、读屏和输入法仍待设备对照。

## 旋转视图分支核对

`com.coui.appcompat.rotateview.COUIRotateView` 继承 `AppCompatImageView`，由 `supportRotateType` 决定两条互不相同的分支，不能凭类名把它等同于箭头形变。

| 分支 | 原厂源码行为 |
| --- | --- |
| `supportRotateType=0`（默认） | `setState` 在 `supportExpanded` / `supportCollapsed` 与 `supportExpandedAnimate` / `supportCollapsedAnimate` 两组状态间切换 `AnimatedStateListDrawable`；展开/收起描述来自 `coui_toolar_expand_button_description` 与 `coui_toolar_close_button_description`，用户已设置描述时保持用户值并打印日志。 |
| `supportRotateType=1` | `b(boolean, boolean)` 在动画进行中忽略新的状态请求，按 `animate().rotation(180f/0f)` 旋转整视图，时长 400 ms，插值器 `PathInterpolatorCompat.create(0.133f, 0.0f, 0.3f, 1.0f)`；`c()` / `d()` 为已废弃的强制复位/展开。 |

[ExpandArrow](../../coui/src/main/java/com/itos/coui/icon/ExpandArrow.kt) 对应类型 0 的矢量形变（350 ms，曲线 (0.3, 0) 与 (0.1, 1)，48 × 72 视口），静态收起态为 16 × 24 填充轮廓；类型 1 的整视图旋转分支未移植，宿主可自行用 `graphicsLayer(rotationZ)` 组合，但曲线与动画中忽略新请求的行为需自行对齐。

## 开关核对

对照 P 样本 JADX 导出的 `COUISwitch.java` 与 `COUISwitchParams.java`，[Switch](../../coui/src/main/java/com/itos/coui/switch/Switch.kt) 的 `CouiSwitchDefaults` 与原厂参数 1:1：44 × 24 dp、18 dp 滑块、3 dp 内边距；`COUISwitchParams` 默认 `SpringData(0.3f, 0.4f, 0.0f)`（构造顺序 bounce、response、velocity）、`responseDrag=0.3`、`bounceDrag=0`、`responseAttach=0.4`、`bounceAttach=0.2`、`transformVelocity=1000`、`transformDistance=4`。

剩余差异：

- 用户触发切换时 `COUISwitch.x()` 在 `f7418c && W` 下调用 `COUIAsyncSoundUtil.b(context, R.raw.coui_switch_sound_on / coui_switch_sound_off)`；`u3/a.smali` 的 `b` 先检查 `SoundPool` 已初始化与 `Settings.System.SOUND_EFFECTS_ENABLED`，再以 `play(id, 1.0f, 1.0f, 0, 0, 1.0f)` 播放开/关不同音效。当前 `Switch` 只调用 `performCouiHapticFeedback(CouiHapticFeedback.Switch = 302)`，没有开关专用音效；音效资源属于 ROM 私有 `raw` 资源，不随库分发，此差异保留。
- `coui_switch_theme_enable=true` 时 `COUISwitch.p()` / `onDraw()` 改用 `themedCheckedDrawable`、`themedUncheckedDrawable`、`themedLoadingCheckedBackground`、`themedLoadingUncheckedBackground`、`themedLoadingDrawable` 及 `theme_style_bar_width`，当前实现未覆盖该主题分支。
- 原厂 `setShouldPlaySound` 与 `setTactileFeedbackEnabled` 分别控制声音和触觉，当前仅开放 `hapticFeedbackEnabled`。

## 复选框核对

对照 P 样本 `COUICheckBox.java`、`styles.xml:7793-7798`（默认 `couiButton=@drawable/coui_checkbox_state`）及 `res/drawable/coui_btn_check_*` / `coui_checkbox_state.xml`，[Checkbox](../../coui/src/main/java/com/itos/coui/checkbox/Checkbox.kt) 的二态几何与配色 1:1：24 × 24 视口、未选描边圆角 3.2 / 1.3 宽、选中填充圆角 4、静态勾选路径 `M10.831,14.318L17.033,8L18,8.985L11.315,15.796C11.047,16.068 10.614,16.068 10.347,15.796L7,12.386L7.967,11.401L10.831,14.318Z`；`CouiCheckboxDefaults.colors()` 对应 `couiColorLabelTertiary` `#42000000`/`#4dffffff`、`coui_color_label_on_color` `#ffffffff`、禁用态 `fillAlpha=0.3` 与 `coui_btn_check_inner_color_on_disabled` `#8affffff`/`#29ffffff`。

剩余差异：`COUICheckBox` 是四态控件（`SELECT_NONE=0`、`SELECT_PART=1`、`SELECT_ALL=2`、`SELECT_UNSPECIFIC=-1`），`toggle()` 从 `SELECT_PART` 进入 `SELECT_ALL`，再从 `SELECT_ALL` 回到 `SELECT_NONE`，`isChecked()` 仅当 `mState == 2`。`coui_checkbox_state.xml` 为 6 个静态状态项配 8 条状态切换 AVD 过渡（含 `part_to_selected`、`selected_to_part`、`part_to_unselected`、`unselected_to_part` 及禁用态过渡）；当前 `Checkbox` 只提供二态与 `coui_checkbox_unselected_to_selected` / `coui_checkbox_selected_to_unselected` 对应动画，未移植半选态及其 6 条过渡。半选静态矢量已确认：`coui_btn_part_check_on_normal.xml` 圆角矩形 `M7,3.666...21.666` 加白色横杠 `M7,11.866h10v1.6h-10z`，禁用态横杠 `M7,11.5h10v1.5h-10z` 且底图 `fillAlpha=0.3`。过渡曲线未逐项解码，不以近似淡入淡出替代。

## 角标核对

对照 P 样本 `COUIHintRedDot.java`、`COUIHintRedDotHelper.java`（`k3.a`）、`styles.xml:7581-7594` 与 `dimens.xml` 的 `Widget.COUI.COUIHintRedDot` 默认值：[Badge](../../coui/src/main/java/com/itos/coui/badge/Badge.kt) 的静态绘制对齐 6dp 红点、16dp 高度、10dp `sans-serif-medium` 文字、数字宽度 16/20/26/20dp（`k3.a.e()`）、圆角 `height/2`、溢出三点直径 2dp 且中心间距 `2 + 2 = 4dp`。已修复原先 `count >= 1000` 传入 `···` 文本导致按字宽判断未触发三点圆、改画中点的差异：数字分支现在直接按 `count >= 1000` 绘制三个白点，与 `k3.a.a()` 的数字分支一致。

已按原厂时序补齐数字与显隐动画：`l()` 数字变化 517ms 宽度滚动（`COUIMoveEaseInterpolator(0.3,0,0.1,1)`）。`c()` 150ms 旧数字淡出 / 新数字淡入（`AccelerateDecelerateInterpolator`），`k3.a.b()` 按 `oldAlpha > newAlpha` 决定绘制顺序；`m()` 显隐 520ms 缩放（同 `COUIMoveEaseInterpolator`，以中心为轴，结束时才移除标记）。数字变化时宽度在 `k3.a.e()` 的两档之间插值，并在 Compose 中按帧触发重新测量，对应原厂 `requestLayout()`。

模式 4、5 已通过 `outlined = true` 移植：模式 4 背景 `red_dot_stroke_circle`（1 dp 白色 oval 描边）叠加 `k3.a.c()` 画的半径 `h/2 - strokeWidth` 实色圆；模式 5 先以 `f19763p` 白色画全尺寸圆角路径，再 `translate(sw, sw)` 画四周内缩 `2 × sw` 的实色路径，文字仍按完整尺寸居中绘制，三点溢出规则不变。独立 `COUIHintRedDot` 模式 4 外径 16 dp、模式 5 高 16 dp；`COUIRedDotFrameLayout` 对描边档位额外加 `coui_hint_red_dot_mode_stroke_extra_diameter=2dp`，并按 `coui_hint_red_dot_small/medium/large_reddot_size`（6/8/12 dp）与 `coui_height/large`（16/18 dp）取基础档位，因此叠放在图标上的描边红点外径为 8/10/14 dp、描边数字高 18/18/20 dp；矩形锚点留白为红点 1/2/4 dp、数字 6/3/6 dp。`k()` 动画被打断时原厂先 `ValueAnimator.end()` 落到终点，Compose 侧在宽度与淡出动画提交到目标值后再启动下一轮，等效地从最近稳定目标继续。

## 待核项核销

- **前景列表与触控列表（排除）**：`COUIForegroundListView.java` 依赖 `MenuAdapter` / `MenuBuilder` / `MenuItemImpl`，`onHoverEvent` 向 `androidx.appcompat.widget.b0` 派发 `onItemHoverEnter/Exit`，`onKeyDown` 按布局方向对 `KEYCODE_DPAD_RIGHT/LEFT`（21/22）触发菜单子项操作，圆角裁剪路径由 `setRadius()` 驱动，属于弹出菜单内部宿主；`COUITouchListView.java` 标注 `@Deprecated` 且继承前者、实现 `q3.a.b` 触控动画协议；`COUITouchRecyclerView.java` 位于 `com.coui.appcompat.poplist` 并继承 `COUIRecyclerView`，承担弹窗列表触摸形变。三者均非独立通用列表，不应单独公开。
- **搜索提示动画（职责已明）**：`COUIHintAnimationLayout.java`（`com.coui.appcompat.searchview`）是绑定第一个子 `EditText` 的提示轮播容器：`setHintsAnimation()` 在输入框为空时创建两个 `Widget_COUI_EditText_SearchViewStyle_HintText` 文本视图，每 3000ms 轮换一次；出场/入场各 250ms，位移 `translationY` 为 `0 → -(measuredHeight - lineHeight)/2 - coui_search_bar_animation_translate_extra` 与其反向，插值器 `(0.3, 0, 0.2, 1)`；透明度插值器 `COUIEaseInterpolator (0.33, 0, 0.67, 1)`；`setRepeatCount()` 控制轮播次数，输入文字后 `TextWatcher` 停止轮播。该职责与搜索框展开动画无关，库内尚无搜索框宿主可挂载。
- **用户信息与关注顶栏（排除）**：`COUIUserInfoToolbar.java` 继承 `COUICustomToolbar`，`init()` 生成 `COUIUserFollowView` 设为 `setCustomView()` 并初始 `INVISIBLE`，实现 `IUserFollowView` 并全部委托给 `followView`（头像 `COUIRoundImageView`、关注按钮与关注动画状态）；`getPopupMenuVerticalRuleEnabled()` 固定 `true`。这是关注业务顶栏预设，不是通用 COUI 原语；宿主需要时可通过 [TopAppBar](../../docs/components/top-app-bar.md) 的自定义内容组合，不单独公开。
- **折叠感知工具栏（部分覆盖）**：`COUICollapsingPerceptionToolbarLayout.java` 继承 `COUICollapsingToolbarLayout`，仅在其 `onAttachedToWindow()` 向父 `AppBarLayout` 注册 `OnOffsetChangedListener`，按 `offset == 0 → 0`、`abs(offset) >= totalScrollRange → 1`、其余 `→ 2` 回调 `OnToolbarLayoutScrollStateListener.onScrollData(offset, totalScrollRange, state)`；自身不含折叠绘制或滚动算法。`CouiCollapsingAppBarState.collapsedFraction` 已提供 0～1 进度，宿主可自行映射三态，无需独立入口。
- **传统导航视图（确认是底栏，非抽屉）**：`COUINavigationView.java` 继承 `com.coui.appcompat.material.bottomnavigation.BottomNavigationView` 并实现 `com.coui.appcompat.poplist.m0`，`getMaxItemCount() = 10`、`getType() = 2`；`setEnlargeIndex()` 经 `COUINavigationMenuView` 驱动放大项（`COUINavigationItemView` 使用 `coui_navigation_enlarge_icon_size` / `enlarge_item_height` / `enlarge_icon_margin_top`），`setOnEnlargeSelectListener()` 与 `COUINavigationView$a` 通过 `getEnlargeId()` 区分放大项点击；`getBarrierDirection()` 在根窗口高于 `coui_popup_list_window_min_window_height_to_apply_vertical_barrier` 时返回 `3`，`getOutsets()` 使用 `coui_popup_list_window_gap_to_navigation_view` 配合弹窗定位。它是放大项传统底栏，不是侧边导航栏；库内 [NavigationBar](../../coui/src/main/java/com/itos/coui/navigation/NavigationBar.kt) 是胶囊浮层底栏，未覆盖放大项与弹窗屏障，因此本组由待核改为缺。
- **滚动输入（触摸拦截语义已明）**：`COUIScrolledEditText.java` 继承 `COUIEditText`，仅在 `ACTION_MOVE` 且 `height >= paddingTop + paddingBottom + maxLines * lineHeight && lineCount > 1` 时调用 `getParent().requestDisallowInterceptTouchEvent(true)`，不改绘制与错误提示；多行 Compose 输入的嵌套滚动已具备等价语义。同组 `COUIErrorEditTextHelper` 仅见于 W 样本，本机无该 APK，错误反馈分支仍待取证。

## 空状态核对

对照 P 样本 `COUIEmptyStateView.java`（由 `COUIEmptyStateView.kt` 编译）、`aapt2 dump resources` 与 [EmptyState](../../coui/src/main/java/com/itos/coui/emptyview/EmptyState.kt)：

- 尺寸阈值 1:1：`coui_component_empty_anim_view_width_normal=120dp`、`height_normal=100dp`、`coui_component_height_threshold_small=200dp`、`width_threshold_medium=320dp`、`height_threshold_medium=480dp`；`getEmptyStateGroupSizeType()` 在高度 `<200dp` 返回 Small（1），宽度 `<320dp` 或高度 `<480dp` 返回 Medium（2），否则 Large（3）。`getMarginTopHeightRatio()` 为 Small `0.5f`、其余 `0.45f`，`calculateTopMargin()` 以最终测量高度计算并 `coerceAtLeast(0)`，与 `EmptyState.kt:58-68` 一致。
- 颜色 1:1：`refresh()` 的 `couiColorLabelPrimary` / `couiColorLabelSecondary` / `couiColorPrimaryText` 对应 `coui_color_label_primary=#e6000000/#e6ffffff`、`coui_color_label_secondary=#8a000000/#8affffff`，分别等于 `CouiPresets` 的 `onSurface` / `onSurfaceVariant` / `accentOnSurface`。
- 已知差异：原厂插图由 `EmptyStateAnimView`（`com.oplus.anim.EffectiveAnimationView`）播放 `animFileName` / `animRawRes` / `autoPlay`，当前公开 API 只接受宿主提供的 `illustration` 组合，未移植 `EffectiveAnimationView` 资源播放；操作按钮通过 `AccessibilityDelegate` 将 `className` 覆盖为 `android.widget.Button`，当前 Compose `Role.Button` 语义未覆盖该类名。

## 加载圆环核对

对照 P 样本 `COUILoadingView.java`、`COUILottieLoadingView.smali`、`aapt2 dump resources` 与 APK 内 Lottie JSON，以及 [LoadingIndicator](../../coui/src/main/java/com/itos/coui/progressbar/LoadingIndicator.kt)：

- **Lottie 加载视图（动画 1:1，入口部分）**：`assets/coui_lottie_loading_large.json` 与 `assets/coui_rotating_loading.json` MD5 均为 `CB-1B-55-13-6D-B8-AC-2E-9E-D6-E5-2D-58-3F-6C-A2`；`fr=60`、`ip=0`、`op=76`（1267ms）、画布 `84×84`，椭圆 `26×26` 经组缩放 `300%` 得直径 `78/84`，描边 `2×300%=6/84`，`st.o=85`；Trim Paths 起点 `24→86→24`（贝塞尔 `.167,.167,.833,.833` 与 `.167,.167,.833,0`），偏移 `-90→-41→270`，图层旋转 `90→450`。`coui_lottie_loading_small.json` 画布 `53×53`（`loading_xia`），其余参数一致，对应样式尺寸 16dp / 26dp；`LoadingIndicator` 以 `minDimension` 归一化，传入 `Modifier.size(16.dp)` / `26.dp` 即可覆盖两档。`COUILottieLoadingView` 另提供 `couiLottieLoadingJsonName` 资源注入与 `EffectiveAnimationView` 包装，当前公开 API 不开放。
- **短弧绘制**：P 的 `classes3.dex` 与 JADX 的 `COUILoadingView.onDraw` 均先画底环，再以 `SystemClock.uptimeMillis() % 1000` 换算相位 `s`。画布旋转 −90° 后，绘制从 `s - 30°` 开始、扫过 `(2 - |180 - s| / 180) × 60°` 的圆头描边。480 ms 无限循环的动画器只触发重绘。P 的默认小号尺寸为 18 dp，描边为 2.669983 dp。W 的大号样式显式绑定 26 dp 和 large 类型，P 与 W 的 large 描边资源均为 3.3299866 dp。宽高和描边分别在资源读取时取整。
- **页面与样式**：P 的病毒扫描页由导航图进入 `LoadingFragment`。它加载 `vd_fragment_loading.xml`，进入时显示加载环和文字，加载完成后切换结果页。布局请求 `?couiLoadingViewLargeStyle`，本地 P 资源表缺少该映射，无法确认设备上的实际尺寸和描边档位。P 基础控件样式使用 `couiColorPrimary` 和 `couiColorSecondary`。扫描 Activity 的 `BaseTheme` 日间对应 `#FF00BD13` / `#2600BD13`，夜间对应 `#FF24B232` / `#4024B232`。
- **天气问卷**：W 的 `classes4.dex` 确认问卷 Activity 加载 `questionnaire_activity.xml`，并把 `loading_view` 绑定为加载环。传入地址含 `skill` 时，Activity 在加载网页前将它设为 `GONE`。布局覆盖描边类型为 large，宽高从基础样式分别读取 18 dp。在 `classes.dex` 中，`onMeasure` 直接采用这两个宽高字段，`onDraw` 经 `drawBackgroundCircle` 画底环，再按相同相位公式画弧。Demo 增设 18 dp 外径的大号描边，可独立验收这一组合。
- **移植边界**：[ArcLoadingIndicator](../../coui/src/main/java/com/itos/coui/progressbar/ArcLoadingIndicator.kt) 保留绘制顺序、取整、相位和重绘时钟。两档组合依据 P 的默认样式和 W 的大号尺寸样式。默认颜色由库主题适配，宿主可覆盖弧色和底环。矩形约束下按短边居中。Compose 以不定进度语义公开状态，原厂将本地化的加载描述放在虚拟无障碍节点中。尚未进行原厂窗口与 Demo 的逐帧对照。

## 圆形进度条核对

对照 P 样本 `COUICircularProgressBar.java`、`COUICircularProgressDrawable`（`j.java`）、`aapt2 dump resources` 与 [CircularProgressBar](../../coui/src/main/java/com/itos/coui/progressbar/CircularProgressBar.kt)：

- 绘制与弹簧 1:1：`j.draw()` 的 `saveLayerAlpha(0,0,m*2,n*2,255)`、轨道 `STROKE`、弧线 `Cap.ROUND` + `PorterDuff.Mode.SRC`、`rotate(-90°)`、`max(1e-4, visualProgress*360/100)` 与 `CircularProgressBar.kt:59-84` 一致；`SpringForce(stiffness=50, dampingRatio=1)` 对应 `ProgressResponse = 2π/√50`，`q()` 的 `((int)(progress*100/max))/100*max` 百分量化顺序也一致。
- **档位与类型已对齐 P 样本**：`Widget.COUI.COUICircularProgressBar` 默认宽高 `coui_circular_progress_default_length=40dp`、`couiCircularProgressBarSize=1` 取 `large_stroke_width=5dp`、`coui_circular_progress_default_padding=4dp`，`onMeasure` 视图为 `40+2*4=48dp`、圆环外径 `40-2*4=32dp`、半径 `(32-5)/2=13.5dp`；`setProgressSize(0)` medium 档为 `30dp` 宽高、`3dp` 描边（视图 38dp、圆环外径 22dp、半径 9.5dp）。[CircularProgressBar](../../coui/src/main/java/com/itos/coui/progressbar/CircularProgressBar.kt) 已公开 `CouiCircularProgressBarSize.Medium/Large`（默认 `Large`）与 `CouiCircularProgressBarType.Default/OnImage/FollowTheme`；尺寸修饰符置于调用方 `modifier` 之后，可被宿主覆盖；`FollowTheme` 按 `ColorUtils.setAlphaComponent(track, 89)` 将轨道 alpha 乘 89/255；`OnImage` 对轨道开启 `setShadowLayer(4dp, 0, 2dp, #19000000)`。剩余差异：暂停与错误图标分支（`j.f` / `j.g` alpha 触发的 `drawRoundRect` 双竖条、`drawRect + drawCircle` 图标）未开放；原厂 `setOnProgressChangedListener` / `setOnProgressStateAnimationListener` 在 Java 中为空实现；`OnImage` 的 `Paint.setShadowLayer` 在不同渲染管线的表现尚未经设备画面验收。

## 按钮与圆角图片核对

对照 P 样本 `COUIButton.java`、`COUIButtonLayout.java`、`COUIRoundImageView.java` 与 `aapt2 dump resources`：

- **按钮静态值 1:1**：`coui_btn_desc_height_min=44dp`、`coui_btn_desc_padding_horizontal=12dp` 对应 [CouiButtonDefaults.kt](../../coui/src/main/java/com/itos/coui/button/CouiButtonDefaults.kt) 的 `minHeight` 与 `horizontalPadding`；`coui_color_container8` 为 `#14000000`（日间）/ `#1affffff`（夜间），与 `secondaryColors()` 的 `0x14000000` / `0x1AFFFFFF` 完全一致；`coui_button_translate_color=#33ffffff` 与 `dialogTransparentColors()` 的材质分支一致。`changeButtonAlphaColor()` 中 `mIsDrawMaterialEffect=true` 时次按钮填色白 `51/166`、透明按钮白 `25/51`，分别对应 `dialogSecondaryColors()` / `dialogTransparentColors()` 的 `0x33FFFFFF` / `0xA6FFFFFF` 与 `0x19FFFFFF` / `0x33FFFFFF`。按压形变由 `COUITouchMotionAnimator` 驱动，对应 [Button.kt](../../coui/src/main/java/com/itos/coui/button/Button.kt) 的 `couiTouchMotion` + `couiPressMotion`。`COUIButtonLayout` 是按钮排布容器（水平/垂直 padding 16dp/4dp），Compose 侧由宿主 Row/Column 装配，未单独公开。
- **圆角图片**：`COUIRoundImageView.java` 有三种 `couiType`：0 圆形（`onMeasure` 将矩形视图压成短边正方形，圆心固定在 `(min/2, min/2)`，缩放 `C = min / min(bitmapW, bitmapH)`，位移在负方向才平移、否则归零）、1 圆角矩形（`C = max(width/bitmapW, height/bitmapH)`，路径半径 `couiBorderRadius` 默认 1dp）、2 阴影合成（`coui_round_image_view_shadow` 可绘制对象 + `coui_roundimageView_src_width=60dp` 源尺寸裁切）。`hasBorder` 为真时另画外圈描边，色值 `coui_roundimageview_outcircle_color=#1a000000` / `outcircle_color_dark=#33ffffff`，圆形描边 1px（代码构造）/ 2px（XML 构造），圆角矩形描边宽 2px 且半径减 1px。[RoundImage.kt](../../coui/src/main/java/com/itos/coui/image/RoundImage.kt) 已覆盖类型 0 与 1 的位图裁切及缩放，并公开 `hasBorder` / `borderColor`：采用 XML 构造的 2 px 描边，圆形描边半径比裁切半径小 0.5 px，圆角矩形在四周内缩 1 px 的矩形上以 `radius - 1 px` 描边，`borderColor` 默认日间 `#1a000000`、夜间 `#33ffffff`。圆形在非正方形布局中按短边居中（项目特化，见 [round-image.md](../components/round-image.md)）；剩余差异为类型 2 的厂商阴影可绘制对象合成未实现。

## 已有能力与复查入口

| 原厂入口 | 当前实现与边界 |
| --- | --- |
| `COUIHintRedDot` | [Badge](../../coui/src/main/java/com/itos/coui/badge/Badge.kt) 对齐静态绘制、三点溢出、517ms 数字滚动与 520ms 显隐缩放及模式 4/5 描边样式，见[角标核对](#角标核对)。 |
| `COUICheckBox` | [Checkbox](../../coui/src/main/java/com/itos/coui/checkbox/Checkbox.kt) 对齐二态几何与配色；半选态与其余过渡见[复选框核对](#复选框核对)。 |
| `COUISwitch`、`COUISwitchParams` | [Switch](../../coui/src/main/java/com/itos/coui/switch/Switch.kt) 对齐尺寸与弹簧参数；开关音效、主题资源分支见[开关核对](#开关核对)。 |
| `COUIBanner`、`COUIPageIndicatorKit` | [Banner](../components/banner.md) 提供定时翻页和指示器，未开放任意页面变换器。 |
| `COUISlideView` | [录音侧滑行](../../demo/src/main/java/com/itos/coui/demo/DemoRecordSwipeRow.kt) 由 DemoRecordSamples 调用。原厂另有 addItem、shrink、startDeleteAnimation。 |
| `COUIExpandableRecyclerView` | [展开箭头](../components/expand-arrow.md) 只负责指示。原厂区分组点击、子项点击和组展开回调。 |
| `COUINumberPicker`、`COUICalendarPicker` | [选择器](../components/pickers.md) 已公开。日期和时间滚轮已有独立入口，倒计时见 [Demo 组合](../../demo/src/main/java/com/itos/coui/demo/DemoWheelPresets.kt)。 |
| `COUISeekBar`、`COUISectionSeekBar`、`COUIIntentSeekBar` | 对应[滑块](../components/slider.md)和[播放进度](../components/progress-bar.md)，不因类名不同重复计缺。 |
| `COUIBottomSheetBehavior` | [BottomSheet](../components/bottom-sheet.md) 已覆盖展开和隐藏，尚无半展开停靠。 |
| `COUIHintRedDot`、`COUIEmptyStateView` | 已有 [Badge](../components/badge.md)、[EmptyState](../components/empty-state.md)。 |
| `COUIRotateView` | [ExpandArrow](../components/expand-arrow.md) 覆盖矢量形变分支；整视图旋转分支见[旋转视图分支核对](#旋转视图分支核对)。 |
| `COUIButton`、`COUIButtonLayout` | [Button](../../coui/src/main/java/com/itos/coui/button/Button.kt) 对齐静态尺寸、三档配色与触摸形变；按钮排布容器由宿主布局装配，见[按钮与圆角图片核对](#按钮与圆角图片核对)。 |
| `COUIRoundImageView` | [RoundImage](../../coui/src/main/java/com/itos/coui/image/RoundImage.kt) 对齐圆形与圆角矩形裁切及外圈描边；阴影合成类型见[按钮与圆角图片核对](#按钮与圆角图片核对)。 |
| `COUILottieLoadingView`、`COUILoadingView` | 分别对应 [LoadingIndicator](../components/loading-indicator.md) 和 [ArcLoadingIndicator](../components/arc-loading-indicator.md)，见[加载圆环核对](#加载圆环核对)。 |
| `COUICircularProgressBar`、`COUICircularProgressDrawable` | [CircularProgressBar](../../coui/src/main/java/com/itos/coui/progressbar/CircularProgressBar.kt) 对齐绘制、弹簧、P 样本 40/30dp 档位与三种类型；暂停/错误图标差异见[圆形进度条核对](#圆形进度条核对)。 |

## 附录一 · 布局定位

每个候选类按样本列出首个命中的布局文件，可在相应导出的 `res/layout*` 下检索。

| 原厂类 | 样本及文件 |
| --- | --- |
| `COUIBanner` | P `dialog_shelf_layout.xml` |
| `COUIPageIndicatorKit` | P `coui_banner_content_layout.xml`、W `coui_banner_content_layout.xml`、A `coui_banner_content_layout.xml` |
| `COUIBottomFloatingEditToolbar` | W `city_manager.xml`、A `ac_layout_fragment_userinfo_avatar.xml` |
| `COUINavigationView` | P `activity_single_app_block.xml` |
| `COUIButtonLayout` | P `activity_dust_clean.xml`、W `coui_component_full_page_function_privacy.xml`、A `ac_layout_boot_bottom_navigation.xml` |
| `COUIButtonBarLayout` | P `coui_center_alert_dialog_button_panel.xml`、W `coui_center_alert_dialog_button_panel.xml`、A `coui_center_alert_dialog_button_panel.xml` |
| `CheckableLayout` | P `coui_select_dialog_singlechoice.xml`、W `coui_select_dialog_singlechoice.xml`、A `coui_select_dialog_singlechoice.xml` |
| `COUIChipGroup` | P `activity_app_usage_detail.xml` |
| `COUICardMultiInputView` | P `activity_false_report_feedback.xml` |
| `COUICardSingleInputView` | A `ac_layout_activity_userinfo_modify_password.xml` |
| `COUICheckBoxPwd` | P `coui_input_view.xml`、W `coui_input_view.xml`、A `coui_input_view.xml` |
| `EmptyStateAnimView` | P `coui_component_empty_state.xml`、A `coui_component_empty_state.xml` |
| `COUIExpandableRecyclerView` | P `clear_advice_layout.xml` |
| `COUIPercentWidthConstraintLayout` | P `phone_manager_bottom_logo_layout.xml`、W `activity_feedback.xml`、A `ac_layout_activity_userinfo_modify_password.xml` |
| `COUIPercentWidthFrameLayout` | P `activity_ai_voice_call_detect.xml` |
| `COUIPercentWidthLinearLayout` | W `activity_rain_setting.xml`、A `ac_layout_activity_boot_guide_agreement.xml` |
| `COUIPercentWidthListView` | P `coui_preference_listview.xml`、W `coui_preference_listview.xml`、A `coui_preference_listview.xml` |
| `COUIPercentWidthRecyclerView` | P `activity_allow_list.xml`、W `coui_preference_percent_recyclerview.xml`、A `ac_layout_fragment_boot_guide.xml` |
| `COUIPercentWidthRelativeLayout` | P `layout_main.xml`、W `tipssdk_embed_four_two_ad_view.xml` |
| `COUIPageIndicator` | P `category_clear_banner_card_layout.xml`、W `activity_share_preview.xml`、A `coui_component_card_instruction_preference.xml` |
| `COUIPageIndicator2` | W `item_index_operations.xml` |
| `COUILockScreenPwdInputView` | P `coui_input_lock_screen_pwd_layout.xml`、W `coui_input_lock_screen_pwd_layout.xml`、A `coui_input_lock_screen_pwd_layout.xml` |
| `COUIForegroundListView` | P `coui_popup_list_window_layout_with_divider.xml`、W `coui_popup_list_window_layout_with_divider.xml` |
| `COUIDatePicker` | P `coui_year_label_text_view.xml` |
| `COUITimeLimitPicker` | W `activity_rain_setting.xml` |
| `COUITouchListView` | P `coui_popup_list_window_layout_compat.xml`、W `coui_popup_list_window_layout_compat.xml` |
| `COUITouchRecyclerView` | P `coui_popup_list_window_layout.xml`、W `coui_popup_list_window_layout.xml`、A `coui_popup_list_window_layout.xml` |
| `COUICompProgressIndicator` | P `app_loading_layout_preference.xml`、W `caui_activity_dialog_web.xml`、A `coui_preference_category_widget_layout_loading.xml` |
| `COUIInstallLoadProgress` | P `coui_preference_load_progress.xml`、W `coui_preference_load_progress.xml`、A `coui_preference_load_progress.xml` |
| `COUILottieLoadingView` | P `activity_false_report_feedback.xml`、A `ac_layout_panel_country_select.xml` |
| `COUIRotateView` | P `clear_deep_expandable_group_item.xml` |
| `RotateLottieAnimationView` | A `coui_component_scan_fullscreen_rotate_container.xml` |
| `COUIHintAnimationLayout` | P `coui_search_view_animated_support_layout.xml`、W `coui_search_view_animated_support_layout.xml`、A `coui_search_view_animated_support_layout.xml` |
| `COUINotificationSnackBar` | P `coui_notification_snack_bar_show_layout.xml`、W `coui_notification_snack_bar_show_layout.xml` |
| `COUIFullPageStatement` | W `statement_dialog_layout.xml` |
| `COUIMarqueeTextView` | P `coui_default_toptips.xml`、W `coui_ai_payment_toptips.xml`、A `coui_ai_payment_toptips.xml` |
| `COUIMarqueeTopTips` | W `item_guide_open_location_related_permission_single_scroll.xml` |
| `COUITouchSearchView` | A `ac_layout_panel_country_select.xml` |

## 附录二 · 完整样本索引

按包展开查看。包名加短类名即可还原完整类名。保留混淆名、动画、工具、适配器和内部实现依赖，未列入上表的类不自动视为已移植。粗体表示上表引用的类。


<details>
<summary>com.coui.animatekit.core（5）</summary>

- `AnimExtensionKt` PW·J
- `ViewAnimExtensionKt` PW·J
- `ViewAnimationAliasRegistrar` PW·J
- `ViewKeyTagKt` PW·J
- `a` P·J

</details>

<details>
<summary>com.coui.animatekit.core.calculator（8）</summary>

- `CalculateResult` PW·J
- `FlingValueCalculator` P·J
- `SpringBlendConfig` PW·J
- `SpringBlendState` PW·J
- `SpringValueCalculator` PWA·J
- `SpringValueCalculatorKt` PW·J
- `TimingValueCalculator` P·J
- `ValueCalculator` PW·J

</details>

<details>
<summary>com.coui.animatekit.core.context（3）</summary>

- `AnimationContext` PWA·J
- `IAnimationContext` PW·J
- `IRTSurfaceAnimationContext` PW·J

</details>

<details>
<summary>com.coui.animatekit.core.dsl（7）</summary>

- `AnimationBuilder` PW·J
- `AnimationBuilderKt` PW·J
- `AnimatorPlan` PW·J
- `DefaultAnimationBuilder` PW·J
- `PlayMode` PWA·J
- `a` A
- `b` A

</details>

<details>
<summary>com.coui.animatekit.core.engine（8）</summary>

- `AnimatorParams` PW·J
- `ComboAnimator` P·J
- `OplusAnimator` PW·J
- `OplusAnimatorSet` PW·J
- `ParallelAnimator` PW·J
- `PropertyAnimator` PW·J
- `SequentialAnimator` PW·J
- `a` A

</details>

<details>
<summary>com.coui.animatekit.core.handler（5）</summary>

- `AnimationFrameScheduler` PW·J
- `AnimationHandler` PWA·J
- `ChoreographerFrameScheduler` PW·J
- `FrameSchedulerCallback` PW·J
- `a` P

</details>

<details>
<summary>com.coui.animatekit.core.listener（3）</summary>

- `AnimationCancelReason` P·J
- `OnEndListener` PW·J
- `OnStartListener` P·J

</details>

<details>
<summary>com.coui.animatekit.core.log（2）</summary>

- `AnimateKitLog` PW·J
- `AnimationLogFormatterKt` PW·J

</details>

<details>
<summary>com.coui.animatekit.core.manager（3）</summary>

- `AnimationAliasResolver` PW·J
- `AnimationRegistry` PWA·J
- `AnimationRegistryKt` PW·J

</details>

<details>
<summary>com.coui.animatekit.core.property（12）</summary>

- `AnimatedComboProperty` PW·J
- `AnimatedSingleProperty` PW·J
- `CacheProperty` PW·J
- `CacheSingleProperty` PW·J
- `ComboProperties` PW·J
- `ComboPropertiesKt` PW·J
- `FloatHolder` P·J
- `FloatHolderProperties` P·J
- `IAnimatedProperty` PW·J
- `IProperty` PW·J
- `SingleProperty` PW·J
- `SinglePropertyKt` PW·J

</details>

<details>
<summary>com.coui.animatekit.curve（3）</summary>

- `AnimationCurveExtensionsKt` PW·J
- `Curves` PW·J
- `IAnimCurve` PW·J

</details>

<details>
<summary>com.coui.animatekit.rt.engine（4）</summary>

- `RTAnimationContext` PW·J
- `RTAnimationContextKt` PW·J
- `RTWrapperAnimator` PW·J
- `a` P·J

</details>

<details>
<summary>com.coui.animatekit.rt.property（1）</summary>

- `RTViewProperties` PW·J

</details>

<details>
<summary>com.coui.animatekit.view.dsl（1）</summary>

- `ViewDSLBuilder` PW·J

</details>

<details>
<summary>com.coui.animatekit.view.property（1）</summary>

- `ViewProperties` PW·J

</details>

<details>
<summary>com.coui.appcompat.AccessibilityUtils（1）</summary>

- `COUIAccessibilityUtil` W

</details>

<details>
<summary>com.coui.appcompat（9）</summary>

- `COUIDarkModeUtil` PW·J
- `COUIEffectVersionUtil` PW·J
- `COUIMaterialBlurEffect` PWA·J
- `COUIMaterialEffect` PW·J
- `COUIMaterialStateManager` PWA·J
- `COUIMaterialStrokeEffect` PWA·J
- `IMeltBallView` P·J
- `OnMaterialStateChangeListener` PW·J
- `a` A

</details>

<details>
<summary>com.coui.appcompat.aboutpage（1）</summary>

- **`COUIAppInfoPreference`** WA

</details>

<details>
<summary>com.coui.appcompat.adapter（2）</summary>

- `COUIMultiTabAdapter` P·J
- `COUITabLayoutFragment` P·J

</details>

<details>
<summary>com.coui.appcompat.anim.ability（18）</summary>

- `AlphaProgress` PW·J
- `COUIPopupTouchMotionAnimator` PWA·J
- `IMenuScopeUnit` W
- `MenuTransitionUnit` W
- `ParentInfluenceUnit` W
- `PathProgress` PW·J
- `PopupMotionAnimateKitBridgeUnit` PW·J
- `PopupMotionAnimateKitController` PWA·J
- `ScaleProgress` PW·J
- `SpringProgressUnit` W
- `SubMenuTransitionUnit` W
- `a` P·J
- `b` P·J
- `c` P·J
- `d` P
- `e` P·J
- `f` P·J
- `g` P·J

</details>

<details>
<summary>com.coui.appcompat.anim.param（2）</summary>

- `PopupGravityMotionParams` PW·J
- `PopupGravityMotionParamsExtKt` PW·J

</details>

<details>
<summary>com.coui.appcompat.animation（25）</summary>

- `COUIAnimatorMonitor` W
- `COUIEaseInterpolator` W
- `COUIInEaseInterpolator` W
- `COUILinearInterpolator` W
- `COUIMoveEaseInterpolator` W
- `COUIOutEaseInterpolator` W
- `COUIPhysicalAnimationUtil` W
- `COUISpringDragHelper` W
- `COUISpringInterpolator` W
- `a` PA·J
- `b` P·J
- `c` P·J
- `d` P·J
- `e` P·J
- `f` P·J
- `g` P·J
- `h` P
- `i` P
- `j` P
- `k` P·J
- `l` P
- `m` P
- `n` P
- `o` P·J
- `p` P·J

</details>

<details>
<summary>com.coui.appcompat.animation.bezier（5）</summary>

- `BezierGravityConfig` PW·J
- `BezierGravityEndpoints` PW·J
- `BezierGravityPathGeometry` PW·J
- `BezierGravityPathMath` PW·J
- `BezierPathControlT` PW·J

</details>

<details>
<summary>com.coui.appcompat.animation.dynamicanimation（7）</summary>

- `COUIAnimationHandler` W
- `COUIComposeMotionAnimator` W
- `COUIDynamicAnimation` W
- `COUIRtAnimationHandler` W
- `COUIRtAnimationImpl` W
- `COUISpringAnimation` W
- `COUISpringForce` W

</details>

<details>
<summary>com.coui.appcompat.animation.nonlinearmotion（1）</summary>

- `COUINonlinearMotionUnit` W

</details>

<details>
<summary>com.coui.appcompat.animation.rt（5）</summary>

- `BlurCornerRadiusScaleSync` W
- `RtViewWriteScope` P·J
- `RtViewWrites` PW·J
- `RtViewWritesDsl` PW·J
- `RtViewWritesKt` P·J

</details>

<details>
<summary>com.coui.appcompat.animation.touchanimation（54）</summary>

- `COUIDeformAnimatorUnit` W
- `COUIIComposeMotionUnit` PWA·J
- `COUIITouchMotionUnit` W
- `COUIPressAnimatorUnit` W
- `COUIRtDeformAnimatorUnit` W
- `COUIRtPressAnimatorUnit` W
- `COUIRtRubberAnimatorUnit` W
- `COUIRubberAnimatorUnit` W
- `COUITouchMotionAnimator` PWA·J
- `COUIVelocityTrackerHelper` W
- `COUIViewTouchAnimator` W
- `OnAnimationEndListener` W
- `PressCalc` PW·J
- `PressEngineConfig` PW·J
- `PressPhysicsEngine` PW·J
- `TouchAnimatorParamProvider` PW·J
- `TouchMotionDebugFlags` PW·J
- `TouchMotionHandUpHelper` W
- `TouchMotionHandUpSpringResolver` PW·J
- `TouchMotionHandUpSpringResult` PW·J
- `TouchMotionMinVisibleChange` W
- `TouchMotionParamConfig` W
- `TouchMotionRubberBand` PW·J
- `a` PA
- `a0` P
- `b` PA·J
- `b0` P·J
- `c` PA
- `c0` P·J
- `d` PA
- `d0` P·J
- `e` PA·J
- `e0` P·J
- `f` PA
- `g` PA·J
- `h` PA·J
- `i` P·J
- `j` P
- `k` P·J
- `l` P
- `m` P·J
- `n` P·J
- `o` P·J
- `p` P·J
- `q` P
- `r` P·J
- `s` P
- `t` P
- `u` P·J
- `v` P
- `w` P·J
- `x` P·J
- `y` P·J
- `z` P

</details>

<details>
<summary>com.coui.appcompat.animation.touchanimation.param（8）</summary>

- `DeformRestDistanceMode` PWA·J
- `DragDirection` PWA·J
- `ICommonParams` PW·J
- `IDeformParams` P·J
- `IRubberParams` P·J
- `ITouchMotionTierParams` PW·J
- `MergedParamConstants` P·J
- `PressMaterialType` PA·J

</details>

<details>
<summary>com.coui.appcompat.animation.touchanimation.param.olivelink（10）</summary>

- `CommonParams` PW·J
- `CommonParamsExtKt` PW·J
- `OliveLinkParamTypesKt` P·J
- `PressParams` PW·J
- `PressParamsExtKt` PW·J
- `TouchMotionDebugParams` P·J
- `TouchMotionDebugParamsExtKt` P·J
- `TouchMotionTierOliveLinkKt` P·J
- `TouchMotionTierParams` PW·J
- `TouchMotionTierParamsExtKt` PW·J

</details>

<details>
<summary>com.coui.appcompat.animation.util（1）</summary>

- `COUIAnimationVersionUtil` PW·J

</details>

<details>
<summary>com.coui.appcompat.banner（7）</summary>

- **`COUIBanner`** PA·J·L
- `COUIBannerRecyclerView` PWA·J·L
- **`COUIPageIndicatorKit`** PWA·J·L
- `a` P·J
- `b` P·J
- `c` P
- `d` P·J

</details>

<details>
<summary>com.coui.appcompat.banner.adapter（1）</summary>

- `a` P·J

</details>

<details>
<summary>com.coui.appcompat.baseview.base（1）</summary>

- `COUIBaseActivity` WA

</details>

<details>
<summary>com.coui.appcompat.baseview.delegate（1）</summary>

- `ActivityDelegate` W

</details>

<details>
<summary>com.coui.appcompat.baseview.util（2）</summary>

- `FoldSettingsHelper` W
- `SystemBarUtil` W

</details>

<details>
<summary>com.coui.appcompat.behavior（3）</summary>

- `SecondToolbarBehavior` PWA·J·L
- `StatementBehavior` PWA·J
- `a` P·J

</details>

<details>
<summary>com.coui.appcompat.bottomfloatingaccessorynavigationbar（3）</summary>

- `COUIBottomFloatingAccessoryNavigationBar` A
- `COUIBottomFloatingAccessoryView` A
- `a` A

</details>

<details>
<summary>com.coui.appcompat.bottomfloatingedittoolbar（8）</summary>

- **`COUIBottomFloatingEditToolbar`** PWA·J·L
- `COUIBottomFloatingEditToolbarItem` W
- `COUIBottomFloatingEditToolbarMenuView` PWA·J
- `a` PA·J
- `b` P·J
- `c` P·J
- `d` P·J
- `e` P·J

</details>

<details>
<summary>com.coui.appcompat.bottomfloatingnavigationbar（27）</summary>

- `BaseBottomFloatingItem` W
- `BaseBottomFloatingMenuView` PWA·J
- `COUIBottomFloatingNavigationBar` PA·J·L
- `COUIBottomFloatingNavigationBarMenuView` PA·J
- `COUIFadeMaskImageView` PWA·J
- `MenuXmlParserUtils` W
- `OnMenuViewShowHideAnimListener` W
- `a` PA·J
- `b` PA
- `c` PA·J
- `d` PA·J
- `e` PA·J
- `f` PA·J
- `g` PA
- `h` PA
- `i` P·J
- `j` P·J
- `k` P·J
- `l` P·J
- `m` P·J
- `n` P·J
- `o` P·J
- `p` P·J
- `q` P·J
- `r` P·J
- `s` P·J
- `t` P·J

</details>

<details>
<summary>com.coui.appcompat.bottomfloatingtoolbar（45）</summary>

- `BottomFloatingToolbarUtil` W
- `COUIBottomFloatingToolbar` PA·J
- `COUIBottomFloatingToolbarItemView` PWA·J
- `COUIBottomFloatingToolbarMenuView` PA·J
- `GradientStroke` PA·J
- `GradientStrokeKt` P·J
- `a` PA·J
- `a0` P·J
- `b` PA·J
- `b0` P·J
- `c` PA
- `c0` P·J
- `d` PA·J
- `d0` P·J
- `e` PA·J
- `e0` P·J
- `f` PA·J
- `f0` P·J
- `g` PA·J
- `g0` P·J
- `h` PA·J
- `h0` P
- `i` PA
- `i0` P·J
- `j` PA
- `j0` P·J
- `k` PA·J
- `k0` P·J
- `l` PA·J
- `l0` P·J
- `m` P·J
- `m0` P·J
- `n` P·J
- `o` P·J
- `p` P·J
- `q` P·J
- `r` P·J
- `s` P·J
- `t` P·J
- `u` P·J
- `v` P·J
- `w` P·J
- `x` P·J
- `y` P·J
- `z` P·J

</details>

<details>
<summary>com.coui.appcompat.bottomnavigation（11）</summary>

- `COUINavigationItemView` PA·J
- `COUINavigationMenuView` PA·J
- **`COUINavigationView`** PA·J·L
- `a` PA·J
- `b` PA·J
- `c` PA·J
- `d` PA·J
- `e` PA·J
- `f` PA·J
- `g` P·J
- `h` P·J

</details>

<details>
<summary>com.coui.appcompat.button（20）</summary>

- `COUIButton` PWA·J·L
- **`COUIButtonLayout`** PWA·J·L
- `COUIIconButton` PWA·J·L
- `COUILoadingButton` PWA·J·L
- `DescButtonTextSpan` W
- `PopupGradientBackgroundHelper` W
- `SimpleButtonGroupCtrl` W
- `SingleButtonWrap` W
- `StrokeEffectCustomParams` PW·J
- `a` PA
- `b` P·J
- `c` P·J
- `d` P·J
- `e` P·J
- `f` P·J
- `g` P·J
- `h` P
- `i` P·J
- `j` P·J
- `k` P·J

</details>

<details>
<summary>com.coui.appcompat.button.listener（2）</summary>

- `OnSizeChangeListener` W
- `OnTextChangeListener` W

</details>

<details>
<summary>com.coui.appcompat.buttonBar（1）</summary>

- **`COUIButtonBarLayout`** PWA·J·L

</details>

<details>
<summary>com.coui.appcompat.calendar（18）</summary>

- `COUICalendarDayPickerView` P·J·L
- `COUICalendarDayViewPager` P·J·L
- `COUICalendarPicker` P·J
- `COUICalendarViewAnimator` P·J·L
- `COUICalendarYearView` P·J·L
- `COUIDateMonthView` P·J·L
- `a` P·J
- `b` P·J
- `c` P·J
- `d` P·J
- `e` P·J
- `f` P·J
- `g` P·J
- `h` P·J
- `i` P·J
- `j` P·J
- `k` P·J
- `l` P·J

</details>

<details>
<summary>com.coui.appcompat.card（22）</summary>

- `AnimDisplayInfo` P·J
- `BaseCardInstructionAdapter` PW·J
- `BaseCardItemDecoration` P·J
- `BaseDisplayInfo` PW·J
- **`COUICardButtonPreference`** PWA·J
- **`COUICardEntrancePreference`** PWA·J
- **`COUICardInstructionPreference`** PWA·J
- `COUIMutableSizeScrollView` PWA·J·L
- `COUIPressFeedbackJumpPreference` PWA·J
- `CardButtonDecoration` P·J
- `CardEntranceDecoration` P·J
- `CardEntranceSpanSizeLookup` P·J
- `CardInstructionDescriptionAdapter` PW·J
- `CardInstructionDescriptionAdapterKt` P·J
- `CardInstructionSelectorAdapter` PW·J
- `CardMargin` P·J
- `CardPosition` P·J
- `CardPositionPredicate` P·J
- `ImageDisplayInfo` P·J
- `a` PA
- `b` PA·J
- `c` A

</details>

<details>
<summary>com.coui.appcompat.cardView（4）</summary>

- `COUIShadowCardView` PA·J·L
- `a` P·J
- `b` P·J
- `c` P·J

</details>

<details>
<summary>com.coui.appcompat.cardlist（2）</summary>

- `COUICardListHelper` W
- `COUICardListSelectedItemLayout` PWA·J·L

</details>

<details>
<summary>com.coui.appcompat.cardview（11）</summary>

- `COUICardView` PWA·L
- `CardViewApi21Impl` W
- `CardViewDelegate` W
- `CardViewImpl` W
- `RoundRectDrawable` W
- `RoundRectDrawableWithShadow` W
- `d` P
- `e` P
- `f` P
- `g` P
- `h` P

</details>

<details>
<summary>com.coui.appcompat.causticshadow（1）</summary>

- `COUICausticShadowEffect` PW·J

</details>

<details>
<summary>com.coui.appcompat.checkbox（2）</summary>

- `COUICheckBox` PWA·J·L
- `a` P

</details>

<details>
<summary>com.coui.appcompat.checklayout（1）</summary>

- **`CheckableLayout`** PWA·J·L

</details>

<details>
<summary>com.coui.appcompat.chip（41）</summary>

- `COUICheckable` W
- **`COUICheckableGroup`** W
- `COUIChip` PW·J·L
- `COUIChipDrawable` W
- **`COUIChipGroup`** PW·J·L
- **`COUIChipGroupEditText`** PW·J
- `COUIChipTab` PW·J·L
- `COUIChipTabDrawable` W
- `COUIChipTabGroup` PW·J·L
- `COUIChipTabGroupFragmentMediator` P·J
- `COUIChipTabLayout` P·J
- `ChipMaskHorizontalScrollView` PW·J·L
- `a` P·J
- `a0` P
- `b` P·J
- `b0` P·J
- `c` P·J
- `c0` P
- `d` P
- `e` P
- `f` P·J
- `g` P·J
- `h` P·J
- `i` P·J
- `j` P·J
- `k` P
- `l` P·J
- `m` P
- `n` P·J
- `o` P·J
- `p` P
- `q` P·J
- `r` P·J
- `s` P·J
- `t` P
- `u` P·J
- `v` P
- `w` P
- `x` P·J
- `y` P
- `z` P·J

</details>

<details>
<summary>com.coui.appcompat.clickablespan（2）</summary>

- **`COUIClickableSpan`** W
- `a` P·J

</details>

<details>
<summary>com.coui.appcompat.completeview（1）</summary>

- **`COUICompleteStateView`** A

</details>

<details>
<summary>com.coui.appcompat.contextutil（1）</summary>

- `COUIContextUtil` W

</details>

<details>
<summary>com.coui.appcompat.couiswitch（5）</summary>

- `COUISwitch` PWA·J·L
- `a` P·J
- `b` P·J
- `c` P·J
- `d` P·J

</details>

<details>
<summary>com.coui.appcompat.couiswitch.olivelink（2）</summary>

- `COUISwitchParams` PW·J
- `COUISwitchParamsExtKt` PW·J

</details>

<details>
<summary>com.coui.appcompat.darkmode（2）</summary>

- `COUIDarkModeHelper` W
- `COUIDarkModeUtil` W

</details>

<details>
<summary>com.coui.appcompat.dialog（33）</summary>

- `AppFeatureUtil` W
- `COUIAlertDialogBuilder` W
- `COUIAlertDialogOverlayHelper` WA
- `COUIBottomAlertDialogAdjustUtil` W
- **`COUIGuideLayoutContentView`** PA·J
- **`COUIRotatingDialogBuilder`** W
- **`COUISecurityAlertDialogBuilder`** W
- `a` PA·J
- `b` PA·J
- `c` P
- `d` P
- `e` P·J
- `f` P·J
- `g` P·J
- `h` P·J
- `i` P·J
- `j` P
- `k` P
- `l` P·J
- `m` P·J
- `n` P·J
- `o` P
- `p` P
- `q` P
- `r` P·J
- `s` P·J
- `t` P·J
- `u` P·J
- `v` P
- `w` P·J
- `x` P·J
- `y` P·J
- `z` P·J

</details>

<details>
<summary>com.coui.appcompat.dialog.adapter（2）</summary>

- `ChoiceListAdapter` W
- `SummaryAdapter` W

</details>

<details>
<summary>com.coui.appcompat.dialog.olivelink（2）</summary>

- `DialogShadowEdgeParams` PW·J
- `DialogShadowEdgeParamsExtKt` PW·J

</details>

<details>
<summary>com.coui.appcompat.dialog.widget（8）</summary>

- `COUIAlertDialogClipCornerLinearLayout` PA·J·L
- `COUIAlertDialogMaxLinearLayout` PWA·J·L
- `COUIAlertDialogMaxScrollView` PA·J
- `COUIAlertDialogMessageView` PWA·J·L
- `COUIAlertDialogRootLayout` WA·L
- `COUIDialogTitle` PWA·J·L
- `COUIMaxHeightNestedScrollView` PWA·J·L
- `a` P·J

</details>

<details>
<summary>com.coui.appcompat.edittext（35）</summary>

- **`COUICardMultiInputView`** PA·J·L
- **`COUICardSingleInputView`** PA·J·L
- **`COUICheckBoxPwd`** PWA·J·L
- `COUICodeInputView` PA·J
- `COUICutoutDrawable` W
- `COUIEditText` PWA·J·L
- **`COUIErrorEditTextHelper`** W
- `COUIInputView` PWA·J·L
- **`COUIScrolledEditText`** PWA·J
- `CustomEditTextSpan` W
- `RegexUtils` W
- `a` PA·J
- `b` PA·J
- `c` PA·J
- `d` PA·J
- `e` PA·J
- `f` PA·J
- `g` P·J
- `h` P·J
- `i` P·J
- `j` P·J
- `k` P·J
- `l` P·J
- `m` P·J
- `n` P·J
- `o` P·J
- `p` P·J
- `q` P·J
- `r` P·J
- `s` P
- `t` P·J
- `u` P·J
- `v` P·J
- `w` P·J
- `x` P·J

</details>

<details>
<summary>com.coui.appcompat.effect（2）</summary>

- `COUIMaterialThemeBlurEffect` PWA·J
- `a` A

</details>

<details>
<summary>com.coui.appcompat.emptyview（2）</summary>

- `COUIEmptyStateView` PA·J·L
- **`EmptyStateAnimView`** PA·J·L

</details>

<details>
<summary>com.coui.appcompat.expandable（6）</summary>

- **`COUIExpandableListView`** P·J
- **`COUIExpandableRecyclerView`** P·J·L
- `ExpandableRecyclerConnector` P·J
- `a` P·J
- `b` P·J
- `c` P·J

</details>

<details>
<summary>com.coui.appcompat.floatingactionbutton（7）</summary>

- `COUIFABShadowUtils` W
- `COUIFloatingButton` W
- **`COUIFloatingButtonItem`** W
- **`COUIFloatingButtonLabel`** W
- `COUIFloatingButtonSeamlessImpl` W
- `FloatingButtonWrapper` W·L
- `ViewGroupUtils` W

</details>

<details>
<summary>com.coui.appcompat.grid（10）</summary>

- **`COUIGridLayout`** PWA·J
- **`COUIListDetailView`** PWA·J
- `COUIPercentUtils` PWA·J
- **`COUIPercentWidthConstraintLayout`** PWA·J·L
- **`COUIPercentWidthFrameLayout`** PWA·J·L
- **`COUIPercentWidthLinearLayout`** PWA·J·L
- **`COUIPercentWidthListView`** PWA·J·L
- **`COUIPercentWidthRecyclerView`** PWA·J·L
- **`COUIPercentWidthRelativeLayout`** PWA·J·L
- `COUIResponsiveUtils` PWA·J

</details>

<details>
<summary>com.coui.appcompat.imageview（1）</summary>

- `COUIRoundImageView` PWA·J·L

</details>

<details>
<summary>com.coui.appcompat.indicator（2）</summary>

- **`COUIPageIndicator`** PWA·J·L
- **`COUIPageIndicator2`** PWA·J·L

</details>

<details>
<summary>com.coui.appcompat.input（15）</summary>

- `COUIInputListSelectedItemLayout` PWA·J·L
- **`COUILockScreenPwdInputLayout`** PA·J
- **`COUILockScreenPwdInputView`** PWA·J·L
- `InnerShadowHelper` W
- `a` P·J
- `b` P
- `c` P·J
- `d` P·J
- `e` P·J
- `f` P·J
- `g` P·J
- `h` P·J
- `i` P
- `j` P
- `k` P·J

</details>

<details>
<summary>com.coui.appcompat.itemview（1）</summary>

- `COUIBaseListItemView` PA·J·L

</details>

<details>
<summary>com.coui.appcompat.list（7）</summary>

- **`COUIForegroundListView`** PWA·J·L
- `COUIListView` PWA·J
- `COUIListViewCompat` PA·J
- `ConfigurationChangedListener` W
- `IListSelectedItem` W
- `a` P·J
- `b` P·J

</details>

<details>
<summary>com.coui.appcompat.log（1）</summary>

- `COUILog` W

</details>

<details>
<summary>com.coui.appcompat.material.bottomnavigation（3）</summary>

- `BottomNavigationItemView` PA·J
- `BottomNavigationMenuView` PA·J
- **`BottomNavigationView`** PA·J

</details>

<details>
<summary>com.coui.appcompat.material.navigation（8）</summary>

- `NavigationBarItemView` PA·J
- `NavigationBarMenuView` PA·J
- `NavigationBarPresenter` PA·J
- `NavigationBarView` PA·J
- `NavigationView` PA·J
- `a` P·J
- `b` P·J
- `c` P·J

</details>

<details>
<summary>com.coui.appcompat.material.navigationrail（3）</summary>

- `NavigationRailMenuView` PA·J
- `NavigationRailView` PA·J
- `a` P·J

</details>

<details>
<summary>com.coui.appcompat.math（1）</summary>

- `COUIMathUtils` W

</details>

<details>
<summary>com.coui.appcompat.navigationrail（3）</summary>

- `COUINavigationRailItemView` P·J
- `COUINavigationRailMenuView` P·J
- **`COUINavigationRailView`** P·J

</details>

<details>
<summary>com.coui.appcompat.orientationutil（1）</summary>

- `COUIOrientationUtil` W

</details>

<details>
<summary>com.coui.appcompat.panel（30）</summary>

- `COUIAbsPanelAdjustResizeHelper` PWA·J
- `COUIBottomSheetBehavior` PWA·J
- **`COUIBottomSheetChoiceListAdapter`** PWA·J
- `COUIBottomSheetDialog` PWA·J
- `COUIBottomSheetDialogFragment` PWA·J
- `COUIDraggableVerticalLinearLayout` PWA·J
- **`COUIGuideBehavior`** PWA·J
- **`COUIListBottomSheetDialog`** PWA·J
- `COUIMaxHeightDraggableVerticalLinearLayout` PWA·J
- `COUINavigationBarUtil` PWA·J
- `COUIPanelAdjustResizeHelper` PWA·J
- `COUIPanelAdjustResizeHelperAfterR` PWA·J
- `COUIPanelAdjustResizeHelperBeforeR` PWA·J
- `COUIPanelBarView` PWA·J·L
- `COUIPanelContentLayout` PWA·J·L
- `COUIPanelDragListener` PWA·J
- `COUIPanelFragment` PWA·J
- `COUIPanelMultiWindowUtils` PWA·J
- `COUIPanelPercentFrameLayout` PWA·J·L
- `COUIPanelPressHelper` PWA·J
- `COUIPanelPullUpListener` PWA·J
- `COUIViewDragHelper` PWA·J
- `COUIViewMarginUtil` PWA·J
- `IgnoreWindowInsetsFrameLayout` PWA·J·L
- `a` P·J
- `b` P
- `c` P
- `d` P
- `e` P
- `f` P

</details>

<details>
<summary>com.coui.appcompat.picker（18）</summary>

- **`COUIDatePicker`** PA·J·L
- **`COUILunarDatePicker`** PA·J
- `COUINumberPicker` PWA·J·L
- **`COUITimeLimitPicker`** PWA·J·L
- **`COUITimePicker`** PA·J
- `NumberPickerHandlerThread` W
- `a` PA·J
- `b` PA·J
- `c` PA·J
- `d` PA·J
- `e` PA·J
- `f` PA·J
- `g` PA·J
- `h` PA·J
- `i` PA·J
- `j` PA·J
- `k` P·J
- `l` P·J

</details>

<details>
<summary>com.coui.appcompat.poplist（97）</summary>

- `BasePopupMenuAnimationController` W
- **`COUIClickSelectMenu`** W
- `COUIPopupListWindow` W
- `COUIPopupListWindow-IA` W
- `COUIPopupMenuRootView` PWA·J
- `COUIPopupWindow` PWA·J
- `COUISubMenuClickListener` W
- **`COUITouchListView`** PWA·J·L
- `COUITouchListView-IA` W
- **`COUITouchRecyclerView`** PWA·J·L
- `DefaultAdapter` W
- `DefaultScreenAnimationController` W
- `ListItemMaskEffectDrawable` W
- `MenuRotationHelper` W
- `MixedPopupListAdapter` W
- `PopupListItem` W
- `PopupMenuConfigRule` W
- `PopupMenuControlRule` W
- `PopupMenuDomain` W
- `PopupMenuLocateHelper` W
- `PopupMenuRtAnimations` W
- `PopupMenuRule` W
- `PopupMenuRuleExecutor` W
- `PreciseClickHelper` W
- `RegionBasedLongPressDetector` W
- `RoundFrameLayout` PWA·J·L
- `SmallScreenAnimationController` W
- `WindowSpacingControlHelper` PW·J
- `a` PA
- `a0` P
- `a1` P·J
- `b` PA
- `b0` P
- `b1` P·J
- `c` PA·J
- `c0` P
- `c1` P·J
- `d` PA
- `d0` P·J
- `d1` P·J
- `e` PA·J
- `e0` P·J
- `e1` P·J
- `f` PA·J
- `f0` P·J
- `f1` P·J
- `g` PA·J
- `g0` P·J
- `g1` P·J
- `h` PA·J
- `h0` P
- `h1` P·J
- `i` PA·J
- `i0` P·J
- `i1` P
- `j` PA·J
- `j0` P·J
- `j1` P·J
- `k` PA·J
- `k0` P·J
- `k1` P
- `l` PA·J
- `l0` P·J
- `l1` P
- `m` PA
- `m0` P·J
- `m1` P·J
- `n` P·J
- `n0` P·J
- `n1` P
- `o` P·J
- `o0` P
- `o1` P·J
- `p` P
- `p0` P·J
- `p1` P·J
- `q` P
- `q0` P·J
- `q1` P·J
- `r` P·J
- `r0` P·J
- `s` P·J
- `s0` P·J
- `t` P·J
- `t0` P·J
- `u` P·J
- `u0` P·J
- `v` P·J
- `v0` P·J
- `w` P·J
- `w0` P·J
- `x` P·J
- `x0` P·J
- `y` P·J
- `y0` P·J
- `z` P·J
- `z0` P·J

</details>

<details>
<summary>com.coui.appcompat.preference（61）</summary>

- `COUIActivityDialogFragment` W
- **`COUIActivityDialogPreference`** PWA·J
- **`COUIBottomPreference`** PWA·J
- **`COUIButtonPreference`** PWA·J
- `COUICardListWithDividerItemLayout` PA·J
- `COUICardSupportInterface` W
- **`COUICheckBoxPreference`** PWA·J
- **`COUICheckBoxPreferenceCategory`** PWA·J
- **`COUICheckBoxWithDividerPreference`** PWA·J
- `COUICheckedLinearLayout` PWA·J
- `COUICustomLinearLayoutForPreference` PWA·J·L
- `COUICustomListSelectedLinearLayout` PWA·J·L
- **`COUIEditTextPreference`** PWA·J
- `COUIEditTextPreferenceDialogFragment` W
- `COUIHalfHeightHorizontalPaddingLinearLayout` PWA·J·L
- **`COUIInputPreference`** PWA·J
- **`COUIJumpPreference`** PWA·J
- **`COUIListPreference`** PWA·J
- `COUIListPreferenceDialogFragment` W
- **`COUILoadInstallProgressPreference`** PWA·J
- **`COUILoadingPreferenceCategory`** PWA·J
- **`COUIMarkPreference`** PWA·J
- **`COUIMarkWithDividerPreference`** PWA·J
- **`COUIMenuPreference`** PWA·J
- **`COUIMultiSelectListPreference`** PWA·J
- **`COUIMultiSelectListPreferenceDialogFragment`** W
- **`COUIPagerFooterPreference`** PWA·J
- **`COUIPagerHeaderPreference`** PWA·J
- `COUIPreference` PWA·J
- `COUIPreferenceCategory` PWA·J
- `COUIPreferenceFragment` W
- `COUIPreferenceItemDecoration` W
- `COUIPreferenceUtils` W
- `COUIPreferenceWithAppbarFragment` W
- `COUIRecommendedDrawable` W
- **`COUIRecommendedPreference`** PWA·J
- **`COUISlideSelectPreference`** PWA·J
- **`COUISpannablePreference`** PWA·J
- **`COUIStatusSwitchingPreference`** PWA·J
- **`COUIStepperPreference`** PWA·J
- **`COUISwitchLoadingPreference`** PWA·J
- **`COUISwitchPreference`** PWA·J
- `COUISwitchPreferenceClickHelper` W
- `COUISwitchPreferenceCompat` PWA·J
- `COUISwitchTouchEventDelegate` W
- **`COUISwitchWithDividerPreference`** PWA·J
- `ListSelectedItemLayout` PWA·J·L
- `a` PA·J
- `b` PA·J
- `c` PA·J
- `d` PA·J
- `e` PA·J
- `f` PA·J
- `g` P·J
- `h` P·J
- `i` P·J
- `j` P·J
- `k` P·J
- `l` P·J
- `m` P·J
- `n` P·J

</details>

<details>
<summary>com.coui.appcompat.pressfeedback（11）</summary>

- `COUIPressFeedbackAnimator` W
- `COUIPressFeedbackHelper` W
- `COUIPressFeedbackUnit` W
- `IPressParams` P·J
- `PressParamDefaults` P·J
- `PressParams` P·J
- `PressParamsSpringData` P·J
- `a` P·J
- `b` P
- `c` P·J
- `d` P·J

</details>

<details>
<summary>com.coui.appcompat.progressbar（25）</summary>

- `COUICircleProgressBar` PA·J·L
- `COUICircularProgressBar` PA·J·L
- **`COUICompProgressIndicator`** PWA·J·L
- `COUIHorizontalProgressBar` PWA·J·L
- **`COUIInstallLoadProgress`** PWA·J·L
- **`COUILoadProgress`** PWA·J
- `COUILoadingView` PWA·J·L
- **`COUILottieLoadingView`** PA·J·L
- `a` PA
- `b` PA
- `c` PA·J
- `d` PA·J
- `e` PA·J
- `f` P·J
- `g` P·J
- `h` P
- `i` P·J
- `j` P·J
- `k` P·J
- `l` P·J
- `m` P·J
- `n` P·J
- `o` P·J
- `p` P·J
- `q` P·J

</details>

<details>
<summary>com.coui.appcompat.recyclerview（4）</summary>

- `a` P·J
- `b` P·J
- `c` P·J
- `d` P·J

</details>

<details>
<summary>com.coui.appcompat.reddot（7）</summary>

- `COUIHintRedDot` PWA·J·L
- `COUIHintRedDotHelper` W
- `COUIRedDotFrameLayout` PA·J·L
- `a` P·J
- `b` P·J
- `c` P·J
- `d` P·J

</details>

<details>
<summary>com.coui.appcompat.rippleutil（3）</summary>

- `COUIPressMaskDrawable` W
- `COUIPressRippleDrawable` W
- `COUIRippleDrawableUtil` W

</details>

<details>
<summary>com.coui.appcompat.rotateview（1）</summary>

- **`COUIRotateView`** P·J·L

</details>

<details>
<summary>com.coui.appcompat.roundRect（3）</summary>

- `COUIRoundDrawable` W
- `COUIRoundRectUtil` W
- `COUIShapePath` W

</details>

<details>
<summary>com.coui.appcompat.roundcorner（1）</summary>

- `RoundCornerUtil` W

</details>

<details>
<summary>com.coui.appcompat.scanview（6）</summary>

- **`COUIFullscreenScanView`** A
- **`FinderView`** A
- **`RotateLottieAnimationView`** A·L
- `ScanViewRotateHelper` A
- `a` A
- `b` A

</details>

<details>
<summary>com.coui.appcompat.scroll（11）</summary>

- `COUIFlingLocateHelper` W
- `COUIGradualStopHelper` W
- `COUIGradualStopOverScroller` W
- `COUIIOverScroller` W
- `COUILocateOverScroller` W
- `COUINestedScrollableChild` PA·J
- `COUINestedScrollableHost` PWA·J·L
- `COUIScrollViewProxy` W
- `COUlFrameRateScrollSceneHelper` W
- `IScrollableView` W
- `SpringOverScroller` W

</details>

<details>
<summary>com.coui.appcompat.scroll.impl（6）</summary>

- `COUICVPScrollViewProxy` W
- `COUINSVScrollViewProxy` W
- `COUIRVScrollViewProxy` W
- `COUISVScrollViewProxy` W
- `COUIVP2ScrollViewProxy` W
- `COUIVPScrollViewProxy` W

</details>

<details>
<summary>com.coui.appcompat.scrollbar（1）</summary>

- `COUIScrollBar` W

</details>

<details>
<summary>com.coui.appcompat.scrollview（3）</summary>

- `COUIHorizontalScrollView` PWA·J·L
- `COUINestedScrollView` PWA·J·L
- `COUIScrollView` PWA·J·L

</details>

<details>
<summary>com.coui.appcompat.searchview（41）</summary>

- **`COUIHintAnimationLayout`** PWA·J·L
- `COUISearchBar` PWA·J·L
- `COUISearchView` PWA·J·L
- `COUISearchViewAnimate` PA·J·L
- `CustomWindowInsetsAnimationControlListener` PW·J
- `ImeInsetsAnimationCallback` P·J
- `SearchBarBackgroundView` PWA·J
- `SearchBarFunctionButton` PWA·J
- `SearchBarIconButton` PWA·J
- `SearchBarParamProvider` W
- `a` PA·J
- `a0` P·J
- `b` PA·J
- `b0` P·J
- `c` PA·J
- `c0` P·J
- `d` PA·J
- `d0` P·J
- `e` PA
- `e0` P·J
- `f` PA·J
- `g` PA
- `h` P·J
- `i` P
- `j` P
- `k` P·J
- `l` P·J
- `m` P·J
- `n` P·J
- `o` P·J
- `p` P·J
- `q` P·J
- `r` P·J
- `s` P·J
- `t` P·J
- `u` P·J
- `v` P·J
- `w` P·J
- `x` P
- `y` P·J
- `z` P·J

</details>

<details>
<summary>com.coui.appcompat.searchview.params（13）</summary>

- `IconCollapseToNormalParams` PW·J
- `IconCollapseToNormalParamsHigh` PW·J
- `IconCollapseToNormalParamsLow` PW·J
- `IconExpandToEditParams` PW·J
- `IconExpandToEditParamsHigh` PW·J
- `IconExpandToEditParamsLow` PW·J
- `SearchBarParamDefaults` P·J
- `StateChangedToEditParams` PW·J
- `StateChangedToEditParamsHigh` PW·J
- `StateChangedToEditParamsLow` PW·J
- `StateChangedToNormalParams` PW·J
- `StateChangedToNormalParamsHigh` PW·J
- `StateChangedToNormalParamsLow` PW·J

</details>

<details>
<summary>com.coui.appcompat.searchview.params.olivelink（9）</summary>

- `IconCollapseToNormalParamsHigh` PW·J
- `IconCollapseToNormalParamsLow` PW·J
- `IconExpandToEditParamsHigh` PW·J
- `IconExpandToEditParamsLow` PW·J
- `OliveLinkParamConstants` P·J
- `StateChangedToEditParamsHigh` PW·J
- `StateChangedToEditParamsLow` PW·J
- `StateChangedToNormalParamsHigh` PW·J
- `StateChangedToNormalParamsLow` PW·J

</details>

<details>
<summary>com.coui.appcompat.seekbar（20）</summary>

- **`COUIIconSeekBar`** PA·J
- `COUIIntentSeekBar` P·J
- `COUISectionSeekBar` P·J
- `COUISeekBar` P·J
- **`COUIVerticalSeekBar`** P·J
- `IntentSeekBarSize` P·J
- `PlaybackState` P·J
- `a` P
- `b` P
- `c` P·J
- `d` P·J
- `e` P·J
- `f` P·J
- `g` P·J
- `h` P·J
- `i` P·J
- `j` P·J
- `k` P·J
- `l` P·J
- `m` P·J

</details>

<details>
<summary>com.coui.appcompat.seekbar.animation（19）</summary>

- `ClickAnimationHandler` P·J
- `FlexibleFollowHandHandler` P·J
- `IAnimationHandler` P·J
- `LoadingDragReturnHandler` P·J
- `PhysicsAnimationHandler` P·J
- `SectionAnimationHandler` P·J
- `StandardAnimationHandler` P·J
- `ThumbStateAnimationHandler` P·J
- `a` P
- `b` P·J
- `c` P
- `d` P
- `e` P
- `f` P
- `g` P
- `h` P
- `i` P
- `j` P
- `k` P

</details>

<details>
<summary>com.coui.appcompat.seekbar.core（7）</summary>

- `COUISeekBarAdvanced` P·J
- `COUISeekBarCore` P·J
- `ICOUISeekBar` P·J
- `SeekBarState` P·J
- `a` P
- `b` P
- `c` P

</details>

<details>
<summary>com.coui.appcompat.seekbar.effect（26）</summary>

- `BlurBlendEffectRenderer` P·J
- `ConicLightEffectParams` P·J
- `ConicLightEffectRenderer` P·J
- `DeformationEffectParams` P·J
- `DeformationEffectRenderer` P·J
- `DrawPhase` P·J
- `EffectChainManager` P·J
- `EffectParams` P·J
- `GlitterEffectParams` P·J
- `GlitterEffectRenderer` P·J
- `IEffectRenderer` P·J
- `LoadingEffectParams` P·J
- `LoadingEffectRenderer` P·J
- `SpotLightEffectRenderer` P·J
- `TouchMotionEffectRenderer` P·J
- `a` P
- `b` P
- `c` P
- `d` P
- `e` P
- `f` P
- `g` P
- `h` P
- `i` P
- `j` P
- `k` P

</details>

<details>
<summary>com.coui.appcompat.seekbar.feedback（1）</summary>

- `VibrationFeedbackHandler` P·J

</details>

<details>
<summary>com.coui.appcompat.seekbar.handler（3）</summary>

- `HorizontalOrientationHandler` P·J
- `IOrientationHandler` P·J
- `VerticalOrientationHandler` P·J

</details>

<details>
<summary>com.coui.appcompat.seekbar.listener（2）</summary>

- `DeformedValueBean` P·J
- `OnDeformedListener` P·J

</details>

<details>
<summary>com.coui.appcompat.seekbar.olivelink（2）</summary>

- `COUIIntentSeekBarParams` P·J
- `COUIIntentSeekBarParamsExtKt` P·J

</details>

<details>
<summary>com.coui.appcompat.seekbar.renderer（13）</summary>

- `DrawableCapableThumbRenderer` P·J
- `IProgressRenderer` P·J
- `IThumbRenderer` P·J
- `IntentConicProgressRenderer` P·J
- `IntentThumbRenderer` P·J
- `SecondaryProgressRenderer` P·J
- `SectionProgressRenderer` P·J
- `StandardProgressRenderer` P·J
- `StandardThumbRenderer` P·J
- `TexturedThumbRenderer` P·J
- `a` P
- `b` P·J
- `c` P

</details>

<details>
<summary>com.coui.appcompat.seekbar.shader（6）</summary>

- `BaseShaderInterface` P·J
- `ConicLightDrawable` P·J
- `ConicLightPaintHost` P·J
- `ConicLightPaintHostDrawer` P·J
- `ConicLightShaderParams` P·J
- `IConicLightDrawer` P·J

</details>

<details>
<summary>com.coui.appcompat.segmentbutton（3）</summary>

- `COUISegmentButtonLayout` PW·J·L
- `a` P·J
- `b` P·J

</details>

<details>
<summary>com.coui.appcompat.shadowedge（13）</summary>

- `COUIShadowEdgeDrawable` PWA·J
- `GradientStrokeStyleHolder` P·J
- `GradientStrokeStyleKt` PW·J
- `GradientStrokeStyleMapper` PW·J
- `GradientStrokeStylePresets` PW·J
- `GradientStrokeStyleSpec` PW·J
- `IShadowEdgeEffect` PW·J
- `InnerShadowStyleHolder` P·J
- `InnerShadowStyleKt` PW·J
- `InnerShadowStyleMapper` PW·J
- `InnerShadowStylePresets` PW·J
- `InnerShadowStyleSpec` PW·J
- `ShadowEdgeShader` PW·J

</details>

<details>
<summary>com.coui.appcompat.shadowedge.agsl（1）</summary>

- `ShadowEdge` PWA·J

</details>

<details>
<summary>com.coui.appcompat.sidenavigation（2）</summary>

- **`COUISideNavigationBar`** P·J
- `a` P·J

</details>

<details>
<summary>com.coui.appcompat.sidepane（5）</summary>

- **`COUISidePaneLayout`** P·J
- `a` P·J
- `b` P·J
- `c` P·J
- `d` P·J

</details>

<details>
<summary>com.coui.appcompat.slideview（6）</summary>

- `AbsListViewUtil` P·J
- `COUIDeleteAnimation` P·J
- **`COUISlideCollapseAnimation`** P·J
- **`COUISlideDeleteAnimation`** P·J
- **`COUISlideMenuItem`** P·J
- **`COUISlideView`** P·J

</details>

<details>
<summary>com.coui.appcompat.snackbar（13）</summary>

- **`COUICustomSnackBar`** PA·J
- **`COUINotificationSnackBar`** PWA·J·L
- `COUISnackBar` PWA·J·L
- `Type` W
- `a` P·J
- `b` P·J
- `c` P·J
- `d` P·J
- `e` P·J
- `f` P·J
- `g` P·J
- `h` P·J
- `i` P·J

</details>

<details>
<summary>com.coui.appcompat.soundloadutil（2）</summary>

- `COUIAsyncSoundUtil` W
- `COUISoundLoadUtil` W

</details>

<details>
<summary>com.coui.appcompat.spotlight（6）</summary>

- `COUISpotLightEffect` PWA·J
- `COUISpotLightEffectDrawable` PW·J
- `ISpotLightEffect` PW·J
- `SpotLightShader` PW·J
- `a` PA·J
- `b` P·J

</details>

<details>
<summary>com.coui.appcompat.spotlight.agsl（1）</summary>

- `SpotLight` P·J

</details>

<details>
<summary>com.coui.appcompat.springchain（8）</summary>

- `COUIChainDecorator` P·J
- `COUIChainItem` P·J
- **`COUIGridSpringChain`** P·J
- **`COUIGridSpringChainItem`** P·J
- **`COUIGridSpringChainScrollView`** P·J
- `ICOUIGridSpringChainViewGroup` P·J
- `a` P·J
- `b` P·J

</details>

<details>
<summary>com.coui.appcompat.springchain.api（3）</summary>

- `IChainItem` P·J
- `ICheckViewEdge` P·J
- `ISpringUpdateListener` P·J

</details>

<details>
<summary>com.coui.appcompat.state（16）</summary>

- `COUIMaskEffectDrawable` W
- `COUIMaskRippleDrawable` W
- `COUIStateEffectDrawable` W
- `COUIStrokeDrawable` W
- `COUIViewStateController` W
- `DrawableStateManager` W
- `DrawableStateProxy` W
- `IStateEffect` W
- `PaddingProcessor` W
- `Processor` W
- `RippleStatefulDrawable` W
- `SizeProcessor` W
- `StateEffectAnimator` W
- `StatefulDrawable` W
- `StatefulDrawableListener` W
- `TextSizeProcessor` W

</details>

<details>
<summary>com.coui.appcompat.statelistutil（1）</summary>

- `COUIStateListUtil` W

</details>

<details>
<summary>com.coui.appcompat.statement（24）</summary>

- **`COUICheckBoxItemView`** PA·J
- `COUIComponentMaxHeightScrollView` PWA·J·L
- **`COUIFullPageStatement`** PWA·J·L
- **`COUIIndividualStatementDialog`** P·J
- `COUILinkMovementMethod` PW·J
- `COUIMaxHeightScrollView` PWA·J·L
- `COUIStatementClickableSpan` PW·J
- `COUIStatementPanelStateChangeListener` PW·J
- **`COUIUserStatementDialog`** PW·J
- `PrivacyItem` P·J
- `a` PA·J
- `b` PA·J
- `c` PA·J
- `d` PA·J
- `e` P·J
- `f` P·J
- `g` P·J
- `h` P·J
- `i` P·J
- `j` P·J
- `k` P
- `l` P
- `m` P·J
- `n` P·J

</details>

<details>
<summary>com.coui.appcompat.statusbar（1）</summary>

- `COUIStatusBarResponseUtil` W

</details>

<details>
<summary>com.coui.appcompat.stepper（6）</summary>

- `COUIStepperView` PWA·J·L
- `LongPressProxy` W
- `ObservableStep` W
- `OnStepChangeListener` W
- `a` P
- `b` P·J

</details>

<details>
<summary>com.coui.appcompat.tablayout（11）</summary>

- `COUIAnimationUtils` W
- **`COUIPercentTabWithSearchView`** PA·J
- `COUISlidingTabStrip` PWA·J
- `COUITab` W
- `COUITabItem` PA·J
- `COUITabLayout` PWA·J·L
- `COUITabView` PWA·J
- `a` P·J
- `b` P·J
- `c` P·J
- `d` P·J

</details>

<details>
<summary>com.coui.appcompat.tagview（2）</summary>

- `COUITagBackgroundView` PWA·J·L
- `COUITagView` PA·J

</details>

<details>
<summary>com.coui.appcompat.textutil（1）</summary>

- `COUIChangeTextUtil` W

</details>

<details>
<summary>com.coui.appcompat.textview（1）</summary>

- `COUITextView` PWA·J·L

</details>

<details>
<summary>com.coui.appcompat.textviewcompatutil（1）</summary>

- `COUITextViewCompatUtil` W

</details>

<details>
<summary>com.coui.appcompat.theme（5）</summary>

- `COUIComponentsViewInflater` PWA·J
- `COUIThemeOverlay` W
- `COUIThemeUtils` W
- `a` P·J
- `b` P·J

</details>

<details>
<summary>com.coui.appcompat.tintimageview（3）</summary>

- `COUITintImageView` PWA·J·L
- `COUITintManager` W
- `COUITintUtil` W

</details>

<details>
<summary>com.coui.appcompat.tips（3）</summary>

- **`COUICustomTopTips`** PWA·J
- **`COUIMarqueeTextView`** PWA·J·L
- `a` P

</details>

<details>
<summary>com.coui.appcompat.tips.def（8）</summary>

- `COUIDefaultTopTips` PWA·J·L
- `COUIDefaultTopTipsView` PWA·J
- `IDefaultTopTips` W
- `OnLinesChangedListener` W
- `a` P·J
- `b` P·J
- `c` P·J
- `d` P·J

</details>

<details>
<summary>com.coui.appcompat.tips.marquee（1）</summary>

- **`COUIMarqueeTopTips`** PWA·J·L

</details>

<details>
<summary>com.coui.appcompat.toolbar（45）</summary>

- `AppBarBlurHelper` PWA·J
- `AppBarBlurHelperKt` PWA·J
- `AppBarBlurOverlayBehavior` PWA·J·L
- `AppBarBlurOverlayView` PWA·J·L
- `AppBarBlurParams` PWA·J
- `AppBarBlurParamsExtKt` PWA·J
- `BaseTransitionController` PWA·J
- `COUIActionMenuItemView` PWA·J·L
- `COUIActionMenuView` PWA·J
- `COUICustomToolbar` PWA·J
- `COUIMaterialEffectType` WA
- `COUIRtlSpacingHelper` PWA·J
- `COUIToolbar` PWA·J·L
- `GradientBackgroundDrawable` PWA·J
- `ToolbarGroupTransitionController` PWA·J
- `ToolbarGroupTransitionParams` PWA·J
- `ToolbarGroupTransitionParamsExtKt` PWA·J
- `ToolbarMaterialEffectDelegate` PWA·J
- `ToolbarMaterialEffectResolver` WA
- `ToolbarMaterialHelper` PWA·J
- `ToolbarTextTransitionController` PWA·J
- `a` PA
- `b` PA
- `c` P
- `d` P
- `e` P
- `f` P
- `g` P
- `h` P
- `i` P
- `j` P
- `k` P
- `l` P
- `m` P
- `n` P
- `o` P
- `p` P
- `q` P
- `r` P
- `s` P
- `t` P
- `u` P
- `v` P
- `w` P
- `x` P

</details>

<details>
<summary>com.coui.appcompat.toolbar.collapsable（3）</summary>

- **`COUICollapsingPerceptionToolbarLayout`** PWA·J
- `OnToolbarLayoutScrollStateListener` PWA·J
- `a` P

</details>

<details>
<summary>com.coui.appcompat.toolbar.userfollow（3）</summary>

- **`COUIUserFollowView`** PWA·J
- **`COUIUserInfoToolbar`** PWA·J
- `IUserFollowView` PWA·J

</details>

<details>
<summary>com.coui.appcompat.touchhelper（1）</summary>

- `COUIViewExplorerByTouchHelper` W

</details>

<details>
<summary>com.coui.appcompat.touchsearchview（1）</summary>

- **`COUITouchSearchView`** A·L

</details>

<details>
<summary>com.coui.appcompat.uiutil（9）</summary>

- `AnimLevel` PWA·J
- `COUIBackgroundBlurBuilder` W
- `COUIWorkHandler` W
- `Domain` W
- `Executor` W
- `FollowHandManager` W
- `Rule` W
- `ShadowUtils` W
- `UIUtil` W

</details>

<details>
<summary>com.coui.appcompat.utils（2）</summary>

- `COUIDisplayUtil` PW·J
- `COUIDividerHelper` P·J

</details>

<details>
<summary>com.coui.appcompat.version（2）</summary>

- `COUICompatUtil` W
- `COUIVersionUtil` W

</details>

<details>
<summary>com.coui.appcompat.vibrateutil（1）</summary>

- `VibrateUtils` W

</details>

<details>
<summary>com.coui.appcompat.view（5）</summary>

- `COUICompatUtil` W
- `COUILinearLayout` PWA·J·L
- `COUIResponsiveGridMaskView` PA·J
- `MaterialResource` W
- `ViewNative` W

</details>

<details>
<summary>com.coui.appcompat.viewpager（14）</summary>

- `COUIAnimateLayoutChangeDetector` W
- `COUICompositeOnPageChangeCallback` W
- `COUIFakeDrag` W
- `COUIPageTransformerAdapter` W
- `COUIScrollEventAdapter` W
- `COUIViewPager2` PWA·J·L
- `a` PA·J
- `b` PA·J
- `c` P·J
- `d` P·J
- `e` P·J
- `f` P·J
- `g` P·J
- `h` P·J

</details>

<details>
<summary>com.coui.appcompat.viewpager.adapter（1）</summary>

- `a` P·J

</details>

<details>
<summary>com.coui.component.responsiveui（7）</summary>

- `IResponsiveUI` PWA·J
- `IResponsiveUIFeature` PWA·J
- `ResponsiveUI` PWA·J
- `ResponsiveUIFeature` PWA·J
- `ResponsiveUILog` PWA·J
- `ResponsiveUIModel` PWA·J
- `a` P·J

</details>

<details>
<summary>com.coui.component.responsiveui.breakpoints（1）</summary>

- `Breakpoints` PWA·J

</details>

<details>
<summary>com.coui.component.responsiveui.layoutgrid（6）</summary>

- `AccumulationCalculator` PWA·J
- `IColumnsWidthCalculator` PWA·J
- `ILayoutGrid` PWA·J
- `LayoutGrid` PWA·J
- `LayoutGridSystem` PWA·J
- `MarginType` PWA·J

</details>

<details>
<summary>com.coui.component.responsiveui.proxy（1）</summary>

- `ResponsiveUIProxy` PWA·J

</details>

<details>
<summary>com.coui.component.responsiveui.span（1）</summary>

- `SpanUtil` PWA·J

</details>

<details>
<summary>com.coui.component.responsiveui.status（6）</summary>

- `FoldingState` PWA·J
- `FoldingStateUtil` PWA·J
- `IWindowStatus` PWA·J
- `WindowFeature` PWA·J
- `WindowFeatureUtil` PWA·J
- `WindowStatus` PWA·J

</details>

<details>
<summary>com.coui.component.responsiveui.unit（2）</summary>

- `Dp` PWA·J
- `DpKt` PWA·J

</details>

<details>
<summary>com.coui.component.responsiveui.window（6）</summary>

- `ExtendHierarchy` PWA·J
- `LayoutGridWindowSize` PWA·J
- `WindowHeightSizeClass` PWA·J
- `WindowSizeClass` PWA·J
- `WindowTotalSizeClass` PWA·J
- `WindowWidthSizeClass` PWA·J

</details>

<details>
<summary>com.coui.iola（9）</summary>

- `BezierData` PW·J
- `ColorData` P·J
- `MediaData` P·J
- `OliveFloat` P·J
- `OliveInt` P·J
- `SpringData` PW·J
- `Vec2` P·J
- `Vec3` P·J
- `Vec4` P·J

</details>

<details>
<summary>com.coui.responsiveui.config（5）</summary>

- `ResponsiveUIConfig` W
- `UIConfig` PWA·J
- `UIScreenSize` W
- `a` PA·J
- `b` P·J

</details>
