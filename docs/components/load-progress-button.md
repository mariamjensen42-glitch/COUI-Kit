# LoadProgressButton 进度按钮

`com.itos.coui.button.LoadProgressButton` 将任务操作与确定进度放在同一个大号胶囊中。运行和暂停时，填充区域内外的文字分开着色，RTL 下从右侧填充。支持 API 31 及以上。

~~~kotlin
LoadProgressButton(
    text = label,
    state = taskState,
    progress = completed,
    maxProgress = total,
    onStateChangeRequest = { requested -> requestTaskState(requested) },
)
~~~

任务进度、标签和状态均由宿主提供。点击就绪、暂停或重试状态时请求运行，点击运行状态时请求暂停。宿主可先处理任务操作，再更新传入状态。上限必须为正，超出的进度按边界显示。

默认尺寸 296 × 44 dp，使用当前 COUI 控件强调色。传入 `acceptsAction = false` 可保留外观与按压反馈并拦截状态请求。传入 `enabled = false` 则使用禁用底色并关闭输入。

- [LoadProgressButton.kt](../../coui/src/main/java/com/itos/coui/button/LoadProgressButton.kt)
- [Demo 状态、进度与触摸示例](../../demo/src/main/java/com/itos/coui/demo/DemoLoadProgressButton.kt)
- [原厂进度按钮分支](../development/original-component-gaps.md#安装与下载进度按钮分支核对)
