package com.itos.coui.demo

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.itos.coui.icon.Icon
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Group
import com.itos.coui.icons.CouiIcons
import com.itos.coui.icons.R as CouiIconsR

internal data class DemoCatalogEntry(val page: String, val title: Int, val icon: @Composable () -> ImageVector)

private val CatalogRowMinHeight = 52.dp

internal val DemoWheelPickerEntries = listOf(
    DemoCatalogEntry("wheel", R.string.picker_number_title) { DemoIcons.Tune },
    DemoCatalogEntry("timepicker", R.string.picker_time_title) { CouiIcons.Filled.Health },
    DemoCatalogEntry("countdownpicker", R.string.picker_countdown_title) { CouiIcons.Filled.Battery },
    DemoCatalogEntry("datepicker", R.string.picker_date_title) { DemoIcons.Date },
)

internal val DemoComponentGroups = listOf(
    listOf(DemoCatalogEntry("switch", R.string.switch_title) { DemoIcons.Switch },
        DemoCatalogEntry("stepper", R.string.stepper_title) { DemoIcons.Switch },
        DemoCatalogEntry("tag", R.string.tag_title) { DemoIcons.Switch },
        DemoCatalogEntry("segment", R.string.segment_title) { DemoIcons.Switch },
        DemoCatalogEntry("sliders", R.string.slider_title) { DemoIcons.Tune },
        DemoCatalogEntry("progress_bar", R.string.progress_bar_title) { DemoIcons.Tune },
        DemoCatalogEntry("scrollbar", R.string.scrollbar_title) { CouiIcons.Filled.ListFilter },
        DemoCatalogEntry("touch_index", R.string.touch_index_title) { CouiIcons.Filled.ListFilter },
        DemoCatalogEntry("horizontal_progress", R.string.horizontal_progress_title) { DemoIcons.Tune },
        DemoCatalogEntry("circular_progress", R.string.circular_progress_title) { CouiIcons.Filled.Health },
        DemoCatalogEntry("loading_indicator", R.string.loading_indicator_title) { CouiIcons.Filled.Rings },
        DemoCatalogEntry("arc_loading_indicator", R.string.arc_loading_indicator_title) { CouiIcons.Filled.Rings },
        DemoCatalogEntry("badge", R.string.badge_title) { CouiIcons.Filled.Bell },
        DemoCatalogEntry("round_image", R.string.round_image_title) { CouiIcons.Filled.Photo },
        DemoCatalogEntry("top_tips", R.string.top_tips_title) { CouiIcons.Filled.Bell },
        DemoCatalogEntry("snackbar", R.string.snackbar_title) { DemoIcons.Dialogs },
        DemoCatalogEntry("card", R.string.card_title) { DemoIcons.Dialogs },
        DemoCatalogEntry("shadow_card", R.string.shadow_card_title) { DemoIcons.Dialogs },
        DemoCatalogEntry("empty_state", R.string.empty_state_title) { CouiIcons.Filled.Photo },
        DemoCatalogEntry("sheet_handle", R.string.sheet_handle_title) { DemoIcons.Dialogs },
        DemoCatalogEntry("expand_arrow", R.string.expand_arrow_title) { CouiIcons.Filled.ListFilter },
        DemoCatalogEntry("expandable_list", R.string.expandable_list_title) { CouiIcons.Filled.ListFilter },
        DemoCatalogEntry("message_input", R.string.message_input_title) { CouiIcons.Outlined.Keyboard },
        DemoCatalogEntry("checkbox", R.string.checkbox_title) { DemoIcons.Checkbox },
        DemoCatalogEntry("button", R.string.catalog_button) { CouiIcons.Filled.AddCircle },
        DemoCatalogEntry("icon_button", R.string.icon_button_title) { CouiIcons.Filled.Bell },
        DemoCatalogEntry("loading_button", R.string.loading_button_title) { CouiIcons.Filled.Rings },
        DemoCatalogEntry("load_progress_button", R.string.load_progress_title) { CouiIcons.Filled.Rings },
        DemoCatalogEntry("code_input", R.string.code_input_title) { CouiIcons.Filled.BookOpen },
        DemoCatalogEntry("card_multi_input", R.string.card_multi_input_title) { CouiIcons.Outlined.Keyboard },
        DemoCatalogEntry("textfield", R.string.catalog_text_field) { CouiIcons.Filled.BookOpen }),
    listOf(DemoCatalogEntry("sheets", R.string.sheet_title) { DemoIcons.Dialogs },
        DemoCatalogEntry("dialogs", R.string.dialog_title) { DemoIcons.Dialogs },
        DemoCatalogEntry("menu", R.string.menu_title) { CouiIcons.Outlined.Popup }),
    listOf(DemoCatalogEntry("appbar", R.string.catalog_appbar) { DemoIcons.Title },
        DemoCatalogEntry("search", R.string.catalog_search) { CouiIcons.Outlined.Search },
        DemoCatalogEntry("navigation", R.string.catalog_navigation) { CouiIcons.Filled.Lab },
        DemoCatalogEntry("single_chip", R.string.chip_title) { CouiIcons.Filled.Grid },
        DemoCatalogEntry("pager", R.string.pager_title) { CouiIcons.Filled.Grid },
        DemoCatalogEntry("banner", R.string.banner_title) { CouiIcons.Filled.Grid },
        DemoCatalogEntry("tab_row", R.string.tab_row_title) { CouiIcons.Filled.Grid },
        DemoCatalogEntry("chip", R.string.chip_tab_title) { CouiIcons.Filled.Grid },
        DemoCatalogEntry("fab", R.string.catalog_fab) { CouiIcons.Filled.Add },
        DemoCatalogEntry("floatingtoolbar", R.string.catalog_floating_toolbar) { CouiIcons.Filled.AI }),
    listOf(DemoCatalogEntry("wheel", R.string.catalog_wheel) { DemoIcons.Tune },
        DemoCatalogEntry("calendar", R.string.picker_calendar_title) { CouiIcons.Filled.Health }),
)

