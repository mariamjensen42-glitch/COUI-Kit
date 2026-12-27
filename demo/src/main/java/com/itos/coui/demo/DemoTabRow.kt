package com.itos.coui.demo

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Group
import com.itos.coui.pager.Pager
import com.itos.coui.pager.animateToTab
import com.itos.coui.tab.TabRow
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import kotlinx.coroutines.launch

@Composable
internal fun TabRowSample() {
    var long by rememberSaveable { mutableStateOf(false) }
    var rtl by rememberSaveable { mutableStateOf(false) }
    val labels = listOf(stringResource(R.string.tab_row_clean), stringResource(R.string.tab_row_restore),
        stringResource(R.string.tab_row_uninstall))
    val descriptions = listOf(stringResource(R.string.tab_row_clean_long), stringResource(R.string.tab_row_restore_long),
        stringResource(R.string.tab_row_uninstall_long))
    val pager = rememberPagerState { labels.size }
    val scope = rememberCoroutineScope()
    val select: (Int) -> Unit = { scope.launch { pager.animateToTab(it) } }
    CompositionLocalProvider(LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
        TabRow(titles = if (long) descriptions else labels,
            selectedIndex = pager.targetPage, pagerState = pager, onSelect = select)
        Group(footer = stringResource(R.string.intro_tab_row)) {
            Pager(state = pager, modifier = Modifier.fillMaxWidth().height(128.dp)) { index ->
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = descriptions[index], kind = CouiTextKind.ItemTitle)
                }
            }
        }
    }
    Group {
        DemoSwitchPreference(title = stringResource(R.string.tab_row_long),
            checked = long, onCheckedChange = { long = it })
        Divider()
        DemoSwitchPreference(title = stringResource(R.string.tab_row_rtl),
            checked = rtl, onCheckedChange = { rtl = it })
        Divider()
        DemoPreference(title = stringResource(R.string.tab_row_last),
            showChevron = false, onClick = { select(labels.lastIndex) })
    }
}
