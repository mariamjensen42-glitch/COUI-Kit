package com.itos.coui.dialog

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.itos.coui.backdrop.CouiBackdrop
import com.itos.coui.checkbox.Checkbox
import com.itos.coui.checkbox.CouiCheckboxDefaults
import com.itos.coui.effect.couiButtonFeedback
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Item
import com.itos.coui.menu.rememberCouiWindowBackdrop
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiTheme

/** 多选项。[value] 必须在选项间唯一且稳定。空白 [summary] 不占用布局空间。 */
data class CouiMultiChoiceItem<T : Any>(
    val value: T,
    val text: String,
    val enabled: Boolean = true,
    val summary: String? = null,
) {
    init {
        require(text.isNotBlank()) { "多选项文案不能为空" }
    }
}

/**
 * 受控多选弹窗。标题和底部操作区固定，说明和选项共用滚动区。
 *
 * 将弹窗留在组合中，由 [visible] 控制显隐。勾选只调用 [onItemCheckedChange]，传入选项值
 * 和目标勾选状态。宿主可用 [checkedValues] 保存草稿，在确认操作中提交。禁用项保留勾选显示，
 * 仅 [items] 中的值参与显示。返回和外点触发 [onDismissRequest]。
 *
 * @param actionRows 从上到下声明 0 至 4 行操作，行内从布局起始侧到末端排列。空列表隐藏操作区。
 * @param message 标题下、选项前的说明文字。为 null 或空白时省略。
 * @throws IllegalArgumentException 标题为空白、选项为空或存在重复值，或操作行超出范围或包含空行。
 */
@Composable
fun <T : Any> MultiChoiceDialog(
    modifier: Modifier = Modifier,
    visible: Boolean,
    title: String,
    items: List<CouiMultiChoiceItem<T>>,
    checkedValues: Set<T>,
    onItemCheckedChange: (value: T, checked: Boolean) -> Unit,
    onDismissRequest: () -> Unit,
    actionRows: List<List<CouiDialogAction>> = emptyList(),
    placement: CouiDialogPlacement = CouiDialogPlacement.Bottom,
    properties: DialogProperties = DialogProperties(usePlatformDefaultWidth = false, windowTitle = title),
    backdrop: CouiBackdrop? = rememberCouiWindowBackdrop(),
    dark: Boolean = CouiTheme.isDark,
    colors: CouiDialogColors = CouiDialogDefaults.themeColors(dark),
    material: CouiDialogMaterial? = if (backdrop != null && CouiDialogDefaults.isMaterialSupported())
        CouiDialogDefaults.material(dark) else null,
    themeTint: Color = CouiTheme.materialTintFor(dark),
    message: String? = null,
) {
    require(title.isNotBlank()) { "多选弹窗标题不能为空" }
    requireDialogActionRows(actionRows, minRows = 0)

    CouiDialogWindow(
        modifier = modifier,
        onDismissRequest = { if (visible) onDismissRequest() },
        colors = colors,
        dark = dark,
        placement = placement,
        properties = properties,
        material = material,
        backdrop = backdrop,
        visible = visible,
        themeTint = themeTint,
    ) {
        ChoiceDialogContent(title, message, actionRows, colors, dark, material != null, themeTint, visible) {
            MultiChoiceList(items, checkedValues, onItemCheckedChange, visible, dark, colors)
        }
    }
}

private val MultiChoiceRowPadding = PaddingValues(
    horizontal = CouiDialogDefaults.contentPadding,
    vertical = 10.dp,
)

@Composable
private fun <T : Any> MultiChoiceList(
    items: List<CouiMultiChoiceItem<T>>,
    checkedValues: Set<T>,
    onItemCheckedChange: (T, Boolean) -> Unit,
    interactive: Boolean,
    dark: Boolean,
    colors: CouiDialogColors,
) {
    require(items.isNotEmpty() && items.distinctBy { it.value }.size == items.size) {
        "多选弹窗需要至少一个选项，且选项值必须唯一"
    }
    val colorScheme = CouiTheme.colorSchemeFor(dark)
    val checkboxColors = CouiCheckboxDefaults.colors(colorScheme.checkboxAccent, dark)
    Column(Modifier.fillMaxWidth()) {
        items.forEachIndexed { index, item ->
            key(item.value) {
                val checked = item.value in checkedValues
                val enabled = interactive && item.enabled
                val interaction = remember { MutableInteractionSource() }
                Item(
                    modifier = Modifier
                        .couiButtonFeedback(dark, interaction, enabled, list = true)
                        .toggleable(checked, interaction, null, enabled, Role.Checkbox) { target ->
                            if (enabled) onItemCheckedChange(item.value, target)
                        },
                    summary = item.summary?.takeUnless { it.isBlank() }?.let { summary -> @Composable {
                        Text(
                            modifier = Modifier.heightIn(min = 20.dp),
                            text = summary,
                            kind = CouiTextKind.ItemSummary,
                            color = if (item.enabled) colors.message else colors.disabledAction,
                        )
                    } },
                    trailing = {
                        Checkbox(
                            modifier = Modifier.padding(start = 16.dp),
                            checked = checked,
                            enabled = item.enabled,
                            colors = checkboxColors,
                        )
                    },
                    contentPadding = MultiChoiceRowPadding,
                    title = {
                        Text(
                            modifier = Modifier.heightIn(min = 22.dp),
                            text = item.text,
                            kind = CouiTextKind.ItemTitle,
                            color = if (item.enabled) colors.action else colors.disabledAction,
                        )
                    },
                )
                if (index < items.lastIndex) Divider(
                    startIndent = CouiDialogDefaults.contentPadding,
                    endIndent = CouiDialogDefaults.contentPadding,
                    color = colorScheme.outlineVariant,
                )
            }
        }
    }
}