internal val DemoEffectGroups = listOf(
    listOf(DemoCatalogEntry("effect_shadow", R.string.shadow_title) { CouiIcons.Filled.Rings },
        DemoCatalogEntry("effect_fusion", R.string.fusion_title) { CouiIcons.Filled.Add },
        DemoCatalogEntry("effect_backdrop", R.string.backdrop_title) { CouiIcons.Filled.Radar },
        DemoCatalogEntry("effect_material", R.string.material_title) { DemoIcons.Switch },
        DemoCatalogEntry("effect_floating_panel", R.string.floating_panel_title) { CouiIcons.Filled.Radar }),
)

@Composable
internal fun DemoCatalog(groups: List<List<DemoCatalogEntry>>, open: (String) -> Unit, enabled: Boolean = true,
    query: String = "") {
    val needle = query.trim()
    var hasMatches = false
    groups.forEach { entries ->
        val matches = entries.mapNotNull { entry ->
            if (catalogSearchMatches(entry, needle)) entry to entry.page
            else if (entry.page == "wheel") {
                DemoWheelPickerEntries.firstOrNull { catalogSearchMatches(it, needle) }?.let { entry to it.page }
            } else null
        }
        if (matches.isNotEmpty()) {
            hasMatches = true
            key(entries.first().page) {
                Group {
                    matches.forEachIndexed { index, (entry, route) -> key(entry.page) {
                        DemoPreference(Modifier.heightIn(min = CatalogRowMinHeight),
                            title = stringResource(entry.title), enabled = enabled, onClick = { open(route) }, icon = {
                                Icon(modifier = Modifier.size(CouiPageDefaults.iconSize), imageVector = entry.icon(), contentDescription = null,
                                    tint = if (entry.page == "menu") colorResource(CouiIconsR.color.coui_icon_tint_green)
                                    else Color.Unspecified)
                            })
                        if (index != matches.lastIndex) Divider(startIndent =
                            CouiPageDefaults.rowPadding + CouiPageDefaults.iconSize + CouiPageDefaults.iconSpacing)
                    } }
                }
            }
        }
    }
    if (!hasMatches) Text(stringResource(R.string.no_matches), Modifier.padding(32.dp),
        color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun catalogSearchMatches(entry: DemoCatalogEntry, needle: String): Boolean =
    stringResource(entry.title).contains(needle, ignoreCase = true) ||
        entry.page.contains(needle, ignoreCase = true) ||
        (entry.page == "checkbox" && "radio".contains(needle, ignoreCase = true)) ||
        stringResource(if (entry.page == "wheel") R.string.intro_numberpicker else catalogDescription(entry.page))
            .contains(needle, ignoreCase = true) ||
        (entry.page == "wheel" && stringResource(R.string.picker_number_title).contains(needle, ignoreCase = true))

internal fun catalogDescription(page: String): Int = when (page) {
    "sheets" -> R.string.intro_sheets
    "single_chip" -> R.string.intro_single_chip
    "chip" -> R.string.intro_chip
    "switch" -> R.string.intro_switch
    "stepper" -> R.string.intro_stepper
    "tag" -> R.string.intro_tag
    "sliders" -> R.string.intro_sliders
    "progress_bar" -> R.string.intro_progress_bar
    "pager" -> R.string.intro_pager
    "banner" -> R.string.intro_banner
    "tab_row" -> R.string.intro_tab_row
    "scrollbar" -> R.string.intro_scrollbar
    "horizontal_progress" -> R.string.intro_horizontal_progress
    "circular_progress" -> R.string.intro_circular_progress
    "round_image" -> R.string.intro_round_image
    "top_tips" -> R.string.intro_top_tips
    "snackbar" -> R.string.intro_snackbar
    "card" -> R.string.intro_card
    "shadow_card" -> R.string.intro_shadow_card
    "empty_state" -> R.string.intro_empty_state
    "sheet_handle" -> R.string.intro_sheet_handle
    "expand_arrow" -> R.string.intro_expand_arrow
    "expandable_list" -> R.string.intro_expandable_list
    "loading_indicator" -> R.string.intro_loading_indicator
    "arc_loading_indicator" -> R.string.intro_arc_loading_indicator
    "badge" -> R.string.intro_badge
    "segment" -> R.string.intro_segment
    "message_input" -> R.string.intro_message_input
    "checkbox" -> R.string.intro_checkbox
    "dialogs" -> R.string.intro_dialogs
    "menu" -> R.string.intro_menu
    "appbar" -> R.string.intro_appbar
    "search" -> R.string.intro_search
    "navigation" -> R.string.intro_navigation
    "fab" -> R.string.intro_fab
    "button" -> R.string.intro_button
    "icon_button" -> R.string.intro_icon_button
    "loading_button" -> R.string.intro_loading_button
    "code_input" -> R.string.intro_code_input
    "textfield" -> R.string.intro_text_field
    "card_multi_input" -> R.string.intro_card_multi_input
    "load_progress_button" -> R.string.intro_load_progress
    "touch_index" -> R.string.intro_touch_index
    "floatingtoolbar" -> R.string.intro_floating_toolbar
    "wheel" -> R.string.intro_wheel
    "timepicker" -> R.string.intro_timepicker
    "countdownpicker" -> R.string.intro_countdownpicker
    "datepicker" -> R.string.intro_datepicker
    "calendar" -> R.string.intro_calendar
    "effect_backdrop" -> R.string.intro_effect_backdrop
    "effect_material" -> R.string.intro_effect_material
    "effect_shadow" -> R.string.intro_effect_shadow
    "effect_fusion" -> R.string.intro_effect_fusion
    "effect_floating_panel" -> R.string.intro_effect_floating_panel
    else -> R.string.intro_settings
}
