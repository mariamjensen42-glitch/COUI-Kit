package com.itos.coui.demo

import android.text.format.Formatter
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.itos.coui.button.IconButton
import com.itos.coui.button.LoadingButton
import com.itos.coui.card.Card
import com.itos.coui.card.ShadowCard
import com.itos.coui.emptyview.EmptyState
import com.itos.coui.icon.ExpandArrow
import com.itos.coui.icon.Icon
import com.itos.coui.icons.CouiIcons
import com.itos.coui.image.RoundImage
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Group
import com.itos.coui.progressbar.CircularProgressBar
import com.itos.coui.progressbar.CouiCircularProgressBarSize
import com.itos.coui.progressbar.CouiCircularProgressBarType
import com.itos.coui.progressbar.HorizontalProgressBar
import com.itos.coui.sheet.BottomSheet
import com.itos.coui.sheet.SheetDragHandle
import com.itos.coui.theme.CouiTheme
import com.itos.coui.tips.TopTips
import kotlin.math.roundToInt

@Composable
internal fun HorizontalProgressSample() {
    var percent by rememberSaveable { mutableIntStateOf(40) }
    var rtl by rememberSaveable { mutableStateOf(false) }
    Group {
        Box(Modifier.fillMaxWidth().height(80.dp), contentAlignment = Alignment.Center) {
            val direction = if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                HorizontalProgressBar(progress = percent)
            }
        }
        Divider()
        DemoSliderPreference(
            title = stringResource(R.string.list_item_progress),
            value = percent.toFloat(),
            onValueChange = { percent = it.roundToInt() },
            valueText = "$percent%",
            valueRange = 0f..100f,
            steps = 99,
            showTickMarks = false,
        )
        Divider()
        DemoSwitchPreference(
            title = stringResource(R.string.horizontal_progress_rtl),
            checked = rtl,
            onCheckedChange = { rtl = it },
        )
    }
}

@Composable
internal fun CircularProgressSample() {
    var percent by rememberSaveable { mutableIntStateOf(65) }
    var animated by rememberSaveable { mutableStateOf(true) }
    var green by rememberSaveable { mutableStateOf(false) }
    var medium by rememberSaveable { mutableStateOf(false) }
    var followTheme by rememberSaveable { mutableStateOf(false) }
    Group {
        Box(Modifier.fillMaxWidth().height(148.dp), contentAlignment = Alignment.Center) {
            CircularProgressBar(
                progress = percent,
                animated = animated,
                size = if (medium) CouiCircularProgressBarSize.Medium else CouiCircularProgressBarSize.Large,
                type = if (followTheme) CouiCircularProgressBarType.FollowTheme else CouiCircularProgressBarType.Default,
                color = if (green) Color(0xFF52D675) else CouiTheme.colorScheme.controlAccent,
            )
        }
        Divider()
        DemoSliderPreference(
            title = stringResource(R.string.list_item_progress),
            value = percent.toFloat(),
            onValueChange = { percent = it.roundToInt() },
            valueText = "$percent%",
            valueRange = 0f..100f,
            steps = 99,
            showTickMarks = false,
        )
    }
    Group {
        DemoSwitchPreference(title = stringResource(R.string.circular_progress_animate),
            checked = animated, onCheckedChange = { animated = it })
        Divider()
        DemoSwitchPreference(title = stringResource(R.string.circular_progress_green),
            checked = green, onCheckedChange = { green = it })
        Divider()
        DemoSwitchPreference(title = stringResource(R.string.circular_progress_compact),
            checked = medium, onCheckedChange = { medium = it })
        Divider()
        DemoSwitchPreference(title = stringResource(R.string.circular_progress_follow_theme),
            checked = followTheme, onCheckedChange = { followTheme = it })
    }
}

@Composable
internal fun RoundImageSample() {
    val image = ImageBitmap.imageResource(R.drawable.about_hero_last_frame)
    var radius by rememberSaveable { mutableIntStateOf(16) }
    var bordered by rememberSaveable { mutableStateOf(false) }
    Group(title = stringResource(R.string.round_image_compare)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RoundImage(Modifier.size(72.dp), bitmap = image, contentDescription = null,
                hasBorder = bordered)
            RoundImage(Modifier.weight(1f).height(96.dp), bitmap = image, contentDescription = null,
                cornerRadius = radius.dp, hasBorder = bordered)
        }
        Divider()
        DemoSliderPreference(
            title = stringResource(R.string.round_image_radius),
            value = radius.toFloat(),
            onValueChange = { radius = it.roundToInt() },
            valueText = "$radius dp",
            valueRange = 0f..40f,
            steps = 39,
            showTickMarks = false,
        )
        Divider()
        DemoSwitchPreference(
            title = stringResource(R.string.round_image_border),
            checked = bordered,
            onCheckedChange = { bordered = it },
        )
    }
}

