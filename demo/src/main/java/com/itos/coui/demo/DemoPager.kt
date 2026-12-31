package com.itos.coui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.itos.coui.card.Card
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Group
import com.itos.coui.pager.Pager
import com.itos.coui.pager.PageIndicator
import com.itos.coui.pager.animateToTab
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import kotlinx.coroutines.launch

private val swatches = listOf(
    Color(0xFF2454A1), Color(0xFF066454), Color(0xFF8B3C52), Color(0xFF573793), Color(0xFF975014),
)

@Composable
internal fun PagerSample(showIndicator: Boolean = false) {
    var haptics by rememberSaveable { mutableStateOf(true) }
    var swipe by rememberSaveable { mutableStateOf(true) }
    var rtl by rememberSaveable { mutableStateOf(false) }
    val state = rememberPagerState { swatches.size }
    val scope = rememberCoroutineScope()
    val go: (Int) -> Unit = { index -> scope.launch { state.animateToTab(index) } }
    val current = state.targetPage
    CompositionLocalProvider(LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
        Card(Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(184.dp)) {
            Pager(state = state, modifier = Modifier.fillMaxSize(), userScrollEnabled = swipe,
                hapticFeedbackEnabled = haptics) { page ->
                val gradient = Brush.linearGradient(listOf(swatches[page], Color(0xFF141A26)))
                Box(Modifier.fillMaxSize().background(gradient), contentAlignment = Alignment.Center) {
                    Text(text = stringResource(R.string.pager_position, page + 1, state.pageCount),
                        kind = CouiTextKind.ItemTitle, color = Color.White)
                }
            }
        }
        if (showIndicator) {
            PageIndicator(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp).wrapContentWidth(),
                state = state,
            )
        }
    }
    Group(footer = stringResource(if (showIndicator) R.string.intro_page_indicator else R.string.intro_pager)) {
        DemoSwitchPreference(title = stringResource(R.string.pager_swipe),
            checked = swipe, onCheckedChange = { swipe = it })
        Divider()
        DemoSwitchPreference(title = stringResource(R.string.pager_edge_haptics),
            checked = haptics, onCheckedChange = { haptics = it })
        Divider()
        DemoSwitchPreference(title = stringResource(R.string.pager_rtl),
            checked = rtl, onCheckedChange = { rtl = it })
    }
    Group {
        DemoPreference(title = stringResource(R.string.pager_previous), showChevron = false,
            enabled = current > 0, onClick = { go(current - 1) })
        Divider()
        DemoPreference(title = stringResource(R.string.pager_next), showChevron = false,
            enabled = current < swatches.lastIndex, onClick = { go(current + 1) })
        Divider()
        DemoPreference(title = stringResource(R.string.pager_first), showChevron = false,
            enabled = current != 0, onClick = { go(0) })
        Divider()
        DemoPreference(title = stringResource(R.string.pager_last), showChevron = false,
            enabled = current != swatches.lastIndex, onClick = { go(swatches.lastIndex) })
    }
}
