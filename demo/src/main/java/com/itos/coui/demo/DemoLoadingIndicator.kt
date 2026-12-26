package com.itos.coui.demo

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Group
import com.itos.coui.progressbar.LoadingIndicator
import com.itos.coui.theme.CouiTheme
import kotlin.math.roundToInt

@Composable
internal fun LoadingIndicatorSample() {
    var syncing by rememberSaveable { mutableStateOf(true) }
    var size by rememberSaveable { mutableFloatStateOf(24f) }
    Group {
        Box(Modifier.fillMaxWidth().height(132.dp), contentAlignment = Alignment.Center) {
            LoadingIndicator()
        }
    }
    Group(title = stringResource(R.string.loading_indicator_inline)) {
        DemoPreferenceRow(
            modifier = Modifier.semantics(mergeDescendants = true) {},
            title = stringResource(if (syncing) R.string.loading_indicator_syncing else R.string.loading_indicator_synced),
            summary = null,
            enabled = true,
            icon = null,
        ) {
            if (syncing) {
                LoadingIndicator(Modifier.size(size.dp), color = CouiTheme.colorScheme.controlAccent)
            }
        }
        Divider()
        DemoSwitchPreference(
            title = stringResource(R.string.loading_indicator_simulate),
            checked = syncing,
            onCheckedChange = { syncing = it },
        )
        Divider()
        DemoSliderPreference(
            title = stringResource(R.string.loading_indicator_size),
            value = size,
            onValueChange = { size = it },
            valueText = "${size.roundToInt()} dp",
            valueRange = 16f..40f,
            steps = 11,
            showTickMarks = false,
            enabled = syncing,
        )
    }
}
