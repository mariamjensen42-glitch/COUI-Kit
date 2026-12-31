package com.itos.coui.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.itos.coui.badge.Badge
import com.itos.coui.chip.Chip
import com.itos.coui.icon.Icon
import com.itos.coui.icons.CouiIcons
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Group
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text

@Composable
internal fun BadgeSample() {
    var showDot by rememberSaveable { mutableStateOf(true) }
    var count by rememberSaveable { mutableIntStateOf(10) }
    var outlined by rememberSaveable { mutableStateOf(false) }
    Group(title = stringResource(R.string.badge_icons)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Badge(Modifier.semantics(mergeDescendants = true) {}, visible = showDot, outlined = outlined) {
                Icon(Modifier.size(24.dp), imageVector = CouiIcons.Filled.Bell,
                    contentDescription = stringResource(R.string.badge_notifications), tint = Color.Unspecified)
            }
            Badge(Modifier.semantics(mergeDescendants = true) {}, count = count, outlined = outlined) {
                Icon(Modifier.size(42.dp), imageVector = CouiIcons.Filled.AppUpdate,
                    contentDescription = stringResource(R.string.badge_updates), tint = Color.Unspecified)
            }
        }
        Divider()
        DemoSwitchPreference(
            title = stringResource(R.string.badge_show_dot),
            checked = showDot,
            onCheckedChange = { showDot = it },
        )
        Divider()
        DemoSwitchPreference(
            title = stringResource(R.string.badge_outlined),
            checked = outlined,
            onCheckedChange = { outlined = it },
        )
        Divider()
        DemoPreferenceRow(
            modifier = Modifier.semantics(mergeDescendants = true) {},
            title = stringResource(R.string.badge_inbox),
            summary = null,
            enabled = true,
            icon = null,
        ) {
            Badge(count = count, outlined = outlined)
        }
    }
    Group(
        title = stringResource(R.string.badge_count, count),
        footer = stringResource(R.string.badge_hint),
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(0, 1, 9, 10, 99, 100, 999, 1000).forEach { value ->
                key(value) {
                    Chip(onClick = { count = value }) {
                        Text(text = value.toString(), kind = CouiTextKind.Chip)
                    }
                }
            }
        }
    }
}
