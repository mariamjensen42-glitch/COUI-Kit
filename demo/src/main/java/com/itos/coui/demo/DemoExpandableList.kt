package com.itos.coui.demo

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.itos.coui.expandable.ExpandableList
import com.itos.coui.icon.ExpandArrow
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Group
import com.itos.coui.layout.Item
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text

@Composable
internal fun ExpandableListSample() {
    val titles = stringArrayResource(R.array.expandable_list_groups)
    val children = stringArrayResource(R.array.expandable_list_children)
    val groups = titles.indices.toList()
    val perGroup = children.size / titles.size
    var open by rememberSaveable { mutableIntStateOf(1) }
    var selected by rememberSaveable { mutableIntStateOf(0) }
    var animated by rememberSaveable { mutableStateOf(true) }
    Group(title = stringResource(R.string.expandable_list_categories),
        footer = stringResource(R.string.intro_expandable_list)) {
        ExpandableList(
            groups = groups,
            expandedGroups = groups.filter { open and (1 shl it) != 0 }.toSet(),
            onExpandedChange = { group, expand ->
                val bit = 1 shl group
                open = if (expand) open or bit else open and bit.inv()
            },
            childCount = { perGroup },
            modifier = Modifier.fillMaxWidth().height(352.dp),
            animated = animated,
            groupContent = { group, expanded ->
                Item(trailing = { ExpandArrow(expanded = expanded, animated = animated) }) {
                    Text(text = titles[group], kind = CouiTextKind.ItemTitle)
                }
            },
        ) { group, child ->
            val index = group * perGroup + child
            val bit = 1 shl index
            DemoCheckboxPreference(
                title = children[index],
                checked = selected and bit != 0,
                onCheckedChange = { checked ->
                    selected = if (checked) selected or bit else selected and bit.inv()
                },
                contentPadding = PaddingValues(start = 36.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
            )
        }
    }
    Group(footer = stringResource(R.string.expandable_list_selected, selected.countOneBits())) {
        DemoSwitchPreference(title = stringResource(R.string.expandable_list_animate),
            checked = animated, onCheckedChange = { animated = it })
        Divider()
        DemoPreference(title = stringResource(R.string.expandable_list_expand), showChevron = false,
            onClick = { open = (1 shl titles.size) - 1 })
        Divider()
        DemoPreference(title = stringResource(R.string.expandable_list_collapse), showChevron = false,
            onClick = { open = 0 })
    }
}
