package com.itos.coui.demo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Group
import com.itos.coui.snackbar.Snackbar

@Composable
internal fun SnackbarSample(dark: Boolean, back: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    var long by rememberSaveable { mutableStateOf(false) }
    var action by rememberSaveable { mutableStateOf(true) }
    var timed by rememberSaveable { mutableStateOf(true) }
    var removed by rememberSaveable { mutableStateOf(false) }
    DemoSettingsPage(
        title = stringResource(R.string.snackbar_title),
        backDescription = stringResource(R.string.settings_back),
        onBack = back,
        dark = dark,
        colors = CouiPageDefaults.themeColors(dark),
        floatingAction = {
            Snackbar(Modifier.align(Alignment.BottomCenter),
                visible = visible,
                message = stringResource(if (long) R.string.snackbar_long_message else R.string.snackbar_message),
                onDismissRequest = { visible = false },
                actionText = if (action) stringResource(R.string.snackbar_undo) else "",
                onAction = if (action) ({ removed = false }) else null,
                durationMillis = if (timed) 5000L else 0L)
        },
    ) {
        Group {
            DemoPreference(title = stringResource(if (visible) R.string.snackbar_hide else R.string.snackbar_remove),
                summary = stringResource(if (removed) R.string.snackbar_message else R.string.snackbar_present),
                showChevron = false, onClick = {
                    if (!visible) removed = true
                    visible = !visible
                })
            Divider()
            DemoSwitchPreference(title = stringResource(R.string.snackbar_long),
                checked = long, onCheckedChange = { long = it })
            Divider()
            DemoSwitchPreference(title = stringResource(R.string.snackbar_action),
                checked = action, onCheckedChange = { action = it })
            Divider()
            DemoSwitchPreference(title = stringResource(R.string.snackbar_timed),
                checked = timed, onCheckedChange = { timed = it })
        }
    }
}
