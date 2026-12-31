# CardMultiInput 多行输入卡

`com.itos.coui.textfield.CardMultiInput` 适用于便签和反馈正文。组件使用固定视口，超出视口的文字可在卡片内滚动。支持 API 31 及以上。

~~~kotlin
var draft by rememberSaveable { mutableStateOf("") }

CardMultiInput(
    value = draft,
    onValueChange = { draft = it },
    placeholder = "请输入正文",
    maxLength = 300,
)
~~~

默认高 152 dp。空态占位最多显示三行。启用 `maxLength` 后，右下角按 UTF-16 长度显示计数，编辑到上限时短暂变色。省略上限时，计数区隐藏。超出的内容从尾部截去，截断会避开 UTF-16 代理对。宿主更新超长的 `value` 时，卡片显示截断结果，一次新的用户编辑会回传限制后的文字。

需要在同一张卡片中排列多个可独立编辑的字段时，使用 [TextField 和 Group](text-field.md#同卡可展开多行输入)。

- [CardMultiInput.kt](../../coui/src/main/java/com/itos/coui/textfield/CardMultiInput.kt)
- [Demo 输入、计数与滚动示例](../../demo/src/main/java/com/itos/coui/demo/DemoCardMultiInput.kt)
- [原厂多行输入分支](../development/original-component-gaps.md#多行卡片输入分支核对)
