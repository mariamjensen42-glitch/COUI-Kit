package com.itos.coui.demo

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Group
import com.itos.coui.layout.Item
import com.itos.coui.scrollbar.couiScrollbar
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import kotlinx.coroutines.launch

@Composable
internal fun ScrollbarSample() {
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    var drag by rememberSaveable { mutableStateOf(true) }
    var rtl by rememberSaveable { mutableStateOf(false) }
    var reverse by rememberSaveable { mutableStateOf(false) }
    var short by rememberSaveable { mutableStateOf(false) }
    CompositionLocalProvider(LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
        Group(footer = stringResource(R.string.intro_scrollbar)) {
            Column(Modifier.fillMaxWidth().heightIn(max = 240.dp)
                .couiScrollbar(scroll, enabled = drag, reverseScrolling = reverse)
                .verticalScroll(scroll, reverseScrolling = reverse)) {
                repeat(if (short) 2 else 32) { index ->
                    if (index > 0) Divider()
                    Item {
                        Text(text = stringResource(R.string.scrollbar_row, index + 1), kind = CouiTextKind.ItemTitle)
                    }
                }
            }
        }
    }
    Group {
        DemoPreference(title = stringResource(R.string.scrollbar_jump), showChevron = false, onClick = {
            scope.launch { scroll.animateScrollTo(scroll.maxValue / 2) }
        })
        Divider()
        DemoSwitchPreference(title = stringResource(R.string.scrollbar_drag),
            checked = drag, onCheckedChange = { drag = it })
        Divider()
        DemoSwitchPreference(title = stringResource(R.string.scrollbar_rtl),
            checked = rtl, onCheckedChange = { rtl = it })
        Divider()
        DemoSwitchPreference(title = stringResource(R.string.scrollbar_reverse),
            checked = reverse, onCheckedChange = { reverse = it })
        Divider()
        DemoSwitchPreference(title = stringResource(R.string.scrollbar_short),
            checked = short, onCheckedChange = { short = it })
    }
}
