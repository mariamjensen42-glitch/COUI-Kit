package com.itos.coui.demo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Group
import com.itos.coui.textfield.CardMultiInput

@Composable
internal fun CardMultiInputSample() {
    var draft by rememberSaveable { mutableStateOf("") }
    var countEnabled by rememberSaveable { mutableStateOf(true) }
    val sampleLine = stringResource(R.string.card_multi_input_sample_line)
    CardMultiInput(
        value = draft,
        onValueChange = { draft = it },
        maxLength = 300.takeIf { countEnabled },
        placeholder = stringResource(R.string.card_multi_input_hint),
    )
    Group {
        DemoPreference(
            title = stringResource(R.string.card_multi_input_fill),
            showChevron = false,
            onClick = { draft = List(8) { "${it + 1}. $sampleLine" }.joinToString("\n") },
        )
        Divider()
        DemoPreference(
            title = stringResource(R.string.card_multi_input_clear),
            showChevron = false,
            onClick = { draft = "" },
        )
        Divider()
        DemoSwitchPreference(
            title = stringResource(R.string.card_multi_input_counter),
            checked = countEnabled,
            onCheckedChange = { countEnabled = it },
        )
    }
}
