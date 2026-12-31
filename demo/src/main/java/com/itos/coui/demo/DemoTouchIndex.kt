package com.itos.coui.demo

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.itos.coui.layout.Group
import com.itos.coui.layout.Item
import com.itos.coui.text.Text
import com.itos.coui.text.CouiTextKind
import com.itos.coui.touchindex.TouchIndex
import kotlinx.coroutines.launch

private val SampleKeys = listOf("*") + ('A'..'Z').map(Char::toString) + listOf("#")

@Composable
internal fun TouchIndexSample() {
    var compact by rememberSaveable { mutableStateOf(false) }
    val list = rememberLazyListState()
    val scope = rememberCoroutineScope()
    Group {
        DemoSwitchPreference(
            title = stringResource(R.string.touch_index_compact),
            checked = compact,
            onCheckedChange = { compact = it },
        )
    }
    Box(Modifier.fillMaxWidth().height(if (compact) 320.dp else 560.dp)) {
        LazyColumn(Modifier.fillMaxSize().padding(end = 36.dp), state = list) {
            items(SampleKeys.size * 3) { index ->
                val key = SampleKeys[index / 3]
                val name = if (key == "*") stringResource(R.string.touch_index_favorites) else key
                Item(title = {
                    Text(
                        text = stringResource(R.string.touch_index_entry, name, index % 3 + 1),
                        kind = CouiTextKind.ItemTitle,
                    )
                })
            }
        }
        TouchIndex(
            modifier = Modifier.align(Alignment.CenterEnd).padding(top = 25.dp, bottom = 42.dp, end = 7.dp),
            keys = SampleKeys,
            onKeySelected = { key -> scope.launch { list.scrollToItem(SampleKeys.indexOf(key) * 3) } },
            firstKeyIsFavorite = true,
        )
    }
}
