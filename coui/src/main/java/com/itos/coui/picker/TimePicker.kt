package com.itos.coui.picker

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.itos.coui.R
import com.itos.coui.theme.CouiTheme
import java.text.DateFormatSymbols
import java.time.LocalTime

/**
 * 受控的小时与分钟滚轮，支持 API 31+。12 小时制显示独立的上午/下午列。
 * 逐刻度提交，滚动分钟不会带动小时。输入的秒和纳秒随新值保留。
 */
@Composable
fun TimePicker(
    modifier: Modifier = Modifier,
    value: LocalTime,
    onValueChange: (LocalTime) -> Unit,
    is24Hour: Boolean = DateFormat.is24HourFormat(LocalContext.current),
    enabled: Boolean = true,
    fillColumns: Boolean = false,
    twoDigitHours: Boolean = false,
    dark: Boolean = CouiTheme.isDark,
    hourLabel: String = stringResource(R.string.coui_picker_hour),
    minuteLabel: String = stringResource(R.string.coui_picker_minute),
    periodLabel: String = stringResource(R.string.coui_picker_period),
    colors: CouiWheelColors = CouiPickerDefaults.wheelColors(dark),
    dividerColor: Color = CouiTheme.colorSchemeFor(dark).outlineVariant,
) {
    val locale = LocalConfiguration.current.locales[0]
    val periods = remember(locale) { DateFormatSymbols.getInstance(locale).amPmStrings }
    val periodFirst = remember(locale) {
        val pattern = DateFormat.getBestDateTimePattern(locale, "hm")
        pickerFields(pattern, "ahK").firstOrNull() == 'a'
    }
    var pendingTime by remember { mutableStateOf(value) }
    // 同帧的跨列回调先合成，重组时以宿主接受的值为准。
    SideEffect { if (pendingTime != value) pendingTime = value }

    fun submit(next: LocalTime) {
        pendingTime = next
        onValueChange(next)
    }

    fun submitHour(hour: Int) {
        val base = pendingTime
        if (is24Hour) {
            submit(base.withHour(hour))
            return
        }
        val previousHour = displayHour(base.hour)
        val period = base.hour / 12
        // 双向经过 11 和 12 的边界时切换上午/下午。
        val crossesPeriod = (previousHour == 11 && hour == 12) || (previousHour == 12 && hour == 11)
        val nextPeriod = if (crossesPeriod) 1 - period else period
        submit(base.withHour(hour % 12 + nextPeriod * 12))
    }

    Row(
        modifier.fillMaxWidth().couiPickerSelectionLines(dividerColor)
            .padding(vertical = CouiPickerDefaults.padding),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val period: @Composable () -> Unit = {
            WheelPicker(
                modifier = Modifier.width(CouiPickerDefaults.columnWidth),
                value = value.hour / 12,
                onValueChange = { submit(pendingTime.withHour(pendingTime.hour % 12 + it * 12)) },
                valueRange = 0..1,
                label = periodLabel,
                dark = dark,
                enabled = enabled,
                wrap = false,
                textSize = 18.dp,
                formatter = { periods[it] },
                colors = colors,
            )
        }
        if (!is24Hour && periodFirst) period()
        WheelPicker(
            modifier = if (fillColumns) Modifier.weight(1f) else Modifier.width(CouiPickerDefaults.columnWidth),
            value = if (is24Hour) value.hour else displayHour(value.hour),
            onValueChange = ::submitHour,
            valueRange = if (is24Hour) 0..23 else 1..12,
            label = hourLabel,
            dark = dark,
            enabled = enabled,
            formatter = { String.format(locale, if (twoDigitHours) "%02d" else "%d", it) },
            colors = colors,
            visualWidth = if (fillColumns) 76.dp else Dp.Unspecified,
            visualAlignment = if (fillColumns) Alignment.End else Alignment.CenterHorizontally,
        )
        WheelPicker(
            modifier = if (fillColumns) Modifier.weight(1f) else Modifier.width(CouiPickerDefaults.columnWidth),
            value = value.minute,
            onValueChange = { submit(pendingTime.withMinute(it)) },
            valueRange = 0..59,
            label = minuteLabel,
            dark = dark,
            enabled = enabled,
            repeatIntervalMillis = 100,
            formatter = { String.format(locale, "%02d", it) },
            colors = colors,
            visualWidth = if (fillColumns) 76.dp else Dp.Unspecified,
            visualAlignment = if (fillColumns) Alignment.Start else Alignment.CenterHorizontally,
        )
        if (!is24Hour && !periodFirst) period()
    }
}

private fun displayHour(hour: Int): Int = (hour + 11) % 12 + 1