@Composable
internal fun ExpandArrowSample() {
    val context = LocalContext.current
    var expanded by rememberSaveable { mutableStateOf(false) }
    var animated by rememberSaveable { mutableStateOf(true) }
    val state = stringResource(if (expanded) R.string.expand_arrow_open else R.string.expand_arrow_closed)
    Group {
        DemoPreferenceRow(
            modifier = Modifier.semantics { stateDescription = state },
            title = stringResource(R.string.expand_arrow_details),
            summary = null,
            enabled = true,
            icon = null,
            onClick = { expanded = !expanded },
        ) {
            ExpandArrow(expanded = expanded, animated = animated)
        }
        if (expanded) {
            Divider()
            DemoPreference(title = stringResource(R.string.expand_arrow_photos),
                value = Formatter.formatShortFileSize(context, 3_200_000_000L))
            Divider()
            DemoPreference(title = stringResource(R.string.expand_arrow_documents),
                value = Formatter.formatShortFileSize(context, 860_000_000L))
        }
    }
    Group {
        DemoSwitchPreference(title = stringResource(R.string.expand_arrow_animate),
            checked = animated, onCheckedChange = { animated = it })
    }
}

@Composable
internal fun TopTipsSample() {
    var visible by rememberSaveable { mutableStateOf(true) }
    var longText by rememberSaveable { mutableStateOf(false) }
    var subscribed by rememberSaveable { mutableStateOf(false) }
    var width by rememberSaveable { mutableIntStateOf(360) }
    Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
        if (visible) {
            TopTips(
                modifier = Modifier.width(width.dp),
                icon = CouiIcons.Filled.Bell,
                message = stringResource(if (longText) R.string.top_tips_long else R.string.top_tips_short),
                actionText = stringResource(R.string.top_tips_subscribe),
                onAction = {
                    subscribed = true
                    visible = false
                },
                onDismiss = { visible = false },
            )
        }
    }
    Group {
        DemoSwitchPreference(title = stringResource(R.string.top_tips_visible),
            checked = visible, onCheckedChange = {
                visible = it
                if (it) subscribed = false
            }, summary = if (subscribed) stringResource(R.string.top_tips_done) else null)
        Divider()
        DemoSwitchPreference(title = stringResource(R.string.top_tips_long_text),
            checked = longText, onCheckedChange = { longText = it })
        Divider()
        DemoSliderPreference(title = stringResource(R.string.top_tips_width),
            value = width.toFloat(), onValueChange = { width = it.roundToInt() },
            valueText = "$width dp", valueRange = 200f..480f)
    }
}

@Composable
internal fun LoadingButtonSample() {
    var loading by rememberSaveable { mutableStateOf(false) }
    var showText by rememberSaveable { mutableStateOf(true) }
    var compact by rememberSaveable { mutableStateOf(false) }
    var rtl by rememberSaveable { mutableStateOf(false) }
    Group {
        Box(Modifier.fillMaxWidth().padding(vertical = 24.dp), contentAlignment = Alignment.Center) {
            CompositionLocalProvider(LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
                LoadingButton(
                    modifier = if (compact) Modifier.width(132.dp) else Modifier,
                    text = stringResource(R.string.loading_button_start),
                    loadingText = if (showText) stringResource(R.string.loading_button_status) else "",
                    loading = loading,
                    onClick = { loading = true },
                )
            }
        }
        Divider()
        DemoSwitchPreference(title = stringResource(R.string.loading_button_active),
            checked = loading, onCheckedChange = { loading = it })
        Divider()
        DemoSwitchPreference(title = stringResource(R.string.loading_button_text),
            checked = showText, onCheckedChange = { showText = it })
        Divider()
        DemoSwitchPreference(title = stringResource(R.string.loading_button_narrow),
            checked = compact, onCheckedChange = { compact = it })
        Divider()
        DemoSwitchPreference(title = stringResource(R.string.loading_button_rtl),
            checked = rtl, onCheckedChange = { rtl = it })
    }
}

@Composable
internal fun IconButtonSample() {
    var enabled by rememberSaveable { mutableStateOf(true) }
    var photo by rememberSaveable { mutableStateOf(false) }
    Card(Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(124.dp), color = Color(0xFF29466A)) {
        IconButton(
            modifier = Modifier.align(Alignment.Center),
            imageVector = if (photo) CouiIcons.Filled.Photo else CouiIcons.Filled.Bell,
            contentDescription = stringResource(if (photo) R.string.icon_button_bell else R.string.icon_button_photo),
            onClick = { photo = !photo },
            enabled = enabled,
            tint = Color.White,
        )
    }
    Group {
        DemoSwitchPreference(title = stringResource(R.string.icon_button_enabled),
            checked = enabled, onCheckedChange = { enabled = it })
    }
}

