package com.itos.coui.demo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Group
import com.itos.coui.stepper.Stepper
import kotlin.math.roundToInt

@Composable
internal fun StepperSample() {
    var quantity by rememberSaveable { mutableIntStateOf(2) }
    var unit by rememberSaveable { mutableIntStateOf(1) }
    var enabled by rememberSaveable { mutableStateOf(true) }
    Group {
        DemoPreferenceRow(
            modifier = Modifier,
            title = stringResource(R.string.stepper_quantity),
            summary = stringResource(R.string.stepper_range, unit),
            enabled = enabled,
            icon = null,
        ) {
            Stepper(value = quantity, onValueChange = { quantity = it }, minimum = 0, maximum = 20,
                unit = unit, enabled = enabled)
        }
        Divider()
        DemoSliderPreference(
            title = stringResource(R.string.stepper_unit),
            value = unit.toFloat(),
            onValueChange = { unit = it.roundToInt() },
            valueText = unit.toString(),
            valueRange = 1f..10f,
            enabled = enabled,
        )
        Divider()
        DemoSwitchPreference(
            title = stringResource(R.string.stepper_enabled),
            checked = enabled,
            onCheckedChange = { enabled = it },
        )
    }
}
