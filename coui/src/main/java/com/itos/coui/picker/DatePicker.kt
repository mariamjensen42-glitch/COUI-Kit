package com.itos.coui.picker

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import com.itos.coui.R
import com.itos.coui.theme.CouiTheme
import java.text.DateFormatSymbols
import java.time.LocalDate
import java.time.YearMonth

/**
 * 受控的公历年月日滚轮，支持 API 31+。外部日期必须在闭区间内。
 * 跨列调整时按目标月份和日期范围夹紧，跨过刻度即提交新日期。
 */
@Composable
fun DatePicker(
    modifier: Modifier = Modifier,
    value: LocalDate,
    onValueChange: (LocalDate) -> Unit,
    minDate: LocalDate = LocalDate.of(1900, 1, 1),
    maxDate: LocalDate = LocalDate.of(2100, 12, 31),
    enabled: Boolean = true,
    dark: Boolean = CouiTheme.isDark,
    yearLabel: String = stringResource(R.string.coui_picker_calendar_year),
    monthLabel: String = stringResource(R.string.coui_picker_calendar_month),
    dayLabel: String = stringResource(R.string.coui_picker_calendar_day),
    colors: CouiWheelColors = CouiPickerDefaults.wheelColors(dark),
    dividerColor: Color = CouiTheme.colorSchemeFor(dark).outlineVariant,
) {
    require(minDate <= maxDate) { "日期范围的最小值不能晚于最大值" }
    require(value in minDate..maxDate) { "选中日期必须在指定范围内" }
    val locale = LocalConfiguration.current.locales[0]
    val layoutDirection = LocalLayoutDirection.current
    val pattern = remember(locale) { DateFormat.getBestDateTimePattern(locale, "yyyyMMMMdd") }
    val order = remember(pattern, layoutDirection) {
        val forward = pickerFields(pattern, "yMd")
        if (layoutDirection == LayoutDirection.Rtl) forward.reversed() else forward
    }
    val chinese = locale.language == "zh"
    val months = remember(locale) { DateFormatSymbols.getInstance(locale).shortMonths }
    var pendingDate by remember { mutableStateOf(value) }
    // 每次重组与外部已接受日期对账；同一帧的多列回调先在本地合成。
    SideEffect { if (pendingDate != value) pendingDate = value }
    val year = value.year
    val month = value.monthValue
    val minMonth = if (year == minDate.year) minDate.monthValue else 1
    val maxMonth = if (year == maxDate.year) maxDate.monthValue else 12
    val minDay = if (year == minDate.year && month == minDate.monthValue) minDate.dayOfMonth else 1
    val maxDay = if (year == maxDate.year && month == maxDate.monthValue) {
        maxDate.dayOfMonth
    } else {
        YearMonth.of(year, month).lengthOfMonth()
    }

    fun submit(next: LocalDate) {
        val candidate = next.coerceIn(minDate, maxDate)
        pendingDate = candidate
        onValueChange(candidate)
    }

    fun submitYear(nextYear: Int) {
        val base = pendingDate
        val y = nextYear.coerceIn(minDate.year, maxDate.year)
        val m = base.monthValue.coerceIn(
            if (y == minDate.year) minDate.monthValue else 1,
            if (y == maxDate.year) maxDate.monthValue else 12,
        )
        val d = base.dayOfMonth.coerceAtMost(YearMonth.of(y, m).lengthOfMonth())
        submit(LocalDate.of(y, m, d))
    }

    fun submitMonth(nextMonth: Int) {
        val base = pendingDate
        val m = nextMonth.coerceIn(1, 12)
        val d = base.dayOfMonth.coerceAtMost(YearMonth.of(base.year, m).lengthOfMonth())
        submit(LocalDate.of(base.year, m, d))
    }

    fun submitDay(nextDay: Int) {
        val base = pendingDate
        submit(base.withDayOfMonth(nextDay.coerceIn(1, base.lengthOfMonth())))
    }

    Box(
        modifier.fillMaxWidth().height(CouiPickerDefaults.height + CouiPickerDefaults.padding * 2)
            .couiPickerSelectionLines(dividerColor),
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                Modifier.fillMaxWidth().fillMaxHeight().padding(vertical = CouiPickerDefaults.padding),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                for (kind in order) {
                    when (kind) {
                        'y' -> WheelPicker(
                            Modifier.width(CouiPickerDefaults.dateYearWidth),
                            year,
                            ::submitYear,
                            minDate.year..maxDate.year,
                            yearLabel,
                            dark,
                            enabled = enabled,
                            colors = colors,
                            repeatIntervalMillis = 100,
                            formatter = { if (chinese) "$it$yearLabel" else String.format(locale, "%d", it) },
                        )
                        'M' -> WheelPicker(
                            Modifier.width(CouiPickerDefaults.dateMonthWidth),
                            month,
                            ::submitMonth,
                            minMonth..maxMonth,
                            monthLabel,
                            dark,
                            enabled = enabled,
                            colors = colors,
                            wrap = minMonth == 1 && maxMonth == 12,
                            repeatIntervalMillis = 200,
                            formatter = { months[it - 1] },
                        )
                        'd' -> WheelPicker(
                            Modifier.width(CouiPickerDefaults.columnWidth),
                            value.dayOfMonth,
                            ::submitDay,
                            minDay..maxDay,
                            dayLabel,
                            dark,
                            enabled = enabled,
                            colors = colors,
                            wrap = minDay == 1 && maxDay == value.lengthOfMonth(),
                            repeatIntervalMillis = 100,
                            formatter = { if (chinese) "$it$dayLabel" else String.format(locale, "%02d", it) },
                        )
                    }
                }
            }
        }
    }
}

private val PickerPatternLiteral = Regex("'(?:[^']|'')*'")

internal fun pickerFields(pattern: String, fields: String): List<Char> =
    PickerPatternLiteral.replace(pattern, "").filter { it in fields }.toList().distinct()
