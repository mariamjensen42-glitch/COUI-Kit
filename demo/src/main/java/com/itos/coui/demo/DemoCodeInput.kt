package com.itos.coui.demo

import android.os.SystemClock
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Group
import com.itos.coui.textfield.CodeInput
import kotlinx.coroutines.delay

@Composable
internal fun CodeInputSample() {
    val state = rememberTextFieldState()
    var enabled by rememberSaveable { mutableStateOf(true) }
    var deadline by rememberSaveable { mutableLongStateOf(0L) }
    var seconds by remember(deadline) { mutableIntStateOf(secondsLeft(deadline)) }
    LaunchedEffect(deadline) {
        while (seconds > 0) {
            delay(1000L)
            seconds = secondsLeft(deadline)
        }
    }
    CodeInput(
        modifier = Modifier.padding(horizontal = 16.dp),
        state = state,
        placeholder = stringResource(R.string.code_input_hint),
        requestText = stringResource(if (deadline == 0L) R.string.code_input_get else R.string.code_input_retry),
        onRequest = { deadline = SystemClock.elapsedRealtime() + 20_000L },
        requestEnabled = enabled,
        remainingSeconds = seconds,
    )
    Group {
        DemoSwitchPreference(title = stringResource(R.string.code_input_enable),
            checked = enabled, onCheckedChange = { enabled = it })
        Divider()
        DemoPreference(title = stringResource(R.string.code_input_reset), showChevron = false, onClick = {
            state.edit { replace(0, length, "") }
            deadline = 0L
            enabled = true
        })
    }
}

private fun secondsLeft(deadline: Long): Int =
    ((deadline - SystemClock.elapsedRealtime() + 999L) / 1000L).coerceIn(0L, 20L).toInt()