@Composable
internal fun ShadowCardSample() {
    var shadow by rememberSaveable { mutableIntStateOf(20) }
    var cover by rememberSaveable { mutableStateOf(false) }
    // 深色主题的页面是纯黑色，使用主题表面色衬托黑色投影。
    Box(Modifier.fillMaxWidth().background(CouiTheme.colorScheme.surface).padding(vertical = 40.dp),
        contentAlignment = Alignment.Center) {
        ShadowCard(Modifier.size(156.dp), shadowSize = shadow.dp) {
            if (cover) {
                Image(bitmap = ImageBitmap.imageResource(R.drawable.about_hero_last_frame),
                    contentDescription = null, modifier = Modifier.matchParentSize(), contentScale = ContentScale.Crop)
            } else {
                Icon(Modifier.align(Alignment.Center).size(48.dp), imageVector = CouiIcons.Filled.Photo,
                    contentDescription = null, tint = CouiTheme.colorScheme.accent)
            }
        }
    }
    Group {
        DemoSliderPreference(title = stringResource(R.string.shadow_card_size),
            value = shadow.toFloat(), onValueChange = { shadow = it.roundToInt() },
            valueText = "$shadow dp", valueRange = 0f..40f)
        Divider()
        DemoSwitchPreference(title = stringResource(R.string.card_cover),
            checked = cover, onCheckedChange = { cover = it })
    }
}

@Composable
internal fun CardSample() {
    var radius by rememberSaveable { mutableIntStateOf(28) }
    var cover by rememberSaveable { mutableStateOf(true) }
    Card(Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(156.dp), cornerRadius = radius.dp) {
        if (cover) {
            Image(bitmap = ImageBitmap.imageResource(R.drawable.about_hero_last_frame),
                contentDescription = null, modifier = Modifier.matchParentSize(), contentScale = ContentScale.Crop)
        } else {
            Icon(Modifier.align(Alignment.Center).size(48.dp), imageVector = CouiIcons.Filled.Photo,
                contentDescription = null, tint = CouiTheme.colorScheme.accent)
        }
    }
    Group {
        DemoSliderPreference(title = stringResource(R.string.card_corner_radius),
            value = radius.toFloat(), onValueChange = { radius = it.roundToInt() },
            valueText = "$radius dp", valueRange = 0f..78f)
        Divider()
        DemoSwitchPreference(title = stringResource(R.string.card_cover),
            checked = cover, onCheckedChange = { cover = it })
    }
}

@Composable
internal fun EmptyStateSample() {
    var height by rememberSaveable { mutableIntStateOf(260) }
    var details by rememberSaveable { mutableStateOf(true) }
    var largeText by rememberSaveable { mutableStateOf(false) }
    var added by rememberSaveable { mutableStateOf(false) }
    Group {
        if (added) {
            RoundImage(Modifier.fillMaxWidth().height(height.dp),
                bitmap = ImageBitmap.imageResource(R.drawable.about_hero_last_frame),
                contentDescription = null, cornerRadius = 16.dp)
            DemoPreference(title = stringResource(R.string.empty_state_remove),
                onClick = { added = false }, showChevron = false)
        } else {
            val preview = largeText && details
            val density = LocalDensity.current
            val textDensity = if (preview) Density(density.density, 1.6f) else density
            CompositionLocalProvider(LocalDensity provides textDensity) {
                EmptyState(
                    modifier = Modifier.height(height.dp),
                    title = stringResource(if (preview) R.string.empty_state_long_title else R.string.empty_state_message),
                    subtitle = when {
                        !details -> ""
                        preview -> stringResource(R.string.empty_state_long_hint)
                        else -> stringResource(R.string.empty_state_hint)
                    },
                    actionText = if (details) stringResource(R.string.empty_state_add) else "",
                    onAction = if (details) ({ added = true }) else null,
                ) {
                    Icon(Modifier.size(64.dp), imageVector = CouiIcons.Filled.Photo,
                        contentDescription = null, tint = CouiTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Divider()
        DemoSliderPreference(title = stringResource(R.string.empty_state_height),
            value = height.toFloat(), onValueChange = { height = it.roundToInt() },
            valueText = "$height dp", valueRange = 140f..340f)
        Divider()
        DemoSwitchPreference(title = stringResource(R.string.empty_state_details),
            checked = details, onCheckedChange = { details = it }, enabled = !added)
        Divider()
        DemoSwitchPreference(title = stringResource(R.string.empty_state_large),
            checked = largeText, onCheckedChange = { largeText = it }, enabled = !added && details)
    }
}

@Composable
internal fun SheetHandleSample() {
    val visible = rememberSaveable { mutableStateOf(false) }
    var showHandle by rememberSaveable { mutableStateOf(true) }
    Group {
        if (showHandle) SheetDragHandle()
        DemoSwitchPreference(title = stringResource(R.string.sheet_handle_show),
            checked = showHandle, onCheckedChange = { showHandle = it })
        Divider()
        DemoPreference(title = stringResource(R.string.sheet_handle_open),
            onClick = { visible.value = true })
    }
    BottomSheet(visible = visible, showDragHandle = showHandle) {
        DemoPreference(Modifier.padding(vertical = 24.dp), title = stringResource(R.string.sheet_handle_hint))
    }
}
