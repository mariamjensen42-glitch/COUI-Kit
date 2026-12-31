package com.itos.coui.demo

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.itos.coui.button.CouiLoadProgressState
import com.itos.coui.button.LoadProgressButton
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Group
import kotlin.math.roundToInt

@Composable
internal fun LoadProgressButtonSample() {
    var state by rememberSaveable { mutableStateOf(CouiLoadProgressState.Ready) }
    var progress by rememberSaveable { mutableIntStateOf(0) }
    var acceptsAction by rememberSaveable { mutableStateOf(true) }
    val percent = stringResource(R.string.load_progress_percent, progress)
    val label = when (state) {
        CouiLoadProgressState.Ready -> stringResource(R.string.load_progress_start)
        CouiLoadProgressState.Running -> percent
        CouiLoadProgressState.Paused -> stringResource(R.string.load_progress_paused, progress)
        CouiLoadProgressState.Retry -> stringResource(R.string.load_progress_retry)
    }
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        LoadProgressButton(
            text = label,
            state = state,
            progress = progress * 100,
            onStateChangeRequest = { state = it },
            maxProgress = 10_000,
            acceptsAction = acceptsAction,
        )
    }
    Group {
        DemoSliderPreference(
            title = stringResource(R.string.load_progress_target),
            value = progress.toFloat(),
            onValueChange = { progress = it.roundToInt() },
            valueText = percent,
            valueRange = 0f..100f,
            showTickMarks = false,
        )
        Divider()
        DemoSwitchPreference(
            title = stringResource(R.string.load_progress_accept_actions),
            checked = acceptsAction,
            onCheckedChange = { acceptsAction = it },
        )
        Divider()
        DemoPreference(
            title = stringResource(R.string.load_progress_simulate_error),
            showChevron = false,
            onClick = { state = CouiLoadProgressState.Retry },
        )
        Divider()
        DemoPreference(
            title = stringResource(R.string.load_progress_reset),
            showChevron = false,
            onClick = {
                state = CouiLoadProgressState.Ready
                progress = 0
            },
        )
    }
}
