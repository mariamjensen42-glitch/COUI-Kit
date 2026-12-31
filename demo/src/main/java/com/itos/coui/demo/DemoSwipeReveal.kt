package com.itos.coui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.itos.coui.button.Button
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Group
import com.itos.coui.layout.Item
import com.itos.coui.swipereveal.SwipeReveal
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiTheme

@Composable
internal fun SwipeRevealSample() {
    var rtl by rememberSaveable { mutableStateOf(false) }
    var expandedIndex by rememberSaveable { mutableIntStateOf(-1) }
    Group {
        DemoSwitchPreference(
            title = stringResource(R.string.pager_rtl),
            checked = rtl,
            onCheckedChange = { rtl = it },
        )
    }
    CompositionLocalProvider(LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
        Group(footer = stringResource(R.string.intro_swipe_reveal)) {
            repeat(3) { index ->
                if (index > 0) Divider()
                var marked by rememberSaveable { mutableStateOf(false) }
                SwipeReveal(
                    expanded = expandedIndex == index,
                    actionWidth = 108.dp,
                    onExpandedChange = { expanded ->
                        if (expanded || expandedIndex == index) expandedIndex = if (expanded) index else -1
                    },
                    actions = { enabled ->
                        Button(
                            modifier = Modifier.padding(horizontal = 8.dp),
                            enabled = enabled,
                            onClick = {
                                marked = !marked
                                expandedIndex = -1
                            },
                        ) {
                            Text(
                                text = stringResource(if (marked) R.string.swipe_reveal_unmark else R.string.swipe_reveal_mark),
                                kind = CouiTextKind.ItemTitle,
                            )
                        }
                    },
                ) {
                    Item(
                        modifier = Modifier.background(CouiTheme.colorScheme.surface),
                        title = {
                            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Text(
                                    text = stringResource(R.string.swipe_reveal_item, index + 1),
                                    kind = CouiTextKind.ItemTitle,
                                )
                            }
                        },
                        trailing = {
                            if (marked) Text(text = stringResource(R.string.swipe_reveal_marked), kind = CouiTextKind.ItemTitle)
                        },
                    )
                }
            }
        }
    }
}
